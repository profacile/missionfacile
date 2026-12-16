package be.smc.education.profacile.consultingservice.core.exception;

public class ApplicationValidationException extends RuntimeException {
    public ApplicationValidationException(String message) {
        super(message);
    }
}