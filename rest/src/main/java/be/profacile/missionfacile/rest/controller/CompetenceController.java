package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.service.CompetenceService;
import be.profacile.missionfacile.rest.dto.response.CompetenceResponse;
import be.profacile.missionfacile.rest.mapper.CompetenceMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/competences")
public class CompetenceController {
    private final CompetenceService service;
    private final CompetenceMapper mapper;

    public CompetenceController(CompetenceService service, CompetenceMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<CompetenceResponse> rechercher(@RequestParam(required = false) String libelle) {
        return service.rechercher(libelle).stream().map(mapper::toResponse).toList();
    }
}
