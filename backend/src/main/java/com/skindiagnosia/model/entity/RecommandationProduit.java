package com.skindiagnosia.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommandations_produits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommandationProduit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analyse_id", nullable = false)
    private AnalysePeau analyse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marque_id", nullable = false)
    private Marque marque;

    @Column(name = "score_match", nullable = false, precision = 5, scale = 4)
    private BigDecimal scoreMatch;

    @Column(length = 500)
    private String raison;

    @Column(name = "a_ete_vu")
    private Boolean aEteVu = false;

    @Column(name = "a_ete_clique")
    private Boolean aEteClique = false;

    @Column(name = "date_affichage")
    private LocalDateTime dateAffichage;

    @Column(name = "date_clic")
    private LocalDateTime dateClic;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (dateAffichage == null) {
            dateAffichage = LocalDateTime.now();
        }
        createdAt = LocalDateTime.now();
    }
}
