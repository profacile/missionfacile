package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception thrown when application state is invalid.
 */
public class ApplicationStateException extends RuntimeException {
    public ApplicationStateException(String message) {
        super(message);
    }
}
