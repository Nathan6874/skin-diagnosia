package com.skindiagnosia.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "produits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produit extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marque_id", nullable = false)
    private Marque marque;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    private CategorieProduit categorie;

    @Column(nullable = false, length = 300)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @Column(length = 3)
    private String devise = "EUR";

    @Column(name = "prix_promo", precision = 10, scale = 2)
    private BigDecimal prixPromo;

    private Integer stock = 0;

    @Column(name = "image_principale", length = 500)
    private String imagePrincipale;

    @Column(name = "image_2", length = 500)
    private String image2;

    @Column(name = "image_3", length = 500)
    private String image3;

    @Column(name = "lien_achat_externe", length = 1000)
    private String lienAchatExterne;

    @Column(name = "achetable_sur_plateforme")
    private Boolean achetableSurPlateforme = false;

    @Column(name = "type_peau_cible", length = 50)
    private String typePeauCible;

    @Column(name = "age_min")
    private Integer ageMin;

    @Column(name = "age_max")
    private Integer ageMax;

    @Column(columnDefinition = "TEXT")
    private String ingredients;

    @Column(name = "mode_emploi", columnDefinition = "TEXT")
    private String modeEmploi;

    @Column(name = "contenance_ml")
    private Integer contenanceMl;

    private Boolean actif = true;

    @Column(name = "approuve_par_admin")
    private Boolean approuveParAdmin = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "produit_tags",
            joinColumns = @JoinColumn(name = "produit_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<TagProduit> tags = new HashSet<>();
}
