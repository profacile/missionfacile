package be.profacile.missionfacile.domain.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import be.profacile.missionfacile.domain.exception.AuthentificationException;
import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.repository.UtilisateurRepository;
import be.profacile.missionfacile.domain.security.EmissionJeton;
import be.profacile.missionfacile.domain.security.JetonConnexion;
import be.profacile.missionfacile.domain.security.RoleCompte;
import be.profacile.missionfacile.domain.security.VerificationMotDePasse;
import be.profacile.missionfacile.domain.service.impl.AuthentificationServiceImpl;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

class AuthentificationServiceTest {
    final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    final VerificationMotDePasse motsDePasse = mock(VerificationMotDePasse.class);
    final EmissionJeton jetons = mock(EmissionJeton.class);
    final AuthentificationService service =
            new AuthentificationServiceImpl(utilisateurs, motsDePasse, jetons);

    @Test
    void compteAbsentEtMauvaisMotDePasseNePermettentPasLEmission() {
        assertThrows(
                AuthentificationException.class,
                () -> service.connecter("absent@example.invalid", "mot-de-passe"));
        verify(motsDePasse).correspond("mot-de-passe", null);
        verifyNoInteractions(jetons);
    }

    @Test
    void roleEtIdentiteViennentDuCompteEnBase() {
        var u =
                new Entreprise(
                        "societe@example.invalid",
                        "hash",
                        LocalDateTime.now(),
                        "Entreprise",
                        "TVA",
                        "IT");
        u.setId(42L);
        when(utilisateurs.findByEmail(u.getEmail())).thenReturn(Optional.of(u));
        when(motsDePasse.correspond("mot-de-passe", "hash")).thenReturn(true);
        when(jetons.emettre(any()))
                .thenAnswer(
                        i -> {
                            var identite =
                                    (be.profacile.missionfacile.domain.security.IdentiteCompte)
                                            i.getArgument(0);
                            assertEquals(42L, identite.id());
                            assertEquals(RoleCompte.ENTREPRISE, identite.role());
                            return new JetonConnexion("jeton", 900);
                        });
        assertEquals("jeton", service.connecter(u.getEmail(), "mot-de-passe").valeur());
    }

    @Test
    void motDePasseTropLongRefuseAvantLaVerification() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.connecter("societe@example.invalid", "é".repeat(37)));
        verifyNoInteractions(utilisateurs, motsDePasse, jetons);
    }
}
