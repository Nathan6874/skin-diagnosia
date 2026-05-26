package com.skindiagnosia.controller;

import com.skindiagnosia.model.entity.PlanAbonnement;
import com.skindiagnosia.repository.PlanAbonnementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanAbonnementRepository planAbonnementRepository;

    @GetMapping
    public ResponseEntity<List<PlanAbonnement>> listerPlansPublics() {
        return ResponseEntity.ok(planAbonnementRepository.findByActifTrue());
    }
}
