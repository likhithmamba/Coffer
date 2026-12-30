package com.example.ui.security

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.security.VaultPinManager
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

fun isDeviceBiometricAvailable(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
    val pm = context.packageManager
    return pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT) ||
        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            (pm.hasSystemFeature(PackageManager.FEATURE_FACE) || pm.hasSystemFeature(PackageManager.FEATURE_IRIS)))
}

fun launchNativeBiometricPrompt(
    context: Context,
    title: String = "Unlock Coffer Vault",
    subtitle: String = "Confirm your identity to access your private ledger",
    onSuccess: () -> Unit,
    onFallback: () -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onFallback()
        return
    }
    val executor = ContextCompat.getMainExecutor(context)
    runCatching {
        val signal = CancellationSignal()
        val prompt = BiometricPrompt.Builder(context)
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButton("Use PIN", executor) { _, _ -> onFallback() }
            .build()
        prompt.authenticate(
            signal,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    onFallback()
                }
            }
        )
    }.onFailure {
        onFallback()
    }
}

@Composable
fun VaultLockScreen(
    storedPinHash: String?,
    storedPinSalt: String?,
    biometricEnabled: Boolean,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val canUseBiometric = remember(biometricEnabled) {
        biometricEnabled && isDeviceBiometricAvailable(context)
    }

    var pinInput by remember { mutableStateOf("") }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var cooldownSeconds by remember { mutableIntStateOf(0) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(cooldownSeconds) {
        if (cooldownSeconds > 0) {
            delay(1000L)
            cooldownSeconds -= 1
        }
    }

    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric) {
            launchNativeBiometricPrompt(
                context = context,
                onSuccess = onUnlocked,
                onFallback = {}
            )
        }
    }

    fun triggerError(message: String) {
        errorText = message
        pinInput = ""
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            for (delta in listOf(18f, -18f, 12f, -12f, 6f, -6f, 0f)) {
                shakeOffset.animateTo(delta, spring(stiffness = Spring.StiffnessHigh))
            }
        }
    }

    fun submitPin(candidate: String) {
        if (cooldownSeconds > 0) return
        val ok = VaultPinManager.verifyPin(candidate, storedPinHash, storedPinSalt)
        if (ok) {
            failedAttempts = 0
            errorText = null
            onUnlocked()
        } else {
            failedAttempts += 1
            val cd = VaultPinManager.cooldownSecondsForFailures(failedAttempts)
            if (cd > 0) {
                cooldownSeconds = cd
                triggerError("Too many attempts. Wait ${cd}s before retrying.")
            } else {
                val left = VaultPinManager.MAX_ATTEMPTS_BEFORE_COOLDOWN - failedAttempts
                triggerError("Incorrect PIN · $left ${if (left == 1) "try" else "tries"} left")
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.heroSurface, Color(0xFF0A0908))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("vault_lock_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Engraved Vault Crest
            Surface(
                shape = CircleShape,
                color = palette.heroGold.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, palette.heroGold.copy(alpha = 0.45f)),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = palette.heroGold,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "COFFER VAULT",
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.2.sp,
                    color = palette.heroGold
                )
                Text(
                    text = "Enter your PIN",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 32.sp,
                    color = palette.heroOnSurface
                )
                Text(
                    text = when {
                        cooldownSeconds > 0 -> "Locked for ${cooldownSeconds}s"
                        errorText != null -> errorText!!
                        else -> "Your private offline ledger is protected"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (errorText != null || cooldownSeconds > 0) Color(0xFFDF6D5A) else palette.heroMuted,
                    textAlign = TextAlign.Center
                )
            }

            // Animated PIN dots (supports 4–6 digits)
            Row(
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(VaultPinManager.MAX_PIN_LENGTH) { idx ->
                    val filled = idx < pinInput.length
                    val dotSize by animateDpAsState(
                        targetValue = if (filled) 14.dp else 11.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "pin_dot_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(
                                when {
                                    filled -> palette.heroGold
                                    idx < VaultPinManager.MIN_PIN_LENGTH -> palette.heroLine
                                    else -> palette.heroLine.copy(alpha = 0.1f)
                                }
                            )
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Tactile Numeric Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        row.forEach { digit ->
                            VaultKeypadButton(
                                label = digit,
                                enabled = cooldownSeconds == 0,
                                onClick = {
                                    if (pinInput.length < VaultPinManager.MAX_PIN_LENGTH) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        errorText = null
                                        pinInput += digit
                                    }
                                },
                                testTag = "vault_pin_key_$digit"
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (canUseBiometric) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true, color = palette.heroGold),
                                    onClick = {
                                        launchNativeBiometricPrompt(
                                            context = context,
                                            onSuccess = onUnlocked,
                                            onFallback = {}
                                        )
                                    }
                                )
                                .testTag("vault_pin_biometric_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Fingerprint,
                                contentDescription = "Unlock with biometrics",
                                tint = palette.heroGold,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.size(68.dp))
                    }

                    VaultKeypadButton(
                        label = "0",
                        enabled = cooldownSeconds == 0,
                        onClick = {
                            if (pinInput.length < VaultPinManager.MAX_PIN_LENGTH) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                errorText = null
                                pinInput += "0"
                            }
                        },
                        testTag = "vault_pin_key_0"
                    )

                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = palette.heroOnSurface),
                                onClick = {
                                    if (pinInput.isNotEmpty()) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        pinInput = pinInput.dropLast(1)
                                    }
                                }
                            )
                            .testTag("vault_pin_backspace"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Backspace,
                            contentDescription = "Delete digit",
                            tint = palette.heroMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Explicit Unlock button (supports both 4- and 6-digit PINs seamlessly)
            Surface(
                onClick = {
                    if (VaultPinManager.isValidPinFormat(pinInput)) {
                        submitPin(pinInput)
                    } else {
                        triggerError("Enter at least 4 digits")
                    }
                },
                enabled = cooldownSeconds == 0 && pinInput.length >= VaultPinManager.MIN_PIN_LENGTH,
                shape = RoundedCornerShape(10.dp),
                color = if (pinInput.length >= VaultPinManager.MIN_PIN_LENGTH && cooldownSeconds == 0) {
                    palette.heroGold
                } else {
                    palette.heroLine
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("vault_pin_unlock_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "UNLOCK VAULT",
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.6.sp,
                        color = if (pinInput.length >= VaultPinManager.MIN_PIN_LENGTH && cooldownSeconds == 0) {
                            Color(0xFF141311)
                        } else {
                            palette.heroMuted
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultKeypadButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LedgerTheme.palette
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = Color(0xFF1F1D19),
        border = BorderStroke(1.dp, palette.heroLine),
        modifier = Modifier
            .size(68.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = InstrumentSerifFamily,
                fontSize = 28.sp,
                color = if (enabled) palette.heroOnSurface else palette.heroMuted
            )
        }
    }
}
