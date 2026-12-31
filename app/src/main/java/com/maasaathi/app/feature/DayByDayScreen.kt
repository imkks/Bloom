package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.DAY_BY_DAY_MAX_DAY
import com.maasaathi.app.content.DAY_BY_DAY_MIN_DAY
import com.maasaathi.app.content.DayGuide
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.dateForDay
import com.maasaathi.app.content.dayOfPregnancy
import com.maasaathi.app.content.firstDayOfWeek
import com.maasaathi.app.content.guideForDay
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMedia
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.bloomClickable
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.ListenCircleButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.theme.BloomRadii
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Bloom — day-by-day pregnancy guide. Bundled text; day illustrations
 * download once, then work offline from cache:
 * development/body/nutrition/care text is this week's guide (the same
 * all week, and labelled so), sizes are approximate weekly averages,
 * and the tip and daily focus rotate by day. English-first; Hindi only
 * when the user chose it.
 *
 * DRAFT — clinical and language review required before release.
 */

@Composable
private fun DayByDayHeader(env: AppEnv, isSaved: Boolean, onToggleSave: () -> Unit) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Spacer(Modifier.weight(1f))
        // Save lives here as a bookmark, not a full-width row mid-scroll.
        IconButton(onClick = onToggleSave, modifier = Modifier.size(56.dp)) {
            Icon(
                if (isSaved) MaaIcons.BookmarkFilled else MaaIcons.Bookmark,
                contentDescription = if (isSaved) {
                    env.primary("सहेजा गया — हटाने के लिए दबाएँ", "Saved — tap to remove")
                } else {
                    env.primary("यह दिन सहेजें", "Save this day")
                },
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        env.primary("दिन-ब-दिन", "Day by day"),
        style = MaterialTheme.typography.displaySmall,
    )
    Spacer(Modifier.height(12.dp))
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
    var showJump by rememberSaveable { mutableStateOf(false) }
    // Reset per day: expanded state must not follow the reader to a new day.
    var showMoreWeek by rememberSaveable(selectedDay) { mutableStateOf(false) }

    val guide = guideForDay(selectedDay)
    // Daily-article catalog parses off the main thread (cached after first load).
    var dailyArticleState by androidx.compose.runtime.remember(selectedDay) {
        mutableStateOf<com.maasaathi.app.content.DailyArticle?>(null)
    }
    val dailyArticle = dailyArticleState
    LaunchedEffect(selectedDay) {
        dailyArticleState = withContext(Dispatchers.IO) {
            RichResourceCatalogs.dailyArticleFor(env.context, guide.day)
        }
    }
    // Prefetch this day's and the next day's hero so stepping forward is instant.
    LaunchedEffect(selectedDay) {
        val paths = withContext(Dispatchers.IO) {
            listOf(
                RichResourceCatalogs.dailyArticleFor(env.context, guide.day)?.image,
                RichResourceCatalogs.dailyArticleFor(env.context, guide.day + 1)?.image,
            )
        }
        BloomMedia.prefetch(env.context, paths)
    }
    val weekGuide = guide.weekGuide
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val todoId = "day_todo:${guide.day}"
    val todoDone = checklist.firstOrNull { it.itemId == todoId }?.done == true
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

    fun speakWeekSummary() {
        // Spoken intro first: day, week and size orient a listener who
        // cannot see the headline card.
        env.speak(
            "दिन ${guide.day}, सप्ताह ${guide.week}। आकार: ${weekGuide.babySizeHi}। " +
                weekGuide.babyHi + " " + weekGuide.bodyHi + " आज का सुझाव: " +
                guide.tip.hi + " " + weekGuide.careActionHi,
            "Day ${guide.day}, week ${guide.week}. Size: ${weekGuide.babySizeEn}. " +
                weekGuide.babyEn + " " + weekGuide.bodyEn + " Tip of the day: " +
                guide.tip.en + " " + weekGuide.careActionEn,
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        DayByDayHeader(env, isSaved = isSaved, onToggleSave = {
            env.scope.launch {
                if (isSaved) env.dao.unsaveTopic(saveId)
                else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
            }
        })

        if (dueDate == null) {
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    env.primary(
                        "सप्ताह 12 से शुरू — आज देखने के लिए संभावित तारीख़ दें।",
                        "Starting at week 12 — add your due date to see today.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(12.dp))
                BloomOutlinedButton(
                    text = env.primary("तारीख़ दें", "Add due date"),
                    onClick = { env.navigate(Route.OnboardingDate) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        // Day / week headline with approximate size for the week.
        BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 28) {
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
                        // Apricot = current; sage = saved/done.
                        StatusPill(env.primary("आज", "Today"), tone = PillTone.Apricot)
                    } else if (isSaved) {
                        StatusPill(env.primary("सहेजा गया", "Saved"), tone = PillTone.Sage)
                    }
                }
                Spacer(Modifier.height(4.dp))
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
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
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
                    approxSizeText(env, guide),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        // Unique daily hero photo + daily article + daily to-do (294 days)
        if (dailyArticle != null) {
            if (dailyArticle.image.isNotBlank()) {
                BloomMediaImage(
                    relativePath = dailyArticle.image,
                    tier = MediaTier.Cdn,
                    contentDescription = dailyArticle.title.ifBlank { "Day ${guide.day}" },
                    contentScale = ContentScale.Crop,
                    maxDimensionPx = 960,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.7f)
                        .clip(RoundedCornerShape(24.dp)),
                )
                Spacer(Modifier.height(12.dp))
            }
            if (dailyArticle.body.isNotBlank()) {
                BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLowest, corner = 28) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            dailyArticle.title.ifBlank { env.primary("दिन ${guide.day}", "Day ${guide.day}") },
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f),
                        )
                        ListenCircleButton(
                            onClick = {
                                env.speak(
                                    "${dailyArticle.title}। ${dailyArticle.body}",
                                    "${dailyArticle.title}. ${dailyArticle.body}",
                                )
                            },
                            contentDescription = env.primary("सुनें", "Listen"),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        dailyArticle.body,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (dailyArticle.todo.isNotBlank()) {
                BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 24) {
                    Text(
                        env.primary("आज का छोटा काम", "Today's to-do"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(6.dp))
                    ChecklistRow(
                        labelHindi = dailyArticle.todo,
                        checked = todoDone,
                        onCheckedChange = { checked ->
                            env.scope.launch {
                                env.dao.upsertChecklist(ChecklistState(todoId, checked))
                            }
                        },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        // Previous / Today / Next — compact horizontal padding so
        // "Previous" / "पिछला दिन" fits its third; targets stay >=48dp.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomOutlinedButton(
                text = env.primary("पिछला दिन", "Previous"),
                onClick = {
                    selectedDay = (guide.day - 1)
                        .coerceIn(DAY_BY_DAY_MIN_DAY, DAY_BY_DAY_MAX_DAY)
                },
                modifier = Modifier.weight(1f), horizontalPadding = 10.dp,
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
                icon = MaaIcons.Today, horizontalPadding = 10.dp,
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
        // Jump is a quiet text link beside the nav row, not a third
        // equal-weight band; prev/next covers most days.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(
                onClick = { showJump = !showJump },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    env.primary("दिन या सप्ताह पर जाएँ ›", "Jump to a day or week ›"),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        if (showJump) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !jumpByWeek,
                onClick = { jumpByWeek = false; jumpError = false },
                label = { Text(env.primary("दिन संख्या", "Day number")) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            )
            FilterChip(
                selected = jumpByWeek,
                onClick = { jumpByWeek = true; jumpError = false },
                label = { Text(env.primary("सप्ताह संख्या", "Week number")) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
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
        }
        Spacer(Modifier.height(12.dp))

        // Week Listen sits by the first heading, before the text it
        // reads — not below sections a low-literacy user cannot read.
        SectionRow(
            titleHindi = env.primary("शिशु का विकास — इस सप्ताह", "Baby's development — this week"),
            subtitle = env.primary(weekGuide.babyHi, weekGuide.babyEn),
            icon = MaaIcons.Care,
            tone = PillTone.Blush,
            onListen = { speakWeekSummary() },
        )
        SectionRow(
            titleHindi = env.primary("आपका शरीर — इस सप्ताह", "Your body — this week"),
            subtitle = env.primary(weekGuide.bodyHi, weekGuide.bodyEn),
            icon = MaaIcons.Leaf,
            tone = PillTone.Neutral,
        )
        BloomOutlinedButton(
            text = if (showMoreWeek) env.primary("कम दिखाएँ", "Show less")
            else env.primary("इस सप्ताह और", "More this week"),
            onClick = { showMoreWeek = !showMoreWeek },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        if (showMoreWeek) {
        SectionRow(
            titleHindi = env.primary("आज का सुझाव", "Tip of the day"),
            subtitle = env.primary(guide.tip.hi, guide.tip.en),
            icon = MaaIcons.Today,
            tone = PillTone.Neutral,
        )
        SectionRow(
            titleHindi = env.primary(guide.focus.titleHi, guide.focus.titleEn),
            subtitle = env.primary(guide.focus.bodyHi, guide.focus.bodyEn),
            icon = MaaIcons.Learn,
            tone = PillTone.Neutral,
        )
        SectionRow(
            titleHindi = env.primary("खान-पान — इस सप्ताह", "Food and nutrition — this week"),
            subtitle = env.primary(weekGuide.nutritionHi, weekGuide.nutritionEn),
            icon = MaaIcons.Leaf,
            tone = PillTone.Neutral,
        )
        SectionRow(
            titleHindi = env.primary("देखभाल का कदम — इस सप्ताह", "Care action — this week"),
            subtitle = env.primary(weekGuide.careActionHi, weekGuide.careActionEn),
            icon = MaaIcons.Prepare,
            tone = PillTone.Neutral,
        )

        }
        BloomCard(
            color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24,
            onClick = { env.navigate(Route.Danger) },
        ) {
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
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary(
                "सामान्य जानकारी, चिकित्सा सलाह नहीं।",
                "General information, not medical advice.",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
    }
}
