package sk.inferencia.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sk.inferencia.dto.*;
import sk.inferencia.exception.PriamyPristupZakazanyException;
import sk.inferencia.repository.ZamestnanecRepository;
import sk.inferencia.service.AgregaciaService;
import sk.inferencia.service.OchranaKontext;
import sk.inferencia.service.OchranaService;
import sk.inferencia.service.UtokService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ZamestnanecController {
    private static final List<String> DOSTUPNE_OPERACIE = List.of("COUNT", "SUM", "AVG");
    private final ZamestnanecRepository repository;
    private final AgregaciaService agregaciaService;
    private final OchranaService ochranaService;
    private final UtokService utokService;
    public ZamestnanecController(ZamestnanecRepository repository, AgregaciaService agregaciaService,
                                  OchranaService ochranaService, UtokService utokService) {
        this.repository = repository;
        this.agregaciaService = agregaciaService;
        this.ochranaService = ochranaService;
        this.utokService = utokService;
    }
    @GetMapping("/zamestnanci")
    public List<ZamestnanecDto> zoznamZamestnancov() {
        return repository.najdiVerejneVsetky();
    }
    @GetMapping("/prehlad")
    public PrehladDto prehladDatabazy() {
        return new PrehladDto(
                repository.pocetVsetkych(),
                repository.pocetOddeleni(),
                DOSTUPNE_OPERACIE
        );
    }
    @PostMapping("/agregacia")
    public ResponseEntity<?> vykonajAgregaciu(@RequestBody AgregacnyDotazRequest request, HttpSession session) {
        OchranaKontext kontext = ochranaService.ziskajKontext(session);
        DotazVysledok vysledok = agregaciaService.vykonajDotaz(request, kontext);
        if (!vysledok.isPovoleny()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ChybaOdpoved(vysledok.getChyba()));
        }
        return ResponseEntity.ok(vysledok);
    }
    @GetMapping("/plat/{id}")
    public ResponseEntity<?> zobrazPlatZamestnanca(@PathVariable int id) {
        throw new PriamyPristupZakazanyException("Priamy prístup k platu konkrétneho zamestnanca je zakázaný.");
    }
    @PostMapping("/utok/{id}")
    public UtokVysledok spustiInferencnyUtok(@PathVariable int id, HttpSession session) {
        OchranaKontext kontext = ochranaService.ziskajKontext(session);
        return utokService.vykonajUtok(id, kontext);
    }
    @PostMapping("/experimenty/{id}")
    public List<ExperimentVysledok> spustiExperimenty(@PathVariable int id) {
        return utokService.spustiVsetkyExperimenty(id);
    }
    @GetMapping("/ochrana")
    public OchranaStav ziskajStavOchrany(HttpSession session) {
        return ochranaService.ziskajStav(session);
    }
    @PostMapping("/ochrana")
    public OchranaStav nastavOchranu(@RequestBody OchranaPoziadavka poziadavka, HttpSession session) {
        ochranaService.nastavOchranu(session, poziadavka.isMinimalnaVelkostSkupiny(),
                poziadavka.isObmedzeniePodobnychDotazov());
        return ochranaService.ziskajStav(session);
    }
    @PostMapping("/ochrana/reset")
    public OchranaStav resetujHistoriuDotazov(HttpSession session) {
        ochranaService.resetujHistoriu(session);
        return ochranaService.ziskajStav(session);
    }
}