# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# ─── Kotlin ──────────────────────────────────────────────────────────────────
-keepclassmembers class **$WhenMappings { *; }
-keep class kotlin.Metadata { *; }

# ─── Hilt / Dagger ───────────────────────────────────────────────────────────
-keepclassmembers,allowobfuscation class * {
    @javax.inject.* <fields>;
    @javax.inject.* <init>(...);
    @dagger.* <methods>;
}
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.lifecycle.HiltViewModelFactory { *; }

# ─── Room ─────────────────────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# ─── Gson (for backup/restore) ───────────────────────────────────────────────
-keepclassmembers class com.premierlauncher.** {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.premierlauncher.utils.BackupRestoreManager$LayoutSnapshot { *; }

# ─── Biometric ───────────────────────────────────────────────────────────────
-keep class androidx.biometric.** { *; }

# ─── Coil ────────────────────────────────────────────────────────────────────
-dontwarn coil.**

# ─── Compose ─────────────────────────────────────────────────────────────────
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
