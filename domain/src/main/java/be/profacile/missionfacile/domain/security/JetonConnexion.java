package be.profacile.missionfacile.domain.security;

public record JetonConnexion(
        String valeur,
        long expireDansSecondes
) {
    @Override
    public String toString() {
        return "JetonConnexion[masque]";
    }
}
