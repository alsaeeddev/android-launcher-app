package com.premierlauncher.gestures

import android.content.Context
import android.content.Intent
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.premierlauncher.utils.PackageUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central manager for all launcher gesture actions.
 *
 * Gesture detection (pointer events / tap counts) is handled in Compose with
 * gesture modifiers ([pointerInput], [detectTapGestures], etc.). This class
 * handles the *actions* triggered by those gestures.
 *
 * Actions:
 *  - [onDoubleTap]   → lock screen (requires DEVICE_ADMIN if used; deprecated on API 28+).
 *  - [onSwipeUp]     → launch user-configured app.
 *  - [onSwipeDown]   → launch user-configured app or open notifications.
 *  - [onTwoFingerSwipeDown] → open notification shade.
 */
@Singleton
class GestureManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val packageUtils: PackageUtils
) {

    // ─── Double tap ─────────────────────────────────────────────────────────────

    /**
     * Triggered when the user double-taps the wallpaper area.
     * Locking the screen programmatically requires the app to be a
     * Device Policy Manager (DPM) administrator — prompt the user to enable it
     * in Settings if not already granted.
     *
     * On Android 9+ [lockScreen] via DPM.lockNow() is the recommended path.
     */
    fun onDoubleTap() {
        Timber.d("Gesture: double tap")
        haptic()
        // TODO: call devicePolicyManager.lockNow() once admin rights are granted
        // context.getSystemService<DevicePolicyManager>()?.lockNow()
    }

    // ─── Swipe up ───────────────────────────────────────────────────────────────

    /**
     * Launch the package configured as the swipe-up shortcut.
     * Falls back to the app drawer / search if no package is set.
     */
    fun onSwipeUp(packageName: String) {
        Timber.d("Gesture: swipe up → $packageName")
        launchPackage(packageName)
    }

    // ─── Swipe down ─────────────────────────────────────────────────────────────

    /**
     * Launch the package configured as the swipe-down shortcut.
     * Typical use: camera, phone, or notification shade expansion.
     *
     * Opening the notification shade programmatically requires
     * `StatusBarManager` which is a hidden API — guide the user to pull down
     * or use an Accessibility service instead.
     */
    fun onSwipeDown(packageName: String) {
        Timber.d("Gesture: swipe down → $packageName")
        if (packageName.isNotBlank()) {
            launchPackage(packageName)
        }
        // Else: notification shade will open via the system (handled in HomeScreen)
    }

    // ─── Two-finger swipe ───────────────────────────────────────────────────────

    /** Open quick settings / notification shade using two-finger swipe. */
    fun onTwoFingerSwipeDown() {
        Timber.d("Gesture: two-finger swipe down")
        haptic()
        // Guide: use a registered Accessibility Service to expand status bar
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private fun launchPackage(packageName: String) {
        val intent = packageUtils.getLaunchIntent(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Timber.e(e, "Could not launch $packageName")
        }
    }

    private fun haptic() {
        @Suppress("DEPRECATION")
        try {
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.vibrate(
                VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } catch (_: Exception) {}
    }
}
