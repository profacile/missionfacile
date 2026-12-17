package be.profacile.missionfacile.domain.service.impl;

import static be.profacile.missionfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.domain.repository.CompetenceRepository;
import be.profacile.missionfacile.domain.service.CompetenceService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class CompetenceServiceImpl implements CompetenceService {
    private final CompetenceRepository competences;

    public CompetenceServiceImpl(CompetenceRepository competences) {
        this.competences = competences;
    }

    // UML : UC rechercher les compétences / référentiel partagé.
    @Override
    public List<Competence> rechercher(String libelle) {
        if (libelle == null || libelle.isBlank())
            return competences.findAll().stream()
                    .sorted(
                            Comparator.comparing(
                                    Competence::getLibelle, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        String normalise = texte(libelle, 100).replaceAll("\\s+", " ");
        return competences.findByLibelleIgnoreCase(normalise).map(List::of).orElse(List.of());
    }
}
