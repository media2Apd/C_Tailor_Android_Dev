package com.cuso.tailor.model.permission

import com.google.gson.annotations.SerializedName

data class UserProfileResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("data") val data: UserProfileData? = null,
    @SerializedName("message") val message: String? = null
)

data class UserProfileData(
    @SerializedName("firstName") val firstName: String = "",
    @SerializedName("lastName") val lastName: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("mobile") val mobile: String = "",
    @SerializedName("role") val role: String = "",
    @SerializedName("designation") val designation: String = "",
    @SerializedName("branch") val branch: String = "",
    @SerializedName("department") val department: String = "",
    @SerializedName("twoFA") val twoFA: UserTwoFactorDto? = null
)

data class UserTwoFactorDto(
    @SerializedName("enabled") val enabled: Boolean = false,
    @SerializedName("method") val method: String? = null
)

data class UpdateUserProfileRequest(
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("mobile") val mobile: String
)

data class UpdateUserProfileResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: UserProfileData? = null
)
data class DisableTwoFactorResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: DisableTwoFactorData? = null
)

data class DisableTwoFactorData(
    @SerializedName("enabled") val enabled: Boolean = false
)

data class ChangeUserPasswordRequest(
    @SerializedName("currentPassword") val currentPassword: String,
    @SerializedName("newPassword") val newPassword: String
)

data class ChangeUserPasswordResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null
)