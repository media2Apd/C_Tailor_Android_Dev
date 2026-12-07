package com.cuso.tailor.network

import android.util.Log
import com.cuso.tailor.BuildConfig
import com.cuso.tailor.database.dao.TokensDao
import com.cuso.tailor.repository.SessionManager
import com.cuso.tailor.utils.AuthEventManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager,
    private val tokensDao: TokensDao
) : Interceptor {

    companion object {
        private const val TAG = "AUTH_REFRESH_FLOW"

        // Set this to TRUE to test refresh flow. Set to FALSE for production.
        const val TEST_EXPIRED_TOKEN = false
    }

    // Mutex ensures that multiple parallel 401 responses only trigger ONE refresh call
    private val refreshMutex = Mutex()

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val requestPath = original.url.encodedPath

        // Bypass authentication headers for auth and refresh endpoints
        val isAuthRoute = requestPath.contains("/auth/login") ||
                requestPath.contains("/auth/check-email") ||
                requestPath.contains("/auth/verify-otp") ||
                requestPath.contains("/auth/refresh-token")

        val tokens = if (!isAuthRoute) runBlocking { tokensDao.getTokens() } else null

        val request = if (isAuthRoute) {
            original
        } else {
            original.newBuilder().apply {
                if (TEST_EXPIRED_TOKEN) {
                    // Force expired token and strip cookies to test 401 handling
                    Log.d(TAG, "🧪 [TEST MODE] Injecting Fake Expired Token for: $requestPath")
                    header("Authorization", "Bearer FAKE_EXPIRED_TOKEN_TEST")
                    removeHeader("Cookie")
                } else {
                    tokens?.let {
                        header("Authorization", "Bearer ${it.accessToken}")
                        header("X-CSRF-Token", it.csrfToken)
                    }
                }
            }.build()
        }

        val response = chain.proceed(request)

        // Handle 401 Unauthorized errors
        if (response.code == 401 && !isAuthRoute) {
            val authHeader = request.header("Authorization")
            val hasValidAuthHeader = !authHeader.isNullOrBlank() && authHeader != "Bearer "

            if (hasValidAuthHeader) {
                Log.d(TAG, "🚨 401 Received from server for $requestPath! Starting Token Refresh...")

                val newAccessToken = runBlocking {
                    refreshMutex.withLock {
                        val currentTokens = tokensDao.getTokens()

                        // Check if another parallel thread has already refreshed the token
                        if (currentTokens != null &&
                            currentTokens.accessToken != "FAKE_EXPIRED_TOKEN_TEST" &&
                            authHeader != "Bearer ${currentTokens.accessToken}"
                        ) {
                            Log.d(TAG, "⚡ Token already refreshed by another request. Reusing new token.")
                            currentTokens.accessToken
                        } else {
                            // Request a new access token from the backend
                            refreshAccessToken(currentTokens?.refreshToken)
                        }
                    }
                }

                if (!newAccessToken.isNullOrBlank()) {
                    Log.d(TAG, "✅ Refresh Success! Retrying original request with new token: $requestPath")

                    // Close the 401 response body before proceeding with retry
                    response.close()

                    // Fetch the latest tokens (to get the updated CSRF token if rotated)
                    val updatedTokens = runBlocking { tokensDao.getTokens() }

                    val retryRequest = original.newBuilder()
                        .header("Authorization", "Bearer $newAccessToken")
                        .apply {
                            updatedTokens?.csrfToken?.let { header("X-CSRF-Token", it) }
                        }
                        .build()

                    return chain.proceed(retryRequest)
                } else {
                    Log.e(TAG, "❌ Token refresh failed or refresh token expired. Session expired.")
                    val expiredMessage = "Your session has expired. Please sign in again."
                    CoroutineScope(Dispatchers.IO).launch {
                        sessionManager.onSessionExpired(expiredMessage)
                    }
                    AuthEventManager.emitSessionExpired(expiredMessage)
                }
            }
        }

        return response
    }

    // Calls the refresh token API and updates the local Room database
    private fun refreshAccessToken(refreshToken: String?): String? {
        if (refreshToken.isNullOrBlank()) {
            Log.e(TAG, "❌ Cannot refresh: refreshToken in Room Database is NULL or EMPTY.")
            return null
        }

        return try {
            // Isolated client without interceptors to prevent infinite loops
            val client = OkHttpClient()

            val json = JSONObject().apply {
                put("refreshToken", refreshToken)
            }
            val body = json.toString().toRequestBody("application/json".toMediaType())

            val refreshUrl = "${BuildConfig.BASE_URL.trimEnd('/')}/api/auth/refresh-token"
            Log.d(TAG, "🔄 Hitting Refresh URL: $refreshUrl")

            val refreshRequest = Request.Builder()
                .url(refreshUrl)
                .post(body)
                .build()

            val refreshResponse = client.newCall(refreshRequest).execute()
            Log.d(TAG, "🔄 Refresh API Status Code: ${refreshResponse.code}")

            if (refreshResponse.isSuccessful) {
                val resBody = refreshResponse.body.string()
                Log.d(TAG, "🔄 Refresh API Response Body: $resBody")

                val jsonObj = JSONObject(resBody)
                val newAccessToken = jsonObj.optString("accessToken")
                val parsedRefreshToken = jsonObj.optString("refreshToken")
                // Only use the new refresh token if it is not blank, otherwise keep the old valid refresh token safely
                val newRefreshToken = parsedRefreshToken.ifBlank { refreshToken }
                val newCsrfToken = jsonObj.optString("csrfToken", "")

                if (newAccessToken.isNotBlank()) {
                    runBlocking {
                        val current = tokensDao.getTokens()
                        if (current != null) {
                            val updatedTokens = current.copy(
                                accessToken = newAccessToken,
                                refreshToken = if (newRefreshToken.isNotBlank()) newRefreshToken else current.refreshToken,
                                csrfToken = if (newCsrfToken.isNotBlank()) newCsrfToken else current.csrfToken
                            )
                            tokensDao.insertTokens(updatedTokens)
                            Log.d(TAG, "💾 New access token and tokens successfully saved to Room Database!")
                        }
                    }
                    // Explicitly return the new access token string
                    newAccessToken
                } else {
                    Log.e(TAG, "❌ 'accessToken' key missing or blank in refresh response.")
                    null
                }
            } else {
                Log.e(TAG, "❌ Refresh endpoint rejected the request. HTTP Code: ${refreshResponse.code}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Exception during refresh call: ${e.message}", e)
            null
        }
    }
}