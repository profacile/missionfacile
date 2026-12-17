package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception thrown when mission is not found.
 */
public class MissionNotFoundException extends RuntimeException {
    public MissionNotFoundException(String message) {
        super(message);
    }
}
