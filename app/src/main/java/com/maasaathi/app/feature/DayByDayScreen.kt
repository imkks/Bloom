package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.DAY_BY_DAY_MAX_DAY
import com.maasaathi.app.content.DAY_BY_DAY_MIN_DAY
import com.maasaathi.app.content.DayGuide
import com.maasaathi.app.content.dateForDay
import com.maasaathi.app.content.dayOfPregnancy
import com.maasaathi.app.content.firstDayOfWeek
import com.maasaathi.app.content.guideForDay
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.theme.Blush
import com.maasaathi.app.ui.theme.SurfaceContainerLow
import com.maasaathi.app.ui.theme.SurfaceWhite
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Bloom — day-by-day pregnancy guide. Offline bundled content only:
 * development/body/nutrition/care text is this week's guide (the same
 * all week, and labelled so), sizes are approximate weekly averages,
 * and the tip and daily focus rotate by day. English-first; Hindi only
 * when the user chose it.
 *
 * DRAFT — clinical and language review required before release.
 */

@Composable
private fun DayByDayHeader(env: AppEnv) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth()) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Spacer(Modifier.weight(1f))
        BloomWordmark()
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(1.dp).padding(horizontal = 36.dp))
    }
    Spacer(Modifier.height(8.dp))
    Text(
        env.primary("दिन-ब-दिन", "Day by day"),
        style = MaterialTheme.typography.displaySmall,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        env.primary(
            "हर दिन के लिए छोटा मार्गदर्शन — बिना इंटरनेट के, इस फ़ोन में।",
            "A little guidance for every day — on this phone, without internet.",
        ),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(16.dp))
}

/** Approximate size in words, e.g. "about 25 cm long, about 300 g". */
private fun approxSizeText(env: AppEnv, guide: DayGuide): String {
    val size = guide.size
    if (size.lengthCm == null && size.weightG == null) {
        return env.primary(size.tinyHi, size.tinyEn)
    }
    val parts = mutableListOf<String>()
    size.lengthCm?.let { cm ->
        val value = if (cm % 1.0 == 0.0) cm.toInt().toString() else cm.toString()
        parts += env.primary("लगभग $value सेमी लंबा", "about $value cm long")
    }
    size.weightG?.let { grams ->
        parts += if (grams >= 1000) {
            val kg = (grams / 100.0).toInt() / 10.0
            val value = if (kg % 1.0 == 0.0) kg.toInt().toString() else kg.toString()
            env.primary("लगभग $value किलो", "about $value kg")
        } else {
            env.primary("लगभग $grams ग्राम", "about $grams g")
        }
    }
    if (parts.isEmpty()) return env.primary(size.tinyHi, size.tinyEn)
    return parts.joinToString(", ")
}

@Composable
fun DayByDayScreen(env: AppEnv) {
    val dueDate = env.profile.dueDate
    val todayDay = dueDate?.let {
        dayOfPregnancy(it, LocalDate.now())
            .coerceIn(DAY_BY_DAY_MIN_DAY, DAY_BY_DAY_MAX_DAY)
    }
    // Default to today; without a due date start at week 12 and say so.
    var selectedDay by rememberSaveable { mutableStateOf(todayDay ?: firstDayOfWeek(12)) }
    var jumpByWeek by rememberSaveable { mutableStateOf(false) }
    var jumpText by rememberSaveable { mutableStateOf("") }
    var jumpError by rememberSaveable { mutableStateOf(false) }
    var showNoDateNote by rememberSaveable { mutableStateOf(false) }

    val guide = guideForDay(selectedDay)
    val weekGuide = guide.weekGuide
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val saveId = "day:${guide.day}"
    val isSaved = saved.any { it.topicId == saveId }
    val isToday = todayDay != null && guide.day == todayDay

    fun jump() {
        val number = jumpText.trim().toIntOrNull()
        val target = when {
            number == null -> null
            jumpByWeek && number in 1..42 -> firstDayOfWeek(number)
            !jumpByWeek && number in DAY_BY_DAY_MIN_DAY..DAY_BY_DAY_MAX_DAY -> number
            else -> null
        }
        if (target == null) {
            jumpError = true
        } else {
            jumpError = false
            selectedDay = target
        }
    }

    fun speakDay() {
        env.speak(
            "दिन ${guide.day}, सप्ताह ${guide.week}। " +
                weekGuide.babySizeHi + "। " + weekGuide.babyHi + " " +
                weekGuide.bodyHi + " आज का सुझाव: " + guide.tip.hi + " " +
                weekGuide.careActionHi,
            "Day ${guide.day}, week ${guide.week}. " +
                weekGuide.babySizeEn + ". " + weekGuide.babyEn + " " +
                weekGuide.bodyEn + " Tip of the day: " + guide.tip.en + " " +
                weekGuide.careActionEn,
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        DayByDayHeader(env)

        if (dueDate == null) {
            BloomCard(color = SurfaceContainerLow, corner = 24) {
                Text(
                    env.primary(
                        "आपकी संभावित प्रसव तारीख़ अभी नहीं दी गई है, इसलिए हम सप्ताह 12 से शुरू कर रहे हैं। तारीख़ देने पर यह पृष्ठ आज के दिन से खुलेगा। तब तक दिन या सप्ताह चुनकर देखें।",
                        "Your estimated due date is not set yet, so we are starting at week 12. Once you add it, this page will open on today. Until then, pick a day or week to browse.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        // Day / week headline with approximate size for the week.
        BloomCard(color = Blush.copy(alpha = 0.35f), corner = 28) {
            Column {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        env.primary("दिन ${guide.day}", "Day ${guide.day}"),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    if (isToday) {
                        StatusPill(env.primary("आज", "Today"), tone = PillTone.Sage)
                    } else if (isSaved) {
                        StatusPill(env.primary("सहेजा गया", "Saved"), tone = PillTone.Apricot)
                    }
                }
                Spacer(Modifier.height(6.dp))
                val trimesterText = when (guide.trimester) {
                    1 -> env.primary("पहली तिमाही", "First trimester")
                    2 -> env.primary("दूसरी तिमाही", "Second trimester")
                    else -> env.primary("तीसरी तिमाही", "Third trimester")
                }
                val dateText = dueDate?.let { env.fmtDateShort(dateForDay(it, guide.day)) }
                Text(
                    env.primary(
                        "सप्ताह ${guide.week} · $trimesterText",
                        "Week ${guide.week} · $trimesterText",
                    ) + if (dateText != null) " · $dateText" else "",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    env.primary("इस सप्ताह शिशु का आकार", "Baby's size this week"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    env.primary(weekGuide.babySizeHi, weekGuide.babySizeEn),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    approxSizeText(env, guide) + env.primary(
                        " (औसत अनुमान — हर शिशु अलग होता है)",
                        " (approximate average — every baby differs)",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // Previous / Today / Next — all at least 56dp tall.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomOutlinedButton(
                text = env.primary("पिछला दिन", "Previous"),
                onClick = {
                    selectedDay = (guide.day - 1)
                        .coerceIn(DAY_BY_DAY_MIN_DAY, DAY_BY_DAY_MAX_DAY)
                },
                modifier = Modifier.weight(1f),
            )
            BloomOutlinedButton(
                text = env.primary("आज", "Today"),
                onClick = {
                    if (todayDay != null) {
                        selectedDay = todayDay
                        showNoDateNote = false
                    } else {
                        showNoDateNote = true
                    }
                },
                modifier = Modifier.weight(1f),
                icon = MaaIcons.Today,
            )
            BloomOutlinedButton(
                text = env.primary("अगला दिन", "Next"),
                onClick = {
                    selectedDay = (guide.day + 1)
                        .coerceIn(DAY_BY_DAY_MIN_DAY, DAY_BY_DAY_MAX_DAY)
                },
                modifier = Modifier.weight(1f),
            )
        }
        if (showNoDateNote) {
            Spacer(Modifier.height(8.dp))
            Text(
                env.primary(
                    "आज का दिन दिखाने के लिए पहले अपनी संभावित प्रसव तारीख़ दें।",
                    "Add your estimated due date first so we can show today.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(16.dp))

        // Jump to a day or week number.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !jumpByWeek,
                onClick = { jumpByWeek = false; jumpError = false },
                label = { Text(env.primary("दिन संख्या", "Day number")) },
                modifier = Modifier.weight(1f).height(56.dp),
            )
            FilterChip(
                selected = jumpByWeek,
                onClick = { jumpByWeek = true; jumpError = false },
                label = { Text(env.primary("सप्ताह संख्या", "Week number")) },
                modifier = Modifier.weight(1f).height(56.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = jumpText,
                onValueChange = { jumpText = it.filter { c -> c.isDigit() }; jumpError = false },
                label = {
                    Text(
                        if (jumpByWeek) env.primary("सप्ताह (1–42)", "Week (1–42)")
                        else env.primary(
                            "दिन ($DAY_BY_DAY_MIN_DAY–$DAY_BY_DAY_MAX_DAY)",
                            "Day ($DAY_BY_DAY_MIN_DAY–$DAY_BY_DAY_MAX_DAY)",
                        )
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { jump() }),
                modifier = Modifier.weight(1f),
            )
            BloomOutlinedButton(
                text = env.primary("जाएँ", "Go"),
                onClick = { jump() },
            )
        }
        if (jumpError) {
            Spacer(Modifier.height(8.dp))
            Text(
                if (jumpByWeek) env.primary(
                    "कृपया 1 से 42 के बीच का सप्ताह लिखें।",
                    "Please enter a week between 1 and 42.",
                ) else env.primary(
                    "कृपया $DAY_BY_DAY_MIN_DAY से $DAY_BY_DAY_MAX_DAY के बीच का दिन लिखें।",
                    "Please enter a day between $DAY_BY_DAY_MIN_DAY and $DAY_BY_DAY_MAX_DAY.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(Modifier.height(16.dp))

        // Save this day / listen to the whole day.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomOutlinedButton(
                text = if (isSaved) env.primary("सहेजा गया", "Saved")
                else env.primary("यह दिन सहेजें", "Save this day"),
                onClick = {
                    env.scope.launch {
                        if (isSaved) env.dao.unsaveTopic(saveId)
                        else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
                    }
                },
                modifier = Modifier.weight(1f),
                icon = if (isSaved) MaaIcons.Check else MaaIcons.Bookmark,
            )
            ListenButton(
                onClick = { speakDay() },
                modifier = Modifier.weight(1f),
                labelHindi = env.primary("सुनें", "Listen"),
            )
        }
        Spacer(Modifier.height(20.dp))

        Text(
            env.primary(
                "विकास और शरीर की जानकारी इस सप्ताह की है — पूरे सप्ताह वही रहती है। सुझाव हर दिन बदलता है।",
                "Development and body notes are this week's guide — the same all week. The tip changes every day.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        SectionRow(
            titleHindi = env.primary("शिशु का विकास — इस सप्ताह", "Baby's development — this week"),
            subtitle = env.primary(weekGuide.babyHi, weekGuide.babyEn),
            icon = MaaIcons.Care,
            tone = PillTone.Blush,
            cardColor = SurfaceWhite,
            onListen = { env.speak(weekGuide.babyHi, weekGuide.babyEn) },
        )
        SectionRow(
            titleHindi = env.primary("आपका शरीर — इस सप्ताह", "Your body — this week"),
            subtitle = env.primary(weekGuide.bodyHi, weekGuide.bodyEn),
            icon = MaaIcons.Leaf,
            tone = PillTone.Sage,
            cardColor = SurfaceContainerLow,
            onListen = { env.speak(weekGuide.bodyHi, weekGuide.bodyEn) },
        )
        SectionRow(
            titleHindi = env.primary("आज का सुझाव", "Tip of the day"),
            subtitle = env.primary(guide.tip.hi, guide.tip.en),
            icon = MaaIcons.Today,
            tone = PillTone.Apricot,
            cardColor = SurfaceWhite,
            onListen = { env.speak(guide.tip.hi, guide.tip.en) },
        )
        SectionRow(
            titleHindi = env.primary(guide.focus.titleHi, guide.focus.titleEn),
            subtitle = env.primary(guide.focus.bodyHi, guide.focus.bodyEn),
            icon = MaaIcons.Learn,
            tone = PillTone.Sage,
            cardColor = SurfaceContainerLow,
            onListen = {
                env.speak(
                    guide.focus.titleHi + "। " + guide.focus.bodyHi,
                    guide.focus.titleEn + ". " + guide.focus.bodyEn,
                )
            },
        )
        SectionRow(
            titleHindi = env.primary("खान-पान — इस सप्ताह", "Food and nutrition — this week"),
            subtitle = env.primary(weekGuide.nutritionHi, weekGuide.nutritionEn),
            icon = MaaIcons.Leaf,
            tone = PillTone.Apricot,
            cardColor = SurfaceWhite,
            onListen = { env.speak(weekGuide.nutritionHi, weekGuide.nutritionEn) },
        )
        SectionRow(
            titleHindi = env.primary("देखभाल का कदम — इस सप्ताह", "Care action — this week"),
            subtitle = env.primary(weekGuide.careActionHi, weekGuide.careActionEn),
            icon = MaaIcons.Prepare,
            tone = PillTone.Blush,
            cardColor = SurfaceContainerLow,
            onListen = { env.speak(weekGuide.careActionHi, weekGuide.careActionEn) },
        )

        Spacer(Modifier.height(8.dp))
        BloomCard(color = SurfaceContainerLow, corner = 24) {
            Column {
                Text(
                    env.primary("ख़तरे के लक्षण — मदद लें", "Danger signs — get help"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary(weekGuide.dangerHi, weekGuide.dangerEn),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            env.primary(
                "यह प्रारूप (ड्राफ़्ट) सामान्य जानकारी है, चिकित्सा सलाह नहीं। आकार केवल औसत अनुमान हैं और हर गर्भावस्था अलग होती है — आपकी दाई, डॉक्टर या स्कैन की जानकारी ही अंतिम है। ख़तरे के लक्षण हों तो देर न करें, तुरंत स्वास्थ्य केंद्र या आपात सेवा से संपर्क करें।",
                "This is draft general information, not medical advice. Sizes are approximate averages only and every pregnancy differs — your midwife, doctor or scan always wins. For danger signs, do not delay: contact a clinic, hospital or local emergency services at once.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}
