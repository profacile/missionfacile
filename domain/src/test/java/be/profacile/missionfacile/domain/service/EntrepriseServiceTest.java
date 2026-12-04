package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import be.profacile.missionfacile.domain.exception.*;
import be.profacile.missionfacile.domain.service.impl.EntrepriseServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceTest {
    @Mock EntrepriseRepository entreprises;
    @InjectMocks EntrepriseServiceImpl service;

    private Entreprise profil() throws Exception {
        Entreprise entreprise = new Entreprise();
        var id = entreprise.getClass().getSuperclass().getDeclaredField("id");
        id.setAccessible(true); id.set(entreprise, 10L);
        entreprise.setNom("Avant"); entreprise.setNumeroTva("TVA-TEST"); entreprise.setSecteur("IT");
        return entreprise;
    }
    @Test void leProprietaireConsulteSonProfil() throws Exception {
        var profil = profil();
        when(entreprises.findByEmail("entreprise@example.invalid")).thenReturn(Optional.of(profil));
        assertSame(profil, service.consulter(10L, "entreprise@example.invalid"));
    }
    @Test void impossibleDeConsulterUneAutreEntreprise() throws Exception {
        when(entreprises.findByEmail("entreprise@example.invalid")).thenReturn(Optional.of(profil()));
        assertThrows(AccesInterditException.class, () -> service.consulter(20L, "entreprise@example.invalid"));
    }
    @Test void unAutreTypeDeCompteEstRefuse() {
        when(entreprises.findByEmail("inconnu@example.invalid")).thenReturn(Optional.empty());
        assertThrows(AccesInterditException.class, () -> service.consulter(10L, "inconnu@example.invalid"));
    }
    @Test void lePatchConserveLesChampsAbsents() throws Exception {
        var profil = profil();
        when(entreprises.findByEmail("entreprise@example.invalid")).thenReturn(Optional.of(profil));
        when(entreprises.saveAndFlush(profil)).thenReturn(profil);
        var resultat = service.modifier(10L, "entreprise@example.invalid", modifications(" Nouveau ", null, null));
        assertEquals("Nouveau", resultat.getNom());
        assertEquals("TVA-TEST", resultat.getNumeroTva()); assertEquals("IT", resultat.getSecteur());
    }
    @Test void uneTvaDejaUtiliseeEstUnConflitSansModification() throws Exception {
        var profil = profil();
        when(entreprises.findByEmail("entreprise@example.invalid")).thenReturn(Optional.of(profil));
        when(entreprises.existsByNumeroTvaAndIdNot("AUTRE-TVA", 10L)).thenReturn(true);
        assertThrows(ConflitMetierException.class, () -> service.modifier(10L, "entreprise@example.invalid", modifications("Nouveau", "AUTRE-TVA", null)));
        assertEquals("Avant", profil.getNom()); verify(entreprises, never()).saveAndFlush(any());
    }
    @Test void uneValeurBlancheEstRefuseeSansSauvegarde() throws Exception {
        var profil = profil();
        when(entreprises.findByEmail("entreprise@example.invalid")).thenReturn(Optional.of(profil));
        assertThrows(IllegalArgumentException.class, () -> service.modifier(10L, "entreprise@example.invalid", modifications("   ", null, null)));
        assertEquals("Avant", profil.getNom());
        verify(entreprises, never()).saveAndFlush(any());
    }
    private static Entreprise modifications(String nom, String tva, String secteur) {
        var e = new Entreprise(); e.setNom(nom); e.setNumeroTva(tva); e.setSecteur(secteur); return e;
    }
}
