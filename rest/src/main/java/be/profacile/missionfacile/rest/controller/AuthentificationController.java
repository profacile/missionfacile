package be.profacile.missionfacile.rest.controller;

import be.profacile.missionfacile.domain.service.AuthentificationService;
import be.profacile.missionfacile.rest.dto.request.ConnexionRequest;
import be.profacile.missionfacile.rest.dto.response.ConnexionResponse;
import be.profacile.missionfacile.rest.dto.response.IdentiteResponse;
import be.profacile.missionfacile.rest.mapper.AuthentificationMapper;

import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthentificationController {
    private final AuthentificationService service;
    private final AuthentificationMapper mapper;

    public AuthentificationController(
            AuthentificationService service, AuthentificationMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/login")
    public ResponseEntity<ConnexionResponse> connecter(
            @Valid @RequestBody ConnexionRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(mapper.toResponse(service.connecter(request.email(), request.motDePasse())));
    }

    @GetMapping("/me")
    public ResponseEntity<IdentiteResponse> consulter(Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(mapper.toResponse(service.consulter(principal.getName())));
    }
}
