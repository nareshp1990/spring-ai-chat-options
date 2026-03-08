package com.example.ai.controller;

import com.example.ai.model.ComparisonResponse;
import com.example.ai.model.LlmSettingResponse;
import com.example.ai.service.LlmSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller demonstrating all key LLM settings from:
 * https://www.promptingguide.ai/introduction/settings
 *
 * Each endpoint either demonstrates a single setting value or
 * compares two extremes side-by-side for clear understanding.
 */
@RestController
@RequestMapping("/api/llm-settings")
@RequiredArgsConstructor
public class LlmSettingsController {

    private final LlmSettingsService service;

    // =========================================================================
    // 1. TEMPERATURE
    // =========================================================================

    /**
     * Demonstrate a specific temperature value.
     * Try: temperature=0.1 for factual, temperature=1.5 for creative
     *
     * Example: GET /api/llm-settings/temperature?value=0.1&prompt=What is the capital of France?
     */
    @GetMapping("/temperature")
    public LlmSettingResponse temperature(
            @RequestParam(defaultValue = "0.7") double value,
            @RequestParam(defaultValue = "Write a short poem about the ocean.") String prompt) {
        return service.demonstrateTemperature(value, prompt);
    }

    /**
     * Compare low (0.1) vs high (1.5) temperature side by side.
     *
     * Example: GET /api/llm-settings/temperature/compare?prompt=Write a short poem about the ocean.
     */
    @GetMapping("/temperature/compare")
    public ComparisonResponse temperatureCompare(
            @RequestParam(defaultValue = "Write a short poem about the ocean.") String prompt) {
        return service.compareTemperature(prompt);
    }

    // =========================================================================
    // 2. TOP P (Nucleus Sampling)
    // =========================================================================

    /**
     * Demonstrate a specific Top P value.
     * Try: topP=0.1 for focused, topP=0.95 for diverse
     *
     * Example: GET /api/llm-settings/top-p?value=0.1&prompt=Explain quantum computing.
     */
    @GetMapping("/top-p")
    public LlmSettingResponse topP(
            @RequestParam(defaultValue = "0.9") double value,
            @RequestParam(defaultValue = "Explain quantum computing in simple terms.") String prompt) {
        return service.demonstrateTopP(value, prompt);
    }

    /**
     * Compare low (0.1) vs high (0.95) Top P side by side.
     *
     * Example: GET /api/llm-settings/top-p/compare?prompt=Explain quantum computing.
     */
    @GetMapping("/top-p/compare")
    public ComparisonResponse topPCompare(
            @RequestParam(defaultValue = "Explain quantum computing in simple terms.") String prompt) {
        return service.compareTopP(prompt);
    }

    // =========================================================================
    // 3. MAX TOKENS (Max Length)
    // =========================================================================

    /**
     * Demonstrate a specific max tokens limit.
     * Try: maxTokens=20 to see truncation, maxTokens=500 for full response
     *
     * Example: GET /api/llm-settings/max-tokens?value=30&prompt=Explain the history of the internet.
     */
    @GetMapping("/max-tokens")
    public LlmSettingResponse maxTokens(
            @RequestParam(defaultValue = "150") int value,
            @RequestParam(defaultValue = "Explain the history of the internet.") String prompt) {
        return service.demonstrateMaxTokens(value, prompt);
    }

    /**
     * Compare short (30) vs long (300) max tokens side by side.
     *
     * Example: GET /api/llm-settings/max-tokens/compare?prompt=Explain the history of the internet.
     */
    @GetMapping("/max-tokens/compare")
    public ComparisonResponse maxTokensCompare(
            @RequestParam(defaultValue = "Explain the history of the internet.") String prompt) {
        return service.compareMaxTokens(prompt);
    }

    // =========================================================================
    // 4. STOP SEQUENCES
    // =========================================================================

    /**
     * Demonstrate stop sequences.
     * The stop string halts generation when encountered.
     *
     * Example: GET /api/llm-settings/stop-sequences?stopAt=6.&prompt=List 10 programming languages numbered 1-10.
     */
    @GetMapping("/stop-sequences")
    public LlmSettingResponse stopSequences(
            @RequestParam(defaultValue = "6.") String stopAt,
            @RequestParam(defaultValue = "List 10 programming languages numbered 1-10.") String prompt) {
        return service.demonstrateStopSequences(List.of(stopAt), prompt);
    }

    /**
     * Compare no stop sequence vs stop at "6." (limits numbered list to 5 items).
     *
     * Example: GET /api/llm-settings/stop-sequences/compare
     */
    @GetMapping("/stop-sequences/compare")
    public ComparisonResponse stopSequencesCompare(
            @RequestParam(defaultValue = "List 10 programming languages numbered 1-10.") String prompt) {
        return service.compareStopSequences(prompt);
    }

    // =========================================================================
    // 5. FREQUENCY PENALTY
    // =========================================================================

    /**
     * Demonstrate a specific frequency penalty.
     * Range: -2.0 to 2.0. Positive = less repetition of already-used words.
     *
     * Example: GET /api/llm-settings/frequency-penalty?value=1.8&prompt=Describe the benefits of exercise.
     */
    @GetMapping("/frequency-penalty")
    public LlmSettingResponse frequencyPenalty(
            @RequestParam(defaultValue = "0.0") double value,
            @RequestParam(defaultValue = "Describe the benefits of exercise in 3 sentences.") String prompt) {
        return service.demonstrateFrequencyPenalty(value, prompt);
    }

    /**
     * Compare no penalty (0.0) vs high penalty (1.8) side by side.
     * Observe vocabulary diversity changes.
     *
     * Example: GET /api/llm-settings/frequency-penalty/compare
     */
    @GetMapping("/frequency-penalty/compare")
    public ComparisonResponse frequencyPenaltyCompare(
            @RequestParam(defaultValue = "Describe the benefits of exercise in 3 sentences.") String prompt) {
        return service.compareFrequencyPenalty(prompt);
    }

    // =========================================================================
    // 6. PRESENCE PENALTY
    // =========================================================================

    /**
     * Demonstrate a specific presence penalty.
     * Range: -2.0 to 2.0. Positive = discourages re-using any already-used token.
     *
     * Example: GET /api/llm-settings/presence-penalty?value=1.8&prompt=Tell me about technology.
     */
    @GetMapping("/presence-penalty")
    public LlmSettingResponse presencePenalty(
            @RequestParam(defaultValue = "0.0") double value,
            @RequestParam(defaultValue = "Tell me about technology advancements in 3 sentences.") String prompt) {
        return service.demonstratePresencePenalty(value, prompt);
    }

    /**
     * Compare no penalty (0.0) vs high penalty (1.8) side by side.
     * Observe how the model introduces different topics/concepts.
     *
     * Example: GET /api/llm-settings/presence-penalty/compare
     */
    @GetMapping("/presence-penalty/compare")
    public ComparisonResponse presencePenaltyCompare(
            @RequestParam(defaultValue = "Tell me about technology advancements in 3 sentences.") String prompt) {
        return service.comparePresencePenalty(prompt);
    }
}
