package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.AnalysePeau;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AnalysePeauRepository extends JpaRepository<AnalysePeau, Long> {

    List<AnalysePeau> findByUtilisateurIdOrderByDateAnalyseDesc(Long utilisateurId);

    long countByUtilisateurId(Long utilisateurId);

    @Query("SELECT COUNT(DISTINCT a.utilisateur.id) FROM AnalysePeau a WHERE a.utilisateur IS NOT NULL")
    long countDistinctUtilisateursAvecAnalyse();

    @Query("SELECT COUNT(a) FROM AnalysePeau a WHERE a.analyseAnonyme = true")
    long countAnalysesAnonymes();

    @Query("""
            SELECT a FROM AnalysePeau a
            LEFT JOIN FETCH a.utilisateur u
            ORDER BY a.dateAnalyse DESC
            """)
    List<AnalysePeau> findAllWithUtilisateurOrderByDateDesc();
}
