# Spring AI — LLM Settings Deep Dive

A practical Spring Boot application demonstrating all key **LLM (Large Language Model) settings** from [Prompting Guide — LLM Settings](https://www.promptingguide.ai/introduction/settings), using **Spring AI** with a **Docker Model Runner** (local Ollama-compatible inference).

---

## Concepts Covered

| Setting | What It Controls |
|---|---|
| **Temperature** | Randomness / creativity of output |
| **Top P** | Diversity via nucleus sampling |
| **Max Tokens** | Maximum response length |
| **Stop Sequences** | Strings that halt generation |
| **Frequency Penalty** | Penalizes repeated words (proportional to count) |
| **Presence Penalty** | Penalizes any previously-used token (flat penalty) |

---

## Tech Stack

| Component | Version |
|---|---|
| Spring Boot | 4.0.3 |
| Spring AI | 2.0.0-M2 |
| Java | 21 |
| Model Backend | Docker Model Runner (`ai/llama3.2:latest`) |

---

## Architecture

```
Client (HTTP)
    │
    ▼
LlmSettingsController   ← REST endpoints per LLM setting
    │
    ▼
LlmSettingsService      ← Calls ChatClient with OpenAiChatOptions
    │
    ▼
OpenAI-compatible API   ← Docker Model Runner (port 12434)
    │
    ▼
ai/llama3.2:latest      ← Local LLM (no API key needed)
```

---

## Prerequisites

### 1. Docker Desktop with Model Runner

Docker Model Runner provides an OpenAI-compatible API on `localhost:12434`.

```bash
# Pull the model (if not already done)
docker model pull ai/llama3.2:latest

# Verify model runner is active
curl http://localhost:12434/engines/llama.cpp/v1/models
```

### 2. Java 21 + Maven

```bash
java -version   # must be 21+
./mvnw -v
```

---

## Configuration

`src/main/resources/application.yaml`:

```yaml
spring:
  application:
    name: spring-ai-chat-options
  ai:
    openai:
      base-url: http://localhost:12434/engines/llama.cpp   # Docker Model Runner
      api-key: docker-model-runner                          # Any non-empty value
      chat:
        options:
          model: ai/llama3.2:latest
          temperature: 0.7

server:
  port: 8085
```

> Spring AI's OpenAI client automatically appends `/v1` to `base-url`, so do **not** include `/v1` in the config.

---

## Build & Run

```bash
# Build
./mvnw clean package -DskipTests

# Run
./mvnw spring-boot:run
```

Application starts on `http://localhost:8085`.

---

## API Reference

All endpoints accept a `prompt` query parameter (with sensible defaults). Each returns a JSON explaining the setting and the actual model response.

### Base URL: `http://localhost:8085/api/llm-settings`

---

### 1. Temperature

**Concept:** Controls how random/creative the model is.

- `0.0` → deterministic, always picks the most likely token
- `1.0+` → creative, explores less likely tokens
- **Rule:** Use low temperature for facts/code; high temperature for creativity

**Endpoints:**

```bash
# Single value demo
GET /temperature?value=0.1&prompt=What is the capital of France?
GET /temperature?value=1.5&prompt=Write a short poem about the ocean.

# Side-by-side comparison (low 0.1 vs high 1.5)
GET /temperature/compare?prompt=Write a short poem about the ocean.
```

**Example response:**
```json
{
  "setting": "Temperature",
  "description": "Controls randomness in token selection...",
  "settingValue": 0.7,
  "prompt": "What is 2 plus 2",
  "response": "2 + 2 = 4"
}
```

---

### 2. Top P (Nucleus Sampling)

**Concept:** Selects the smallest set of tokens whose cumulative probability ≥ topP.

- `topP=0.1` → only consider the top 10% most likely tokens (focused)
- `topP=0.95` → consider tokens covering 95% of probability mass (diverse)
- **Rule:** Only adjust Top P **or** Temperature, not both simultaneously

**Endpoints:**

```bash
# Single value demo
GET /top-p?value=0.1&prompt=Explain quantum computing in simple terms.
GET /top-p?value=0.95&prompt=Explain quantum computing in simple terms.

# Side-by-side comparison
GET /top-p/compare?prompt=Explain quantum computing in simple terms.
```

---

### 3. Max Tokens (Max Length)

**Concept:** Hard limit on the number of tokens generated.

- Prevents overly long responses
- Controls API cost
- Response may be **truncated mid-sentence** if the limit is hit

**Endpoints:**

```bash
# Short limit — observe truncation
GET /max-tokens?value=20&prompt=Explain the history of the internet.

# Normal limit — full response
GET /max-tokens?value=300&prompt=Explain the history of the internet.

# Side-by-side comparison (30 vs 300 tokens)
GET /max-tokens/compare?prompt=Explain the history of the internet.
```

---

### 4. Stop Sequences

**Concept:** Specific strings that immediately halt token generation when encountered.

- Useful to **control output structure**: limit lists, stop after code blocks, end dialogs
- Classic example: use `"11."` to allow a numbered list of exactly 10 items

**Endpoints:**

```bash
# Stop generation when "6." is encountered — limits a numbered list to 5 items
GET /stop-sequences?stopAt=6.&prompt=List 10 colors numbered 1-10.

# Compare: no stop vs stop at "6."
GET /stop-sequences/compare?prompt=List 10 programming languages numbered 1-10.
```

**What you'll observe:**
- Without stop sequence: full list of 10 items
- With `stopAt=6.`: generation halts after item 5 (before "6." appears)

---

### 5. Frequency Penalty

**Concept:** Penalizes tokens **proportional to how many times** they have already appeared.

- `0.0` → no penalty, model may repeat words
- `1.8` → strong penalty, model uses diverse vocabulary
- Range: `-2.0` to `2.0`
- **Rule:** Adjust Frequency Penalty **or** Presence Penalty, not both

**Endpoints:**

```bash
# No penalty — may repeat words
GET /frequency-penalty?value=0.0&prompt=Describe the benefits of exercise in 3 sentences.

# High penalty — diverse vocabulary
GET /frequency-penalty?value=1.8&prompt=Describe the benefits of exercise in 3 sentences.

# Side-by-side comparison
GET /frequency-penalty/compare?prompt=Describe the benefits of exercise in 3 sentences.
```

**Frequency vs Presence Penalty:**

| Penalty | How it works |
|---|---|
| **Frequency** | Penalty scales with how often the token appeared. More repeats = bigger penalty. |
| **Presence** | Flat penalty for any token that appeared at least once. Encourages new topics. |

---

### 6. Presence Penalty

**Concept:** Applies a **flat, one-time penalty** to any token that has appeared at all in the output.

- Unlike frequency penalty, it doesn't scale with count
- Encourages the model to **introduce new topics** rather than elaborating on existing ones
- Range: `-2.0` to `2.0`

**Endpoints:**

```bash
# No penalty — model stays focused on topic
GET /presence-penalty?value=0.0&prompt=Tell me about technology advancements in 3 sentences.

# High penalty — model diversifies topics more aggressively
GET /presence-penalty?value=1.8&prompt=Tell me about technology advancements in 3 sentences.

# Side-by-side comparison
GET /presence-penalty/compare?prompt=Tell me about technology advancements in 3 sentences.
```

---

## Quick Test — All Endpoints

```bash
# 1. Temperature
curl "http://localhost:8085/api/llm-settings/temperature?value=0.1&prompt=What+is+the+capital+of+France"

# 2. Top P
curl "http://localhost:8085/api/llm-settings/top-p?value=0.1&prompt=Name+a+color"

# 3. Max Tokens
curl "http://localhost:8085/api/llm-settings/max-tokens?value=20&prompt=Explain+the+internet"

# 4. Stop Sequences
curl "http://localhost:8085/api/llm-settings/stop-sequences?stopAt=6.&prompt=List+10+colors+numbered+1-10"

# 5. Frequency Penalty
curl "http://localhost:8085/api/llm-settings/frequency-penalty?value=1.8&prompt=Describe+exercise+benefits"

# 6. Presence Penalty
curl "http://localhost:8085/api/llm-settings/presence-penalty?value=1.8&prompt=Tell+me+about+technology"

# Compare endpoints (side-by-side)
curl "http://localhost:8085/api/llm-settings/temperature/compare?prompt=Write+one+sentence+about+the+sky"
curl "http://localhost:8085/api/llm-settings/top-p/compare?prompt=Explain+quantum+computing"
curl "http://localhost:8085/api/llm-settings/max-tokens/compare?prompt=Explain+the+history+of+the+internet"
curl "http://localhost:8085/api/llm-settings/stop-sequences/compare"
curl "http://localhost:8085/api/llm-settings/frequency-penalty/compare"
curl "http://localhost:8085/api/llm-settings/presence-penalty/compare"
```

---

## Response Shapes

### Single Setting Response

```json
{
  "setting": "Temperature",
  "description": "Controls randomness in token selection...",
  "settingValue": 0.1,
  "prompt": "What is the capital of France?",
  "response": "Paris."
}
```

### Comparison Response

```json
{
  "setting": "Temperature",
  "description": "Lower temperature = more deterministic...",
  "prompt": "Write a short poem about the ocean.",
  "comparisons": [
    {
      "label": "Low Temperature (0.1)",
      "value": 0.1,
      "explanation": "Nearly deterministic. Best for factual Q&A...",
      "response": "The ocean is deep and vast..."
    },
    {
      "label": "High Temperature (1.5)",
      "value": 1.5,
      "explanation": "Very creative and diverse. Best for brainstorming...",
      "response": "A dancing sea of dreams and salt..."
    }
  ]
}
```

---

## Key Takeaways

| Setting | When to Use Low | When to Use High |
|---|---|---|
| Temperature | Factual Q&A, code, SQL | Creative writing, brainstorming |
| Top P | Confident, single-answer responses | Diverse, exploratory responses |
| Max Tokens | Short answers, previews | Full explanations, summaries |
| Stop Sequences | Always use to control structured output | N/A |
| Frequency Penalty | Allow natural repetition | Enforce vocabulary diversity |
| Presence Penalty | Stay focused on one topic | Explore multiple different topics |

> Do NOT combine **Temperature + Top P** together, or **Frequency + Presence Penalty** together. Pick one from each pair.

---

## Project Structure

```
src/main/java/com/example/ai/
├── SpringAiChatOptionsApplication.java   # Entry point
├── config/
│   └── ChatClientConfig.java             # ChatClient bean
├── controller/
│   └── LlmSettingsController.java        # REST endpoints
├── model/
│   ├── LlmSettingResponse.java           # Single demo response
│   └── ComparisonResponse.java           # Side-by-side comparison response
└── service/
    └── LlmSettingsService.java           # Core logic with OpenAiChatOptions

src/main/resources/
└── application.yaml                       # App & Spring AI config
```

---

## Reference

- [Prompting Guide — LLM Settings](https://www.promptingguide.ai/introduction/settings)
- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- [Docker Model Runner](https://docs.docker.com/desktop/features/model-runner/)
- [OpenAI Chat Completions API](https://platform.openai.com/docs/api-reference/chat)
