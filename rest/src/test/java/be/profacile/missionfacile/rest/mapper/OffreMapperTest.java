package be.profacile.missionfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.rest.dto.response.CompetenceResponse;
import be.profacile.missionfacile.rest.dto.response.OffreResponse;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;

class OffreMapperTest {
    final OffreMapper mapper = new OffreMapper(new CompetenceMapper());

    static void id(Object entite, Class<?> declarant, long valeur) throws Exception {
        var champ = declarant.getDeclaredField("id");
        champ.setAccessible(true);
        champ.set(entite, valeur);
    }

    @Test
    void laReponseExposeLOffreSansDonneesDeCompte() throws Exception {
        var entreprise = new Entreprise();
        entreprise.setId(7L);
        entreprise.setMotDePasse("NE_JAMAIS_EXPOSER");
        entreprise.setEmail("secret@example.invalid");
        var spring = new Competence("Spring");
        id(spring, Competence.class, 2L);
        var java = new Competence("Java");
        id(java, Competence.class, 1L);
        var offre = new Offre("Titre", "Desc", "Bruxelles", 10, BigDecimal.TEN, entreprise);
        offre.setCompetences(new HashSet<>(Set.of(spring, java)));
        id(offre, Offre.class, 4L);

        OffreResponse response = mapper.toResponse(offre);

        assertEquals(4L, response.id());
        assertEquals(StatutOffre.BROUILLON, response.statut());
        assertEquals(7L, response.entrepriseId());
        assertEquals(
                List.of(new CompetenceResponse(1L, "Java"), new CompetenceResponse(2L, "Spring")),
                response.competences());
        assertEquals(
                List.of(
                        "id",
                        "titre",
                        "description",
                        "lieu",
                        "dureeJours",
                        "tjmMax",
                        "statut",
                        "entrepriseId",
                        "competences"),
                Arrays.stream(OffreResponse.class.getRecordComponents())
                        .map(c -> c.getName())
                        .toList());
    }
}
