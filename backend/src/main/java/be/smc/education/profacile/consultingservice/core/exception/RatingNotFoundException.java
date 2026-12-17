package be.smc.education.profacile.consultingservice.core.exception;
/**

 Thrown when rating is not found.
 */
public class RatingNotFoundException extends RuntimeException {
    public RatingNotFoundException(String message) {
        super(message);
    }
}