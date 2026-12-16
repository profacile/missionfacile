package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception lancée lorsqu'une opération métier ne peut pas être effectuée en raison
 * de violations de règles métier ou de contraintes.
 */
public class BusinessLogicException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;

    /**
     * Crée une nouvelle instance avec un message expliquant la règle métier violée.
     *
     * @param message Description de l'erreur métier
     */
    public BusinessLogicException(String message) {
        super(message);
    }
}
