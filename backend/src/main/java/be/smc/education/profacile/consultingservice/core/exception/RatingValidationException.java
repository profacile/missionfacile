package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Thrown when rating validation fails.
 */
public class RatingValidationException extends RuntimeException {
    public RatingValidationException(String message) {
        super(message);
    }
}
