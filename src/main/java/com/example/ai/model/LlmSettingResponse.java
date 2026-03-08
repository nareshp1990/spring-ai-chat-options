package com.example.ai.model;

import lombok.Builder;

@Builder
public record LlmSettingResponse(
        String setting,
        String description,
        Object settingValue,
        String prompt,
        String response
) {}
