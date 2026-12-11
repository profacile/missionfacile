package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.rest.dto.response.ConsultantResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConsultantMapper {
    public ConsultantResponse toResponse(Consultant consultant) {
        List<String> competences = consultant.getCompetences().stream()
            .map(Competence::getLibelle)
            .sorted()
            .toList();
        return new ConsultantResponse(
            consultant.getId(),
            consultant.getEmail(),
            consultant.getNom(),
            consultant.getPrenom(),
            consultant.getTjm(),
            consultant.getDisponibleLe(),
            competences
        );
    }
}
