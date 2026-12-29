package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.learnTopics
import com.maasaathi.app.content.weekCardsFor
import com.maasaathi.app.content.weekGuides
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.HubSettingsButton
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.ReselectScrollEffect
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Learn — find an answer fast. Search first, this week's baby image in
 * place (caption is the door), benefit tiles, week ribbon, topics with
 * progressive disclosure. Paused/loss is fenced behind a user-paced
 * "show everything"; postpartum drops the week hero and ribbon.
 */
@Composable
fun LearnScreen(env: AppEnv) {
    var showAllTopics by rememberSaveable { mutableStateOf(false) }
    var showEverything by rememberSaveable { mutableStateOf(false) }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()
    val stage = lifecycleOf(env.profile)
    val fenced = stage == Lifecycle.PAUSED && !showEverything
    val postpartum = stage == Lifecycle.POSTPARTUM
    // No invented week: without a due date there is no "her week" to
    // show (demo mode sets a real sample due date in the profile).
    val currentWeek = env.profile.dueDate?.let {
        PregnancyMath.contentWeek(it, LocalDate.now())
    }
    val guide = currentWeek?.let { w -> weekGuides.firstOrNull { it.week == w } }
    var showOtherWeeks by rememberSaveable { mutableStateOf(false) }
    // Saved topics first; the rest behind one in-place expand. Finding a
    // topic by name is universal search's job, one search box per screen.
    val visibleTopics = if (showAllTopics) learnTopics else {
        val savedFirst = learnTopics.filter { it.id in savedIds }
        (savedFirst + learnTopics.filter { it.id !in savedIds }).take(6)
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
        val scrollState = rememberScrollState()
        ReselectScrollEffect(env.reselectTick, scrollState)
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(scrollState).padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    env.primary("सीखें", "Learn"),
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.weight(1f),
                )
                HubSettingsButton(env.hindi) { env.navigate(Route.Settings) }
            }
            Spacer(Modifier.height(14.dp))

            if (fenced) {
                // Loss/paused fencing: no week, fruit, or countdown content
                // until she chooses to see everything.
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
                )
                QuietRow(
                    title = env.primary("यात्रा के विकल्प", "Journey options"),
                    icon = MaaIcons.Leaf,
                    onClick = { env.navigate(Route.Lifecycle) },
                    showDivider = false,
                )
                Spacer(Modifier.height(16.dp))
                BloomOutlinedButton(
                    text = env.primary("सब कुछ दिखाएँ", "Show everything"),
                    onClick = { showEverything = true },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                return@Column
            }

            // Search: one door, short placeholder.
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
                        env.primary("Bloom में खोजें", "Search Bloom"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            if (postpartum) {
                QuietRow(
                    title = env.primary("स्तनपान की मुद्राएँ", "Breastfeeding holds"),
                    subtitle = env.primary("आरामदायक लैच, सरल चरण", "Comfortable latch, simple steps"),
                    icon = MaaIcons.Care,
                    onClick = { env.navigate(Route.IllustratedGuides) },
                )
                QuietRow(
                    title = env.primary("नवजात सवाल-जवाब", "Newborn FAQs"),
                    icon = MaaIcons.Learn,
                    onClick = { env.navigate(Route.FaqHub) },
                    showDivider = false,
                )
                Spacer(Modifier.height(18.dp))
            } else if (currentWeek == null || guide == null) {
                // No due date: say so and offer the date door instead
                // of presenting an invented week as hers.
                QuietRow(
                    title = env.primary("सप्ताह गाइड", "Week guides"),
                    subtitle = env.primary(
                        "अपना सप्ताह देखने के लिए संभावित तारीख़ दें",
                        "Add your due date to see your week",
                    ),
                    icon = MaaIcons.Calendar,
                    onClick = { env.navigate(Route.OnboardingDate) },
                    showDivider = false,
                )
                Spacer(Modifier.height(22.dp))
            } else {
                // This week: image + caption are ONE door to the guide.
                Surface(
                    onClick = { env.openWeek(currentWeek) },
                    color = androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                Column {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 160.dp, topEnd = 160.dp,
                        bottomStart = 28.dp, bottomEnd = 28.dp,
                    ),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                ) {
                    BloomMediaImage(
                        relativePath = "weeks/week_$currentWeek.webp",
                        tier = MediaTier.Core,
                        contentDescription = env.primary(
                            "सप्ताह $currentWeek का शिशु चित्र",
                            "Baby illustration for week $currentWeek",
                        ),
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
                }
                // Caption inside the same door: week + size in one line.
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                env.primary(
                                    "सप्ताह $currentWeek गाइड",
                                    "Week $currentWeek guide",
                                ),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                env.primary(guide.babySizeHi, guide.babySizeEn),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            MaaIcons.ChevronRight, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                }
                QuietRow(
                    title = env.primary("शिशु स्टूडियो देखें", "See baby studio"),
                    icon = MaaIcons.Care,
                    onClick = { env.navigate(Route.BabyStudio) },
                    showDivider = false,
                )
                Spacer(Modifier.height(22.dp))
            }

            // Library, ranked by the job: four doors people open weekly
            // as tiles, the rest as quiet rows. Subtitles say the benefit,
            // never inventory counts.
            ExploreTileRow(
                left = ExploreTileSpec(
                    env.primary("दिन-दर-दिन", "Day by day"),
                    env.primary("हर दिन का साथ", "A companion each day"),
                    MaaIcons.Calendar, PillTone.Neutral,
                ) { env.navigate(Route.DayByDay) },
                right = ExploreTileSpec(
                    env.primary("व्यावहारिक गाइड", "Practical guides"),
                    env.primary("रोज़ के सवालों के जवाब", "Answers for everyday questions"),
                    MaaIcons.Leaf, PillTone.Neutral,
                ) { env.navigate(Route.PracticalGuides) },
            )
            Spacer(Modifier.height(10.dp))
            ExploreTileRow(
                left = ExploreTileSpec(
                    env.primary("भोजन", "Food"),
                    env.primary("इस सप्ताह का खाना", "Meals for this week"),
                    MaaIcons.Meal, PillTone.Neutral,
                ) { env.navigate(Route.MealPlans) },
                right = ExploreTileSpec(
                    env.primary("शिशु के नाम", "Baby names"),
                    env.primary("अर्थ के साथ नाम", "Names with meanings"),
                    MaaIcons.Names, PillTone.Neutral,
                ) { env.navigate(Route.BabyNames) },
            )
            Spacer(Modifier.height(8.dp))
            if (!postpartum) {
                QuietRow(
                    title = env.primary("सवाल-जवाब", "FAQs"),
                    icon = MaaIcons.Learn,
                    onClick = { env.navigate(Route.FaqHub) },
                )
                QuietRow(
                    title = env.primary("मुद्रा गाइड", "Care guides"),
                    subtitle = env.primary("प्रसव और स्तनपान", "Labour and feeding"),
                    icon = MaaIcons.Care,
                    onClick = { env.navigate(Route.IllustratedGuides) },
                )
                // Quiet door back: without it Quick tips was reachable
                // only from search rows that land on a different week.
                QuietRow(
                    title = env.primary("त्वरित सुझाव", "Quick tips"),
                    subtitle = if (currentWeek != null) env.primary(
                        "इस सप्ताह के छोटे विचार", "Small ideas for this week",
                    ) else env.primary("छोटे विचार", "Small ideas"),
                    icon = MaaIcons.Leaf,
                    onClick = { env.navigate(Route.QuickTips) },
                    showDivider = false,
                )
            }
            Spacer(Modifier.height(18.dp))

            if (!postpartum) {
                // Other weeks behind one quiet door: her week is the
                // hero above, so 39 chips never compete with it.
                QuietRow(
                    title = env.primary("अन्य सप्ताह", "Other weeks"),
                    subtitle = env.primary(
                        "सप्ताह 4–42 की गाइड",
                        "Guides for weeks 4–42",
                    ),
                    icon = MaaIcons.Calendar,
                    onClick = { showOtherWeeks = !showOtherWeeks },
                    showDivider = false,
                )
                if (showOtherWeeks) {
                    val ribbonState = rememberScrollState()
                    val density = LocalDensity.current
                    // Open already scrolled to her week, not week 4.
                    LaunchedEffect(Unit) {
                        val perWeekPx = with(density) { 80.dp.toPx() }
                        ribbonState.scrollTo(
                            (((currentWeek ?: 4) - 4).coerceAtLeast(0) * perWeekPx).toInt()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(ribbonState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        (4..42).forEach { w ->
                            val isCurrent = currentWeek != null && w == currentWeek
                            val isDone = currentWeek != null && w < currentWeek
                            Surface(
                                onClick = { env.openWeek(w) },
                                shape = RoundedCornerShape(16.dp),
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
                                        contentDescription = env.primary(
                                            "सप्ताह $w" + when {
                                                isCurrent -> ", यह सप्ताह"
                                                isDone -> ", बीता हुआ"
                                                else -> ""
                                            },
                                            "Week $w" + when {
                                                isCurrent -> ", this week"
                                                isDone -> ", done"
                                                else -> ""
                                            },
                                        )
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
                                        "$w",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
            }

            // Core topics: saved first, expand in place.
            SectionHeader(env.primary("विषय", "Topics"))
            visibleTopics.forEach { topic ->
                SectionRow(
                    titleHindi = env.primary(topic.titleHi, topic.titleEn) +
                        if (topic.id in savedIds)
                            " (" + env.primary("सहेजा गया", "Saved") + ")" else "",
                    icon = topicIcon(topic.id), tone = PillTone.Neutral,
                    onClick = { env.openTopic(topic.id) },
                    onListen = {
                        env.speak(
                            topic.titleHi + "। " + topic.summaryHi,
                            topic.titleEn + ". " + topic.summaryEn,
                        )
                    },
                    showDivider = false,
                )
                Spacer(Modifier.height(6.dp))
            }
            if (!showAllTopics && learnTopics.size > visibleTopics.size) {
                BloomOutlinedButton(
                    text = env.primary("सभी विषय दिखाएँ", "Show all topics"),
                    onClick = { showAllTopics = true },
                    modifier = Modifier.fillMaxWidth(),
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
                contentPadding = PaddingValues(14.dp),
                onClick = spec.onClick,
            ) {
                IconBadge(spec.icon, tone = spec.tone, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(8.dp))
                Text(spec.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Spacer(Modifier.height(2.dp))
                Text(
                    spec.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
fun WeekGuideScreen(env: AppEnv, week: Int) {
    val guide = weekGuides.firstOrNull { it.week == week } ?: weekGuides.last()
    val extras = RichResourceCatalogs.weekExtrasFor(env.context, guide.week)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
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
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().height(200.dp),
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
        }
        Spacer(Modifier.height(8.dp))
        GuideSection(env, "आपका शिशु", "Your baby", guide.babyHi, guide.babyEn, PillTone.Blush, MaaIcons.HeartPulse)
        fruitSizeForWeek(guide.week)?.let { size ->
            FruitSizeCard(env, size)
            Spacer(Modifier.height(8.dp))
        }
        GuideSection(env, "आपका शरीर", "Your body", guide.bodyHi, guide.bodyEn, PillTone.Neutral, MaaIcons.Person)
        GuideSection(env, "पोषण और आराम", "Nourish and rest", guide.nutritionHi, guide.nutritionEn, PillTone.Neutral, MaaIcons.Meal)
        GuideSection(env, "इस सप्ताह का काम", "Care action this week", guide.careActionHi, guide.careActionEn, PillTone.Neutral, MaaIcons.Check)
        Spacer(Modifier.height(20.dp))
        SectionRow(
            titleHindi = env.primary("खतरे के लक्षण पहचानें", "Know the signs that need care now"),
            subtitle = env.primary(guide.dangerHi, guide.dangerEn),
            icon = MaaIcons.Warning, tone = PillTone.Apricot,
            cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
            onClick = { env.navigate(Route.Danger) },
        )
        GuideSection(env, "अपनी दाई या डॉक्टर से पूछें", "Ask your midwife or doctor", guide.questionHi, guide.questionEn, PillTone.Neutral, MaaIcons.Search)
        GuideSection(env, "आपके साथी के लिए", "A note for your birth partner", guide.familyTaskHi, guide.familyTaskEn, PillTone.Neutral, MaaIcons.Partner)
        if (env.hindi && (!extras?.twins.isNullOrBlank() || !extras?.analyses.isNullOrBlank())) {
            // Twins/tests extras have no Hindi text yet — say so plainly
            // instead of silently switching language mid-guide.
            Spacer(Modifier.height(16.dp))
            StatusPill(
                env.primary("नीचे का हिस्सा अभी अंग्रेज़ी में है", "The part below is in English for now"),
                tone = PillTone.Apricot,
            )
        }
        if (!extras?.twins.isNullOrBlank()) {
            GuideSection(
                env,
                "जुड़वाँ गर्भावस्था",
                "Expecting twins",
                extras!!.twins,
                extras.twins,
                PillTone.Blush,
                MaaIcons.Names,
            )
        }
        if (!extras?.analyses.isNullOrBlank()) {
            GuideSection(
                env,
                "सुझाई गई जाँचें और स्कैन",
                "Recommended tests & analyses",
                extras!!.analyses,
                extras.analyses,
                PillTone.Neutral,
                MaaIcons.Pill,
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            env.primary("इस सप्ताह के कार्ड", "This week's cards"),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(12.dp))
        // Only band cards: baby/body/nutrition cards would reprint the
        // guide sections above word for word.
        weekCardsFor(guide.week).filter { card ->
            card.category in setOf(
                com.maasaathi.app.content.CardCategory.BabyFacts,
                com.maasaathi.app.content.CardCategory.BabyOrgans,
                com.maasaathi.app.content.CardCategory.MomMovement,
                com.maasaathi.app.content.CardCategory.MomInteresting,
            )
        }.forEach { card ->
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
        QuietRow(
            title = env.primary("शिशु स्टूडियो देखें", "See baby studio"),
            icon = MaaIcons.Care,
            onClick = { env.navigate(Route.BabyStudio) },
            showDivider = false,
        )
        Spacer(Modifier.height(6.dp))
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
                "तकलीफ़ हो तो क्लीनिक या अस्पताल जाएँ।",
                "Unwell? Go to a clinic or hospital.",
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
    icon: androidx.compose.ui.graphics.vector.ImageVector = MaaIcons.Care,
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 20.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IconBadge(
            icon,
            tone = tone, modifier = Modifier.size(40.dp),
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
        }
        if (topic == null) {
            Spacer(Modifier.height(16.dp))
            Text(
                env.primary("यह विषय नहीं मिला।", "Topic not found."),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(16.dp))
            BloomOutlinedButton(
                text = env.primary("विषयों पर वापस", "Back to topics"),
                onClick = { env.goBack() },
                modifier = Modifier.fillMaxWidth(),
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
                "तकलीफ़ हो तो क्लीनिक या अस्पताल जाएँ।",
                "Unwell? Go to a clinic or hospital.",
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
