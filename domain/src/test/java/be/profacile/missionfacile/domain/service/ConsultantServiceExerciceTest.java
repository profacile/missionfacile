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

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class ConsultantServiceExerciceTest {
    private final ConsultantRepository consultants = mock(ConsultantRepository.class);
    private final CompetenceRepository competences = mock(CompetenceRepository.class);
    private final ConsultantService service = new ConsultantServiceImpl(consultants, competences);

    @Test
    void profilPersonnelDepuisSession() {
        var c = consultant();
        when(consultants.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        assertSame(c, service.consulterMonProfil(EMAIL));
    }

    @Test
    void profilAbsentRefuse() {
        assertThrows(AccesInterditException.class, () -> service.consulterMonProfil(EMAIL));
    }

    @Test
    void tjmNegatifRefuseSansMutation() {
        var c = consultant();
        when(consultants.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var d = new Consultant();
        d.setTjm(new BigDecimal("-1"));
        assertThrows(
                IllegalArgumentException.class, () -> service.modifierMonProfil(d, null, EMAIL));
        assertEquals(BigDecimal.TEN, c.getTjm());
        sansEcriture(consultants);
    }
}
