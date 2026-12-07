package sk.inferencia.exception;

public class PriamyPristupZakazanyException extends RuntimeException {
    public PriamyPristupZakazanyException(String sprava) {
        super(sprava);
    }
}