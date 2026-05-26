package com.skindiagnosia.model.dto;

import com.skindiagnosia.model.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank
    @Size(max = 150)
    private String nomComplet;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8, max = 100)
    private String motDePasse;

    private String telephone;

    @NotNull
    private Role role;

    // Champs marque (si role = ROLE_MARQUE)
    private String nomMarque;
    private String descriptionMarque;
    private String siteWeb;
}
