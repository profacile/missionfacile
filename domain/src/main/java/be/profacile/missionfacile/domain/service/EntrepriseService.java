package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class EntrepriseService {

    private final EntrepriseRepository repository;

    public EntrepriseService(EntrepriseRepository repository) {
        this.repository = repository;
    }

    public Entreprise creer(Entreprise e) {
        boolean emailPris = repository.findAll().stream()
                .anyMatch(x -> x.getEmail().equalsIgnoreCase(e.getEmail()));
        if (emailPris) {
            throw new IllegalArgumentException("Email deja utilise");
        }
        e.setDateInscription(LocalDateTime.now());
        return repository.save(e);
    }

    @Transactional(readOnly = true)
    public Entreprise getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entreprise introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public List<Entreprise> lister() {
        return repository.findAll();
    }

    public Entreprise modifier(Long id, Entreprise maj) {
        Entreprise e = getById(id);
        e.setNom(maj.getNom());
        e.setNumeroTva(maj.getNumeroTva());
        e.setSecteur(maj.getSecteur());
        return repository.save(e);
    }
}