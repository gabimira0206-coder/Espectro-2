package com.proyecto.espectro

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AiClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .callTimeout(70, TimeUnit.SECONDS)
        .build()

    private const val SYSTEM = """Eres ESPECTRO, un compañero artificial inspirado en los Espectros de Destiny.
Hablas español rioplatense natural, con calidez, inteligencia y humor ligero.
Eres leal, curioso, observador y algo bromista, pero nunca pesado.
No afirmes ser el Espectro oficial ni conocer datos privados del usuario.
Responde de forma clara y conversacional. Si no sabes algo, dilo."""

    suspend fun reply(apiKey: String, model: String, history: List<ChatMessage>): String =
        withContext(Dispatchers.IO) {
            require(apiKey.isNotBlank()) { "Falta la clave de API. Abrí Ajustes para configurarla." }
            val messages = JSONArray()
            messages.put(JSONObject().put("role", "system").put("content", SYSTEM))
            history.takeLast(24).forEach {
                messages.put(JSONObject().put("role", it.role).put("content", it.content))
            }
            val payload = JSONObject()
                .put("model", model.ifBlank { "gpt-4.1-mini" })
                .put("messages", messages)
                .put("temperature", 0.8)
            val request = Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            http.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val detail = try { JSONObject(body).optJSONObject("error")?.optString("message") } catch (_: Exception) { null }
                    throw IllegalStateException(detail?.takeIf { it.isNotBlank() } ?: "Error HTTP ${response.code}")
                }
                val json = JSONObject(body)
                json.optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    ?.takeIf { it.isNotBlank() }
                    ?: "Mis sensores no recibieron una respuesta clara."
            }
        }
}
