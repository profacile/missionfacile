package be.profacile.missionfacile.rest.dto.controller;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.service.EntrepriseService;
import be.profacile.missionfacile.rest.dto.mapper.EntrepriseMapper;
import be.profacile.missionfacile.rest.dto.request.EntrepriseCreateRequest;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseController {

    private final EntrepriseService service;
    private final EntrepriseMapper mapper;

    public EntrepriseController(EntrepriseService service, EntrepriseMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseResponse creer(@Valid @RequestBody EntrepriseCreateRequest req) {
        Entreprise creee = service.creer(mapper.toEntity(req));
        return mapper.toResponse(creee);
    }

    @GetMapping("/{id}")
    public EntrepriseResponse getById(@PathVariable Long id) {
        return mapper.toResponse(service.getById(id));
    }

    @GetMapping
    public List<EntrepriseResponse> lister() {
        return service.lister().stream()
                .map(mapper::toResponse)
                .toList();
    }
}