package com.example.featuretoggle.dto;

public record FlagEvaluationResponse(
    String flagKey,
    boolean enabled,
    EvaluationReason reason
) {}
