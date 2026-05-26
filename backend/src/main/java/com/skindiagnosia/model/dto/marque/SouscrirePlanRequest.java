package com.skindiagnosia.model.dto.marque;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SouscrirePlanRequest {

    @NotNull
    private Long planId;
}
