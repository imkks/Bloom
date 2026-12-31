package com.maasaathi.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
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
    val reducedMotion: Boolean = false,
    /** system | light | dark — plum-night follows the system by default. */
    val themeMode: String = "system",
    /** Lane D: epoch ms when privacy/terms + medical disclaimer were
     *  accepted in onboarding; 0 = not yet accepted. */
    val consentAcceptedEpochMs: Long = 0,
    /** Lane D: browsing in demo mode with a sample week (clearly
     *  labelled in UI); exiting demo returns to real onboarding. */
    val demoMode: Boolean = false,
    // Lane C: birth / body / kegel profile carried by .apt transfer and
    // backup v4. All optional; absent means "not recorded", never assumed.
    /** Baby birth moment (epoch ms); non-null means tracking has ended. */
    val babyBirthdayEpochMs: Long? = null,
    /** BOY | GIRL | "" (only ever set from explicit user/imported data). */
    val babyGender: String = "",
    val babyWeightKg: Double? = null,
    val babyHeightM: Double? = null,
    val momPreWeightKg: Double? = null,
    val momHeightM: Double? = null,
    val kegelLevel: Int = 1,
    val kegelDay: Int = 1,
    /** Weekly-anniversary notification opt-in (master switch is reminders). */
    val anniversaryEnabled: Boolean = true,
    /** Last day an anniversary notification was shown (epoch day). */
    val lastAnniversaryEpochDay: Long? = null,
    /** First day Bloom ran on this install (epoch day), for the
     *  anniversary "not on the reference/first day" guard. */
    val firstSeenEpochDay: Long? = null,
    // --- Lifecycle (Lane B) ---
    /** active | postpartum | paused — see data/LifecycleData.kt. */
    val lifecycle: String = "active",
    val babyName: String = "",
    /** Why tracking is paused: "" | loss | other. Kept private on-device,
     *  only used to choose gentle copy when she returns. */
    val pausedReason: String = "",
    val pausedEpochDay: Long? = null,
    // --- Parity v3 preferences ---
    /** Cycle length in days for LMP due-date adjustment (21..35, default 28). */
    val cycleLengthDays: Int = 28,
    /** Size guide comparison lens: fruit | sweet | animal. */
    val sizeGuideLens: String = "fruit",
    /** User-chosen skin-tone variant for hero/studio placeholders (0..2). */
    val heroSkinTone: Int = 0,
    /** Optional on-device PIN privacy lock (never exported in plain JSON). */
    val appLockEnabled: Boolean = false,
    val appLockPinHash: String = ""
) {
    val dueDate: LocalDate? get() = dueDateEpochDay?.let { LocalDate.ofEpochDay(it) }
    /** Derived views of the canonical transfer fields (lane B/C unified). */
    val babyBirthEpochDay: Long?
        get() = babyBirthdayEpochMs?.let { java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay() }
    val babyHeightCm: Double? get() = babyHeightM?.times(100.0)
    /** Lane A weight-intelligence views of the canonical transfer fields. */
    val prePregnancyWeightKg: Double? get() = momPreWeightKg
    val heightCm: Double? get() = momHeightM?.times(100.0)
    val babyBirthDate: LocalDate? get() = babyBirthEpochDay?.let { LocalDate.ofEpochDay(it) }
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
        val themeMode = stringPreferencesKey("theme_mode")
        val consentAccepted = longPreferencesKey("consent_accepted_epoch_ms")
        val demoMode = booleanPreferencesKey("demo_mode")
        val babyBirthday = longPreferencesKey("baby_birthday_epoch_ms")
        val babyGender = stringPreferencesKey("baby_gender")
        val babyWeightKg = doublePreferencesKey("baby_weight_kg")
        val babyHeightM = doublePreferencesKey("baby_height_m")
        val momPreWeightKg = doublePreferencesKey("mom_pre_weight_kg")
        val momHeightM = doublePreferencesKey("mom_height_m")
        val kegelLevel = intPreferencesKey("kegel_level")
        val kegelDay = intPreferencesKey("kegel_day")
        val anniversary = booleanPreferencesKey("anniversary_enabled")
        val lastAnniversary = longPreferencesKey("last_anniversary_epoch_day")
        val firstSeen = longPreferencesKey("first_seen_epoch_day")
        val lifecycle = stringPreferencesKey("lifecycle")
        val babyName = stringPreferencesKey("baby_name")
        val pausedReason = stringPreferencesKey("paused_reason")
        val pausedDay = longPreferencesKey("paused_epoch_day")
        val cycleLengthDays = intPreferencesKey("cycle_length_days")
        val sizeGuideLens = stringPreferencesKey("size_guide_lens")
        val heroSkinTone = intPreferencesKey("hero_skin_tone")
        val appLockEnabled = booleanPreferencesKey("app_lock_enabled")
        val appLockPinHash = stringPreferencesKey("app_lock_pin_hash")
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
            reducedMotion = p[Keys.reducedMotion] ?: false,
            themeMode = when (p[Keys.themeMode]) {
                "light", "dark" -> p[Keys.themeMode]!!
                else -> "system"
            },
            consentAcceptedEpochMs = p[Keys.consentAccepted] ?: 0,
            demoMode = p[Keys.demoMode] ?: false,
            babyBirthdayEpochMs = p[Keys.babyBirthday],
            babyGender = p[Keys.babyGender] ?: "",
            babyWeightKg = p[Keys.babyWeightKg],
            babyHeightM = p[Keys.babyHeightM],
            momPreWeightKg = p[Keys.momPreWeightKg],
            momHeightM = p[Keys.momHeightM],
            kegelLevel = (p[Keys.kegelLevel] ?: 1).coerceIn(1, 20),
            kegelDay = (p[Keys.kegelDay] ?: 1).coerceIn(1, 12),
            anniversaryEnabled = p[Keys.anniversary] ?: true,
            lastAnniversaryEpochDay = p[Keys.lastAnniversary],
            firstSeenEpochDay = p[Keys.firstSeen],
            lifecycle = p[Keys.lifecycle] ?: "active",
            babyName = p[Keys.babyName] ?: "",
            pausedReason = p[Keys.pausedReason] ?: "",
            pausedEpochDay = p[Keys.pausedDay],
            cycleLengthDays = (p[Keys.cycleLengthDays] ?: 28).coerceIn(21, 35),
            sizeGuideLens = when (p[Keys.sizeGuideLens]) {
                "sweet", "animal" -> p[Keys.sizeGuideLens]!!
                else -> "fruit"
            },
            heroSkinTone = (p[Keys.heroSkinTone] ?: 0).coerceIn(0, 2),
            appLockEnabled = p[Keys.appLockEnabled] ?: false,
            appLockPinHash = p[Keys.appLockPinHash] ?: ""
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
            p[Keys.themeMode] = next.themeMode
            p[Keys.consentAccepted] = next.consentAcceptedEpochMs
            p[Keys.demoMode] = next.demoMode
            if (next.babyBirthdayEpochMs != null) p[Keys.babyBirthday] = next.babyBirthdayEpochMs
            else p.remove(Keys.babyBirthday)
            p[Keys.babyGender] = next.babyGender
            if (next.babyWeightKg != null) p[Keys.babyWeightKg] = next.babyWeightKg
            else p.remove(Keys.babyWeightKg)
            if (next.babyHeightM != null) p[Keys.babyHeightM] = next.babyHeightM
            else p.remove(Keys.babyHeightM)
            if (next.momPreWeightKg != null) p[Keys.momPreWeightKg] = next.momPreWeightKg
            else p.remove(Keys.momPreWeightKg)
            if (next.momHeightM != null) p[Keys.momHeightM] = next.momHeightM
            else p.remove(Keys.momHeightM)
            p[Keys.kegelLevel] = next.kegelLevel.coerceIn(1, 20)
            p[Keys.kegelDay] = next.kegelDay.coerceIn(1, 12)
            p[Keys.anniversary] = next.anniversaryEnabled
            if (next.lastAnniversaryEpochDay != null) p[Keys.lastAnniversary] = next.lastAnniversaryEpochDay
            else p.remove(Keys.lastAnniversary)
            if (next.firstSeenEpochDay != null) p[Keys.firstSeen] = next.firstSeenEpochDay
            else p.remove(Keys.firstSeen)
            p[Keys.lifecycle] = next.lifecycle
            p[Keys.babyName] = next.babyName
            p[Keys.pausedReason] = next.pausedReason
            if (next.pausedEpochDay != null) p[Keys.pausedDay] = next.pausedEpochDay
            else p.remove(Keys.pausedDay)
            p[Keys.cycleLengthDays] = next.cycleLengthDays.coerceIn(21, 35)
            p[Keys.sizeGuideLens] = when (next.sizeGuideLens) {
                "sweet", "animal" -> next.sizeGuideLens
                else -> "fruit"
            }
            p[Keys.heroSkinTone] = next.heroSkinTone.coerceIn(0, 2)
            p[Keys.appLockEnabled] = next.appLockEnabled
            p[Keys.appLockPinHash] = next.appLockPinHash
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
