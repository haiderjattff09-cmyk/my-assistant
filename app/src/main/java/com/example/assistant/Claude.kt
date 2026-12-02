package com.example.assistant

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Claude {
    const val MODEL = "claude-sonnet-5-5"

    fun ask(key: String, system: String, user: String): String = try {
        val body = JSONObject()
            .put("model", MODEL).put("max_tokens", 400).put("system", system)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", user)))
        val c = URL("https://api.anthropic.com/v1/messages").openConnection() as HttpURLConnection
        c.requestMethod = "POST"; c.doOutput = true
        c.setRequestProperty("x-api-key", key)
        c.setRequestProperty("anthropic-version", "2023-06-01")
        c.setRequestProperty("content-type", "application/json")
        c.outputStream.use { it.write(body.toString().toByteArray()) }
        val ok = c.responseCode < 400
        val s = (if (ok) c.inputStream else c.errorStream).bufferedReader().readText()
        if (ok) JSONObject(s).getJSONArray("content").getJSONObject(0).getString("text") else "Error: $s"
    } catch (e: Exception) { "Error: ${e.message}" }
}
