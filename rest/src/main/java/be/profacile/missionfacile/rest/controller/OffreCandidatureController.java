package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.service.CandidatureService;
import be.profacile.missionfacile.rest.dto.request.CandidatureCreateRequest;
import be.profacile.missionfacile.rest.dto.response.CandidatureResponse;
import be.profacile.missionfacile.rest.mapper.CandidatureMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/offres")
public class OffreCandidatureController {
    private final CandidatureService service;
    private final CandidatureMapper mapper;

    public OffreCandidatureController(CandidatureService service, CandidatureMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/{id}/candidatures")
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatureResponse postuler(@PathVariable Long id, @Valid @RequestBody CandidatureCreateRequest request, Principal principal) {
        return mapper.toResponse(service.postuler(id, request.message(), principal.getName()));
    }
}
