package be.profacile.missionfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

class ConsultantMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request =
                new ModificationConsultantRequest(
                        "Exemple",
                        "Exemple",
                        new java.math.BigDecimal("25.00"),
                        java.time.LocalDate.now().plusDays(3),
                        java.util.Set.of(10L));
        var entity = new ConsultantMapper().toEntity(request);
        assertEquals(request.prenom(), entity.getPrenom());
        assertEquals(request.tjm(), entity.getTjm());
        assertEquals(request.disponibleLe(), entity.getDisponibleLe());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.nom(), entity.getNom());
        assertNull(entity.getMotDePasse(), "motDePasse est fixé ou chargé par le service");
    }
}
