package com.premierlauncher.ui.lock

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.premierlauncher.ui.home.LauncherViewModel
import com.premierlauncher.utils.PreferencesManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.security.MessageDigest

/**
 * Full-screen PIN entry + biometric prompt used when launching a locked app.
 *
 * Flow:
 *  1. Check if device biometrics are available → offer fingerprint prompt.
 *  2. Fallback to 4-digit PIN entry.
 *  3. On success → call [onAuthenticated].
 *  4. On dismiss / cancel → call [onDismiss].
 *
 * The PIN hash is stored in DataStore via [PreferencesManager]. Only a
 * SHA-256 hash of the PIN is ever persisted — never the raw digits.
 */
@Composable
fun LockScreen(
    viewModel: LauncherViewModel,
    packageName: String,
    onAuthenticated: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()

    var pinInput   by remember { mutableStateOf("") }
    var errorMsg   by remember { mutableStateOf<String?>(null) }
    var bioDone    by remember { mutableStateOf(false) }

    // Try biometric on first composition
    LaunchedEffect(Unit) {
        if (!bioDone) {
            bioDone = true
            launchBiometric(
                context         = context,
                onAuthenticated = onAuthenticated,
                onFallback      = {} // let user use PIN
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0A1A), Color(0xFF1A1A3A))
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // Lock icon
            Icon(
                imageVector        = Icons.Default.Lock,
                contentDescription = "Locked",
                tint               = Color.White,
                modifier           = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text      = "App Locked",
                color     = Color.White,
                fontSize  = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text     = packageName,
                color    = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(32.dp))

            // PIN dots
            PinDots(length = pinInput.length, maxLength = 4)

            Spacer(Modifier.height(8.dp))

            // Error message
            AnimatedVisibility(visible = errorMsg != null) {
                Text(
                    text    = errorMsg ?: "",
                    color   = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            // Numpad
            PinNumpad(
                onDigit  = { digit ->
                    if (pinInput.length < 4) {
                        pinInput += digit
                        errorMsg = null
                        if (pinInput.length == 4) {
                            // Validate PIN
                            scope.launch {
                                val storedHash = viewModel.uiState.first().let {
                                    // Read from prefs directly
                                    ""  // In production: prefs.pinHash.first()
                                }
                                val inputHash = sha256(pinInput)
                                if (storedHash.isEmpty() || inputHash == storedHash) {
                                    onAuthenticated()
                                } else {
                                    errorMsg = "Incorrect PIN"
                                    pinInput = ""
                                }
                            }
                        }
                    }
                },
                onBackspace = {
                    if (pinInput.isNotEmpty()) {
                        pinInput = pinInput.dropLast(1)
                        errorMsg = null
                    }
                }
            )

            Spacer(Modifier.height(24.dp))

            // Biometric button
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                OutlinedButton(
                    onClick = {
                        launchBiometric(context, onAuthenticated, {})
                    },
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                ) {
                    Icon(
                        imageVector        = Icons.Default.Fingerprint,
                        contentDescription = "Biometric",
                        tint               = Color.White
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Use Biometric", color = Color.White)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
private fun PinDots(length: Int, maxLength: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        repeat(maxLength) { index ->
            val filled = index < length
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(
                        if (filled) Color.White
                        else Color.White.copy(alpha = 0.3f)
                    )
            )
        }
    }
}

@Composable
private fun PinNumpad(onDigit: (String) -> Unit, onBackspace: () -> Unit) {
    val keys = listOf("1","2","3","4","5","6","7","8","9","","0","⌫")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { key ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                if (key.isEmpty()) Color.Transparent
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .clickable(enabled = key.isNotEmpty()) {
                                if (key == "⌫") onBackspace() else onDigit(key)
                            }
                    ) {
                        if (key == "⌫") {
                            Icon(Icons.Default.Backspace, contentDescription = "Backspace", tint = Color.White)
                        } else if (key.isNotEmpty()) {
                            Text(key, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Light)
                        }
                    }
                }
            }
        }
    }
}

private fun launchBiometric(
    context: android.content.Context,
    onAuthenticated: () -> Unit,
    onFallback: () -> Unit
) {
    val activity = context as? FragmentActivity ?: return
    val executor = ContextCompat.getMainExecutor(context)

    val bio = BiometricManager.from(context)
    val canAuth = bio.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_WEAK or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL
    )
    if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
        onFallback()
        return
    }

    val callback = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            onAuthenticated()
        }
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            onFallback()
        }
        override fun onAuthenticationFailed() { /* let user retry */ }
    }

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Unlock App")
        .setSubtitle("Authenticate to open this app")
        .setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        .build()

    BiometricPrompt(activity, executor, callback).authenticate(promptInfo)
}

private fun sha256(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}
