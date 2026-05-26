package com.skindiagnosia.controller;

import com.skindiagnosia.model.dto.marque.*;
import com.skindiagnosia.model.entity.PlanAbonnement;
import com.skindiagnosia.service.MarqueService;
import com.skindiagnosia.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marque")
@RequiredArgsConstructor
public class MarqueController {

    private final MarqueService marqueService;

    @GetMapping("/dashboard")
    public ResponseEntity<MarqueDashboardDto> dashboard(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(marqueService.getDashboard(principal));
    }

    @GetMapping("/profil")
    public ResponseEntity<MarqueProfilRequest> profil(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(marqueService.getProfil(principal));
    }

    @PutMapping("/profil")
    public ResponseEntity<MarqueProfilRequest> mettreAJourProfil(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody MarqueProfilRequest request) {
        return ResponseEntity.ok(marqueService.mettreAJourProfil(principal, request));
    }

    @GetMapping("/produits")
    public ResponseEntity<List<ProduitMarqueDto>> mesProduits(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(marqueService.listerProduits(principal));
    }

    @PostMapping("/produits")
    public ResponseEntity<ProduitMarqueDto> creerProduit(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProduitMarqueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(marqueService.creerProduit(principal, request));
    }

    @PutMapping("/produits/{id}")
    public ResponseEntity<ProduitMarqueDto> modifierProduit(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody ProduitMarqueRequest request) {
        return ResponseEntity.ok(marqueService.modifierProduit(principal, id, request));
    }

    @DeleteMapping("/produits/{id}")
    public ResponseEntity<Void> supprimerProduit(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        marqueService.supprimerProduit(principal, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/plans")
    public ResponseEntity<List<PlanAbonnement>> plans() {
        return ResponseEntity.ok(marqueService.listerPlansDisponibles());
    }

    @GetMapping("/abonnement")
    public ResponseEntity<AbonnementMarqueDto> abonnementCourant(@AuthenticationPrincipal UserPrincipal principal) {
        AbonnementMarqueDto dto = marqueService.getAbonnementCourant(principal);
        return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.noContent().build();
    }

    @PostMapping("/abonnement")
    public ResponseEntity<AbonnementMarqueDto> souscrire(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SouscrirePlanRequest request) {
        return ResponseEntity.ok(marqueService.souscrirePlan(principal, request.getPlanId()));
    }
}
