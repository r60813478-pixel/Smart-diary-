package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomEmojiEntity
import com.example.data.local.DiaryEntryEntity
import com.example.ui.emojis.DualEmojiPickerPanel
import com.example.ui.emojis.RichEmojiText
import com.example.ui.emojis.UncreatedEmojiCatalog
import com.example.ui.emojis.UncreatedEmojiView
import com.example.ui.emojis.toUncreatedEmoji
import com.example.ui.wallpapers.WallpaperBackground
import com.example.ui.wallpapers.WallpaperCatalog

@Composable
fun DiaryEditorScreen(
    entryId: Long,
    activeWallpaperId: Int,
    customEmojis: List<CustomEmojiEntity>,
    loadEntry: suspend (Long) -> DiaryEntryEntity?,
    onSave: (id: Long, title: String, content: String, moodToken: String, wallpaperId: Int, isPinned: Boolean) -> Unit,
    onOpenEmojiForge: () -> Unit,
    onBack: () -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var bodyValue by remember { mutableStateOf(TextFieldValue("")) }
    var moodToken by remember { mutableStateOf(UncreatedEmojiCatalog.builtInEmojis.first().token) }
    var wallpaperId by remember { mutableIntStateOf(activeWallpaperId) }
    var isPinned by remember { mutableStateOf(false) }
    var showEmojiPanel by remember { mutableStateOf(false) }

    LaunchedEffect(entryId) {
        if (entryId > 0L) {
            loadEntry(entryId)?.let { existing ->
                title = existing.title
                bodyValue = TextFieldValue(existing.content, TextRange(existing.content.length))
                moodToken = existing.moodToken
                wallpaperId = existing.wallpaperId
                isPinned = existing.isPinned
            }
        }
    }

    val wallpaper = WallpaperCatalog.getById(wallpaperId)
    val allMoodEmojis = remember(customEmojis) {
        UncreatedEmojiCatalog.builtInEmojis + customEmojis.map { it.toUncreatedEmoji() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(wallpaper = wallpaper)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.42f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding(),
        ) {
            // Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                tonalElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to diary")
                    }
                    Text(
                        text = if (entryId > 0L) "Edit Diary Entry" else "New Diary Entry",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin entry",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { showEmojiPanel = !showEmojiPanel }) {
                        Icon(
                            imageVector = Icons.Default.EmojiEmotions,
                            contentDescription = "Toggle emoji keyboard",
                            tint = if (showEmojiPanel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Button(
                        onClick = {
                            onSave(
                                entryId,
                                title.trim().ifBlank { "My Thoughts" },
                                bodyValue.text,
                                moodToken,
                                wallpaperId,
                                isPinned,
                            )
                            onBack()
                        },
                        enabled = bodyValue.text.isNotBlank() || title.isNotBlank(),
                        modifier = Modifier.padding(end = 6.dp).testTag("save_diary_entry_button"),
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Save")
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Mood Strip (Uncreated Emojis)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Page Mood (Uncreated Emojis)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(allMoodEmojis, key = { it.id }) { emoji ->
                                val tok = if (emoji.id.startsWith("c_")) "[c:${emoji.id.removePrefix("c_")}]" else emoji.token
                                val selected = tok == moodToken
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        )
                                        .clickable { moodToken = tok }
                                        .padding(8.dp),
                                ) {
                                    UncreatedEmojiView(emoji = emoji, size = 32.dp)
                                }
                            }
                        }
                    }
                }

                // Title + Body Surface
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    tonalElevation = 4.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Entry Title") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("diary_title_input"),
                        )

                        OutlinedTextField(
                            value = bodyValue,
                            onValueChange = { bodyValue = it },
                            label = { Text("Write your thoughts & insert uncreated emojis...") },
                            minLines = 6,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("diary_body_input"),
                        )

                        // Live rendered preview whenever uncreated emoji tokens are present
                        if (bodyValue.text.contains("[e:") || bodyValue.text.contains("[c:")) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text(
                                        text = "Live Emoji Render",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    RichEmojiText(
                                        text = bodyValue.text,
                                        customEmojis = customEmojis,
                                        style = MaterialTheme.typography.bodyLarge,
                                        emojiSizeSp = 24f,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showEmojiPanel) {
                DualEmojiPickerPanel(
                    customEmojis = customEmojis,
                    onInsertToken = { token ->
                        val text = bodyValue.text
                        val sel = bodyValue.selection
                        val start = sel.start.coerceIn(0, text.length)
                        val end = sel.end.coerceIn(0, text.length)
                        val insertion = if (start > 0 && text[start - 1] != ' ') " $token " else "$token "
                        val updated = text.substring(0, start) + insertion + text.substring(end)
                        val newCursor = start + insertion.length
                        bodyValue = TextFieldValue(updated, TextRange(newCursor))
                    },
                    onOpenForge = onOpenEmojiForge,
                )
            }
        }
    }
}
