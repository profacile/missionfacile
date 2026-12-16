package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception levée lorsqu'un utilisateur tente d'accéder à un profil
 * qui n'existe pas ou auquel il n'a pas accès.
 */
public class InvalidProfileException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidProfileException(String message) {
        super(message);
    }

    public InvalidProfileException(String message, Throwable cause) {
        super(message, cause);
    }
}