package com.skindiagnosia.model.dto.marque;

import com.skindiagnosia.model.entity.Abonnement;
import com.skindiagnosia.model.entity.StatutAbonnement;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AbonnementMarqueDto {

    private Long id;
    private Long planId;
    private String planNom;
    private BigDecimal prixMensuel;
    private StatutAbonnement statut;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private Integer nombreProduitsMax;
    private Integer analysesParMois;

    public static AbonnementMarqueDto from(Abonnement a) {
        return AbonnementMarqueDto.builder()
                .id(a.getId())
                .planId(a.getPlan().getId())
                .planNom(a.getPlan().getNom())
                .prixMensuel(a.getPlan().getPrixMensuel())
                .statut(a.getStatut())
                .dateDebut(a.getDateDebut())
                .dateFin(a.getDateFin())
                .nombreProduitsMax(a.getPlan().getNombreProduitsMax())
                .analysesParMois(a.getPlan().getAnalysesParMois())
                .build();
    }
}
