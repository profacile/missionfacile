package be.profacile.missionfacile.security;

import be.profacile.missionfacile.domain.security.VerificationMotDePasse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class MotsDePasseConfiguration {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    VerificationMotDePasse verificationMotDePasse(PasswordEncoder encoder) {
        String leurre = encoder.encode(java.util.UUID.randomUUID().toString());
        return (clair, hash) -> {
            boolean exploitable = hash != null && hash.matches("\\$2[aby]\\$[0-9]{2}\\$.{53}");
            boolean resultat = encoder.matches(clair, exploitable ? hash : leurre);
            return exploitable && resultat;
        };
    }
}
