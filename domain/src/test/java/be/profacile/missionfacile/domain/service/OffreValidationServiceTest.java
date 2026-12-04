package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.domain.repository.*;
import be.profacile.missionfacile.domain.exception.*;
import be.profacile.missionfacile.domain.service.impl.OffreValidationServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffreValidationServiceTest {
    @Mock OffreRepository offres;
    @Mock GestionnaireRepository gestionnaires;
    @InjectMocks OffreValidationServiceImpl service;
    private Offre offre() { return new Offre("Java", "Exemple", "Bruxelles", 10, BigDecimal.TEN, new Entreprise()); }
    @Test void leGestionnairePublieEtEstEnregistre() {
        var offre = offre(); offre.soumettre(); var gestionnaire = new Gestionnaire();
        when(gestionnaires.findByEmail("gestion@example.invalid")).thenReturn(Optional.of(gestionnaire));
        when(offres.findForValidation(1L)).thenReturn(Optional.of(offre));
        when(offres.saveAndFlush(offre)).thenReturn(offre);
        var resultat = service.valider(1L, "gestion@example.invalid");
        assertEquals(StatutOffre.PUBLIEE, resultat.getStatut()); assertSame(gestionnaire, resultat.getGestionnaire());
    }
    @Test void unNonGestionnaireNePeutPasPublier() {
        when(gestionnaires.findByEmail("entreprise@example.invalid")).thenReturn(Optional.empty());
        assertThrows(AccesInterditException.class, () -> service.valider(1L, "entreprise@example.invalid"));
        verifyNoInteractions(offres);
    }
    @Test void uneOffreAbsenteEstSignalee() {
        when(gestionnaires.findByEmail("gestion@example.invalid")).thenReturn(Optional.of(new Gestionnaire()));
        when(offres.findForValidation(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class, () -> service.valider(1L, "gestion@example.invalid"));
    }
    @Test void uneOffreQuiNestPasEnValidationResteInchangee() {
        var offre = offre();
        when(gestionnaires.findByEmail("gestion@example.invalid")).thenReturn(Optional.of(new Gestionnaire()));
        when(offres.findForValidation(1L)).thenReturn(Optional.of(offre));
        assertThrows(ConflitMetierException.class, () -> service.valider(1L, "gestion@example.invalid"));
        assertEquals(StatutOffre.BROUILLON, offre.getStatut()); verify(offres, never()).saveAndFlush(any());
    }
}
