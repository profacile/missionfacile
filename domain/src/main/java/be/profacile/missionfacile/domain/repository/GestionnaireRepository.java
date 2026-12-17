package be.profacile.missionfacile.domain.repository;

import be.profacile.missionfacile.domain.model.Gestionnaire;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GestionnaireRepository extends JpaRepository<Gestionnaire, Long> {

    Optional<Gestionnaire> findByEmail(String email);
}
