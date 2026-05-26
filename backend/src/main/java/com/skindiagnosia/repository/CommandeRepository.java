package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.Commande;
import com.skindiagnosia.model.entity.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    long countByStatut(StatutCommande statut);

    @Query("SELECT COALESCE(SUM(c.prixTotal), 0) FROM Commande c WHERE c.statut IN ('PAYEE', 'EXPEDIEE', 'LIVREE')")
    BigDecimal sumChiffreAffaires();
}
