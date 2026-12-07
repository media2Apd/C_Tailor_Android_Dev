package com.cuso.tailor.network

import android.util.Log
import com.cuso.tailor.database.dao.TokensDao
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokensDao: TokensDao
) : Interceptor {

    companion object {
        private const val TAG = "AUTH_INTERCEPTOR"
        const val TEST_EXPIRED_TOKEN = true
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val requestPath = original.url.encodedPath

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
                    Log.d(TAG, " [TEST MODE] Injecting Fake Expired Token for: $requestPath")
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

        return chain.proceed(request)
    }
}