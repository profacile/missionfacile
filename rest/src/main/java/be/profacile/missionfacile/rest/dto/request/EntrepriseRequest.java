package be.profacile.missionfacile.rest.dto.request;

public record EntrepriseRequest(
        String email,
        String motDePasse,
        String nom,
        String numeroTva,
        String secteur
) {
}