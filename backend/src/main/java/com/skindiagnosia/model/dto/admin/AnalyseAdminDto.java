package com.skindiagnosia.model.dto.admin;

import com.skindiagnosia.model.entity.AnalysePeau;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AnalyseAdminDto {

    private Long id;
    private LocalDateTime dateAnalyse;
    private Long utilisateurId;
    private String nomComplet;
    private String email;
    private String whatsapp;
    private Boolean anonyme;
    private Boolean envoiEmail;
    private Boolean envoiWhatsapp;
    private Boolean rapportEnvoye;
    private BigDecimal scoreGlobal;
    private Integer age;
    private String typePeau;

    public static AnalyseAdminDto from(AnalysePeau a) {
        String nom = a.getNomContact();
        String email = a.getEmailContact();
        String tel = a.getWhatsappContact();
        Long userId = null;

        if (a.getUtilisateur() != null) {
            userId = a.getUtilisateur().getId();
            if (nom == null) nom = a.getUtilisateur().getNomComplet();
            if (email == null) email = a.getUtilisateur().getEmail();
            if (tel == null) tel = a.getUtilisateur().getTelephone();
        }

        return AnalyseAdminDto.builder()
                .id(a.getId())
                .dateAnalyse(a.getDateAnalyse())
                .utilisateurId(userId)
                .nomComplet(nom != null ? nom : "—")
                .email(email != null ? email : "—")
                .whatsapp(tel)
                .anonyme(Boolean.TRUE.equals(a.getAnalyseAnonyme()))
                .envoiEmail(Boolean.TRUE.equals(a.getEnvoiEmail()))
                .envoiWhatsapp(Boolean.TRUE.equals(a.getEnvoiWhatsapp()))
                .rapportEnvoye(Boolean.TRUE.equals(a.getRapportEnvoye()))
                .scoreGlobal(a.getScoreGlobal())
                .age(a.getAgeDeclare())
                .typePeau(a.getTypePeauDeclare())
                .build();
    }
}
