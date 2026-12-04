@file:Suppress("unused")

package com.cuso.tailor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuso.tailor.model.topBarModels.BusinessAgendaData
import com.cuso.tailor.model.topBarModels.BusinessAgendaResponse
import com.cuso.tailor.model.topBarModels.NotificationActionResponse
import com.cuso.tailor.model.topBarModels.NotificationItemDto
import com.cuso.tailor.model.topBarModels.NotificationListResponse
import com.cuso.tailor.repository.ApiRepository
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.cuso.tailor.MainActivity
import com.cuso.tailor.R
import com.cuso.tailor.utils.DynamicIslandManager
import com.cuso.tailor.utils.TopbarSocketManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

// --- TopBar Event Endpoints ---
private const val NOTIFICATIONS_LIST_URL = "/api/notifications"
private const val NOTIFICATION_MARK_READ_URL = "/api/notifications"
private const val NOTIFICATION_MARK_ALL_READ_URL = "/api/notifications/read-all"
private const val BUSINESS_AGENDA_URL = "/api/documents/business-agenda"
private const val FCM_REGISTER_URL = "/api/notifications/fcm/register"
private const val FCM_UNREGISTER_URL = "/api/notifications/fcm/unregister"

@HiltViewModel
class TopbarEventViewModel @Inject constructor(
    private val repo: ApiRepository,
    private val socketManager: TopbarSocketManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    init {
        observeRealtimeEvents()
    }

    /**
     * Collects live Socket events and updates UI state & System Notification Tray
     */
    private fun observeRealtimeEvents() {
        viewModelScope.launch {
            socketManager.incomingNotifications.collect { newNotification ->
                val current = _notifications.value
                // Avoid duplicate entries if REST and Socket overlap
                if (current.none { it._id == newNotification._id }) {
                    _notifications.value = listOf(newNotification) + current
                    if (!newNotification.isRead) {
                        _unreadCount.value = _unreadCount.value + 1
                    }
                    DynamicIslandManager.showSuccess(newNotification.title)

                    // Trigger Android System Tray Notification Banner
                    showSystemTrayNotification(newNotification.title, newNotification.message)
                }
            }
        }

        viewModelScope.launch {
            socketManager.agendaRefreshSignal.collect {
                // Refresh Business Agenda when backend emits an update signal
                fetchBusinessAgenda()
            }
        }
    }

    /**
     * Triggers Android system notification tray alert when notification arrives
     */
    private fun showSystemTrayNotification(title: String, message: String) {
        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = "cuso_general_notifications"

            // Create High Importance NotificationChannel for Android 8.0+ (API 26+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "General Notifications",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Real-time order, inventory, and business alerts"
                    enableVibration(true)
                    enableLights(true)
                    setShowBadge(true)
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                }
                manager.createNotificationChannel(channel)
            }

            // Open MainActivity when notification is tapped from system tray
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_screen", "notifications")
            }

            val notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()

            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val iconRes = try {
                R.drawable.ic_notification
            } catch (_: Exception) {
                context.applicationInfo.icon
            }

            val notificationBuilder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(if (iconRes != 0) iconRes else context.applicationInfo.icon)
                .setContentTitle(title.ifBlank { "CUSO Tailor" })
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(pendingIntent)

            manager.notify(notificationId, notificationBuilder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    /**
     * Registers device FCM token on login:
     * POST /api/notifications/fcm/register
     * Body: { "token": fcmToken, "platform": "android" }
     */
    fun registerFcmToken(fcmToken: String) {
        if (fcmToken.isBlank()) return
        viewModelScope.launch {
            repo.request<NotificationActionResponse> {
                post(
                    FCM_REGISTER_URL,
                    mapOf(
                        "token" to fcmToken,
                        "platform" to "android"
                    )
                )
            }
        }
    }

    /**
     * Unregisters device FCM token on logout:
     * POST /api/notifications/fcm/unregister
     * Body: { "token": fcmToken }
     */
    fun unregisterFcmToken(fcmToken: String, onComplete: (() -> Unit)? = null) {
        if (fcmToken.isBlank()) {
            onComplete?.invoke()
            return
        }
        viewModelScope.launch {
            repo.request<NotificationActionResponse> {
                post(
                    FCM_UNREGISTER_URL,
                    mapOf(
                        "token" to fcmToken
                    )
                )
            }
            onComplete?.invoke()
        }
    }

    /**
     * Automatically fetches device FCM token from Firebase and registers it (Call on Login)
     */
    fun registerDeviceFcmToken() {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    registerFcmToken(token)
                }
            }
    }

    /**
     * Automatically fetches device FCM token and unregisters it before logout
     */
    fun unregisterDeviceFcmToken(onComplete: () -> Unit = {}) {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    unregisterFcmToken(token, onComplete)
                } else {
                    onComplete()
                }
            }
            .addOnFailureListener {
                onComplete()
            }
    }

    /**
     * Connects persistent socket once user token and organizationId are available
     */
    fun startRealtimeSync(
        baseUrl: String,
        accessToken: String,
        memberId: String,
        organizationId: String
    ) {
        socketManager.connect(
            rawBaseUrl = baseUrl,
            accessToken = accessToken,
            organizationId = organizationId,
            userId = memberId
        )
    }

    // =========================================================================
    // 1. NOTIFICATIONS STATES
    // =========================================================================

    private val _notifications = MutableStateFlow<List<NotificationItemDto>>(emptyList())
    val notifications: StateFlow<List<NotificationItemDto>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private val _isLoadingNotifications = MutableStateFlow(false)
    val isLoadingNotifications: StateFlow<Boolean> = _isLoadingNotifications.asStateFlow()

    private val _notificationsError = MutableStateFlow<String?>(null)
    val notificationsError: StateFlow<String?> = _notificationsError.asStateFlow()

    val unreadNotifications: StateFlow<List<NotificationItemDto>> = _notifications
        .map { list -> list.filter { !it.isRead && !it.isDeleted } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // =========================================================================
    // 2. BUSINESS AGENDA STATES
    // =========================================================================

    private val _agendaData = MutableStateFlow(BusinessAgendaData())
    val agendaData: StateFlow<BusinessAgendaData> = _agendaData.asStateFlow()

    private val _isLoadingAgenda = MutableStateFlow(false)
    val isLoadingAgenda: StateFlow<Boolean> = _isLoadingAgenda.asStateFlow()

    private val _agendaError = MutableStateFlow<String?>(null)
    val agendaError: StateFlow<String?> = _agendaError.asStateFlow()

    val todayAgendaCount: StateFlow<Int> = _agendaData
        .map { it.todayAgenda.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val upcomingAgendaCount: StateFlow<Int> = _agendaData
        .map { it.upcomingEvents.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // =========================================================================
    // 3. NOTIFICATION API OPERATIONS
    // =========================================================================

    /**
     * Fetches notifications from GET /api/notifications
     */
    fun fetchNotifications() {
        viewModelScope.launch {
            _isLoadingNotifications.value = true
            _notificationsError.value = null

            val result = repo.request<NotificationListResponse> {
                get(NOTIFICATIONS_LIST_URL)
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        val activeList = res.data.filter { !it.isDeleted }
                        _notifications.value = activeList
                        _unreadCount.value = res.unreadCount
                    } else {
                        _notificationsError.value = res.message ?: "Failed to load notifications"
                    }
                },
                onFailure = { err ->
                    _notificationsError.value = err.message ?: "Network error loading notifications"
                }
            )
            _isLoadingNotifications.value = false
        }
    }

    /**
     * Marks a single notification as read with optimistic UI update
     */
    fun markNotificationAsRead(notificationId: String) {
        if (notificationId.isBlank()) return

        val target = _notifications.value.find { it._id == notificationId }
        if (target != null && !target.isRead) {
            _notifications.value = _notifications.value.map {
                if (it._id == notificationId) it.copy(isRead = true) else it
            }
            _unreadCount.value = (_unreadCount.value - 1).coerceAtLeast(0)
        }

        viewModelScope.launch {
            repo.request<NotificationActionResponse> {
                patch("$NOTIFICATION_MARK_READ_URL/$notificationId/read", emptyMap<String, Any>())
            }
        }
    }

    /**
     * Marks all notifications as read with optimistic UI update
     */
    fun markAllNotificationsAsRead() {
        if (_unreadCount.value == 0) return

        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
        _unreadCount.value = 0

        viewModelScope.launch {
            val result = repo.request<NotificationActionResponse> {
                patch(NOTIFICATION_MARK_ALL_READ_URL, emptyMap<String, Any>())
            }
            result.fold(
                onSuccess = { res ->
                    if (res.success) {
                        DynamicIslandManager.showSuccess("All notifications marked as read")
                    }
                },
                onFailure = {
                    // Reload from server if request failed
                    fetchNotifications()
                }
            )
        }
    }

    // =========================================================================
    // 4. BUSINESS AGENDA API OPERATIONS
    // =========================================================================

    /**
     * Fetches Business Agenda items from GET /api/documents/business-agenda
     */
    fun fetchBusinessAgenda() {
        viewModelScope.launch {
            _isLoadingAgenda.value = true
            _agendaError.value = null

            val result = repo.request<BusinessAgendaResponse> {
                get(BUSINESS_AGENDA_URL)
            }

            result.fold(
                onSuccess = { res ->
                    if (res.success && res.data != null) {
                        _agendaData.value = res.data
                    } else {
                        _agendaError.value = res.message
                    }
                },
                onFailure = { err ->
                    _agendaError.value = err.message
                }
            )
            _isLoadingAgenda.value = false
        }
    }

    // =========================================================================
    // 5. DATE FORMATTING UTILITIES
    // =========================================================================

    /**
     * Converts UTC ISO string to local "dd/MM/yyyy, HH:mm" format
     */
    fun formatNotificationDate(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "--"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(isoString) ?: return "--"
            SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.getDefault()).format(date)
        } catch (_: Exception) {
            "--"
        }
    }

    /**
     * Formats today's date as "Fri, 13 Nov, 2026" for the Business Agenda header
     */
    fun getFormattedTodayHeader(): String {
        return SimpleDateFormat("EEE, dd MMM, yyyy", Locale.getDefault()).format(Date())
    }
}