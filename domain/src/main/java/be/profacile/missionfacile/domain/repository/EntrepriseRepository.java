package be.profacile.missionfacile.domain.repository;

import be.profacile.missionfacile.domain.model.Entreprise;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {
    Optional<Entreprise> findByNumeroTva(String numeroTva);
    Optional<Entreprise> findByEmail(String email);
    boolean existsByNumeroTvaAndIdNot(String numeroTva, Long id);
}
