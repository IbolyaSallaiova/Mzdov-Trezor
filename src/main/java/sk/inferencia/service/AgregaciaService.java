package sk.inferencia.service;

import org.springframework.stereotype.Service;
import sk.inferencia.dto.AgregacnyDotazRequest;
import sk.inferencia.dto.DotazVysledok;
import sk.inferencia.exception.DotazZamietnutyException;
import sk.inferencia.exception.NepovolenaOperaciaException;
import sk.inferencia.repository.ZamestnanecFilter;
import sk.inferencia.repository.ZamestnanecRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AgregaciaService {
    private static final Set<String> POVOLENE_ODDELENIA = Set.of("IT", "HR", "Financie");
    private static final Map<String, String> POVOLENE_OPERACIE = Map.of(
            "COUNT", "COUNT(*)",
            "SUM", "SUM(plat)",
            "AVG", "AVG(plat)"
    );
    private static final int MIN_VEK_DOMENY = 0;
    private static final int MAX_VEK_DOMENY = 120;
    private final ZamestnanecRepository repository;
    private final OchranaService ochranaService;
    public AgregaciaService(ZamestnanecRepository repository, OchranaService ochranaService) {
        this.repository = repository;
        this.ochranaService = ochranaService;
    }
    public DotazVysledok vykonajDotaz(AgregacnyDotazRequest request, OchranaKontext kontext) {
        String operacia = validujOperaciu(request.getOperacia());
        ZamestnanecFilter filter = validujAZostavFilter(request);
        List<Integer> zhodneIdList = repository.najdiZhodneId(filter);
        Set<Integer> zhodneId = new HashSet<>(zhodneIdList);
        String selectVyraz = POVOLENE_OPERACIE.get(operacia);
        ZamestnanecRepository.ZostavenyDotazSVysledkom dotazSVysledkom = repository.vykonajAgregaciu(selectVyraz, filter);
        try {
            ochranaService.overDotaz(kontext, zhodneId);
        } catch (DotazZamietnutyException ex) {
            return DotazVysledok.zamietnuty(operacia, dotazSVysledkom.sql(), dotazSVysledkom.parametre(), ex.getMessage());
        }

        double vysledok = dotazSVysledkom.vysledok() == null ? 0.0 : dotazSVysledkom.vysledok();
        return DotazVysledok.uspesny(operacia, dotazSVysledkom.sql(), dotazSVysledkom.parametre(),
                zhodneId.size(), vysledok);
    }
    private String validujOperaciu(String operacia) {
        if (operacia == null) {
            throw new NepovolenaOperaciaException("Agregačná operácia musí byť zadaná.");
        }
        String normalizovana = operacia.trim().toUpperCase();
        if (!POVOLENE_OPERACIE.containsKey(normalizovana)) {
            throw new NepovolenaOperaciaException(
                    "Nepovolená agregačná operácia. Povolené sú iba: COUNT, SUM, AVG.");
        }
        return normalizovana;
    }
    private ZamestnanecFilter validujAZostavFilter(AgregacnyDotazRequest request) {
        String oddelenie = request.getOddelenie();
        if (oddelenie != null && !oddelenie.isBlank() && !POVOLENE_ODDELENIA.contains(oddelenie)) {
            throw new NepovolenaOperaciaException(
                    "Nepovolené oddelenie. Povolené sú iba: IT, HR, Financie.");
        }
        if (oddelenie != null && oddelenie.isBlank()) {
            oddelenie = null;
        }
        Integer minVek = request.getMinVek();
        Integer maxVek = request.getMaxVek();
        if (minVek != null && (minVek < MIN_VEK_DOMENY || minVek > MAX_VEK_DOMENY)) {
            throw new NepovolenaOperaciaException("Neplatná minimálna hodnota veku.");
        }
        if (maxVek != null && (maxVek < MIN_VEK_DOMENY || maxVek > MAX_VEK_DOMENY)) {
            throw new NepovolenaOperaciaException("Neplatná maximálna hodnota veku.");
        }
        if (minVek != null && maxVek != null && minVek > maxVek) {
            throw new NepovolenaOperaciaException("Minimálny vek nemôže byť väčší ako maximálny vek.");
        }
        Integer vylucenyId = request.getVylucenyId();
        if (vylucenyId != null && repository.najdiVerejnePodlaId(vylucenyId).isEmpty()) {
            throw new NepovolenaOperaciaException("Zamestnanec s daným ID na vylúčenie neexistuje.");
        }
        return new ZamestnanecFilter(oddelenie, minVek, maxVek, vylucenyId);
    }
}
