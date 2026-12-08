package com.cuso.tailor.network

import android.util.Log
import com.cuso.tailor.BuildConfig
import com.cuso.tailor.database.dao.TokensDao
import com.cuso.tailor.database.entities.TokensEntity
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenRefresher @Inject constructor(
    private val tokensDao: TokensDao,
    private val gson: Gson
) {
    // Separate client, so the refresh call never passes through AuthInterceptor
    private val client = OkHttpClient()

    // Refresh token already rejected by the server; never send it again
    private var rejectedToken: String? = null

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpired = _sessionExpired.asSharedFlow()

    /**
     * Returns usable tokens, or null if the refresh failed.
     * Synchronized: parallel failed requests trigger only one refresh call.
     */
    @Synchronized
    fun refresh(failedAccessToken: String): TokensEntity? {
        val current = runBlocking { tokensDao.getTokens() } ?: return null

        // Another request already refreshed while this one was waiting
        if (current.accessToken != failedAccessToken) return current
        if (current.refreshToken.isBlank()) return null
        if (current.refreshToken == rejectedToken) return null

        val body = JsonObject()
            .apply { addProperty("refreshToken", current.refreshToken) }
            .toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("${BuildConfig.BASE_URL.trimEnd('/')}/api/auth/refresh-token")
            .post(body)
            .apply {
                if (current.csrfToken.isNotBlank()) header("X-CSRF-Token", current.csrfToken)
            }
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    // Only 401 means the session is dead. 5xx must not log the user out.
                    reportFailure(response.code, response.body.string())
                    if (response.code == 401) {
                        rejectedToken = current.refreshToken
                        _sessionExpired.tryEmit(Unit)
                    }
                    return null
                }

                val root = gson.fromJson(response.body.string(), JsonObject::class.java)
                    ?: return null

                // Supports {..}, {data:{..}} and {data:{tokens:{..}}}
                val data = root.get("data")?.takeIf { it.isJsonObject }?.asJsonObject ?: root
                val node = data.get("tokens")?.takeIf { it.isJsonObject }?.asJsonObject ?: data

                val accessToken = node.text("accessToken") ?: return null
                val updated = current.copy(
                    accessToken = accessToken,
                    refreshToken = node.text("refreshToken") ?: current.refreshToken,
                    csrfToken = node.text("csrfToken") ?: current.csrfToken
                )
                runBlocking { tokensDao.insertTokens(updated) }
                updated
            }
        } catch (e: IOException) {
            null
        } catch (e: RuntimeException) {
            null // Malformed JSON
        }
    }

    // Release builds report only the status and error code, never the body or tokens
    private fun reportFailure(status: Int, body: String) {
        if (BuildConfig.DEBUG) Log.e("TOKEN_REFRESH", "$status: $body")
        val errorCode = runCatching {
            gson.fromJson(body, JsonObject::class.java)?.text("code")
        }.getOrNull()
        FirebaseCrashlytics.getInstance().recordException(
            IllegalStateException("Token refresh failed: status=$status code=$errorCode")
        )
    }

    private fun JsonObject.text(key: String): String? =
        get(key)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }
}