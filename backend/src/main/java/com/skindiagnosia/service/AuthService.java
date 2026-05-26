package com.skindiagnosia.service;

import com.skindiagnosia.exception.BusinessException;
import com.skindiagnosia.model.dto.AuthResponse;
import com.skindiagnosia.model.dto.LoginRequest;
import com.skindiagnosia.model.dto.RegisterRequest;
import com.skindiagnosia.model.dto.UtilisateurResponse;
import com.skindiagnosia.model.entity.Marque;
import com.skindiagnosia.model.entity.Role;
import com.skindiagnosia.model.entity.TokenInvalide;
import com.skindiagnosia.model.entity.Utilisateur;
import com.skindiagnosia.repository.MarqueRepository;
import com.skindiagnosia.repository.TokenInvalideRepository;
import com.skindiagnosia.repository.UtilisateurRepository;
import com.skindiagnosia.security.JwtTokenProvider;
import com.skindiagnosia.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final MarqueRepository marqueRepository;
    private final TokenInvalideRepository tokenInvalideRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.getRole() == Role.ROLE_ADMIN) {
            throw new BusinessException("Inscription admin non autorisée", HttpStatus.FORBIDDEN);
        }
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Cet email est déjà utilisé");
        }
        String nomMarqueInscription = request.getNomMarque();
        if (request.getRole() == Role.ROLE_MARQUE
                && (nomMarqueInscription == null || nomMarqueInscription.isBlank())) {
            nomMarqueInscription = request.getNomComplet();
        }

        Utilisateur utilisateur = Utilisateur.builder()
                .nomComplet(request.getNomComplet())
                .email(request.getEmail())
                .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
                .telephone(request.getTelephone())
                .role(request.getRole())
                .emailVerifie(false)
                .actif(true)
                .dateInscription(LocalDateTime.now())
                .build();

        utilisateur = utilisateurRepository.save(utilisateur);

        Long marqueId = null;
        if (request.getRole() == Role.ROLE_MARQUE) {
            Marque marque = Marque.builder()
                    .utilisateur(utilisateur)
                    .nomMarque(nomMarqueInscription)
                    .description(request.getDescriptionMarque())
                    .siteWeb(request.getSiteWeb())
                    .valideParAdmin(false)
                    .build();
            marque = marqueRepository.save(marque);
            marqueId = marque.getId();
            utilisateur.setMarqueId(marqueId);
            utilisateur = utilisateurRepository.save(utilisateur);
        }

        UserPrincipal principal = new UserPrincipal(utilisateur);
        return buildAuthResponse(principal);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getMotDePasse())
        );
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", HttpStatus.NOT_FOUND));
        utilisateur.setDerniereConnexion(LocalDateTime.now());
        utilisateurRepository.save(utilisateur);

        return buildAuthResponse(principal);
    }

    public AuthResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException("Refresh token invalide", HttpStatus.UNAUTHORIZED);
        }
        if (tokenInvalideRepository.existsByToken(refreshToken)) {
            throw new BusinessException("Token révoqué", HttpStatus.UNAUTHORIZED);
        }
        String email = jwtTokenProvider.getEmailFromToken(refreshToken);
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", HttpStatus.NOT_FOUND));
        return buildAuthResponse(new UserPrincipal(utilisateur));
    }

    @Transactional
    public void logout(String accessToken) {
        if (accessToken == null || !jwtTokenProvider.validateToken(accessToken)) {
            return;
        }
        Date expiration = jwtTokenProvider.getExpiration(accessToken);
        LocalDateTime dateExpiration = expiration.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        tokenInvalideRepository.save(TokenInvalide.builder()
                .token(accessToken)
                .dateExpiration(dateExpiration)
                .build());
    }

    public UtilisateurResponse getCurrentUser(UserPrincipal principal) {
        Utilisateur utilisateur = utilisateurRepository.findById(principal.getId())
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", HttpStatus.NOT_FOUND));
        return UtilisateurResponse.from(utilisateur);
    }

    private AuthResponse buildAuthResponse(UserPrincipal principal) {
        return AuthResponse.builder()
                .accessToken(jwtTokenProvider.generateAccessToken(principal))
                .refreshToken(jwtTokenProvider.generateRefreshToken(principal.getEmail()))
                .tokenType("Bearer")
                .utilisateurId(principal.getId())
                .email(principal.getEmail())
                .nomComplet(utilisateurRepository.findById(principal.getId())
                        .map(Utilisateur::getNomComplet)
                        .orElse(""))
                .role(principal.getRole())
                .marqueId(principal.getMarqueId())
                .build();
    }
}
