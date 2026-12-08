package be.profacile.missionfacile.domain.repository;

import be.profacile.missionfacile.domain.model.Entreprise;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Optional<Entreprise> findByNumeroTva(String numeroTva);
}S