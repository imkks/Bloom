package com.maasaathi.app.feature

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.maasaathi.app.content.SizeLens
import com.maasaathi.app.content.dailyCardForDate
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.lengthKindEn
import com.maasaathi.app.content.lengthKindHi
import com.maasaathi.app.content.lengthLabel
import com.maasaathi.app.content.quickTipsForWeek
import com.maasaathi.app.content.sizeComparisonPhraseEn
import com.maasaathi.app.content.sizeComparisonPhraseHi
import com.maasaathi.app.content.weekGuides
import com.maasaathi.app.content.weeklyTodosForWeek
import com.maasaathi.app.content.weightLabel
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PregnancyCalendar
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SupplementLog
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.data.postpartumDays
import com.maasaathi.app.data.upcomingAppointments
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomRing
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenCircleButton
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

/**
 * Today: life-stage adaptive home studio.
 *  - Active pregnancy: clean de-duplicated header, asymmetric Bloom ring +
 *    Baby Studio preview, unified Today's Rhythm (ritual + iron + weekly task),
 *    3-lens size card, 1-tap tracker shortcuts, swipeable Quick Tips, next
 *    appointment, and calm quiet rows.
 *  - Postpartum: baby age, gentle recovery & feeding guidance, first photo,
 *    journal, and postnatal warning signs (no pregnancy countdowns).
 *  - Paused / Loss: strictly fenced — zero baby-size, fetus, or countdown
 *    cards; calm support, journal, and user-paced journey controls.
 */
@Composable
fun TodayScreen(env: AppEnv) {
    val stage = lifecycleOf(env.profile)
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
            Lifecycle.POSTPARTUM -> TodayPostpartumBody(env, padding)
            Lifecycle.PAUSED -> TodayPausedOrLossBody(env, padding)
            else -> TodayActivePregnancyBody(env, padding)
        }
    }
}

@Composable
private fun TodayGreetingHeader(
    env: AppEnv,
    headline: String,
    subtitle: String,
    onListen: (() -> Unit)? = null,
) {
    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            val hour = LocalTime.now().hour
            val greeting = when {
                hour < 12 -> env.primary("सुप्रभात", "Good morning")
                hour < 17 -> env.primary("नमस्ते", "Good afternoon")
                else -> env.primary("शुभ संध्या", "Good evening")
            }
            Text(
                if (env.profile.name.isNotBlank()) "$greeting, ${env.profile.name}" else greeting,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(headline, style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            OfflineLine(
                text = env.primary("इस फ़ोन में सुरक्षित · ऑफ़लाइन", "Saved on this phone · Offline"),
            )
        }
        if (onListen != null) {
            ListenCircleButton(
                onClick = onListen,
                contentDescription = env.primary("सुनें", "Listen"),
            )
        }
        IconButton(
            onClick = { env.navigate(Route.Settings) },
            modifier = Modifier.size(56.dp),
        ) {
            Icon(
                MaaIcons.Settings,
                contentDescription = env.primary("सेटिंग", "Settings"),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun TodayActivePregnancyBody(
    env: AppEnv,
    padding: androidx.compose.foundation.layout.PaddingValues,
) {
    val today = LocalDate.now()
    val due = env.profile.dueDate ?: today.plusWeeks(16)
    val (_, days) = PregnancyMath.gestationalAge(due, today)
    val displayWeek = PregnancyMath.weekForDisplay(due, today)
    val contentWeek = PregnancyMath.contentWeek(due, today)
    val guide = weekGuides.firstOrNull { it.week == contentWeek } ?: weekGuides.last()
    val nextAnc = PregnancyMath.nextAncContact(due, today)
    val supplements by env.dao.supplements().collectAsState(initial = emptyList())
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val myAppointments by env.appointmentDao.appointments().collectAsState(initial = emptyList())
    val nextUserApt = upcomingAppointments(myAppointments, today).firstOrNull()
    val ritualId = "ritual:" + today.toEpochDay()
    val ritualState = checklist.firstOrNull { it.itemId == ritualId }?.done
    val fruitSize = fruitSizeForWeek(contentWeek)
    val lens = SizeLens.fromKey(env.profile.sizeGuideLens)
    val dailyCard = dailyCardForDate(due, today)
    val daysLeft = PregnancyCalendar.daysLeft(PregnancyMath.lmpFromDueDate(due), today)
    val takenToday = supplements.firstOrNull { it.dateEpochDay == today.toEpochDay() }?.taken
    val weeksToGo = (40 - displayWeek).coerceAtLeast(0)
    val weekTodos = weeklyTodosForWeek(contentWeek)
    val topTodo = weekTodos.firstOrNull()
    val quickTips = quickTipsForWeek(contentWeek)

    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        TodayGreetingHeader(
            env = env,
            headline = env.primary(
                "सप्ताह $displayWeek, दिन ${days + 1}",
                "Week $displayWeek, day ${days + 1}",
            ),
            subtitle = env.fmtDateShort(today) + " · " + env.primary(
                "महीना ${PregnancyCalendar.monthForWeek(displayWeek)}",
                "Month ${PregnancyCalendar.monthForWeek(displayWeek)}",
            ),
            onListen = {
                env.speak(
                    "सप्ताह $displayWeek। ${guide.babySizeHi}। ${guide.babyHi} ${guide.bodyHi}",
                    "Week $displayWeek. ${guide.babySizeEn}. ${guide.babyEn} ${guide.bodyEn}",
                )
            },
        )
        if (env.profile.demoMode) {
            Spacer(Modifier.height(14.dp))
            DemoBanner(env)
        }
        Spacer(Modifier.height(18.dp))

        // Asymmetric hero: Bloom ring left, interactive Baby Studio / portrait arch right
        Box(Modifier.fillMaxWidth()) {
            Surface(
                onClick = { env.navigate(Route.BabyStudio) },
                modifier = Modifier.fillMaxWidth(0.62f).align(Alignment.CenterEnd),
                shape = RoundedCornerShape(
                    topStart = 160.dp, topEnd = 160.dp,
                    bottomStart = 28.dp, bottomEnd = 28.dp,
                ),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BloomHeroVisual(
                        modifier = Modifier.fillMaxWidth().padding(6.dp),
                        variant = env.profile.heroSkinTone,
                    )
                    Text(
                        env.primary("शिशु स्टूडियो खोलें →", "Open Baby Studio →"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }
            BloomRing(
                currentWeek = displayWeek, totalWeeks = 40, size = 190.dp,
                weeksWord = env.primary("सप्ताह", "weeks"),
                contentDescription = env.primary(
                    "सप्ताह $displayWeek, कुल 40 सप्ताह",
                    "Week $displayWeek of 40",
                ),
                modifier = Modifier.align(Alignment.CenterStart)
                    .offset(y = 6.dp).zIndex(1f),
            )
        }
        Spacer(Modifier.height(14.dp))

        // Countdown pill
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.semantics {
                contentDescription = env.primary(
                    "संभावित तारीख़ ${env.fmtDateShort(due)}, $weeksToGo सप्ताह बाकी",
                    "Due ${env.fmtDateShort(due)}, $weeksToGo weeks to go",
                )
            },
        ) {
            Text(
                when {
                    daysLeft > 0 -> env.primary(
                        "संभावित तारीख़ ${env.fmtDateShort(due)} · $daysLeft दिन बाकी",
                        "Due ${env.fmtDateShort(due)} · $daysLeft days to go",
                    )
                    daysLeft == 0L -> env.primary(
                        "आज संभावित तारीख़ है — शिशु किसी भी दिन आ सकता है",
                        "Today is the due date — baby could arrive any day",
                    )
                    else -> env.primary(
                        "संभावित तारीख़ निकल गई — दाई या डॉक्टर के संपर्क में रहें",
                        "Past the due date — stay in touch with your midwife or doctor",
                    )
                },
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
        Spacer(Modifier.height(16.dp))

        // 1-Tap Quick Trackers strip
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickShortcutChip(
                label = env.primary("हलचल", "Kicks"),
                icon = MaaIcons.Kick,
                onClick = { env.navigate(Route.Movement) },
                modifier = Modifier.weight(1f),
            )
            QuickShortcutChip(
                label = env.primary("वज़न", "Weight"),
                icon = MaaIcons.Weight,
                onClick = { env.navigate(Route.Weight) },
                modifier = Modifier.weight(1f),
            )
            QuickShortcutChip(
                label = env.primary("डायरी", "Journal"),
                icon = MaaIcons.Journal,
                onClick = { env.navigate(Route.Journal) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(18.dp))

        // Unified "Today's Rhythm" card: gentle ritual + iron tablet + weekly task
        BloomCard(corner = 32) {
            Text(
                env.primary("आज की लय", "Today's rhythm"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                env.primary(guide.careActionHi, guide.careActionEn),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(12.dp))
            if (ritualState == true) {
                StatusPill(
                    env.primary("आज हो गया ✓ आराम भी देखभाल है", "Done today ✓ Rest is care too"),
                    tone = PillTone.Sage,
                )
                Spacer(Modifier.height(10.dp))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MaaPrimaryButton(
                    textHindi = env.primary("हो गया", "Done"),
                    icon = MaaIcons.Check,
                    onClick = {
                        env.scope.launch {
                            env.dao.upsertChecklist(
                                ChecklistState(ritualId, true, System.currentTimeMillis())
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                MaaSecondaryButton(
                    textHindi = env.primary("बाद में", "Later"),
                    onClick = {
                        env.scope.launch {
                            env.dao.upsertChecklist(
                                ChecklistState(ritualId, false, System.currentTimeMillis())
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(14.dp))

            // Compact prescribed iron supplement row
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    MaaIcons.Pill,
                    tone = if (takenToday == true) PillTone.Sage else PillTone.Neutral,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        env.primary("दी गई आयरन की गोली", "Prescribed iron tablet"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        when (takenToday) {
                            true -> env.primary("आज ले ली ✓", "Taken today ✓")
                            false -> env.primary("बाद में याद दिलाएँगे", "Marked for later")
                            null -> env.primary("सलाह के अनुसार", "As advised by your clinician")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilterChip(
                    selected = takenToday == true,
                    onClick = {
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
                    label = {
                        Text(
                            if (takenToday == true) env.primary("ले ली ✓", "Taken")
                            else env.primary("दर्ज करें", "Log"),
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            if (topTodo != null) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("इस सप्ताह का सुझाव काम", "Suggested this week"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                            env.primary(topTodo.labelHi, topTodo.labelEn),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    BloomOutlinedButton(
                        text = env.primary("सूची", "Lists"),
                        onClick = { env.navigate(Route.Lists) },
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // 3-Lens Baby Size & Baby Studio Card
        if (fruitSize != null) {
            val phrase = if (env.hindi) sizeComparisonPhraseHi(fruitSize, lens)
            else sizeComparisonPhraseEn(fruitSize, lens)
            val dims = listOfNotNull(
                lengthLabel(fruitSize, env.profile.lengthUnit == "in")?.let {
                    "$it " + if (env.hindi) lengthKindHi(fruitSize) else lengthKindEn(fruitSize)
                },
                weightLabel(fruitSize, env.profile.weightUnit == "lb"),
            ).joinToString(" · ")
            BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 30) {
                Text(
                    env.primary("इस सप्ताह आपका शिशु", "Your baby this week"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(6.dp))
                Text(phrase, style = MaterialTheme.typography.titleLarge)
                if (dims.isNotEmpty()) {
                    Text(
                        (if (env.hindi) "लगभग " else "About ") + dims,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(env.primary(guide.babyHi, guide.babyEn), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SizeLens.entries.forEach { option ->
                        FilterChip(
                            selected = lens == option,
                            onClick = { env.updateProfile { it.copy(sizeGuideLens = option.key) } },
                            label = { Text(env.primary(option.labelHi, option.labelEn)) },
                            modifier = Modifier.weight(1f).height(48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BloomOutlinedButton(
                        text = env.primary("शिशु स्टूडियो", "Baby studio"),
                        onClick = { env.navigate(Route.BabyStudio) },
                        modifier = Modifier.weight(1f),
                    )
                    BloomOutlinedButton(
                        text = env.primary("सप्ताह पढ़ें", "Week guide"),
                        onClick = { env.openWeek(contentWeek) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        // Swipeable Quick Tips Strip
        SectionHeader(
            title = env.primary("इस सप्ताह के त्वरित सुझाव", "Weekly quick tips"),
            actionLabel = env.primary("सभी देखें", "See all"),
            onAction = { env.navigate(Route.QuickTips) },
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            quickTips.take(4).forEach { tip ->
                BloomCard(
                    modifier = Modifier.width(268.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    corner = 24,
                    onClick = { env.navigate(Route.QuickTips) },
                ) {
                    StatusPill(
                        env.primary(tip.theme.labelHi, tip.theme.labelEn),
                        tone = PillTone.Apricot,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        env.primary(tip.textHi, tip.textEn),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 4,
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        // Daily card (like / save / share)
        Text(
            env.primary("आज का कार्ड", "Today's card"),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(10.dp))
        WeekCardView(env, dailyCard, tone = PillTone.Apricot)
        Spacer(Modifier.height(16.dp))

        // Next appointment — merges user-created appointment when available
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(MaaIcons.Calendar, tone = PillTone.Apricot)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (nextUserApt != null) nextUserApt.title
                        else env.primary("अगली जाँच", "Next appointment"),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    val dateText = nextUserApt?.let { env.fmtDate(it.date) }
                        ?: nextAnc?.let { env.fmtDate(it) }
                        ?: env.primary("अपनी दाई या डॉक्टर से तारीख़ पूछें", "Ask your midwife or doctor for the date")
                    val placeText = nextUserApt?.place?.takeIf { it.isNotBlank() }
                        ?: env.profile.facilityName.ifBlank {
                            env.primary("क्लीनिक या अस्पताल", "Clinic or hospital")
                        }
                    Text(
                        "$dateText · $placeText",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            MaaSecondaryButton(
                textHindi = env.primary("देखभाल और सवाल देखें", "Prepare & questions"),
                icon = MaaIcons.Prepare,
                onClick = {
                    env.navigate(if (nextUserApt != null) Route.Appointments else Route.AncPlanner)
                },
            )
        }
        Spacer(Modifier.height(22.dp))

        SectionHeader(env.primary("और आज के लिए", "Also today"))
        QuietRow(
            title = env.primary("इस सप्ताह आपका शरीर", "Your body this week"),
            subtitle = env.primary(guide.bodyHi, guide.bodyEn),
            icon = MaaIcons.Leaf,
            onClick = { env.openWeek(contentWeek) },
        )
        QuietRow(
            title = env.primary("आपके साथी के लिए एक काम", "One task for your birth partner"),
            subtitle = env.primary(guide.familyTaskHi, guide.familyTaskEn),
            icon = MaaIcons.Partner,
            onClick = { env.navigate(Route.Partner) },
        )
        QuietRow(
            title = env.primary("डॉक्टर / परिवार के लिए सारांश", "Summary for doctor / family"),
            subtitle = env.primary(
                "जाँच पर दिखाने के लिए — जन्म योजना और सवालों सहित।",
                "Ready for check-ups — includes your birth plan and questions.",
            ),
            icon = MaaIcons.Journal,
            onClick = { env.navigate(Route.DoctorSummary) },
        )
        QuietRow(
            title = env.primary("खतरे के लक्षण पहचानें", "Know the signs that need care now"),
            subtitle = env.primary(
                "खून आए, तेज़ सिरदर्द हो या शिशु की हलचल कम लगे, तो इंतज़ार न करें।",
                "If there is bleeding, a severe headache, or your baby moves less, do not wait.",
            ),
            icon = MaaIcons.Warning,
            onClick = { env.navigate(Route.Danger) },
            showDivider = false,
        )
        Spacer(Modifier.height(20.dp))
    }
}

/**
 * Postpartum Today: replaces pregnancy weeks & fruit size with baby's age,
 * gentle recovery care, breastfeeding holds guide, first photos & journal.
 */
@Composable
private fun TodayPostpartumBody(
    env: AppEnv,
    padding: androidx.compose.foundation.layout.PaddingValues,
) {
    val today = LocalDate.now()
    val days = postpartumDays(env.profile, today) ?: 0L
    val ageText = when {
        days == 0L -> env.primary("आज जन्म हुआ", "Born today")
        days == 1L -> env.primary("1 दिन का", "1 day old")
        days < 14L -> env.primary("$days दिन का", "$days days old")
        else -> env.primary("${days / 7} सप्ताह का", "${days / 7} weeks old")
    }
    val headline = if (env.profile.babyName.isNotBlank()) {
        "${env.profile.babyName} · $ageText"
    } else {
        env.primary("आपका शिशु · $ageText", "Your baby · $ageText")
    }

    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        TodayGreetingHeader(
            env = env,
            headline = headline,
            subtitle = env.primary("प्रसव के बाद की देखभाल", "Postnatal & newborn care") +
                " · " + env.fmtDateShort(today),
        )
        Spacer(Modifier.height(20.dp))

        BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 32) {
            StatusPill(env.primary("बधाई हो", "Welcome little one"), tone = PillTone.Sage)
            Spacer(Modifier.height(10.dp))
            Text(
                env.primary(
                    "आराम, पानी, पौष्टिक घर का खाना और शिशु के साथ शांत समय — अभी यही सबसे ज़रूरी है।",
                    "Rest, water, warm home food, and unhurried time with your baby matter most right now.",
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(14.dp))
            MaaPrimaryButton(
                textHindi = env.primary("जन्म और शिशु विवरण देखें", "View birth details"),
                icon = MaaIcons.Care,
                onClick = { env.navigate(Route.Lifecycle) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(16.dp))

        QuietRow(
            title = env.primary("स्तनपान की मुद्राएँ गाइड", "Breastfeeding holds guide"),
            subtitle = env.primary("आरामदायक लैच और मुद्राओं के सरल चरण", "Practical step-by-step feeding holds"),
            icon = MaaIcons.Care,
            onClick = { env.navigate(Route.IllustratedGuides) },
        )
        QuietRow(
            title = env.primary("शिशु की पहली फ़ोटो", "Baby's first photo"),
            subtitle = env.primary("अपनी निजी फ़ोटो गैलरी में सहेजें", "Keep private memories on this phone"),
            icon = MaaIcons.Camera,
            onClick = { env.navigate(Route.Bump) },
        )
        QuietRow(
            title = env.primary("मेरी डायरी", "My journal"),
            subtitle = env.primary("इन शुरुआती दिनों के पल और मन की बात लिखें", "Note small moments and how you feel"),
            icon = MaaIcons.Journal,
            onClick = { env.navigate(Route.Journal) },
        )
        QuietRow(
            title = env.primary("नवजात और उबार सवाल-जवाब", "Newborn & recovery FAQs"),
            subtitle = env.primary("सुरक्षित नींद, गर्भनाल और प्रसव-बाद उबार", "Safe sleep, cord care, and postnatal healing"),
            icon = MaaIcons.Learn,
            onClick = { env.navigate(Route.FaqHub) },
        )
        QuietRow(
            title = env.primary("प्रसव के बाद ख़तरे के लक्षण", "Postnatal warning signs"),
            subtitle = env.primary("तेज़ ख़ून, बुख़ार, तेज़ दर्द या गहरी उदासी में तुरंत मदद लें", "Get care promptly for heavy bleeding, fever, severe pain, or lasting low mood"),
            icon = MaaIcons.Warning,
            onClick = { env.navigate(Route.Danger) },
            showDivider = false,
        )
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * Strictly fenced Today view when tracking is paused or after a pregnancy loss:
 * zero baby-size, fetus, or pregnancy countdown cards ever appear here.
 */
@Composable
private fun TodayPausedOrLossBody(
    env: AppEnv,
    padding: androidx.compose.foundation.layout.PaddingValues,
) {
    val isLoss = env.profile.pausedReason == Lifecycle.PAUSE_LOSS
    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        TodayGreetingHeader(
            env = env,
            headline = if (isLoss) env.primary("हम आपके साथ हैं", "We are here with you")
            else env.primary("ट्रैकिंग रुकी हुई है", "Tracking is paused"),
            subtitle = env.fmtDateShort(LocalDate.now()),
        )
        Spacer(Modifier.height(20.dp))

        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 32) {
            Text(
                if (isLoss) env.primary(
                    "हमें बहुत खेद है। कोई जल्दी नहीं, कोई दबाव नहीं। गर्भावस्था के सप्ताह और संदेश बंद कर दिए गए हैं। जब और जैसा ठीक लगे, आप अपनी गति से आगे बढ़ सकती हैं।",
                    "We are so sorry for your loss. Pregnancy weeks, countdowns, and reminders are turned off. Move forward only when and how it feels right to you.",
                ) else env.primary(
                    "आपकी जानकारी सुरक्षित है और याद-दिलाने वाले संदेश बंद हैं। जब मन करे, आप वहीं से शुरू कर सकती हैं।",
                    "Your notes remain safely on this phone and reminders are quiet. Resume whenever you wish.",
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(16.dp))
            MaaPrimaryButton(
                textHindi = env.primary("यात्रा के विकल्प देखें", "Open journey options"),
                icon = MaaIcons.Leaf,
                onClick = { env.navigate(Route.Lifecycle) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(16.dp))

        QuietRow(
            title = env.primary("मेरी निजी डायरी", "My private journal"),
            subtitle = env.primary("यदि मन करे तो अपने विचार लिखें — केवल इस फ़ोन पर", "Write privately if you wish — stored only on this phone"),
            icon = MaaIcons.Journal,
            onClick = { env.navigate(Route.Journal) },
        )
        QuietRow(
            title = env.primary("शारीरिक उबार और तुरंत मदद", "Physical recovery & urgent help"),
            subtitle = env.primary("अधिक ख़ून, बुख़ार, तेज़ दर्द या चक्कर में तुरंत चिकित्सक से मिलें", "Get medical care right away for heavy bleeding, fever, strong pain, or faintness"),
            icon = MaaIcons.Warning,
            onClick = { env.navigate(Route.Danger) },
            showDivider = false,
        )
        Spacer(Modifier.height(24.dp))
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
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.heightIn(min = 52.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}
