package com.maasaathi.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Pregnancy lifecycle state machine (Lane B): active tracking, birth
 * registration -> postpartum, a gentle pause (including after a loss),
 * resume vs start-new, stop-tracking wipe, and overdue handling.
 *
 * Pure functions over [Profile] so every transition is unit-testable.
 * The UI (feature/Lifecycle.kt) performs the actual data wipes and
 * notification cancellations described by each transition.
 *
 * Honest-copy rules: dates are estimates, nothing here diagnoses or
 * predicts, the loss pathway never assigns blame or urgency to decide,
 * and the user always controls what happens to her data.
 */

object Lifecycle {
    const val ACTIVE = "active"
    const val POSTPARTUM = "postpartum"
    const val PAUSED = "paused"

    const val PAUSE_LOSS = "loss"
    const val PAUSE_OTHER = "other"

    const val GENDER_GIRL = "GIRL"
    const val GENDER_BOY = "BOY"
    const val GENDER_PREFER_NOT_TO_SAY = "prefer_not_to_say"
    val GENDERS = listOf(GENDER_GIRL, GENDER_BOY, GENDER_PREFER_NOT_TO_SAY)
}

fun lifecycleOf(profile: Profile): String =
    if (profile.lifecycle in setOf(Lifecycle.ACTIVE, Lifecycle.POSTPARTUM, Lifecycle.PAUSED)) {
        profile.lifecycle
    } else Lifecycle.ACTIVE

/** Tracking is live only while active with a due date and no birth yet. */
fun isTrackingActive(profile: Profile): Boolean =
    lifecycleOf(profile) == Lifecycle.ACTIVE &&
        profile.dueDateEpochDay != null && profile.babyBirthEpochDay == null

// ------------------------------------------------------------------ birth

/**
 * Birth-registration validation error keys (UI maps them to EN/HI).
 * Date is required and cannot be in the future; gender, weight and
 * height are always optional. Ranges are generous sanity bounds only —
 * Bloom never judges a baby's measurements.
 */
fun validateBirth(
    birthDate: LocalDate?,
    today: LocalDate,
    gender: String,
    weightKg: Double?,
    heightCm: Double?
): List<String> {
    val errors = mutableListOf<String>()
    if (birthDate == null) errors += "birth_date_required"
    if (birthDate != null && birthDate.isAfter(today)) errors += "birth_date_future"
    if (gender.isNotEmpty() && gender !in Lifecycle.GENDERS) errors += "gender_unknown"
    if (weightKg != null && weightKg !in 0.2..10.0) errors += "weight_range"
    if (heightCm != null && heightCm !in 15.0..80.0) errors += "height_range"
    return errors
}

/** Record a birth: postpartum state, due date kept for the record. */
fun registerBirth(
    profile: Profile,
    birthDate: LocalDate,
    babyName: String,
    gender: String,
    weightKg: Double?,
    heightCm: Double?
): Profile = profile.copy(
    lifecycle = Lifecycle.POSTPARTUM,
    babyName = babyName.trim(),
    babyBirthdayEpochMs = birthDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(),
    babyGender = gender,
    babyWeightKg = weightKg,
    babyHeightM = heightCm?.div(100.0),
    pausedReason = "",
    pausedEpochDay = null,
    // Pregnancy reminders stop once the baby is here.
    remindersEnabled = false
)

/** Whole days since the birth (0 on the birth day), or null if none. */
fun postpartumDays(profile: Profile, today: LocalDate): Long? =
    profile.babyBirthDate?.let { ChronoUnit.DAYS.between(it, today).coerceAtLeast(0) }

/** Gestational week at birth from the due date, clamped 0..45, or null. */
fun birthWeek(profile: Profile): Int? {
    val due = profile.dueDate ?: return null
    val birth = profile.babyBirthDate ?: return null
    val lmp = PregnancyMath.lmpFromDueDate(due)
    return (ChronoUnit.DAYS.between(lmp, birth) / 7).toInt().coerceIn(0, 45)
}

// ------------------------------------------------------------------ pause

/**
 * Pause tracking (for example after a pregnancy loss, or any reason).
 * Nothing is deleted; reminders are switched off so Bloom goes quiet.
 * Resuming switches the daily reminder back on — the UI says so plainly
 * and Settings can change it any time.
 */
fun pauseTracking(profile: Profile, reason: String, today: LocalDate): Profile =
    profile.copy(
        lifecycle = Lifecycle.PAUSED,
        pausedReason = if (reason == Lifecycle.PAUSE_LOSS) Lifecycle.PAUSE_LOSS
            else Lifecycle.PAUSE_OTHER,
        pausedEpochDay = today.toEpochDay(),
        remindersEnabled = false
    )

/** Resume the same pregnancy after a pause; data was kept untouched. */
fun resumeTracking(profile: Profile): Profile = profile.copy(
    lifecycle = Lifecycle.ACTIVE,
    pausedReason = "",
    pausedEpochDay = null,
    remindersEnabled = true
)

/**
 * Start a new pregnancy from postpartum/paused: clears baby + pause
 * fields and the old due date so onboarding asks for fresh dates.
 * Journal/photos are kept or wiped by the UI per the user's choice.
 */
fun startNewPregnancy(profile: Profile): Profile = profile.copy(
    lifecycle = Lifecycle.ACTIVE,
    dueDateEpochDay = null,
    dateMethod = "",
    babyName = "",
    babyBirthdayEpochMs = null,
    babyGender = "",
    babyWeightKg = null,
    babyHeightM = null,
    pausedReason = "",
    pausedEpochDay = null,
    remindersEnabled = true
)

// ------------------------------------------------------------------- stop

/**
 * Stop tracking entirely (map §3.4): pregnancy fields are cleared and
 * the app returns to onboarding. Language, units, text size, motion,
 * notification preferences, country and emergency number are settings
 * and are kept. The UI additionally wipes journal/appointments/trackers/
 * records/lists, deletes bump photos and cancels every reminder; the
 * confirmation copy lists exactly that before anything happens.
 */
fun stopTrackingProfile(profile: Profile): Profile = profile.copy(
    onboarded = false,
    lifecycle = Lifecycle.ACTIVE,
    name = "",
    dueDateEpochDay = null,
    dateMethod = "",
    bloodGroup = "",
    facilityName = "",
    localHealthDay = "",
    babyName = "",
    babyBirthdayEpochMs = null,
    babyGender = "",
    babyWeightKg = null,
    babyHeightM = null,
    pausedReason = "",
    pausedEpochDay = null
)

// ---------------------------------------------------------------- overdue

/**
 * Past 42 completed weeks (due date + 14 days) while still tracking.
 * The UI shows calm copy encouraging contact with her care provider —
 * due dates are estimates and Bloom does not diagnose or predict.
 */
fun isOverdue(profile: Profile, today: LocalDate): Boolean {
    if (!isTrackingActive(profile)) return false
    val due = profile.dueDate ?: return false
    return today.isAfter(due.plusDays(14))
}

/** Days past the estimated due date (negative before it), or null. */
fun daysPastDue(profile: Profile, today: LocalDate): Long? =
    profile.dueDate?.let { ChronoUnit.DAYS.between(it, today) }
