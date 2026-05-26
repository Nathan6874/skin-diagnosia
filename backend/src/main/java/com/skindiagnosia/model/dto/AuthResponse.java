package com.skindiagnosia.model.dto;

import com.skindiagnosia.model.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long utilisateurId;
    private String email;
    private String nomComplet;
    private Role role;
    private Long marqueId;
}
