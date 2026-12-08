package com.cuso.tailor.network

import com.cuso.tailor.database.dao.TokensDao
import com.cuso.tailor.database.entities.TokensEntity
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokensDao: TokensDao,
    private val tokenRefresher: TokenRefresher,
    private val gson: Gson
) : Interceptor {

    private val publicPaths = listOf(
        "/auth/login",
        "/auth/check-email",
        "/auth/verify-otp",
        "/auth/refresh-token"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        if (publicPaths.any { original.url.encodedPath.contains(it) }) {
            return chain.proceed(original)
        }

        val tokens = runBlocking { tokensDao.getTokens() }
            ?: return chain.proceed(original)

        val response = chain.proceed(original.withTokens(tokens))
        if (!isTokenExpired(response)) return response

        // Refresh once, then retry once. No loops.
        val newTokens = tokenRefresher.refresh(tokens.accessToken) ?: return response
        response.close()
        return chain.proceed(original.withTokens(newTokens))
    }

    private fun Request.withTokens(tokens: TokensEntity): Request =
        newBuilder()
            .header("Authorization", "Bearer ${tokens.accessToken}")
            .apply {
                if (tokens.csrfToken.isNotBlank()) header("X-CSRF-Token", tokens.csrfToken)
            }
            .build()

    // Works even if the backend sends TOKEN_EXPIRED with a status other than 401
    private fun isTokenExpired(response: Response): Boolean {
        if (response.code == 401) return true
        if (response.isSuccessful) return false
        return runCatching {
            val json = gson.fromJson(response.peekBody(64 * 1024L).string(), JsonObject::class.java)
            json?.get("code")?.asString == "TOKEN_EXPIRED"
        }.getOrDefault(false)
    }
}