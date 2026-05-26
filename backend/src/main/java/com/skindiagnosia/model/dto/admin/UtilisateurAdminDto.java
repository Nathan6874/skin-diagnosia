package com.skindiagnosia.model.dto.admin;

import com.skindiagnosia.model.entity.Role;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class UtilisateurAdminDto {

    private Long id;
    private String nomComplet;
    private String email;
    private String telephone;
    private Role role;
    private String roleLibelle;
    private Boolean actif;
    private Boolean banni;
    private LocalDateTime dateInscription;
    private LocalDateTime derniereConnexion;

    private long nombreAnalyses;
    private LocalDateTime derniereAnalyse;
    private boolean aUtiliseIA;

    /** Marque (si ROLE_MARQUE) */
    private Long marqueId;
    private String nomMarque;
    private Boolean marqueValidee;

    /** Abonnement */
    private String planAbonnement;
    private String statutAbonnement;
    private LocalDateTime dateFinAbonnement;

    /** Paiement */
    private String statutPaiement;
    private BigDecimal montantDernierPaiement;
    private LocalDateTime dateDernierPaiement;
    private Boolean paiementAJour;
    private Boolean doitPayer;
    private String libelleSituation;
}
