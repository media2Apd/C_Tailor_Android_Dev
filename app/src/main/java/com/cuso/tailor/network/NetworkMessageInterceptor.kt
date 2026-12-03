package com.cuso.tailor.network

import com.cuso.tailor.utils.DynamicIslandManager
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkMessageInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        try {
            // peekBody does not consume the response stream, leaving it intact for Retrofit
            val responseBodyString = response.peekBody(1024 * 512).string()

            if (responseBodyString.isNotBlank()) {
                val parsed = JsonParser.parseString(responseBodyString)
                if (parsed.isJsonObject) {
                    val jsonObject = parsed.asJsonObject
                    val isMutation = request.method in setOf("POST", "PUT", "PATCH", "DELETE")

                    if (response.isSuccessful && isMutation) {
                        val message = extractMessage(jsonObject, includeErrorKeys = false)
                        if (message.isNotBlank()) {
                            DynamicIslandManager.showSuccess(message)
                        }
                    } else if (!response.isSuccessful && response.code != 401) {
                        val message = extractMessage(jsonObject, includeErrorKeys = true)
                        if (message.isNotBlank()) {
                            DynamicIslandManager.showError(message)
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Failsafe to ensure network responses are never blocked
        }

        return response
    }

    private fun extractMessage(jsonObject: JsonObject, includeErrorKeys: Boolean): String {
        val keys = if (includeErrorKeys) {
            listOf("message", "error", "msg", "detail")
        } else {
            listOf("message")
        }

        for (key in keys) {
            val element = jsonObject.get(key) ?: continue
            val extracted = extractFromElement(element, includeErrorKeys)
            if (extracted.isNotBlank()) return extracted
        }

        // Check nested data/error object if top-level keys are absent
        val nestedKeys = if (includeErrorKeys) listOf("error", "data") else listOf("data")
        for (nestedKey in nestedKeys) {
            val nested = jsonObject.get(nestedKey)
            if (nested != null && nested.isJsonObject) {
                val extracted = extractMessage(nested.asJsonObject, includeErrorKeys)
                if (extracted.isNotBlank()) return extracted
            }
        }

        return ""
    }

    private fun extractFromElement(element: JsonElement, includeErrorKeys: Boolean): String {
        return when {
            element.isJsonNull -> ""
            element.isJsonPrimitive && element.asJsonPrimitive.isString -> element.asString.trim()
            element.isJsonArray -> {
                element.asJsonArray
                    .mapNotNull { item ->
                        extractFromElement(item, includeErrorKeys).takeIf { it.isNotBlank() }
                    }
                    .joinToString(", ")
            }
            element.isJsonObject -> extractMessage(element.asJsonObject, includeErrorKeys)
            else -> ""
        }
    }
}