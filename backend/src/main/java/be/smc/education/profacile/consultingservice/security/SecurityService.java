package be.smc.education.profacile.consultingservice.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecurityService {

    /**
     * Récupère l'ID de l'utilisateur actuel
     */
    public String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new SecurityException("No authenticated user");
        }
        return (String) auth.getPrincipal(); // L'ID utilisateur
    }

    /**
     * Récupère le rôle de l'utilisateur actuel
     */
    public String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new SecurityException("No authenticated user");
        }

        return auth.getAuthorities().stream()
            .findFirst()
            .map(authority -> authority.getAuthority().replace("ROLE_", ""))
            .orElseThrow(() -> new SecurityException("No role found"));
    }

    /**
     * Vérifie si l'utilisateur peut accéder à une ressource
     */
    public boolean canAccessResource(String resourceOwnerId) {
        String currentUserId = getCurrentUserId();
        String currentRole = getCurrentUserRole();

        // Admin peut tout faire
        if ("ADMIN".equals(currentRole)) {
            return true;
        }

        // Propriétaire peut accéder à ses ressources
        return currentUserId.equals(resourceOwnerId);
    }

    public boolean isTeacher() {
        return "TEACHER".equals(getCurrentUserRole());
    }

    public boolean isStudent() {
        return "STUDENT".equals(getCurrentUserRole());
    }

    public boolean isAdmin() {
        return "ADMIN".equals(getCurrentUserRole());
    }
}
