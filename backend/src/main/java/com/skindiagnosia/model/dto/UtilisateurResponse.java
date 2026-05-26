package com.skindiagnosia.model.dto;

import com.skindiagnosia.model.entity.Role;
import com.skindiagnosia.model.entity.Utilisateur;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UtilisateurResponse {

    private Long id;
    private String nomComplet;
    private String email;
    private String telephone;
    private Role role;
    private Long marqueId;
    private Boolean emailVerifie;
    private LocalDateTime dateInscription;

    public static UtilisateurResponse from(Utilisateur u) {
        return UtilisateurResponse.builder()
                .id(u.getId())
                .nomComplet(u.getNomComplet())
                .email(u.getEmail())
                .telephone(u.getTelephone())
                .role(u.getRole())
                .marqueId(u.getMarqueId())
                .emailVerifie(u.getEmailVerifie())
                .dateInscription(u.getDateInscription())
                .build();
    }
}
