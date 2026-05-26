package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.PlanAbonnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanAbonnementRepository extends JpaRepository<PlanAbonnement, Long> {

    List<PlanAbonnement> findByActifTrue();
}
