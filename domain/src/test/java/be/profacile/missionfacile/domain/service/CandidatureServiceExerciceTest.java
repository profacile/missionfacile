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
class CandidatureServiceExerciceTest {
    private final CandidatureRepository candidatures = mock(CandidatureRepository.class);
    private final ConsultantRepository consultants = mock(ConsultantRepository.class);
    private final OffreRepository offres = mock(OffreRepository.class);
    private final EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
    private final CandidatureService service = new CandidatureServiceImpl(candidatures, consultants, offres, entreprises);

    @Test
    void candidatureSurBrouillonRefusee() {
        when(consultants.findByEmail(EMAIL)).thenReturn(Optional.of(consultant()));
        when(offres.findById(1L)).thenReturn(Optional.of(offre()));
        assertThrows(ConflitMetierException.class,()->service.postuler(1L,"Motivation",EMAIL));
        sansEcriture(candidatures);
    }

    @Test
    void candidatureRecueEtDateServeur() {
        var c=consultant();
        when(consultants.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var o=offre();
        o.setStatut(StatutOffre.PUBLIEE);
        when(offres.findById(1L)).thenReturn(Optional.of(o));
        echo(candidatures);
        var r=service.postuler(1L,"Motivation",EMAIL);
        assertEquals(StatutCandidature.RECUE,r.getStatut());
        assertSame(c,r.getConsultant());
        assertSame(o,r.getOffre());
        assertNotNull(r.getDateCandidature());
        avecEcriture(candidatures);
    }

    @Test
    void decisionTerminaleNeChangePlus() {
        var e=entreprise();
        when(entreprises.findByEmail(EMAIL)).thenReturn(Optional.of(e));
        var o=offre();
        o.setEntreprise(e);
        o.setStatut(StatutOffre.PUBLIEE);
        var c=new Candidature();
        c.setOffre(o);
        c.setStatut(StatutCandidature.REFUSEE);
        when(candidatures.findById(1L)).thenReturn(Optional.of(c));
        assertThrows(ConflitMetierException.class,()->service.changerStatut(1L,StatutCandidature.RETENUE,EMAIL));
        sansEcriture(candidatures);
    }

    @Test
    void lectureCandidaturesCompteInconnuRefusee() {
        assertThrows(AccesInterditException.class,()->service.rechercherAccessibles(EMAIL));
        verifyNoInteractions(candidatures);
    }
}
