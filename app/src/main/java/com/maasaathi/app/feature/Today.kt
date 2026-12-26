package com.maasaathi.app.feature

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
import com.maasaathi.app.content.dailyCardForDate
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.weekGuides
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.PregnancyCalendar
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SupplementLog
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomRing
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenButton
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
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

/**
 * Today (Stitch 03, anchor variant): serif greeting, asymmetric hero with
 * the Bloom ring overlapping original portrait artwork, one gentle ritual,
 * then varied layered cards. Help + floating pill nav come from the scaffold.
 */
@Composable
fun TodayScreen(env: AppEnv) {
    val today = LocalDate.now()
    val due = env.profile.dueDate ?: today.plusWeeks(16)
    val (weeks, days) = PregnancyMath.gestationalAge(due, today)
    val displayWeek = PregnancyMath.weekForDisplay(due, today)
    val contentWeek = PregnancyMath.contentWeek(due, today)
    val guide = weekGuides.firstOrNull { it.week == contentWeek } ?: weekGuides.last()
    val nextAnc = PregnancyMath.nextAncContact(due, today)
    val supplements by env.dao.supplements().collectAsState(initial = emptyList())
    // Lane D: daily ritual completion, persisted streak-free (no guilt).
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val ritualId = "ritual:" + today.toEpochDay()
    val ritualState = checklist.firstOrNull { it.itemId == ritualId }?.done
    val fruitSize = fruitSizeForWeek(contentWeek)
    val dailyCard = dailyCardForDate(due, today)
    val daysLeft = PregnancyCalendar.daysLeft(PregnancyMath.lmpFromDueDate(due), today)
    val takenToday = supplements.firstOrNull { it.dateEpochDay == today.toEpochDay() }?.taken
    val weeksToGo = (40 - displayWeek).coerceAtLeast(0)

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
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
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
                        if (env.profile.name.isNotBlank())
                            "$greeting, ${env.profile.name}" else greeting,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        env.primary(
                            "सप्ताह $displayWeek, दिन ${days + 1}",
                            "Week $displayWeek, day ${days + 1}",
                        ),
                        style = MaterialTheme.typography.displayMedium,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        env.fmtDate(today),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        env.fmtDate(today) + " · " + env.primary(
                            "सप्ताह $displayWeek · दिन ${days + 1}",
                            "Week $displayWeek · Day ${days + 1}",
                        ) + " · " + env.primary(
                            "महीना ${PregnancyCalendar.monthForWeek(displayWeek)}",
                            "Month ${PregnancyCalendar.monthForWeek(displayWeek)}",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    OfflineLine(
                        text = env.primary(
                            "इस फ़ोन में सुरक्षित", "Saved on this phone",
                        ),
                    )
                }
                ListenCircleButton(
                    onClick = {
                        env.speak(
                            "इस सप्ताह आपका शिशु। ${guide.babySizeHi}। ${guide.babyHi} ${guide.bodyHi}",
                            "Your baby this week. ${guide.babySizeEn}. ${guide.babyEn} ${guide.bodyEn}",
                        )
                    },
                    contentDescription = env.primary("सुनें", "Listen"),
                )
                IconButton(
                    onClick = { env.navigate(Route.Settings) },
                    modifier = Modifier.size(56.dp),
                ) {
                    Icon(
                        MaaIcons.Settings,
                        contentDescription = env.primary("सेटिंग", "Settings"),
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp),
                    )
                }
            }
            if (env.profile.demoMode) {
                Spacer(Modifier.height(16.dp))
                DemoBanner(env)
            }
            Spacer(Modifier.height(20.dp))

            // Asymmetric hero: ring left, portrait arch right, due pill below.
            Box(Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(0.62f).align(Alignment.CenterEnd),
                    shape = RoundedCornerShape(
                        topStart = 160.dp, topEnd = 160.dp,
                        bottomStart = 28.dp, bottomEnd = 28.dp,
                    ),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    BloomHeroVisual(
                        modifier = Modifier.fillMaxWidth().padding(6.dp),
                        variant = displayWeek % 3,
                    )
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
            Spacer(Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outlineVariant,
                ),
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
            Spacer(Modifier.height(24.dp))

            // Today's gentle ritual — the one primary action.
            BloomCard(corner = 32) {
                Text(
                    env.primary("आज का छोटा-सा काम", "Today's gentle ritual"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    env.primary(guide.careActionHi, guide.careActionEn),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(16.dp))
                if (ritualState == true) {
                    Text(
                        env.primary("आज हो गया ✓ आराम भी देखभाल है।", "Done today ✓ Rest is care too."),
                        style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(12.dp))
                } else if (ritualState == false) {
                    Text(
                        env.primary(
                            "कोई बात नहीं — जब मन करे, या आज आराम ही सही।",
                            "No problem — whenever you like, or rest today instead.",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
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
                Spacer(Modifier.height(12.dp))
                MaaSecondaryButton(
                    textHindi = env.primary("इस सप्ताह के बारे में पढ़ें", "Read about this week"),
                    icon = MaaIcons.Learn,
                    onClick = { env.openWeek(contentWeek) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(16.dp))

            // Baby this week — blush editorial card with audio.
            BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 28) {
                Text(
                    env.primary(guide.babySizeHi, guide.babySizeEn),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    env.primary(guide.babyHi, guide.babyEn),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(16.dp))
                ListenButton(
                    onClick = {
                        env.speak(
                            "इस सप्ताह आपका शिशु। ${guide.babySizeHi}। ${guide.babyHi} ${guide.bodyHi}",
                            "Your baby this week. ${guide.babySizeEn}. ${guide.babyEn} ${guide.bodyEn}",
                        )
                    },
                    labelHindi = env.primary("सुनें", "Listen"),
                    durationText = env.listenDuration(
                        "इस सप्ताह आपका शिशु। ${guide.babySizeHi}। ${guide.babyHi} ${guide.bodyHi}",
                        "Your baby this week. ${guide.babySizeEn}. ${guide.babyEn} ${guide.bodyEn}",
                    ),
                )
            }
            Spacer(Modifier.height(16.dp))

            // Lane D: fruit-size visual with data-true dimensions.
            if (fruitSize != null) {
                FruitSizeCard(env, fruitSize)
                Spacer(Modifier.height(16.dp))
            }

            // Lane D: today's card (week_day selection), like/save/share.
            Text(
                env.primary("आज का कार्ड", "Today's card"),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(10.dp))
            WeekCardView(env, dailyCard, tone = PillTone.Apricot)
            Spacer(Modifier.height(16.dp))

            // Next appointment — sage-tinted, one Prepare action.
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(MaaIcons.Calendar, tone = PillTone.Apricot)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("अगली जाँच", "Next appointment"),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            listOfNotNull(
                                nextAnc?.let { env.fmtDate(it) }
                                    ?: env.primary(
                                        "अपनी दाई या डॉक्टर से तारीख़ पूछें",
                                        "Ask your midwife or doctor for the date",
                                    ),
                                env.profile.facilityName.ifBlank {
                                    env.primary("क्लीनिक या अस्पताल", "Clinic or hospital")
                                },
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    env.primary(
                        "तारीख़ बदल सकती है। अपनी दाई या डॉक्टर से पक्का कर लें।",
                        "The date can change. Confirm it with your midwife or doctor.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(16.dp))
                MaaSecondaryButton(
                    textHindi = env.primary("तैयारी करें", "Prepare"),
                    icon = MaaIcons.Prepare,
                    onClick = { env.navigate(Route.AncPlanner) },
                )
            }
            Spacer(Modifier.height(16.dp))

            // Supplement — compact white row card with Done / Later.
            BloomCard(corner = 24) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        MaaIcons.Pill,
                        tone = if (takenToday == true) PillTone.Sage else PillTone.Neutral,
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("दी गई आयरन की गोली", "Prescribed iron tablet"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            when (takenToday) {
                                true -> env.primary("आज ले ली", "Taken today")
                                false -> env.primary("बाद में याद दिलाएँगे", "We will remind you later")
                                null -> env.primary(
                                    "जैसा आपकी दाई या डॉक्टर ने बताया हो। क्या आपने आज की गोली ले ली?",
                                    "As advised by your midwife or doctor. Have you taken today's tablet?",
                                )
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MaaPrimaryButton(
                        textHindi = env.primary("ले ली", "Done"),
                        icon = MaaIcons.Check,
                        onClick = {
                            env.scope.launch {
                                env.dao.upsertSupplement(
                                    SupplementLog(today.toEpochDay(), true, System.currentTimeMillis())
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    MaaSecondaryButton(
                        textHindi = env.primary("बाद में", "Later"),
                        onClick = {
                            env.scope.launch {
                                env.dao.upsertSupplement(
                                    SupplementLog(today.toEpochDay(), false, System.currentTimeMillis())
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            Spacer(Modifier.height(16.dp))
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
                    "जाँच पर दिखाने के लिए — साझा करना आपके हाथ में है।",
                    "To show at a check-up — sharing is up to you.",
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
            Spacer(Modifier.height(16.dp))
        }
    }
}
