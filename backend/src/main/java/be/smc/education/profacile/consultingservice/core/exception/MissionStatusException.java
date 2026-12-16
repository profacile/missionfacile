package be.smc.education.profacile.consultingservice.core.exception;

public class MissionStatusException extends RuntimeException {
    public MissionStatusException(String message) {
        super(message);
    }
    
    public MissionStatusException(String message, Throwable cause) {
        super(message, cause);
    }
}