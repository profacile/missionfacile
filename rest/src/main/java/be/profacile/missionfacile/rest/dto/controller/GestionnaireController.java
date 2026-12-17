package be.profacile.missionfacile.rest.dto.controller;

import be.profacile.missionfacile.domain.model.Gestionnaire;
import be.profacile.missionfacile.domain.service.GestionnaireService;
import be.profacile.missionfacile.rest.dto.mapper.GestionnaireMapper;
import be.profacile.missionfacile.rest.dto.request.GestionnaireCreateRequest;
import be.profacile.missionfacile.rest.dto.response.GestionnaireResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/gestionnaires")
public class GestionnaireController {

    private final GestionnaireService service;
    private final GestionnaireMapper mapper;

    public GestionnaireController(GestionnaireService service, GestionnaireMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GestionnaireResponse creer(@Valid @RequestBody GestionnaireCreateRequest req) {
        Gestionnaire cree = service.creer(mapper.toEntity(req));
        return mapper.toResponse(cree);
    }

    @GetMapping("/{id}")
    public GestionnaireResponse getById(@PathVariable Long id) {
        return mapper.toResponse(service.getById(id));
    }

    @GetMapping
    public List<GestionnaireResponse> lister() {
        return service.lister().stream().map(mapper::toResponse).toList();
    }
}