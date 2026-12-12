package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.repository.CompetenceRepository;
import be.profacile.missionfacile.domain.repository.ConsultantRepository;
import be.profacile.missionfacile.domain.service.ConsultantService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class ConsultantServiceImpl implements ConsultantService {
    private final ConsultantRepository consultants;
    private final CompetenceRepository competences;

    public ConsultantServiceImpl(
            ConsultantRepository consultants, CompetenceRepository competences) {
        this.consultants = consultants;
        this.competences = competences;
    }

    // UML : UC consulter son profil consultant.
    @Override
    public Consultant consulterMonProfil(String emailAuthentifie) {
        return consultants
                .findByEmail(emailAuthentifie)
                .orElseThrow(() -> new AccesInterditException("Compte consultant requis"));
    }

    // UML : Activité mise à jour du profil / relations compétences.
    @Override
    @Transactional
    public Consultant modifierMonProfil(
            Consultant donnees, Set<Long> competenceIds, String emailAuthentifie) {
        Consultant consultant = consulterMonProfil(emailAuthentifie);
        if (donnees == null) throw new IllegalArgumentException("Modifications requises");
        String nom = normaliser(donnees.getNom());
        String prenom = normaliser(donnees.getPrenom());
        BigDecimal tjm = donnees.getTjm();
        if (tjm != null
                && (tjm.signum() < 0 || tjm.scale() > 2 || tjm.precision() - tjm.scale() > 36)) {
            throw new IllegalArgumentException("Le TJM ne peut pas être négatif");
        }
        LocalDate disponibleLe = donnees.getDisponibleLe();
        Set<Competence> competencesChargees = null;
        if (competenceIds != null) {
            competencesChargees = new HashSet<>();
            for (Long competenceId : competenceIds) {
                competencesChargees.add(
                        competences
                                .findById(competenceId)
                                .orElseThrow(
                                        () ->
                                                new RessourceIntrouvableException(
                                                        "Compétence introuvable : "
                                                                + competenceId)));
            }
        }
        if (nom != null) consultant.setNom(nom);
        if (prenom != null) consultant.setPrenom(prenom);
        if (tjm != null) consultant.setTjm(tjm);
        if (disponibleLe != null) consultant.setDisponibleLe(disponibleLe);
        if (competencesChargees != null) consultant.setCompetences(competencesChargees);
        return consultants.saveAndFlush(consultant);
    }

    private static String normaliser(String valeur) {
        if (valeur == null) return null;
        if (valeur.isBlank() || valeur.length() > 255)
            throw new IllegalArgumentException("Champ vide");
        return valeur.strip();
    }
}
