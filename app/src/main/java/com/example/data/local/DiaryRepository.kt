package com.example.data.local

import kotlinx.coroutines.flow.Flow

class DiaryRepository(
    private val dao: DiaryDao,
    private val vault: LockVaultPreferences,
) {
    val journalEntries: Flow<List<DiaryEntryEntity>> = dao.observeJournalEntries()
    val chatMessages: Flow<List<DiaryEntryEntity>> = dao.observeChatMessages()
    val customEmojis: Flow<List<CustomEmojiEntity>> = dao.observeCustomEmojis()
    val vaultConfig: Flow<VaultConfig> = vault.vaultConfigFlow

    suspend fun getEntry(id: Long): DiaryEntryEntity? = dao.getEntryById(id)

    suspend fun saveEntry(entry: DiaryEntryEntity): Long {
        return if (entry.id == 0L) {
            dao.insertEntry(entry)
        } else {
            dao.updateEntry(entry.copy(updatedAt = System.currentTimeMillis()))
            entry.id
        }
    }

    suspend fun togglePin(entry: DiaryEntryEntity) {
        dao.updateEntry(entry.copy(isPinned = !entry.isPinned, updatedAt = System.currentTimeMillis()))
    }

    suspend fun addReaction(entry: DiaryEntryEntity, token: String) {
        val current = entry.reactions.split(",").filter { it.isNotBlank() }.toMutableList()
        if (current.contains(token)) {
            current.remove(token)
        } else {
            current.add(token)
        }
        dao.updateEntry(entry.copy(reactions = current.joinToString(",")))
    }

    suspend fun deleteEntry(id: Long) = dao.deleteEntryById(id)

    suspend fun saveCustomEmoji(emoji: CustomEmojiEntity): Long = dao.insertCustomEmoji(emoji)

    suspend fun deleteCustomEmoji(id: Long) = dao.deleteCustomEmojiById(id)

    suspend fun setupLock(
        lockType: LockType,
        secret: String,
        questions: List<SecurityQuestionPair>,
    ) = vault.saveLockAndQuestions(lockType, secret, questions)

    suspend fun updateLockCredential(lockType: LockType, secret: String) =
        vault.updateLockCredential(lockType, secret)

    suspend fun updateSecurityQuestions(questions: List<SecurityQuestionPair>) =
        vault.updateSecurityQuestions(questions)

    suspend fun verifySecret(secret: String): Boolean = vault.verifySecret(secret)

    suspend fun verifySecurityAnswers(a1: String, a2: String, a3: String): List<Boolean> =
        vault.verifySecurityAnswers(a1, a2, a3)

    suspend fun setLockEnabled(enabled: Boolean) = vault.setLockEnabled(enabled)

    suspend fun setActiveWallpaper(id: Int) = vault.setActiveWallpaper(id)

    suspend fun setApplyWallpaperToLock(apply: Boolean) = vault.setApplyWallpaperToLock(apply)

    suspend fun setAutoLockOnPause(enabled: Boolean) = vault.setAutoLockOnPause(enabled)
}
