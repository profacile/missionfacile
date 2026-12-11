package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.exception.ConflitMetierException;
import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import be.profacile.missionfacile.domain.service.EntrepriseService;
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
    public Entreprise modifier(Long id, String emailAuthentifie, Entreprise donnees) {
        Entreprise entreprise = consulter(id, emailAuthentifie);
        if (donnees == null) throw new IllegalArgumentException("Modifications requises");
        String nom = normaliser(donnees.getNom());
        String numeroTva = normaliser(donnees.getNumeroTva());
        String secteur = normaliser(donnees.getSecteur());
        if (numeroTva != null && entreprises.existsByNumeroTvaAndIdNot(numeroTva, id)) {
            throw new ConflitMetierException("Ce numéro de TVA est déjà utilisé");
        }
        if (nom != null) entreprise.setNom(nom);
        if (numeroTva != null) entreprise.setNumeroTva(numeroTva);
        if (secteur != null) entreprise.setSecteur(secteur);
        // saveAndFlush rend la violation d'unicité concurrente observable avant de retourner la réponse.
        return entreprises.saveAndFlush(entreprise);
    }
    private static String normaliser(String valeur) {
        if (valeur == null) return null;
        if (valeur.isBlank() || valeur.length() > 255) throw new IllegalArgumentException("Champ vide ou trop long");
        return valeur.strip();
    }
}
