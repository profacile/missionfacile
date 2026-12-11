package be.profacile.missionfacile.domain.repository;

import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.domain.model.StatutOffre;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Amandine — compléter le repository Spring Data selon le contrat de test. */
public interface OffreRepository extends JpaRepository<Offre, Long> {
    // Sérialise deux validations concurrentes au sein de la transaction du service.
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "competences")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Offre o where o.id = :id")
    Optional<Offre> findForValidation(@Param("id") Long id);

    // Offres d'un statut donné (ex. EN_VALIDATION pour le gestionnaire, PUBLIEE pour les
    // consultants)
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "competences")
    List<Offre> findByStatut(StatutOffre statut);

    // « Mes offres » d'une entreprise
    List<Offre> findByEntrepriseId(Long entrepriseId);

    // Offres publiées requérant une compétence donnée
    List<Offre> findByStatutAndCompetencesLibelleIgnoreCase(StatutOffre statut, String libelle);

    // Recherche avec filtres (UC2) : un paramètre null = filtre ignoré
    @Query(
            """
            SELECT DISTINCT o FROM Offre o
            LEFT JOIN o.competences c
            WHERE o.statut = be.profacile.missionfacile.domain.model.StatutOffre.PUBLIEE
              AND (:competence IS NULL OR LOWER(c.libelle) = LOWER(:competence))
              AND (:lieu IS NULL OR LOWER(o.lieu) LIKE LOWER(CONCAT('%', :lieu, '%')))
              AND (:tjmMin IS NULL OR o.tjmMax >= :tjmMin)
            """)
    List<Offre> rechercher(
            @Param("competence") String competence,
            @Param("lieu") String lieu,
            @Param("tjmMin") BigDecimal tjmMin);

    @Override
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "competences")
    Optional<Offre> findById(Long id);
}
