package dev.bloger.aikeyshell

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import java.security.MessageDigest

object ThemeEngine {
    private const val PREFS = "style_engine"
    private const val KEY_STYLE = "style_id"

    fun styles(): List<Pair<String, String>> = listOf(
        "auto" to "Auto по ключу",
        "deepseek" to "DeepSeek-подобный",
        "groq" to "Groq-подобный",
        "gpt" to "GPT-подобный",
        "claude" to "Claude-подобный",
        "gemini" to "Gemini-подобный",
        "grok" to "Grok-подобный",
        "mistral" to "Mistral-подобный",
        "openrouter" to "OpenRouter-подобный",
        "terminal" to "Terminal green",
        "neon" to "Neon cyan",
        "glass" to "Glass blue",
        "cosmos" to "Cosmos violet",
        "custom" to "Custom из хэша ключа"
    )

    fun styleLabels(): List<String> = styles().map { it.second }
    fun styleIdAt(index: Int): String = styles()[index.coerceIn(styles().indices)].first
    fun indexOfStyle(styleId: String): Int = styles().indexOfFirst { it.first == styleId }.coerceAtLeast(0)

    fun current(context: Context): String = prefs(context).getString(KEY_STYLE, "auto") ?: "auto"

    fun save(context: Context, styleId: String) {
        prefs(context).edit().putString(KEY_STYLE, styleId).apply()
    }

    fun themeFor(styleId: String): Int = when (styleId) {
        "deepseek" -> R.style.Theme_AiKeyShell_Deepseek
        "groq" -> R.style.Theme_AiKeyShell_Groq
        "gpt" -> R.style.Theme_AiKeyShell_Gpt
        "claude" -> R.style.Theme_AiKeyShell_Claude
        "gemini" -> R.style.Theme_AiKeyShell_Gemini
        "grok" -> R.style.Theme_AiKeyShell_Grok
        "mistral" -> R.style.Theme_AiKeyShell_Mistral
        "openrouter" -> R.style.Theme_AiKeyShell_OpenRouter
        "terminal" -> R.style.Theme_AiKeyShell_Terminal
        "neon" -> R.style.Theme_AiKeyShell_Neon
        "glass" -> R.style.Theme_AiKeyShell_Glass
        "cosmos" -> R.style.Theme_AiKeyShell_Cosmos
        else -> R.style.Theme_AiKeyShell
    }

    @ColorInt
    fun accent(context: Context, styleId: String, apiKey: String): Int {
        if (styleId == "custom") return customColor(apiKey)
        val colorRes = when (styleId) {
            "deepseek" -> R.color.deepseek_primary
            "groq" -> R.color.groq_primary
            "gpt" -> R.color.gpt_primary
            "claude" -> R.color.claude_primary
            "gemini" -> R.color.gemini_primary
            "grok" -> R.color.grok_primary
            "mistral" -> R.color.mistral_primary
            "openrouter" -> R.color.openrouter_primary
            "terminal" -> R.color.terminal_primary
            "neon" -> R.color.neon_primary
            "glass" -> R.color.glass_primary
            "cosmos" -> R.color.cosmos_primary
            else -> R.color.custom_primary
        }
        return ContextCompat.getColor(context, colorRes)
    }

    fun titleFor(guess: Guess, styleId: String): String = when (guess) {
        is Guess.Known -> "${guess.label} активен"
        Guess.Unknown -> if (styleId == "custom") "Custom neural shell" else "Выбран стиль: ${styleId.replaceFirstChar { it.uppercase() }}"
    }

    fun hintFor(guess: Guess): String = when (guess) {
        is Guess.Known -> "Определён профиль: ${guess.label}. После сохранения приложение перезапустится."
        Guess.Unknown -> "Неизвестный API: выбери стиль или custom — акцент создастся из ключа."
    }

    @ColorInt
    private fun customColor(seed: String): Int {
        val digest = MessageDigest.getInstance("SHA-256").digest(seed.ifBlank { "ai-key-shell" }.toByteArray())
        val h = ((digest[0].toInt() and 0xff) / 255f) * 360f
        val s = 0.62f + ((digest[1].toInt() and 0xff) / 255f) * 0.25f
        val v = 0.78f + ((digest[2].toInt() and 0xff) / 255f) * 0.18f
        return Color.HSVToColor(floatArrayOf(h, s.coerceIn(0.35f, 0.92f), v.coerceIn(0.55f, 0.96f)))
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
