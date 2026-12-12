package be.profacile.missionfacile.security;

import be.profacile.missionfacile.domain.security.EmissionJeton;
import be.profacile.missionfacile.domain.security.IdentiteCompte;
import be.profacile.missionfacile.domain.security.JetonConnexion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class JwtEmissionServiceImpl implements EmissionJeton {
    private final JwtEncoder encoder;
    private final String issuer;
    private final String audience;
    private final long duree;

    public JwtEmissionServiceImpl(
            JwtEncoder encoder,
            @Value("${missionfacile.jwt.issuer}") String issuer,
            @Value("${missionfacile.jwt.audience}") String audience,
            @Value("${missionfacile.jwt.ttl-secondes:900}") long duree) {
        if (duree < 60 || duree > 900)
            throw new IllegalArgumentException("Durée JWT attendue entre 60 et 900 secondes");
        this.encoder = encoder;
        this.issuer = issuer;
        this.audience = audience;
        this.duree = duree;
    }

    @Override
    public JetonConnexion emettre(IdentiteCompte identite) {
        Instant maintenant = Instant.now();
        var claims =
                JwtClaimsSet.builder()
                        .issuer(issuer)
                        .audience(List.of(audience))
                        .subject(identite.email())
                        .issuedAt(maintenant)
                        .expiresAt(maintenant.plusSeconds(duree))
                        .claim("roles", List.of(identite.role().name()))
                        .build();
        String token =
                encoder.encode(
                                JwtEncoderParameters.from(
                                        JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                        .getTokenValue();
        return new JetonConnexion(token, duree);
    }
}
