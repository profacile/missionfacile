package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.exception.ConflitMetierException;
import be.profacile.missionfacile.domain.exception.RessourceIntrouvableException;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;

/** Validations communes sans accès à la base. Les repositories restent dans les services. */
final class ReglesMetier {
    private ReglesMetier() {}

    static void exiger(boolean condition, String detail) {
        if (!condition) throw new IllegalArgumentException(detail);
    }

    static void etat(boolean condition, String detail) {
        if (!condition) throw new ConflitMetierException(detail);
    }

    static String identite(String email) {
        if (email == null || email.isBlank())
            throw new AccesInterditException("Compte connecté requis");
        return email;
    }

    static Long idValide(Long id) {
        exiger(id != null && id > 0, "Identifiant positif requis");
        return id;
    }

    static String texte(String value, int max) {
        exiger(
                value != null && !value.isBlank() && value.length() <= max,
                "Champ obligatoire ou trop long");
        return value.strip();
    }

    static String facultatif(String value, int max) {
        if (value == null) return null;
        exiger(value.length() <= max, "Champ trop long");
        return value.strip();
    }

    static String emailValide(String value) {
        String email = texte(value, 150);
        exiger(email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "Email invalide");
        return email.toLowerCase(Locale.ROOT);
    }

    static void prix(BigDecimal value) {
        exiger(
                value != null
                        && value.signum() >= 0
                        && value.scale() <= 2
                        && value.precision() - value.scale() <= 8,
                "Montant positif ou nul, maximum 8 chiffres et 2 décimales");
    }

    static <T> T reference(Optional<T> value) {
        return value.orElseThrow(() -> new RessourceIntrouvableException("Référence introuvable"));
    }
}
