package be.smc.education.profacile.consultingservice.core.exception;

public class ConsultantNotVerifiedException extends RuntimeException {
    public ConsultantNotVerifiedException(String message) {
        super(message);
    }
    
    public ConsultantNotVerifiedException(String message, Throwable cause) {
        super(message, cause);
    }
}