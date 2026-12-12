package be.profacile.missionfacile.rest.dto.response;

import be.profacile.missionfacile.domain.security.RoleCompte;

public record IdentiteResponse(
        Long id,
        String email,
        RoleCompte role
) {}
