package com.skindiagnosia.service;

import com.skindiagnosia.exception.BusinessException;
import com.skindiagnosia.model.dto.AnalyseFormRequest;
import com.skindiagnosia.model.entity.Role;
import com.skindiagnosia.model.entity.Utilisateur;
import com.skindiagnosia.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UtilisateurAnalyseService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Crée ou récupère un compte utilisateur à partir du formulaire d'analyse.
     * Les analyses anonymes sans email ne créent pas de compte.
     */
    @Transactional
    public Utilisateur resoudreUtilisateur(AnalyseFormRequest form) {
        if (form.isAnonyme()) {
            if (form.getEmail() == null || form.getEmail().isBlank()) {
                return null;
            }
            return creerOuMettreAJour(form, true);
        }
        if (form.getEmail() == null || form.getEmail().isBlank()) {
            throw new BusinessException("L'email est obligatoire", HttpStatus.BAD_REQUEST);
        }
        if (form.getNomComplet() == null || form.getNomComplet().isBlank()) {
            throw new BusinessException("Le nom complet est obligatoire", HttpStatus.BAD_REQUEST);
        }
        return creerOuMettreAJour(form, false);
    }

    private Utilisateur creerOuMettreAJour(AnalyseFormRequest form, boolean anonyme) {
        String email = form.getEmail().trim().toLowerCase();
        return utilisateurRepository.findByEmail(email)
                .map(existing -> mettreAJour(existing, form, anonyme))
                .orElseGet(() -> creerNouveau(form, email, anonyme));
    }

    private Utilisateur mettreAJour(Utilisateur u, AnalyseFormRequest form, boolean anonyme) {
        if (!anonyme && form.getNomComplet() != null && !form.getNomComplet().isBlank()) {
            u.setNomComplet(form.getNomComplet().trim());
        }
        if (form.getWhatsapp() != null && !form.getWhatsapp().isBlank()) {
            u.setTelephone(form.getWhatsapp().trim());
        }
        if (u.getRole() != Role.ROLE_USER && u.getRole() != Role.ROLE_ADMIN) {
            return u;
        }
        return utilisateurRepository.save(u);
    }

    private Utilisateur creerNouveau(AnalyseFormRequest form, String email, boolean anonyme) {
        String nom = anonyme
                ? ("Anonyme " + email.split("@")[0])
                : form.getNomComplet().trim();
        Utilisateur u = Utilisateur.builder()
                .nomComplet(nom)
                .email(email)
                .telephone(form.getWhatsapp() != null ? form.getWhatsapp().trim() : null)
                .motDePasse(passwordEncoder.encode(UUID.randomUUID().toString()))
                .role(Role.ROLE_USER)
                .emailVerifie(false)
                .actif(true)
                .dateInscription(LocalDateTime.now())
                .build();
        return utilisateurRepository.save(u);
    }
}
