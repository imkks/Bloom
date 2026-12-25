package com.maasaathi.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "profile")

/**
 * Bloom profile. English-first and international by default:
 * language "en" unless the user explicitly chose Hindi ("hi"); further
 * languages are listed as coming soon in the content model and are not
 * stored as an active language until translated. Units, country and the
 * local emergency number are user-set (never assumed from location).
 * All pre-V2 DataStore keys are kept unchanged for backward compatibility;
 * new preferences use new keys with sensible defaults.
 */
data class Profile(
    val onboarded: Boolean = false,
    val language: String = "en", // en (default) | hi; more languages coming soon
    val name: String = "",
    val dueDateEpochDay: Long? = null,
    val dateMethod: String = "", // lmp | due | estimate
    val bloodGroup: String = "",
    val facilityName: String = "", // clinic / hospital / birth centre name
    val discreetNotifications: Boolean = true,
    val remindersEnabled: Boolean = true,
    val textScale: Float = 1.0f,
    /** Optional local clinic day note, e.g. "Tuesday clinic" (free text). */
    val localHealthDay: String = "",
    val weightUnit: String = "kg", // kg | lb
    val lengthUnit: String = "cm", // cm | in
    val country: String = "",
    val emergencyNumber: String = "",
    val reducedMotion: Boolean = false
) {
    val dueDate: LocalDate? get() = dueDateEpochDay?.let { LocalDate.ofEpochDay(it) }
    val hindi: Boolean get() = language == "hi"
}

class ProfileStore(private val context: Context) {
    private object Keys {
        val onboarded = booleanPreferencesKey("onboarded")
        val language = stringPreferencesKey("language")
        val name = stringPreferencesKey("name")
        val dueDate = longPreferencesKey("due_date_epoch_day")
        val dateMethod = stringPreferencesKey("date_method")
        val bloodGroup = stringPreferencesKey("blood_group")
        val facility = stringPreferencesKey("facility_name")
        val discreet = booleanPreferencesKey("discreet_notifications")
        val reminders = booleanPreferencesKey("reminders_enabled")
        val textScale = floatPreferencesKey("text_scale")
        val localDay = stringPreferencesKey("local_health_day")
        val weightUnit = stringPreferencesKey("weight_unit")
        val lengthUnit = stringPreferencesKey("length_unit")
        val country = stringPreferencesKey("country")
        val emergencyNumber = stringPreferencesKey("emergency_number")
        val reducedMotion = booleanPreferencesKey("reduced_motion")
    }

    val profile: Flow<Profile> = context.dataStore.data.map { p ->
        Profile(
            onboarded = p[Keys.onboarded] ?: false,
            // English-first default; only a stored explicit choice changes it.
            language = p[Keys.language] ?: "en",
            name = p[Keys.name] ?: "",
            dueDateEpochDay = p[Keys.dueDate],
            dateMethod = p[Keys.dateMethod] ?: "",
            bloodGroup = p[Keys.bloodGroup] ?: "",
            facilityName = p[Keys.facility] ?: "",
            discreetNotifications = p[Keys.discreet] ?: true,
            remindersEnabled = p[Keys.reminders] ?: true,
            textScale = p[Keys.textScale] ?: 1.0f,
            localHealthDay = p[Keys.localDay] ?: "",
            weightUnit = if (p[Keys.weightUnit] == "lb") "lb" else "kg",
            lengthUnit = if (p[Keys.lengthUnit] == "in") "in" else "cm",
            country = p[Keys.country] ?: "",
            emergencyNumber = p[Keys.emergencyNumber] ?: "",
            reducedMotion = p[Keys.reducedMotion] ?: false
        )
    }

    suspend fun update(transform: (Profile) -> Profile, current: Profile) {
        val next = transform(current)
        context.dataStore.edit { p ->
            p[Keys.onboarded] = next.onboarded
            p[Keys.language] = next.language
            p[Keys.name] = next.name
            if (next.dueDateEpochDay != null) p[Keys.dueDate] = next.dueDateEpochDay
            else p.remove(Keys.dueDate)
            p[Keys.dateMethod] = next.dateMethod
            p[Keys.bloodGroup] = next.bloodGroup
            p[Keys.facility] = next.facilityName
            p[Keys.discreet] = next.discreetNotifications
            p[Keys.reminders] = next.remindersEnabled
            p[Keys.textScale] = next.textScale
            p[Keys.localDay] = next.localHealthDay
            p[Keys.weightUnit] = next.weightUnit
            p[Keys.lengthUnit] = next.lengthUnit
            p[Keys.country] = next.country
            p[Keys.emergencyNumber] = next.emergencyNumber
            p[Keys.reducedMotion] = next.reducedMotion
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
