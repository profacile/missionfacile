package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.service.OffreValidationService;
import be.profacile.missionfacile.rest.dto.response.OffreValidationResponse;
import be.profacile.missionfacile.rest.mapper.OffreValidationMapper;
import java.security.Principal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/offres")
public class OffreValidationController {
    private final OffreValidationService service;
    private final OffreValidationMapper mapper;
    public OffreValidationController(OffreValidationService service, OffreValidationMapper mapper) { this.service = service; this.mapper = mapper; }
    @PostMapping("/{id}/validation")
    public OffreValidationResponse valider(@PathVariable Long id, Principal principal) {
        return mapper.toResponse(service.valider(id, principal.getName()));
    }
}
