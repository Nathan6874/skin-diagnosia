package com.skindiagnosia.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "analyses_peau")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysePeau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @Column(name = "nom_contact", length = 150)
    private String nomContact;

    @Column(name = "email_contact")
    private String emailContact;

    @Column(name = "whatsapp_contact", length = 30)
    private String whatsappContact;

    @Column(name = "analyse_anonyme")
    private Boolean analyseAnonyme = false;

    @Column(name = "envoi_email")
    private Boolean envoiEmail = false;

    @Column(name = "envoi_whatsapp")
    private Boolean envoiWhatsapp = false;

    @Column(name = "rapport_envoye")
    private Boolean rapportEnvoye = false;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(name = "date_analyse")
    private LocalDateTime dateAnalyse;

    @Column(name = "age_declare")
    private Integer ageDeclare;

    @Column(name = "type_peau_declare", length = 50)
    private String typePeauDeclare;

    @Column(columnDefinition = "TEXT")
    private String preoccupations;

    @Column(name = "score_acne", precision = 5, scale = 4)
    private BigDecimal scoreAcne;

    @Column(name = "score_rides", precision = 5, scale = 4)
    private BigDecimal scoreRides;

    @Column(name = "score_cernes", precision = 5, scale = 4)
    private BigDecimal scoreCernes;

    @Column(name = "score_pores", precision = 5, scale = 4)
    private BigDecimal scorePores;

    @Column(name = "score_taches", precision = 5, scale = 4)
    private BigDecimal scoreTaches;

    @Column(name = "score_rougeurs", precision = 5, scale = 4)
    private BigDecimal scoreRougeurs;

    @Column(name = "score_teint_terne", precision = 5, scale = 4)
    private BigDecimal scoreTeintTerne;

    @Column(name = "score_global", precision = 5, scale = 4)
    private BigDecimal scoreGlobal;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "resultat_brut_ia", columnDefinition = "jsonb")
    private Map<String, Object> resultatBrutIa;

    @Column(columnDefinition = "TEXT")
    private String conseils;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "analyse", cascade = CascadeType.ALL)
    @Builder.Default
    private List<RecommandationProduit> recommandations = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (dateAnalyse == null) {
            dateAnalyse = LocalDateTime.now();
        }
        createdAt = LocalDateTime.now();
    }
}
