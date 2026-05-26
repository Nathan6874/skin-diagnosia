package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.Role;
import com.skindiagnosia.model.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    List<Utilisateur> findAllByOrderByDateInscriptionDesc();

    List<Utilisateur> findByRoleOrderByDateInscriptionDesc(Role role);
}
