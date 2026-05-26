package com.skindiagnosia.model.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ProduitRecommandation {

    private Long produitId;
    private String nomProduit;
    private String nomMarque;
    private Long marqueId;
    private BigDecimal prix;
    private String imageUrl;
    private String lienAchat;
    private double scoreMatch;
    private String raison;
}
