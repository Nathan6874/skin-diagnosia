package com.skindiagnosia.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AnalyseFormRequest {

    private String nomComplet;
    private String email;
    private String whatsapp;
    private boolean anonyme;
    private boolean envoiEmail;
    private boolean envoiWhatsapp;
    private Integer age;
    private String typePeau;
}
