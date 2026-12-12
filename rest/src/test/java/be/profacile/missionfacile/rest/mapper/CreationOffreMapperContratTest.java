package be.profacile.missionfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.domain.model.StatutOffre;
import be.profacile.missionfacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

class OffreMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request =
                new CreationOffreRequest(
                        "Exemple", "Exemple", "Exemple", 2, new BigDecimal("25.00"), Set.of(10L));
        var entity = new OffreMapper(new CompetenceMapper()).toEntity(request);

        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.titre(), entity.getTitre());
        assertEquals(StatutOffre.BROUILLON, entity.getStatut());
    }
}
