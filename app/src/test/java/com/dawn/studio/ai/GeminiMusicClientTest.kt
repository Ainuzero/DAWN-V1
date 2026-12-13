package com.dawn.studio.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class GeminiMusicClientTest {

    @Test
    fun `blank api key immediately falls back without network call`() {
        var transportCalled = false
        val client = GeminiMusicClient(
            apiKey = "   ",
            transport = GeminiHttpTransport { _, _, _, _ ->
                transportCalled = true
                error("Transport should not be called when API key is blank")
            }
        )

        val plan = client.generatePlan(
            prompt = "Make a chill beat",
            bpm = 96.0,
            key = "Dm",
            mood = "chill",
            bars = 4
        )

        assertEquals(false, transportCalled)
        assertEquals(PlanSource.OFFLINE_FALLBACK, plan.source)
        assertEquals(96.0, plan.bpm, 0.001)
        assertEquals("Dm", plan.key)
        assertEquals(4, plan.tracks.size)
    }

    @Test
    fun `offline IOException retries bounded times then falls back`() {
        var attempts = 0
        val sleepDelays = mutableListOf<Long>()
        val client = GeminiMusicClient(
            apiKey = "test-key",
            maxRetries = 2,
            retryDelayMs = 100L,
            transport = GeminiHttpTransport { _, _, _, _ ->
                attempts++
                throw IOException("Network unreachable")
            },
            sleeper = { sleepDelays.add(it) }
        )

        val plan = client.generatePlan(
            prompt = "Energetic synthwave",
            bpm = 128.0,
            key = "Am",
            mood = "energetic",
            bars = 4
        )

        assertEquals(3, attempts)
        assertEquals(listOf(100L, 200L), sleepDelays)
        assertEquals(PlanSource.OFFLINE_FALLBACK, plan.source)
        assertEquals(128.0, plan.bpm, 0.001)
        assertEquals("Am", plan.key)
    }

    @Test
    fun `valid Gemini generateContent response produces AI_JSON plan`() {
        val innerPlanJson = """{"bpm":132,"key":"F#m","mood":"dark","bars":4,"chordProgression":["F#m","D","A","E"]}"""
        val escapedInner = innerPlanJson.replace("\"", "\\\"")
        val geminiResponse = """{"candidates":[{"content":{"parts":[{"text":"$escapedInner"}]}}]}"""

        var capturedUrl = ""
        val client = GeminiMusicClient(
            apiKey = "test-key",
            transport = GeminiHttpTransport { url, _, _, _ ->
                capturedUrl = url
                GeminiHttpResponse(statusCode = 200, body = geminiResponse)
            }
        )

        val plan = client.generatePlan(prompt = "Dark techno groove")

        assertTrue(capturedUrl.contains("generateContent?key=test-key"))
        assertEquals(PlanSource.AI_JSON, plan.source)
        assertEquals(132.0, plan.bpm, 0.001)
        assertEquals("F#m", plan.key)
        assertEquals("dark", plan.mood)
        assertEquals(4, plan.bars)
        assertEquals(4, plan.tracks.size)
    }

    @Test
    fun `429 quota error retries and succeeds when subsequent attempt returns 200`() {
        val innerPlanJson = """{"bpm":110,"key":"C","mood":"happy","bars":4}"""
        val escapedInner = innerPlanJson.replace("\"", "\\\"")
        val geminiResponse = """{"candidates":[{"content":{"parts":[{"text":"$escapedInner"}]}}]}"""

        var attempts = 0
        val client = GeminiMusicClient(
            apiKey = "test-key",
            maxRetries = 2,
            retryDelayMs = 50L,
            transport = GeminiHttpTransport { _, _, _, _ ->
                attempts++
                if (attempts == 1) {
                    GeminiHttpResponse(statusCode = 429, body = """{"error":{"code":429,"message":"Quota exceeded"}}""")
                } else {
                    GeminiHttpResponse(statusCode = 200, body = geminiResponse)
                }
            },
            sleeper = {}
        )

        val plan = client.generatePlan(prompt = "Upbeat pop")

        assertEquals(2, attempts)
        assertEquals(PlanSource.AI_JSON, plan.source)
        assertEquals(110.0, plan.bpm, 0.001)
        assertEquals("C", plan.key)
    }

    @Test
    fun `non-retryable 403 error does not retry and falls back`() {
        var attempts = 0
        val client = GeminiMusicClient(
            apiKey = "bad-key",
            maxRetries = 2,
            transport = GeminiHttpTransport { _, _, _, _ ->
                attempts++
                GeminiHttpResponse(statusCode = 403, body = """{"error":{"code":403,"message":"Forbidden"}}""")
            },
            sleeper = {}
        )

        val plan = client.generatePlan(prompt = "Ambient pad", bpm = 80.0, key = "G", mood = "ambient")

        assertEquals(1, attempts)
        assertEquals(PlanSource.OFFLINE_FALLBACK, plan.source)
        assertEquals(80.0, plan.bpm, 0.001)
        assertEquals("G", plan.key)
    }

    @Test
    fun `malformed candidate JSON falls back to OFFLINE_FALLBACK`() {
        val geminiResponse = """{"candidates":[{"content":{"parts":[{"text":"not valid json"}]}}]}"""
        val client = GeminiMusicClient(
            apiKey = "test-key",
            transport = GeminiHttpTransport { _, _, _, _ ->
                GeminiHttpResponse(statusCode = 200, body = geminiResponse)
            }
        )

        val plan = client.generatePlan(prompt = "Lo-fi", bpm = 85.0, key = "Em", mood = "chill")

        assertEquals(PlanSource.OFFLINE_FALLBACK, plan.source)
        assertEquals(85.0, plan.bpm, 0.001)
        assertEquals("Em", plan.key)
    }
}
