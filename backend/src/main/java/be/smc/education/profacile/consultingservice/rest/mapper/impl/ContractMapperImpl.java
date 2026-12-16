package be.smc.education.profacile.consultingservice.rest.mapper.impl;

import be.smc.education.profacile.consultingservice.core.dto.request.CreateContractRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateContractRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.ContractResponse;
import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.rest.mapper.ContractMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ContractMapper
 * Maps between Contract entity and DTOs
 */
@Component
public class ContractMapperImpl implements ContractMapper {

    @Override
    public Contract toEntity(CreateContractRequest request) {
        return Contract.builder()
                // Mission will be set by the service based on missionId
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .rateType(request.getRateType())
                .rate(request.getRate())
                .currency(request.getCurrency())
                .specialConditions(request.getSpecialConditions())
                .build();
    }

    @Override
    public Contract updateEntity(Contract existingContract, UpdateContractRequest request) {
        if (request.getStartDate() != null) {
            existingContract.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            existingContract.setEndDate(request.getEndDate());
        }
        if (request.getRate() != null) {
            existingContract.setRate(request.getRate());
        }
        if (request.getTerms() != null) {
            existingContract.setTermsAndConditions(request.getTerms());
        }
        if (request.getSpecialConditions() != null) {
            existingContract.setSpecialConditions(request.getSpecialConditions());
        }

        // Recalculate duration and total value if dates changed
        if (request.getStartDate() != null || request.getEndDate() != null) {
            existingContract.calculateDuration();
            existingContract.calculateTotalValue();
        }

        return existingContract;
    }

    @Override
    public ContractResponse toResponse(Contract contract) {
        return ContractResponse.builder()
                .id(contract.getId())
                .contractNumber(contract.getReference())
                .missionId(contract.getMission() != null ? contract.getMission().getId() : null)
                .consultantId(contract.getConsultantId())
                .consultantName(contract.getConsultantName())
                .companyId(contract.getCompanyId())
                .companyName(contract.getCompanyName())
                .startDate(contract.getStartDate())
                .endDate(contract.getEndDate())
                .status(contract.getStatus())
                .rateType(contract.getRateType())
                .rate(contract.getRate())
                .currency(contract.getCurrency())
                .terms(contract.getTermsAndConditions())
                .specialConditions(contract.getSpecialConditions())
                .consultantSignedAt(contract.getConsultantSignedAt())
                .clientSignedAt(contract.getCompanySignedAt())
                .terminationReason(contract.getTerminationReason())
                .createdAt(contract.getCreatedAt())
                .updatedAt(contract.getUpdatedAt())
                .build();
    }

    @Override
    public List<ContractResponse> toResponseList(List<Contract> contracts) {
        return contracts.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}