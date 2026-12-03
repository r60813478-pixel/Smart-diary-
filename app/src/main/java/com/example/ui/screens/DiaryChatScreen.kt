package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material3.DropdownMenu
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DiaryChatScreen(
    messages: List<DiaryEntryEntity>,
    customEmojis: List<CustomEmojiEntity>,
    activeWallpaperId: Int,
    onSendMessage: (content: String, moodToken: String, wallpaperId: Int) -> Unit,
    onToggleReaction: (DiaryEntryEntity, String) -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onOpenEmojiForge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var inputValue by remember { mutableStateOf(TextFieldValue("")) }
    var showEmojiPicker by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        // Chat header
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(20.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "Diary Chat Stream",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Chat with yourself using classic & uncreated emojis",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            UncreatedEmojiView(
                                emoji = UncreatedEmojiCatalog.builtInEmojis.first(),
                                size = 56.dp,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Start a private chat note",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap any uncreated emoji below or type a quick thought and send it to your diary timeline!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    ChatBubbleItem(
                        message = msg,
                        customEmojis = customEmojis,
                        onReact = { token -> onToggleReaction(msg, token) },
                        onDelete = { onDeleteMessage(msg.id) },
                    )
                }
            }
        }

        // Live preview if typing uncreated emojis
        if (inputValue.text.contains("[e:") || inputValue.text.contains("[c:")) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Preview: ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    RichEmojiText(
                        text = inputValue.text,
                        customEmojis = customEmojis,
                        style = MaterialTheme.typography.bodyMedium,
                        emojiSizeSp = 22f,
                    )
                }
            }
        }

        // Chat composer bar
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = { showEmojiPicker = !showEmojiPicker },
                    modifier = Modifier.testTag("chat_emoji_toggle"),
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEmotions,
                        contentDescription = "Toggle emoji drawer",
                        tint = if (showEmojiPicker) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
                OutlinedTextField(
                    value = inputValue,
                    onValueChange = { inputValue = it },
                    placeholder = { Text("Chat a thought + uncreated emojis...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                    ),
                    modifier = Modifier.weight(1f).testTag("chat_message_input"),
                )
                IconButton(
                    onClick = {
                        if (inputValue.text.isNotBlank()) {
                            onSendMessage(
                                inputValue.text,
                                UncreatedEmojiCatalog.builtInEmojis.first().token,
                                activeWallpaperId,
                            )
                            inputValue = TextFieldValue("")
                        }
                    },
                    enabled = inputValue.text.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (inputValue.text.isNotBlank()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        )
                        .testTag("chat_send_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send chat entry",
                        tint = if (inputValue.text.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        AnimatedVisibility(visible = showEmojiPicker) {
            DualEmojiPickerPanel(
                customEmojis = customEmojis,
                onInsertToken = { token ->
                    val text = inputValue.text
                    val sel = inputValue.selection
                    val start = sel.start.coerceIn(0, text.length)
                    val end = sel.end.coerceIn(0, text.length)
                    val insertion = if (start > 0 && text[start - 1] != ' ') " $token " else "$token "
                    val updated = text.substring(0, start) + insertion + text.substring(end)
                    inputValue = TextFieldValue(updated, TextRange(start + insertion.length))
                },
                onOpenForge = onOpenEmojiForge,
            )
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: DiaryEntryEntity,
    customEmojis: List<CustomEmojiEntity>,
    onReact: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val timeFormat = remember { SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()) }
    var showReactMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
    ) {
        Box {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .clickable { showReactMenu = true },
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    RichEmojiText(
                        text = message.content,
                        customEmojis = customEmojis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        emojiSizeSp = 24f,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = timeFormat.format(Date(message.createdAt)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                        )
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete chat message",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.size(16.dp).clickable { onDelete() },
                        )
                    }
                }
            }

            DropdownMenu(
                expanded = showReactMenu,
                onDismissRequest = { showReactMenu = false },
            ) {
                Text(
                    text = "Quick React",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
                LazyRow(
                    modifier = Modifier.widthIn(max = 260.dp).padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(UncreatedEmojiCatalog.builtInEmojis.take(8), key = { it.id }) { emoji ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onReact(emoji.token)
                                    showReactMenu = false
                                }
                                .padding(4.dp),
                        ) {
                            UncreatedEmojiView(emoji = emoji, size = 28.dp)
                        }
                    }
                }
            }
        }

        if (message.reactions.isNotBlank()) {
            val reactionTokens = message.reactions.split(",").filter { it.isNotBlank() }
            if (reactionTokens.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        reactionTokens.forEach { token ->
                            RichEmojiText(
                                text = token,
                                customEmojis = customEmojis,
                                emojiSizeSp = 18f,
                            )
                        }
                    }
                }
            }
        }
    }
}
