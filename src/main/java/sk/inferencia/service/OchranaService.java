package sk.inferencia.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import sk.inferencia.dto.OchranaStav;
import sk.inferencia.exception.DotazZamietnutyException;

import java.util.HashSet;
import java.util.Set;

@Service
public class OchranaService {
    public static final int MINIMALNA_VELKOST_SKUPINY = 5;
    private static final String KLUC_SESSION = "ochranaKontext";
    public OchranaKontext ziskajKontext(HttpSession session) {
        Object existujuci = session.getAttribute(KLUC_SESSION);
        if (existujuci instanceof OchranaKontext kontext) {
            return kontext;
        }
        OchranaKontext novy = new OchranaKontext();
        session.setAttribute(KLUC_SESSION, novy);
        return novy;
    }
    public OchranaKontext novyIzolovanyKontext(boolean minimalnaVelkostSkupiny, boolean obmedzeniePodobnychDotazov) {
        OchranaKontext kontext = new OchranaKontext();
        kontext.setMinimalnaVelkostSkupiny(minimalnaVelkostSkupiny);
        kontext.setObmedzeniePodobnychDotazov(obmedzeniePodobnychDotazov);
        return kontext;
    }
    public void nastavOchranu(HttpSession session, boolean minimalnaVelkostSkupiny, boolean obmedzeniePodobnychDotazov) {
        OchranaKontext kontext = ziskajKontext(session);
        kontext.setMinimalnaVelkostSkupiny(minimalnaVelkostSkupiny);
        kontext.setObmedzeniePodobnychDotazov(obmedzeniePodobnychDotazov);
    }

    public void resetujHistoriu(HttpSession session) {
        ziskajKontext(session).getHistoria().clear();
    }
    public OchranaStav ziskajStav(HttpSession session) {
        OchranaKontext kontext = ziskajKontext(session);
        return new OchranaStav(kontext.isMinimalnaVelkostSkupiny(), kontext.isObmedzeniePodobnychDotazov(),
                kontext.getHistoria().size());
    }

    public void overDotaz(OchranaKontext kontext, Set<Integer> zhodneId) {
        if (kontext.isMinimalnaVelkostSkupiny() && zhodneId.size() < MINIMALNA_VELKOST_SKUPINY) {
            throw new DotazZamietnutyException("Dotaz bol zamietnutý: skupina obsahuje menej ako 5 záznamov.");
        }

        if (kontext.isObmedzeniePodobnychDotazov()) {
            for (Set<Integer> predchadzajuca : kontext.getHistoria()) {
                if (symetrickyRozdiel(predchadzajuca, zhodneId).size() == 1) {
                    throw new DotazZamietnutyException(
                            "Dotaz bol zamietnutý: skupina sa od predchádzajúceho dotazu líši iba jedným zamestnancom.");
                }
            }
        }
        kontext.getHistoria().add(new HashSet<>(zhodneId));
    }
    private Set<Integer> symetrickyRozdiel(Set<Integer> a, Set<Integer> b) {
        Set<Integer> rozdiel = new HashSet<>(a);
        rozdiel.addAll(b);
        Set<Integer> prienik = new HashSet<>(a);
        prienik.retainAll(b);
        rozdiel.removeAll(prienik);
        return rozdiel;
    }
}
