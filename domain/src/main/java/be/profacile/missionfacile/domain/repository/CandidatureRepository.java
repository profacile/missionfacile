package be.profacile.missionfacile.domain.repository;

import be.profacile.missionfacile.domain.model.Candidature;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Bernard — compléter le repository Spring Data selon le contrat de test. */
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByOffreId(Long offreId);

    List<Candidature> findByConsultantId(Long consultantId);

    List<Candidature> findByOffreEntrepriseId(Long entrepriseId);

    boolean existsByOffreIdAndConsultantId(Long offreId, Long consultantId);

    @org.springframework.data.jpa.repository.Lock(
            jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select x from Candidature x where x.id = :id")
    java.util.Optional<Candidature> findForModification(
            @org.springframework.data.repository.query.Param("id") Long id);
}
