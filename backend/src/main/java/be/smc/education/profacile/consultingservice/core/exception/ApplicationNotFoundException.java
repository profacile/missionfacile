package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception thrown when application is not found.
 */
public class ApplicationNotFoundException extends RuntimeException {
    public ApplicationNotFoundException(String message) {
        super(message);
    }
}
