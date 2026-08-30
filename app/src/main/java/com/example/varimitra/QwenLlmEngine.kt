package com.example.varimitra

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object QwenLlmEngine {

    // Default local Qwen server endpoint (compatible with llama.cpp server / vLLM / Ollama local server)
    private const val QWEN_SERVER_URL = "http://10.0.2.2:8080/v1/chat/completions"

    suspend fun parseIntent(userText: String, language: String): AppAction = withContext(Dispatchers.IO) {
        try {
            val url = URL(QWEN_SERVER_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 3000
            connection.readTimeout = 3000
            connection.doOutput = true

            val systemPrompt = """
                You are WariMitra's Qwen intent detection assistant.
                Supported languages: Marathi, Hindi, English.
                Return ONLY valid JSON with action name and category.
                Allowed actions: FIND_NEAREST, OPEN_SECTION, EMERGENCY, ROUTES, INFO.
                Allowed categories: WATER, FOOD, MEDICAL, WOMEN, ACCOMMODATION, TOILET.
                Example: User: " मला जवळ पाणी पाहिजे " -> {"action": "FIND_NEAREST", "category": "WATER"}
            """.trimIndent()

            val jsonBody = JSONObject().apply {
                put("messages", listOf(
                    JSONObject().put("role", "system").put("content", systemPrompt),
                    JSONObject().put("role", "user").put("content", userText)
                ))
                put("temperature", 0)
                put("max_tokens", 128)
            }

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonBody.toString())
                writer.flush()
            }

            if (connection.responseCode == 200) {
                val responseStr = connection.inputStream.bufferedReader().use { it.readText() }
                val responseJson = JSONObject(responseStr)
                val content = responseJson.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")

                val intentJson = JSONObject(content.trim())
                val action = intentJson.optString("action")
                val category = intentJson.optString("category")

                return@withContext mapActionAndCategoryToAppAction(action, category, userText)
            }
        } catch (e: Exception) {
            // Local fallback intent classification if server is offline or unreachable
        }

        return@withContext fallbackIntentParser(userText, language)
    }

    private fun mapActionAndCategoryToAppAction(action: String, category: String, rawText: String): AppAction {
        return when (action.uppercase()) {
            "FIND_NEAREST", "OPEN_SECTION" -> when (category.uppercase()) {
                "WATER" -> AppAction.WaterNearby
                "FOOD" -> AppAction.FoodNearby
                "MEDICAL", "MEDICINE" -> AppAction.MedicineNearby
                "WOMEN", "WOMEN_SAFETY" -> AppAction.WomenSafetyNearby
                "ACCOMMODATION", "STAY" -> AppAction.StayNearby
                else -> fallbackIntentParser(rawText, "en")
            }
            "EMERGENCY", "SOS" -> AppAction.EmergencyHelp
            "ROUTES" -> AppAction.Routes
            "INFO" -> AppAction.Info
            else -> fallbackIntentParser(rawText, "en")
        }
    }

    private fun fallbackIntentParser(text: String, language: String): AppAction {
        val lower = text.lowercase().trim()

        return when {
            // Water keywords (English, Marathi, Hindi)
            lower.contains("water") || lower.contains("pani") || lower.contains("पाणी") || lower.contains("पानी") || lower.contains("जल") ->
                AppAction.WaterNearby

            // Food keywords
            lower.contains("food") || lower.contains("annachhatra") || lower.contains("अन्न") || lower.contains("जेवण") || lower.contains("खाना") || lower.contains("भोजन") ->
                AppAction.FoodNearby

            // Medicine keywords
            lower.contains("medicine") || lower.contains("doctor") || lower.contains("hospital") || lower.contains("medical") || lower.contains("औषध") || lower.contains("डॉक्टर") || lower.contains("दवा") || lower.contains("अस्पताल") ->
                AppAction.MedicineNearby

            // Women safety keywords
            lower.contains("women") || lower.contains("safety") || lower.contains("mahila") || lower.contains("महिला") || lower.contains("सुरक्षा") || lower.contains("स्त्री") ->
                AppAction.WomenSafetyNearby

            // Stay keywords
            lower.contains("stay") || lower.contains("rest") || lower.contains("dharamshala") || lower.contains("मुक्काम") || lower.contains("विश्रांती") || lower.contains("रहने") || lower.contains("तंबू") ->
                AppAction.StayNearby

            // Emergency SOS keywords
            lower.contains("emergency") || lower.contains("sos") || lower.contains("help") || lower.contains("police") || lower.contains("आपत्कालीन") || lower.contains("मदत") || lower.contains("पोलिस") || lower.contains("आपत्काल") ->
                AppAction.EmergencyHelp

            // Routes keywords
            lower.contains("route") || lower.contains("map") || lower.contains("temple") || lower.contains("मार्ग") || lower.contains("नकाशा") || lower.contains("मंदिर") ->
                AppAction.Routes

            // Info keywords
            lower.contains("info") || lower.contains("helpline") || lower.contains("माहिती") || lower.contains("मार्गदर्शन") ->
                AppAction.Info

            else -> AppAction.Unknown(text)
        }
    }
}
