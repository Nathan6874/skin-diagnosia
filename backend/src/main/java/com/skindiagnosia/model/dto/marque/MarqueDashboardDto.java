package com.skindiagnosia.model.dto.marque;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MarqueDashboardDto {

    private Long marqueId;
    private String nomMarque;
    private Boolean valideParAdmin;
    private String commentaireAdmin;
    private String nomProprietaire;
    private String emailProprietaire;

    private long nombreProduits;
    private long produitsApprouves;
    private long produitsEnAttente;

    private boolean abonnementActif;
    private AbonnementMarqueDto abonnementCourant;
    private Integer limiteProduits;
    private boolean peutAjouterProduit;
}
