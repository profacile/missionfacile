package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Thrown when user doesn't have access to rating.
 */
public class RatingAccessException extends RuntimeException {
    public RatingAccessException(String message) {
        super(message);
    }
}
