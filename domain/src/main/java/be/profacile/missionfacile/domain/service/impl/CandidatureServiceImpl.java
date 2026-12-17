package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.exception.ConflitMetierException;
import be.profacile.missionfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.missionfacile.domain.model.Candidature;
import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.domain.model.StatutCandidature;
import be.profacile.missionfacile.domain.model.StatutOffre;
import be.profacile.missionfacile.domain.repository.CandidatureRepository;
import be.profacile.missionfacile.domain.repository.ConsultantRepository;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import be.profacile.missionfacile.domain.repository.OffreRepository;
import be.profacile.missionfacile.domain.service.CandidatureService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class CandidatureServiceImpl implements CandidatureService {
    private final CandidatureRepository candidatures;
    private final ConsultantRepository consultants;
    private final OffreRepository offres;
    private final EntrepriseRepository entreprises;

    public CandidatureServiceImpl(
            CandidatureRepository candidatures,
            ConsultantRepository consultants,
            OffreRepository offres,
            EntrepriseRepository entreprises) {
        this.candidatures = candidatures;
        this.consultants = consultants;
        this.offres = offres;
        this.entreprises = entreprises;
    }

    // UML : UC candidature / états offre PUBLIEE et candidature RECUE.
    @Override
    @Transactional
    public Candidature postuler(Long offreId, String message, String emailAuthentifie) {
        Consultant consultant =
                consultants
                        .findByEmail(emailAuthentifie)
                        .orElseThrow(() -> new AccesInterditException("Compte consultant requis"));
        Offre offre =
                offres.findForValidation(offreId)
                        .orElseThrow(
                                () ->
                                        new RessourceIntrouvableException(
                                                "Offre introuvable : " + offreId));
        if (offre.getStatut() != StatutOffre.PUBLIEE) {
            throw new ConflitMetierException("Cette offre n'est pas ouverte aux candidatures");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Un message de motivation est requis");
        }
        if (candidatures.existsByOffreIdAndConsultantId(offreId, consultant.getId())) {
            throw new ConflitMetierException("Une candidature existe déjà pour cette offre");
        }
        Candidature candidature = new Candidature();
        candidature.setOffre(offre);
        candidature.setConsultant(consultant);
        candidature.setMessage(message.strip());
        candidature.setDateCandidature(LocalDateTime.now());
        candidature.setStatut(StatutCandidature.RECUE);
        return candidatures.saveAndFlush(candidature);
    }

    // UML : UC suivi des candidatures / deux acteurs et périmètres.
    @Override
    public List<Candidature> rechercherAccessibles(String emailAuthentifie) {
        Optional<Consultant> consultant = consultants.findByEmail(emailAuthentifie);
        if (consultant.isPresent()) {
            return candidatures.findByConsultantId(consultant.get().getId());
        }
        Optional<Entreprise> entreprise = entreprises.findByEmail(emailAuthentifie);
        if (entreprise.isPresent()) {
            return candidatures.findByOffreEntrepriseId(entreprise.get().getId());
        }
        throw new AccesInterditException("Compte consultant ou entreprise requis");
    }

    // UML : Diagramme d’états de candidature / décision par l’entreprise propriétaire.
    @Override
    @Transactional
    public Candidature changerStatut(Long id, StatutCandidature cible, String emailAuthentifie) {
        Entreprise entreprise =
                entreprises
                        .findByEmail(emailAuthentifie)
                        .orElseThrow(() -> new AccesInterditException("Compte entreprise requis"));
        Candidature candidature =
                candidatures
                        .findForModification(id)
                        .orElseThrow(
                                () ->
                                        new RessourceIntrouvableException(
                                                "Candidature introuvable : " + id));
        if (!candidature.getOffre().getEntreprise().getId().equals(entreprise.getId())) {
            throw new AccesInterditException("Cette candidature appartient à une autre entreprise");
        }
        if (candidature.getOffre().getStatut() != StatutOffre.PUBLIEE) {
            throw new ConflitMetierException("Cette offre n'est plus ouverte aux décisions");
        }
        if (cible == null) {
            throw new IllegalArgumentException("Statut cible requis");
        }
        if (!candidature.getStatut().peutPasserA(cible)) {
            throw new ConflitMetierException(
                    "Transition de statut interdite : "
                            + candidature.getStatut()
                            + " vers "
                            + cible);
        }
        candidature.setStatut(cible);
        return candidatures.saveAndFlush(candidature);
    }
}
