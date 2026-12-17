package be.smc.education.profacile.consultingservice.core.service;

import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.enums.ContractStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing contracts between companies and consultants.
 */
public interface ContractService {

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    Contract createContract(Contract contract, UUID createdBy);

    Contract createContractFromMission(UUID missionId, UUID consultantId);

    Contract updateContract(UUID contractId, Contract updatedContract, UUID updatedBy);

    Optional<Contract> getContractById(UUID contractId);

    Optional<Contract> getContractByReference(String reference);

    void deleteContract(UUID contractId);

    // ========================================
    // SIGNATURE WORKFLOW
    // ========================================

    Contract signByCompany(UUID contractId, UUID companyAdminId, String signature, String ipAddress);

    Contract signByConsultant(UUID contractId, UUID consultantId, String signature, String ipAddress);

    Contract signByClient(UUID contractId, UUID clientId, String signature, String ipAddress);

    boolean isFullySigned(UUID contractId);

    // ========================================
    // STATUS MANAGEMENT
    // ========================================

    Contract activateContract(UUID contractId, UUID activatedBy);

    Contract suspendContract(UUID contractId, UUID userId, String reason);

    Contract terminateContract(UUID contractId, UUID userId, String reason);

    Contract completeContract(UUID contractId, UUID userId, String completionNotes);

    Contract extendContract(UUID contractId, LocalDate newEndDate, String reason);

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    Page<Contract> getContractsByConsultant(UUID consultantId, Pageable pageable);

    Page<Contract> getContractsByCompany(UUID companyId, Pageable pageable);

    Page<Contract> getContractsByStatus(ContractStatus status, Pageable pageable);

    Page<Contract> getConsultantContracts(UUID consultantId, Pageable pageable);

    Page<Contract> getConsultantContractsByStatus(UUID consultantId, ContractStatus status, Pageable pageable);

    Page<Contract> getClientContracts(UUID clientId, Pageable pageable);

    Page<Contract> getClientContractsByStatus(UUID clientId, ContractStatus status, Pageable pageable);

    Optional<Contract> getContractByMission(UUID missionId);

    List<Contract> getActiveContractsByConsultant(UUID consultantId);

    List<Contract> getAllActiveContracts();

    List<Contract> getActiveContracts(UUID userId);

    List<Contract> getExpiringContracts(int daysAhead);

    List<Contract> getContractsExpiringSoon(UUID userId, int daysAhead);

    List<Contract> getExpiredContracts();

    List<Contract> getContractsForMission(UUID missionId);

    // ========================================
    // STATISTICS
    // ========================================

    Long countContractsByConsultant(UUID consultantId);

    Long countContractsByCompany(UUID companyId);

    Long countContractsByStatus(ContractStatus status);

    // ========================================
    // VALIDATION
    // ========================================

    boolean canCreateContract(UUID missionId);

    boolean canSignContract(UUID contractId, UUID userId);

    boolean isContractActive(UUID contractId);
}