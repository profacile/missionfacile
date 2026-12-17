package be.smc.education.profacile.consultingservice.core.exception;

public class CompanyAccessException extends RuntimeException {
    public CompanyAccessException(String message) {
        super(message);
    }
    
    public CompanyAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}