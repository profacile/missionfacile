package be.smc.education.profacile.consultingservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

@Component
@Slf4j
public class JwtUtils {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration}")
    private int jwtExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Génère un token JWT pour l'utilisateur
     */
    public String generateToken(String userId, String email, String role, Map<String, Object> additionalClaims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("role", role)
                .claims(additionalClaims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extrait le token de la requête HTTP
     */
    public String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * Extrait l'email (subject) du token
     */
    public String extractEmail(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getSubject();
        } catch (Exception e) {
            log.error("Error extracting email from token", e);
            return null;
        }
    }

    /**
     * Extrait l'ID utilisateur du token
     */
    public String extractUserId(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.get("userId", String.class);
        } catch (Exception e) {
            log.error("Error extracting userId from token", e);
            return null;
        }
    }

    /**
     * Extrait le rôle du token
     */
    public String extractRole(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.get("role", String.class);
        } catch (Exception e) {
            log.error("Error extracting role from token", e);
            return null;
        }
    }

    /**
     * Extrait la date d'expiration du token
     */
    public Date extractExpiration(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.error("Error extracting expiration from token", e);
            return null;
        }
    }

    /**
     * Extrait tous les claims du token
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Vérifie si le token est expiré
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expiration = extractExpiration(token);
            return expiration != null && expiration.before(new Date());
        } catch (Exception e) {
            log.debug("Error checking token expiration", e);
            return true;
        }
    }

    /**
     * Valide le token JWT
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Valide le token pour un utilisateur spécifique
     */
    public boolean validateToken(String token, String expectedEmail) {
        try {
            String tokenEmail = extractEmail(token);
            return expectedEmail.equals(tokenEmail) && !isTokenExpired(token);
        } catch (Exception e) {
            log.debug("Token validation failed for user {}: {}", expectedEmail, e.getMessage());
            return false;
        }
    }

    /**
     * Rafraîchit un token (génère un nouveau avec même claims)
     */
    public String refreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String email = claims.getSubject();
            String userId = claims.get("userId", String.class);
            String role = claims.get("role", String.class);

            // Copie les claims additionnels
            Map<String, Object> additionalClaims = Map.of(
                    "firstName", claims.getOrDefault("firstName", ""),
                    "lastName", claims.getOrDefault("lastName", ""),
                    "emailVerified", claims.getOrDefault("emailVerified", false)
            );

            return generateToken(userId, email, role, additionalClaims);
        } catch (Exception e) {
            log.error("Error refreshing token", e);
            throw new RuntimeException("Cannot refresh token", e);
        }
    }

    /**
     * Extrait les informations utilisateur du token pour logging
     */
    public String getUserInfoFromToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return String.format("User[id=%s, email=%s, role=%s]",
                    claims.get("userId"),
                    claims.getSubject(),
                    claims.get("role"));
        } catch (Exception e) {
            return "Invalid token";
        }
    }

    // Ajouter cette méthode dans JwtUtils.java

    /**
     * Extrait l'ID de la company du token (pour les utilisateurs CLIENT)
     */
    public String extractCompanyId(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.get("companyId", String.class);
        } catch (Exception e) {
            log.error("Error extracting companyId from token", e);
            return null;
        }
    }
}