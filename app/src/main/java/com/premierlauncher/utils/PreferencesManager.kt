package com.premierlauncher.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Extension property creates a single DataStore instance per process
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_prefs")

/**
 * Jetpack DataStore wrapper for all non-layout user preferences.
 *
 * Room handles structural layout (positions, folders, dock).
 * DataStore handles simple scalar settings (theme, icon size, PIN hash, etc.).
 */
@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val store = context.dataStore

    // --- Keys -------------------------------------------------------------------
    companion object {
        val KEY_DARK_THEME       = booleanPreferencesKey("dark_theme")
        val KEY_ICON_SIZE_DP     = floatPreferencesKey("icon_size_dp")
        val KEY_GRID_COLUMNS     = intPreferencesKey("grid_columns")
        val KEY_SHOW_LABELS      = booleanPreferencesKey("show_labels")
        val KEY_SHOW_DOCK        = booleanPreferencesKey("show_dock")
        val KEY_PIN_HASH         = stringPreferencesKey("pin_hash")
        val KEY_PRO_UNLOCKED     = booleanPreferencesKey("pro_unlocked")
        val KEY_SWIPE_UP_PKG     = stringPreferencesKey("swipe_up_pkg")
        val KEY_SWIPE_DOWN_PKG   = stringPreferencesKey("swipe_down_pkg")
        val KEY_DOUBLE_TAP_LOCK  = booleanPreferencesKey("double_tap_lock")

        // Defaults
        const val DEFAULT_ICON_SIZE_DP = 56f
        const val DEFAULT_GRID_COLUMNS = 4
    }

    // --- Flows ------------------------------------------------------------------

    val isDarkTheme: Flow<Boolean> = store.data.map { it[KEY_DARK_THEME] ?: false }
    val iconSizeDp: Flow<Float> = store.data.map { it[KEY_ICON_SIZE_DP] ?: DEFAULT_ICON_SIZE_DP }
    val gridColumns: Flow<Int> = store.data.map { it[KEY_GRID_COLUMNS] ?: DEFAULT_GRID_COLUMNS }
    val showLabels: Flow<Boolean> = store.data.map { it[KEY_SHOW_LABELS] ?: true }
    val showDock: Flow<Boolean> = store.data.map { it[KEY_SHOW_DOCK] ?: true }
    val pinHash: Flow<String> = store.data.map { it[KEY_PIN_HASH] ?: "" }
    val proUnlocked: Flow<Boolean> = store.data.map { it[KEY_PRO_UNLOCKED] ?: false }
    val swipeUpPkg: Flow<String> = store.data.map { it[KEY_SWIPE_UP_PKG] ?: "" }
    val swipeDownPkg: Flow<String> = store.data.map { it[KEY_SWIPE_DOWN_PKG] ?: "" }
    val doubleTapLock: Flow<Boolean> = store.data.map { it[KEY_DOUBLE_TAP_LOCK] ?: false }

    // --- Setters ----------------------------------------------------------------

    suspend fun setDarkTheme(value: Boolean) = store.edit { it[KEY_DARK_THEME] = value }
    suspend fun setIconSizeDp(value: Float) = store.edit { it[KEY_ICON_SIZE_DP] = value }
    suspend fun setGridColumns(value: Int) = store.edit { it[KEY_GRID_COLUMNS] = value }
    suspend fun setShowLabels(value: Boolean) = store.edit { it[KEY_SHOW_LABELS] = value }
    suspend fun setShowDock(value: Boolean) = store.edit { it[KEY_SHOW_DOCK] = value }
    suspend fun setPinHash(hash: String) = store.edit { it[KEY_PIN_HASH] = hash }
    suspend fun setProUnlocked(value: Boolean) = store.edit { it[KEY_PRO_UNLOCKED] = value }
    suspend fun setSwipeUpPkg(pkg: String) = store.edit { it[KEY_SWIPE_UP_PKG] = pkg }
    suspend fun setSwipeDownPkg(pkg: String) = store.edit { it[KEY_SWIPE_DOWN_PKG] = pkg }
    suspend fun setDoubleTapLock(value: Boolean) = store.edit { it[KEY_DOUBLE_TAP_LOCK] = value }
}
