package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.service.EntrepriseService;
import be.profacile.missionfacile.rest.dto.request.EntreprisePatchRequest;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import be.profacile.missionfacile.rest.mapper.EntrepriseMapper;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseController {
    private final EntrepriseService service;
    private final EntrepriseMapper mapper;
    public EntrepriseController(EntrepriseService service, EntrepriseMapper mapper) { this.service = service; this.mapper = mapper; }
    @GetMapping("/{id}")
    public EntrepriseResponse consulter(@PathVariable Long id, Principal principal) {
        return mapper.toResponse(service.consulter(id, principal.getName()));
    }
    @PatchMapping("/{id}")
    public EntrepriseResponse modifier(@PathVariable Long id, @Valid @RequestBody EntreprisePatchRequest request, Principal principal) {
        return mapper.toResponse(service.modifier(id, principal.getName(), mapper.toEntity(request)));
    }
}
