package be.smc.education.profacile.consultingservice.rest.controller;

import be.smc.education.profacile.consultingservice.core.dto.request.CreateMissionApplicationRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateMissionApplicationRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.ApiResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionApplicationResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.PageResponse;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import be.smc.education.profacile.consultingservice.core.service.MissionApplicationService;
import be.smc.education.profacile.consultingservice.rest.mapper.MissionApplicationMapper;
import be.smc.education.profacile.consultingservice.security.CanAccessResource;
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
 * REST controller for managing mission applications
 */
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Mission Applications", description = "API for managing consultant applications to missions")
@SecurityRequirement(name = "bearerAuth")
public class MissionApplicationController {

    private final MissionApplicationService missionApplicationService;
    private final SecurityService securityService;
    private final MissionApplicationMapper missionApplicationMapper;

    // ========================================
    // APPLICATION MANAGEMENT
    // ========================================

    @Operation(summary = "Apply to a mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Application created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Already applied")
    })
    @PostMapping("/missions/{missionId}/apply")
    @IsConsultant
    public ResponseEntity<ApiResponse<MissionApplicationResponse>> applyToMission(
            @PathVariable UUID missionId,
            @Valid @RequestBody CreateMissionApplicationRequest request,
            Authentication authentication) {

        log.info("Applying to mission: {}", missionId);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        // Check if consultant can apply
        if (!missionApplicationService.canConsultantApply(consultantId, missionId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("Cannot apply to this mission"));
        }

        MissionApplication application = missionApplicationService.applyToMission(
                missionId, consultantId, request.getCoverMessage());

        // Update additional fields from request
        MissionApplication entity = missionApplicationMapper.toEntity(request);
        entity.setId(application.getId());
        entity.setMotivation(request.getMotivation());
        entity.setRelevantExperience(request.getRelevantExperience());
        entity.setRateType(request.getRateType());
        entity.setProposedRate(request.getProposedRate());
        entity.setCurrency(request.getCurrency());
        entity.setAvailableFrom(request.getAvailableFrom());
        entity.setNoticePeriodDays(request.getNoticePeriodDays());
        entity.setCvUrl(request.getCvUrl());
        entity.setPortfolioUrl(request.getPortfolioUrl());

        MissionApplication updatedApplication = missionApplicationService.updateApplication(
                application.getId(), consultantId, request.getCoverMessage());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(missionApplicationMapper.toResponse(updatedApplication),
                        "Application submitted successfully"));
    }

    @Operation(summary = "Get application by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Application not found")
    })
    @GetMapping("/{applicationId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<MissionApplicationResponse>> getApplicationById(
            @PathVariable UUID applicationId) {

        log.debug("Fetching application by ID: {}", applicationId);

        return missionApplicationService.getApplicationById(applicationId)
                .map(application -> ResponseEntity.ok(
                        ApiResponse.success(missionApplicationMapper.toResponse(application))))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update an application")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{applicationId}")
    @IsConsultant
    public ResponseEntity<ApiResponse<MissionApplicationResponse>> updateApplication(
            @PathVariable UUID applicationId,
            @Valid @RequestBody UpdateMissionApplicationRequest request,
            Authentication authentication) {

        log.info("Updating application: {}", applicationId);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        MissionApplication existingApplication = missionApplicationService.getApplicationById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        MissionApplication updatedApplication = missionApplicationMapper.updateEntity(
                existingApplication, request);

        MissionApplication result = missionApplicationService.updateApplication(
                applicationId, consultantId, updatedApplication.getCoverMessage());

        return ResponseEntity.ok(ApiResponse.success(
                missionApplicationMapper.toResponse(result),
                "Application updated successfully"));
    }

    @Operation(summary = "Withdraw an application")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application withdrawn"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{applicationId}/withdraw")
    @IsConsultant
    public ResponseEntity<ApiResponse<Void>> withdrawApplication(
            @PathVariable UUID applicationId,
            Authentication authentication) {

        log.info("Withdrawing application: {}", applicationId);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        missionApplicationService.withdrawApplication(applicationId, consultantId);

        return ResponseEntity.ok(ApiResponse.success(null, "Application withdrawn successfully"));
    }

    // ========================================
    // APPLICATION REVIEW (CLIENT)
    // ========================================

    @Operation(summary = "Shortlist an application")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application shortlisted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{applicationId}/shortlist")
    @IsClient
    public ResponseEntity<ApiResponse<MissionApplicationResponse>> shortlistApplication(
            @PathVariable UUID applicationId,
            Authentication authentication) {

        log.info("Shortlisting application: {}", applicationId);

        String currentUserId = securityService.getCurrentUserId();
        UUID reviewerId = UUID.fromString(currentUserId);

        MissionApplication shortlisted = missionApplicationService.shortlistApplication(
                applicationId, reviewerId);

        return ResponseEntity.ok(ApiResponse.success(
                missionApplicationMapper.toResponse(shortlisted),
                "Application shortlisted successfully"));
    }

    @Operation(summary = "Accept an application")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application accepted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{applicationId}/accept")
    @IsClient
    public ResponseEntity<ApiResponse<MissionApplicationResponse>> acceptApplication(
            @PathVariable UUID applicationId,
            @RequestParam(required = false) String notes,
            Authentication authentication) {

        log.info("Accepting application: {}", applicationId);

        String currentUserId = securityService.getCurrentUserId();
        UUID reviewerId = UUID.fromString(currentUserId);

        MissionApplication accepted = missionApplicationService.acceptApplication(
                applicationId, reviewerId, notes);

        return ResponseEntity.ok(ApiResponse.success(
                missionApplicationMapper.toResponse(accepted),
                "Application accepted successfully"));
    }

    @Operation(summary = "Reject an application")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application rejected"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{applicationId}/reject")
    @IsClient
    public ResponseEntity<ApiResponse<MissionApplicationResponse>> rejectApplication(
            @PathVariable UUID applicationId,
            @RequestParam String reason,
            Authentication authentication) {

        log.info("Rejecting application: {}", applicationId);

        String currentUserId = securityService.getCurrentUserId();
        UUID reviewerId = UUID.fromString(currentUserId);

        MissionApplication rejected = missionApplicationService.rejectApplication(
                applicationId, reviewerId, reason);

        return ResponseEntity.ok(ApiResponse.success(
                missionApplicationMapper.toResponse(rejected),
                "Application rejected successfully"));
    }

    // ========================================
    // QUERIES
    // ========================================

    @Operation(summary = "Get my applications (consultant)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Applications retrieved")
    })
    @GetMapping("/my-applications")
    @IsConsultant
    public ResponseEntity<ApiResponse<PageResponse<MissionApplicationResponse>>> getMyApplications(
            @RequestParam(required = false) MissionApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Fetching my applications");

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<MissionApplication> results;
        if (status != null) {
            results = missionApplicationService.getConsultantApplicationsByStatus(
                    consultantId, status, pageable);
        } else {
            results = missionApplicationService.getConsultantApplications(consultantId, pageable);
        }

        PageResponse<MissionApplicationResponse> response = PageResponse.<MissionApplicationResponse>builder()
                .content(missionApplicationMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get applications for mission (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Applications retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/missions/{missionId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<PageResponse<MissionApplicationResponse>>> getApplicationsForMission(
            @PathVariable UUID missionId,
            @RequestParam(required = false) MissionApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Fetching applications for mission: {}", missionId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<MissionApplication> results;
        if (status != null) {
            results = missionApplicationService.getApplicationsForMissionByStatus(
                    missionId, status, pageable);
        } else {
            results = missionApplicationService.getApplicationsForMission(missionId, pageable);
        }

        PageResponse<MissionApplicationResponse> response = PageResponse.<MissionApplicationResponse>builder()
                .content(missionApplicationMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get pending applications (admin)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pending applications retrieved")
    })
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<PageResponse<MissionApplicationResponse>>> getPendingApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("Fetching pending applications");

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<MissionApplication> results = missionApplicationService.getPendingApplications(pageable);

        PageResponse<MissionApplicationResponse> response = PageResponse.<MissionApplicationResponse>builder()
                .content(missionApplicationMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ========================================
    // STATISTICS
    // ========================================

    @Operation(summary = "Get my application statistics (consultant)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Statistics retrieved")
    })
    @GetMapping("/my-stats")
    @IsConsultant
    public ResponseEntity<ApiResponse<ApplicationStatsResponse>> getMyStats(
            Authentication authentication) {

        log.debug("Fetching my application statistics");

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Long totalApplications = missionApplicationService.countConsultantApplications(consultantId);
        Double acceptanceRate = missionApplicationService.getConsultantAcceptanceRate(consultantId);

        ApplicationStatsResponse stats = ApplicationStatsResponse.builder()
                .consultantId(consultantId)
                .totalApplications(totalApplications)
                .acceptanceRate(acceptanceRate)
                .build();

        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    // ========================================
    // PRIVATE UTILITIES
    // ========================================

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class ApplicationStatsResponse {
        private UUID consultantId;
        private Long totalApplications;
        private Double acceptanceRate;
    }
}