package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AutomationMode
import com.example.model.ContentLanguage
import com.example.model.VideoAspect
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.studioDataStore by preferencesDataStore(name = "sawan_settings")

const val FREE_DAILY_AI_CREDITS = 500

object AiCreditCosts {
    const val SCRIPT_WRITER = 5
    const val VIDEO_CREATOR = 8
    const val THUMBNAIL_DESIGNER = 4
    const val VIDEO_EDITOR = 4
    const val SOCIAL_MEDIA = 5
    const val VOICE_CAPTIONS = 4
    const val FULL_WORKFLOW =
        SCRIPT_WRITER + VIDEO_CREATOR + THUMBNAIL_DESIGNER + VIDEO_EDITOR + SOCIAL_MEDIA + VOICE_CAPTIONS
}

data class StudioSettings(
    val creatorName: String = "Sawan Editor",
    val defaultLanguage: ContentLanguage = ContentLanguage.HINDI,
    val defaultAspect: VideoAspect = VideoAspect.PORTRAIT_9_16,
    val automationMode: AutomationMode = AutomationMode.MANUAL_APPROVAL,
    val creditsUsedToday: Int = 0,
    val dailyCreditLimit: Int = FREE_DAILY_AI_CREDITS,
    val lastCreditResetDay: String = "",
    val localExportsCount: Int = 0,
    val signedInEmail: String = "",
    val signedInDisplayName: String = ""
) {
    val creditsRemaining: Int get() = (dailyCreditLimit - creditsUsedToday).coerceAtLeast(0)
    val isSignedIn: Boolean get() = signedInEmail.isNotBlank()
}

class SettingsRepository(private val context: Context) {
    private object Keys {
        val CREATOR_NAME = stringPreferencesKey("creator_name")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val DEFAULT_ASPECT = stringPreferencesKey("default_aspect")
        val AUTOMATION_MODE = stringPreferencesKey("automation_mode")
        val CREDITS_USED_TODAY = intPreferencesKey("credits_used_today")
        val LAST_CREDIT_RESET_DAY = stringPreferencesKey("last_credit_reset_day")
        val LOCAL_EXPORTS_COUNT = intPreferencesKey("local_exports_count")
        val SIGNED_IN_EMAIL = stringPreferencesKey("signed_in_email")
        val SIGNED_IN_NAME = stringPreferencesKey("signed_in_name")
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val settings: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        val today = todayKey()
        val storedDay = prefs[Keys.LAST_CREDIT_RESET_DAY] ?: today
        val used = if (storedDay == today) prefs[Keys.CREDITS_USED_TODAY] ?: 0 else 0
        StudioSettings(
            creatorName = prefs[Keys.CREATOR_NAME] ?: "Sawan Editor",
            defaultLanguage = ContentLanguage.entries.firstOrNull {
                it.name == prefs[Keys.DEFAULT_LANGUAGE]
            } ?: ContentLanguage.HINDI,
            defaultAspect = VideoAspect.entries.firstOrNull {
                it.name == prefs[Keys.DEFAULT_ASPECT]
            } ?: VideoAspect.PORTRAIT_9_16,
            automationMode = AutomationMode.entries.firstOrNull {
                it.name == prefs[Keys.AUTOMATION_MODE]
            } ?: AutomationMode.MANUAL_APPROVAL,
            creditsUsedToday = used,
            dailyCreditLimit = FREE_DAILY_AI_CREDITS,
            lastCreditResetDay = today,
            localExportsCount = prefs[Keys.LOCAL_EXPORTS_COUNT] ?: 0,
            signedInEmail = prefs[Keys.SIGNED_IN_EMAIL] ?: "",
            signedInDisplayName = prefs[Keys.SIGNED_IN_NAME] ?: ""
        )
    }

    suspend fun updateCreatorName(name: String) {
        context.studioDataStore.edit { it[Keys.CREATOR_NAME] = name.trim().ifBlank { "Sawan Editor" } }
    }

    suspend fun updateDefaultLanguage(language: ContentLanguage) {
        context.studioDataStore.edit { it[Keys.DEFAULT_LANGUAGE] = language.name }
    }

    suspend fun updateDefaultAspect(aspect: VideoAspect) {
        context.studioDataStore.edit { it[Keys.DEFAULT_ASPECT] = aspect.name }
    }

    suspend fun updateAutomationMode(mode: AutomationMode) {
        context.studioDataStore.edit { it[Keys.AUTOMATION_MODE] = mode.name }
    }

    /**
     * Atomically checks and deducts daily free AI credits. Automatically resets to 500
     * when a new calendar day begins. Returns true if deducted, false if insufficient.
     */
    suspend fun consumeCredits(amount: Int): Boolean {
        val safeCost = amount.coerceAtLeast(0)
        var allowed = false
        context.studioDataStore.edit { prefs ->
            val today = todayKey()
            val storedDay = prefs[Keys.LAST_CREDIT_RESET_DAY] ?: ""
            val currentUsed = if (storedDay == today) prefs[Keys.CREDITS_USED_TODAY] ?: 0 else 0
            if (currentUsed + safeCost <= FREE_DAILY_AI_CREDITS) {
                prefs[Keys.LAST_CREDIT_RESET_DAY] = today
                prefs[Keys.CREDITS_USED_TODAY] = currentUsed + safeCost
                allowed = true
            } else {
                prefs[Keys.LAST_CREDIT_RESET_DAY] = today
                prefs[Keys.CREDITS_USED_TODAY] = currentUsed
                allowed = false
            }
        }
        return allowed
    }

    suspend fun incrementLocalExports() {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.LOCAL_EXPORTS_COUNT] = (prefs[Keys.LOCAL_EXPORTS_COUNT] ?: 0) + 1
        }
    }

    suspend fun resetUsageCounters() {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.LAST_CREDIT_RESET_DAY] = todayKey()
            prefs[Keys.CREDITS_USED_TODAY] = 0
            prefs[Keys.LOCAL_EXPORTS_COUNT] = 0
        }
    }

    suspend fun setSignedInAccount(email: String, displayName: String) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SIGNED_IN_EMAIL] = email
            prefs[Keys.SIGNED_IN_NAME] = displayName
            prefs[Keys.CREATOR_NAME] = displayName.ifBlank { prefs[Keys.CREATOR_NAME] ?: "Sawan Editor" }
        }
    }

    suspend fun clearSignedInAccount() {
        context.studioDataStore.edit { prefs ->
            prefs.remove(Keys.SIGNED_IN_EMAIL)
            prefs.remove(Keys.SIGNED_IN_NAME)
        }
    }
}
