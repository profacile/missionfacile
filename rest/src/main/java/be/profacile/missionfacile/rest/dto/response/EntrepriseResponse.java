package be.profacile.missionfacile.rest.dto.response;

<<<<<<< Updated upstream
public record EntrepriseResponse(Long id, String nom, String numeroTva, String secteur) { }
=======
import java.time.LocalDate;

public record EntrepriseResponse(
        Long id,
        String nom,
        String adresse,
        String email,
        String telephone,
        LocalDate dateCreation
) {
}
>>>>>>> Stashed changes
