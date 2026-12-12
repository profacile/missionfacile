package be.profacile.missionfacile.domain.service;

import static be.profacile.missionfacile.domain.support.ExerciceFixtures.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import be.profacile.missionfacile.domain.exception.*;
import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.domain.repository.*;
import be.profacile.missionfacile.domain.service.impl.*;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class CompetenceServiceExerciceTest {
    private final CompetenceRepository competences = mock(CompetenceRepository.class);
    private final CompetenceService service = new CompetenceServiceImpl(competences);

    @Test
    void aucuneCorrespondanceDonneListeVide() {
        when(competences.findByLibelleIgnoreCase("Java")).thenReturn(Optional.empty());
        assertTrue(service.rechercher("Java").isEmpty());
    }

    @Test
    void rechercheSansFiltreRetourneReferentiel() {
        var c = new Competence("Java");
        c.setLibelle("Java");
        when(competences.findAll()).thenReturn(List.of(c));
        assertEquals(List.of(c), service.rechercher(null));
    }
}
