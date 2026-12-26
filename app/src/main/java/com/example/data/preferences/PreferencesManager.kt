package com.example.data.preferences

import android.content.Context
import android.content.pm.ActivityInfo
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ifr_deck_prefs")

enum class RotationMode(val label: String, val orientationConst: Int) {
    AUTO("Auto", ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR),
    PORTRAIT("Portrait", ActivityInfo.SCREEN_ORIENTATION_PORTRAIT),
    LANDSCAPE("Landscape", ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE),
    ;

    fun next(): RotationMode = when (this) {
        AUTO -> LANDSCAPE
        LANDSCAPE -> PORTRAIT
        PORTRAIT -> AUTO
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val rotationMode: RotationMode = RotationMode.AUTO,
    val strictOfflineMode: Boolean = true,
    val immediateFeedbackDefault: Boolean = true,
    val timedExamDefault: Boolean = true,
    val defaultExamLength: Int = 20,
    val dailyGoalQuestions: Int = 20,
    val checkedAcsIds: Set<String> = emptySet(),
    val disclaimerAccepted: Boolean = false,
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ROTATION_MODE = stringPreferencesKey("rotation_mode")
        val STRICT_OFFLINE = booleanPreferencesKey("strict_offline_mode")
        val IMMEDIATE_FEEDBACK = booleanPreferencesKey("immediate_feedback_default")
        val TIMED_EXAM = booleanPreferencesKey("timed_exam_default")
        val DEFAULT_EXAM_LENGTH = intPreferencesKey("default_exam_length")
        val DAILY_GOAL_QUESTIONS = intPreferencesKey("daily_goal_questions")
        val CHECKED_ACS_IDS = stringSetPreferencesKey("checked_acs_ids")
        val DISCLAIMER_ACCEPTED = booleanPreferencesKey("disclaimer_accepted")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        val themeMode = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.DARK
        val rotStr = prefs[Keys.ROTATION_MODE] ?: RotationMode.AUTO.name
        val rotationMode = RotationMode.entries.firstOrNull { it.name == rotStr } ?: RotationMode.AUTO
        UserPreferences(
            themeMode = themeMode,
            rotationMode = rotationMode,
            strictOfflineMode = prefs[Keys.STRICT_OFFLINE] ?: true,
            immediateFeedbackDefault = prefs[Keys.IMMEDIATE_FEEDBACK] ?: true,
            timedExamDefault = prefs[Keys.TIMED_EXAM] ?: true,
            defaultExamLength = prefs[Keys.DEFAULT_EXAM_LENGTH] ?: 20,
            dailyGoalQuestions = prefs[Keys.DAILY_GOAL_QUESTIONS] ?: 20,
            checkedAcsIds = prefs[Keys.CHECKED_ACS_IDS] ?: emptySet(),
            disclaimerAccepted = prefs[Keys.DISCLAIMER_ACCEPTED] ?: false,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setRotationMode(mode: RotationMode) {
        context.dataStore.edit { it[Keys.ROTATION_MODE] = mode.name }
    }

    suspend fun setStrictOfflineMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.STRICT_OFFLINE] = enabled }
    }

    suspend fun setImmediateFeedbackDefault(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IMMEDIATE_FEEDBACK] = enabled }
    }

    suspend fun setTimedExamDefault(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TIMED_EXAM] = enabled }
    }

    suspend fun setDefaultExamLength(length: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_EXAM_LENGTH] = length }
    }

    suspend fun setDailyGoalQuestions(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_QUESTIONS] = goal }
    }

    suspend fun toggleAcsItem(itemId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.CHECKED_ACS_IDS] ?: emptySet()).toMutableSet()
            if (!current.add(itemId)) {
                current.remove(itemId)
            }
            prefs[Keys.CHECKED_ACS_IDS] = current
        }
    }

    suspend fun resetAcsChecklist() {
        context.dataStore.edit { it[Keys.CHECKED_ACS_IDS] = emptySet() }
    }

    suspend fun setDisclaimerAccepted(accepted: Boolean) {
        context.dataStore.edit { it[Keys.DISCLAIMER_ACCEPTED] = accepted }
    }

    suspend fun restorePreferences(userPrefs: UserPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = userPrefs.themeMode.name
            prefs[Keys.ROTATION_MODE] = userPrefs.rotationMode.name
            prefs[Keys.STRICT_OFFLINE] = userPrefs.strictOfflineMode
            prefs[Keys.IMMEDIATE_FEEDBACK] = userPrefs.immediateFeedbackDefault
            prefs[Keys.TIMED_EXAM] = userPrefs.timedExamDefault
            prefs[Keys.DEFAULT_EXAM_LENGTH] = userPrefs.defaultExamLength
            prefs[Keys.DAILY_GOAL_QUESTIONS] = userPrefs.dailyGoalQuestions
            prefs[Keys.CHECKED_ACS_IDS] = userPrefs.checkedAcsIds
            if (userPrefs.disclaimerAccepted) {
                prefs[Keys.DISCLAIMER_ACCEPTED] = true
            }
        }
    }
}
