package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.security.MessageDigest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.diaryDataStore: DataStore<Preferences> by preferencesDataStore(name = "diary_lock_vault")

enum class LockType(val displayName: String, val subtitle: String) {
    PIN("PIN", "4–8 digit numeric keypad"),
    PATTERN("Pattern", "Draw a path across 9 glowing nodes"),
    PASSWORD("Password", "Letters, numbers & symbols"),
}

data class SecurityQuestionPair(
    val question: String,
    val answer: String,
)

data class VaultConfig(
    val isSetupComplete: Boolean = false,
    val isLockEnabled: Boolean = false,
    val lockType: LockType = LockType.PIN,
    val question1: String = "",
    val question2: String = "",
    val question3: String = "",
    val activeWallpaperId: Int = 1,
    val applyWallpaperToLock: Boolean = true,
    val autoLockOnPause: Boolean = false,
)

object SecurityQuestionBank {
    val defaultQuestions: List<String> = listOf(
        "What was the name of your first pet?",
        "What city were you born in?",
        "What is your favorite childhood book or story?",
        "What was the name of your elementary school?",
        "What is your favorite comfort food?",
        "What was the first concert or live show you attended?",
        "What is the middle name of your oldest sibling or best friend?",
        "What street did you grow up on?",
        "What is your dream travel destination?",
        "What was your childhood nickname?",
        "What is the name of a teacher who inspired you?",
        "What was your favorite game as a kid?",
    )
}

class LockVaultPreferences(private val context: Context) {

    private object Keys {
        val IS_SETUP_COMPLETE = booleanPreferencesKey("is_setup_complete")
        val IS_LOCK_ENABLED = booleanPreferencesKey("is_lock_enabled")
        val LOCK_TYPE = stringPreferencesKey("lock_type")
        val SECRET_HASH = stringPreferencesKey("secret_hash")
        val QUESTION_1 = stringPreferencesKey("question_1")
        val ANSWER_1_HASH = stringPreferencesKey("answer_1_hash")
        val QUESTION_2 = stringPreferencesKey("question_2")
        val ANSWER_2_HASH = stringPreferencesKey("answer_2_hash")
        val QUESTION_3 = stringPreferencesKey("question_3")
        val ANSWER_3_HASH = stringPreferencesKey("answer_3_hash")
        val ACTIVE_WALLPAPER_ID = intPreferencesKey("active_wallpaper_id")
        val APPLY_WALLPAPER_TO_LOCK = booleanPreferencesKey("apply_wallpaper_to_lock")
        val AUTO_LOCK_ON_PAUSE = booleanPreferencesKey("auto_lock_on_pause")
    }

    val vaultConfigFlow: Flow<VaultConfig> = context.diaryDataStore.data.map { prefs ->
        val lockTypeName = prefs[Keys.LOCK_TYPE] ?: LockType.PIN.name
        val parsedType = LockType.entries.firstOrNull { it.name == lockTypeName } ?: LockType.PIN
        VaultConfig(
            isSetupComplete = prefs[Keys.IS_SETUP_COMPLETE] ?: false,
            isLockEnabled = prefs[Keys.IS_LOCK_ENABLED] ?: false,
            lockType = parsedType,
            question1 = prefs[Keys.QUESTION_1] ?: "",
            question2 = prefs[Keys.QUESTION_2] ?: "",
            question3 = prefs[Keys.QUESTION_3] ?: "",
            activeWallpaperId = (prefs[Keys.ACTIVE_WALLPAPER_ID] ?: 1).coerceIn(1, 100),
            applyWallpaperToLock = prefs[Keys.APPLY_WALLPAPER_TO_LOCK] ?: true,
            autoLockOnPause = prefs[Keys.AUTO_LOCK_ON_PAUSE] ?: false,
        )
    }

    suspend fun saveLockAndQuestions(
        lockType: LockType,
        rawSecret: String,
        questions: List<SecurityQuestionPair>,
    ) {
        require(questions.size == 3) { "Exactly three security questions are required." }
        context.diaryDataStore.edit { prefs ->
            prefs[Keys.IS_SETUP_COMPLETE] = true
            prefs[Keys.IS_LOCK_ENABLED] = true
            prefs[Keys.LOCK_TYPE] = lockType.name
            prefs[Keys.SECRET_HASH] = hashSecret(rawSecret)
            prefs[Keys.QUESTION_1] = questions[0].question.trim()
            prefs[Keys.ANSWER_1_HASH] = hashAnswer(questions[0].answer)
            prefs[Keys.QUESTION_2] = questions[1].question.trim()
            prefs[Keys.ANSWER_2_HASH] = hashAnswer(questions[1].answer)
            prefs[Keys.QUESTION_3] = questions[2].question.trim()
            prefs[Keys.ANSWER_3_HASH] = hashAnswer(questions[2].answer)
        }
    }

    suspend fun updateLockCredential(lockType: LockType, rawSecret: String) {
        context.diaryDataStore.edit { prefs ->
            prefs[Keys.IS_SETUP_COMPLETE] = true
            prefs[Keys.IS_LOCK_ENABLED] = true
            prefs[Keys.LOCK_TYPE] = lockType.name
            prefs[Keys.SECRET_HASH] = hashSecret(rawSecret)
        }
    }

    suspend fun updateSecurityQuestions(questions: List<SecurityQuestionPair>) {
        require(questions.size == 3) { "Exactly three security questions are required." }
        context.diaryDataStore.edit { prefs ->
            prefs[Keys.QUESTION_1] = questions[0].question.trim()
            prefs[Keys.ANSWER_1_HASH] = hashAnswer(questions[0].answer)
            prefs[Keys.QUESTION_2] = questions[1].question.trim()
            prefs[Keys.ANSWER_2_HASH] = hashAnswer(questions[1].answer)
            prefs[Keys.QUESTION_3] = questions[2].question.trim()
            prefs[Keys.ANSWER_3_HASH] = hashAnswer(questions[2].answer)
        }
    }

    suspend fun verifySecret(rawSecret: String): Boolean {
        val prefs = context.diaryDataStore.data.first()
        val expected = prefs[Keys.SECRET_HASH] ?: return false
        return expected == hashSecret(rawSecret)
    }

    suspend fun verifySecurityAnswers(ans1: String, ans2: String, ans3: String): List<Boolean> {
        val prefs = context.diaryDataStore.data.first()
        val h1 = prefs[Keys.ANSWER_1_HASH] ?: ""
        val h2 = prefs[Keys.ANSWER_2_HASH] ?: ""
        val h3 = prefs[Keys.ANSWER_3_HASH] ?: ""
        return listOf(
            h1.isNotEmpty() && h1 == hashAnswer(ans1),
            h2.isNotEmpty() && h2 == hashAnswer(ans2),
            h3.isNotEmpty() && h3 == hashAnswer(ans3),
        )
    }

    suspend fun setLockEnabled(enabled: Boolean) {
        context.diaryDataStore.edit { prefs ->
            prefs[Keys.IS_LOCK_ENABLED] = enabled
        }
    }

    suspend fun setActiveWallpaper(wallpaperId: Int) {
        context.diaryDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_WALLPAPER_ID] = wallpaperId.coerceIn(1, 100)
        }
    }

    suspend fun setApplyWallpaperToLock(apply: Boolean) {
        context.diaryDataStore.edit { prefs ->
            prefs[Keys.APPLY_WALLPAPER_TO_LOCK] = apply
        }
    }

    suspend fun setAutoLockOnPause(enabled: Boolean) {
        context.diaryDataStore.edit { prefs ->
            prefs[Keys.AUTO_LOCK_ON_PAUSE] = enabled
        }
    }

    private fun hashSecret(raw: String): String = sha256("secret_salt_v1:${raw}")

    private fun hashAnswer(raw: String): String {
        val normalized = raw.trim().lowercase().replace(Regex("\\s+"), " ")
        return sha256("qa_salt_v1:$normalized")
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
