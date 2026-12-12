package be.profacile.missionfacile.domain.model;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class StatutCandidatureTest {

    private static final Map<StatutCandidature, Set<StatutCandidature>> TRANSITIONS_AUTORISEES = Map.of(
        StatutCandidature.RECUE, EnumSet.of(StatutCandidature.PRESELECTIONNEE, StatutCandidature.REFUSEE),
        StatutCandidature.PRESELECTIONNEE, EnumSet.of(StatutCandidature.RETENUE, StatutCandidature.REFUSEE),
        StatutCandidature.RETENUE, EnumSet.noneOf(StatutCandidature.class),
        StatutCandidature.REFUSEE, EnumSet.noneOf(StatutCandidature.class)
    );

    @Test
    void verifieToutesLesTransitionsDuContrat() {
        for (StatutCandidature origine : StatutCandidature.values()) {
            for (StatutCandidature cible : StatutCandidature.values()) {
                boolean attendu = TRANSITIONS_AUTORISEES.get(origine).contains(cible);
                assertEquals(attendu, origine.peutPasserA(cible), () -> origine + " -> " + cible);
            }
        }
    }

    @Test
    void retenueEtRefuseeSontDesEtatsFinaux() {
        for (StatutCandidature cible : StatutCandidature.values()) {
            assertFalse(StatutCandidature.RETENUE.peutPasserA(cible));
            assertFalse(StatutCandidature.REFUSEE.peutPasserA(cible));
        }
    }
}
