package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CustomEmojiEntity
import com.example.data.local.DiaryEntryEntity
import com.example.ui.emojis.RichEmojiText
import com.example.ui.emojis.UncreatedEmojiCatalog
import com.example.ui.emojis.UncreatedEmojiView
import com.example.ui.emojis.toUncreatedEmoji
import com.example.ui.wallpapers.WallpaperCatalog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DiaryHomeScreen(
    entries: List<DiaryEntryEntity>,
    customEmojis: List<CustomEmojiEntity>,
    activeWallpaperId: Int,
    isLockEnabled: Boolean,
    onCreateEntry: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    onTogglePin: (DiaryEntryEntity) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onLockNow: () -> Unit,
    onOpenWallpapers: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredEntries = remember(entries, searchQuery) {
        if (searchQuery.isBlank()) entries
        else entries.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.content.contains(searchQuery, ignoreCase = true)
        }
    }
    val activeWallpaper = WallpaperCatalog.getById(activeWallpaperId)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                // Header card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    tonalElevation = 4.dp,
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Smart Diary",
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                                Text(
                                    text = "Wallpaper #${activeWallpaper.id}: ${activeWallpaper.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable { onOpenWallpapers() },
                                )
                            }
                            if (isLockEnabled) {
                                IconButton(
                                    onClick = onLockNow,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .testTag("lock_now_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Lock diary now",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search your diary entries...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("diary_search_input"),
                        )
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        tonalElevation = 3.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_diary_sanctuary_1796280956551),
                                contentDescription = "Empty diary illustration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(155.dp)
                                    .clip(RoundedCornerShape(18.dp)),
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (searchQuery.isBlank()) "Your private pages await" else "No matching entries",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (searchQuery.isBlank()) {
                                    "Write a secret entry with our uncreated emojis, chat with yourself in Chat mode, or pick from 100 wallpapers."
                                } else {
                                    "Try another word or clear your search filter."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(filteredEntries, key = { it.id }) { entry ->
                    DiaryEntryCard(
                        entry = entry,
                        customEmojis = customEmojis,
                        onClick = { onOpenEntry(entry.id) },
                        onTogglePin = { onTogglePin(entry) },
                        onDelete = { onDeleteEntry(entry.id) },
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onCreateEntry,
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("New Entry") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("new_diary_entry_fab"),
        )
    }
}

@Composable
private fun DiaryEntryCard(
    entry: DiaryEntryEntity,
    customEmojis: List<CustomEmojiEntity>,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()) }
    val moodEmoji = remember(entry.moodToken, customEmojis) {
        if (entry.moodToken.startsWith("[e:")) {
            val id = entry.moodToken.removePrefix("[e:").removeSuffix("]")
            UncreatedEmojiCatalog.findBuiltIn(id)
        } else if (entry.moodToken.startsWith("[c:")) {
            val id = entry.moodToken.removePrefix("[c:").removeSuffix("]").toLongOrNull()
            customEmojis.firstOrNull { it.id == id }?.toUncreatedEmoji()
        } else {
            UncreatedEmojiCatalog.builtInEmojis.first()
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("diary_entry_card_${entry.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.91f),
        tonalElevation = 4.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (moodEmoji != null) {
                    UncreatedEmojiView(emoji = moodEmoji, size = 34.dp)
                    Spacer(modifier = Modifier.size(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.title.ifBlank { "Untitled Page" },
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = dateFormat.format(Date(entry.updatedAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = if (entry.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (entry.isPinned) "Unpin entry" else "Pin entry",
                        tint = if (entry.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete entry",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            RichEmojiText(
                text = entry.content,
                customEmojis = customEmojis,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                emojiSizeSp = 22f,
            )
        }
    }
}
