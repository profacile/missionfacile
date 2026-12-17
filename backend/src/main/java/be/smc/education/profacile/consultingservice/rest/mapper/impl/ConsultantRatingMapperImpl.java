package be.smc.education.profacile.consultingservice.rest.mapper.impl;


import be.smc.education.profacile.consultingservice.core.dto.request.CreateConsultantRatingRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateConsultantRatingRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.ConsultantRatingResponse;
import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import be.smc.education.profacile.consultingservice.rest.mapper.ConsultantRatingMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ConsultantRatingMapperImpl implements ConsultantRatingMapper {
    
    public ConsultantRating toEntity(CreateConsultantRatingRequest request) {
        return ConsultantRating.builder()
                .missionId(request.getMissionId())
                .consultantId(request.getConsultantId())
                .rating(request.getRating())
                .title(request.getTitle())
                .comment(request.getComment())
                .build();
    }
    
    public ConsultantRating toEntity(UpdateConsultantRatingRequest request) {
        return ConsultantRating.builder()
                .rating(request.getRating())
                .title(request.getTitle())
                .comment(request.getComment())
                .build();
    }
    
    public ConsultantRatingResponse toResponse(ConsultantRating rating) {
        return ConsultantRatingResponse.builder()
                .id(rating.getId())
                .missionId(rating.getMissionId())
                .consultantId(rating.getConsultantId())
                .clientId(rating.getClientId())
                .rating(rating.getRating())
                .title(rating.getTitle())
                .comment(rating.getComment())
                .consultantResponse(rating.getConsultantResponse())
                .helpfulVotes(rating.getHelpfulVotes())
                .published(rating.isPublished())
                .createdAt(rating.getCreatedAt())
                .updatedAt(rating.getUpdatedAt())
                .respondedAt(rating.getRespondedAt())
                .build();
    }
    
    public List<ConsultantRatingResponse> toResponseList(List<ConsultantRating> ratings) {
        return ratings.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}