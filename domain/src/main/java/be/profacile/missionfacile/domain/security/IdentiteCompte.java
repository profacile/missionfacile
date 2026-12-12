package be.profacile.missionfacile.domain.security;
public record IdentiteCompte(
        Long id,
        String email,
        RoleCompte role
) { }
