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
import com.maasaathi.app.content.weekGuides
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
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.theme.Blush
import com.maasaathi.app.ui.theme.Rosewood
import com.maasaathi.app.ui.theme.SageContainer
import com.maasaathi.app.ui.theme.SurfaceContainerLow
import com.maasaathi.app.ui.theme.SurfaceWhite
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
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Spacer(Modifier.height(8.dp))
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
                        tint = Rosewood, modifier = Modifier.size(26.dp),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))

            // Asymmetric hero: ring left, portrait arch right, due pill below.
            Box(Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(0.62f).align(Alignment.CenterEnd),
                    shape = RoundedCornerShape(28.dp), color = SurfaceContainerLow,
                ) {
                    BloomHeroVisual(
                        modifier = Modifier.fillMaxWidth().padding(6.dp),
                        variant = 0,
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
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(999.dp), color = SurfaceWhite,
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
                    env.primary(
                        "संभावित तारीख़ ${env.fmtDateShort(due)} · $weeksToGo सप्ताह बाकी",
                        "Due ${env.fmtDateShort(due)} · $weeksToGo weeks to go",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
            Spacer(Modifier.height(22.dp))

            // Today's gentle ritual — the one primary action.
            BloomCard(color = SurfaceWhite, corner = 32) {
                Text(
                    env.primary("आज का छोटा-सा काम", "Today's gentle ritual"),
                    style = MaterialTheme.typography.labelMedium, color = Rosewood,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary(guide.careActionHi, guide.careActionEn),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(16.dp))
                MaaSecondaryButton(
                    textHindi = env.primary("इस सप्ताह के बारे में पढ़ें", "Read about this week"),
                    icon = MaaIcons.Learn,
                    onClick = { env.openWeek(contentWeek) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(16.dp))

            // Baby this week — blush editorial card with audio.
            BloomCard(color = Blush.copy(alpha = 0.55f), corner = 28) {
                Text(
                    env.primary(guide.babySizeHi, guide.babySizeEn),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(6.dp))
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
                    durationText = env.primary("2 मिनट", "2 min"),
                )
            }
            Spacer(Modifier.height(16.dp))

            // Next appointment — sage-tinted, one Prepare action.
            BloomCard(color = SageContainer.copy(alpha = 0.55f), corner = 28) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(MaaIcons.Calendar, tone = PillTone.Sage)
                    Spacer(Modifier.width(14.dp))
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
            BloomCard(color = SurfaceWhite, corner = 24) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(MaaIcons.Care, tone = PillTone.Sage)
                    Spacer(Modifier.width(14.dp))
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
                Spacer(Modifier.height(14.dp))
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

            SectionRow(
                titleHindi = env.primary("इस सप्ताह आपका शरीर", "Your body this week"),
                subtitle = env.primary(guide.bodyHi, guide.bodyEn),
                icon = MaaIcons.Leaf, tone = PillTone.Sage,
                cardColor = SurfaceContainerLow,
                onClick = { env.openWeek(contentWeek) },
            )
            SectionRow(
                titleHindi = env.primary("आपके साथी के लिए एक काम", "One task for your birth partner"),
                subtitle = env.primary(guide.familyTaskHi, guide.familyTaskEn),
                icon = MaaIcons.Care, tone = PillTone.Blush,
                onClick = { env.openWeek(contentWeek) },
            )
            SectionRow(
                titleHindi = env.primary("खतरे के लक्षण पहचानें", "Know the signs that need care now"),
                subtitle = env.primary(
                    "खून आए, तेज़ सिरदर्द हो या शिशु की हलचल कम लगे, तो इंतज़ार न करें।",
                    "If there is bleeding, a severe headache, or your baby moves less, do not wait.",
                ),
                icon = MaaIcons.Warning, tone = PillTone.Apricot,
                cardColor = SurfaceContainerLow,
                onClick = { env.navigate(Route.Danger) },
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
