package be.smc.education.profacile.consultingservice.rest.controller;

import be.smc.education.profacile.consultingservice.core.dto.records.ConsultantRatingStatsResponse;
import be.smc.education.profacile.consultingservice.core.dto.request.CreateConsultantRatingRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateConsultantRatingRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.ApiResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.ConsultantRatingResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.PageResponse;
import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import be.smc.education.profacile.consultingservice.core.service.ConsultantRatingService;
import be.smc.education.profacile.consultingservice.rest.mapper.ConsultantRatingMapper;
import be.smc.education.profacile.consultingservice.security.IsClient;
import be.smc.education.profacile.consultingservice.security.IsConsultant;
import be.smc.education.profacile.consultingservice.security.SecurityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing consultant ratings
 */
@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consultant Ratings", description = "API for managing consultant ratings and reviews")
@SecurityRequirement(name = "bearerAuth")
public class ConsultantRatingController {

    private final ConsultantRatingService consultantRatingService;
    private final SecurityService securityService;
    private final ConsultantRatingMapper consultantRatingMapper;

    // ========================================
    // RATING MANAGEMENT
    // ========================================

    @Operation(summary = "Create a new rating")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Rating created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Rating already exists")
    })
    @PostMapping
    @IsClient
    public ResponseEntity<ApiResponse<ConsultantRatingResponse>> createRating(
            @Valid @RequestBody CreateConsultantRatingRequest request,
            Authentication authentication) {

        log.info("Creating rating for mission: {}", request.getMissionId());

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        if (!consultantRatingService.canClientRateMission(clientId, request.getMissionId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You cannot rate this mission"));
        }

        ConsultantRating rating = consultantRatingMapper.toEntity(request);
        ConsultantRating createdRating = consultantRatingService.createRating(rating, clientId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(consultantRatingMapper.toResponse(createdRating),
                        "Rating created successfully"));
    }

    @Operation(summary = "Get rating by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rating found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Rating not found")
    })
    @GetMapping("/{ratingId}")
    public ResponseEntity<ApiResponse<ConsultantRatingResponse>> getRatingById(
            @PathVariable UUID ratingId) {

        log.debug("Fetching rating by ID: {}", ratingId);

        return consultantRatingService.getRatingById(ratingId)
                .map(rating -> ResponseEntity.ok(ApiResponse.success(consultantRatingMapper.toResponse(rating))))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update a rating")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rating updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Rating not found")
    })
    @PutMapping("/{ratingId}")
    @IsClient
    public ResponseEntity<ApiResponse<ConsultantRatingResponse>> updateRating(
            @PathVariable UUID ratingId,
            @Valid @RequestBody UpdateConsultantRatingRequest request,
            Authentication authentication) {

        log.info("Updating rating: {}", ratingId);

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        ConsultantRating updatedRating = consultantRatingMapper.toEntity(request);
        ConsultantRating result = consultantRatingService.updateRating(ratingId, updatedRating, clientId);

        return ResponseEntity.ok(ApiResponse.success(consultantRatingMapper.toResponse(result),
                "Rating updated successfully"));
    }

    @Operation(summary = "Delete a rating")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rating deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @DeleteMapping("/{ratingId}")
    @IsClient
    public ResponseEntity<ApiResponse<Void>> deleteRating(
            @PathVariable UUID ratingId,
            Authentication authentication) {

        log.info("Deleting rating: {}", ratingId);

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        consultantRatingService.deleteRating(ratingId, clientId);

        return ResponseEntity.ok(ApiResponse.success(null, "Rating deleted successfully"));
    }

    // ========================================
    // QUERIES
    // ========================================

    @Operation(summary = "Get ratings for mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Ratings retrieved")
    })
    @GetMapping("/mission/{missionId}")
    public ResponseEntity<ApiResponse<PageResponse<ConsultantRatingResponse>>> getRatingsForMission(
            @PathVariable UUID missionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("Fetching ratings for mission: {}", missionId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ConsultantRating> results = consultantRatingService.getPublishedRatingsForMission(missionId, pageable);

        PageResponse<ConsultantRatingResponse> response = PageResponse.<ConsultantRatingResponse>builder()
                .content(consultantRatingMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get ratings for consultant")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Ratings retrieved")
    })
    @GetMapping("/consultant/{consultantId}")
    public ResponseEntity<ApiResponse<PageResponse<ConsultantRatingResponse>>> getRatingsForConsultant(
            @PathVariable UUID consultantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("Fetching ratings for consultant: {}", consultantId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ConsultantRating> results = consultantRatingService.getPublishedRatingsForConsultant(consultantId, pageable);

        PageResponse<ConsultantRatingResponse> response = PageResponse.<ConsultantRatingResponse>builder()
                .content(consultantRatingMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get my ratings (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "My ratings retrieved")
    })
    @GetMapping("/my-ratings")
    @IsClient
    public ResponseEntity<ApiResponse<PageResponse<ConsultantRatingResponse>>> getMyRatings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Fetching my ratings");

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ConsultantRating> results = consultantRatingService.getRatingsByClient(clientId, pageable);

        PageResponse<ConsultantRatingResponse> response = PageResponse.<ConsultantRatingResponse>builder()
                .content(consultantRatingMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ========================================
    // INTERACTIONS
    // ========================================

    @Operation(summary = "Mark rating as helpful")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Vote recorded")
    })
    @PostMapping("/{ratingId}/vote-helpful")
    public ResponseEntity<ApiResponse<Void>> voteHelpful(
            @PathVariable UUID ratingId,
            Authentication authentication) {

        log.info("Voting helpful for rating: {}", ratingId);

        String currentUserId = securityService.getCurrentUserId();
        UUID userId = UUID.fromString(currentUserId);

        consultantRatingService.voteHelpful(ratingId, userId);

        return ResponseEntity.ok(ApiResponse.success(null, "Vote recorded"));
    }

    @Operation(summary = "Add consultant response")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Response added"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{ratingId}/respond")
    @IsConsultant
    public ResponseEntity<ApiResponse<ConsultantRatingResponse>> addConsultantResponse(
            @PathVariable UUID ratingId,
            @RequestParam String response,
            Authentication authentication) {

        log.info("Adding consultant response to rating: {}", ratingId);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        ConsultantRating updatedRating = consultantRatingService.addConsultantResponse(
                ratingId, response, consultantId);

        return ResponseEntity.ok(ApiResponse.success(consultantRatingMapper.toResponse(updatedRating),
                "Response added successfully"));
    }

    @Operation(summary = "Publish a rating")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rating published"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{ratingId}/publish")
    @IsClient
    public ResponseEntity<ApiResponse<ConsultantRatingResponse>> publishRating(
            @PathVariable UUID ratingId,
            Authentication authentication) {

        log.info("Publishing rating: {}", ratingId);

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        ConsultantRating publishedRating = consultantRatingService.publishRating(ratingId, clientId);

        return ResponseEntity.ok(ApiResponse.success(consultantRatingMapper.toResponse(publishedRating),
                "Rating published successfully"));
    }

    @Operation(summary = "Unpublish a rating")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rating unpublished"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{ratingId}/unpublish")
    @IsClient
    public ResponseEntity<ApiResponse<ConsultantRatingResponse>> unpublishRating(
            @PathVariable UUID ratingId,
            Authentication authentication) {

        log.info("Unpublishing rating: {}", ratingId);

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        // Utiliser moderateRating avec un statut approprié
        ConsultantRating unpublishedRating = consultantRatingService.moderateRating(
                ratingId, clientId, "DRAFT", "Unpublished by client");

        return ResponseEntity.ok(ApiResponse.success(
                consultantRatingMapper.toResponse(unpublishedRating),
                "Rating unpublished successfully"));
    }
    // ========================================
    // STATISTICS
    // ========================================

    @Operation(summary = "Get consultant rating statistics")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Statistics retrieved")
    })
    @GetMapping("/consultant/{consultantId}/stats")
    public ResponseEntity<ApiResponse<ConsultantRatingStatsResponse>> getConsultantStats(
            @PathVariable UUID consultantId) {

        log.debug("Fetching rating statistics for consultant: {}", consultantId);

        var stats = consultantRatingService.getConsultantRatingStatistics(consultantId);

        ConsultantRatingStatsResponse response = ConsultantRatingStatsResponse.builder()
                .consultantId(consultantId)
                .totalRatings(stats.totalRatings())
                .averageRating(stats.averageRating())
                .avgCommunicationScore(stats.avgCommunicationScore())
                .avgProfessionalismScore(stats.avgProfessionalismScore())
                .avgExpertiseScore(stats.avgExpertiseScore())
                .avgTimelinessScore(stats.avgTimelinessScore())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

}