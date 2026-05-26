package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.Marque;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MarqueRepository extends JpaRepository<Marque, Long> {

    Optional<Marque> findByUtilisateurId(Long utilisateurId);

    List<Marque> findByValideParAdmin(Boolean valide);

    long countByValideParAdminTrue();

    long countByValideParAdminFalse();

    @Query("SELECT m FROM Marque m JOIN FETCH m.utilisateur ORDER BY m.createdAt DESC")
    List<Marque> findAllWithUtilisateur();

    @Query("SELECT m FROM Marque m JOIN FETCH m.utilisateur WHERE m.valideParAdmin = :valide ORDER BY m.createdAt DESC")
    List<Marque> findByValideParAdminWithUtilisateur(Boolean valide);

    @Query("SELECT m FROM Marque m JOIN FETCH m.utilisateur WHERE m.id = :id")
    Optional<Marque> findByIdWithUtilisateur(Long id);
}
