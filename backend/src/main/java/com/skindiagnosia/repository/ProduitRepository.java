package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    List<Produit> findByMarqueId(Long marqueId);

    long countByMarqueId(Long marqueId);

    long countByMarqueIdAndApprouveParAdminTrue(Long marqueId);

    long countByMarqueIdAndApprouveParAdminFalse(Long marqueId);

    long countByApprouveParAdminFalse();

    long countByApprouveParAdminTrue();

    @Query("SELECT p FROM Produit p JOIN FETCH p.marque m WHERE p.approuveParAdmin = false ORDER BY p.createdAt DESC")
    List<Produit> findEnAttenteModeration();

    @Query("SELECT p FROM Produit p JOIN FETCH p.marque LEFT JOIN FETCH p.tags WHERE p.id = :id")
    java.util.Optional<Produit> findByIdWithDetails(Long id);

    @Query("SELECT DISTINCT p FROM Produit p " +
            "JOIN FETCH p.marque m " +
            "LEFT JOIN FETCH p.tags " +
            "WHERE p.actif = true AND p.approuveParAdmin = true AND m.valideParAdmin = true " +
            "AND EXISTS (SELECT 1 FROM Abonnement a WHERE a.marque = m " +
            "AND a.statut = com.skindiagnosia.model.entity.StatutAbonnement.ACTIF)")
    List<Produit> findByMarquesActives();
}
