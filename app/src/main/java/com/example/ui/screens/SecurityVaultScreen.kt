package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.LockType
import com.example.data.local.SecurityQuestionPair
import com.example.data.local.VaultConfig
import com.example.ui.lock.LockTypeSelectorRow
import com.example.ui.lock.PasswordInputBox
import com.example.ui.lock.PatternGridInput
import com.example.ui.lock.PinPadInput
import com.example.ui.lock.SecurityQuestionsForm
import kotlinx.coroutines.launch

private enum class VaultSheetMode {
    NONE,
    CHANGE_LOCK,
    EDIT_QUESTIONS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityVaultScreen(
    config: VaultConfig,
    onVerifyCurrentSecret: suspend (String) -> Boolean,
    onUpdateLockCredential: (LockType, String) -> Unit,
    onUpdateSecurityQuestions: (List<SecurityQuestionPair>) -> Unit,
    onSetLockEnabled: (Boolean) -> Unit,
    onSetApplyWallpaperToLock: (Boolean) -> Unit,
    onSetAutoLockOnPause: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var sheetMode by remember { mutableStateOf(VaultSheetMode.NONE) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 5.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Column {
                            Text(text = "Diary Lock Vault", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Active Lock: ${config.lockType.displayName} • ${if (config.isLockEnabled) "Protected" else "Unlocked"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    statusBanner?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(text = "Lock Methods (PIN, Pattern & Password)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Switch between PIN, Pattern, or Password anytime without losing your diary entries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { sheetMode = VaultSheetMode.CHANGE_LOCK },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("change_lock_type_button"),
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Change Lock")
                        }
                        OutlinedButton(
                            onClick = onLockNow,
                            enabled = config.isLockEnabled,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("vault_lock_now_button"),
                        ) {
                            Text("Lock Now")
                        }
                    }

                    VaultSwitchRow(
                        title = "Enable Diary Lock",
                        subtitle = "Require ${config.lockType.displayName} when opening the diary",
                        checked = config.isLockEnabled,
                        onCheckedChange = onSetLockEnabled,
                    )
                    VaultSwitchRow(
                        title = "Auto-Lock on Minimize",
                        subtitle = "Lock automatically when leaving the app",
                        checked = config.autoLockOnPause,
                        onCheckedChange = onSetAutoLockOnPause,
                    )
                    VaultSwitchRow(
                        title = "Show Wallpaper on Lock Screen",
                        subtitle = "Display your active wallpaper behind the lock pad",
                        checked = config.applyWallpaperToLock,
                        onCheckedChange = onSetApplyWallpaperToLock,
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(text = "3 Security Recovery Questions", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("1. ${config.question1}", style = MaterialTheme.typography.bodyMedium)
                    Text("2. ${config.question2}", style = MaterialTheme.typography.bodyMedium)
                    Text("3. ${config.question3}", style = MaterialTheme.typography.bodyMedium)

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { sheetMode = VaultSheetMode.EDIT_QUESTIONS },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_security_questions_button"),
                    ) {
                        Text("Update 3 Security Questions")
                    }
                }
            }
        }
    }

    if (sheetMode != VaultSheetMode.NONE) {
        val scope = rememberCoroutineScope()
        var verifiedCurrent by remember(sheetMode) { mutableStateOf(false) }
        var verifyPin by remember(sheetMode) { mutableStateOf("") }
        var verifyPassword by remember(sheetMode) { mutableStateOf("") }
        var verifyError by remember(sheetMode) { mutableStateOf<String?>(null) }

        var chosenType by remember(sheetMode) { mutableStateOf(config.lockType) }
        var newPin by remember(sheetMode) { mutableStateOf("") }
        var newPassword by remember(sheetMode) { mutableStateOf("") }
        var newLockError by remember(sheetMode) { mutableStateOf<String?>(null) }

        ModalBottomSheet(onDismissRequest = { sheetMode = VaultSheetMode.NONE }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!verifiedCurrent) {
                    Text(
                        text = "Verify Current ${config.lockType.displayName}",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    when (config.lockType) {
                        LockType.PIN -> PinPadInput(
                            pin = verifyPin,
                            submitLabel = "Verify",
                            onPinChange = { verifyPin = it; verifyError = null },
                            onSubmit = { attempt ->
                                scope.launch {
                                    if (onVerifyCurrentSecret(attempt)) verifiedCurrent = true
                                    else {
                                        verifyError = "Incorrect PIN."
                                        verifyPin = ""
                                    }
                                }
                            },
                        )
                        LockType.PATTERN -> PatternGridInput(
                            isError = verifyError != null,
                            onPatternCompleted = { code ->
                                scope.launch {
                                    if (onVerifyCurrentSecret(code)) verifiedCurrent = true
                                    else verifyError = "Pattern didn't match."
                                }
                            },
                        )
                        LockType.PASSWORD -> PasswordInputBox(
                            password = verifyPassword,
                            label = "Current Password",
                            submitLabel = "Verify",
                            onPasswordChange = { verifyPassword = it; verifyError = null },
                            onSubmit = {
                                scope.launch {
                                    if (onVerifyCurrentSecret(verifyPassword)) verifiedCurrent = true
                                    else verifyError = "Incorrect password."
                                }
                            },
                        )
                    }
                    verifyError?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                } else if (sheetMode == VaultSheetMode.CHANGE_LOCK) {
                    Text(text = "Select New Lock Type", style = MaterialTheme.typography.titleLarge)
                    LockTypeSelectorRow(
                        selectedType = chosenType,
                        onSelect = {
                            chosenType = it
                            newPin = ""
                            newPassword = ""
                            newLockError = null
                        },
                    )
                    when (chosenType) {
                        LockType.PIN -> PinPadInput(
                            pin = newPin,
                            submitLabel = "Save New PIN",
                            onPinChange = { newPin = it; newLockError = null },
                            onSubmit = {
                                if (it.length >= 4) {
                                    onUpdateLockCredential(LockType.PIN, it)
                                    statusBanner = "Lock updated to PIN."
                                    sheetMode = VaultSheetMode.NONE
                                } else newLockError = "PIN must be at least 4 digits."
                            },
                        )
                        LockType.PATTERN -> {
                            Text(
                                text = "Draw your new pattern (min 4 dots)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            PatternGridInput(
                                isError = newLockError != null,
                                onPatternCompleted = { code ->
                                    if (code.split("-").size >= 4) {
                                        onUpdateLockCredential(LockType.PATTERN, code)
                                        statusBanner = "Lock updated to Pattern."
                                        sheetMode = VaultSheetMode.NONE
                                    } else newLockError = "Connect at least 4 dots."
                                },
                            )
                        }
                        LockType.PASSWORD -> PasswordInputBox(
                            password = newPassword,
                            label = "New Password (min 4 chars)",
                            submitLabel = "Save New Password",
                            onPasswordChange = { newPassword = it; newLockError = null },
                            onSubmit = {
                                if (newPassword.length >= 4) {
                                    onUpdateLockCredential(LockType.PASSWORD, newPassword)
                                    statusBanner = "Lock updated to Password."
                                    sheetMode = VaultSheetMode.NONE
                                } else newLockError = "Password must be at least 4 characters."
                            },
                        )
                    }
                    newLockError?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Text(text = "Update 3 Security Questions", style = MaterialTheme.typography.titleLarge)
                    SecurityQuestionsForm(
                        initialQuestions = listOf(
                            SecurityQuestionPair(config.question1, ""),
                            SecurityQuestionPair(config.question2, ""),
                            SecurityQuestionPair(config.question3, ""),
                        ),
                        submitLabel = "Save Updated Questions",
                        onSave = { updated ->
                            onUpdateSecurityQuestions(updated)
                            statusBanner = "3 security questions updated."
                            sheetMode = VaultSheetMode.NONE
                        },
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun VaultSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
