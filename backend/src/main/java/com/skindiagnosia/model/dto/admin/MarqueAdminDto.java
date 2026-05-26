package com.skindiagnosia.model.dto.admin;

import com.skindiagnosia.model.entity.Marque;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MarqueAdminDto {

    private Long id;
    private String nomMarque;
    private String description;
    private String siteWeb;
    private String ville;
    private String pays;
    private Boolean valideParAdmin;
    private LocalDateTime dateValidation;
    private String commentaireAdmin;
    private String emailProprietaire;
    private String nomProprietaire;
    private LocalDateTime createdAt;

    public static MarqueAdminDto from(Marque m) {
        return MarqueAdminDto.builder()
                .id(m.getId())
                .nomMarque(m.getNomMarque())
                .description(m.getDescription())
                .siteWeb(m.getSiteWeb())
                .ville(m.getVille())
                .pays(m.getPays())
                .valideParAdmin(m.getValideParAdmin())
                .dateValidation(m.getDateValidation())
                .commentaireAdmin(m.getCommentaireAdmin())
                .emailProprietaire(m.getUtilisateur() != null ? m.getUtilisateur().getEmail() : null)
                .nomProprietaire(m.getUtilisateur() != null ? m.getUtilisateur().getNomComplet() : null)
                .createdAt(m.getCreatedAt())
                .build();
    }
}
