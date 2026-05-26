package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.Paiement;
import com.skindiagnosia.model.entity.StatutPaiement;
import com.skindiagnosia.model.entity.TypePaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findByMarqueIdOrderByCreatedAtDesc(Long marqueId);

    List<Paiement> findByPayeurIdOrderByCreatedAtDesc(Long payeurId);

    Optional<Paiement> findFirstByMarqueIdAndTypePaiementOrderByCreatedAtDesc(
            Long marqueId, TypePaiement typePaiement);

    @Query("""
            SELECT p FROM Paiement p
            WHERE p.marque.id = :marqueId AND p.typePaiement = com.skindiagnosia.model.entity.TypePaiement.ABONNEMENT
            ORDER BY p.createdAt DESC
            """)
    List<Paiement> findAbonnementsByMarqueId(Long marqueId);

    long countByMarqueIdAndStatutPaiement(Long marqueId, StatutPaiement statut);
}
