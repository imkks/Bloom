package com.maasaathi.app.feature

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.BabyNamesCatalog
import com.maasaathi.app.content.CatalogBabyName
import com.maasaathi.app.content.DailyArticle
import com.maasaathi.app.content.FaqItem
import com.maasaathi.app.content.LearnTopic
import com.maasaathi.app.content.MealPlan25Recipe
import com.maasaathi.app.content.PracticalGuideArticle
import com.maasaathi.app.content.QuickTip
import com.maasaathi.app.content.Recipe
import com.maasaathi.app.content.SuggestedQuestion
import com.maasaathi.app.content.WeekGuide
import com.maasaathi.app.content.birthPlanCategories
import com.maasaathi.app.content.listTemplates
import com.maasaathi.app.content.shoppingCategories
import com.maasaathi.app.content.weeklyTodoItems
import com.maasaathi.app.content.FaqCategory
import com.maasaathi.app.content.GuideDeckKind
import com.maasaathi.app.content.QuickTipTheme
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.guideStepsFor
import com.maasaathi.app.content.learnTopics
import com.maasaathi.app.content.pregnancyFaqs
import com.maasaathi.app.content.questionCategories
import com.maasaathi.app.content.quickTipsForWeek
import com.maasaathi.app.content.allRecipes58
import com.maasaathi.app.content.weekGuides
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMedia
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Explore sub-screens (EN + HI, TTS-enabled). Records stay on the phone;
 * guide illustrations download once, then work offline.
 *  - [QuickTipsScreen]: 6 tips a week, weeks 4..40
 *  - [FaqHubScreen]: 36 FAQs, 6 categories
 *  - [IllustratedGuidesScreen]: labour positions (8) + breastfeeding holds (6)
 *  - [PracticalGuidesScreen]: 51 illustrated guides
 *  - [UniversalSearchScreen]: weeks, topics, guides, daily articles, meals,
 *    recipes, FAQs, questions, tips, birth plan, lists, 12,498 names
 */

@Composable
private fun ExploreSubHeader(env: AppEnv, titleHi: String, titleEn: String, subHi: String, subEn: String) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Spacer(Modifier.weight(1f))
        BloomWordmark()
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.width(72.dp))
    }
    Spacer(Modifier.height(8.dp))
    Text(env.primary(titleHi, titleEn), style = MaterialTheme.typography.displaySmall)
    Spacer(Modifier.height(6.dp))
    Text(
        env.primary(subHi, subEn),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(16.dp))
}

// ------------------------------------------------------------------ Quick Tips

@Composable
fun QuickTipsScreen(env: AppEnv) {
    val due = env.profile.dueDate ?: LocalDate.now().plusWeeks(16)
    val initialWeek = PregnancyMath.contentWeek(due, LocalDate.now()).coerceIn(4, 40)
    var week by rememberSaveable { mutableIntStateOf(initialWeek) }
    var themeFilter by rememberSaveable { mutableStateOf("all") }
    val tips = quickTipsForWeek(week).filter {
        themeFilter == "all" || it.theme.key == themeFilter
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            "त्वरित सुझाव · सप्ताह $week", "Quick tips · Week $week",
            "6 सुझाव · गतिविधि, खाना, शिशु, शरीर, सेहत",
            "6 tips · activity, food, baby, body, health",
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = themeFilter == "all",
                onClick = { themeFilter = "all" },
                label = { Text(env.primary("सभी", "All")) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            QuickTipTheme.entries.forEach { t ->
                FilterChip(
                    selected = themeFilter == t.key,
                    onClick = { themeFilter = t.key },
                    label = { Text(env.primary(t.labelHi, t.labelEn)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BloomOutlinedButton(
                text = env.primary("← पिछला सप्ताह", "← Prev week"),
                onClick = { if (week > 4) week -= 1 },
            )
            BloomOutlinedButton(
                text = env.primary("अगला सप्ताह →", "Next week →"),
                onClick = { if (week < 40) week += 1 },
            )
        }
        Spacer(Modifier.height(16.dp))
        tips.forEach { tip ->
            val tone = when (tip.theme) {
                QuickTipTheme.YourBaby -> PillTone.Blush
                QuickTipTheme.DidYouKnow -> PillTone.Apricot
                QuickTipTheme.Activity, QuickTipTheme.Nutrition -> PillTone.Sage
                else -> PillTone.Neutral
            }
            BloomCard(corner = 26) {
                StatusPill(env.primary(tip.theme.labelHi, tip.theme.labelEn), tone = tone)
                Spacer(Modifier.height(10.dp))
                Text(env.primary(tip.textHi, tip.textEn), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(12.dp))
                ListenButton(
                    onClick = { env.speak(tip.textHi, tip.textEn) },
                    labelHindi = env.primary("सुनें", "Listen"),
                    durationText = env.listenDuration(tip.textHi, tip.textEn),
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        OfflineLine(
            text = env.primary(
                "रिकॉर्ड इसी फ़ोन में · चित्र एक बार डाउनलोड, फिर ऑफ़लाइन",
                "Records stay on this phone · Illustrations download once, then offline",
            ),
        )
        Spacer(Modifier.height(28.dp))
    }
}

// ------------------------------------------------------------------ FAQ Hub

@Composable
fun FaqHubScreen(env: AppEnv) {
    // Search deep link: faqQuery carries an FAQ id (or query text).
    val preselect = remember { NavPreselect.faqQuery.also { NavPreselect.faqQuery = null } }
    var query by rememberSaveable {
        mutableStateOf(preselect?.takeIf { id -> pregnancyFaqs.none { it.id == id } } ?: "")
    }
    var selectedCat by rememberSaveable { mutableStateOf("all") }
    var openId by rememberSaveable {
        mutableStateOf(preselect?.takeIf { id -> pregnancyFaqs.any { it.id == id } } ?: "")
    }

    val filtered = pregnancyFaqs.filter { faq ->
        (selectedCat == "all" || faq.category.key == selectedCat) &&
            (query.isBlank() ||
                faq.questionEn.contains(query, true) ||
                faq.questionHi.contains(query) ||
                faq.answerEn.contains(query, true) ||
                faq.answerHi.contains(query))
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            "सामान्य सवाल-जवाब (FAQ)", "Pregnancy FAQs",
            "36 सवाल · लक्षण, खाना, नींद, स्कैन, प्रसव, नवजात",
            "36 answers · symptoms, food, sleep, scans, labour, newborn",
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(env.primary("सवाल खोजें", "Search FAQs")) },
            leadingIcon = { Icon(MaaIcons.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedCat == "all",
                onClick = { selectedCat = "all" },
                label = { Text(env.primary("सभी (${pregnancyFaqs.size})", "All (${pregnancyFaqs.size})")) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            FaqCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCat == cat.key,
                    onClick = { selectedCat = cat.key },
                    label = { Text(env.primary(cat.labelHi, cat.labelEn)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (filtered.isEmpty()) {
            EmptyState(
                titleHindi = env.primary("कोई सवाल नहीं मिला", "No matching FAQ"),
                messageHindi = env.primary("दूसरा शब्द लिखकर देखें।", "Try a different keyword."),
                actionHindi = env.primary("खोज साफ़ करें", "Clear search"),
                onAction = { query = ""; selectedCat = "all" },
                icon = MaaIcons.Search,
            )
        }
        filtered.forEach { faq ->
            val open = openId == faq.id
            BloomCard(
                color = if (open) MaterialTheme.colorScheme.surfaceContainerLow
                else MaterialTheme.colorScheme.surfaceContainerLowest,
                corner = 24,
                onClick = { openId = if (open) "" else faq.id },
            ) {
                StatusPill(
                    env.primary(faq.category.labelHi, faq.category.labelEn),
                    tone = PillTone.Neutral,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    env.primary(faq.questionHi, faq.questionEn),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (open) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        env.primary(faq.answerHi, faq.answerEn),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(12.dp))
                    ListenButton(
                        onClick = {
                            env.speak(
                                "${faq.questionHi} ${faq.answerHi}",
                                "${faq.questionEn} ${faq.answerEn}",
                            )
                        },
                        labelHindi = env.primary("सुनें", "Listen"),
                        durationText = env.listenDuration(faq.answerHi, faq.answerEn),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "यह सामान्य जानकारी है (मसौदा — चिकित्सकीय समीक्षा बाकी)। व्यक्तिगत सलाह के लिए अपनी दाई या डॉक्टर से पूछें।",
                "General draft information pending clinical review. Always follow your own midwife or doctor.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}

// ------------------------------------------------------------------ Visual care guides

@Composable
fun IllustratedGuidesScreen(env: AppEnv) {
    var deckName by rememberSaveable { mutableStateOf(GuideDeckKind.LabourPositions.name) }
    val deck = GuideDeckKind.entries.firstOrNull { it.name == deckName }
        ?: GuideDeckKind.LabourPositions
    val steps = guideStepsFor(deck)
    // Both deck illustrations download ahead, so switching decks is instant.
    LaunchedEffect(Unit) {
        BloomMedia.prefetch(env.context, listOf("days/day209.webp", "days/day233.webp"))
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            "मुद्रा और देखभाल गाइड", "Visual care guides",
            "8 प्रसव मुद्राएँ · 6 स्तनपान मुद्राएँ",
            "8 labour positions · 6 breastfeeding holds",
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GuideDeckKind.entries.forEach { kind ->
                FilterChip(
                    selected = deck == kind,
                    onClick = { deckName = kind.name },
                    label = { Text(env.primary(kind.titleHi, kind.titleEn)) },
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        // One real illustration per deck, in place. Per-step stock images
        // would imply a position they do not show, so steps stay numbered.
        BloomMediaImage(
            relativePath = if (deck == GuideDeckKind.LabourPositions)
                "days/day209.webp" else "days/day233.webp",
            tier = MediaTier.Cdn,
            contentDescription = env.primary(deck.titleHi, deck.titleEn),
            contentScale = ContentScale.Crop,
            maxDimensionPx = 960,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.7f)
                .clip(RoundedCornerShape(24.dp)),
        )
        Spacer(Modifier.height(16.dp))
        steps.forEachIndexed { idx, step ->
            BloomCard(corner = 28) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "${idx + 1}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary(step.titleHi, step.titleEn),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            env.primary(step.whenHelpfulHi, step.whenHelpfulEn),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    env.primary(step.howToHi, step.howToEn),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(12.dp))
                ListenButton(
                    onClick = {
                        env.speak(
                            "${step.titleHi}। ${step.howToHi}",
                            "${step.titleEn}. ${step.howToEn}",
                        )
                    },
                    labelHindi = env.primary("सुनें", "Listen"),
                    durationText = env.listenDuration(step.howToHi, step.howToEn),
                )
            }
            Spacer(Modifier.height(14.dp))
        }
        OfflineLine(
            text = env.primary(
                "रिकॉर्ड इसी फ़ोन में · चित्र एक बार डाउनलोड, फिर ऑफ़लाइन",
                "Records stay on this phone · Illustrations download once, then offline",
            ),
        )
        Spacer(Modifier.height(28.dp))
    }
}

// ------------------------------------------------------------------ Practical Guides (7 categories, 51 articles)

@Composable
fun PracticalGuidesScreen(env: AppEnv) {
    // 84 KB JSON parse off the main thread.
    val categories by produceState(initialValue = emptyList()) {
        value = withContext(Dispatchers.IO) {
            RichResourceCatalogs.practicalGuides(env.context)
        }
    }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()

    var query by rememberSaveable { mutableStateOf("") }
    var selectedCat by rememberSaveable { mutableStateOf("all") }
    // Search deep link: open the exact guide, once.
    val preselect = remember { NavPreselect.guideId.also { NavPreselect.guideId = null } }
    var openArticleId by rememberSaveable { mutableStateOf(preselect ?: "") }

    val allArticles = remember(categories) {
        categories.flatMap { cat -> cat.articles.map { cat to it } }
    }
    val filtered = remember(allArticles, query, selectedCat) {
        val q = query.trim()
        allArticles.filter { (cat, art) ->
            (selectedCat == "all" || cat.key == selectedCat) &&
                (q.isEmpty() ||
                    art.title.contains(q, true) ||
                    art.body.contains(q, true) ||
                    cat.title.contains(q, true))
        }
    }
    // Prefetch the first visible thumbnails (bounded, deduped) so the list
    // renders with images in place instead of popping in while scrolling.
    LaunchedEffect(filtered) {
        BloomMedia.prefetch(env.context, filtered.map { it.second.image })
    }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            "व्यावहारिक गाइड (${allArticles.size})", "Practical guides (${allArticles.size})",
            "खाना, व्यायाम, आराम, सुरक्षा, प्रसव",
            "Food, exercise, rest, safety, birth",
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(env.primary("गाइड खोजें", "Search guides")) },
            leadingIcon = { Icon(MaaIcons.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedCat == "all",
                onClick = { selectedCat = "all" },
                label = { Text(env.primary("सभी (${allArticles.size})", "All (${allArticles.size})")) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCat == cat.key,
                    onClick = { selectedCat = cat.key },
                    label = { Text("${cat.title} (${cat.articles.size})") },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (categories.isEmpty()) {
            Text(
                env.primary("गाइड लोड हो रहे हैं…", "Loading guides…"),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (filtered.isEmpty()) {
            EmptyState(
                titleHindi = env.primary("कोई गाइड नहीं मिला", "No matching guide"),
                messageHindi = env.primary("दूसरा शब्द आज़माएँ।", "Try a different keyword."),
                actionHindi = env.primary("खोज साफ़ करें", "Clear filter"),
                onAction = { query = ""; selectedCat = "all" },
                icon = MaaIcons.Search,
            )
        }
        LazyColumn(Modifier.weight(1f)) {
            items(filtered, key = { it.second.id }) { (cat, art) ->
                val open = openArticleId == art.id
                val saveId = "guide:${art.id}"
                val isSaved = saveId in savedIds
                BloomCard(
                    color = if (open) MaterialTheme.colorScheme.surfaceContainerLow
                    else MaterialTheme.colorScheme.surfaceContainerLowest,
                    corner = 26,
                    onClick = { openArticleId = if (open) "" else art.id },
                ) {
                    if (open && art.image.isNotBlank()) {
                        BloomMediaImage(
                            relativePath = art.image,
                            tier = MediaTier.Cdn,
                            contentDescription = art.title,
                            contentScale = ContentScale.Crop,
                            maxDimensionPx = 800,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.55f)
                                .clip(RoundedCornerShape(18.dp)),
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!open && art.image.isNotBlank()) {
                            // Thumbnail in place: see it before tapping.
                            BloomMediaImage(
                                relativePath = art.image,
                                tier = MediaTier.Cdn,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                maxDimensionPx = 320,
                                modifier = Modifier.size(72.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                            Spacer(Modifier.width(14.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(cat.title, tone = PillTone.Neutral)
                                if (isSaved) {
                                    StatusPill(env.primary("सहेजा ♥", "Saved ♥"), tone = PillTone.Sage)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                art.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = if (open) Int.MAX_VALUE else 2,
                            )
                            if (!open) {
                                Text(
                                    art.body.take(140).trimEnd() +
                                        if (art.body.length > 140) "…" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                    if (open) {
                        Spacer(Modifier.height(10.dp))
                        art.body.split("\n\n").forEach { para ->
                            Text(
                                para,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(bottom = 10.dp),
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BloomOutlinedButton(
                                text = if (isSaved) env.primary("सहेजा गया", "Saved")
                                else env.primary("सहेजें", "Save"),
                                icon = MaaIcons.Bookmark,
                                onClick = {
                                    env.scope.launch {
                                        if (isSaved) env.dao.unsaveTopic(saveId)
                                        else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            ListenButton(
                                onClick = { env.speak("${art.title}। ${art.body}", "${art.title}. ${art.body}") },
                                labelHindi = env.primary("सुनें", "Listen"),
                                durationText = env.listenDuration(art.body, art.body),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            item {
                Text(
                    env.primary(
                        "सामान्य जानकारी (मसौदा — चिकित्सकीय समीक्षा बाकी)। अपनी दाई या डॉक्टर की सलाह पहले।",
                        "General draft information, pending clinical review. Your midwife or doctor comes first.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OfflineLine(
                    text = env.primary(
                        "रिकॉर्ड इसी फ़ोन में · चित्र एक बार डाउनलोड, फिर ऑफ़लाइन",
                        "Records stay on this phone · Illustrations download once, then offline",
                    ),
                )
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}


// ------------------------------------------------------------------ Search Bloom

private data class SearchResults(
    val topics: List<LearnTopic> = emptyList(),
    val guides: List<PracticalGuideArticle> = emptyList(),
    val daily: List<DailyArticle> = emptyList(),
    val weeks: List<WeekGuide> = emptyList(),
    val faqs: List<FaqItem> = emptyList(),
    val recipes: List<Recipe> = emptyList(),
    val meals: List<MealPlan25Recipe> = emptyList(),
    val questions: List<SuggestedQuestion> = emptyList(),
    val tips: List<QuickTip> = emptyList(),
    val birthPlan: List<Pair<String, String>> = emptyList(),
    val lists: List<Pair<String, String>> = emptyList(),
    val names: List<CatalogBabyName> = emptyList(),
) {
    val total: Int
        get() = topics.size + guides.size + daily.size + weeks.size + faqs.size +
            recipes.size + meals.size + questions.size + tips.size +
            birthPlan.size + lists.size + names.size
}

@Composable
fun UniversalSearchScreen(env: AppEnv) {
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim()

    // Heavy catalogs parse off the main thread, once.
    val catalogs by produceState(
        initialValue = Triple(
            emptyList<CatalogBabyName>(),
            emptyList<PracticalGuideArticle>(),
            Pair(emptyList<DailyArticle>(), emptyList<MealPlan25Recipe>()),
        ),
    ) {
        value = withContext(Dispatchers.IO) {
            Triple(
                BabyNamesCatalog.load(env.context),
                RichResourceCatalogs.practicalGuides(env.context)
                    .flatMap { it.articles },
                Pair(
                    RichResourceCatalogs.dailyArticlesMap(env.context).values
                        .sortedBy { it.day },
                    RichResourceCatalogs.mealPlan25(env.context),
                ),
            )
        }
    }
    val (allNames, allGuides, dailyAndMeals) = catalogs
    val (allDaily, allMeals) = dailyAndMeals
    val loaded = allNames.isNotEmpty()

    // Whole-index scan off the main thread; a new keystroke cancels the old.
    var results by remember { mutableStateOf(SearchResults()) }
    LaunchedEffect(q, catalogs) {
        results = withContext(Dispatchers.Default) {
            if (q.length < 2) SearchResults() else SearchResults(
                topics = learnTopics.filter {
                    it.titleEn.contains(q, true) || it.titleHi.contains(q) ||
                        it.summaryEn.contains(q, true) || it.summaryHi.contains(q) ||
                        it.bodyEn.contains(q, true) || it.bodyHi.contains(q)
                }.take(6),
                guides = allGuides.filter {
                    it.title.contains(q, true) || it.body.contains(q, true)
                }.take(6),
                daily = allDaily.filter { it.title.contains(q, true) }.take(6),
                weeks = weekGuides.filter {
                    "week ${it.week}".contains(q, true) ||
                        "सप्ताह ${it.week}".contains(q) ||
                        it.babySizeEn.contains(q, true) || it.babySizeHi.contains(q) ||
                        it.babyEn.contains(q, true) || it.bodyEn.contains(q, true) ||
                        it.babyHi.contains(q) || it.bodyHi.contains(q)
                }.take(6),
                faqs = pregnancyFaqs.filter {
                    it.questionEn.contains(q, true) || it.questionHi.contains(q) ||
                        it.answerEn.contains(q, true) || it.answerHi.contains(q)
                }.take(6),
                recipes = allRecipes58.filter {
                    it.titleEn.contains(q, true) || it.titleHi.contains(q) ||
                        it.noteEn.contains(q, true) || it.noteHi.contains(q)
                }.take(6),
                meals = allMeals.filter {
                    it.title.contains(q, true) || it.meal.contains(q, true) ||
                        it.ingredients.any { ing -> ing.contains(q, true) }
                }.take(6),
                questions = questionCategories.flatMap { it.questions }.filter {
                    it.textEn.contains(q, true) || it.textHi.contains(q)
                }.take(5),
                tips = (4..40).flatMap { quickTipsForWeek(it) }
                    .distinctBy { it.textEn }
                    .filter { it.textEn.contains(q, true) || it.textHi.contains(q) }
                    .take(5),
                birthPlan = birthPlanCategories.flatMap { cat ->
                    cat.items.filter {
                        it.labelEn.contains(q, true) || it.labelHi.contains(q) ||
                            cat.titleEn.contains(q, true) || cat.titleHi.contains(q)
                    }.map {
                        env.primary(it.labelHi, it.labelEn) to
                            env.primary(cat.titleHi, cat.titleEn)
                    }
                }.take(5),
                lists = (
                    listTemplates.flatMap { tpl ->
                        tpl.items.filter {
                            it.labelEn.contains(q, true) || it.labelHi.contains(q)
                        }.map {
                            env.primary(it.labelHi, it.labelEn) to
                                env.primary(tpl.titleHi, tpl.titleEn)
                        }
                    } + shoppingCategories.flatMap { cat ->
                        cat.items.filter {
                            it.labelEn.contains(q, true) || it.labelHi.contains(q)
                        }.map {
                            env.primary(it.labelHi, it.labelEn) to
                                env.primary(cat.titleHi, cat.titleEn)
                        }
                    } + weeklyTodoItems.filter {
                        it.labelEn.contains(q, true) || it.labelHi.contains(q)
                    }.map {
                        env.primary(it.labelHi, it.labelEn) to
                            env.primary("सप्ताह ${it.week} काम", "Week ${it.week} to-dos")
                    }
                    ).take(6),
                names = BabyNamesCatalog.filter(allNames, query = q).take(8),
            )
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            "Bloom में खोजें", "Search Bloom",
            "गाइड, खाना, सवाल, नाम — सब एक जगह",
            "Guides, food, questions, names — one search",
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(env.primary("खोजें", "Search")) },
            leadingIcon = { Icon(MaaIcons.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "51 गाइड · 294 दिन · 58 व्यंजन · 125 भोजन · ${if (loaded) allNames.size else 12498} नाम",
                "51 guides · 294 days · 58 recipes · 125 meals · ${if (loaded) allNames.size else 12498} names",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))

        if (q.length < 2) {
            // Tappable suggestions; every Hindi term matches real content.
            val suggestions = if (env.hindi) {
                listOf("आयरन", "नींद", "स्तनपान", "खिचड़ी", "सप्ताह 20", "आरव")
            } else {
                listOf("iron", "sleep", "breastfeeding", "khichdi", "week 20", "Aarav")
            }
            Text(
                env.primary("आजमाएँ", "Try"),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                suggestions.forEach { s ->
                    FilterChip(
                        selected = false,
                        onClick = { query = s },
                        label = { Text(s) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        } else if (!loaded) {
            Text(
                env.primary("खोज तैयार हो रही है…", "Preparing search…"),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (results.total == 0) {
            EmptyState(
                titleHindi = env.primary("कुछ नहीं मिला", "Nothing found"),
                messageHindi = env.primary("दूसरा शब्द आज़माएँ।", "Try another word."),
                actionHindi = env.primary("साफ़ करें", "Clear"),
                onAction = { query = "" },
                icon = MaaIcons.Search,
            )
        } else {
            if (results.guides.isNotEmpty()) {
                SearchSection(env.primary("गाइड", "Guides"))
                results.guides.forEach { g ->
                    SectionRow(
                        titleHindi = g.title,
                        subtitle = g.body.take(100),
                        icon = MaaIcons.Care,
                        tone = PillTone.Sage,
                        onClick = {
                            NavPreselect.guideId = g.id
                            env.navigate(Route.PracticalGuides)
                        },
                    )
                }
            }
            if (results.topics.isNotEmpty()) {
                SearchSection(env.primary("विषय", "Topics"))
                results.topics.forEach { t ->
                    SectionRow(
                        titleHindi = env.primary(t.titleHi, t.titleEn),
                        subtitle = env.primary(t.summaryHi, t.summaryEn),
                        icon = MaaIcons.Learn,
                        onClick = { env.openTopic(t.id) },
                    )
                }
            }
            if (results.daily.isNotEmpty()) {
                SearchSection(env.primary("रोज़ का लेख", "Daily articles"))
                results.daily.forEach { d ->
                    SectionRow(
                        titleHindi = d.title,
                        subtitle = env.primary("दिन ${d.day}", "Day ${d.day}"),
                        icon = MaaIcons.Calendar,
                        tone = PillTone.Blush,
                        onClick = { env.navigate(Route.DayByDay) },
                    )
                }
            }
            if (results.weeks.isNotEmpty()) {
                SearchSection(env.primary("सप्ताह", "Weeks"))
                results.weeks.forEach { w ->
                    SectionRow(
                        titleHindi = env.primary(
                            "सप्ताह ${w.week}: ${w.babySizeHi}",
                            "Week ${w.week}: ${w.babySizeEn}",
                        ),
                        subtitle = env.primary(w.babyHi, w.babyEn),
                        icon = MaaIcons.Calendar,
                        tone = PillTone.Blush,
                        onClick = { env.openWeek(w.week) },
                    )
                }
            }
            if (results.faqs.isNotEmpty()) {
                SearchSection(env.primary("सवाल-जवाब", "FAQs"))
                results.faqs.forEach { f ->
                    SectionRow(
                        titleHindi = env.primary(f.questionHi, f.questionEn),
                        subtitle = env.primary(f.answerHi, f.answerEn),
                        icon = MaaIcons.Learn,
                        onClick = {
                            NavPreselect.faqQuery = f.id
                            env.navigate(Route.FaqHub)
                        },
                    )
                }
            }
            if (results.recipes.isNotEmpty()) {
                SearchSection(env.primary("व्यंजन", "Recipes"))
                results.recipes.forEach { r ->
                    SectionRow(
                        titleHindi = env.primary(r.titleHi, r.titleEn),
                        subtitle = env.primary(
                            "${r.minutes} मिनट · ${r.noteHi}",
                            "${r.minutes} min · ${r.noteEn}",
                        ),
                        icon = MaaIcons.Meal,
                        onClick = { env.openRecipe(r.id) },
                    )
                }
            }
            if (results.meals.isNotEmpty()) {
                SearchSection(env.primary("भोजन योजना", "Meal plan"))
                results.meals.forEach { m ->
                    SectionRow(
                        titleHindi = m.title,
                        subtitle = env.primary(
                            "दिन ${m.day} · ${m.minutes} मिनट",
                            "Day ${m.day} · ${m.meal} · ${m.minutes} min",
                        ),
                        icon = MaaIcons.Meal,
                        tone = PillTone.Sage,
                        onClick = {
                            NavPreselect.mealQuery = m.title
                            env.navigate(Route.MealPlans)
                        },
                    )
                }
            }
            if (results.questions.isNotEmpty()) {
                SearchSection(env.primary("डॉक्टर के सवाल", "Doctor questions"))
                results.questions.forEach { sq ->
                    SectionRow(
                        titleHindi = env.primary(sq.textHi, sq.textEn),
                        icon = MaaIcons.Care,
                        onClick = {
                            NavPreselect.questionKey = sq.key
                            env.navigate(Route.Questions)
                        },
                    )
                }
            }
            if (results.tips.isNotEmpty()) {
                SearchSection(env.primary("त्वरित सुझाव", "Quick tips"))
                results.tips.forEach { tip ->
                    SectionRow(
                        titleHindi = env.primary(tip.textHi, tip.textEn),
                        subtitle = env.primary(
                            "सप्ताह ${tip.week} · ${tip.theme.labelHi}",
                            "Week ${tip.week} · ${tip.theme.labelEn}",
                        ),
                        icon = MaaIcons.Leaf,
                        tone = PillTone.Apricot,
                        onClick = { env.navigate(Route.QuickTips) },
                    )
                }
            }
            if (results.birthPlan.isNotEmpty()) {
                SearchSection(env.primary("जन्म योजना", "Birth plan"))
                results.birthPlan.forEach { (label, cat) ->
                    SectionRow(
                        titleHindi = label,
                        subtitle = cat,
                        icon = MaaIcons.Prepare,
                        onClick = { env.navigate(Route.BirthPlan) },
                    )
                }
            }
            if (results.lists.isNotEmpty()) {
                SearchSection(env.primary("सूचियाँ", "Lists"))
                results.lists.forEach { (label, where) ->
                    SectionRow(
                        titleHindi = label,
                        subtitle = where,
                        icon = MaaIcons.Check,
                        onClick = { env.navigate(Route.Lists) },
                    )
                }
            }
            if (results.names.isNotEmpty()) {
                SearchSection(env.primary("शिशु के नाम", "Baby names"))
                results.names.forEach { n ->
                    SectionRow(
                        titleHindi = if (env.hindi && n.nameHi != n.name) {
                            "${n.nameHi} (${n.name})"
                        } else {
                            n.name
                        },
                        subtitle = "${n.meaningEn} · ${n.origin}",
                        icon = MaaIcons.Names,
                        tone = PillTone.Blush,
                        onClick = {
                            NavPreselect.nameQuery = n.name
                            env.navigate(Route.BabyNames)
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun SearchSection(title: String) {
    Spacer(Modifier.height(12.dp))
    Text(title, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(8.dp))
}
