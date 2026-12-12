package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Absence ou null : conserver la valeur. Un champ présent ne peut pas être blanc. */
public record EntreprisePatchRequest(
        @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*", message = "ne doit pas être blanc")
                String nom,
        @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*", message = "ne doit pas être blanc")
                String numeroTva,
        @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*", message = "ne doit pas être blanc")
                String secteur
) {
    public EntreprisePatchRequest {
        nom = verifier(nom);
        numeroTva = verifier(numeroTva);
        secteur = verifier(secteur);
    }

    private static String verifier(String value) {
        if (value == null) return null;
        if (value.isBlank() || value.length() > 255)
            throw new IllegalArgumentException("Champ vide ou trop long");
        return value.strip();
    }
}
