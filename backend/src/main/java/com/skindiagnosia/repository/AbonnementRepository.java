package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.Abonnement;
import com.skindiagnosia.model.entity.StatutAbonnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AbonnementRepository extends JpaRepository<Abonnement, Long> {

    List<Abonnement> findByMarqueId(Long marqueId);

    Optional<Abonnement> findByMarqueIdAndStatut(Long marqueId, StatutAbonnement statut);

    Optional<Abonnement> findFirstByMarqueIdOrderByDateDebutDesc(Long marqueId);
}
