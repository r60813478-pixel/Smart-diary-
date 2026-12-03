package com.example.ui.lock

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LockType
import com.example.data.local.SecurityQuestionPair
import com.example.data.local.VaultConfig
import com.example.ui.wallpapers.WallpaperBackground
import com.example.ui.wallpapers.WallpaperCatalog
import kotlinx.coroutines.launch

@Composable
fun LockSetupScreen(
    onSetupComplete: (LockType, String, List<SecurityQuestionPair>) -> Unit,
) {
    var step by remember { mutableStateOf(1) } // 1: Choose & enter lock, 2: Confirm lock, 3: 3 Security Questions
    var selectedType by remember { mutableStateOf(LockType.PIN) }
    var firstSecret by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val wallpaper = WallpaperCatalog.getById(2)

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(wallpaper = wallpaper)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(145.dp),
                tonalElevation = 4.dp,
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.img_diary_sanctuary_1796280956551),
                        contentDescription = "Smart Diary sanctuary banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.42f)),
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                    ) {
                        Text(
                            text = "Smart Diary",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Text(
                            text = "Protect your thoughts with PIN, Pattern, or Password + 3 recovery questions",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("1. Lock Type", "2. Confirm", "3. 3 Questions").forEachIndexed { i, label ->
                    val active = (i + 1) == step
                    Surface(
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when (step) {
                        1 -> {
                            Text(
                                text = "Choose Your Lock Style",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Switch anytime later in Security Vault",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            LockTypeSelectorRow(
                                selectedType = selectedType,
                                onSelect = {
                                    selectedType = it
                                    firstSecret = ""
                                    errorMessage = null
                                },
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            when (selectedType) {
                                LockType.PIN -> {
                                    Text(
                                        text = "Enter a 4–8 digit PIN",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    PinPadInput(
                                        pin = firstSecret,
                                        submitLabel = "Continue",
                                        onPinChange = { firstSecret = it; errorMessage = null },
                                        onSubmit = {
                                            if (it.length >= 4) step = 2
                                            else errorMessage = "PIN must be at least 4 digits."
                                        },
                                    )
                                }
                                LockType.PATTERN -> {
                                    Text(
                                        text = "Connect at least 4 glowing nodes",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    PatternGridInput(
                                        isError = errorMessage != null,
                                        onPatternCompleted = { code ->
                                            val count = code.split("-").size
                                            if (count < 4) {
                                                errorMessage = "Connect at least 4 dots."
                                            } else {
                                                firstSecret = code
                                                errorMessage = null
                                                step = 2
                                            }
                                        },
                                    )
                                }
                                LockType.PASSWORD -> {
                                    PasswordInputBox(
                                        password = firstSecret,
                                        label = "Create password (min 4 chars)",
                                        submitLabel = "Continue",
                                        onPasswordChange = { firstSecret = it; errorMessage = null },
                                        onSubmit = {
                                            if (firstSecret.length >= 4) step = 2
                                            else errorMessage = "Password must be at least 4 characters."
                                        },
                                    )
                                }
                            }
                        }

                        2 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = {
                                    step = 1
                                    confirmPin = ""
                                    confirmPassword = ""
                                    errorMessage = null
                                }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                                Text(
                                    text = "Confirm Your ${selectedType.displayName}",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            when (selectedType) {
                                LockType.PIN -> {
                                    PinPadInput(
                                        pin = confirmPin,
                                        submitLabel = "Confirm PIN",
                                        onPinChange = { confirmPin = it; errorMessage = null },
                                        onSubmit = {
                                            if (it == firstSecret) {
                                                errorMessage = null
                                                step = 3
                                            } else {
                                                errorMessage = "PINs did not match. Try again."
                                                confirmPin = ""
                                            }
                                        },
                                    )
                                }
                                LockType.PATTERN -> {
                                    Text(
                                        text = "Draw your pattern one more time to confirm",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    PatternGridInput(
                                        isError = errorMessage != null,
                                        onPatternCompleted = { code ->
                                            if (code == firstSecret) {
                                                errorMessage = null
                                                step = 3
                                            } else {
                                                errorMessage = "Patterns didn't match. Draw again."
                                            }
                                        },
                                    )
                                }
                                LockType.PASSWORD -> {
                                    PasswordInputBox(
                                        password = confirmPassword,
                                        label = "Re-enter password",
                                        submitLabel = "Confirm Password",
                                        onPasswordChange = { confirmPassword = it; errorMessage = null },
                                        onSubmit = {
                                            if (confirmPassword == firstSecret) {
                                                errorMessage = null
                                                step = 3
                                            } else {
                                                errorMessage = "Passwords do not match."
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        3 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = { step = 1; errorMessage = null }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                                Column {
                                    Text(
                                        text = "3 Recovery Questions",
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                    Text(
                                        text = "Required if you ever forget your ${selectedType.displayName.lowercase()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            SecurityQuestionsForm(
                                submitLabel = "Lock & Open My Diary",
                                onSave = { questions ->
                                    onSetupComplete(selectedType, firstSecret, questions)
                                },
                            )
                        }
                    }

                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LockGateScreen(
    config: VaultConfig,
    onUnlockAttempt: suspend (String) -> Boolean,
    onForgotLock: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var pinInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val bgWallpaper = if (config.applyWallpaperToLock) {
        WallpaperCatalog.getById(config.activeWallpaperId)
    } else {
        WallpaperCatalog.getById(2)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(wallpaper = bgWallpaper)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.52f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Diary locked",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Smart Diary",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Enter your ${config.lockType.displayName} to unlock",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    when (config.lockType) {
                        LockType.PIN -> {
                            PinPadInput(
                                pin = pinInput,
                                submitLabel = "Unlock Diary",
                                onPinChange = { pinInput = it; errorMsg = null },
                                onSubmit = { attempt ->
                                    scope.launch {
                                        if (!onUnlockAttempt(attempt)) {
                                            errorMsg = "Incorrect PIN. Try again or answer your 3 security questions."
                                            pinInput = ""
                                        }
                                    }
                                },
                            )
                        }
                        LockType.PATTERN -> {
                            PatternGridInput(
                                isError = errorMsg != null,
                                onPatternCompleted = { code ->
                                    scope.launch {
                                        if (!onUnlockAttempt(code)) {
                                            errorMsg = "Pattern didn't match. Try again."
                                        }
                                    }
                                },
                            )
                        }
                        LockType.PASSWORD -> {
                            PasswordInputBox(
                                password = passwordInput,
                                label = "Diary Password",
                                submitLabel = "Unlock Diary",
                                onPasswordChange = { passwordInput = it; errorMsg = null },
                                onSubmit = {
                                    scope.launch {
                                        if (!onUnlockAttempt(passwordInput)) {
                                            errorMsg = "Wrong password. Check spelling or recover below."
                                        }
                                    }
                                },
                            )
                        }
                    }

                    errorMsg?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(
                        onClick = onForgotLock,
                        modifier = Modifier.testTag("forgot_lock_button"),
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Forgot ${config.lockType.displayName}? Answer 3 Security Questions")
                    }
                }
            }
        }
    }
}

@Composable
fun SecurityRecoveryScreen(
    config: VaultConfig,
    needsReset: Boolean,
    onVerifyAnswers: suspend (String, String, String) -> List<Boolean>,
    onResetComplete: (LockType, String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    var ans1 by remember { mutableStateOf("") }
    var ans2 by remember { mutableStateOf("") }
    var ans3 by remember { mutableStateOf("") }
    var checks by remember { mutableStateOf<List<Boolean>?>(null) }

    var newType by remember { mutableStateOf(config.lockType) }
    var newPin by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var resetError by remember { mutableStateOf<String?>(null) }

    val wallpaper = WallpaperCatalog.getById(config.activeWallpaperId)

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(wallpaper = wallpaper)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to lock")
                        }
                        Icon(
                            Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (needsReset) "Create New Lock" else "3 Security Questions",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }

                    if (!needsReset) {
                        Text(
                            text = "Answer all three security questions you set up to unlock and reset your diary lock.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        RecoveryQuestionInput(
                            number = 1,
                            question = config.question1,
                            answer = ans1,
                            isWrong = checks?.getOrNull(0) == false,
                            onAnswerChange = { ans1 = it; checks = null },
                        )
                        RecoveryQuestionInput(
                            number = 2,
                            question = config.question2,
                            answer = ans2,
                            isWrong = checks?.getOrNull(1) == false,
                            onAnswerChange = { ans2 = it; checks = null },
                        )
                        RecoveryQuestionInput(
                            number = 3,
                            question = config.question3,
                            answer = ans3,
                            isWrong = checks?.getOrNull(2) == false,
                            onAnswerChange = { ans3 = it; checks = null },
                        )

                        if (checks != null && checks!!.any { !it }) {
                            Text(
                                text = "One or more answers didn't match. Answers aren't case-sensitive.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    checks = onVerifyAnswers(ans1, ans2, ans3)
                                }
                            },
                            enabled = ans1.isNotBlank() && ans2.isNotBlank() && ans3.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("verify_recovery_button"),
                        ) {
                            Text("Verify All 3 Answers")
                        }
                    } else {
                        Text(
                            text = "Verified! Pick a new PIN, Pattern, or Password for your diary.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                        LockTypeSelectorRow(
                            selectedType = newType,
                            onSelect = {
                                newType = it
                                newPin = ""
                                newPassword = ""
                                resetError = null
                            },
                        )

                        when (newType) {
                            LockType.PIN -> {
                                PinPadInput(
                                    pin = newPin,
                                    submitLabel = "Save New PIN & Unlock",
                                    onPinChange = { newPin = it; resetError = null },
                                    onSubmit = {
                                        if (it.length >= 4) onResetComplete(LockType.PIN, it)
                                        else resetError = "Enter at least 4 digits."
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                )
                            }
                            LockType.PATTERN -> {
                                Text(
                                    text = "Draw your new pattern (min 4 dots)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                PatternGridInput(
                                    isError = resetError != null,
                                    onPatternCompleted = { code ->
                                        if (code.split("-").size >= 4) {
                                            onResetComplete(LockType.PATTERN, code)
                                        } else {
                                            resetError = "Connect at least 4 dots."
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                )
                            }
                            LockType.PASSWORD -> {
                                PasswordInputBox(
                                    password = newPassword,
                                    label = "New Password",
                                    submitLabel = "Save Password & Unlock",
                                    onPasswordChange = { newPassword = it; resetError = null },
                                    onSubmit = {
                                        if (newPassword.length >= 4) onResetComplete(LockType.PASSWORD, newPassword)
                                        else resetError = "Password must be at least 4 characters."
                                    },
                                )
                            }
                        }

                        resetError?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecoveryQuestionInput(
    number: Int,
    question: String,
    answer: String,
    isWrong: Boolean,
    onAnswerChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Q$number: $question",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            value = answer,
            onValueChange = onAnswerChange,
            label = { Text("Answer $number") },
            isError = isWrong,
            singleLine = true,
            supportingText = if (isWrong) {
                { Text("Answer does not match") }
            } else null,
            modifier = Modifier.fillMaxWidth().testTag("recovery_answer_$number"),
        )
    }
}
