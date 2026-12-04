package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.rest.dto.request.EntreprisePatchRequest;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EntrepriseMapperTest {
    @Test void leMapperExposeUniquementLeProfilPublic() {
        var entreprise = new Entreprise(); entreprise.setNom("Exemple"); entreprise.setNumeroTva("TEST");
        entreprise.setSecteur("IT"); entreprise.setMotDePasse("NE_JAMAIS_EXPOSER");
        var response = new EntrepriseMapper().toResponse(entreprise);
        assertEquals("Exemple", response.nom()); assertEquals("TEST", response.numeroTva()); assertEquals("IT", response.secteur());
        assertEquals(java.util.List.of("id", "nom", "numeroTva", "secteur"),
            Arrays.stream(EntrepriseResponse.class.getRecordComponents()).map(c -> c.getName()).toList());
    }
    @Test void lesValeursAbsentesRestentAbsentesDansLaCommande() {
        var commande = new EntrepriseMapper().toCommande(new EntreprisePatchRequest(" Nom ", null, null));
        assertEquals("Nom", commande.nom()); assertNull(commande.numeroTva()); assertNull(commande.secteur());
    }
    @Test void laReponseDeValidationContientLEtatEtLeGestionnaire() throws Exception {
        var gestionnaire = new Gestionnaire();
        var id = Utilisateur.class.getDeclaredField("id"); id.setAccessible(true); id.set(gestionnaire, 7L);
        var offre = new Offre("Titre", "Description", "Lieu", 1, java.math.BigDecimal.TEN, new Entreprise());
        offre.soumettre(); offre.publier(); offre.setGestionnaire(gestionnaire);
        var response = new OffreValidationMapper().toResponse(offre);
        assertEquals("PUBLIEE", response.statut()); assertEquals(7L, response.gestionnaireId());
    }
}
