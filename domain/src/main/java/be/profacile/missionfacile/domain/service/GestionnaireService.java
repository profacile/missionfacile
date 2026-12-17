package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Gestionnaire;
import be.profacile.missionfacile.domain.repository.GestionnaireRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class GestionnaireService {

    private final GestionnaireRepository repository;

    public GestionnaireService(GestionnaireRepository repository) {
        this.repository = repository;
    }

    public Gestionnaire creer(Gestionnaire g) {
        boolean emailPris = repository.findAll().stream()
                .anyMatch(x -> x.getEmail().equalsIgnoreCase(g.getEmail()));
        if (emailPris) {
            throw new IllegalArgumentException("Email deja utilise");
        }
        g.setDateInscription(LocalDateTime.now());
        return repository.save(g);
    }

    @Transactional(readOnly = true)
    public Gestionnaire getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Gestionnaire introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public List<Gestionnaire> lister() {
        return repository.findAll();
    }
}