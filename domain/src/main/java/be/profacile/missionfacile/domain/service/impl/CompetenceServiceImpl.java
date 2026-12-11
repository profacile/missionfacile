package be.profacile.missionfacile.domain.service.impl;

import static be.profacile.missionfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.missionfacile.domain.exception.*;
import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.domain.repository.CompetenceRepository;
import be.profacile.missionfacile.domain.service.CompetenceService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class CompetenceServiceImpl implements CompetenceService {
    private final CompetenceRepository competences;

    public CompetenceServiceImpl(CompetenceRepository competences) {
        this.competences = competences;
    }

    // UML : UC rechercher les compétences / référentiel partagé.
    @Override
    public List<Competence> rechercher(String libelle) {
        if (libelle == null || libelle.isBlank()) return competences.findAll();
        return competences
                .findByLibelleIgnoreCase(texte(libelle, 80))
                .map(List::of)
                .orElse(List.of());
    }
}
