package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.dto.request.EntreprisePatchRequest;
import be.profacile.missionfacile.domain.service.*;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import be.profacile.missionfacile.domain.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EntrepriseServiceImpl implements EntrepriseService {
    private final EntrepriseRepository entreprises;
    public EntrepriseServiceImpl(EntrepriseRepository entreprises) { this.entreprises = entreprises; }

    @Override
    public Entreprise consulter(Long id, String emailAuthentifie) {
        // L'identité vient de l'authentification, jamais d'un champ JSON fourni par le client.
        Entreprise acteur = entreprises.findByEmail(emailAuthentifie)
            .orElseThrow(() -> new AccesInterditException("Compte entreprise requis"));
        if (!acteur.getId().equals(id)) throw new AccesInterditException("Ce profil appartient à une autre entreprise");
        return acteur;
    }

    @Transactional
    @Override
    public Entreprise modifier(Long id, String emailAuthentifie, EntreprisePatchRequest request) {
        Entreprise entreprise = consulter(id, emailAuthentifie);
        if (request.numeroTva() != null && entreprises.existsByNumeroTvaAndIdNot(request.numeroTva(), id)) {
            throw new ConflitMetierException("Ce numéro de TVA est déjà utilisé");
        }
        if (request.nom() != null) entreprise.setNom(request.nom());
        if (request.numeroTva() != null) entreprise.setNumeroTva(request.numeroTva());
        if (request.secteur() != null) entreprise.setSecteur(request.secteur());
        // saveAndFlush rend la violation d'unicité concurrente observable avant de retourner la réponse.
        return entreprises.saveAndFlush(entreprise);
    }
}
