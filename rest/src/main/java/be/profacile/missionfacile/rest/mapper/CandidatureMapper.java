package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Candidature;
import be.profacile.missionfacile.rest.dto.response.CandidatureResponse;
import org.springframework.stereotype.Component;

@Component
public class CandidatureMapper {
    public CandidatureResponse toResponse(Candidature candidature) {
        return new CandidatureResponse(
            candidature.getId(),
            candidature.getMessage(),
            candidature.getDateCandidature(),
            candidature.getStatut(),
            candidature.getOffre().getId(),
            candidature.getOffre().getTitre(),
            candidature.getConsultant().getId(),
            candidature.getConsultant().getNom()
        );
    }
}
