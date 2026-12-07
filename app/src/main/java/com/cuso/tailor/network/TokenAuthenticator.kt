package com.cuso.tailor.network

import com.cuso.tailor.BuildConfig
import com.cuso.tailor.database.dao.TokensDao
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokensDao: TokensDao,
    private val gson: Gson
) : Authenticator {

    private val refreshClient = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 3) {
            android.util.Log.e("TOKEN_REFRESH", "❌ Max retry limit reached for 401 response.")
            return null
        }

        synchronized(this) {
            val currentTokens = runBlocking { tokensDao.getTokens() }
            val savedRefreshToken = currentTokens?.refreshToken
            val savedCsrfToken = currentTokens?.csrfToken

            if (savedRefreshToken.isNullOrBlank()) {
                android.util.Log.e("TOKEN_REFRESH", "❌ Refresh token is null or empty.")
                return null
            }

            val requestAuthHeader = response.request.header("Authorization")
            if (requestAuthHeader != null && requestAuthHeader != "Bearer ${currentTokens.accessToken}") {
                android.util.Log.d("TOKEN_REFRESH", "⚡ Token was already refreshed by another request. Retrying with updated token...")
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${currentTokens.accessToken}")
                    .apply {
                        if (!savedCsrfToken.isNullOrBlank()) {
                            header("X-CSRF-Token", savedCsrfToken)
                        }
                    }
                    .build()
            }

            val jsonBody = JsonObject().apply {
                addProperty("refreshToken", savedRefreshToken)
            }
            val requestBody = jsonBody.toString().toRequestBody("application/json".toMediaTypeOrNull())

            val refreshUrl = "${BuildConfig.BASE_URL.trimEnd('/')}/api/auth/refresh-token"

            // Added X-CSRF-Token header to fix CSRF_TOKEN_MISSING error
            val refreshRequest = Request.Builder()
                .url(refreshUrl)
                .post(requestBody)
                .apply {
                    if (!savedCsrfToken.isNullOrBlank()) {
                        header("X-CSRF-Token", savedCsrfToken)
                    }
                }
                .build()

            android.util.Log.d("TOKEN_REFRESH", "🚨 401 Detected! Initiating token refresh from: $refreshUrl")

            try {
                val refreshResponse = refreshClient.newCall(refreshRequest).execute()
                android.util.Log.d("TOKEN_REFRESH", "🔄 Refresh API Response Code: ${refreshResponse.code}")

                if (refreshResponse.isSuccessful) {
                    val rawJson = refreshResponse.body.string()
                    val jsonObject = gson.fromJson(rawJson, JsonObject::class.java)

                    val newAccessToken = jsonObject.get("accessToken")?.asString.orEmpty()
                    val parsedRefreshToken = jsonObject.get("refreshToken")?.asString
                    val finalRefreshToken = if (!parsedRefreshToken.isNullOrBlank()) parsedRefreshToken else savedRefreshToken
                    val newCsrfToken = jsonObject.get("csrfToken")?.asString

                    if (newAccessToken.isNotBlank()) {
                        android.util.Log.d("TOKEN_REFRESH", "✅ New Access Token received: $newAccessToken")
                        android.util.Log.d("TOKEN_REFRESH", "💾 Updating tokens in Room database...")

                        runBlocking {
                            tokensDao.insertTokens(
                                currentTokens.copy(
                                    accessToken = newAccessToken,
                                    refreshToken = if (finalRefreshToken.isNotBlank()) finalRefreshToken else currentTokens.refreshToken,
                                    csrfToken = if (!newCsrfToken.isNullOrBlank()) newCsrfToken else currentTokens.csrfToken
                                )
                            )
                        }

                        val latestTokens = runBlocking { tokensDao.getTokens() }

                        return response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .apply {
                                latestTokens?.csrfToken?.let { header("X-CSRF-Token", it) }
                            }
                            .build()
                    } else {
                        android.util.Log.e("TOKEN_REFRESH", "❌ Server response did not contain a valid accessToken.")
                    }
                } else {
                    android.util.Log.e("TOKEN_REFRESH", "❌ Refresh call failed with HTTP code: ${refreshResponse.code}")
                }
            } catch (e: Exception) {
                android.util.Log.e("TOKEN_REFRESH", "❌ Exception while refreshing token: ${e.message}", e)
                return null
            }

            return null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}