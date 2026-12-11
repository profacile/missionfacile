package be.profacile.missionfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

class OffreMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request =
                new CreationOffreRequest(
                        "Exemple",
                        "Exemple",
                        "Exemple",
                        2,
                        new java.math.BigDecimal("25.00"),
                        java.util.Set.of(10L));
        var entity = new OffreMapper().toEntity(request);

        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.titre(), entity.getTitre());
        assertEquals(
                be.profacile.missionfacile.domain.model.StatutOffre.BROUILLON, entity.getStatut());
    }
}
