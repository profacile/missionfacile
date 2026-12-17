package be.smc.education.profacile.consultingservice.rest.mapper;


import be.smc.education.profacile.consultingservice.core.dto.request.CreateContractRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateContractRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.ContractResponse;
import be.smc.education.profacile.consultingservice.core.entity.Contract;

import java.util.List;

/**
 * Mapper interface for Contract entity
 */
public interface ContractMapper {
    
    /**
     * Convert CreateContractRequest to Contract entity
     * 
     * @param request the creation request
     * @return new Contract entity
     */
    Contract toEntity(CreateContractRequest request);
    
    /**
     * Update existing Contract entity with UpdateContractRequest data
     * 
     * @param existingContract the contract to update
     * @param request the update request
     * @return updated Contract entity
     */
    Contract updateEntity(Contract existingContract, UpdateContractRequest request);
    
    /**
     * Convert Contract entity to ContractResponse
     * 
     * @param contract the contract entity
     * @return ContractResponse DTO
     */
    ContractResponse toResponse(Contract contract);
    
    /**
     * Convert list of Contract entities to list of ContractResponse
     * 
     * @param contracts list of contract entities
     * @return list of ContractResponse DTOs
     */
    List<ContractResponse> toResponseList(List<Contract> contracts);
}