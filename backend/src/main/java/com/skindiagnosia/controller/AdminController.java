package com.skindiagnosia.controller;

import com.skindiagnosia.model.dto.admin.AdminStatsDto;
import com.skindiagnosia.model.dto.admin.AnalyseAdminDto;
import com.skindiagnosia.model.dto.admin.MarqueAdminDto;
import com.skindiagnosia.model.dto.admin.PlanAbonnementRequest;
import com.skindiagnosia.model.dto.admin.ProduitAdminDto;
import com.skindiagnosia.model.dto.admin.UtilisateurAdminDto;
import com.skindiagnosia.model.entity.PlanAbonnement;
import com.skindiagnosia.model.entity.Role;
import com.skindiagnosia.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/statistiques")
    public ResponseEntity<AdminStatsDto> statistiques() {
        return ResponseEntity.ok(adminService.getStatistiques());
    }

    @GetMapping("/marques")
    public ResponseEntity<List<MarqueAdminDto>> listerMarques(
            @RequestParam(required = false) Boolean valide) {
        return ResponseEntity.ok(adminService.listerMarques(valide));
    }

    @PutMapping("/marques/{id}/valider")
    public ResponseEntity<MarqueAdminDto> validerMarque(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String commentaire = body != null ? body.get("commentaire") : null;
        return ResponseEntity.ok(adminService.validerMarque(id, commentaire));
    }

    @PutMapping("/marques/{id}/refuser")
    public ResponseEntity<MarqueAdminDto> refuserMarque(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(adminService.refuserMarque(id, body.get("commentaire")));
    }

    @GetMapping("/produits/en-attente")
    public ResponseEntity<List<ProduitAdminDto>> produitsEnAttente() {
        return ResponseEntity.ok(adminService.listerProduitsEnAttente());
    }

    @PutMapping("/produits/{id}/approuver")
    public ResponseEntity<ProduitAdminDto> approuverProduit(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.approuverProduit(id));
    }

    @PutMapping("/produits/{id}/refuser")
    public ResponseEntity<ProduitAdminDto> refuserProduit(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.refuserProduit(id));
    }

    @GetMapping("/abonnements/plans")
    public ResponseEntity<List<PlanAbonnement>> listerPlans() {
        return ResponseEntity.ok(adminService.listerPlans());
    }

    @PostMapping("/abonnements/plans")
    public ResponseEntity<PlanAbonnement> creerPlan(@Valid @RequestBody PlanAbonnementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.creerPlan(request));
    }

    @PutMapping("/abonnements/plans/{id}")
    public ResponseEntity<PlanAbonnement> modifierPlan(
            @PathVariable Long id,
            @Valid @RequestBody PlanAbonnementRequest request) {
        return ResponseEntity.ok(adminService.modifierPlan(id, request));
    }

    @DeleteMapping("/abonnements/plans/{id}")
    public ResponseEntity<Void> desactiverPlan(@PathVariable Long id) {
        adminService.supprimerPlan(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/analyses")
    public ResponseEntity<List<AnalyseAdminDto>> listerAnalyses() {
        return ResponseEntity.ok(adminService.listerAnalyses());
    }

    @GetMapping("/utilisateurs")
    public ResponseEntity<List<UtilisateurAdminDto>> listerUtilisateurs(
            @RequestParam(required = false) Role role) {
        return ResponseEntity.ok(adminService.listerUtilisateurs(role));
    }

    @PutMapping("/utilisateurs/{id}/bannir")
    public ResponseEntity<UtilisateurAdminDto> bannirUtilisateur(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.bannirUtilisateur(id));
    }

    @PutMapping("/utilisateurs/{id}/debannir")
    public ResponseEntity<UtilisateurAdminDto> debannirUtilisateur(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.debannirUtilisateur(id));
    }
}
