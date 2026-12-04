package be.profacile.missionfacile.domain.repository;

import be.profacile.missionfacile.domain.model.Gestionnaire;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GestionnaireRepository extends JpaRepository<Gestionnaire, Long> {
    Optional<Gestionnaire> findByEmail(String email);
}
