package be.smc.education.profacile.consultingservice.core.service;

/**
 * Service pour la validation des tokens JWT dans le microservice Course
 */
public interface JwtService {

    String extractUsername(String token);
    String extractUserId(String token);
    String extractRole(String token);
    boolean isTokenValid(String token);
    boolean isTokenExpired(String token);
    String extractClaim(String token, String claimName);

}