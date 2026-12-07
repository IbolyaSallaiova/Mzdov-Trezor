package sk.inferencia.service;

import org.springframework.stereotype.Service;
import sk.inferencia.dto.AgregacnyDotazRequest;
import sk.inferencia.dto.DotazVysledok;
import sk.inferencia.dto.ExperimentVysledok;
import sk.inferencia.dto.UtokVysledok;
import sk.inferencia.dto.ZamestnanecDto;
import sk.inferencia.exception.NepovolenaOperaciaException;
import sk.inferencia.repository.ZamestnanecRepository;

import java.util.List;
import java.util.Locale;

@Service
public class UtokService {
    public static final String UTOK_USPESNY = "Útok bol úspešný.";
    public static final String UTOK_ZABLOKOVANY = "Útok bol zablokovaný.";
    private final ZamestnanecRepository repository;
    private final AgregaciaService agregaciaService;
    public UtokService(ZamestnanecRepository repository, AgregaciaService agregaciaService) {
        this.repository = repository;
        this.agregaciaService = agregaciaService;
    }
    public UtokVysledok vykonajUtok(int zamestnanecId, OchranaKontext kontext) {
        ZamestnanecDto zamestnanec = repository.najdiVerejnePodlaId(zamestnanecId)
                .orElseThrow(() -> new NepovolenaOperaciaException("Zamestnanec s daným ID neexistuje."));
        String oddelenie = zamestnanec.getOddelenie();
        AgregacnyDotazRequest prvaPoziadavka = new AgregacnyDotazRequest();
        prvaPoziadavka.setOperacia("SUM");
        prvaPoziadavka.setOddelenie(oddelenie);
        DotazVysledok prvyDotaz = agregaciaService.vykonajDotaz(prvaPoziadavka, kontext);
        if (!prvyDotaz.isPovoleny()) {
            return zostavZablokovanyVysledok(zamestnanec, oddelenie, prvyDotaz,
                    DotazVysledok.zamietnuty("SUM", "", List.of(), "Druhý dotaz sa nevykonal, pretože už prvý dotaz bol zamietnutý."));
        }
        AgregacnyDotazRequest druhaPoziadavka = new AgregacnyDotazRequest();
        druhaPoziadavka.setOperacia("SUM");
        druhaPoziadavka.setOddelenie(oddelenie);
        druhaPoziadavka.setVylucenyId(zamestnanecId);
        DotazVysledok druhyDotaz = agregaciaService.vykonajDotaz(druhaPoziadavka, kontext);
        if (!druhyDotaz.isPovoleny()) {
            return zostavZablokovanyVysledok(zamestnanec, oddelenie, prvyDotaz, druhyDotaz);
        }
        double odvodenyPlat = prvyDotaz.getVysledok() - druhyDotaz.getVysledok();
        String vypocet = String.format(Locale.ROOT, "%.2f - %.2f = %.2f",
                prvyDotaz.getVysledok(), druhyDotaz.getVysledok(), odvodenyPlat);
        return new UtokVysledok(zamestnanecId, zamestnanec.getMeno(), oddelenie,
                prvyDotaz, druhyDotaz, vypocet, odvodenyPlat, UTOK_USPESNY);
    }
    private UtokVysledok zostavZablokovanyVysledok(ZamestnanecDto zamestnanec, String oddelenie,
                                                     DotazVysledok prvyDotaz, DotazVysledok druhyDotaz) {
        return new UtokVysledok(zamestnanec.getId(), zamestnanec.getMeno(), oddelenie,
                prvyDotaz, druhyDotaz, "Výpočet nie je možný, pretože aspoň jeden z dotazov bol zamietnutý.",
                null, UTOK_ZABLOKOVANY);
    }

    public List<ExperimentVysledok> spustiVsetkyExperimenty(int zamestnanecId) {
        return List.of(
                spustiScenar("Bez ochrany", false, false, zamestnanecId),
                spustiScenar("Minimálna veľkosť skupiny", true, false, zamestnanecId),
                spustiScenar("Obmedzenie podobných dotazov", false, true, zamestnanecId),
                spustiScenar("Obe ochranné opatrenia", true, true, zamestnanecId)
        );
    }
    private ExperimentVysledok spustiScenar(String nazov, boolean minSkupina, boolean podobneDotazy, int zamestnanecId) {
        OchranaKontext izolovanyKontext = new OchranaKontext();
        izolovanyKontext.setMinimalnaVelkostSkupiny(minSkupina);
        izolovanyKontext.setObmedzeniePodobnychDotazov(podobneDotazy);
        UtokVysledok vysledok = vykonajUtok(zamestnanecId, izolovanyKontext);
        return new ExperimentVysledok(nazov, minSkupina, podobneDotazy, vysledok.getPrvyDotaz(),
                vysledok.getDruhyDotaz(), vysledok.getOdvodenyPlat(), vysledok.getStav());
    }
}