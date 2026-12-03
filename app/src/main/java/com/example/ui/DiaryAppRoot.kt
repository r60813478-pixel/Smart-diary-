package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.lock.LockGateScreen
import com.example.ui.lock.LockSetupScreen
import com.example.ui.lock.SecurityRecoveryScreen
import com.example.ui.screens.DiaryChatScreen
import com.example.ui.screens.DiaryEditorScreen
import com.example.ui.screens.DiaryHomeScreen
import com.example.ui.screens.EmojiForgeScreen
import com.example.ui.screens.SecurityVaultScreen
import com.example.ui.screens.WallpapersGalleryScreen
import com.example.ui.wallpapers.WallpaperBackground
import com.example.ui.wallpapers.WallpaperCatalog

private const val ROUTE_MAIN = "main_sanctuary"
private const val ROUTE_EDITOR = "diary_editor/{entryId}"

private enum class DiaryTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    DIARY("Diary", Icons.Filled.Book, Icons.Outlined.Book),
    CHAT("Chat", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    WALLPAPERS("Wallpapers", Icons.Filled.Wallpaper, Icons.Outlined.Wallpaper),
    EMOJI_FORGE("Emojis", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    VAULT("Lock", Icons.Filled.Lock, Icons.Outlined.Lock),
}

@Composable
fun DiaryAppRoot(viewModel: DiaryViewModel) {
    val config by viewModel.vaultConfig.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    val isRecovering by viewModel.isRecovering.collectAsStateWithLifecycle()
    val needsResetAfterRecovery by viewModel.needsResetAfterRecovery.collectAsStateWithLifecycle()

    val entries by viewModel.journalEntries.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val customEmojis by viewModel.customEmojis.collectAsStateWithLifecycle()

    when {
        !config.isSetupComplete -> {
            LockSetupScreen(
                onSetupComplete = { type, secret, questions ->
                    viewModel.completeInitialSetup(type, secret, questions)
                },
            )
        }
        isRecovering -> {
            SecurityRecoveryScreen(
                config = config,
                needsReset = needsResetAfterRecovery,
                onVerifyAnswers = { a1, a2, a3 -> viewModel.verifySecurityAnswers(a1, a2, a3) },
                onResetComplete = { newType, newSecret -> viewModel.finishRecoveryReset(newType, newSecret) },
                onBack = { viewModel.closeRecovery() },
            )
        }
        config.isLockEnabled && !isUnlocked -> {
            LockGateScreen(
                config = config,
                onUnlockAttempt = { secret -> viewModel.tryUnlock(secret) },
                onForgotLock = { viewModel.openRecovery() },
            )
        }
        else -> {
            val navController = rememberNavController()
            var selectedTab by rememberSaveable { mutableStateOf(DiaryTab.DIARY) }
            val activeWallpaper = WallpaperCatalog.getById(config.activeWallpaperId)

            NavHost(
                navController = navController,
                startDestination = ROUTE_MAIN,
            ) {
                composable(ROUTE_MAIN) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp

                        Box(modifier = Modifier.fillMaxSize()) {
                            WallpaperBackground(wallpaper = activeWallpaper)

                            Scaffold(
                                containerColor = Color.Transparent,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                bottomBar = {
                                    if (!useRail) {
                                        NavigationBar(
                                            windowInsets = WindowInsets.navigationBars,
                                        ) {
                                            DiaryTab.entries.forEach { tab ->
                                                val selected = tab == selectedTab
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { selectedTab = tab },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = tab.label,
                                                        )
                                                    },
                                                    label = { Text(tab.label) },
                                                )
                                            }
                                        }
                                    }
                                },
                            ) { innerPadding ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                ) {
                                    if (useRail) {
                                        NavigationRail(
                                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                                        ) {
                                            DiaryTab.entries.forEach { tab ->
                                                val selected = tab == selectedTab
                                                NavigationRailItem(
                                                    selected = selected,
                                                    onClick = { selectedTab = tab },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = tab.label,
                                                        )
                                                    },
                                                    label = { Text(tab.label) },
                                                )
                                            }
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                        when (selectedTab) {
                                            DiaryTab.DIARY -> DiaryHomeScreen(
                                                entries = entries,
                                                customEmojis = customEmojis,
                                                activeWallpaperId = config.activeWallpaperId,
                                                isLockEnabled = config.isLockEnabled,
                                                onCreateEntry = { navController.navigate("diary_editor/0") },
                                                onOpenEntry = { id -> navController.navigate("diary_editor/$id") },
                                                onTogglePin = { viewModel.togglePin(it) },
                                                onDeleteEntry = { viewModel.deleteEntry(it) },
                                                onLockNow = { viewModel.lockNow() },
                                                onOpenWallpapers = { selectedTab = DiaryTab.WALLPAPERS },
                                            )
                                            DiaryTab.CHAT -> DiaryChatScreen(
                                                messages = chatMessages,
                                                customEmojis = customEmojis,
                                                activeWallpaperId = config.activeWallpaperId,
                                                onSendMessage = { content, mood, wp ->
                                                    viewModel.sendChatMessage(content, mood, wp)
                                                },
                                                onToggleReaction = { entry, token ->
                                                    viewModel.toggleReaction(entry, token)
                                                },
                                                onDeleteMessage = { viewModel.deleteEntry(it) },
                                                onOpenEmojiForge = { selectedTab = DiaryTab.EMOJI_FORGE },
                                            )
                                            DiaryTab.WALLPAPERS -> WallpapersGalleryScreen(
                                                activeWallpaperId = config.activeWallpaperId,
                                                onSelectWallpaper = { viewModel.setActiveWallpaper(it) },
                                            )
                                            DiaryTab.EMOJI_FORGE -> EmojiForgeScreen(
                                                customEmojis = customEmojis,
                                                onSaveEmoji = { name, shape, expr, acc, pal ->
                                                    viewModel.saveCustomEmoji(name, shape, expr, acc, pal)
                                                },
                                                onDeleteEmoji = { viewModel.deleteCustomEmoji(it) },
                                            )
                                            DiaryTab.VAULT -> SecurityVaultScreen(
                                                config = config,
                                                onVerifyCurrentSecret = { viewModel.tryUnlock(it) },
                                                onUpdateLockCredential = { type, sec ->
                                                    viewModel.updateLockCredential(type, sec)
                                                },
                                                onUpdateSecurityQuestions = { qs ->
                                                    viewModel.updateSecurityQuestions(qs)
                                                },
                                                onSetLockEnabled = { viewModel.setLockEnabled(it) },
                                                onSetApplyWallpaperToLock = { viewModel.setApplyWallpaperToLock(it) },
                                                onSetAutoLockOnPause = { viewModel.setAutoLockOnPause(it) },
                                                onLockNow = { viewModel.lockNow() },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                composable(
                    route = ROUTE_EDITOR,
                    arguments = listOf(navArgument("entryId") { type = NavType.LongType }),
                ) { backStackEntry ->
                    val entryId = backStackEntry.arguments?.getLong("entryId") ?: 0L
                    DiaryEditorScreen(
                        entryId = entryId,
                        activeWallpaperId = config.activeWallpaperId,
                        customEmojis = customEmojis,
                        loadEntry = { id -> viewModel.getEntryById(id) },
                        onSave = { id, title, content, mood, wp, pinned ->
                            viewModel.saveJournalEntry(id, title, content, mood, wp, pinned)
                        },
                        onOpenEmojiForge = {
                            navController.popBackStack()
                            selectedTab = DiaryTab.EMOJI_FORGE
                        },
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
