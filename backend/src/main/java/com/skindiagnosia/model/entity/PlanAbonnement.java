package com.skindiagnosia.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "plans_abonnement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanAbonnement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "prix_mensuel", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixMensuel;

    @Column(name = "prix_annuel", precision = 10, scale = 2)
    private BigDecimal prixAnnuel;

    @Column(name = "nombre_produits_max", nullable = false)
    private Integer nombreProduitsMax;

    @Column(name = "analyses_par_mois", nullable = false)
    private Integer analysesParMois;

    @Column(name = "commission_pourcent", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPourcent;

    private Boolean actif = true;

    @Column(name = "stripe_price_id_mensuel", length = 100)
    private String stripePriceIdMensuel;

    @Column(name = "stripe_price_id_annuel", length = 100)
    private String stripePriceIdAnnuel;
}
