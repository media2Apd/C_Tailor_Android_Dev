package com.cuso.tailor.model.login_forgotPassword_resetPassword

data class RefreshTokenRequest(
    val refreshToken: String
)

data class RefreshTokenResponse(
    val refreshToken: String = "",
    val success: Boolean = false,
    val message: String = ""
)