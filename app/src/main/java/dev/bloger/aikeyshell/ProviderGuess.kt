package dev.bloger.aikeyshell

sealed interface Guess {
    data class Known(val id: String, val label: String) : Guess
    object Unknown : Guess
}

object ProviderGuess {
    fun guess(apiKey: String, endpointHint: String): Guess {
        val k = apiKey.trim().lowercase()
        val e = endpointHint.trim().lowercase()

        return when {
            k.startsWith("gsk_") || "groq" in e -> Guess.Known("groq", "Groq-подобный")
            k.startsWith("sk-ant") || "anthropic" in e || "claude" in e -> Guess.Known("claude", "Claude-подобный")
            k.startsWith("aiza") || "gemini" in e || "googleapis" in e || "generativelanguage" in e -> Guess.Known("gemini", "Gemini-подобный")
            k.startsWith("xai-") || "x.ai" in e || "grok" in e -> Guess.Known("grok", "Grok-подобный")
            k.startsWith("hf_") || "huggingface" in e -> Guess.Known("hf", "HF-подобный")
            "deepseek" in k || "deepseek" in e -> Guess.Known("deepseek", "DeepSeek-подобный")
            "mistral" in e || "ministral" in e -> Guess.Known("mistral", "Mistral-подобный")
            "openrouter" in e -> Guess.Known("openrouter", "OpenRouter-подобный")
            "azure" in e || "openai.azure" in e -> Guess.Known("gpt", "Azure OpenAI-подобный")
            k.startsWith("sk-") || "openai" in e -> Guess.Known("gpt", "GPT-подобный")
            k.startsWith("co-") || "cohere" in e -> Guess.Known("terminal", "Cohere-подобный")
            else -> Guess.Unknown
        }
    }
}
