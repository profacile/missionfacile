/*
package be.smc.education.profacile.consultingservice.utils;

import be.smc.education.profacile.profacile_core.user_management.annotation.RequiresProfile;
import be.smc.education.profacile.profacile_core.user_management.domain.enums.UserRole;
import be.smc.education.profacile.profacile_core.user_management.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

*/
/**
 * Exemple de service qui utilise l'annotation @RequiresProfile
 * pour limiter l'accès à certaines méthodes en fonction du profil.
 *//*

@Service
@RequiredArgsConstructor
@Slf4j
public class ExampleProfileUsage {

    private final UserProfileService profileAuditService;

    */
/**
     * Méthode accessible uniquement avec le profil étudiant.
     *//*

    @RequiresProfile(UserRole.STUDENT)
    public void studentOnlyMethod() {
        log.info("Exécution d'une méthode réservée aux étudiants");
        // Logique spécifique aux étudiants
    }

    */
/**
     * Méthode accessible uniquement avec le profil enseignant.
     *//*

    @RequiresProfile(UserRole.TEACHER)
    public void teacherOnlyMethod() {
        log.info("Exécution d'une méthode réservée aux enseignants");
        // Logique spécifique aux enseignants
    }

    */
/**
     * Méthode accessible uniquement avec le profil administrateur.
     *//*

    @RequiresProfile(UserRole.ADMIN)
    public void adminOnlyMethod() {
        log.info("Exécution d'une méthode réservée aux administrateurs");
        // Logique spécifique aux administrateurs
        
        // Exemple: Récupérer des statistiques d'audit
        UserProfileService.AuditReport report = profileAuditService.generateAuditReport(
                java.time.LocalDateTime.now().minusDays(30),
                java.time.LocalDateTime.now()
        );
        
        log.info("Rapport d'audit généré: {} actions au total", report.getTotalActions());
    }

    */
/**
     * Méthode accessible avec les profils étudiant ou enseignant.
     *//*

    @RequiresProfile({UserRole.STUDENT, UserRole.TEACHER})
    public void studentOrTeacherMethod() {
        log.info("Exécution d'une méthode réservée aux étudiants ou enseignants");
        // Logique commune aux étudiants et enseignants
    }

    */
/**
     * Méthode accessible avec n'importe quel profil.
     *//*

    public void anyProfileMethod() {
        log.info("Exécution d'une méthode accessible à tous les profils");
        // Logique accessible à tous
    }
}*/
