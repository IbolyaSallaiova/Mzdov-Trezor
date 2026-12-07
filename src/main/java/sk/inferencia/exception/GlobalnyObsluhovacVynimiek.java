package sk.inferencia.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import sk.inferencia.dto.ChybaOdpoved;

@RestControllerAdvice
public class GlobalnyObsluhovacVynimiek {
    @ExceptionHandler(PriamyPristupZakazanyException.class)
    public ResponseEntity<ChybaOdpoved> obsluzZakazanyPristup(PriamyPristupZakazanyException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ChybaOdpoved(ex.getMessage()));
    }
    @ExceptionHandler(DotazZamietnutyException.class)
    public ResponseEntity<ChybaOdpoved> obsluzZamietnutyDotaz(DotazZamietnutyException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ChybaOdpoved(ex.getMessage()));
    }
    @ExceptionHandler(NepovolenaOperaciaException.class)
    public ResponseEntity<ChybaOdpoved> obsluzNepovolenuOperaciu(NepovolenaOperaciaException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ChybaOdpoved(ex.getMessage()));
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ChybaOdpoved> obsluzNespravnyTypParametra(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ChybaOdpoved("Neplatný formát vstupného parametra."));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ChybaOdpoved> obsluzNecitatelneTeloPoziadavky(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ChybaOdpoved("Telo požiadavky má neplatný formát."));
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ChybaOdpoved> obsluzVseobecnuChybu(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ChybaOdpoved("Nastala neočakávaná chyba pri spracovaní požiadavky."));
    }
}