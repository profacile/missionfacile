package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.service.ConsultantService;
import be.profacile.missionfacile.rest.dto.request.ModificationConsultantRequest;
import be.profacile.missionfacile.rest.dto.response.ConsultantResponse;
import be.profacile.missionfacile.rest.mapper.ConsultantMapper;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/consultants")
public class ConsultantController {
    private final ConsultantService service;
    private final ConsultantMapper mapper;
    private final ConsultantMapper modificationMapper;

    public ConsultantController(
            ConsultantService service,
            ConsultantMapper mapper,
            ConsultantMapper modificationMapper) {
        this.service = service;
        this.mapper = mapper;
        this.modificationMapper = modificationMapper;
    }

    @GetMapping("/me")
    public ConsultantResponse consulterMonProfil(Principal principal) {
        return mapper.toResponse(service.consulterMonProfil(principal.getName()));
    }

    @PatchMapping("/me")
    public ConsultantResponse modifierMonProfil(
            @Valid @RequestBody ModificationConsultantRequest request, Principal principal) {
        Consultant donnees = modificationMapper.toEntity(request);
        return mapper.toResponse(
                service.modifierMonProfil(donnees, request.competenceIds(), principal.getName()));
    }
}
