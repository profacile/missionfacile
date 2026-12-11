package be.profacile.missionfacile.domain.repository;

import be.profacile.missionfacile.domain.model.Candidature;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Bernard — compléter le repository Spring Data selon le contrat de test. */
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByOffreId(Long offreId);

    List<Candidature> findByConsultantId(Long consultantId);

    List<Candidature> findByOffreEntrepriseId(Long entrepriseId);

    boolean existsByOffreIdAndConsultantId(Long offreId, Long consultantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select x from Candidature x where x.id = :id")
    Optional<Candidature> findForModification(@Param("id") Long id);
}
