package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.rest.dto.response.CompetenceResponse;
import org.springframework.stereotype.Component;

@Component
public class CompetenceMapper {
    public CompetenceResponse toResponse(Competence competence) {
        return new CompetenceResponse(competence.getId(), competence.getLibelle());
    }
}