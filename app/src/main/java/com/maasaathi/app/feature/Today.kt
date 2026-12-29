package com.maasaathi.app.feature

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.FruitSize
import com.maasaathi.app.content.LIST_KIND_TODO
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.SizeLens
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.lengthLabel
import com.maasaathi.app.content.sizeComparisonPhraseEn
import com.maasaathi.app.content.sizeComparisonPhraseHi
import com.maasaathi.app.content.storyDecksForStage
import com.maasaathi.app.content.storySaveId
import com.maasaathi.app.content.weekGuides
import com.maasaathi.app.content.weeklyTodosForWeek
import com.maasaathi.app.content.weightLabel
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.JournalEntry
import com.maasaathi.app.data.JournalSubtype
import com.maasaathi.app.data.JournalType
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PregnancyCalendar
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SupplementLog
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.data.postpartumDays
import com.maasaathi.app.data.upcomingAppointments
import com.maasaathi.app.ui.components.BloomAccentCard
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomCheckCircle
import com.maasaathi.app.ui.components.BloomCircleIconButton
import com.maasaathi.app.ui.components.BloomHeaderHelpPill
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomMedia
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomMediaPlaceholder
import com.maasaathi.app.ui.components.BloomMediaPolicy
import com.maasaathi.app.ui.components.BloomMenuAvatarButton
import com.maasaathi.app.ui.components.BloomMotion
import com.maasaathi.app.ui.components.BloomPillChip
import com.maasaathi.app.ui.components.BloomRing
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.ReselectScrollEffect
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.components.bloomClickable
import com.maasaathi.app.ui.components.rememberReducedMotion
import com.maasaathi.app.ui.theme.BloomRadii
import com.maasaathi.app.ui.theme.BloomSerifFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/**
 * Today — top-1% refined Android editorial sanctuary:
 *  - Compact single-row header with monogram menu drawer trigger, subtle serif
 *    greeting, Listen circle, and soft blush [+ Help] pill
 *  - Luminous Bloom Ring hero card with Ring | Baby toggle and interactive
 *    Baby Size bottom-sheet trigger
 *  - Slim mood check-in pills with optional 1-sentence reflection popup
 *  - Bite-sized tap-to-read Quick Reads strip
 *  - Tactile circular-check Gentle Care card
 *  - Left-accent Next Visit card with aligned inline footer link
 *  - Pure floating 4-tab dock underneath (generous scroll clearance).
 */
@Composable
fun TodayScreen(env: AppEnv) {
    val stage = lifecycleOf(env.profile)
    var showMenuSheet by rememberSaveable { mutableStateOf(false) }

    if (showMenuSheet) {
        BloomMenuSheet(env = env, onDismiss = { showMenuSheet = false })
    }

    MaaScaffold(
        selected = MaaDestination.Today,
        onDestinationSelected = { dest ->
            env.navigate(
                when (dest) {
                    MaaDestination.Today -> Route.Today
                    MaaDestination.Learn -> Route.Learn
                    MaaDestination.Care -> Route.Care
                    MaaDestination.Prepare -> Route.Prepare
                }
            )
        },
        onGetHelp = { env.navigate(Route.Danger) },
        hindi = env.hindi,
    ) { padding ->
        when (stage) {
            Lifecycle.POSTPARTUM -> TodayPostpartumBody(env, padding) { showMenuSheet = true }
            Lifecycle.PAUSED -> TodayPausedOrLossBody(env, padding) { showMenuSheet = true }
            else -> TodayActivePregnancyBody(env, padding) { showMenuSheet = true }
        }
    }
}

private fun greetingForHour(env: AppEnv, hour: Int): String {
    val name = env.profile.name.trim()
    val base = when (hour) {
        in 0..4 -> env.primary("रात के शांत पल", "Awake in the quiet")
        in 5..11 -> env.primary("सुप्रभात", "Good morning")
        in 12..16 -> env.primary("नमस्कार", "Good afternoon")
        else -> env.primary("शुभ संध्या", "Good evening")
    }
    return if (name.isNotEmpty()) "$base, $name" else base
}

@Composable
private fun TodayHeader(
    env: AppEnv,
    headline: String,
    eyebrow: String,
    onOpenMenu: () -> Unit,
    onListen: (() -> Unit)? = null,
) {
    Spacer(Modifier.height(10.dp))
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BloomMenuAvatarButton(
            name = env.profile.name,
            contentDescription = env.primary("मेनू और सेटिंग", "Menu and settings"),
            onClick = onOpenMenu,
        )
        Column(Modifier.weight(1f)) {
            Text(
                headline,
                fontFamily = BloomSerifFamily,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                eyebrow,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onListen != null) {
            BloomCircleIconButton(
                icon = MaaIcons.Listen,
                contentDescription = env.primary("सुनें", "Listen"),
                onClick = onListen,
            )
        }
        BloomHeaderHelpPill(
            hindi = env.hindi,
            onClick = { env.navigate(Route.Danger) },
        )
    }
}

@Composable
private fun TodayActivePregnancyBody(
    env: AppEnv,
    padding: androidx.compose.foundation.layout.PaddingValues,
    onOpenMenu: () -> Unit,
) {
    val today = LocalDate.now()
    val due = env.profile.dueDate
    if (due == null) {
        TodayAddDateBody(env, padding, onOpenMenu)
        return
    }
    val (completedWeeks, extraDays) = PregnancyMath.gestationalAge(due, today)
    val displayWeek = PregnancyMath.weekForDisplay(due, today)
    val contentWeek = PregnancyMath.contentWeek(due, today)
    val dayOfPregnancy = (completedWeeks * 7 + extraDays + 1).coerceIn(1, 294)
    val trimester = PregnancyCalendar.trimesterForWeek(contentWeek)
    val guide = weekGuides.firstOrNull { it.week == contentWeek } ?: weekGuides.last()
    val nextAnc = PregnancyMath.nextAncContact(due, today)
    val supplements by env.dao.supplements().collectAsState(initial = emptyList())
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val savedTopics by env.dao.savedTopics().collectAsState(initial = emptyList())
    val myAppointments by env.appointmentDao.appointments().collectAsState(initial = emptyList())
    val journalEntries by env.journalDao.entries().collectAsState(initial = emptyList())
    val todoItems by env.listsDao.items(LIST_KIND_TODO).collectAsState(initial = emptyList())
    val nextUserApt = upcomingAppointments(myAppointments, today).firstOrNull()
    val ritualId = "ritual:" + today.toEpochDay()
    val ritualState = checklist.firstOrNull { it.itemId == ritualId }?.done
    val readIds = checklist.filter { it.done && it.itemId.startsWith("story_read:") }
        .map { it.itemId.removePrefix("story_read:") }.toSet()
    val savedIds = savedTopics.map { it.topicId }.toSet()

    val fruitSize = fruitSizeForWeek(contentWeek)
    val lens = SizeLens.fromKey(env.profile.sizeGuideLens)
    val daysLeft = PregnancyCalendar.daysLeft(PregnancyMath.lmpFromDueDate(due), today)
    val takenToday = supplements.firstOrNull { it.dateEpochDay == today.toEpochDay() }?.taken
    val topTodo = weeklyTodosForWeek(contentWeek).firstOrNull()
    val topTodoAdded = topTodo != null && todoItems.any { it.templateKey == topTodo.key }

    val todayMood = journalEntries.firstOrNull {
        it.dateEpochDay == today.toEpochDay() && it.type == JournalType.MOOD
    }
    val moodOptions = listOf(
        Triple(JournalSubtype.CALM, "शांत", "Rested"),
        Triple(JournalSubtype.HAPPY, "ख़ुश", "Tender"),
        Triple(JournalSubtype.TIRED, "थकान", "Tired"),
        Triple(JournalSubtype.ANXIOUS, "असहज", "Unwell"),
    )

    var showBabyArt by rememberSaveable { mutableStateOf(false) }
    var showSizeSheet by rememberSaveable { mutableStateOf(false) }
    var showMoodNoteSheet by rememberSaveable { mutableStateOf(false) }
    val reduced = rememberReducedMotion()
    val storyPreviewDecks = storyDecksForStage(contentWeek, postpartum = false).take(5)

    if (showSizeSheet && fruitSize != null) {
        BabySizeBottomSheet(
            env = env,
            week = displayWeek,
            fruitSize = fruitSize,
            guide = guide,
            onDismiss = { showSizeSheet = false },
        )
    }
    if (showMoodNoteSheet && todayMood != null) {
        val label = moodOptions.firstOrNull { it.first == todayMood.subtype }
            ?.let { env.primary(it.second, it.third) }
            ?: env.primary("आज", "Today")
        QuickMoodNoteSheet(
            env = env,
            moodLabel = label,
            moodSubtype = todayMood.subtype,
            existingEntry = todayMood,
            onDismiss = { showMoodNoteSheet = false },
        )
    }

    LaunchedEffect(dayOfPregnancy, contentWeek, env.profile.dueDateEpochDay) {
        if (env.profile.dueDate == null || env.profile.demoMode) return@LaunchedEffect
        val paths = withContext(Dispatchers.IO) {
            BloomMediaPolicy.gestationalPrefetchPaths(
                currentDay = dayOfPregnancy,
                bellyCurrentWeek = RichResourceCatalogs.weekExtrasFor(env.context, contentWeek)?.bellyImage,
                bellyNextWeek = RichResourceCatalogs.weekExtrasFor(env.context, contentWeek + 1)?.bellyImage,
                babySizeCurrentWeek = RichResourceCatalogs.fruitPhotoAssetForWeek(contentWeek),
                babySizeNextWeek = RichResourceCatalogs.fruitPhotoAssetForWeek(contentWeek + 1),
            )
        }
        BloomMedia.prefetch(env.context, paths)
    }

    val scrollState = rememberScrollState()
    ReselectScrollEffect(env.reselectTick, scrollState)
    val scheme = MaterialTheme.colorScheme
    val hour = LocalTime.now().hour
    val weeksLeft = (daysLeft / 7).coerceAtLeast(0)
    val dueLine = when {
        daysLeft > 0 -> env.primary(
            "संभावित ${env.fmtDateShort(due)} · $daysLeft दिन बाकी",
            "Due ${env.fmtDateShort(due)} · ${if (weeksLeft > 0) "$weeksLeft weeks" else "$daysLeft days"} left",
        )
        daysLeft == 0L -> env.primary("आज संभावित तारीख़ है", "Due date is today")
        else -> env.primary("संभावित तारीख़ निकल गई", "Past estimated due date")
    }

    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(scrollState).padding(horizontal = 20.dp)
    ) {
        TodayHeader(
            env = env,
            headline = greetingForHour(env, hour),
            eyebrow = env.primary(
                "तिमाही $trimester · दिन $dayOfPregnancy",
                "Trimester $trimester · Day $dayOfPregnancy",
            ),
            onOpenMenu = onOpenMenu,
            onListen = {
                env.speak(
                    "सप्ताह $displayWeek। ${guide.babySizeHi}। ${guide.babyHi} ${guide.bodyHi}",
                    "Week $displayWeek. ${guide.babySizeEn}. ${guide.babyEn} ${guide.bodyEn}",
                )
            },
        )
        if (env.profile.demoMode) {
            Spacer(Modifier.height(10.dp))
            DemoBanner(env)
        }
        Spacer(Modifier.height(14.dp))

        // Luminous Hero Card: Bloom Ring <-> Baby Illustration + Size Popup Trigger
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = scheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, scheme.outlineVariant),
        ) {
            Column(
                Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        env.primary("सप्ताह $displayWeek", "Week $displayWeek"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.primary,
                    )
                    Surface(
                        shape = RoundedCornerShape(BloomRadii.pill),
                        color = scheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, scheme.outlineVariant),
                    ) {
                        Row(Modifier.padding(2.dp)) {
                            listOf(false to env.primary("चक्र", "Ring"), true to env.primary("शिशु", "Baby"))
                                .forEach { (isBaby, label) ->
                                    val active = showBabyArt == isBaby
                                    Surface(
                                        modifier = Modifier
                                            .heightIn(min = 28.dp)
                                            .bloomClickable { showBabyArt = isBaby },
                                        shape = RoundedCornerShape(BloomRadii.pill),
                                        color = if (active) scheme.surfaceContainerLowest else Color.Transparent,
                                    ) {
                                        Box(
                                            Modifier.padding(horizontal = 11.dp, vertical = 3.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (active) scheme.primary else scheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))

                AnimatedContent(
                    targetState = showBabyArt,
                    transitionSpec = {
                        if (reduced) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(BloomMotion.spec(BloomMotion.enterMs)) togetherWith fadeOut(BloomMotion.spec(BloomMotion.feedbackMs))
                    },
                    label = "todayHeroMode",
                ) { babyMode ->
                    if (!babyMode) {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            BloomRing(
                                currentWeek = displayWeek,
                                totalWeeks = 40,
                                size = 184.dp,
                                weeksWord = env.primary(
                                    "सप्ताह · दिन ${extraDays + 1}",
                                    "weeks · ${extraDays + 1} days",
                                ),
                                contentDescription = env.primary(
                                    "सप्ताह $displayWeek, कुल 40",
                                    "Week $displayWeek of 40",
                                ),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                dueLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .bloomClickable { env.navigate(Route.BabyStudio) },
                                shape = RoundedCornerShape(
                                    topStart = 120.dp, topEnd = 120.dp,
                                    bottomStart = 18.dp, bottomEnd = 18.dp,
                                ),
                                color = scheme.surfaceContainerLow,
                            ) {
                                BloomMediaImage(
                                    relativePath = "v2/heroes/week${contentWeek.toString().padStart(2, '0')}.webp",
                                    tier = MediaTier.Cdn,
                                    contentDescription = env.primary(
                                        "आज के शिशु का चित्र, सप्ताह $displayWeek",
                                        "Today's baby illustration, week $displayWeek",
                                    ),
                                    contentScale = ContentScale.Crop,
                                    maxDimensionPx = 960,
                                    modifier = Modifier.fillMaxSize(),
                                    fallback = {
                                        BloomMediaImage(
                                            relativePath = "weeks/week_${contentWeek.coerceIn(2, 42)}.webp",
                                            tier = MediaTier.Core,
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            maxDimensionPx = 800,
                                            modifier = Modifier.fillMaxSize().padding(14.dp),
                                            fallback = {
                                                BloomHeroVisual(
                                                    modifier = Modifier.fillMaxWidth()
                                                        .padding(horizontal = 24.dp, vertical = 10.dp),
                                                    variant = env.profile.heroSkinTone,
                                                )
                                            },
                                        )
                                    },
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                dueLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                // Tinted inner size footer strip -> opens BabySizeBottomSheet popup!
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bloomClickable {
                            if (fruitSize != null) showSizeSheet = true
                            else env.openWeek(contentWeek)
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = scheme.surfaceContainerLow,
                ) {
                    Row(
                        Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (fruitSize != null) {
                            SizeImageHolder(env = env, fruitSize = fruitSize, lens = lens)
                        }
                        Column(Modifier.weight(1f)) {
                            if (fruitSize != null) {
                                val phrase = if (env.hindi) sizeComparisonPhraseHi(fruitSize, lens)
                                else sizeComparisonPhraseEn(fruitSize, lens)
                                val dims = listOfNotNull(
                                    weightLabel(fruitSize, env.profile.weightUnit == "lb"),
                                    lengthLabel(fruitSize, env.profile.lengthUnit == "in"),
                                ).joinToString(" · ")
                                Text(
                                    if (dims.isNotEmpty()) "$phrase · $dims" else phrase,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = scheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                env.primary(guide.babySizeHi, guide.babySizeEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            MaaIcons.ChevronRight,
                            contentDescription = env.primary("आकार विवरण खोलें", "Open size details"),
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Quick mood check-in + optional 1-sentence reflection popup trigger
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                env.primary("आज कैसा महसूस हो रहा है?", "How are you feeling today?"),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            if (todayMood != null) {
                Text(
                    if (todayMood.details.isNotBlank()) env.primary("नोट बदलें", "Edit note")
                    else env.primary("+ नोट लिखें", "+ Add note"),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary,
                    modifier = Modifier.bloomClickable { showMoodNoteSheet = true },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            moodOptions.forEach { (subtype, hi, en) ->
                val isSelected = todayMood?.subtype == subtype
                BloomPillChip(
                    label = env.primary(hi, en),
                    selected = isSelected,
                    usePrimaryFill = false,
                    onClick = {
                        env.scope.launch {
                            val now = System.currentTimeMillis()
                            if (todayMood != null) {
                                env.journalDao.update(
                                    todayMood.copy(subtype = subtype, updatedEpochMs = now)
                                )
                            } else {
                                env.journalDao.insert(
                                    JournalEntry(
                                        dateEpochDay = today.toEpochDay(),
                                        name = env.primary(hi, en),
                                        type = JournalType.MOOD,
                                        subtype = subtype,
                                        createdEpochMs = now,
                                        updatedEpochMs = now,
                                    )
                                )
                            }
                        }
                    },
                )
            }
        }
        if (todayMood?.subtype == JournalSubtype.ANXIOUS || todayMood?.subtype == JournalSubtype.SAD) {
            Spacer(Modifier.height(10.dp))
            GentleSupportCard(env, dismissiblePerDay = true)
        }
        Spacer(Modifier.height(22.dp))

        // Quick Reads tap-to-read horizontal carousel
        SectionHeader(
            title = env.primary("छोटे कार्ड · तुरंत पढ़ें", "Quick reads"),
            actionLabel = env.primary("सभी देखें →", "All reads →"),
            onAction = { env.navigate(Route.Learn) },
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            storyPreviewDecks.forEach { deck ->
                StoryDeckCompactCard(
                    env = env,
                    deck = deck,
                    isRead = deck.id in readIds,
                    isSaved = storySaveId(deck.id) in savedIds,
                    onClick = { env.openStory(deck) },
                    modifier = Modifier.width(156.dp),
                )
            }
        }
        Spacer(Modifier.height(22.dp))

        // Today's Gentle Care card
        BloomCard(corner = 24) {
            Text(
                env.primary("आज की शांत देखभाल", "Today's gentle care"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = scheme.primary,
            )
            Spacer(Modifier.height(6.dp))

            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BloomCheckCircle(
                    checked = ritualState == true,
                    contentDescription = env.primary(guide.careActionHi, guide.careActionEn),
                    onToggle = {
                        env.scope.launch {
                            env.dao.upsertChecklist(
                                ChecklistState(ritualId, ritualState != true, System.currentTimeMillis())
                            )
                        }
                    },
                )
                Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        env.primary(guide.careActionHi, guide.careActionEn),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                    )
                    Text(
                        env.primary("आज का छोटा कदम", "Today's gentle ritual"),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (ritualState == true) {
                    StatusPill(env.primary("हो गया", "Done"), tone = PillTone.Sage)
                } else {
                    Surface(
                        modifier = Modifier.bloomClickable {
                            env.scope.launch {
                                env.dao.upsertChecklist(
                                    ChecklistState(ritualId, false, System.currentTimeMillis())
                                )
                            }
                        },
                        shape = RoundedCornerShape(BloomRadii.pill),
                        color = scheme.surfaceContainerLow,
                    ) {
                        Text(
                            env.primary("बाद में", "Later"),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = scheme.outlineVariant)
            Spacer(Modifier.height(4.dp))

            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BloomCheckCircle(
                    checked = takenToday == true,
                    contentDescription = env.primary("आयरन की गोली", "Iron tablet"),
                    onToggle = {
                        env.scope.launch {
                            env.dao.upsertSupplement(
                                SupplementLog(
                                    today.toEpochDay(),
                                    taken = takenToday != true,
                                    updatedEpochMs = System.currentTimeMillis(),
                                )
                            )
                        }
                    },
                )
                Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        env.primary("आयरन / प्रीनेटल गोली", "Iron / prenatal vitamin"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    if (takenToday == true) {
                        Text(
                            env.primary("आज ले ली", "Taken today"),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.secondary,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    if (takenToday == true) env.primary("ले ली", "Taken")
                    else env.primary("बाकी", "Not yet"),
                    tone = if (takenToday == true) PillTone.Sage else PillTone.Neutral,
                )
            }

            if (topTodo != null && topTodoAdded) {
                Spacer(Modifier.height(4.dp))
                HorizontalDivider(color = scheme.outlineVariant)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("इस सप्ताह", "This week"),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.tertiary,
                        )
                        Text(
                            env.primary(topTodo.labelHi, topTodo.labelEn),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(env.primary("सूची में", "In list"), tone = PillTone.Sage)
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        // Next visit accent-bar card with cleanly aligned internal footer link
        val visitDate = nextUserApt?.date ?: nextAnc
        val daysUntilVisit = visitDate?.let { ChronoUnit.DAYS.between(today, it) }
        val visitKicker = when {
            daysUntilVisit == null -> env.primary("अगली जाँच", "Next visit")
            daysUntilVisit == 0L -> env.primary("आज · अगली जाँच", "Today · Next visit")
            daysUntilVisit == 1L -> env.primary("कल · अगली जाँच", "Tomorrow · Next visit")
            daysUntilVisit > 1L -> env.primary("$daysUntilVisit दिन में · अगली जाँच", "In $daysUntilVisit days · Next visit")
            else -> env.primary("अगली जाँच", "Next visit")
        }
        val visitTitle = nextUserApt?.title ?: env.primary("दाई या डॉक्टर से जाँच", "Midwife or doctor visit")
        val dateText = visitDate?.let { env.fmtDateShort(it) }
            ?: env.primary("तारीख़ पूछें", "Ask your clinic")
        val placeText = nextUserApt?.place?.takeIf { it.isNotBlank() }
            ?: env.profile.facilityName.ifBlank { env.primary("क्लीनिक या अस्पताल", "Clinic or hospital") }

        BloomAccentCard(
            accentColor = scheme.primary,
            corner = 24,
            onClick = {
                env.navigate(if (nextUserApt != null) Route.Appointments else Route.AncPlanner)
            },
            footer = {
                Row(
                    Modifier.fillMaxWidth().bloomClickable { env.navigate(Route.Questions) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        env.primary("जाँच के सवाल तैयार करें", "Prepare questions for visit"),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.primary,
                    )
                    Icon(
                        MaaIcons.ChevronRight,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            },
        ) {
            Text(
                visitKicker,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.primary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                visitTitle,
                fontFamily = BloomSerifFamily,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "$dateText · $placeText",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(14.dp))

        // Clinical 1-tap trackers
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickShortcutChip(
                label = env.primary("हलचल गिनें", "Count kicks"),
                icon = MaaIcons.Kick,
                onClick = { env.navigate(Route.Movement) },
                modifier = Modifier.weight(1f),
            )
            QuickShortcutChip(
                label = env.primary("प्रसव दर्द", "Contractions"),
                icon = MaaIcons.Contraction,
                onClick = { env.navigate(Route.Contractions) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(16.dp))

        QuietRow(
            title = env.primary("शिशु स्टूडियो", "Baby studio"),
            subtitle = env.primary("आकार, विकास और दृश्य तुलना", "Size, anatomy, and visual guide"),
            icon = MaaIcons.Care,
            onClick = { env.navigate(Route.BabyStudio) },
        )
        QuietRow(
            title = env.primary("आज का खाना", "Food today"),
            icon = MaaIcons.Meal,
            onClick = { env.navigate(Route.MealPlans) },
        )
        QuietRow(
            title = env.primary("साथी के लिए एक काम", "One task for your partner"),
            icon = MaaIcons.Partner,
            onClick = { env.navigate(Route.Partner) },
            showDivider = false,
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun TodayAddDateBody(
    env: AppEnv,
    padding: androidx.compose.foundation.layout.PaddingValues,
    onOpenMenu: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        TodayHeader(
            env = env,
            headline = env.primary("अपनी तारीख़ दें", "Add your date"),
            eyebrow = env.fmtDateShort(LocalDate.now()),
            onOpenMenu = onOpenMenu,
        )
        Spacer(Modifier.height(14.dp))
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
            Text(
                env.primary(
                    "सप्ताह, आकार और जाँच के लिए आपकी संभावित तारीख़ चाहिए। कुछ भी अनुमान से नहीं दिखेगा।",
                    "Your week, size and check-ups need your due date. Nothing here is guessed.",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(14.dp))
            MaaPrimaryButton(
                textHindi = env.primary("तारीख़ दें", "Add due date"),
                icon = MaaIcons.Calendar,
                onClick = { env.navigate(Route.OnboardingDate) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TodayPostpartumBody(
    env: AppEnv,
    padding: androidx.compose.foundation.layout.PaddingValues,
    onOpenMenu: () -> Unit,
) {
    val today = LocalDate.now()
    val days = postpartumDays(env.profile, today) ?: 0L
    val ageText = when {
        days == 0L -> env.primary("आज जन्म हुआ", "Born today")
        days == 1L -> env.primary("1 दिन का", "1 day old")
        days < 14L -> env.primary("$days दिन का", "$days days old")
        else -> env.primary("${days / 7} सप्ताह का", "${days / 7} weeks old")
    }
    val headline = if (env.profile.babyName.isNotBlank()) env.profile.babyName
    else env.primary("आपका शिशु", "Your baby")
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val readIds = checklist.filter { it.done && it.itemId.startsWith("story_read:") }
        .map { it.itemId.removePrefix("story_read:") }.toSet()
    val ppDecks = storyDecksForStage(week = null, postpartum = true)

    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        TodayHeader(
            env = env,
            headline = headline,
            eyebrow = "$ageText · ${env.fmtDateShort(today)}",
            onOpenMenu = onOpenMenu,
        )
        Spacer(Modifier.height(14.dp))

        BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 24) {
            Text(
                env.primary(
                    "आराम, पानी, घर का खाना, शिशु के साथ शांत समय।",
                    "Rest, water, home food, quiet time with your baby.",
                ),
                fontFamily = BloomSerifFamily,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(12.dp))
            MaaPrimaryButton(
                textHindi = env.primary("जन्म विवरण", "Birth details"),
                icon = MaaIcons.Care,
                onClick = { env.navigate(Route.Lifecycle) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(20.dp))

        SectionHeader(
            title = env.primary("छोटे कार्ड", "Quick reads"),
            actionLabel = env.primary("सभी देखें →", "All reads →"),
            onAction = { env.navigate(Route.Learn) },
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ppDecks.forEach { deck ->
                StoryDeckCompactCard(
                    env = env,
                    deck = deck,
                    isRead = deck.id in readIds,
                    onClick = { env.openStory(deck) },
                    modifier = Modifier.width(156.dp),
                )
            }
        }
        Spacer(Modifier.height(18.dp))

        QuietRow(
            title = env.primary("स्तनपान की मुद्राएँ", "Breastfeeding holds"),
            subtitle = env.primary("आरामदायक लैच, सरल चरण", "Comfortable latch, simple steps"),
            icon = MaaIcons.Care,
            onClick = { env.navigate(Route.IllustratedGuides) },
        )
        QuietRow(
            title = env.primary("शिशु की पहली फ़ोटो", "Baby's first photo"),
            subtitle = env.primary("केवल इस फ़ोन पर", "Only on this phone"),
            icon = MaaIcons.Camera,
            onClick = { env.navigate(Route.Bump) },
        )
        QuietRow(
            title = env.primary("डायरी", "Journal"),
            subtitle = env.primary("पल और मन की बात", "Moments and how you feel"),
            icon = MaaIcons.Journal,
            onClick = { env.navigate(Route.Journal) },
        )
        QuietRow(
            title = env.primary("नवजात सवाल-जवाब", "Newborn FAQs"),
            subtitle = env.primary("नींद, गर्भनाल, उबार", "Sleep, cord care, healing"),
            icon = MaaIcons.Learn,
            onClick = { env.navigate(Route.FaqHub) },
        )
        QuietRow(
            title = env.primary("ख़तरे के लक्षण", "Warning signs"),
            subtitle = env.primary(
                "तेज़ ख़ून, बुख़ार, तेज़ दर्द या गहरी उदासी में तुरंत मदद लें",
                "Get care promptly for heavy bleeding, fever, severe pain, or lasting low mood",
            ),
            icon = MaaIcons.Warning,
            onClick = { env.navigate(Route.Danger) },
            showDivider = false,
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun TodayPausedOrLossBody(
    env: AppEnv,
    padding: androidx.compose.foundation.layout.PaddingValues,
    onOpenMenu: () -> Unit,
) {
    val isLoss = env.profile.pausedReason == Lifecycle.PAUSE_LOSS
    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        TodayHeader(
            env = env,
            headline = if (isLoss) env.primary("हम आपके साथ हैं", "We are here with you")
            else env.primary("ट्रैकिंग रुकी है", "Tracking is paused"),
            eyebrow = env.fmtDateShort(LocalDate.now()),
            onOpenMenu = onOpenMenu,
        )
        Spacer(Modifier.height(14.dp))

        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
            Text(
                if (isLoss) env.primary(
                    "हमें बहुत खेद है। सप्ताह, गिनती और संदेश बंद हैं। कोई जल्दी नहीं।",
                    "We are so sorry for your loss. Weeks, countdowns, and reminders are off. No hurry.",
                ) else env.primary(
                    "आपकी जानकारी इसी फ़ोन में है। संदेश बंद हैं।",
                    "Your notes stay on this phone. Reminders are off.",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(14.dp))
            MaaPrimaryButton(
                textHindi = env.primary("यात्रा के विकल्प", "Journey options"),
                icon = MaaIcons.Leaf,
                onClick = { env.navigate(Route.Lifecycle) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))

        QuietRow(
            title = env.primary("निजी डायरी", "Private journal"),
            subtitle = env.primary("केवल इस फ़ोन पर", "Only on this phone"),
            icon = MaaIcons.Journal,
            onClick = { env.navigate(Route.Journal) },
        )
        QuietRow(
            title = env.primary("उबार और तुरंत मदद", "Recovery and urgent help"),
            subtitle = env.primary(
                "अधिक ख़ून, बुख़ार, तेज़ दर्द या चक्कर में तुरंत चिकित्सक से मिलें",
                "Get medical care right away for heavy bleeding, fever, strong pain, or faintness",
            ),
            icon = MaaIcons.Warning,
            onClick = { env.navigate(Route.Danger) },
            showDivider = false,
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun QuickShortcutChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SizeImageHolder(
    env: AppEnv,
    fruitSize: FruitSize,
    lens: SizeLens,
) {
    val description = when (lens) {
        SizeLens.Fruit -> env.primary(
            "सप्ताह ${fruitSize.week} का फल चित्र: ${fruitSize.fruitHi}",
            "Week ${fruitSize.week} fruit size: ${fruitSize.fruitEn}",
        )
        SizeLens.Sweet -> env.primary("मिठाई आकार तुलना", "Sweets comparison")
        SizeLens.Animal -> env.primary("जीव आकार तुलना", "Animals comparison")
    }
    Surface(
        modifier = Modifier
            .size(54.dp)
            .semantics { contentDescription = description },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        if (lens == SizeLens.Fruit) {
            BloomMediaImage(
                relativePath = RichResourceCatalogs
                    .fruitPhotoAssetForWeek(fruitSize.week).orEmpty(),
                tier = MediaTier.Cdn,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                maxDimensionPx = 480,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BloomMediaPlaceholder(Modifier.fillMaxSize())
                Icon(
                    imageVector = if (lens == SizeLens.Sweet) MaaIcons.Meal else MaaIcons.Leaf,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
