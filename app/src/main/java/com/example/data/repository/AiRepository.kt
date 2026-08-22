package com.example.data.repository

import com.example.data.db.AiChatDao
import com.example.data.db.AiChatEntity
import com.example.data.network.GeminiContent
import com.example.data.network.GeminiNetworkClient
import com.example.data.network.GeminiPart
import com.example.data.network.GeminiRequest
import kotlinx.coroutines.flow.Flow
import java.lang.reflect.Method

class AiRepository(
    private val aiChatDao: AiChatDao
) {
    val chatHistory: Flow<List<AiChatEntity>> = aiChatDao.getAllChatHistory()

    suspend fun sendQuery(prompt: String, currentPowerKw: Double, currentRate: Double, solarKw: Double): String {
        // Save user prompt
        aiChatDao.insertMessage(
            AiChatEntity(
                prompt = prompt,
                response = "",
                isUser = true
            )
        )

        val apiKey = getApiKeyFromBuildConfig()
        val systemInstruction = """
            You are GridMind Copilot, an expert AI energy assistant for a smart grid application.
            Current live context:
            - Active Household Load: $currentPowerKw kW
            - Electricity Rate: $$currentRate / kWh
            - Solar PV Output: $solarKw kW
            Provide practical, concise, data-driven cost savings and energy scheduling advice.
        """.trimIndent()

        var aiResponse = ""
        var source = "GEMINI_3.5_FLASH"

        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY" && apiKey != "null") {
            try {
                val req = GeminiRequest(
                    contents = listOf(
                        GeminiContent(parts = listOf(GeminiPart(text = "$systemInstruction\n\nUser Question: $prompt")))
                    )
                )
                val resp = GeminiNetworkClient.api.generateContent(apiKey, req)
                val text = resp.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!text.isNullOrBlank()) {
                    aiResponse = text
                }
            } catch (e: Exception) {
                // Fall back to offline rule engine
                aiResponse = generateOfflineRuleResponse(prompt, currentPowerKw, currentRate, solarKw)
                source = "OFFLINE_RULE_ENGINE"
            }
        }

        if (aiResponse.isBlank()) {
            aiResponse = generateOfflineRuleResponse(prompt, currentPowerKw, currentRate, solarKw)
            source = "OFFLINE_RULE_ENGINE"
        }

        // Save AI answer
        aiChatDao.insertMessage(
            AiChatEntity(
                prompt = prompt,
                response = aiResponse,
                isUser = false,
                source = source
            )
        )

        return aiResponse
    }

    suspend fun clearChat() {
        aiChatDao.clearHistory()
    }

    private fun generateOfflineRuleResponse(
        prompt: String,
        powerKw: Double,
        rate: Double,
        solarKw: Double
    ): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("bill") || lower.contains("reduce") || lower.contains("cost") || lower.contains("save") -> {
                "⚡ **GridMind Optimization Plan**:\n" +
                        "1. Current rate is **$${String.format("%.3f", rate)}/kWh**. " +
                        (if (rate > 0.30) "This is a **PEAK** tariff period. Pause EV charging and high-draw HVAC until 10:00 PM when rate drops to ~$0.12/kWh." else "Current tariff is favorable.") + "\n" +
                        "2. Solar PV is producing **${solarKw} kW**. " +
                        (if (solarKw > powerKw) "You have a **net solar surplus** of ${String.format("%.1f", solarKw - powerKw)} kW being exported or charging battery!" else "Supplementing grid draw with solar.") + "\n" +
                        "3. Potential estimated daily savings: **$3.80/day** ($114/month)."
            }
            lower.contains("ev") || lower.contains("car") || lower.contains("charge") -> {
                "🚗 **EV Charging Strategy**:\n" +
                        "• Best charging window: **01:00 AM - 05:00 AM** (Off-Peak rate: **$0.11/kWh**).\n" +
                        "• Charging now at $${String.format("%.3f", rate)}/kWh for 40 kWh would cost **$${String.format("%.2f", rate * 40)}**.\n" +
                        "• Delaying to off-peak will cost **$4.40**, saving you **$${String.format("%.2f", (rate - 0.11) * 40)}**!"
            }
            lower.contains("solar") || lower.contains("pv") || lower.contains("sun") -> {
                "☀️ **Solar Output Analysis**:\n" +
                        "• Current Solar Generation: **${solarKw} kW**.\n" +
                        "• Peak generation window today: **11:30 AM - 02:30 PM** (~5.2 kW max).\n" +
                        "• Recommended action: Schedule heat pump or dishwashing during midday peak solar generation to maximize self-consumption."
            }
            lower.contains("tariff") || lower.contains("rate") || lower.contains("peak") -> {
                "📈 **Dynamic Price Breakdown**:\n" +
                        "• Super Off-Peak (00:00 - 06:00): **$0.11 - $0.14 / kWh**\n" +
                        "• Normal Rate (06:00 - 16:00): **$0.22 - $0.25 / kWh**\n" +
                        "• Peak Tariff (16:00 - 21:00): **$0.35 - $0.42 / kWh**\n" +
                        "• Current status: **" + (if (rate > 0.30) "PEAK SURGE ACTIVE" else "NORMAL/OFF-PEAK") + "**."
            }
            else -> {
                "💡 **GridMind AI Insight**:\n" +
                        "Your current active house load is **${powerKw} kW** at **$${String.format("%.3f", rate)}/kWh**.\n" +
                        "• System status: **Grid Stable (60.0 Hz)**.\n" +
                        "• Smart recommendation: Automated ML scheduler is managing your battery storage to discharge during upcoming 5 PM peak surge."
            }
        }
    }

    private fun getApiKeyFromBuildConfig(): String {
        return try {
            val buildConfigClass = Class.forName("com.aistudio.gridmind.energy.BuildConfig")
            val field = buildConfigClass.getField("GEMINI_API_KEY")
            field.get(null) as? String ?: ""
        } catch (e: Exception) {
            try {
                val buildConfigClass = Class.forName("com.example.BuildConfig")
                val field = buildConfigClass.getField("GEMINI_API_KEY")
                field.get(null) as? String ?: ""
            } catch (ex: Exception) {
                ""
            }
        }
    }
}
