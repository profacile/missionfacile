package be.profacile.missionfacile.local;

import be.profacile.missionfacile.domain.service.InitialisationLocaleService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;

@Configuration
@Profile("local")
public class DonneesLocales {
    @Bean
    ApplicationRunner initialiserComptes(
            InitialisationLocaleService service,
            PasswordEncoder encoder,
            @Value("${missionfacile.demo.mot-de-passe}") String motDePasse) {
        int longueur = motDePasse.getBytes(StandardCharsets.UTF_8).length;
        if (longueur < 12 || longueur > 72)
            throw new IllegalArgumentException(
                    "MISSIONFACILE_DEMO_PASSWORD doit contenir entre 12 et 72 octets");
        return args -> service.initialiser(encoder.encode(motDePasse));
    }
}
