package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception thrown when mission state is invalid for operation.
 */
public class MissionStateException extends RuntimeException {
    public MissionStateException(String message) {
        super(message);
    }
}
