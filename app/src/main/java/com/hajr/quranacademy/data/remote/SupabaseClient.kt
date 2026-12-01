package com.hajr.quranacademy.data.remote

import com.hajr.quranacademy.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

data class AuthResult(val token: String?, val userId: String?, val error: String?)

data class RemoteLesson(
    val id: String,
    val title: String,
    val summary: String,
    val paragraphs: List<String>,
    val track: String
)

/**
 * Minimal Supabase client: email/password auth and published content.
 * Implemented with HttpURLConnection so the app keeps zero extra dependencies.
 * When SUPABASE_URL / SUPABASE_ANON_KEY are absent the app stays fully offline
 * and every screen keeps working from the bundled assets.
 */
class SupabaseClient(
    private val baseUrl: String = BuildConfig.SUPABASE_URL,
    private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY
) {
    val isConfigured: Boolean get() = baseUrl.isNotBlank() && anonKey.isNotBlank()

    suspend fun signUp(email: String, password: String, displayName: String): AuthResult =
        auth("signup", email, password, displayName)

    suspend fun signIn(email: String, password: String): AuthResult =
        auth("token?grant_type=password", email, password, null)

    private suspend fun auth(path: String, email: String, password: String, name: String?): AuthResult =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext AuthResult(null, null, "لم تُضبط قاعدة البيانات بعد")
            try {
                val body = JSONObject().apply {
                    put("email", email)
                    put("password", password)
                    if (name != null) put("data", JSONObject().put("display_name", name))
                }
                val conn = (URL("$baseUrl/auth/v1/$path").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("apikey", anonKey)
                    doOutput = true
                    connectTimeout = 20000
                    readTimeout = 20000
                }
                conn.outputStream.use { it.write(body.toString().toByteArray()) }
                val code = conn.responseCode
                val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
                if (code !in 200..299) {
                    val msg = runCatching { JSONObject(text).optString("msg") }.getOrDefault("")
                    return@withContext AuthResult(null, null, msg.ifBlank { "تعذر إتمام العملية" })
                }
                val json = JSONObject(text)
                val user = json.optJSONObject("user")
                AuthResult(
                    token = json.optString("access_token").ifBlank { null },
                    userId = user?.optString("id"),
                    error = null
                )
            } catch (e: Exception) {
                AuthResult(null, null, "تعذر الاتصال بالخادم")
            }
        }

    suspend fun fetchPublishedLessons(token: String): List<RemoteLesson> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext emptyList()
        try {
            val conn = (URL("$baseUrl/rest/v1/lessons?select=id,title_ar,summary_ar,explanation_ar,track&is_published=eq.true&order=sort_order")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", anonKey)
                setRequestProperty("Authorization", "Bearer $token")
                connectTimeout = 20000
                readTimeout = 20000
            }
            if (conn.responseCode !in 200..299) return@withContext emptyList()
            val text = conn.inputStream.bufferedReader().use(BufferedReader::readText)
            val array = JSONArray(text)
            (0 until array.length()).mapNotNull { i ->
                val obj = array.optJSONObject(i) ?: return@mapNotNull null
                val paragraphsJson = obj.optJSONArray("explanation_ar") ?: JSONArray()
                RemoteLesson(
                    id = obj.optString("id"),
                    title = obj.optString("title_ar"),
                    summary = obj.optString("summary_ar"),
                    paragraphs = (0 until paragraphsJson.length()).map { paragraphsJson.optString(it) },
                    track = obj.optString("track")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
