package com.example.ui.lock

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.LockType
import com.example.data.local.SecurityQuestionBank
import com.example.data.local.SecurityQuestionPair
import kotlin.math.hypot

@Composable
fun LockTypeSelectorRow(
    selectedType: LockType,
    onSelect: (LockType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LockType.entries.forEach { type ->
            val selected = type == selectedType
            val bg by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                label = "lockTypeBg",
            )
            val fg by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                label = "lockTypeFg",
            )
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelect(type) }
                    .testTag("lock_type_${type.name.lowercase()}"),
                color = bg,
                shape = RoundedCornerShape(14.dp),
                tonalElevation = if (selected) 4.dp else 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = type.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
fun PinPadInput(
    pin: String,
    maxLength: Int = 8,
    minLength: Int = 4,
    showSubmitButton: Boolean = true,
    submitLabel: String = "Unlock",
    onPinChange: (String) -> Unit,
    onSubmit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = modifier.widthIn(max = 320.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // PIN dot indicator row
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 12.dp),
        ) {
            val slots = maxOf(minLength, pin.length).coerceAtMost(maxLength)
            for (i in 0 until slots) {
                val filled = i < pin.length
                Box(
                    modifier = Modifier
                        .size(if (filled) 16.dp else 14.dp)
                        .clip(CircleShape)
                        .background(
                            if (filled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        ),
                )
            }
        }

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("CLR", "0", "DEL"),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    row.forEach { key ->
                        Surface(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    when (key) {
                                        "CLR" -> onPinChange("")
                                        "DEL" -> if (pin.isNotEmpty()) onPinChange(pin.dropLast(1))
                                        else -> if (pin.length < maxLength) onPinChange(pin + key)
                                    }
                                }
                                .testTag("pin_key_$key"),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            tonalElevation = 2.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when (key) {
                                    "DEL" -> Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Backspace",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                    )
                                    "CLR" -> Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    else -> Text(
                                        text = key,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showSubmitButton) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { onSubmit(pin) },
                enabled = pin.length >= minLength,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pin_submit_button"),
            ) {
                Text(submitLabel)
            }
        }
    }
}

@Composable
fun PatternGridInput(
    onPatternCompleted: (String) -> Unit,
    isError: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val selectedNodes = remember { mutableStateListOf<Int>() }
    var dragPoint by remember { mutableStateOf<Offset?>(null) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error
    val activeColor = if (isError) errorColor else primaryColor
    val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .widthIn(max = 280.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        selectedNodes.clear()
                        dragPoint = startOffset
                        val hit = hitTestPatternNode(startOffset, size.width.toFloat(), size.height.toFloat())
                        if (hit != null) {
                            selectedNodes.add(hit)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val pos = change.position
                        dragPoint = pos
                        val hit = hitTestPatternNode(pos, size.width.toFloat(), size.height.toFloat())
                        if (hit != null && !selectedNodes.contains(hit)) {
                            // Auto-connect intermediate node if jumping across row/col/diagonal
                            if (selectedNodes.isNotEmpty()) {
                                val prev = selectedNodes.last()
                                val mid = intermediateNode(prev, hit)
                                if (mid != null && !selectedNodes.contains(mid)) {
                                    selectedNodes.add(mid)
                                }
                            }
                            selectedNodes.add(hit)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    onDragEnd = {
                        dragPoint = null
                        if (selectedNodes.isNotEmpty()) {
                            val code = selectedNodes.joinToString("-")
                            onPatternCompleted(code)
                        }
                        selectedNodes.clear()
                    },
                    onDragCancel = {
                        dragPoint = null
                        selectedNodes.clear()
                    },
                )
            }
            .testTag("pattern_lock_grid"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            val centers = (0 until 9).map { idx ->
                val row = idx / 3
                val col = idx % 3
                Offset(
                    x = size.width * (0.17f + col * 0.33f),
                    y = size.height * (0.17f + row * 0.33f),
                )
            }

            // Draw connecting path
            if (selectedNodes.isNotEmpty()) {
                val path = androidx.compose.ui.graphics.Path().apply {
                    val first = centers[selectedNodes.first()]
                    moveTo(first.x, first.y)
                    for (i in 1 until selectedNodes.size) {
                        val pt = centers[selectedNodes[i]]
                        lineTo(pt.x, pt.y)
                    }
                    dragPoint?.let { dp ->
                        // Adjust dragPoint by the 20.dp padding offset roughly inside canvas
                        lineTo(
                            (dp.x - 20.dp.toPx()).coerceIn(0f, size.width),
                            (dp.y - 20.dp.toPx()).coerceIn(0f, size.height),
                        )
                    }
                }
                drawPath(
                    path = path,
                    color = activeColor.copy(alpha = 0.72f),
                    style = Stroke(
                        width = 8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            // Draw 9 nodes
            centers.forEachIndexed { idx, center ->
                val isSelected = selectedNodes.contains(idx)
                drawCircle(
                    color = if (isSelected) activeColor.copy(alpha = 0.22f) else Color.Transparent,
                    radius = 24.dp.toPx(),
                    center = center,
                )
                drawCircle(
                    color = if (isSelected) activeColor else inactiveColor,
                    radius = if (isSelected) 12.dp.toPx() else 9.dp.toPx(),
                    center = center,
                )
                if (isSelected) {
                    drawCircle(
                        color = Color.White,
                        radius = 4.5.dp.toPx(),
                        center = center,
                    )
                }
            }
        }
    }
}

private fun hitTestPatternNode(offset: Offset, width: Float, height: Float): Int? {
    val pad = width * 0.08f
    val innerW = (width - pad * 2f).coerceAtLeast(1f)
    val innerH = (height - pad * 2f).coerceAtLeast(1f)
    val threshold = innerW * 0.17f
    for (idx in 0 until 9) {
        val row = idx / 3
        val col = idx % 3
        val cx = pad + innerW * (0.17f + col * 0.33f)
        val cy = pad + innerH * (0.17f + row * 0.33f)
        if (hypot(offset.x - cx, offset.y - cy) <= threshold) {
            return idx
        }
    }
    return null
}

private fun intermediateNode(a: Int, b: Int): Int? {
    val ar = a / 3
    val ac = a % 3
    val br = b / 3
    val bc = b % 3
    val dr = br - ar
    val dc = bc - ac
    return if (dr % 2 == 0 && dc % 2 == 0 && (dr != 0 || dc != 0)) {
        (ar + dr / 2) * 3 + (ac + dc / 2)
    } else null
}

@Composable
fun PasswordInputBox(
    password: String,
    label: String = "Enter diary password",
    submitLabel: String = "Unlock",
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth().widthIn(max = 360.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text(label) },
            singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (visible) "Hide password" else "Show password",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("password_lock_input"),
        )
        Button(
            onClick = onSubmit,
            enabled = password.length >= 4,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("password_submit_button"),
        ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text(submitLabel)
        }
    }
}

@Composable
fun SecurityQuestionsForm(
    initialQuestions: List<SecurityQuestionPair> = listOf(
        SecurityQuestionPair(SecurityQuestionBank.defaultQuestions[0], ""),
        SecurityQuestionPair(SecurityQuestionBank.defaultQuestions[1], ""),
        SecurityQuestionPair(SecurityQuestionBank.defaultQuestions[2], ""),
    ),
    submitLabel: String = "Save Security Questions",
    onSave: (List<SecurityQuestionPair>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var q1 by remember { mutableStateOf(initialQuestions.getOrNull(0)?.question ?: SecurityQuestionBank.defaultQuestions[0]) }
    var a1 by remember { mutableStateOf("") }
    var q2 by remember { mutableStateOf(initialQuestions.getOrNull(1)?.question ?: SecurityQuestionBank.defaultQuestions[1]) }
    var a2 by remember { mutableStateOf("") }
    var q3 by remember { mutableStateOf(initialQuestions.getOrNull(2)?.question ?: SecurityQuestionBank.defaultQuestions[2]) }
    var a3 by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        QuestionFieldItem(
            index = 1,
            question = q1,
            answer = a1,
            onQuestionChange = { q1 = it },
            onAnswerChange = { a1 = it; errorMsg = null },
        )
        QuestionFieldItem(
            index = 2,
            question = q2,
            answer = a2,
            onQuestionChange = { q2 = it },
            onAnswerChange = { a2 = it; errorMsg = null },
        )
        QuestionFieldItem(
            index = 3,
            question = q3,
            answer = a3,
            onQuestionChange = { q3 = it },
            onAnswerChange = { a3 = it; errorMsg = null },
        )

        errorMsg?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Button(
            onClick = {
                val trimmedQs = listOf(q1.trim(), q2.trim(), q3.trim())
                val trimmedAs = listOf(a1.trim(), a2.trim(), a3.trim())
                when {
                    trimmedQs.any { it.isEmpty() } -> errorMsg = "Please enter all 3 security questions."
                    trimmedQs.distinctBy { it.lowercase() }.size < 3 -> errorMsg = "Please choose 3 different security questions."
                    trimmedAs.any { it.isEmpty() } -> errorMsg = "Please answer all 3 security questions."
                    else -> onSave(
                        listOf(
                            SecurityQuestionPair(trimmedQs[0], trimmedAs[0]),
                            SecurityQuestionPair(trimmedQs[1], trimmedAs[1]),
                            SecurityQuestionPair(trimmedQs[2], trimmedAs[2]),
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_security_questions_button"),
        ) {
            Text(submitLabel)
        }
    }
}

@Composable
private fun QuestionFieldItem(
    index: Int,
    question: String,
    answer: String,
    onQuestionChange: (String) -> Unit,
    onAnswerChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Security Question $index",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Box {
                    TextButton(onClick = { expanded = true }) {
                        Text("Pick preset")
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose preset question")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        SecurityQuestionBank.defaultQuestions.forEach { preset ->
                            DropdownMenuItem(
                                text = { Text(preset) },
                                onClick = {
                                    onQuestionChange(preset)
                                    expanded = false
                                },
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = question,
                onValueChange = onQuestionChange,
                label = { Text("Question $index") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("security_question_$index"),
            )

            OutlinedTextField(
                value = answer,
                onValueChange = onAnswerChange,
                label = { Text("Your answer") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("security_answer_$index"),
            )
        }
    }
}
