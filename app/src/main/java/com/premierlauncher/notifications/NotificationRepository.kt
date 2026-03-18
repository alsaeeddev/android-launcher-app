package com.premierlauncher.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Singleton repository that holds the current badge count map.
 *
 * [LauncherNotificationListener] writes to [_badgeCounts].
 * [LauncherViewModel] reads [badgeCounts] and surfaces it in [LauncherUiState].
 *
 * Thread-safe: [MutableStateFlow] handles concurrent updates safely.
 */
@Singleton
class NotificationRepository @Inject constructor() {

    private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())

    /** Observable map of packageName → unread notification count. */
    val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts.asStateFlow()

    /** Called by [LauncherNotificationListener] on each notification change. */
    fun update(counts: Map<String, Int>) {
        _badgeCounts.value = counts
    }

    /** Increment count for a single app. */
    fun increment(packageName: String) {
        val current = _badgeCounts.value.toMutableMap()
        current[packageName] = (current[packageName] ?: 0) + 1
        _badgeCounts.value = current
    }

    /** Clear count for a single app (e.g., all notifications dismissed). */
    fun clear(packageName: String) {
        val current = _badgeCounts.value.toMutableMap()
        current.remove(packageName)
        _badgeCounts.value = current
    }
}
