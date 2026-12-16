package be.smc.education.profacile.consultingservice.core.service.impl;

import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.enums.ContractStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.exception.ContractAccessException;
import be.smc.education.profacile.consultingservice.core.exception.ContractNotFoundException;
import be.smc.education.profacile.consultingservice.core.exception.ContractValidationException;
import be.smc.education.profacile.consultingservice.core.exception.MissionNotFoundException;
import be.smc.education.profacile.consultingservice.core.repository.ContractRepository;
import be.smc.education.profacile.consultingservice.core.repository.MissionRepository;
import be.smc.education.profacile.consultingservice.core.service.ContractService;
import be.smc.education.profacile.consultingservice.core.service.client.NotificationService;
import be.smc.education.profacile.consultingservice.core.service.client.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ContractServiceImpl implements ContractService {

    private final ContractRepository contractRepository;
    private final MissionRepository missionRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    @Override
    public Contract createContract(Contract contract, UUID createdBy) {
        log.info("Creating contract for mission: {} by user: {}", contract.getMission().getId(), createdBy);

        validateContract(contract);

        if (contract.getReference() == null || contract.getReference().isEmpty()) {
            contract.setReference(generateContractReference());
        }

        contract.setStatus(ContractStatus.DRAFT);
        contract.setIsFullySigned(false);
        contract.setCreatedBy(createdBy);

        if (contract.getTotalContractValue() == null) {
            long durationDays = ChronoUnit.DAYS.between(contract.getStartDate(), contract.getEndDate()) + 1;
            contract.setDurationDays((int) durationDays);
            BigDecimal totalValue = contract.getDailyRate().multiply(BigDecimal.valueOf(durationDays));
            contract.setTotalContractValue(totalValue);
        }

        Contract savedContract = contractRepository.save(contract);
        log.info("Contract created: {}", savedContract.getId());
        return savedContract;
    }

    @Override
    public Contract createContractFromMission(UUID missionId, UUID consultantId) {
        log.info("Creating contract from mission: {} for consultant: {}", missionId, consultantId);

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        if (mission.getSelectedConsultantId() == null) {
            throw new ContractValidationException("Mission has no consultant selected");
        }

        if (!mission.getSelectedConsultantId().equals(consultantId)) {
            throw new ContractValidationException("Consultant not selected for this mission");
        }

        if (contractRepository.existsByMissionId(mission.getId())) {
            throw new ContractValidationException("Contract already exists for this mission");
        }

        long durationDays = ChronoUnit.DAYS.between(mission.getStartDate(), mission.getEndDate()) + 1;

        Contract contract = Contract.builder()
                .mission(mission)
                .consultantId(consultantId)
                .companyId(mission.getCompanyId())
                .companyName(mission.getCompanyName())
                .title(mission.getTitle())
                .dailyRate(mission.getMaxRate())
                .currency(mission.getCurrency())
                .startDate(mission.getStartDate())
                .endDate(mission.getEndDate())
                .durationDays((int) durationDays)
                .workMode(mission.getWorkMode().name())
                .location(mission.getCity())
                .status(ContractStatus.DRAFT)
                .isFullySigned(false)
                .extensionCount(0)
                .paidAmount(BigDecimal.ZERO)
                .build();

        contract.setReference(generateContractReference());
        contract.calculateTotalValue();

        Contract savedContract = contractRepository.save(contract);

        mission.setStatus(MissionStatus.CONSULTANT_SELECTED);
        missionRepository.save(mission);

        log.info("Contract created from mission: {}", savedContract.getId());
        return savedContract;
    }

    @Override
    public Contract updateContract(UUID contractId, Contract updatedContract, UUID updatedBy) {
        log.info("Updating contract: {} by user: {}", contractId, updatedBy);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        if (contract.getStatus() != ContractStatus.DRAFT) {
            throw new ContractValidationException("Cannot update contract in status: " + contract.getStatus());
        }

        if (updatedContract.getTitle() != null) {
            contract.setTitle(updatedContract.getTitle());
        }
        if (updatedContract.getDailyRate() != null) {
            contract.setDailyRate(updatedContract.getDailyRate());
            contract.calculateTotalValue();
        }
        if (updatedContract.getStartDate() != null) {
            contract.setStartDate(updatedContract.getStartDate());
        }
        if (updatedContract.getEndDate() != null) {
            contract.setEndDate(updatedContract.getEndDate());
            contract.calculateDuration();
            contract.calculateTotalValue();
        }
        if (updatedContract.getTermsAndConditions() != null) {
            contract.setTermsAndConditions(updatedContract.getTermsAndConditions());
        }

        contract.setUpdatedBy(updatedBy);
        Contract savedContract = contractRepository.save(contract);

        log.info("Contract updated: {}", contractId);
        return savedContract;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Contract> getContractById(UUID contractId) {
        return contractRepository.findById(contractId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Contract> getContractByReference(String reference) {
        return contractRepository.findByReference(reference);
    }

    @Override
    public void deleteContract(UUID contractId) {
        log.info("Deleting contract: {}", contractId);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        if (contract.getStatus() != ContractStatus.DRAFT) {
            throw new ContractValidationException("Cannot delete contract in status: " + contract.getStatus());
        }

        contractRepository.delete(contract);
        log.info("Contract deleted: {}", contractId);
    }

    // ========================================
    // SIGNATURE WORKFLOW
    // ========================================

    @Override
    public Contract signByCompany(UUID contractId, UUID companyAdminId, String signature, String ipAddress) {
        log.info("Company signing contract: {} by admin: {}", contractId, companyAdminId);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));


        if (!contract.getCompanyId().equals(companyAdminId)) {
            throw new ContractAccessException("User not authorized to sign for this company");
        }

        contract.signByCompany(companyAdminId);

        if (contract.getIsFullySigned()) {
            contract.setStatus(ContractStatus.ACTIVE);
        } else {
            contract.setStatus(ContractStatus.PENDING_SIGNATURE);
        }

        Contract savedContract = contractRepository.save(contract);
        log.info("Contract signed by company: {}", contractId);
        return savedContract;
    }

    @Override
    public Contract signByConsultant(UUID contractId, UUID consultantId, String signature, String ipAddress) {
        log.info("Consultant signing contract: {} by consultant: {}", contractId, consultantId);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        if (!contract.getConsultantId().equals(consultantId)) {
            throw new ContractAccessException("Consultant not authorized to sign this contract");
        }

        contract.signByConsultant();

        if (contract.getIsFullySigned()) {
            contract.setStatus(ContractStatus.PENDING_SIGNATURE);
        } else {
            contract.setStatus(ContractStatus.PENDING_SIGNATURE);
        }

        Contract savedContract = contractRepository.save(contract);
        log.info("Contract signed by consultant: {}", contractId);
        return savedContract;
    }

    @Override
    public Contract signByClient(UUID contractId, UUID clientId, String signature, String ipAddress) {
        // Alias pour signByCompany
        return signByCompany(contractId, clientId, signature, ipAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFullySigned(UUID contractId) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));
        return contract.getIsFullySigned();
    }

    // ========================================
    // STATUS MANAGEMENT
    // ========================================

    @Override
    public Contract activateContract(UUID contractId, UUID activatedBy) {
        log.info("Activating contract: {} by user: {}", contractId, activatedBy);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        if (!contract.getIsFullySigned()) {
            throw new ContractValidationException("Contract must be fully signed before activation");
        }

        contract.activate();
        Contract savedContract = contractRepository.save(contract);

        Mission mission = contract.getMission();
        mission.setStatus(MissionStatus.ACTIVE);
        missionRepository.save(mission);

        log.info("Contract activated: {}", contractId);
        return savedContract;
    }

    @Override
    public Contract suspendContract(UUID contractId, UUID userId, String reason) {
        log.info("Suspending contract: {} by user: {} for reason: {}", contractId, userId, reason);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        contract.putOnHold();
        Contract savedContract = contractRepository.save(contract);

        log.info("Contract suspended: {}", contractId);
        return savedContract;
    }

    @Override
    public Contract terminateContract(UUID contractId, UUID userId, String reason) {
        log.info("Terminating contract: {} by user: {} for reason: {}", contractId, userId, reason);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        contract.terminate(userId, reason);
        Contract savedContract = contractRepository.save(contract);

        Mission mission = contract.getMission();
        mission.setStatus(MissionStatus.CANCELLED);
        missionRepository.save(mission);

        log.info("Contract terminated: {}", contractId);
        return savedContract;
    }

    @Override
    public Contract completeContract(UUID contractId, UUID userId, String completionNotes) {
        log.info("Completing contract: {} by user: {}", contractId, userId);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        contract.complete();
        Contract savedContract = contractRepository.save(contract);

        Mission mission = contract.getMission();
        mission.setStatus(MissionStatus.COMPLETED);
        missionRepository.save(mission);

        log.info("Contract completed: {}", contractId);
        return savedContract;
    }

    @Override
    public Contract extendContract(UUID contractId, LocalDate newEndDate, String reason) {
        log.info("Extending contract: {} to {}", contractId, newEndDate);

        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        contract.extend(newEndDate);
        Contract savedContract = contractRepository.save(contract);

        log.info("Contract extended: {}", contractId);
        return savedContract;
    }

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Page<Contract> getContractsByConsultant(UUID consultantId, Pageable pageable) {
        return contractRepository.findByConsultantId(consultantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Contract> getContractsByCompany(UUID companyId, Pageable pageable) {
        return contractRepository.findByCompanyId(companyId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Contract> getContractsByStatus(ContractStatus status, Pageable pageable) {
        return contractRepository.findByStatus(status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Contract> getConsultantContracts(UUID consultantId, Pageable pageable) {
        return contractRepository.findByConsultantId(consultantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Contract> getConsultantContractsByStatus(UUID consultantId, ContractStatus status, Pageable pageable) {
        return contractRepository.findByConsultantIdAndStatus(consultantId, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Contract> getClientContracts(UUID clientId, Pageable pageable) {
        return contractRepository.findByCompanyId(clientId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Contract> getClientContractsByStatus(UUID clientId, ContractStatus status, Pageable pageable) {
        return contractRepository.findByCompanyIdAndStatus(clientId, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Contract> getContractByMission(UUID missionId) {
        return contractRepository.findByMissionId(missionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contract> getActiveContractsByConsultant(UUID consultantId) {
        return contractRepository.findByConsultantIdAndStatus(consultantId, ContractStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contract> getAllActiveContracts() {
        return contractRepository.findByStatus(ContractStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contract> getActiveContracts(UUID userId) {
        // Chercher si consultant ou company
        List<Contract> consultantContracts = contractRepository.findByConsultantIdAndStatus(userId, ContractStatus.ACTIVE);
        if (!consultantContracts.isEmpty()) {
            return consultantContracts;
        }
        return contractRepository.findByCompanyIdAndStatus(userId, ContractStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contract> getExpiringContracts(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(daysAhead);
        return contractRepository.findExpiringContracts(today, threshold);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contract> getContractsExpiringSoon(UUID userId, int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(daysAhead);

        List<Contract> contracts = contractRepository.findByConsultantIdAndStatus(userId, ContractStatus.ACTIVE);
        contracts.addAll(contractRepository.findByCompanyIdAndStatus(userId, ContractStatus.ACTIVE));

        return contracts.stream()
                .filter(c -> c.getEndDate() != null &&
                        c.getEndDate().isAfter(today) &&
                        c.getEndDate().isBefore(threshold))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contract> getExpiredContracts() {
        return contractRepository.findExpiredContracts(LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contract> getContractsForMission(UUID missionId) {
        return contractRepository.findAllByMissionId(missionId);
    }

    // ========================================
    // STATISTICS
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Long countContractsByConsultant(UUID consultantId) {
        return contractRepository.countByConsultantId(consultantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countContractsByCompany(UUID companyId) {
        return contractRepository.countByCompanyId(companyId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countContractsByStatus(ContractStatus status) {
        return contractRepository.countByStatus(status);
    }

    // ========================================
    // VALIDATION
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public boolean canCreateContract(UUID missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        return mission.getSelectedConsultantId() != null &&
                !contractRepository.existsByMissionId(mission.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canSignContract(UUID contractId, UUID userId) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        if (contract.getConsultantId().equals(userId)) {
            return contract.getConsultantSignedAt() == null;
        }

        if (contract.getCompanyId().equals(userId)) {
            return contract.getCompanySignedAt() == null;
        }

        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isContractActive(UUID contractId) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));
        return contract.getStatus() == ContractStatus.ACTIVE;
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    private void validateContract(Contract contract) {
        if (contract.getMission() == null) {
            throw new ContractValidationException("Mission is required");
        }
        if (contract.getConsultantId() == null) {
            throw new ContractValidationException("Consultant ID is required");
        }
        if (contract.getCompanyId() == null) {
            throw new ContractValidationException("Company ID is required");
        }
        if (contract.getDailyRate() == null || contract.getDailyRate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ContractValidationException("Valid daily rate is required");
        }
        if (contract.getStartDate() == null) {
            throw new ContractValidationException("Start date is required");
        }
        if (contract.getEndDate() == null) {
            throw new ContractValidationException("End date is required");
        }
        if (contract.getEndDate().isBefore(contract.getStartDate())) {
            throw new ContractValidationException("End date must be after start date");
        }
    }

    private String generateContractReference() {
        return "CONT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}