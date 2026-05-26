package com.skindiagnosia.model.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class AnalyseResultat {

    private Long analyseId;
    private BigDecimal scoreAcne;
    private BigDecimal scoreRides;
    private BigDecimal scoreCernes;
    private BigDecimal scorePores;
    private BigDecimal scoreTaches;
    private BigDecimal scoreRougeurs;
    private BigDecimal scoreTeintTerne;
    private BigDecimal scoreGlobal;
    private String conseils;
    private String typePeauDetecte;
    private List<ProduitRecommandation> produitsRecommandes;
}
