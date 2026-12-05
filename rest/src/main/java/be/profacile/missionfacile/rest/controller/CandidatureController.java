package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.service.CandidatureService;
import be.profacile.missionfacile.rest.dto.request.CandidatureStatutRequest;
import be.profacile.missionfacile.rest.dto.response.CandidatureResponse;
import be.profacile.missionfacile.rest.mapper.CandidatureMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
public class CandidatureController {
    private final CandidatureService service;
    private final CandidatureMapper mapper;

    public CandidatureController(CandidatureService service, CandidatureMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<CandidatureResponse> rechercherAccessibles(Principal principal) {
        return service.rechercherAccessibles(principal.getName()).stream().map(mapper::toResponse).toList();
    }

    @PatchMapping("/{id}/statut")
    public CandidatureResponse changerStatut(@PathVariable Long id, @Valid @RequestBody CandidatureStatutRequest request, Principal principal) {
        return mapper.toResponse(service.changerStatut(id, request.statut(), principal.getName()));
    }
}
