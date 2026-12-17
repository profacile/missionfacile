package be.profacile.missionfacile.domain.exception;

public class AuthentificationException extends RuntimeException {
    public AuthentificationException() {
        super("Identifiants invalides");
    }
}
