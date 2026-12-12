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
import org.mockito.Mockito;

import java.time.*;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class OffreServiceExerciceTest {
    private final OffreRepository offres = mock(OffreRepository.class);
    private final EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
    private final CompetenceRepository competences = mock(CompetenceRepository.class);
    private final OffreService service = new OffreServiceImpl(offres, entreprises, competences);

    @Test
    void catalogueLimiteAuxOffresPubliees() {
        var o = offre();
        o.setStatut(StatutOffre.PUBLIEE);
        when(offres.findByStatut(StatutOffre.PUBLIEE)).thenReturn(List.of(o));
        assertEquals(List.of(o), service.rechercherPubliees());
    }

    @Test
    void entrepriseSoumetSonBrouillon() {
        var e = entreprise();
        when(entreprises.findByEmail(EMAIL)).thenReturn(Optional.of(e));
        var o = offre();
        o.setEntreprise(e);
        when(offres.findById(1L)).thenReturn(Optional.of(o));
        Mockito.lenient().when(offres.findForValidation(1L)).thenReturn(Optional.of(o));
        echo(offres);
        assertEquals(StatutOffre.EN_VALIDATION, service.soumettre(1L, EMAIL).getStatut());
        avecEcriture(offres);
    }

    @Test
    void soumissionOffreDejaPublieeRefusee() {
        var e = entreprise();
        when(entreprises.findByEmail(EMAIL)).thenReturn(Optional.of(e));
        var o = offre();
        o.setEntreprise(e);
        o.setStatut(StatutOffre.PUBLIEE);
        when(offres.findById(1L)).thenReturn(Optional.of(o));
        Mockito.lenient().when(offres.findForValidation(1L)).thenReturn(Optional.of(o));
        assertThrows(ConflitMetierException.class, () -> service.soumettre(1L, EMAIL));
        sansEcriture(offres);
    }

    @Test
    void detailAbsentSignaleIntrouvable() {
        assertThrows(RessourceIntrouvableException.class, () -> service.consulterPubliee(999L));
    }

    @Test
    void entrepriseCreeSonBrouillonAvecReferencesChargees() {
        var e = entreprise();
        when(entreprises.findByEmail(EMAIL)).thenReturn(Optional.of(e));
        var c = new Competence("Java");
        when(competences.findById(2L)).thenReturn(Optional.of(c));
        when(competences.findAllById(Set.of(2L))).thenReturn(List.of(c));
        echo(offres);
        var d = offre();
        d.setStatut(StatutOffre.PUBLIEE);
        var r = service.creer(d, Set.of(2L), EMAIL);
        assertEquals(StatutOffre.BROUILLON, r.getStatut());
        assertSame(e, r.getEntreprise());
        assertNull(r.getGestionnaire());
        assertEquals(Set.of(c), r.getCompetences());
        avecEcriture(offres);
    }

    @Test
    void creationSansCompetencesOuAvecIdentifiantInvalideNecritRien() {
        when(entreprises.findByEmail(EMAIL)).thenReturn(Optional.of(entreprise()));
        assertThrows(IllegalArgumentException.class, () -> service.creer(offre(), null, EMAIL));
        assertThrows(IllegalArgumentException.class, () -> service.creer(offre(), Set.of(), EMAIL));
        assertThrows(
                IllegalArgumentException.class, () -> service.creer(offre(), Set.of(-1L), EMAIL));
        sansEcriture(offres);
    }

    @Test
    void soumissionSansCompetencesEstUnConflitSansMutation() {
        when(entreprises.findByEmail(EMAIL)).thenReturn(Optional.of(entreprise()));
        var o = offre();
        o.getCompetences().clear();
        when(offres.findForValidation(1L)).thenReturn(Optional.of(o));
        assertThrows(ConflitMetierException.class, () -> service.soumettre(1L, EMAIL));
        assertEquals(StatutOffre.BROUILLON, o.getStatut());
        sansEcriture(offres);
    }
}
