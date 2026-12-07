package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.rest.dto.response.OffreValidationResponse;
import org.springframework.stereotype.Component;

@Component
public class OffreValidationMapper {
    public OffreValidationResponse toResponse(Offre offre) {
        return new OffreValidationResponse(offre.getId(), offre.getStatut().name(), offre.getGestionnaire().getId());
    }
}
