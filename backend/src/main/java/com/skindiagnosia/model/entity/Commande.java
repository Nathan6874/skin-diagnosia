package com.skindiagnosia.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "commandes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Commande extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommandation_id")
    private RecommandationProduit recommandation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marque_id", nullable = false)
    private Marque marque;

    private Integer quantite = 1;

    @Column(name = "prix_unitaire", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(name = "prix_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixTotal;

    @Column(name = "commission_plateforme", nullable = false, precision = 10, scale = 2)
    private BigDecimal commissionPlateforme;

    @Column(name = "commission_pourcent", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPourcent;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private StatutCommande statut = StatutCommande.EN_ATTENTE;

    @Column(name = "est_achat_externe")
    private Boolean estAchatExterne = false;

    @Column(name = "lien_externe_clique", length = 1000)
    private String lienExterneClique;

    @Column(name = "date_commande")
    private LocalDateTime dateCommande;

    @Column(name = "date_paiement")
    private LocalDateTime datePaiement;

    @Column(name = "date_expedition")
    private LocalDateTime dateExpedition;

    @Column(name = "date_livraison")
    private LocalDateTime dateLivraison;

    @PrePersist
    protected void onCommandeCreate() {
        if (dateCommande == null) {
            dateCommande = LocalDateTime.now();
        }
    }
}
