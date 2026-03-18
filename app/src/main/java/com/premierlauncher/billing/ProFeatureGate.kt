package com.premierlauncher.billing

/**
 * Inline helper to gate Pro features.
 *
 * Usage:
 * ```kotlin
 * proOnly(isPro = uiState.isPro, onUpgradePrompt = { navController.navigate("upgrade") }) {
 *     AdvancedGestureSettings()
 * }
 * ```
 *
 * If [isPro] is false, [onUpgradePrompt] is invoked instead of [content].
 */
inline fun proOnly(
    isPro: Boolean,
    crossinline onUpgradePrompt: () -> Unit,
    crossinline content: () -> Unit
) {
    if (isPro) {
        content()
    } else {
        onUpgradePrompt()
    }
}
