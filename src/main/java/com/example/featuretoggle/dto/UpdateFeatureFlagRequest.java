package com.example.featuretoggle.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateFeatureFlagRequest(

    @NotBlank
    @Size(max = 150)
    String name,

    @Size(max = 500)
    String description,

    @NotNull
    Boolean enabled,

    @NotNull
    @Min(0)
    @Max(100)
    Integer rolloutPercentage
) {}
