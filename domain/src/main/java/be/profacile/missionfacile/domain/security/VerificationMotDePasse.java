package be.profacile.missionfacile.domain.security;

/** Adaptateur technique : aucun algorithme cryptographique ni DTO HTTP dans le service métier. */
public interface VerificationMotDePasse {
    boolean correspond(String motDePasse, String hash);
}
