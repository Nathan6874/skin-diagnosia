package com.skindiagnosia.service;

import com.skindiagnosia.model.dto.AnalyseResultat;
import com.skindiagnosia.model.dto.ProduitRecommandation;
import com.skindiagnosia.model.entity.Produit;
import com.skindiagnosia.model.entity.TagProduit;
import com.skindiagnosia.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatchingProduitService {

    private static final double SEUIL_PROBLEME = 0.5;
    private static final double SEUIL_MATCH = 0.3;
    private static final int LIMITE = 4;

    private final ProduitRepository produitRepository;

    public List<ProduitRecommandation> recommander(AnalyseResultat analyse) {
        Map<String, BigDecimal> problemes = Map.of(
                "acne", nullSafe(analyse.getScoreAcne()),
                "rides", nullSafe(analyse.getScoreRides()),
                "cernes", nullSafe(analyse.getScoreCernes()),
                "pores_dilates", nullSafe(analyse.getScorePores()),
                "taches_pigmentaires", nullSafe(analyse.getScoreTaches()),
                "rougeurs", nullSafe(analyse.getScoreRougeurs()),
                "teint_terne", nullSafe(analyse.getScoreTeintTerne())
        );

        return produitRepository.findByMarquesActives().stream()
                .map(produit -> calculerScore(produit, problemes))
                .filter(rec -> rec.getScoreMatch() > SEUIL_MATCH)
                .sorted(Comparator.comparingDouble(ProduitRecommandation::getScoreMatch).reversed())
                .limit(LIMITE)
                .collect(Collectors.toList());
    }

    private ProduitRecommandation calculerScore(Produit produit, Map<String, BigDecimal> problemes) {
        double score = 0;
        StringBuilder raison = new StringBuilder();

        for (TagProduit tag : produit.getTags()) {
            String probleme = tag.getProblemePeauAssocie();
            if (probleme != null && problemes.containsKey(probleme)) {
                double scoreProbleme = problemes.get(probleme).doubleValue();
                if (scoreProbleme > SEUIL_PROBLEME) {
                    score += scoreProbleme;
                    raison.append("Traite ").append(probleme).append(" (").append(String.format("%.0f%%", scoreProbleme * 100)).append("). ");
                }
            }
        }

        String lienAchat = produit.getLienAchatExterne();
        if (lienAchat == null && Boolean.TRUE.equals(produit.getAchetableSurPlateforme())) {
            lienAchat = "/produits/" + produit.getId();
        }

        return ProduitRecommandation.builder()
                .produitId(produit.getId())
                .nomProduit(produit.getNom())
                .nomMarque(produit.getMarque().getNomMarque())
                .marqueId(produit.getMarque().getId())
                .prix(produit.getPrix())
                .imageUrl(produit.getImagePrincipale())
                .lienAchat(lienAchat)
                .scoreMatch(score)
                .raison(raison.toString().trim())
                .build();
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
