package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomEmojiEntity
import com.example.ui.emojis.EmojiAccessory
import com.example.ui.emojis.EmojiBaseShape
import com.example.ui.emojis.EmojiExpression
import com.example.ui.emojis.EmojiPalette
import com.example.ui.emojis.UncreatedEmoji
import com.example.ui.emojis.UncreatedEmojiCatalog
import com.example.ui.emojis.UncreatedEmojiView
import com.example.ui.emojis.toUncreatedEmoji

@Composable
fun EmojiForgeScreen(
    customEmojis: List<CustomEmojiEntity>,
    onSaveEmoji: (name: String, shape: String, expression: String, accessory: String, palette: String) -> Unit,
    onDeleteEmoji: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var shape by remember { mutableStateOf(EmojiBaseShape.STAR) }
    var expression by remember { mutableStateOf(EmojiExpression.SPARKLE) }
    var accessory by remember { mutableStateOf(EmojiAccessory.ORBIT) }
    var palette by remember { mutableStateOf(EmojiPalette.COSMIC) }
    var name by remember { mutableStateOf("Starlight Dream") }

    val previewEmoji = UncreatedEmoji(
        id = "preview",
        name = name.ifBlank { "New Emoji" },
        shape = shape,
        expression = expression,
        accessory = accessory,
        palette = palette,
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 5.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Uncreated Emoji Forge",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Invent original emojis that don't exist anywhere else and type with them in your diary or chat!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        UncreatedEmojiView(emoji = previewEmoji, size = 96.dp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name your new emoji") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("forge_emoji_name_input"),
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    ForgeSectionTitle("Shape")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EmojiBaseShape.entries) { item ->
                            FilterChip(
                                selected = shape == item,
                                onClick = { shape = item },
                                label = { Text(item.label) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    ForgeSectionTitle("Expression")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EmojiExpression.entries) { item ->
                            FilterChip(
                                selected = expression == item,
                                onClick = { expression = item },
                                label = { Text(item.label) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    ForgeSectionTitle("Accessory")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EmojiAccessory.entries) { item ->
                            FilterChip(
                                selected = accessory == item,
                                onClick = { accessory = item },
                                label = { Text(item.label) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    ForgeSectionTitle("Color Palette")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(EmojiPalette.entries) { item ->
                            val selected = palette == item
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(item.primary)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                        shape = CircleShape,
                                    )
                                    .clickable { palette = item },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                shape = EmojiBaseShape.entries.random()
                                expression = EmojiExpression.entries.random()
                                accessory = EmojiAccessory.entries.random()
                                palette = EmojiPalette.entries.random()
                                name = "${palette.label} ${shape.label}"
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Surprise Me")
                        }
                        Button(
                            onClick = {
                                onSaveEmoji(
                                    name.trim().ifBlank { "My Emoji" },
                                    shape.name,
                                    expression.name,
                                    accessory.name,
                                    palette.name,
                                )
                            },
                            modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_forged_emoji_button"),
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Save Emoji")
                        }
                    }
                }
            }
        }

        if (customEmojis.isNotEmpty()) {
            item {
                Text(
                    text = "Your Forged Emojis (${customEmojis.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(customEmojis, key = { it.id }) { entity ->
                val emoji = entity.toUncreatedEmoji()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UncreatedEmojiView(emoji = emoji, size = 44.dp)
                        Spacer(modifier = Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = emoji.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${emoji.shape.label} • ${emoji.accessory.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onDeleteEmoji(entity.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete custom emoji")
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Built-in Uncreated Collection (${UncreatedEmojiCatalog.builtInEmojis.size})",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(UncreatedEmojiCatalog.builtInEmojis, key = { it.id }) { item ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                UncreatedEmojiView(emoji = item, size = 42.dp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = item.name, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForgeSectionTitle(text: String) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
