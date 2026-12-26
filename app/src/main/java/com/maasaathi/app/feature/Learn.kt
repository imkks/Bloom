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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.dailyFocusFor
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.learnTopics
import com.maasaathi.app.content.weekCardsFor
import com.maasaathi.app.content.weekGuides
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomRingMini
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.SectionRow
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Explore Studio (Learn):
 *  - Universal offline search trigger at top
 *  - This-week hero card with Baby Studio + Week Guide actions
 *  - Curated 2-column Studio grid (Day-by-Day, Quick Tips, Visual Guides,
 *    FAQs, Meal Planner, 5,650+ Baby Names, Partner Page, Share Card)
 *  - Compact horizontal 40-week Trimester Ribbon (replaces tall 9-row grid)
 *  - Searchable 25 core topics with TTS & Save
 */
@Composable
fun LearnScreen(env: AppEnv) {
    var query by rememberSaveable { mutableStateOf("") }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()
    val due = env.profile.dueDate ?: LocalDate.now().plusWeeks(16)
    val currentWeek = PregnancyMath.contentWeek(due, LocalDate.now())
    val guide = weekGuides.firstOrNull { it.week == currentWeek } ?: weekGuides.last()
    var selectedTrimester by rememberSaveable {
        mutableIntStateOf(
            when {
                currentWeek < 14 -> 1
                currentWeek < 28 -> 2
                else -> 3
            }
        )
    }
    val filtered = learnTopics.filter { t ->
        query.isBlank() || t.titleHi.contains(query, true) ||
            t.titleEn.contains(query, true) || t.summaryHi.contains(query, true) ||
            t.summaryEn.contains(query, true)
    }

    MaaScaffold(
        selected = MaaDestination.Learn,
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
            BloomWordmark()
            Spacer(Modifier.height(14.dp))
            Text(
                env.primary("खोजें और सीखें", "Explore & learn"),
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                env.primary(
                    "सब जानकारी इस फ़ोन में है — बिना इंटरनेट, बिना विज्ञापन।",
                    "Everything is on this phone — offline, calm, and free.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))

            // Universal offline search bar button
            Surface(
                onClick = { env.navigate(Route.UniversalSearch) },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        MaaIcons.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        env.primary(
                            "सप्ताह, गाइड, FAQ, व्यंजन या 12,400+ नाम खोजें…",
                            "Search weeks, guides, FAQs, recipes, or 12,400+ names…",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            // This-week hero card
            BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 32) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BloomRingMini(
                        currentWeek = currentWeek,
                        contentDescription = env.primary("सप्ताह $currentWeek", "Week $currentWeek"),
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("इस सप्ताह", "This week"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            env.primary(
                                "सप्ताह $currentWeek: ${guide.babySizeHi}",
                                "Week $currentWeek: ${guide.babySizeEn}",
                            ),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MaaPrimaryButton(
                        textHindi = env.primary("सप्ताह गाइड", "Week guide"),
                        icon = MaaIcons.Learn,
                        onClick = { env.openWeek(currentWeek) },
                        modifier = Modifier.weight(1f),
                    )
                    BloomOutlinedButton(
                        text = env.primary("शिशु स्टूडियो", "Baby studio"),
                        onClick = { env.navigate(Route.BabyStudio) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))

            // Today's focus note
            val focus = dailyFocusFor(due, LocalDate.now())
            SectionRow(
                titleHindi = env.primary("आज का ध्यान: " + focus.titleHi, "Today's focus: " + focus.titleEn),
                subtitle = env.primary(focus.bodyHi, focus.bodyEn),
                icon = MaaIcons.Sun, tone = PillTone.Apricot,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                onListen = {
                    env.speak(
                        focus.titleHi + "। " + focus.bodyHi,
                        focus.titleEn + ". " + focus.bodyEn,
                    )
                },
            )
            Spacer(Modifier.height(18.dp))

            // Curated Explore Studio 2-column grid
            SectionHeader(env.primary("संग्रह और स्टूडियो", "Collections & studios"))
            ExploreTileRow(
                left = ExploreTileSpec(
                    env.primary("दिन-दर-दिन", "Day by day"),
                    env.primary("रोज़ का विकास", "Daily note"),
                    MaaIcons.Calendar, PillTone.Neutral,
                ) { env.navigate(Route.DayByDay) },
                right = ExploreTileSpec(
                    env.primary("त्वरित सुझाव", "Quick tips"),
                    env.primary("6 विषय / सप्ताह", "6 themes / wk"),
                    MaaIcons.Sun, PillTone.Apricot,
                ) { env.navigate(Route.QuickTips) },
            )
            Spacer(Modifier.height(10.dp))
            ExploreTileRow(
                left = ExploreTileSpec(
                    env.primary("व्यावहारिक गाइड", "Practical guides"),
                    env.primary("51 रोज़मर्रा के लेख", "51 everyday articles"),
                    MaaIcons.Leaf, PillTone.Sage,
                ) { env.navigate(Route.PracticalGuides) },
                right = ExploreTileSpec(
                    env.primary("मुद्रा गाइड", "Care guides"),
                    env.primary("प्रसव व स्तनपान", "Labour & feeding"),
                    MaaIcons.Care, PillTone.Blush,
                ) { env.navigate(Route.IllustratedGuides) },
            )
            Spacer(Modifier.height(10.dp))
            ExploreTileRow(
                left = ExploreTileSpec(
                    env.primary("सवाल-जवाब", "FAQs"),
                    env.primary("36 आम उत्तर", "36 plain answers"),
                    MaaIcons.Learn, PillTone.Apricot,
                ) { env.navigate(Route.FaqHub) },
                right = ExploreTileSpec(
                    env.primary("भोजन योजना", "Meal planner"),
                    env.primary("183 व्यंजन + सूची", "183 recipes + list"),
                    MaaIcons.Meal, PillTone.Neutral,
                ) { env.navigate(Route.MealPlans) },
            )
            Spacer(Modifier.height(10.dp))
            ExploreTileRow(
                left = ExploreTileSpec(
                    env.primary("शिशु के नाम", "Baby names"),
                    env.primary("12,400+ वैश्विक नाम", "12,400+ global"),
                    MaaIcons.Names, PillTone.Blush,
                ) { env.navigate(Route.BabyNames) },
                right = ExploreTileSpec(
                    env.primary("साथी व कार्ड", "Partner & share"),
                    env.primary("साथी पन्ना", "Partner page"),
                    MaaIcons.Partner, PillTone.Neutral,
                ) { env.navigate(Route.Partner) },
            )
            Spacer(Modifier.height(10.dp))
            BloomOutlinedButton(
                text = env.primary("सप्ताह का कार्ड साझा करें", "Share this week's card"),
                icon = MaaIcons.Share,
                onClick = { env.navigate(Route.ShareWeek) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(24.dp))

            // Compact horizontal 40-week Trimester Scrubber (replaces 9 vertical rows!)
            SectionHeader(env.primary("सप्ताह-दर-सप्ताह यात्रा", "Week-by-week journey"))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    1 to env.primary("तिमाही 1 (4–13)", "Tri 1 (4–13)"),
                    2 to env.primary("तिमाही 2 (14–27)", "Tri 2 (14–27)"),
                    3 to env.primary("तिमाही 3 (28–42)", "Tri 3 (28–42)"),
                ).forEach { (tri, label) ->
                    FilterChip(
                        selected = selectedTrimester == tri,
                        onClick = { selectedTrimester = tri },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f).height(48.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            val weekRange = when (selectedTrimester) {
                1 -> 4..13
                2 -> 14..27
                else -> 28..42
            }
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                weekRange.forEach { w ->
                    val isCurrent = w == currentWeek
                    val isDone = w < currentWeek
                    Surface(
                        onClick = { env.openWeek(w) },
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            isCurrent -> MaterialTheme.colorScheme.tertiaryContainer
                            isDone -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        contentColor = when {
                            isCurrent -> MaterialTheme.colorScheme.onTertiaryContainer
                            isDone -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        border = BorderStroke(
                            if (isCurrent) 2.dp else 1.dp,
                            if (isCurrent) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.size(width = 72.dp, height = 64.dp)
                            .semantics {
                                contentDescription = env.primary("सप्ताह $w", "Week $w")
                            },
                    ) {
                        Column(
                            Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                env.primary("सप्ताह", "Wk"),
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Text(
                                when {
                                    isCurrent -> "● $w"
                                    isDone -> "✓ $w"
                                    else -> "$w"
                                },
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            // Core 25 Topics library with local filter
            SectionHeader(env.primary("प्रमुख विषय (25)", "Core topics (25)"))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text(env.primary("विषय छाँटें", "Filter topics")) },
                leadingIcon = { Icon(MaaIcons.Search, contentDescription = null) },
                singleLine = true, shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))
            if (filtered.isEmpty()) {
                EmptyState(
                    titleHindi = env.primary("कोई विषय नहीं मिला", "No topic found"),
                    messageHindi = env.primary(
                        "दूसरा शब्द लिखकर देखें, या पूरी खोज खोलें।",
                        "Try another word, or open full Bloom search.",
                    ),
                    actionHindi = env.primary("खोज साफ़ करें", "Clear filter"),
                    onAction = { query = "" },
                    icon = MaaIcons.Search,
                )
            }
            filtered.forEach { topic ->
                SectionRow(
                    titleHindi = env.primary(topic.titleHi, topic.titleEn) +
                        if (topic.id in savedIds)
                            " · " + env.primary("सहेजा गया", "Saved") else "",
                    subtitle = env.primary(topic.summaryHi, topic.summaryEn) +
                        " · " + env.primary("${topic.minutes} मिनट", "${topic.minutes} min"),
                    icon = topicIcon(topic.id), tone = topicTone(topic.id),
                    onClick = { env.openTopic(topic.id) },
                    onListen = {
                        env.speak(
                            topic.titleHi + "। " + topic.summaryHi,
                            topic.titleEn + ". " + topic.summaryEn,
                        )
                    },
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private data class ExploreTileSpec(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tone: PillTone,
    val onClick: () -> Unit,
)

@Composable
private fun ExploreTileRow(left: ExploreTileSpec, right: ExploreTileSpec) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(left, right).forEach { spec ->
            BloomCard(
                modifier = Modifier.weight(1f),
                corner = 24,
                onClick = spec.onClick,
            ) {
                IconBadge(spec.icon, tone = spec.tone)
                Spacer(Modifier.height(10.dp))
                Text(spec.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Spacer(Modifier.height(2.dp))
                Text(
                    spec.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun WeekGuideScreen(env: AppEnv, week: Int) {
    val guide = weekGuides.firstOrNull { it.week == week } ?: weekGuides.last()
    val extras = RichResourceCatalogs.weekExtrasFor(env.context, guide.week)
    val devMonthPath = RichResourceCatalogs.developmentMonthAsset(guide.week)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = { env.navigate(Route.Danger) },
                modifier = Modifier.heightIn(min = 56.dp),
            ) {
                Text(
                    env.primary("मदद", "Help"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(
                topStart = 160.dp, topEnd = 160.dp,
                bottomStart = 24.dp, bottomEnd = 24.dp,
            ),
            color = Color.White,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().height(232.dp),
        ) {
            BloomMediaImage(
                relativePath = extras?.fetalImage.orEmpty(),
                tier = MediaTier.Core,
                contentDescription = env.primary(
                    "सप्ताह ${guide.week} का शिशु चित्र",
                    "Baby illustration for week ${guide.week}",
                ),
                contentScale = ContentScale.Fit,
                maxDimensionPx = 800,
                modifier = Modifier.fillMaxSize().padding(18.dp),
                fallback = {
                    BloomHeroVisual(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 10.dp),
                        variant = env.profile.heroSkinTone,
                    )
                },
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            when {
                guide.week < 14 -> env.primary("पहली तिमाही", "First trimester")
                guide.week < 28 -> env.primary("दूसरी तिमाही", "Second trimester")
                else -> env.primary("तीसरी तिमाही", "Third trimester")
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.tertiary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "सप्ताह ${guide.week}: ${guide.babySizeHi}",
                "Week ${guide.week}: ${guide.babySizeEn}",
            ),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ListenButton(
                onClick = {
                    env.speak(
                        "${guide.week}वाँ सप्ताह। ${guide.babyHi} ${guide.bodyHi} ${guide.nutritionHi} ${guide.careActionHi}",
                        "Week ${guide.week}. ${guide.babyEn} ${guide.bodyEn} ${guide.nutritionEn} ${guide.careActionEn}",
                    )
                },
                labelHindi = env.primary("सुनें", "Listen"),
                durationText = env.listenDuration(
                    "${guide.week}वाँ सप्ताह। ${guide.babyHi} ${guide.bodyHi} ${guide.nutritionHi} ${guide.careActionHi}",
                    "Week ${guide.week}. ${guide.babyEn} ${guide.bodyEn} ${guide.nutritionEn} ${guide.careActionEn}",
                ),
            )
            BloomOutlinedButton(
                text = env.primary("शिशु स्टूडियो", "Baby studio"),
                onClick = { env.navigate(Route.BabyStudio) },
            )
        }
        Spacer(Modifier.height(8.dp))
        GuideSection(env, "आपका शिशु", "Your baby", guide.babyHi, guide.babyEn, PillTone.Blush)
        fruitSizeForWeek(guide.week)?.let { size ->
            FruitSizeCard(env, size)
            Spacer(Modifier.height(8.dp))
        }
        GuideSection(env, "आपका शरीर", "Your body", guide.bodyHi, guide.bodyEn, PillTone.Blush)
        GuideSection(env, "पोषण और आराम", "Nourish and rest", guide.nutritionHi, guide.nutritionEn, PillTone.Neutral)
        GuideSection(env, "इस सप्ताह का काम", "Care action this week", guide.careActionHi, guide.careActionEn, PillTone.Apricot)
        GuideSection(env, "अपनी दाई या डॉक्टर से पूछें", "Ask your midwife or doctor", guide.questionHi, guide.questionEn, PillTone.Blush)
        GuideSection(env, "आपके साथी के लिए", "A note for your birth partner", guide.familyTaskHi, guide.familyTaskEn, PillTone.Neutral)
        if (!extras?.twins.isNullOrBlank()) {
            GuideSection(
                env,
                "जुड़वाँ गर्भावस्था",
                "Expecting twins",
                extras!!.twins,
                extras.twins,
                PillTone.Blush,
            )
        }
        if (!extras?.analyses.isNullOrBlank()) {
            GuideSection(
                env,
                "सुझाई गई जाँचें और स्कैन",
                "Recommended tests & analyses",
                extras!!.analyses,
                extras.analyses,
                PillTone.Sage,
            )
        }
        Spacer(Modifier.height(16.dp))
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 26) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BloomMediaImage(
                    relativePath = devMonthPath,
                    tier = MediaTier.Core,
                    contentDescription = env.primary("मासिक विकास दृश्य", "Monthly development view"),
                    contentScale = ContentScale.Fit,
                    maxDimensionPx = 320,
                    modifier = Modifier.size(84.dp).clip(RoundedCornerShape(18.dp)),
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        env.primary("गर्भ में शिशु की स्थिति", "Womb stage overview"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        env.primary(
                            "2D/3D अल्ट्रासाउंड और पेट के बदलाव देखने के लिए शिशु स्टूडियो या अल्ट्रासाउंड खोलें।",
                            "Open Baby studio for belly progression & anatomy pins, or Ultrasound for 2D/3D reference scans.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            env.primary("इस सप्ताह के कार्ड", "This week's cards"),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(12.dp))
        weekCardsFor(guide.week).forEach { card ->
            WeekCardView(
                env, card,
                tone = when (card.category) {
                    com.maasaathi.app.content.CardCategory.BabyCanDo,
                    com.maasaathi.app.content.CardCategory.BabyOrgans -> PillTone.Blush
                    com.maasaathi.app.content.CardCategory.MomSymptoms,
                    com.maasaathi.app.content.CardCategory.MomNutrition,
                    com.maasaathi.app.content.CardCategory.MomMovement -> PillTone.Sage
                    com.maasaathi.app.content.CardCategory.MomInteresting -> PillTone.Apricot
                    com.maasaathi.app.content.CardCategory.BabyFacts -> PillTone.Neutral
                },
            )
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(6.dp))
        SectionRow(
            titleHindi = env.primary("खतरे के लक्षण पहचानें", "Know the signs that need care now"),
            subtitle = env.primary(guide.dangerHi, guide.dangerEn),
            icon = MaaIcons.Warning, tone = PillTone.Apricot,
            cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
            onClick = { env.navigate(Route.Danger) },
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (guide.week > 4) {
                TextButton(
                    onClick = { env.openWeek(guide.week - 1) },
                    modifier = Modifier.heightIn(min = 56.dp),
                ) {
                    Text(env.primary("← सप्ताह ${guide.week - 1}", "← Week ${guide.week - 1}"))
                }
            }
            Spacer(Modifier.weight(1f))
            if (guide.week < 42) {
                TextButton(
                    onClick = { env.openWeek(guide.week + 1) },
                    modifier = Modifier.heightIn(min = 56.dp),
                ) {
                    Text(env.primary("सप्ताह ${guide.week + 1} →", "Week ${guide.week + 1} →"))
                }
            }
        }
        Text(
            env.primary(
                "यह सामान्य जानकारी है। आपकी स्थिति के लिए अपनी दाई या डॉक्टर की सलाह मानें।",
                "This is general information. Follow your midwife or doctor for your situation.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun GuideSection(
    env: AppEnv, hi: String, en: String, bodyHi: String, bodyEn: String, tone: PillTone,
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 20.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IconBadge(
            if (tone == PillTone.Sage) MaaIcons.Leaf else MaaIcons.Care,
            tone = tone, modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(env.primary(hi, en), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                env.primary(bodyHi, bodyEn),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun TopicDetailScreen(env: AppEnv, topicId: String) {
    val topic = learnTopics.firstOrNull { it.id == topicId }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val isSaved = saved.any { it.topicId == topicId }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        if (topic == null) {
            Text(
                env.primary("यह विषय नहीं मिला।", "Topic not found."),
                style = MaterialTheme.typography.bodyLarge,
            )
            return@Column
        }
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary(topic.titleHi, topic.titleEn),
            style = MaterialTheme.typography.displaySmall,
        )
        val secondaryTitle = env.secondary(topic.titleHi, topic.titleEn)
        if (secondaryTitle.isNotEmpty() &&
            secondaryTitle != env.primary(topic.titleHi, topic.titleEn)
        ) {
            Text(
                secondaryTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ListenButton(
                onClick = {
                    env.speak(
                        topic.titleHi + "। " + topic.bodyHi,
                        topic.titleEn + ". " + topic.bodyEn,
                    )
                },
                labelHindi = env.primary("सुनें", "Listen"),
                durationText = env.primary("${topic.minutes} मिनट", "${topic.minutes} min"),
            )
            BloomOutlinedButton(
                text = if (isSaved) env.primary("सहेजा गया", "Saved")
                else env.primary("सहेजें", "Save"),
                icon = MaaIcons.Bookmark,
                onClick = {
                    env.scope.launch {
                        if (isSaved) env.dao.unsaveTopic(topic.id)
                        else env.dao.saveTopic(SavedTopic(topic.id, System.currentTimeMillis()))
                    }
                },
            )
        }
        Spacer(Modifier.height(20.dp))
        env.primary(topic.bodyHi, topic.bodyEn).split("\n\n").forEach { para ->
            Text(
                para,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "यह सामान्य जानकारी है, इलाज नहीं। तकलीफ़ हो तो क्लीनिक या अस्पताल जाएँ।",
                "This is general information, not treatment. Go to a clinic or hospital if unwell.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}

private fun topicIcon(id: String) = when (id) {
    "nutrition", "food_safety" -> MaaIcons.Meal
    "anaemia_iron", "medicines_safety" -> MaaIcons.Pill
    "anc_visits", "tests_and_screening" -> MaaIcons.Calendar
    "danger_signs", "labour_signs" -> MaaIcons.Warning
    "birth_preparedness" -> MaaIcons.Bag
    "breastfeeding", "newborn_care", "baby_vaccines_checks" -> MaaIcons.Care
    "family_planning", "rights_and_choices" -> MaaIcons.Partner
    "mental_health" -> MaaIcons.Leaf
    "hygiene" -> MaaIcons.Drop
    "ultrasound_scans" -> MaaIcons.Ultrasound
    "common_discomforts", "pain_relief_choices" -> MaaIcons.Symptom
    "exercise_and_movement" -> MaaIcons.Kegel
    "sleep_and_comfort" -> MaaIcons.Moon
    "work_and_travel" -> MaaIcons.Transport
    "caesarean_birth", "postpartum_recovery" -> MaaIcons.HeartPulse
    "partner_support" -> MaaIcons.Partner
    else -> MaaIcons.Learn
}

private fun topicTone(id: String): PillTone = when (id) {
    "breastfeeding", "newborn_care", "baby_vaccines_checks" -> PillTone.Blush
    else -> PillTone.Neutral
}
