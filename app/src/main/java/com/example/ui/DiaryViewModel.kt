package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CustomEmojiEntity
import com.example.data.local.DiaryDatabase
import com.example.data.local.DiaryEntryEntity
import com.example.data.local.DiaryRepository
import com.example.data.local.LockType
import com.example.data.local.LockVaultPreferences
import com.example.data.local.SecurityQuestionPair
import com.example.data.local.VaultConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DiaryRepository(
        dao = DiaryDatabase.getInstance(application).diaryDao(),
        vault = LockVaultPreferences(application),
    )

    val vaultConfig: StateFlow<VaultConfig> = repository.vaultConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VaultConfig())

    val journalEntries: StateFlow<List<DiaryEntryEntity>> = repository.journalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<DiaryEntryEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customEmojis: StateFlow<List<CustomEmojiEntity>> = repository.customEmojis
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _isRecovering = MutableStateFlow(false)
    val isRecovering: StateFlow<Boolean> = _isRecovering.asStateFlow()

    private val _needsResetAfterRecovery = MutableStateFlow(false)
    val needsResetAfterRecovery: StateFlow<Boolean> = _needsResetAfterRecovery.asStateFlow()

    fun completeInitialSetup(
        lockType: LockType,
        secret: String,
        questions: List<SecurityQuestionPair>,
    ) {
        viewModelScope.launch {
            repository.setupLock(lockType, secret, questions)
            _isUnlocked.value = true
            _isRecovering.value = false
            _needsResetAfterRecovery.value = false
        }
    }

    suspend fun tryUnlock(secret: String): Boolean {
        val ok = repository.verifySecret(secret)
        if (ok) {
            _isUnlocked.value = true
            _isRecovering.value = false
        }
        return ok
    }

    fun lockNow() {
        if (vaultConfig.value.isLockEnabled) {
            _isUnlocked.value = false
            _isRecovering.value = false
            _needsResetAfterRecovery.value = false
        }
    }

    fun onAppBackgrounded() {
        val cfg = vaultConfig.value
        if (cfg.isSetupComplete && cfg.isLockEnabled && cfg.autoLockOnPause) {
            _isUnlocked.value = false
        }
    }

    fun openRecovery() {
        _isRecovering.value = true
    }

    fun closeRecovery() {
        _isRecovering.value = false
        _needsResetAfterRecovery.value = false
    }

    suspend fun verifySecurityAnswers(a1: String, a2: String, a3: String): List<Boolean> {
        val results = repository.verifySecurityAnswers(a1, a2, a3)
        if (results.all { it }) {
            _needsResetAfterRecovery.value = true
        }
        return results
    }

    fun finishRecoveryReset(lockType: LockType, newSecret: String) {
        viewModelScope.launch {
            repository.updateLockCredential(lockType, newSecret)
            _needsResetAfterRecovery.value = false
            _isRecovering.value = false
            _isUnlocked.value = true
        }
    }

    fun updateLockCredential(lockType: LockType, newSecret: String) {
        viewModelScope.launch {
            repository.updateLockCredential(lockType, newSecret)
        }
    }

    fun updateSecurityQuestions(questions: List<SecurityQuestionPair>) {
        viewModelScope.launch {
            repository.updateSecurityQuestions(questions)
        }
    }

    fun setLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setLockEnabled(enabled)
            if (!enabled) {
                _isUnlocked.value = true
            }
        }
    }

    fun setActiveWallpaper(id: Int) {
        viewModelScope.launch { repository.setActiveWallpaper(id) }
    }

    fun setApplyWallpaperToLock(apply: Boolean) {
        viewModelScope.launch { repository.setApplyWallpaperToLock(apply) }
    }

    fun setAutoLockOnPause(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoLockOnPause(enabled) }
    }

    suspend fun getEntryById(id: Long): DiaryEntryEntity? = repository.getEntry(id)

    fun saveJournalEntry(
        id: Long,
        title: String,
        content: String,
        moodToken: String,
        wallpaperId: Int,
        isPinned: Boolean,
    ) {
        viewModelScope.launch {
            val existing = if (id > 0L) repository.getEntry(id) else null
            val entry = if (existing != null) {
                existing.copy(
                    title = title,
                    content = content,
                    moodToken = moodToken,
                    wallpaperId = wallpaperId,
                    isPinned = isPinned,
                    updatedAt = System.currentTimeMillis(),
                )
            } else {
                DiaryEntryEntity(
                    title = title,
                    content = content,
                    moodToken = moodToken,
                    wallpaperId = wallpaperId,
                    isChatMessage = false,
                    isPinned = isPinned,
                )
            }
            repository.saveEntry(entry)
        }
    }

    fun sendChatMessage(content: String, moodToken: String, wallpaperId: Int) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.saveEntry(
                DiaryEntryEntity(
                    title = "",
                    content = content.trim(),
                    moodToken = moodToken,
                    wallpaperId = wallpaperId,
                    isChatMessage = true,
                )
            )
        }
    }

    fun togglePin(entry: DiaryEntryEntity) {
        viewModelScope.launch { repository.togglePin(entry) }
    }

    fun toggleReaction(entry: DiaryEntryEntity, token: String) {
        viewModelScope.launch { repository.addReaction(entry, token) }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch { repository.deleteEntry(id) }
    }

    fun saveCustomEmoji(
        name: String,
        baseShape: String,
        expression: String,
        accessory: String,
        palette: String,
    ) {
        viewModelScope.launch {
            repository.saveCustomEmoji(
                CustomEmojiEntity(
                    name = name.ifBlank { "My Emoji" },
                    baseShape = baseShape,
                    expression = expression,
                    accessory = accessory,
                    palette = palette,
                )
            )
        }
    }

    fun deleteCustomEmoji(id: Long) {
        viewModelScope.launch { repository.deleteCustomEmoji(id) }
    }
}
