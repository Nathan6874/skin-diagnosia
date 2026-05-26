package com.skindiagnosia.model.dto.admin;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AdminStatsDto {

    private long utilisateurs;
    private long utilisateursSimples;
    private long marquesTotal;
    private long marquesActives;
    private long marquesEnAttente;
    private long analysesTotal;
    private long utilisateursAyantAnalyse;
    private long analysesAnonymes;
    private long produitsTotal;
    private long produitsEnAttente;
    private long produitsApprouves;
    private long commandesTotal;
    private BigDecimal chiffreAffaires;
}
