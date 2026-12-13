package com.dawn.studio.ai

import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

data class GeminiHttpResponse(
    val statusCode: Int,
    val body: String
)

fun interface GeminiHttpTransport {
    @Throws(IOException::class)
    fun postJson(
        url: String,
        body: String,
        connectTimeoutMs: Int,
        readTimeoutMs: Int
    ): GeminiHttpResponse
}

class DefaultGeminiHttpTransport : GeminiHttpTransport {
    override fun postJson(
        url: String,
        body: String,
        connectTimeoutMs: Int,
        readTimeoutMs: Int
    ): GeminiHttpResponse {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            this.connectTimeout = connectTimeoutMs
            this.readTimeout = readTimeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
        }

        return try {
            OutputStreamWriter(connection.outputStream, StandardCharsets.UTF_8).use { writer ->
                writer.write(body)
                writer.flush()
            }

            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseBody = if (stream != null) {
                BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { reader ->
                    reader.readText()
                }
            } else {
                ""
            }

            GeminiHttpResponse(statusCode = statusCode, body = responseBody)
        } finally {
            connection.disconnect()
        }
    }
}

/**
 * Zero-dependency Gemini API client for generating [AiMusicPlan]s via `generateContent`.
 * Automatically falls back to [AiMusicDirector.generateFallbackPlan] when offline,
 * when the API key is blank, or when quota/network/validation errors occur.
 */
class GeminiMusicClient(
    private val apiKey: String = "",
    private val model: String = DEFAULT_MODEL,
    private val connectTimeoutMs: Int = DEFAULT_CONNECT_TIMEOUT_MS,
    private val readTimeoutMs: Int = DEFAULT_READ_TIMEOUT_MS,
    private val maxRetries: Int = DEFAULT_MAX_RETRIES,
    private val retryDelayMs: Long = DEFAULT_RETRY_DELAY_MS,
    private val transport: GeminiHttpTransport = DefaultGeminiHttpTransport(),
    private val sleeper: (Long) -> Unit = { Thread.sleep(it) }
) {

    fun generatePlan(
        prompt: String,
        bpm: Double = 120.0,
        key: String = "C",
        mood: String = "chill",
        bars: Int = 4,
        ppq: Long = AiMusicDirector.DEFAULT_PPQ
    ): AiMusicPlan {
        if (apiKey.isBlank()) {
            return AiMusicDirector.generateFallbackPlan(
                bpm = bpm,
                key = key,
                mood = mood,
                bars = bars,
                ppq = ppq
            )
        }

        val endpointUrl = "$BASE_URL/models/$model:generateContent?key=${apiKey.trim()}"
        val structuredPrompt = buildStructuredPrompt(prompt, bpm, key, mood, bars)
        val requestBody = buildGenerateContentRequest(structuredPrompt)

        val attempts = 1 + maxRetries.coerceAtLeast(0)
        for (attempt in 0 until attempts) {
            try {
                val response = transport.postJson(
                    url = endpointUrl,
                    body = requestBody,
                    connectTimeoutMs = connectTimeoutMs,
                    readTimeoutMs = readTimeoutMs
                )

                if (response.statusCode in 200..299) {
                    val candidateJson = extractCandidateText(response.body)
                    if (!candidateJson.isNullOrBlank()) {
                        val cleanedJson = stripMarkdownFences(candidateJson)
                        when (val validation = AiMusicDirector.validatePlanJson(cleanedJson, ppq)) {
                            is ValidationResult.Valid -> return validation.plan
                            is ValidationResult.Invalid -> {
                                // Invalid JSON from model; fall back deterministically.
                                break
                            }
                        }
                    } else {
                        break
                    }
                } else if (isRetryableStatus(response.statusCode) && attempt < attempts - 1) {
                    sleepBeforeRetry(attempt)
                } else {
                    // Non-retryable client/auth/quota error or final attempt exhausted.
                    break
                }
            } catch (_: IOException) {
                if (attempt < attempts - 1) {
                    sleepBeforeRetry(attempt)
                }
            } catch (_: RuntimeException) {
                break
            }
        }

        return AiMusicDirector.generateFallbackPlan(
            bpm = bpm,
            key = key,
            mood = mood,
            bars = bars,
            ppq = ppq
        )
    }

    private fun sleepBeforeRetry(attempt: Int) {
        if (retryDelayMs > 0L) {
            sleeper(retryDelayMs * (attempt + 1))
        }
    }

    private fun isRetryableStatus(statusCode: Int): Boolean =
        statusCode == 429 || statusCode in 500..599

    internal fun buildStructuredPrompt(
        userPrompt: String,
        bpm: Double,
        key: String,
        mood: String,
        bars: Int
    ): String {
        val clampedBpm = bpm.coerceIn(AiMusicDirector.MIN_BPM, AiMusicDirector.MAX_BPM)
        val clampedBars = bars.coerceIn(AiMusicDirector.MIN_BARS, AiMusicDirector.MAX_BARS)
        return """
            You are DAWN AI Music Director. Return ONLY a valid JSON object matching this schema:
            {
              "bpm": number (40..240),
              "key": string (e.g. "C", "Am", "F#m"),
              "mood": string,
              "bars": integer (1..64),
              "chordProgression": [string]
            }
            Defaults if unspecified by the user request: bpm=$clampedBpm, key="$key", mood="$mood", bars=$clampedBars.
            User request: $userPrompt
        """.trimIndent()
    }

    internal fun buildGenerateContentRequest(promptText: String): String {
        val escapedPrompt = escapeJsonString(promptText)
        return """{"contents":[{"parts":[{"text":"$escapedPrompt"}]}],"generationConfig":{"responseMimeType":"application/json","temperature":0.7}}"""
    }

    internal fun extractCandidateText(responseBody: String): String? {
        val textKeyIndex = responseBody.indexOf("\"text\"")
        if (textKeyIndex < 0) return null

        val colonIndex = responseBody.indexOf(':', startIndex = textKeyIndex + 6)
        if (colonIndex < 0) return null

        var i = colonIndex + 1
        while (i < responseBody.length && responseBody[i].isWhitespace()) {
            i++
        }
        if (i >= responseBody.length || responseBody[i] != '"') return null
        i++ // skip opening quote

        val sb = StringBuilder()
        while (i < responseBody.length) {
            val ch = responseBody[i]
            if (ch == '\\' && i + 1 < responseBody.length) {
                val next = responseBody[i + 1]
                when (next) {
                    '"' -> sb.append('"')
                    '\\' -> sb.append('\\')
                    '/' -> sb.append('/')
                    'b' -> sb.append('\b')
                    'f' -> sb.append('\u000C')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    'u' -> {
                        if (i + 5 < responseBody.length) {
                            val hex = responseBody.substring(i + 2, i + 6)
                            val code = hex.toIntOrNull(16)
                            if (code != null) {
                                sb.append(code.toChar())
                                i += 4
                            }
                        }
                    }
                    else -> sb.append(next)
                }
                i += 2
            } else if (ch == '"') {
                return sb.toString()
            } else {
                sb.append(ch)
                i++
            }
        }
        return null
    }

    private fun stripMarkdownFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val firstNewline = trimmed.indexOf('\n')
        val withoutStart = if (firstNewline >= 0) trimmed.substring(firstNewline + 1) else trimmed
        val endFence = withoutStart.lastIndexOf("```")
        return if (endFence >= 0) withoutStart.substring(0, endFence).trim() else withoutStart.trim()
    }

    private fun escapeJsonString(value: String): String {
        val sb = StringBuilder(value.length + 16)
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> {
                    if (ch.code < 0x20) {
                        sb.append(String.format("\\u%04x", ch.code))
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }

    companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
        const val DEFAULT_MODEL = "gemini-2.5-flash"
        const val DEFAULT_CONNECT_TIMEOUT_MS = 10_000
        const val DEFAULT_READ_TIMEOUT_MS = 20_000
        const val DEFAULT_MAX_RETRIES = 2
        const val DEFAULT_RETRY_DELAY_MS = 500L
    }
}
