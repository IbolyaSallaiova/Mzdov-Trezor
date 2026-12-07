package sk.inferencia.exception;

public class NepovolenaOperaciaException extends RuntimeException {
    public NepovolenaOperaciaException(String sprava) {
        super(sprava);
    }
}