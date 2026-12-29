package com.maasaathi.app.feature

import android.content.Context
import android.content.Intent
import com.maasaathi.app.content.StoryDeck
import com.maasaathi.app.data.AppointmentDao
import com.maasaathi.app.data.BirthPlanDao
import com.maasaathi.app.data.HospitalBagDao
import com.maasaathi.app.data.JournalDao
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
    Care, AncPlanner, VisitForm, Questions, Movement, Contractions,
    HealthLogs, SymptomLog, Prepare, HospitalBag, EmergencyCard, Danger, Settings,
    MealPlans, BabyNames, DayByDay, Lists, Ultrasound, Timeline,
    OnboardingConsent, OnboardingNotify, Partner, ShareWeek,
    DoctorSummary, RecipeDetail, AboutDisclaimer,
    Journal, Bump, Lifecycle, Appointments, Kegel, Weight,
    BabyStudio, BirthPlan, FaqHub, IllustratedGuides, PracticalGuides, UniversalSearch, QuickTips,
    StoryDeck
}

/**
 * One-shot navigation preselection for search deep-links (Lane D).
 * The search screen sets exactly one field, then navigates; the target
 * screen consumes the value and clears it back to null. Process-local
 * only — never persisted, never part of backup.
 */
object NavPreselect { var guideId: String? = null; var faqQuery: String? = null; var questionKey: String? = null; var nameQuery: String? = null; var mealQuery: String? = null; var activeStoryDeck: StoryDeck? = null }

/**
 * Bloom environment. English is the default language; Hindi applies only
 * when the user explicitly chose it (profile.language == "hi"). Further
 * languages are coming soon and never silently select Hindi.
 *
 * Strings architecture (decision, Lane E): UI copy lives inline at the
 * call site as primary(hindi, english) pairs — that is the system every
 * screen actually uses (~577 pairs, EN/HI scope). The old typed
 * AppStrings table was dead code (nothing read it) and was deleted;
 * see docs/I18N.md for how a future locale gets added.
 */
class AppEnv(
    val context: Context,
    val dao: MaaDao,
    val listsDao: ListsDao,
    val ultrasoundDao: UltrasoundDao,
    val journalDao: JournalDao,
    val appointmentDao: AppointmentDao,
    val birthPlanDao: BirthPlanDao,
    val hospitalBagDao: HospitalBagDao,
    val profileStore: ProfileStore,
    val speaker: Speaker,
    val scope: CoroutineScope,
    val profile: Profile,
    val navigate: (Route) -> Unit,
    val goBack: () -> Unit,
    val openWeek: (Int) -> Unit,
    val openTopic: (String) -> Unit,
    /** Lane D: open the full recipe detail screen by recipe id. */
    val openRecipe: (String) -> Unit = {},
    /** Open an interactive tap-to-read story card deck. */
    val openStory: (StoryDeck) -> Unit = {},
    /** Push even a tab route, so back returns here (Danger → Prepare). */
    val navigatePush: (Route) -> Unit = navigate,
    /** Clear history and land on [Route] (delete-all, stop, leave demo). */
    val resetTo: (Route) -> Unit = navigate,
    /** Increments when the current tab is tapped again: scroll to top. */
    val reselectTick: Int = 0,
) {
    val hindi: Boolean get() = profile.language == "hi"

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

    /**
     * Honest listen-duration estimate from the actual text being spoken
     * (~140 words/minute for calm TTS), e.g. "1 min", "3 min", "<1 min".
     * Never hardcode a duration the text does not support.
     */
    fun listenDuration(hi: String, en: String): String {
        val words = primary(hi, en).trim().split(Regex("\\s+"))
            .count { it.isNotBlank() }
        val minutes = words / 140.0
        return when {
            minutes < 0.75 -> primary("1 मिनट से कम", "<1 min")
            else -> {
                val rounded = kotlin.math.max(1, kotlin.math.round(minutes).toInt())
                primary("$rounded मिनट", "$rounded min")
            }
        }
    }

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
