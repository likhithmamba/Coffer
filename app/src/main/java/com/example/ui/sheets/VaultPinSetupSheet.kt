package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.VaultPinManager
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.LedgerSecondaryButton
import com.example.ui.security.isDeviceBiometricAvailable
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultPinSetupSheet(
    isCurrentlyEnabled: Boolean,
    biometricEnabled: Boolean,
    onSavePin: (String, String, Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onDisableLock: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val bioAvailable = remember { isDeviceBiometricAvailable(context) }

    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var enableBio by remember { mutableStateOf(biometricEnabled && bioAvailable) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.paper2,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DEVICE-LOCAL SECURITY",
                        fontFamily = InterFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                        color = palette.amber
                    )
                    Text(
                        text = if (isCurrentlyEnabled) "Manage Vault Lock" else "Set Vault Lock PIN",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 28.sp,
                        color = palette.ink
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = palette.ink3)
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.paper3,
                border = BorderStroke(1.dp, palette.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = palette.amber, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Your PIN is hashed with PBKDF2-HMAC-SHA256 and a random salt on this device. Plaintext PINs are never saved. If forgotten, reinstalling Coffer clears the lock (restore from your .coffer backup).",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink2
                    )
                }
            }

            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { pin = it; error = null } },
                label = { Text(if (isCurrentlyEnabled) "New PIN (4–6 digits)" else "PIN (4–6 digits)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("vault_setup_pin_input")
            )

            OutlinedTextField(
                value = confirmPin,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { confirmPin = it; error = null } },
                label = { Text("Confirm PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.ink,
                    unfocusedBorderColor = palette.line2,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier.fillMaxWidth().testTag("vault_setup_pin_confirm")
            )

            if (bioAvailable) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = palette.sage, modifier = Modifier.size(20.dp))
                        Column {
                            Text("Allow Biometric Unlock", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                            Text("Use fingerprint or face alongside your PIN", style = MaterialTheme.typography.bodySmall, color = palette.ink4)
                        }
                    }
                    Switch(
                        checked = enableBio,
                        onCheckedChange = {
                            enableBio = it
                            if (isCurrentlyEnabled) onToggleBiometric(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.paper2,
                            checkedTrackColor = palette.sage
                        ),
                        modifier = Modifier.testTag("vault_setup_bio_switch")
                    )
                }
            }

            if (error != null) {
                Text(text = error!!, style = MaterialTheme.typography.bodySmall, color = palette.accent)
            }

            LedgerPrimaryButton(
                text = if (isCurrentlyEnabled) "Update PIN" else "Enable Vault Lock",
                onClick = {
                    when {
                        !VaultPinManager.isValidPinFormat(pin) ->
                            error = "PIN must be 4 to 6 digits."
                        pin != confirmPin ->
                            error = "PIN entries do not match."
                        else -> {
                            val hashed = VaultPinManager.hashPin(pin)
                            onSavePin(hashed.hashHex, hashed.saltHex, enableBio)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("vault_setup_save_button")
            )

            if (isCurrentlyEnabled) {
                HorizontalDivider(thickness = 1.dp, color = palette.line)
                LedgerSecondaryButton(
                    text = "Disable Vault Lock",
                    onClick = onDisableLock,
                    modifier = Modifier.fillMaxWidth().testTag("vault_setup_disable_button")
                )
            }
        }
    }
}
