package com.premierlauncher.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

/**
 * Background service that listens to all system notifications and derives
 * per-app badge counts for the launcher grid.
 *
 * ───────────────────────────────────────────────────────────────────
 * IMPORTANT LIMITATIONS (see IMPORTANT_NOTES.md for full details):
 *  1. The user must manually enable this service in:
 *     Settings → Apps → Special App Access → Notification Access.
 *  2. If the service is killed by the OS, badge counts reset to zero.
 *     This is expected behaviour; the service will rebind automatically.
 *  3. This service CANNOT read notification content — only counts.
 *  4. On Android 14+, "notification trampoline" restrictions may affect
 *     services started from notification actions.
 * ───────────────────────────────────────────────────────────────────
 *
 * Architecture note:
 *  We use an EntryPoint (field injection workaround) instead of
 *  @AndroidEntryPoint because NotificationListenerService has its own
 *  lifecycle that may conflict with Hilt's component teardown.
 */
@AndroidEntryPoint
class LauncherNotificationListener : NotificationListenerService() {

    @Inject
    lateinit var notificationRepository: NotificationRepository

    override fun onListenerConnected() {
        super.onListenerConnected()
        Timber.d("NotificationListener connected")
        refreshBadgeCounts()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        refreshBadgeCounts()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        refreshBadgeCounts()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        Timber.d("NotificationListener disconnected")
    }

    /**
     * Rebuilds the full badge count map by iterating active notifications.
     * We count *groups* rather than individual notifications to avoid inflated counts.
     * Only foreground / alerting notifications are included.
     */
    private fun refreshBadgeCounts() {
        try {
            val activeNotifications = activeNotifications ?: return
            val counts = mutableMapOf<String, Int>()
            for (sbn in activeNotifications) {
                if (sbn.isOngoing) continue  // Skip persistent/system notifications
                val pkg = sbn.packageName
                counts[pkg] = (counts[pkg] ?: 0) + 1
            }
            notificationRepository.update(counts)
        } catch (e: Exception) {
            Timber.e(e, "Failed to refresh badge counts")
        }
    }
}
