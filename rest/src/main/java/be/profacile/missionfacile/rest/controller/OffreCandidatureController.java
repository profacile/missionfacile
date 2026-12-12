package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.service.CandidatureService;
import be.profacile.missionfacile.rest.dto.request.CandidatureCreateRequest;
import be.profacile.missionfacile.rest.dto.response.CandidatureResponse;
import be.profacile.missionfacile.rest.mapper.CandidatureMapper;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
