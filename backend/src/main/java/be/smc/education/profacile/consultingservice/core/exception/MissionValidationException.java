package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception thrown when mission validation fails.
 */
public class MissionValidationException extends IllegalArgumentException {
    public MissionValidationException(String message) {
        super(message);
    }
}
