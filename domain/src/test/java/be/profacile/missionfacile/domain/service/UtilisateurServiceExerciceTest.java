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
class UtilisateurServiceExerciceTest {
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final UtilisateurService service = new UtilisateurServiceImpl(utilisateurs);

    @Test
    void compteAbsentRefuse() {
        assertThrows(AccesInterditException.class, () -> service.consulterCompteConnecte(EMAIL));
    }

    @Test
    void identiteChargeeDepuisEmailAuthentifie() {
        var e = entreprise();
        when(utilisateurs.findByEmail(EMAIL)).thenReturn(Optional.of(e));
        assertSame(e, service.consulterCompteConnecte(EMAIL));
    }
}
