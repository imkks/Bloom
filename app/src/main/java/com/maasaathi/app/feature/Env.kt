package com.maasaathi.app.feature

import android.content.Context
import android.content.Intent
import com.maasaathi.app.content.AppStrings
import com.maasaathi.app.content.stringsForCode
import com.maasaathi.app.data.ListsDao
import com.maasaathi.app.data.MaaDao
import com.maasaathi.app.data.UltrasoundDao
import com.maasaathi.app.data.Profile
import com.maasaathi.app.data.ProfileStore
import com.maasaathi.app.data.Speaker
import com.maasaathi.app.data.dialIntent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

enum class Route {
    OnboardingLanguage, OnboardingDate, Today, Learn, WeekGuide, TopicDetail,
    Care, AncPlanner, VisitForm, Questions, Trackers, Movement, Contractions,
    HealthLogs, SymptomLog, Prepare, HospitalBag, EmergencyCard, Danger, Settings,
    MealPlans, BabyNames, DayByDay, Lists, Ultrasound, Timeline
}

/**
 * Bloom environment. English is the default language; Hindi applies only
 * when the user explicitly chose it (profile.language == "hi"). Further
 * languages are coming soon and never silently select Hindi.
 */
class AppEnv(
    val context: Context,
    val dao: MaaDao,
    val listsDao: ListsDao,
    val ultrasoundDao: UltrasoundDao,
    val profileStore: ProfileStore,
    val speaker: Speaker,
    val scope: CoroutineScope,
    val profile: Profile,
    val navigate: (Route) -> Unit,
    val goBack: () -> Unit,
    val openWeek: (Int) -> Unit,
    val openTopic: (String) -> Unit
) {
    val hindi: Boolean get() = profile.language == "hi"
    val s: AppStrings get() = stringsForCode(profile.language)

    /** Locale for dates/numbers: Hindi if chosen, else the device's English
     *  locale (so US/UK/etc. date order is respected), else plain English. */
    val locale: Locale
        get() = if (hindi) Locale("hi")
        else Locale.getDefault().takeIf { it.language == "en" } ?: Locale.ENGLISH

    /** Primary (large) text in the chosen language. */
    fun primary(hi: String, en: String): String = if (hindi) hi else en

    /**
     * Secondary support text. In the English default this is empty, so the
     * UI stays clean English with no bilingual clutter; Hindi mode keeps a
     * small English support line.
     */
    fun secondary(hi: String, en: String): String = if (hindi) en else ""

    fun speak(hi: String, en: String) {
        speaker.speak(if (hindi) hi else en, hindi)
    }

    fun updateProfile(transform: (Profile) -> Profile) {
        scope.launch { profileStore.update(transform, profile) }
    }

    fun call(phone: String) {
        if (phone.isBlank()) return
        try {
            context.startActivity(dialIntent(phone).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) { }
    }

    /** Locale-aware full date, e.g. "Friday, 25 December 2026" / US order. */
    fun fmtDate(date: LocalDate?): String {
        if (date == null) return "—"
        return date.format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)
        )
    }

    fun fmtDateShort(date: LocalDate?): String {
        if (date == null) return "—"
        return date.format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
        )
    }
}
