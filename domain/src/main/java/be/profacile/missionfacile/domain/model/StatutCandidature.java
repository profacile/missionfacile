package be.profacile.missionfacile.domain.model;

/** Compléter les valeurs du diagramme et du contrat de test. */
public enum StatutCandidature {
    RECUE,
    PRESELECTIONNEE,
    RETENUE,
    REFUSEE;

    public boolean peutPasserA(StatutCandidature cible) {
        return switch (this) {
            case RECUE -> cible == PRESELECTIONNEE || cible == REFUSEE;
            case PRESELECTIONNEE -> cible == RETENUE || cible == REFUSEE;
            case RETENUE, REFUSEE -> false;
        };
    }
}
