@file:Suppress("UNUSED_PARAMETER", "AssignedValueIsNeverRead", "VariableNeverRead", "DEPRECATION", "unusedVariable")

package com.cuso.tailor.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorInitiateData
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorInitiateRequest
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorInitiateResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorSetupVerifyRequest
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorSetupVerifyResponse
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorStatusData
import com.cuso.tailor.model.login_forgotPassword_resetPassword.TwoFactorStatusResponse
import com.cuso.tailor.repository.ApiRepository
import com.cuso.tailor.utils.launchBusy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

private const val TWO_FA_STATUS_URL = "/api/two-factor/status"
private const val TWO_FA_INITIATE_URL = "/api/two-factor/setup/initiate"
private const val TWO_FA_SETUP_VERIFY_URL = "/api/two-factor/setup/verify"

enum class TwoFactorSetupStep {
    LOADING,
    CHOOSE,
    VERIFY,
    BACKUP_CODES,
    ALREADY_ENABLED
}

data class TwoFactorSetupUiState(
    val step: TwoFactorSetupStep = TwoFactorSetupStep.LOADING,
    val status: TwoFactorStatusData? = null,
    val selectedMethod: String = "authenticator",
    val activeMethod: String = "authenticator",
    val initiateData: TwoFactorInitiateData? = null,
    val backupCodes: List<String> = emptyList(),
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

@HiltViewModel
class TwoFactorSetupViewModel @Inject constructor(
    private val apiRepo: ApiRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreState())
    val uiState: StateFlow<TwoFactorSetupUiState> = _uiState.asStateFlow()

    // Restore 2FA setup progress if the system recreates the screen after switching to Authenticator app
    private fun restoreState(): TwoFactorSetupUiState {
        val savedStepName = savedStateHandle.get<String>("tfa_step")
        val step = savedStepName?.let {
            runCatching { TwoFactorSetupStep.valueOf(it) }.getOrNull()
        } ?: TwoFactorSetupStep.LOADING
        val selectedMethod = savedStateHandle.get<String>("tfa_selected_method") ?: "authenticator"
        val activeMethod = savedStateHandle.get<String>("tfa_active_method") ?: "authenticator"
        val otpauthUrl = savedStateHandle.get<String>("tfa_otpauth_url")
        val secret = savedStateHandle.get<String>("tfa_secret")
        val backupCodes = savedStateHandle.get<ArrayList<String>>("tfa_backup_codes")?.toList().orEmpty()

        val initiateData = if (!otpauthUrl.isNullOrBlank() || !secret.isNullOrBlank()) {
            TwoFactorInitiateData(method = activeMethod, otpauthUrl = otpauthUrl, secret = secret)
        } else {
            null
        }

        return TwoFactorSetupUiState(
            step = step,
            selectedMethod = selectedMethod,
            activeMethod = activeMethod,
            initiateData = initiateData,
            backupCodes = backupCodes
        )
    }

    private fun updateUiState(transform: (TwoFactorSetupUiState) -> TwoFactorSetupUiState) {
        val updated = transform(_uiState.value)
        _uiState.value = updated
        savedStateHandle["tfa_step"] = updated.step.name
        savedStateHandle["tfa_selected_method"] = updated.selectedMethod
        savedStateHandle["tfa_active_method"] = updated.activeMethod
        savedStateHandle["tfa_otpauth_url"] = updated.initiateData?.otpauthUrl
        savedStateHandle["tfa_secret"] = updated.initiateData?.secret
        savedStateHandle["tfa_backup_codes"] = ArrayList(updated.backupCodes)
    }

    // Apply status already fetched by Authenticate, or query /api/two-factor/status if absent
    fun applyInitialStatus(statusData: TwoFactorStatusData?) {
        // Keep current VERIFY or BACKUP_CODES state if already in progress after an app switch
        val currentStep = _uiState.value.step
        if (currentStep == TwoFactorSetupStep.VERIFY || currentStep == TwoFactorSetupStep.BACKUP_CODES) {
            return
        }

        if (statusData != null) {
            updateUiState {
                it.copy(
                    step = if (statusData.enabled) {
                        TwoFactorSetupStep.ALREADY_ENABLED
                    } else {
                        TwoFactorSetupStep.CHOOSE
                    },
                    status = statusData,
                    errorMessage = null,
                    infoMessage = null
                )
            }
        } else {
            loadStatus()
        }
    }

    // Check whether two-factor authentication is already enabled for this account
    fun loadStatus() {
        val currentStep = _uiState.value.step
        if (currentStep == TwoFactorSetupStep.VERIFY || currentStep == TwoFactorSetupStep.BACKUP_CODES) {
            return
        }

        updateUiState {
            it.copy(
                step = TwoFactorSetupStep.LOADING,
                errorMessage = null,
                infoMessage = null
            )
        }

        launchBusy {
            val result = apiRepo.request<TwoFactorStatusResponse> {
                get(TWO_FA_STATUS_URL)
            }

            result.fold(
                onSuccess = { res ->
                    val statusData = res.data
                    if (statusData?.enabled == true) {
                        updateUiState {
                            it.copy(
                                step = TwoFactorSetupStep.ALREADY_ENABLED,
                                status = statusData
                            )
                        }
                    } else {
                        updateUiState {
                            it.copy(
                                step = TwoFactorSetupStep.CHOOSE,
                                status = statusData
                            )
                        }
                    }
                },
                onFailure = {
                    updateUiState {
                        it.copy(
                            step = TwoFactorSetupStep.CHOOSE,
                            errorMessage = null
                        )
                    }
                }
            )
        }
    }

    fun selectMethod(method: String) {
        updateUiState {
            it.copy(
                selectedMethod = method,
                errorMessage = null
            )
        }
    }

    fun backToChooseMethod() {
        updateUiState {
            it.copy(
                step = TwoFactorSetupStep.CHOOSE,
                initiateData = null,
                errorMessage = null,
                infoMessage = null
            )
        }
    }

    // Initiate 2FA setup for authenticator (returns otpauthUrl + secret) or email otp
    fun initiateSetup(method: String = _uiState.value.selectedMethod) {
        updateUiState {
            it.copy(
                isBusy = true,
                errorMessage = null,
                infoMessage = null
            )
        }

        launchBusy {
            val result = apiRepo.request<TwoFactorInitiateResponse> {
                post(TWO_FA_INITIATE_URL, TwoFactorInitiateRequest(method = method))
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success && res.data != null) {
                        updateUiState {
                            it.copy(
                                step = TwoFactorSetupStep.VERIFY,
                                activeMethod = res.data.method.ifBlank { method },
                                initiateData = res.data,
                                isBusy = false,
                                errorMessage = null,
                                infoMessage = if (method == "otp") {
                                    "Verification code sent to your email."
                                } else {
                                    null
                                }
                            )
                        }
                    } else {
                        updateUiState {
                            it.copy(
                                isBusy = false,
                                errorMessage = res.message.ifBlank { "Failed to start two-factor setup." }
                            )
                        }
                    }
                },
                onFailure = { error ->
                    updateUiState {
                        it.copy(
                            isBusy = false,
                            errorMessage = error.message ?: "Failed to start two-factor setup."
                        )
                    }
                }
            )
        }
    }

    // Verify 6-digit code and retrieve one-time backup codes
    fun verifyAndEnable(code: String) {
        val trimmedCode = code.trim()
        if (trimmedCode.length < 6) {
            updateUiState {
                it.copy(errorMessage = "Enter the 6-digit verification code.")
            }
            return
        }

        val method = _uiState.value.activeMethod
        updateUiState {
            it.copy(
                isBusy = true,
                errorMessage = null,
                infoMessage = null
            )
        }

        launchBusy {
            val result = apiRepo.request<TwoFactorSetupVerifyResponse> {
                post(
                    TWO_FA_SETUP_VERIFY_URL,
                    TwoFactorSetupVerifyRequest(method = method, code = trimmedCode)
                )
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success && res.data != null) {
                        updateUiState {
                            it.copy(
                                step = TwoFactorSetupStep.BACKUP_CODES,
                                backupCodes = res.data.backupCodes,
                                isBusy = false,
                                errorMessage = null,
                                infoMessage = res.message.takeIf { msg -> msg.isNotBlank() }
                            )
                        }
                    } else {
                        updateUiState {
                            it.copy(
                                isBusy = false,
                                errorMessage = res.message.ifBlank { "Invalid verification code." }
                            )
                        }
                    }
                },
                onFailure = { error ->
                    updateUiState {
                        it.copy(
                            isBusy = false,
                            errorMessage = error.message ?: "Invalid verification code."
                        )
                    }
                }
            )
        }
    }

    fun clearError() {
        updateUiState { it.copy(errorMessage = null) }
    }

    fun reset() {
        savedStateHandle.remove<String>("tfa_step")
        savedStateHandle.remove<String>("tfa_selected_method")
        savedStateHandle.remove<String>("tfa_active_method")
        savedStateHandle.remove<String>("tfa_otpauth_url")
        savedStateHandle.remove<String>("tfa_secret")
        savedStateHandle.remove<ArrayList<String>>("tfa_backup_codes")
        _uiState.value = TwoFactorSetupUiState()
    }
}