package com.maasaathi.app.feature

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.dailyFocusFor
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.weekCardsFor
import com.maasaathi.app.content.learnTopics
import com.maasaathi.app.content.weekGuides
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomRingMini
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Learn: editorial header, this-week hero card with mini ring, week chips,
 * search, and topic cards in varied tones. Week guide follows Stitch 04:
 * arch artwork, trimester eyebrow, serif headline, icon-badged sections.
 */
@Composable
fun LearnScreen(env: AppEnv) {
    var query by rememberSaveable { mutableStateOf("") }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()
    val due = env.profile.dueDate ?: LocalDate.now().plusWeeks(16)
    val currentWeek = PregnancyMath.contentWeek(due, LocalDate.now())
    val guide = weekGuides.firstOrNull { it.week == currentWeek } ?: weekGuides.last()
    val filtered = learnTopics.filter { t ->
        query.isBlank() || t.titleHi.contains(query, true) ||
            t.titleEn.contains(query, true) || t.summaryHi.contains(query, true) ||
            t.summaryEn.contains(query, true)
    }
    MaaScaffold(
        selected = MaaDestination.Learn,
        onDestinationSelected = { dest ->
            env.navigate(when (dest) {
                MaaDestination.Today -> Route.Today
                MaaDestination.Learn -> Route.Learn
                MaaDestination.Care -> Route.Care
                MaaDestination.Prepare -> Route.Prepare
            })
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
            Spacer(Modifier.height(16.dp))
            Text(
                env.primary("धीरे-धीरे सीखें", "Learn, gently"),
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                env.primary(
                    "सब जानकारी इस फ़ोन में है, बिना इंटरनेट के।",
                    "Everything is on this phone, without internet.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))

            // This-week hero card.
            BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 32) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BloomRingMini(
                        currentWeek = currentWeek,
                        contentDescription = env.primary(
                            "सप्ताह $currentWeek", "Week $currentWeek",
                        ),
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
                Spacer(Modifier.height(16.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("इस सप्ताह की जानकारी पढ़ें", "Read this week's guide"),
                    icon = MaaIcons.Learn,
                    onClick = { env.openWeek(currentWeek) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(16.dp))

            // Today's rotating focus note (day-by-day texture, offline).
            val focus = dailyFocusFor(due, LocalDate.now())
            SectionRow(
                titleHindi = env.primary("आज का ध्यान: " + focus.titleHi, "Today's focus: " + focus.titleEn),
                subtitle = env.primary(focus.bodyHi, focus.bodyEn),
                icon = MaaIcons.Sun, tone = PillTone.Apricot,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                onListen = {
                    env.speak(focus.titleHi + "। " + focus.bodyHi,
                        focus.titleEn + ". " + focus.bodyEn)
                },
            )
            Spacer(Modifier.height(12.dp))
            SectionRow(
                titleHindi = env.primary("दिन-दर-दिन", "Day by day"),
                subtitle = env.primary(
                    "हर दिन शिशु का आकार, विकास, आपके शरीर के बदलाव और एक छोटा सुझाव।",
                    "Baby's size and development, your body's changes and one small tip, every day.",
                ),
                icon = MaaIcons.Calendar, tone = PillTone.Neutral,
                onClick = { env.navigate(Route.DayByDay) },
            )
            Spacer(Modifier.height(12.dp))
            SectionRow(
                titleHindi = env.primary("साप्ताहिक भोजन योजना", "Weekly meal planner"),
                subtitle = env.primary(
                    "तिमाही के अनुसार घर के भोजन, पसंदीदा व्यंजन और किराना सूची।",
                    "Trimester-wise home meals, favourite recipes and an auto grocery list.",
                ),
                icon = MaaIcons.Meal, tone = PillTone.Neutral,
                onClick = { env.navigate(Route.MealPlans) },
            )
            Spacer(Modifier.height(12.dp))
            SectionRow(
                titleHindi = env.primary("शिशु के नाम", "Baby names"),
                subtitle = env.primary(
                    "नाम खोजें, अर्थ देखें और पसंदीदा नाम सहेजें।",
                    "Search names, see meanings and save your favourites.",
                ),
                icon = MaaIcons.Names, tone = PillTone.Blush,
                onClick = { env.navigate(Route.BabyNames) },
            )
            Spacer(Modifier.height(10.dp))
            SectionRow(
                titleHindi = env.primary("साथी के लिए पन्ना", "Partner page"),
                subtitle = env.primary(
                    "इस सप्ताह, कैसे साथ दें, अगली जाँच और सवाल — साथी को दिखाएँ।",
                    "This week, how to support, next appointment and questions — show your partner.",
                ),
                icon = MaaIcons.Care, tone = PillTone.Blush,
                onClick = { env.navigate(Route.Partner) },
            )
            Spacer(Modifier.height(10.dp))
            SectionRow(
                titleHindi = env.primary("सप्ताह का कार्ड साझा करें", "Share the week card"),
                subtitle = env.primary(
                    "फल के आकार वाला छोटा कार्ड परिवार के लिए।",
                    "A little fruit-size card for family and friends.",
                ),
                icon = MaaIcons.Leaf, tone = PillTone.Apricot,
                onClick = { env.navigate(Route.ShareWeek) },
            )
            Spacer(Modifier.height(24.dp))

            Spacer(Modifier.height(8.dp))
            SectionHeader(env.primary("तिमाही की यात्रा", "Your trimester journey"))
            // Three trimester chapters: petal strip shows progress at a
            // glance (sage = weeks lived, gold = this week), chips below
            // keep every week a 52dp target with its state in words.
            listOf(
                Triple(4..13, "पहली तिमाही", "First trimester"),
                Triple(14..27, "दूसरी तिमाही", "Second trimester"),
                Triple(28..42, "तीसरी तिमाही", "Third trimester"),
            ).forEach { (range, hi, en) ->
                val stateWord = when {
                    currentWeek > range.last -> env.primary("पूरी हुई", "Complete")
                    currentWeek in range -> env.primary("अभी यहाँ हैं", "You are here")
                    else -> env.primary("आने वाली", "Ahead")
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        env.primary(hi, en),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        env.primary(
                            "सप्ताह ${range.first}–${range.last} · $stateWord",
                            "Weeks ${range.first}–${range.last} · $stateWord",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                // Petal strip: one tick per week in this trimester.
                Row(
                    Modifier.fillMaxWidth()
                        .semantics {
                            contentDescription = env.primary(
                                "$hi, $stateWord", "$en, $stateWord",
                            )
                        },
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    range.forEach { w ->
                        androidx.compose.foundation.layout.Box(
                            Modifier.weight(1f).height(10.dp)
                                .background(
                                    color = when {
                                        w == currentWeek ->
                                            MaterialTheme.colorScheme.tertiary
                                        w < currentWeek ->
                                            MaterialTheme.colorScheme.secondary
                                        else ->
                                            MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                )
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                range.chunked(5).forEach { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { w ->
                            val isCurrent = w == currentWeek
                            val isDone = w < currentWeek
                            androidx.compose.material3.Surface(
                                onClick = { env.openWeek(w) },
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    isCurrent ->
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    isDone ->
                                        MaterialTheme.colorScheme.secondaryContainer
                                    else ->
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                },
                                contentColor = when {
                                    isCurrent ->
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    isDone ->
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isCurrent) 2.dp else 1.dp,
                                    if (isCurrent) MaterialTheme.colorScheme.tertiary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                                    .semantics {
                                        contentDescription = env.primary(
                                            "सप्ताह $w" + when {
                                                isCurrent -> ", यह सप्ताह"
                                                isDone -> ", बीता हुआ"
                                                else -> ""
                                            },
                                            "Week $w" + when {
                                                isCurrent -> ", this week"
                                                isDone -> ", completed"
                                                else -> ""
                                            },
                                        )
                                    },
                            ) {
                                BoxCenterText(
                                    when {
                                        isCurrent -> "● $w"
                                        isDone -> "✓ $w"
                                        else -> "$w"
                                    },
                                )
                            }
                        }
                        repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text(env.primary("विषय खोजें", "Search topics")) },
                leadingIcon = {
                    androidx.compose.material3.Icon(
                        MaaIcons.Search, contentDescription = null,
                    )
                },
                singleLine = true, shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            if (filtered.isEmpty()) {
                EmptyState(
                    titleHindi = env.primary(
                        "कोई विषय नहीं मिला", "No topic found",
                    ),
                    messageHindi = env.primary(
                        "दूसरा शब्द लिखकर देखें, या खोज साफ़ करें।",
                        "Try another word, or clear the search.",
                    ),
                    actionHindi = env.primary("खोज साफ़ करें", "Clear search"),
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

@Composable
private fun BoxCenterText(text: String) {
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize().padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun WeekGuideScreen(env: AppEnv, week: Int) {
    val guide = weekGuides.firstOrNull { it.week == week } ?: weekGuides.last()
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
                Text(env.primary("मदद", "Help"), style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(8.dp))
        // Arch artwork hero.
        androidx.compose.material3.Surface(
            shape = RoundedCornerShape(topStart = 160.dp, topEnd = 160.dp,
                bottomStart = 24.dp, bottomEnd = 24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BloomHeroVisual(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 10.dp),
                variant = guide.week % 3,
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
        Spacer(Modifier.height(16.dp))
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
        Spacer(Modifier.height(20.dp))
        // Lane D: categorized baby/mom cards with like/save/share.
        Text(
            env.primary("इस सप्ताह के कार्ड", "This week's cards"),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(12.dp))
        weekCardsFor(guide.week).forEach { card ->
            // Colour means something: blush = baby, sage = body/nutrition,
            // apricot = feelings, neutral = facts (never index-cycled).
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
            Text(env.primary("यह विषय नहीं मिला।", "Topic not found."),
                style = MaterialTheme.typography.bodyLarge)
            return@Column
        }
        Spacer(Modifier.height(12.dp))
        Text(env.primary(topic.titleHi, topic.titleEn),
            style = MaterialTheme.typography.displaySmall)
        val secondaryTitle = env.secondary(topic.titleHi, topic.titleEn)
        if (secondaryTitle.isNotEmpty() &&
            secondaryTitle != env.primary(topic.titleHi, topic.titleEn)
        ) {
            Text(secondaryTitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Text(para, style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 16.dp))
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

/** Topic glyphs by meaning — never by list position. */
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

/** MaterialTheme.colorScheme.primaryContainer only for baby topics; everything else neutral. */
private fun topicTone(id: String): PillTone = when (id) {
    "breastfeeding", "newborn_care", "baby_vaccines_checks" -> PillTone.Blush
    else -> PillTone.Neutral
}
