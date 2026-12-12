package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.rest.dto.response.CompetenceResponse;
import org.springframework.stereotype.Component;

@Component
public class CompetenceMapper {
    public CompetenceResponse toResponse(Competence entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new CompetenceResponse(entity.getId(), entity.getLibelle());
    }
}
