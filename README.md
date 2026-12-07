# Simulácia inferenčného útoku na databázu

## 1. Spustenie

Vyžaduje Java 21. Maven nie je potrebný nainštalovaný globálne - projekt
obsahuje Maven Wrapper.

```bash
# Linux/macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Aplikácia sa spustí na `http://127.0.0.1:8080/` a automaticky vytvorí/naplní
`zamestnanci.db` v koreňovom adresári projektu. Frontend je dostupný priamo
na `http://127.0.0.1:8080/`.

> Poznámka k tomuto sandboxovanému prostrediu: lokálne prostredie má globálne
> Maven zrkadlo (`~/.m2/settings.xml`) ukazujúce na nedostupný interný
> Nexus server. Projekt obsahuje `.mvn/settings.xml`, ktoré tento problém
> rieši bez zásahu do globálnej konfigurácie - príkazy je v takom prípade
> potrebné spúšťať s `-s .mvn/settings.xml`, napr.
> `./mvnw -s .mvn/settings.xml spring-boot:run`.

## 2. Vysvetlenie útoku

Mzda konkrétneho zamestnanca nie je nikdy priamo dostupná cez verejné API
(`GET /api/plat/{id}` vždy vráti 403). Dá sa však **odvodiť** z rozdielu
dvoch povolených agregačných dotazov (SUM), ktoré sa od seba líšia iba
o jedného zamestnanca:

1. `SUM(plat)` pre celé oddelenie cieľového zamestnanca (napr. 10 záznamov).
2. `SUM(plat)` pre rovnaké oddelenie, ale **bez** cieľového zamestnanca
   (`id != vylucenyId`, 9 záznamov).

Rozdiel týchto dvoch súm je presne mzda vylúčeného zamestnanca - útočník
tak získa dôvernú hodnotu bez toho, aby sa čo k niej priamo pristupovalo.
Pre zamestnanca `Martin Kasko` (IT, id 1): `SUM(IT) = 26350.00`,
`SUM(IT bez id 1) = 24550.00`, rozdiel `= 1800.00` - presne jeho reálna
mzda v databáze.

## 3. Kódová časť, ktorá útok umožňuje

Útok vykonáva `UtokService.vykonajUtok(...)`:

```java
public UtokVysledok vykonajUtok(int zamestnanecId, OchranaKontext kontext) {
    ZamestnanecDto zamestnanec = repository.najdiVerejnePodlaId(zamestnanecId)
            .orElseThrow(() -> new NepovolenaOperaciaException("Zamestnanec s daným ID neexistuje."));
    String oddelenie = zamestnanec.getOddelenie();

    AgregacnyDotazRequest prvaPoziadavka = new AgregacnyDotazRequest();
    prvaPoziadavka.setOperacia("SUM");
    prvaPoziadavka.setOddelenie(oddelenie);
    DotazVysledok prvyDotaz = agregaciaService.vykonajDotaz(prvaPoziadavka, kontext);

    AgregacnyDotazRequest druhaPoziadavka = new AgregacnyDotazRequest();
    druhaPoziadavka.setOperacia("SUM");
    druhaPoziadavka.setOddelenie(oddelenie);
    druhaPoziadavka.setVylucenyId(zamestnanecId);
    DotazVysledok druhyDotaz = agregaciaService.vykonajDotaz(druhaPoziadavka, kontext);

    double odvodenyPlat = prvyDotaz.getVysledok() - druhyDotaz.getVysledok();
    ...
}
```

**Prečo to funguje:** obe volania idú cez `agregaciaService.vykonajDotaz(...)`,
teda cez úplne rovnaké, legitímne a povolené API ako bežný agregačný dotaz -
kód nikdy priamo nečíta stĺpec `plat` konkrétneho zamestnanca a formálne
teda neporušuje zákaz priameho prístupu (`/api/plat/{id}` → 403). Problém je,
že SUM je lineárna operácia: keď sa dve skupiny líšia presne o jeden
záznam, ich rozdiel presne izoluje hodnotu toho jedného záznamu
(`SUM(10 záznamov) - SUM(9 záznamov) = plat vylúčeného zamestnanca`).
Samotná validácia v `AgregaciaService` (rozsah veku, existencia id,
minimálna veľkosť skupiny) kontroluje iba **jednotlivé** dotazy izolovane -
nevidí, že ide o druhý dotaz z dvojice, ktorá sa od prvej líši len
o jedného človeka. Presne túto medzeru rieši ochranný mechanizmus
"Obmedzenie podobných dotazov" v `OchranaService`, ktorý sleduje históriu
predchádzajúcich dotazov v rámci session a druhý dotaz útoku zamietne.
lei