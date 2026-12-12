package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.service.OffreService;
import be.profacile.missionfacile.rest.dto.request.CreationOffreRequest;
import be.profacile.missionfacile.rest.dto.response.OffreResponse;
import be.profacile.missionfacile.rest.mapper.OffreMapper;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/offres")
public class OffreController {
    private final OffreService service;
    private final OffreMapper mapper;

    public OffreController(OffreService service, OffreMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<OffreResponse> creer(
            @Valid @RequestBody CreationOffreRequest request, Principal principal) {
        var creee =
                service.creer(
                        mapper.toEntity(request), request.competenceIds(), principal.getName());
        return ResponseEntity.created(URI.create("/api/offres/" + creee.getId()))
                .body(mapper.toResponse(creee));
    }

    @GetMapping
    public List<OffreResponse> catalogue() {
        return service.rechercherPubliees().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public OffreResponse consulter(@PathVariable Long id) {
        return mapper.toResponse(service.consulterPubliee(id));
    }

    @PostMapping("/{id}/soumission")
    public OffreResponse soumettre(@PathVariable Long id, Principal principal) {
        return mapper.toResponse(service.soumettre(id, principal.getName()));
    }
}
