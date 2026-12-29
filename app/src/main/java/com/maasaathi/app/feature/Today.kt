package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.LIST_KIND_TODO
import com.maasaathi.app.content.FruitSize
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.SizeLens
import com.maasaathi.app.content.dailyCardForDate
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.lengthKindEn
import com.maasaathi.app.content.lengthKindHi
import com.maasaathi.app.content.lengthLabel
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
import com.maasaathi.app.ui.theme.BloomRadii
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomMedia
import com.maasaathi.app.ui.components.BloomMediaPolicy
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomMediaPlaceholder
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenCircleButton
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.ReselectScrollEffect
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Today — the glance. Image first, words under:
 *  - Active pregnancy: today's baby image large in place (downloaded once,
 *    then offline; bundled week image as fallback), week in the headline
 *    only, one primary action (week guide) directly under the hero,
 *    direct in-place actions (ritual, iron, weekly task), 1-tap trackers,
 *    next appointment with doctor questions one tap away, food today.
 *  - Postpartum: baby age, recovery, feeding, photo, journal, warning signs.
 *  - Paused / loss: fenced — no baby size, fetus, or countdown content.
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

/** Date small, headline large, listen only. Settings lives on the hub tabs. */
@Composable
private fun TodayHeader(
    env: AppEnv,
    headline: String,
    onListen: (() -> Unit)? = null,
) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Text(
                env.fmtDateShort(LocalDate.now()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(headline, style = MaterialTheme.typography.displayMedium)
        }
        if (onListen != null) {
            ListenCircleButton(
                onClick = onListen,
                contentDescription = env.primary("सुनें", "Listen"),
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
    val due = env.profile.dueDate
    if (due == null) {
        // No date, no guessed week: ask for the date instead of
        // inventing one (demo mode always carries its sample date).
        TodayAddDateBody(env, padding)
        return
    }
    val (completedWeeks, extraDays) = PregnancyMath.gestationalAge(due, today)
    val displayWeek = PregnancyMath.weekForDisplay(due, today)
    val contentWeek = PregnancyMath.contentWeek(due, today)
    val dayOfPregnancy = (completedWeeks * 7 + extraDays + 1).coerceIn(1, 294)
    val guide = weekGuides.firstOrNull { it.week == contentWeek } ?: weekGuides.last()
    val nextAnc = PregnancyMath.nextAncContact(due, today)
    val supplements by env.dao.supplements().collectAsState(initial = emptyList())
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val myAppointments by env.appointmentDao.appointments().collectAsState(initial = emptyList())
    val todoItems by env.listsDao.items(LIST_KIND_TODO).collectAsState(initial = emptyList())
    val nextUserApt = upcomingAppointments(myAppointments, today).firstOrNull()
    val ritualId = "ritual:" + today.toEpochDay()
    val ritualState = checklist.firstOrNull { it.itemId == ritualId }?.done
    val fruitSize = fruitSizeForWeek(contentWeek)
    val lens = SizeLens.fromKey(env.profile.sizeGuideLens)
    val dailyCard = dailyCardForDate(due, today)
    val daysLeft = PregnancyCalendar.daysLeft(PregnancyMath.lmpFromDueDate(due), today)
    val takenToday = supplements.firstOrNull { it.dateEpochDay == today.toEpochDay() }?.taken
    val topTodo = weeklyTodosForWeek(contentWeek).firstOrNull()
    val topTodoAdded = topTodo != null && todoItems.any { it.templateKey == topTodo.key }

    // Auto-download ahead: this/next week hero + current/next week belly
    // and baby-size images land in cache before they are shown. Only from
    // a real due date in active tracking — never a guessed week, never in
    // paused/loss (this body does not run there) or demo mode.
    LaunchedEffect(dayOfPregnancy, contentWeek, env.profile.dueDateEpochDay) {
        if (env.profile.dueDate == null || env.profile.demoMode) return@LaunchedEffect
        val paths = withContext(Dispatchers.IO) {
            BloomMediaPolicy.gestationalPrefetchPaths(
                currentDay = dayOfPregnancy,
                bellyCurrentWeek =
                    RichResourceCatalogs.weekExtrasFor(env.context, contentWeek)?.bellyImage,
                bellyNextWeek =
                    RichResourceCatalogs.weekExtrasFor(env.context, contentWeek + 1)?.bellyImage,
                babySizeCurrentWeek = RichResourceCatalogs.fruitPhotoAssetForWeek(contentWeek),
                babySizeNextWeek = RichResourceCatalogs.fruitPhotoAssetForWeek(contentWeek + 1),
            )
        }
        BloomMedia.prefetch(env.context, paths)
    }

    val scrollState = rememberScrollState()
    ReselectScrollEffect(env.reselectTick, scrollState)
    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(scrollState).padding(horizontal = 22.dp)
    ) {
        TodayHeader(
            env = env,
            headline = env.primary(
                "सप्ताह $displayWeek, दिन ${extraDays + 1}",
                "Week $displayWeek, day ${extraDays + 1}",
            ),
            onListen = {
                env.speak(
                    "सप्ताह $displayWeek। ${guide.babySizeHi}। ${guide.babyHi} ${guide.bodyHi}",
                    "Week $displayWeek. ${guide.babySizeEn}. ${guide.babyEn} ${guide.bodyEn}",
                )
            },
        )
        if (env.profile.demoMode) {
            Spacer(Modifier.height(12.dp))
            DemoBanner(env)
        }
        Spacer(Modifier.height(12.dp))

        // Hero: today's baby image in place (week lives in the headline).
        // Tap the image for Baby Studio — the one door, no duplicate buttons.
        Box(Modifier.fillMaxWidth()) {
            Surface(
                onClick = { env.navigate(Route.BabyStudio) },
                modifier = Modifier.fillMaxWidth().height(232.dp),
                shape = RoundedCornerShape(
                    topStart = 160.dp, topEnd = 160.dp,
                    bottomStart = 28.dp, bottomEnd = 28.dp,
                ),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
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
                        // Offline before first download: bundled week image,
                        // then the drawn hero. Never a blank hole.
                        BloomMediaImage(
                            relativePath = "weeks/week_${contentWeek.coerceIn(2, 42)}.webp", // bundled renders start at week 2
                            tier = MediaTier.Core,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            maxDimensionPx = 800,
                            modifier = Modifier.fillMaxSize().padding(18.dp),
                            fallback = {
                                BloomHeroVisual(
                                    modifier = Modifier.fillMaxWidth()
                                        .padding(horizontal = 28.dp, vertical = 10.dp),
                                    variant = env.profile.heroSkinTone,
                                )
                            },
                        )
                    },
                )
            }
            // The image is a door; label it so nobody has to guess.
            Surface(
                onClick = { env.navigate(Route.BabyStudio) },
                shape = RoundedCornerShape(BloomRadii.pill),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.align(Alignment.BottomEnd)
                    .offset(x = (-12).dp, y = (-12).dp)
                    .heightIn(min = 48.dp),
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        env.primary("शिशु स्टूडियो", "Baby studio"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        MaaIcons.ChevronRight, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        // Primary directly under the hero — above the fold, before size.
        MaaPrimaryButton(
            textHindi = env.primary("इस सप्ताह की गाइड पढ़ें", "Read this week's guide"),
            icon = MaaIcons.Learn,
            onClick = { env.openWeek(contentWeek) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        // Words under the image: size, numbers, due date. Nothing else.
        if (fruitSize != null) {
            val phrase = if (env.hindi) sizeComparisonPhraseHi(fruitSize, lens)
            else sizeComparisonPhraseEn(fruitSize, lens)
            val dims = listOfNotNull(
                lengthLabel(fruitSize, env.profile.lengthUnit == "in")?.let {
                    "$it " + if (env.hindi) lengthKindHi(fruitSize) else lengthKindEn(fruitSize)
                },
                weightLabel(fruitSize, env.profile.weightUnit == "lb"),
            ).joinToString(", ")
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SizeImageHolder(env = env, fruitSize = fruitSize, lens = lens)
                Column(Modifier.weight(1f)) {
                    Text(phrase, style = MaterialTheme.typography.titleLarge)
                    if (dims.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            (if (env.hindi) "लगभग " else "About ") + dims,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // One cycler, not three chips re-asked daily: tap to switch lens.
            FilterChip(
                selected = true,
                onClick = {
                    val next = SizeLens.entries[(lens.ordinal + 1) % SizeLens.entries.size]
                    env.updateProfile { it.copy(sizeGuideLens = next.key) }
                },
                label = {
                    Text(
                        env.primary("आकार: ", "Size as: ") +
                            env.primary(lens.labelHi, lens.labelEn) + " ›"
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            Spacer(Modifier.height(12.dp))
        }
        Text(
            when {
                daysLeft > 0 -> env.primary(
                    "संभावित तारीख़ ${env.fmtDateShort(due)}, $daysLeft दिन बाकी",
                    "Due ${env.fmtDateShort(due)}, $daysLeft days to go",
                )
                daysLeft == 0L -> env.primary(
                    "आज संभावित तारीख़ है",
                    "Due date is today",
                )
                else -> env.primary(
                    "संभावित तारीख़ निकल गई — दाई या डॉक्टर के संपर्क में रहें",
                    "Past the due date — stay in touch with your midwife or doctor",
                )
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(12.dp))

        // 1-tap clinical trackers only; Journal lives in its own tab/rows,
        // not as a third shortcut chip here.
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
                label = env.primary("दर्द", "Contractions"),
                icon = MaaIcons.Contraction,
                onClick = { env.navigate(Route.Contractions) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))

        // Today: one care action, iron, weekly task — all done in place.
        BloomCard(corner = 32) {
            Text(
                env.primary("आज", "Today"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                env.primary(guide.careActionHi, guide.careActionEn),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(10.dp))
            if (ritualState != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        if (ritualState == true) env.primary("हो गया", "Done")
                        else env.primary("बाद में", "Later"),
                        tone = if (ritualState == true) PillTone.Sage
                        else PillTone.Neutral,
                    )
                    Spacer(Modifier.width(8.dp))
                    BloomOutlinedButton(
                        text = env.primary(
                            if (ritualState == true) "बाद में करें" else "हो गया",
                            if (ritualState == true) "Move to later" else "Mark done",
                        ),
                        onClick = {
                            env.scope.launch {
                                env.dao.upsertChecklist(
                                    ChecklistState(
                                        ritualId, ritualState != true,
                                        System.currentTimeMillis(),
                                    )
                                )
                            }
                        },
                    )
                }
            } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MaaSecondaryButton(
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
                BloomOutlinedButton(
                    text = env.primary("बाद में", "Later"),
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
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    MaaIcons.Pill,
                    tone = if (takenToday == true) PillTone.Sage else PillTone.Neutral,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        env.primary("आयरन की गोली", "Iron tablet"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (takenToday != null) {
                        Text(
                            if (takenToday == true) env.primary("आज ले ली", "Taken today")
                            else env.primary("बाद में", "Later"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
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
                            if (takenToday == true) env.primary("ले ली", "Taken")
                            else env.primary("दर्ज करें", "Log"),
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            // Weekly task lives in Prepare/Lists; Today only reflects it
            // once added — no "+ Add" decision in the daily card.
            if (topTodo != null && topTodoAdded) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("इस सप्ताह", "This week"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                            env.primary(topTodo.labelHi, topTodo.labelEn),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(env.primary("सूची में", "In list"), tone = PillTone.Sage)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        // Next appointment: whole card is the one tap (care plan /
        // appointments); doctor questions is a quiet text link.
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
            Surface(
                onClick = {
                    env.navigate(
                        if (nextUserApt != null) Route.Appointments
                        else Route.AncPlanner
                    )
                },
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics {
                    contentDescription = if (nextUserApt != null) {
                        env.primary("मुलाक़ातें देखें", "See appointments")
                    } else {
                        env.primary("देखभाल योजना देखें", "See care plan")
                    }
                },
            ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(MaaIcons.Calendar, tone = PillTone.Apricot)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (nextUserApt != null) nextUserApt.title
                        else env.primary("अगली जाँच", "Next check-up"),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    val dateText = nextUserApt?.let { env.fmtDate(it.date) }
                        ?: nextAnc?.let { env.fmtDate(it) }
                        ?: env.primary("दाई या डॉक्टर से तारीख़ पूछें", "Ask your midwife or doctor")
                    val placeText = nextUserApt?.place?.takeIf { it.isNotBlank() }
                        ?: env.profile.facilityName.ifBlank {
                            env.primary("क्लीनिक या अस्पताल", "Clinic or hospital")
                        }
                    Text(
                        "$dateText, $placeText",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    MaaIcons.ChevronRight, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            }
            // Sibling of the card tap target, never nested inside it:
            // TalkBack reaches this link as its own stop.
            TextButton(
                onClick = { env.navigate(Route.Questions) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    env.primary("डॉक्टर के सवाल ›", "Doctor questions ›"),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        // Food today: one tap, no hunting through Learn.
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
        Spacer(Modifier.height(12.dp))

        Text(
            env.primary("आज का कार्ड", "Today's card"),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(8.dp))
        WeekCardView(env, dailyCard, tone = PillTone.Apricot)
        Spacer(Modifier.height(16.dp))
    }
}

/** No due date yet: one honest ask, no invented week/size/countdown. */
@Composable
private fun TodayAddDateBody(
    env: AppEnv,
    padding: androidx.compose.foundation.layout.PaddingValues,
) {
    Column(
        Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        TodayHeader(
            env = env,
            headline = env.primary("अपनी तारीख़ दें", "Add your date"),
        )
        Spacer(Modifier.height(12.dp))
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 32) {
            Text(
                env.primary(
                    "सप्ताह, आकार और जाँच के लिए आपकी संभावित तारीख़ चाहिए। कुछ भी अनुमान से नहीं दिखेगा।",
                    "Your week, size and check-ups need your due date. Nothing here is guessed.",
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(12.dp))
            MaaPrimaryButton(
                textHindi = env.primary("तारीख़ दें", "Add due date"),
                icon = MaaIcons.Calendar,
                onClick = { env.navigate(Route.OnboardingDate) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** Postpartum Today: baby's age, recovery, feeding, photo, journal, signs. */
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
        TodayHeader(env = env, headline = headline)
        Spacer(Modifier.height(12.dp))

        BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 32) {
            Text(
                env.primary(
                    "आराम, पानी, घर का खाना, शिशु के साथ शांत समय।",
                    "Rest, water, home food, quiet time with your baby.",
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(12.dp))
            MaaPrimaryButton(
                textHindi = env.primary("जन्म विवरण", "Birth details"),
                icon = MaaIcons.Care,
                onClick = { env.navigate(Route.Lifecycle) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))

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
        Spacer(Modifier.height(16.dp))
    }
}

/**
 * Fenced Today when tracking is paused or after a loss: no baby size,
 * fetus, or countdown content. Journal, urgent help, journey controls.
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
        TodayHeader(
            env = env,
            headline = if (isLoss) env.primary("हम आपके साथ हैं", "We are here with you")
            else env.primary("ट्रैकिंग रुकी है", "Tracking is paused"),
        )
        Spacer(Modifier.height(12.dp))

        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 32) {
            Text(
                if (isLoss) env.primary(
                    "हमें बहुत खेद है। सप्ताह, गिनती और संदेश बंद हैं। कोई जल्दी नहीं।",
                    "We are so sorry for your loss. Weeks, countdowns, and reminders are off. No hurry.",
                ) else env.primary(
                    "आपकी जानकारी इसी फ़ोन में है। संदेश बंद हैं।",
                    "Your notes stay on this phone. Reminders are off.",
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(12.dp))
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
        Spacer(Modifier.height(16.dp))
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
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 2)
        }
    }
}

/**
 * Fixed-size image holder for the Today size section — always present so
 * switching Fruit/Sweets/Animals never makes the layout jump. Fruit lens
 * shows this week's fruit illustration (CDN v2/fruit, prefetched above);
 * Sweets/Animals have no image set, so they get the designed petal
 * placeholder with the lens icon + label — no fake imagery.
 */
@Composable
private fun SizeImageHolder(env: AppEnv, fruitSize: FruitSize, lens: SizeLens) {
    val description = when (lens) {
        SizeLens.Fruit -> env.primary(
            "सप्ताह ${fruitSize.week} के आकार का फल चित्र: ${fruitSize.fruitHi}",
            "Week ${fruitSize.week} size illustration: ${fruitSize.fruitEn}",
        )
        SizeLens.Sweet -> env.primary("मिठाई आकार तुलना", "Sweets size comparison")
        SizeLens.Animal -> env.primary("नन्हा जीव आकार तुलना", "Animals size comparison")
    }
    Surface(
        modifier = Modifier.size(72.dp)
            .semantics { contentDescription = description },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        if (lens == SizeLens.Fruit) {
            BloomMediaImage(
                relativePath = RichResourceCatalogs
                    .fruitPhotoAssetForWeek(fruitSize.week).orEmpty(),
                tier = MediaTier.Cdn,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                maxDimensionPx = 480,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BloomMediaPlaceholder(Modifier.fillMaxSize())
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (lens == SizeLens.Sweet) MaaIcons.Meal
                        else MaaIcons.Leaf,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        env.primary(lens.labelHi, lens.labelEn),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
