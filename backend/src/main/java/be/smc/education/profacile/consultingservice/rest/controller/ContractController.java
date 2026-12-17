package be.smc.education.profacile.consultingservice.rest.controller;


import be.smc.education.profacile.consultingservice.core.dto.request.*;
import be.smc.education.profacile.consultingservice.core.dto.response.ApiResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.ContractResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.PageResponse;
import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.enums.ContractStatus;
import be.smc.education.profacile.consultingservice.core.service.ContractService;
import be.smc.education.profacile.consultingservice.rest.mapper.ContractMapper;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing consulting contracts
 */
@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Contracts", description = "API for managing consulting contracts")
@SecurityRequirement(name = "bearerAuth")
public class ContractController {

    private final ContractService contractService;
    private final SecurityService securityService;
    private final ContractMapper contractMapper;

    // ========================================
    // CONTRACT MANAGEMENT
    // ========================================

    @Operation(summary = "Create a new contract")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Contract created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<ContractResponse>> createContract(
            @Valid @RequestBody CreateContractRequest request,
            Authentication authentication) {

        log.info("Creating contract for mission: {}", request.getMissionId());

        String currentUserId = securityService.getCurrentUserId();
        Contract contract = contractMapper.toEntity(request);

        Contract createdContract = contractService.createContract(contract, UUID.fromString(currentUserId));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(contractMapper.toResponse(createdContract),
                        "Contract created successfully"));
    }

    @Operation(summary = "Get contract by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contract found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Contract not found")
    })
    @GetMapping("/{contractId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<ContractResponse>> getContractById(@PathVariable UUID contractId) {

        log.debug("Fetching contract by ID: {}", contractId);

        return contractService.getContractById(contractId)
                .map(contract -> ResponseEntity.ok(ApiResponse.success(contractMapper.toResponse(contract))))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update a contract")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contract updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{contractId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<ContractResponse>> updateContract(
            @PathVariable UUID contractId,
            @Valid @RequestBody UpdateContractRequest request,
            Authentication authentication) {

        log.info("Updating contract: {}", contractId);

        String currentUserId = securityService.getCurrentUserId();

        Contract existingContract = contractService.getContractById(contractId)
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        Contract updatedContract = contractMapper.updateEntity(existingContract, request);

        Contract result = contractService.updateContract(contractId, updatedContract,
                UUID.fromString(currentUserId));

        return ResponseEntity.ok(ApiResponse.success(contractMapper.toResponse(result),
                "Contract updated successfully"));
    }

    // ========================================
    // CONTRACT WORKFLOW
    // ========================================

    @Operation(summary = "Sign contract (consultant)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contract signed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{contractId}/sign-consultant")
    @IsConsultant
    public ResponseEntity<ApiResponse<ContractResponse>> signByConsultant(
            @PathVariable UUID contractId,
            @Valid @RequestBody SignContractRequest request,
            Authentication authentication) {

        log.info("Consultant signing contract: {}", contractId);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Contract signedContract = contractService.signByConsultant(
                contractId, consultantId, request.getSignature(), request.getIpAddress());

        return ResponseEntity.ok(ApiResponse.success(contractMapper.toResponse(signedContract),
                "Contract signed successfully"));
    }

    @Operation(summary = "Sign contract (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contract signed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{contractId}/sign-client")
    @IsClient
    public ResponseEntity<ApiResponse<ContractResponse>> signByClient(
            @PathVariable UUID contractId,
            @Valid @RequestBody SignContractRequest request,
            Authentication authentication) {

        log.info("Client signing contract: {}", contractId);

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        Contract signedContract = contractService.signByClient(
                contractId, clientId, request.getSignature(), request.getIpAddress());

        return ResponseEntity.ok(ApiResponse.success(contractMapper.toResponse(signedContract),
                "Contract signed successfully"));
    }

    @Operation(summary = "Activate contract")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contract activated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Contract cannot be activated")
    })
    @PostMapping("/{contractId}/activate")
    @CanAccessResource
    public ResponseEntity<ApiResponse<ContractResponse>> activateContract(
            @PathVariable UUID contractId,
            Authentication authentication) {

        log.info("Activating contract: {}", contractId);

        String currentUserId = securityService.getCurrentUserId();
        Contract activatedContract = contractService.activateContract(
                contractId, UUID.fromString(currentUserId));

        return ResponseEntity.ok(ApiResponse.success(contractMapper.toResponse(activatedContract),
                "Contract activated successfully"));
    }

    @Operation(summary = "Suspend contract")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contract suspended"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{contractId}/suspend")
    @CanAccessResource
    public ResponseEntity<ApiResponse<ContractResponse>> suspendContract(
            @PathVariable UUID contractId,
            @RequestParam String reason,
            Authentication authentication) {

        log.info("Suspending contract: {}", contractId);

        String currentUserId = securityService.getCurrentUserId();
        Contract suspendedContract = contractService.suspendContract(
                contractId, UUID.fromString(currentUserId), reason);

        return ResponseEntity.ok(ApiResponse.success(contractMapper.toResponse(suspendedContract),
                "Contract suspended successfully"));
    }

    @Operation(summary = "Terminate contract")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contract terminated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{contractId}/terminate")
    @CanAccessResource
    public ResponseEntity<ApiResponse<ContractResponse>> terminateContract(
            @PathVariable UUID contractId,
            @Valid @RequestBody TerminateContractRequest request,
            Authentication authentication) {

        log.info("Terminating contract: {}", contractId);

        String currentUserId = securityService.getCurrentUserId();
        Contract terminatedContract = contractService.terminateContract(
                contractId, UUID.fromString(currentUserId), request.getReason());

        return ResponseEntity.ok(ApiResponse.success(contractMapper.toResponse(terminatedContract),
                "Contract terminated successfully"));
    }

    @Operation(summary = "Complete contract")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contract completed")
    })
    @PostMapping("/{contractId}/complete")
    @CanAccessResource
    public ResponseEntity<ApiResponse<ContractResponse>> completeContract(
            @PathVariable UUID contractId,
            @Valid @RequestBody CompleteContractRequest request,
            Authentication authentication) {

        log.info("Completing contract: {}", contractId);

        String currentUserId = securityService.getCurrentUserId();
        Contract completedContract = contractService.completeContract(
                contractId, UUID.fromString(currentUserId), request.getCompletionNotes());

        return ResponseEntity.ok(ApiResponse.success(contractMapper.toResponse(completedContract),
                "Contract completed successfully"));
    }

    // ========================================
    // QUERIES
    // ========================================

    @Operation(summary = "Get my contracts (consultant)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contracts retrieved")
    })
    @GetMapping("/my-contracts")
    @IsConsultant
    public ResponseEntity<ApiResponse<PageResponse<ContractResponse>>> getMyContracts(
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication) {

        log.debug("Fetching consultant contracts");

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<Contract> results;
        if (status != null) {
            results = contractService.getConsultantContractsByStatus(consultantId, status, pageable);
        } else {
            results = contractService.getConsultantContracts(consultantId, pageable);
        }

        PageResponse<ContractResponse> response = PageResponse.<ContractResponse>builder()
                .content(contractMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get my contracts (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contracts retrieved")
    })
    @GetMapping("/client/my-contracts")
    @IsClient
    public ResponseEntity<ApiResponse<PageResponse<ContractResponse>>> getMyClientContracts(
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Fetching client contracts");

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startDate"));

        Page<Contract> results;
        if (status != null) {
            results = contractService.getClientContractsByStatus(clientId, status, pageable);
        } else {
            results = contractService.getClientContracts(clientId, pageable);
        }

        PageResponse<ContractResponse> response = PageResponse.<ContractResponse>builder()
                .content(contractMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get active contracts")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Active contracts retrieved")
    })
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getActiveContracts(
            Authentication authentication) {

        log.debug("Fetching active contracts");

        String currentUserId = securityService.getCurrentUserId();
        UUID userId = UUID.fromString(currentUserId);

        List<ContractResponse> activeContracts = contractMapper.toResponseList(
                contractService.getActiveContracts(userId));

        return ResponseEntity.ok(ApiResponse.success(activeContracts));
    }

    @Operation(summary = "Get contracts expiring soon")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Expiring contracts retrieved")
    })
    @GetMapping("/expiring-soon")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getContractsExpiringSoon(
            @RequestParam(defaultValue = "30") int daysAhead,
            Authentication authentication) {

        log.debug("Fetching contracts expiring in {} days", daysAhead);

        String currentUserId = securityService.getCurrentUserId();
        UUID userId = UUID.fromString(currentUserId);

        List<ContractResponse> expiringContracts = contractMapper.toResponseList(
                contractService.getContractsExpiringSoon(userId, daysAhead));

        return ResponseEntity.ok(ApiResponse.success(expiringContracts));
    }

    @Operation(summary = "Get contracts for mission")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contracts retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/mission/{missionId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getContractsForMission(
            @PathVariable UUID missionId,
            Authentication authentication) {

        log.debug("Fetching contracts for mission: {}", missionId);

        List<ContractResponse> contracts = contractMapper.toResponseList(
                contractService.getContractsForMission(missionId));

        return ResponseEntity.ok(ApiResponse.success(contracts));
    }

    private UUID getCurrentUserIdOrNull() {
        try {
            return UUID.fromString(securityService.getCurrentUserId());
        } catch (Exception e) {
            return null;
        }
    }
}