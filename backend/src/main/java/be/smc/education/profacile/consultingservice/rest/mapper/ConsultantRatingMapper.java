package be.smc.education.profacile.consultingservice.rest.mapper;

import be.smc.education.profacile.consultingservice.core.dto.request.CreateConsultantRatingRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateConsultantRatingRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.ConsultantRatingResponse;
import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public interface ConsultantRatingMapper {
    
     ConsultantRating toEntity(CreateConsultantRatingRequest request) ;
    
     ConsultantRating toEntity(UpdateConsultantRatingRequest request) ;
    
     ConsultantRatingResponse toResponse(ConsultantRating rating) ;
    
     List<ConsultantRatingResponse> toResponseList(List<ConsultantRating> ratings);
}