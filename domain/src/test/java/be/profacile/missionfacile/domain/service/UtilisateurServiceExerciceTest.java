package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import be.profacile.missionfacile.domain.repository.*;
import be.profacile.missionfacile.domain.exception.*;
import be.profacile.missionfacile.domain.service.impl.*;
import static be.profacile.missionfacile.domain.support.ExerciceFixtures.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

/** Contrat exécutable : lancer avec -Pexercices-services. Rouge tant que les TODO manquent. */
@Tag("exercice-services")
class UtilisateurServiceExerciceTest {
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final UtilisateurService service = new UtilisateurServiceImpl(utilisateurs);

    @Test
    void compteAbsentRefuse() {
        assertThrows(AccesInterditException.class,()->service.consulterCompteConnecte(EMAIL));
    }

    @Test
    void identiteChargeeDepuisEmailAuthentifie() {
        var e=entreprise();
        when(utilisateurs.findByEmail(EMAIL)).thenReturn(Optional.of(e));
        assertSame(e,service.consulterCompteConnecte(EMAIL));
    }
}
