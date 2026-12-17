package be.smc.education.profacile.consultingservice.rest.controller;

import be.smc.education.profacile.consultingservice.core.dto.request.*;
import be.smc.education.profacile.consultingservice.core.dto.response.ApiResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionApplicationResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.PageResponse;
import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.service.MissionApplicationService;
import be.smc.education.profacile.consultingservice.core.service.MissionService;
import be.smc.education.profacile.consultingservice.rest.mapper.MissionApplicationMapper;
import be.smc.education.profacile.consultingservice.rest.mapper.MissionMapper;
import be.smc.education.profacile.consultingservice.security.CanAccessResource;
import be.smc.education.profacile.consultingservice.security.IsClient;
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
 * REST controller for managing IT consulting missions
 */
@RestController
@RequestMapping("/api/missions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Missions", description = "API for managing IT consulting missions")
@SecurityRequirement(name = "bearerAuth")
public class MissionController {

    private final MissionService missionService;
    private final MissionApplicationService missionApplicationService;
    private final SecurityService securityService;
    private final MissionMapper missionMapper;
    private final MissionApplicationMapper missionApplicationMapper;

    // ========================================
    // MISSION MANAGEMENT
    // ========================================

    @Operation(summary = "Create a new mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Mission created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    @PostMapping
    @IsClient
    public ResponseEntity<ApiResponse<MissionResponse>> createMission(
            @Valid @RequestBody CreateMissionRequest request,
            Authentication authentication) {

        log.info("Creating mission: {}", request.getTitle());

        String currentUserId = securityService.getCurrentUserId();
        Mission mission = missionMapper.toEntity(request);

        Mission createdMission = missionService.createMission(mission, UUID.fromString(currentUserId));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(missionMapper.toResponse(createdMission),
                        "Mission created successfully"));
    }

    @Operation(summary = "Get mission by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mission found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mission not found")
    })
    @GetMapping("/{missionId}")
    public ResponseEntity<ApiResponse<MissionResponse>> getMissionById(@PathVariable UUID missionId) {

        log.debug("Fetching mission by ID: {}", missionId);

        return missionService.getMissionById(missionId)
                .map(mission -> {
                    // Increment view count
                    missionService.incrementViewCount(missionId);
                    return ResponseEntity.ok(ApiResponse.success(missionMapper.toResponse(mission)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update a mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mission updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mission not found")
    })
    @PutMapping("/{missionId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<MissionResponse>> updateMission(
            @PathVariable UUID missionId,
            @Valid @RequestBody UpdateMissionRequest request,
            Authentication authentication) {

        log.info("Updating mission: {}", missionId);

        String currentUserId = securityService.getCurrentUserId();

        Mission existingMission = missionService.getMissionById(missionId)
                .orElseThrow(() -> new RuntimeException("Mission not found"));

        Mission updatedMission = missionMapper.updateEntity(existingMission, request);

        Mission result = missionService.updateMission(missionId, updatedMission,
                UUID.fromString(currentUserId));

        return ResponseEntity.ok(ApiResponse.success(missionMapper.toResponse(result),
                "Mission updated successfully"));
    }

    @Operation(summary = "Delete a mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mission deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mission not found")
    })
    @DeleteMapping("/{missionId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<Void>> deleteMission(
            @PathVariable UUID missionId,
            Authentication authentication) {

        log.info("Deleting mission: {}", missionId);

        String currentUserId = securityService.getCurrentUserId();
        missionService.deleteMission(missionId, UUID.fromString(currentUserId));

        return ResponseEntity.ok(ApiResponse.success(null, "Mission deleted successfully"));
    }

    // ========================================
    // MISSION WORKFLOW
    // ========================================

    @Operation(summary = "Publish a mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mission published"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Mission cannot be published"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{missionId}/publish")
    @CanAccessResource
    public ResponseEntity<ApiResponse<MissionResponse>> publishMission(
            @PathVariable UUID missionId,
            Authentication authentication) {

        log.info("Publishing mission: {}", missionId);

        String currentUserId = securityService.getCurrentUserId();
        Mission publishedMission = missionService.publishMission(missionId,
                UUID.fromString(currentUserId));

        return ResponseEntity.ok(ApiResponse.success(missionMapper.toResponse(publishedMission),
                "Mission published successfully"));
    }

    @Operation(summary = "Select a consultant for a mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Consultant selected"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid selection"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{missionId}/select-consultant")
    @CanAccessResource
    public ResponseEntity<ApiResponse<MissionResponse>> selectConsultant(
            @PathVariable UUID missionId,
            @Valid @RequestBody SelectConsultantRequest request,
            Authentication authentication) {

        log.info("Selecting consultant for mission: {}", missionId);

        String currentUserId = securityService.getCurrentUserId();

        // Correction: méthode ne prend que 3 paramètres
        Mission updatedMission = missionService.selectConsultant(
                missionId,
                request.getApplicationId(),
                UUID.fromString(currentUserId));

        return ResponseEntity.ok(ApiResponse.success(missionMapper.toResponse(updatedMission),
                "Consultant selected successfully"));
    }

    @Operation(summary = "Start a mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mission started"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{missionId}/start")
    @CanAccessResource
    public ResponseEntity<ApiResponse<MissionResponse>> startMission(
            @PathVariable UUID missionId,
            Authentication authentication) {

        log.info("Starting mission: {}", missionId);

        String currentUserId = securityService.getCurrentUserId();
        Mission startedMission = missionService.startMission(missionId,
                UUID.fromString(currentUserId));

        return ResponseEntity.ok(ApiResponse.success(missionMapper.toResponse(startedMission),
                "Mission started successfully"));
    }

    @Operation(summary = "Cancel a mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mission cancelled"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{missionId}/cancel")
    @CanAccessResource
    public ResponseEntity<ApiResponse<MissionResponse>> cancelMission(
            @PathVariable UUID missionId,
            @Valid @RequestBody CancelMissionRequest request,
            Authentication authentication) {

        log.info("Cancelling mission: {}", missionId);

        String currentUserId = securityService.getCurrentUserId();
        Mission cancelledMission = missionService.cancelMission(missionId,
                UUID.fromString(currentUserId),
                request.getReason());

        return ResponseEntity.ok(ApiResponse.success(missionMapper.toResponse(cancelledMission),
                "Mission cancelled successfully"));
    }

    @Operation(summary = "Complete a mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mission completed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{missionId}/complete")
    @CanAccessResource
    public ResponseEntity<ApiResponse<MissionResponse>> completeMission(
            @PathVariable UUID missionId,
            @Valid @RequestBody CompleteMissionRequest request,
            Authentication authentication) {

        log.info("Completing mission: {}", missionId);

        String currentUserId = securityService.getCurrentUserId();
        Mission completedMission = missionService.completeMission(missionId,
                UUID.fromString(currentUserId));

        return ResponseEntity.ok(ApiResponse.success(missionMapper.toResponse(completedMission),
                "Mission completed successfully"));
    }

    // ========================================
    // SEARCH AND FILTERING
    // ========================================

    @Operation(summary = "Get my missions (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "My missions retrieved")
    })
    @GetMapping("/my-missions")
    @IsClient
    public ResponseEntity<ApiResponse<PageResponse<MissionResponse>>> getMyMissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication) {

        log.debug("Fetching my missions");

        String currentUserId = securityService.getCurrentUserId();
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        // Correction: utiliser getCompanyMissions selon l'interface
        Page<Mission> results = missionService.getCompanyMissions(
                UUID.fromString(currentUserId), pageable);

        PageResponse<MissionResponse> response = PageResponse.<MissionResponse>builder()
                .content(missionMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get missions by status")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Missions retrieved")
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<PageResponse<MissionResponse>>> getMissionsByStatus(
            @PathVariable MissionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("Fetching missions with status: {}", status);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Mission> results = missionService.getMissionsByStatus(status, pageable);

        PageResponse<MissionResponse> response = PageResponse.<MissionResponse>builder()
                .content(missionMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ========================================
    // APPLICATIONS
    // ========================================

    @Operation(summary = "Get applications for mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Applications retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/{missionId}/applications")
    @CanAccessResource
    public ResponseEntity<ApiResponse<PageResponse<MissionApplicationResponse>>> getMissionApplications(
            @PathVariable UUID missionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Fetching applications for mission: {}", missionId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<MissionApplication> results = missionApplicationService.getApplicationsForMission(missionId, pageable);

        PageResponse<MissionApplicationResponse> response = PageResponse.<MissionApplicationResponse>builder()
                .content(missionApplicationMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}