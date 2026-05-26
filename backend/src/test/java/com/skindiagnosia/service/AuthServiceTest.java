package com.skindiagnosia.service;

import com.skindiagnosia.model.dto.LoginRequest;
import com.skindiagnosia.model.dto.RegisterRequest;
import com.skindiagnosia.model.entity.Role;
import com.skindiagnosia.repository.MarqueRepository;
import com.skindiagnosia.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private MarqueRepository marqueRepository;

    @Test
    void registerUser_et_login() {
        RegisterRequest register = new RegisterRequest();
        register.setNomComplet("Test User");
        register.setEmail("test@example.com");
        register.setMotDePasse("Password123!");
        register.setRole(Role.ROLE_USER);

        var auth = authService.register(register);
        assertThat(auth.getAccessToken()).isNotBlank();
        assertThat(auth.getRole()).isEqualTo(Role.ROLE_USER);

        LoginRequest login = new LoginRequest();
        login.setEmail("test@example.com");
        login.setMotDePasse("Password123!");

        var loginResponse = authService.login(login);
        assertThat(loginResponse.getAccessToken()).isNotBlank();
        assertThat(utilisateurRepository.findByEmail("test@example.com")).isPresent();
    }

    @Test
    void registerMarque_creeProfilMarque() {
        RegisterRequest register = new RegisterRequest();
        register.setNomComplet("Marque Test");
        register.setEmail("marque@example.com");
        register.setMotDePasse("Password123!");
        register.setRole(Role.ROLE_MARQUE);
        register.setNomMarque("Ma Belle Peau");

        var auth = authService.register(register);
        assertThat(auth.getMarqueId()).isNotNull();
        assertThat(marqueRepository.findById(auth.getMarqueId())).isPresent();
    }
}
