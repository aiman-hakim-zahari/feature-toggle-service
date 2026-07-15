package com.example.featuretoggle.dto;

import java.time.LocalDateTime;

public record FeatureFlagResponse(
    Long id,
    String flagKey,
    String name,
    String description,
    boolean enabled,
    int rolloutPercentage,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
