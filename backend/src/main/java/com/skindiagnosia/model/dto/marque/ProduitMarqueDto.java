package com.skindiagnosia.model.dto.marque;

import com.skindiagnosia.model.entity.Produit;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ProduitMarqueDto {

    private Long id;
    private String nom;
    private String description;
    private BigDecimal prix;
    private BigDecimal prixPromo;
    private Integer stock;
    private String imagePrincipale;
    private String lienAchatExterne;
    private Boolean achetableSurPlateforme;
    private String typePeauCible;
    private Boolean actif;
    private Boolean approuveParAdmin;
    private LocalDateTime createdAt;

    public static ProduitMarqueDto from(Produit p) {
        return ProduitMarqueDto.builder()
                .id(p.getId())
                .nom(p.getNom())
                .description(p.getDescription())
                .prix(p.getPrix())
                .prixPromo(p.getPrixPromo())
                .stock(p.getStock())
                .imagePrincipale(p.getImagePrincipale())
                .lienAchatExterne(p.getLienAchatExterne())
                .achetableSurPlateforme(p.getAchetableSurPlateforme())
                .typePeauCible(p.getTypePeauCible())
                .actif(p.getActif())
                .approuveParAdmin(p.getApprouveParAdmin())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
