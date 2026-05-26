package com.skindiagnosia.model.dto.admin;

import com.skindiagnosia.model.entity.Produit;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Data
@Builder
public class ProduitAdminDto {

    private Long id;
    private String nom;
    private String description;
    private BigDecimal prix;
    private String imagePrincipale;
    private Boolean actif;
    private Boolean approuveParAdmin;
    private Long marqueId;
    private String nomMarque;
    private String tags;
    private LocalDateTime createdAt;

    public static ProduitAdminDto from(Produit p) {
        String tagList = p.getTags() != null
                ? p.getTags().stream().map(t -> t.getNom()).collect(Collectors.joining(", "))
                : "";
        return ProduitAdminDto.builder()
                .id(p.getId())
                .nom(p.getNom())
                .description(p.getDescription())
                .prix(p.getPrix())
                .imagePrincipale(p.getImagePrincipale())
                .actif(p.getActif())
                .approuveParAdmin(p.getApprouveParAdmin())
                .marqueId(p.getMarque() != null ? p.getMarque().getId() : null)
                .nomMarque(p.getMarque() != null ? p.getMarque().getNomMarque() : null)
                .tags(tagList)
                .createdAt(p.getCreatedAt())
                .build();
    }
}
