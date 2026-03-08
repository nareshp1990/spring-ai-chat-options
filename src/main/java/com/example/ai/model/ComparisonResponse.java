package com.example.ai.model;

import lombok.Builder;

import java.util.List;

@Builder
public record ComparisonResponse(
        String setting,
        String description,
        String prompt,
        List<ComparisonEntry> comparisons
) {
    @Builder
    public record ComparisonEntry(
            String label,
            Object value,
            String explanation,
            String response
    ) {}
}
