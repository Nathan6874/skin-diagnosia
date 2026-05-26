package com.skindiagnosia.model.dto.marque;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MarqueProfilRequest {

    @Size(max = 200)
    private String nomMarque;

    private String description;
    private String siteWeb;
    private String instagram;
    private String ville;
    private String pays;
}
