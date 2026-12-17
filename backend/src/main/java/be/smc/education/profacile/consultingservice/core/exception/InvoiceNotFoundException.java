package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception thrown when invoice is not found
 */
public class InvoiceNotFoundException extends RuntimeException {
    public InvoiceNotFoundException(String message) {
        super(message);
    }
    
    public InvoiceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}