package com.skindiagnosia.model.dto.marque;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProduitMarqueRequest {

    @NotBlank
    @Size(max = 300)
    private String nom;

    private String description;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal prix;

    private BigDecimal prixPromo;
    private Integer stock;
    private String imagePrincipale;
    private String lienAchatExterne;
    private Boolean achetableSurPlateforme;
    private String typePeauCible;
    private Long categorieId;
}
