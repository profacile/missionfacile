package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EntrepriseMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new EntreprisePatchRequest("Exemple", "TVA-FICTIVE", "IT");
        var entity = new EntrepriseMapper().toEntity(request);
        assertEquals(request.numeroTva(), entity.getNumeroTva());
        assertEquals(request.secteur(), entity.getSecteur());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.nom(), entity.getNom());
        assertNull(entity.getMotDePasse(), "motDePasse est fixé ou chargé par le service");
    }
}
