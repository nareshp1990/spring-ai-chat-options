package com.example.ai.service;

import com.example.ai.model.ComparisonResponse;
import com.example.ai.model.ComparisonResponse.ComparisonEntry;
import com.example.ai.model.LlmSettingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LlmSettingsService {

    private final ChatClient chatClient;

    // -------------------------------------------------------------------------
    // 1. TEMPERATURE
    // Controls randomness: 0.0 = deterministic, 2.0 = very random/creative
    // -------------------------------------------------------------------------

    public LlmSettingResponse demonstrateTemperature(double temperature, String prompt) {
        String response = chatClient.prompt()
                .user(prompt)
                .options(OpenAiChatOptions.builder()
                        .temperature(temperature)
                        .build())
                .call()
                .content();

        return LlmSettingResponse.builder()
                .setting("Temperature")
                .description("Controls randomness in token selection. " +
                        "Lower values (0.0) produce deterministic, focused responses. " +
                        "Higher values (1.0-2.0) produce creative, diverse outputs.")
                .settingValue(temperature)
                .prompt(prompt)
                .response(response)
                .build();
    }

    public ComparisonResponse compareTemperature(String prompt) {
        String lowTempResponse = callWithOptions(prompt,
                OpenAiChatOptions.builder().temperature(0.1).build());
        String highTempResponse = callWithOptions(prompt,
                OpenAiChatOptions.builder().temperature(1.5).build());

        return ComparisonResponse.builder()
                .setting("Temperature")
                .description("Lower temperature = more deterministic & factual. " +
                        "Higher temperature = more creative & varied.")
                .prompt(prompt)
                .comparisons(List.of(
                        ComparisonEntry.builder()
                                .label("Low Temperature (0.1)")
                                .value(0.1)
                                .explanation("Nearly deterministic. Best for factual Q&A, code generation, data extraction.")
                                .response(lowTempResponse)
                                .build(),
                        ComparisonEntry.builder()
                                .label("High Temperature (1.5)")
                                .value(1.5)
                                .explanation("Very creative and diverse. Best for brainstorming, storytelling, creative writing.")
                                .response(highTempResponse)
                                .build()
                ))
                .build();
    }

    // -------------------------------------------------------------------------
    // 2. TOP P (Nucleus Sampling)
    // Considers only the top P probability mass of tokens.
    // topP=0.1 → only top 10% likely tokens; topP=1.0 → all tokens considered
    // -------------------------------------------------------------------------

    public LlmSettingResponse demonstrateTopP(double topP, String prompt) {
        String response = chatClient.prompt()
                .user(prompt)
                .options(OpenAiChatOptions.builder()
                        .topP(topP)
                        .build())
                .call()
                .content();

        return LlmSettingResponse.builder()
                .setting("Top P (Nucleus Sampling)")
                .description("Limits token selection to the smallest set whose cumulative probability >= topP. " +
                        "Low topP (0.1) = confident, focused responses. " +
                        "High topP (0.9) = more diverse, considers less likely tokens.")
                .settingValue(topP)
                .prompt(prompt)
                .response(response)
                .build();
    }

    public ComparisonResponse compareTopP(String prompt) {
        String lowTopP = callWithOptions(prompt,
                OpenAiChatOptions.builder().topP(0.1).build());
        String highTopP = callWithOptions(prompt,
                OpenAiChatOptions.builder().topP(0.95).build());

        return ComparisonResponse.builder()
                .setting("Top P (Nucleus Sampling)")
                .description("Controls diversity via nucleus sampling. " +
                        "Note: Only tune Top P OR Temperature, not both simultaneously.")
                .prompt(prompt)
                .comparisons(List.of(
                        ComparisonEntry.builder()
                                .label("Low Top P (0.1)")
                                .value(0.1)
                                .explanation("Only top 10% probable tokens considered. Precise, confident answers.")
                                .response(lowTopP)
                                .build(),
                        ComparisonEntry.builder()
                                .label("High Top P (0.95)")
                                .value(0.95)
                                .explanation("95% of the probability mass. More diverse and varied output.")
                                .response(highTopP)
                                .build()
                ))
                .build();
    }

    // -------------------------------------------------------------------------
    // 3. MAX TOKENS (Max Length)
    // Limits the number of tokens generated in the response.
    // Prevents overly long responses and controls cost.
    // -------------------------------------------------------------------------

    public LlmSettingResponse demonstrateMaxTokens(int maxTokens, String prompt) {
        String response = chatClient.prompt()
                .user(prompt)
                .options(OpenAiChatOptions.builder()
                        .maxTokens(maxTokens)
                        .build())
                .call()
                .content();

        return LlmSettingResponse.builder()
                .setting("Max Tokens (Max Length)")
                .description("Sets the maximum number of tokens the model will generate. " +
                        "Prevents overly long responses and controls computational cost. " +
                        "Response may be truncated mid-sentence if limit is reached.")
                .settingValue(maxTokens)
                .prompt(prompt)
                .response(response)
                .build();
    }

    public ComparisonResponse compareMaxTokens(String prompt) {
        String shortResponse = callWithOptions(prompt,
                OpenAiChatOptions.builder().maxTokens(30).build());
        String longResponse = callWithOptions(prompt,
                OpenAiChatOptions.builder().maxTokens(300).build());

        return ComparisonResponse.builder()
                .setting("Max Tokens (Max Length)")
                .description("Controls response length. Short limit = concise/truncated. Long limit = full detailed response.")
                .prompt(prompt)
                .comparisons(List.of(
                        ComparisonEntry.builder()
                                .label("Short (30 tokens)")
                                .value(30)
                                .explanation("Very short, may cut off response. Useful for one-line answers or previews.")
                                .response(shortResponse)
                                .build(),
                        ComparisonEntry.builder()
                                .label("Long (300 tokens)")
                                .value(300)
                                .explanation("Full detailed response allowed. Suitable for explanations and descriptions.")
                                .response(longResponse)
                                .build()
                ))
                .build();
    }

    // -------------------------------------------------------------------------
    // 4. STOP SEQUENCES
    // Specific strings that tell the model to stop generating when encountered.
    // Useful for structured outputs (lists, code, dialogs).
    // -------------------------------------------------------------------------

    public LlmSettingResponse demonstrateStopSequences(List<String> stopSequences, String prompt) {
        String response = chatClient.prompt()
                .user(prompt)
                .options(OpenAiChatOptions.builder()
                        .stop(stopSequences)
                        .build())
                .call()
                .content();

        return LlmSettingResponse.builder()
                .setting("Stop Sequences")
                .description("Specific strings that halt token generation when encountered. " +
                        "Use to control structure: stop after N list items, after a code block, etc.")
                .settingValue(stopSequences)
                .prompt(prompt)
                .response(response)
                .build();
    }

    public ComparisonResponse compareStopSequences(String prompt) {
        // Without stop sequence - gets full list
        String noStop = callWithOptions(prompt,
                OpenAiChatOptions.builder().build());
        // With stop at "6." - limits to 5 items
        String withStop = callWithOptions(prompt,
                OpenAiChatOptions.builder().stop(List.of("6.")).build());

        return ComparisonResponse.builder()
                .setting("Stop Sequences")
                .description("Demonstrates how stop sequences control output structure and length.")
                .prompt(prompt)
                .comparisons(List.of(
                        ComparisonEntry.builder()
                                .label("No Stop Sequence")
                                .value("none")
                                .explanation("Model generates freely until max_tokens or natural end.")
                                .response(noStop)
                                .build(),
                        ComparisonEntry.builder()
                                .label("Stop at '6.'")
                                .value("6.")
                                .explanation("Generation halts when '6.' is encountered, limiting output to 5 list items.")
                                .response(withStop)
                                .build()
                ))
                .build();
    }

    // -------------------------------------------------------------------------
    // 5. FREQUENCY PENALTY
    // Penalizes tokens proportionally to how often they appeared so far.
    // Range: -2.0 to 2.0. Positive = reduces repetition.
    // -------------------------------------------------------------------------

    public LlmSettingResponse demonstrateFrequencyPenalty(double penalty, String prompt) {
        String response = chatClient.prompt()
                .user(prompt)
                .options(OpenAiChatOptions.builder()
                        .frequencyPenalty(penalty)
                        .build())
                .call()
                .content();

        return LlmSettingResponse.builder()
                .setting("Frequency Penalty")
                .description("Penalizes tokens based on how frequently they appear in the text so far. " +
                        "Higher values (e.g., 1.5) strongly discourage word repetition. " +
                        "Negative values encourage repetition.")
                .settingValue(penalty)
                .prompt(prompt)
                .response(response)
                .build();
    }

    public ComparisonResponse compareFrequencyPenalty(String prompt) {
        String noPenalty = callWithOptions(prompt,
                OpenAiChatOptions.builder().frequencyPenalty(0.0).build());
        String highPenalty = callWithOptions(prompt,
                OpenAiChatOptions.builder().frequencyPenalty(1.8).build());

        return ComparisonResponse.builder()
                .setting("Frequency Penalty")
                .description("Higher frequency penalty = more diverse vocabulary, less word repetition.")
                .prompt(prompt)
                .comparisons(List.of(
                        ComparisonEntry.builder()
                                .label("No Penalty (0.0)")
                                .value(0.0)
                                .explanation("Model may repeat words naturally. Normal generation behavior.")
                                .response(noPenalty)
                                .build(),
                        ComparisonEntry.builder()
                                .label("High Penalty (1.8)")
                                .value(1.8)
                                .explanation("Model strongly avoids repeating words already used. More varied vocabulary.")
                                .response(highPenalty)
                                .build()
                ))
                .build();
    }

    // -------------------------------------------------------------------------
    // 6. PRESENCE PENALTY
    // Applies a flat penalty to any token that has appeared at least once.
    // Unlike frequency penalty, it doesn't scale with count.
    // Encourages the model to talk about new topics.
    // -------------------------------------------------------------------------

    public LlmSettingResponse demonstratePresencePenalty(double penalty, String prompt) {
        String response = chatClient.prompt()
                .user(prompt)
                .options(OpenAiChatOptions.builder()
                        .presencePenalty(penalty)
                        .build())
                .call()
                .content();

        return LlmSettingResponse.builder()
                .setting("Presence Penalty")
                .description("Applies a one-time flat penalty to tokens that have appeared anywhere in the text. " +
                        "Encourages the model to introduce new topics and concepts. " +
                        "Higher values = more topic diversity, less focus.")
                .settingValue(penalty)
                .prompt(prompt)
                .response(response)
                .build();
    }

    public ComparisonResponse comparePresencePenalty(String prompt) {
        String noPenalty = callWithOptions(prompt,
                OpenAiChatOptions.builder().presencePenalty(0.0).build());
        String highPenalty = callWithOptions(prompt,
                OpenAiChatOptions.builder().presencePenalty(1.8).build());

        return ComparisonResponse.builder()
                .setting("Presence Penalty")
                .description("Higher presence penalty = model avoids re-using tokens that appeared before, introducing new ideas.")
                .prompt(prompt)
                .comparisons(List.of(
                        ComparisonEntry.builder()
                                .label("No Penalty (0.0)")
                                .value(0.0)
                                .explanation("Model stays on topic, may rephrase using same concepts repeatedly.")
                                .response(noPenalty)
                                .build(),
                        ComparisonEntry.builder()
                                .label("High Penalty (1.8)")
                                .value(1.8)
                                .explanation("Model diversifies topics, avoids re-mentioning tokens already used.")
                                .response(highPenalty)
                                .build()
                ))
                .build();
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private String callWithOptions(String prompt, OpenAiChatOptions options) {
        return chatClient.prompt()
                .user(prompt)
                .options(options)
                .call()
                .content();
    }
}
