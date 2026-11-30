package com.omar.rdv.activite;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/prestataire/activite")
@RequiredArgsConstructor
public class ActiviteController {

    private final ActiviteService activiteService;

    @GetMapping
    public ActiviteResponse consulter(@AuthenticationPrincipal Jwt jwt) {
        return activiteService.consulter(prestataireConnecte(jwt));
    }

    @PutMapping
    public ActiviteResponse modifier(@AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody ModificationActiviteRequest request) {
        return activiteService.modifier(prestataireConnecte(jwt), request);
    }

    private Long prestataireConnecte(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
