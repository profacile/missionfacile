package be.profacile.missionfacile.domain.service;

/** Commande métier : indépendante de HTTP. null signifie « conserver ». */
public record ModificationEntreprise(String nom, String numeroTva, String secteur) {
    public ModificationEntreprise {
        nom = verifier(nom); numeroTva = verifier(numeroTva); secteur = verifier(secteur);
    }
    private static String verifier(String value) {
        if (value == null) return null;
        if (value.isBlank() || value.length() > 255) throw new IllegalArgumentException("Champ vide ou trop long");
        return value.strip();
    }
}
