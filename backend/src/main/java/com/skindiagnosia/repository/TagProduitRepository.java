package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.TagProduit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TagProduitRepository extends JpaRepository<TagProduit, Long> {

    Optional<TagProduit> findByNom(String nom);

    List<TagProduit> findByProblemePeauAssocie(String probleme);
}
