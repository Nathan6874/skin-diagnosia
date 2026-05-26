package com.skindiagnosia.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "marques")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Marque extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @Column(name = "nom_marque", nullable = false, length = 200)
    private String nomMarque;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "site_web", length = 500)
    private String siteWeb;

    private String instagram;
    private String facebook;
    private String adresse;
    private String ville;
    private String pays;

    @Column(name = "valide_par_admin")
    private Boolean valideParAdmin = false;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Column(name = "commentaire_admin", columnDefinition = "TEXT")
    private String commentaireAdmin;

    @Column(name = "stripe_customer_id", length = 100)
    private String stripeCustomerId;

    @OneToMany(mappedBy = "marque", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Produit> produits = new ArrayList<>();

    @OneToMany(mappedBy = "marque", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Abonnement> abonnements = new ArrayList<>();
}
