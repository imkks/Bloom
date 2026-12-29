package com.maasaathi.app.feature

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMedia
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.RowListenButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Explore sub-screens (EN + HI, TTS-enabled).
 *  - [QuickTipsScreen]: this week's 3 original tips (baby/body/food tips
 *    would reprint the week guide, so they are not repeated here)
 *  - [FaqHubScreen]: pregnancy FAQs
 *  - [IllustratedGuidesScreen]: labour positions + breastfeeding holds
 *  - [PracticalGuidesScreen]: illustrated guides, thumbnail + title
 *  - [UniversalSearchScreen]: one search over everything
 */

@Composable
private fun ExploreSubHeader(
    env: AppEnv, titleHi: String, titleEn: String,
    subHi: String = "", subEn: String = "",
) {
    Spacer(Modifier.height(12.dp))
    BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
    Spacer(Modifier.height(8.dp))
    Text(env.primary(titleHi, titleEn), style = MaterialTheme.typography.displaySmall)
    if (subEn.isNotEmpty()) {
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(subHi, subEn),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Spacer(Modifier.height(16.dp))
}

/** Offline honesty as one quiet chip, not a footer paragraph. */
@Composable
private fun OfflineChip(env: AppEnv) {
    StatusPill(
        env.primary("एक बार डाउनलोड · फिर ऑफ़लाइन", "Downloads once · then offline"),
        tone = PillTone.Neutral,
    )
}

/** Clinical-review honesty stays visible, as a chip. */
@Composable
private fun DraftChip(env: AppEnv) {
    StatusPill(
        env.primary("मसौदा · चिकित्सकीय समीक्षा बाकी", "Draft · clinical review pending"),
        tone = PillTone.Apricot,
    )
}

/** Content with no Hindi text yet says so, instead of switching silently. */
@Composable
private fun EnglishOnlyChip(env: AppEnv, hi: String, en: String) {
    if (env.hindi) {
        StatusPill(env.primary(hi, en), tone = PillTone.Apricot)
        Spacer(Modifier.height(12.dp))
    }
}

// ------------------------------------------------------------------ Quick Tips

@Composable
fun QuickTipsScreen(env: AppEnv) {
    // No invented week: tips are week-specific, so without a due date
    // there is no honest set to show (demo sets a sample due date).
    val week = env.profile.dueDate?.let {
        PregnancyMath.contentWeek(it, LocalDate.now()).coerceIn(4, 40)
    }
    // Baby/body/nutrition tips reprint the week guide; keep only the
    // three pools that add something new.
    val tips = (week?.let { quickTipsForWeek(it) } ?: emptyList()).filter {
        it.theme == QuickTipTheme.Activity ||
            it.theme == QuickTipTheme.Health ||
            it.theme == QuickTipTheme.DidYouKnow
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            if (week != null) "त्वरित सुझाव · सप्ताह $week" else "त्वरित सुझाव",
            if (week != null) "Quick tips · Week $week" else "Quick tips",
        )
        if (week == null) {
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    env.primary(
                        "सुझाव आपके सप्ताह के हिसाब से होते हैं — संभावित तारीख़ दें।",
                        "Tips follow your week — add your due date to see them.",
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
        tips.forEach { tip ->
            BloomCard(corner = 24) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        env.primary(tip.theme.labelHi, tip.theme.labelEn),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    RowListenButton(
                        onClick = { env.speak(tip.textHi, tip.textEn) },
                        contentDescription = env.primary("सुनें", "Listen"),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(env.primary(tip.textHi, tip.textEn), style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.height(12.dp))
        }
        OfflineChip(env)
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
    var showFilters by rememberSaveable { mutableStateOf(false) }
    // Not saveable: re-entering FAQ starts from the short list again.
    var showAll by remember { mutableStateOf(false) }

    val filtered = pregnancyFaqs.filter { faq ->
        (selectedCat == "all" || faq.category.key == selectedCat) &&
            (query.isBlank() ||
                faq.questionEn.contains(query, true) ||
                faq.questionHi.contains(query) ||
                faq.answerEn.contains(query, true) ||
                faq.answerHi.contains(query))
    }
    // Default view: one top question per category, ordered for her
    // stage — not all 36 cards. Search/filter/deep-link show everything
    // that matches.
    // Null without a due date: stage ordering falls back to the
    // mid-pregnancy order instead of an invented week.
    val faqWeek = env.profile.dueDate?.let {
        PregnancyMath.contentWeek(it, LocalDate.now())
    }
    val categoryPriority = when {
        lifecycleOf(env.profile) == Lifecycle.POSTPARTUM -> listOf(
            FaqCategory.Newborn, FaqCategory.Food, FaqCategory.Sleep,
            FaqCategory.Symptoms, FaqCategory.Scans, FaqCategory.Labour,
        )
        faqWeek != null && faqWeek >= 36 -> listOf(
            FaqCategory.Labour, FaqCategory.Newborn, FaqCategory.Symptoms,
            FaqCategory.Sleep, FaqCategory.Food, FaqCategory.Scans,
        )
        faqWeek != null && faqWeek < 14 -> listOf(
            FaqCategory.Symptoms, FaqCategory.Food, FaqCategory.Scans,
            FaqCategory.Sleep, FaqCategory.Labour, FaqCategory.Newborn,
        )
        else -> listOf(
            FaqCategory.Symptoms, FaqCategory.Sleep, FaqCategory.Food,
            FaqCategory.Scans, FaqCategory.Labour, FaqCategory.Newborn,
        )
    }
    val topFaqs = categoryPriority.mapNotNull { cat ->
        pregnancyFaqs.firstOrNull { it.category == cat }
    }
    val faqTruncated = query.isBlank() && selectedCat == "all" &&
        openId.isEmpty() && !showAll
    val visibleFaqs = if (faqTruncated) topFaqs else filtered

    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(env, "सामान्य सवाल-जवाब (FAQ)", "Pregnancy FAQs")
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            BloomOutlinedButton(
                text = if (showFilters) env.primary("फ़िल्टर छिपाएँ", "Hide filters")
                else env.primary("फ़िल्टर", "Filters"),
                onClick = { showFilters = !showFilters },
            )
            if (!showFilters && selectedCat != "all") {
                Spacer(Modifier.width(12.dp))
                StatusPill(env.primary("फ़िल्टर चालू", "Filter on"), tone = PillTone.Apricot)
            }
        }
        if (showFilters) {
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCat == "all",
                    onClick = { selectedCat = "all" },
                    label = { Text(env.primary("सभी", "All")) },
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
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(Modifier.weight(1f)) {
        if (filtered.isEmpty()) {
            item {
            EmptyState(
                titleHindi = env.primary("कोई सवाल नहीं मिला", "No matching FAQ"),
                messageHindi = env.primary("दूसरा शब्द लिखकर देखें।", "Try a different keyword."),
                actionHindi = env.primary("खोज साफ़ करें", "Clear search"),
                onAction = { query = ""; selectedCat = "all" },
                icon = MaaIcons.Search,
            )
            }
        }
        items(visibleFaqs, key = { it.id }) { faq ->
            val open = openId == faq.id
            BloomCard(
                color = if (open) MaterialTheme.colorScheme.surfaceContainerLow
                else MaterialTheme.colorScheme.surfaceContainerLowest,
                corner = 24,
                contentPadding = PaddingValues(16.dp),
                onClick = { openId = if (open) "" else faq.id },
            ) {
                Text(
                    env.primary(faq.questionHi, faq.questionEn),
                    style = MaterialTheme.typography.titleLarge,
                )
                if (open) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            env.primary(faq.answerHi, faq.answerEn),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        RowListenButton(
                            onClick = {
                                env.speak(
                                    "${faq.questionHi} ${faq.answerHi}",
                                    "${faq.questionEn} ${faq.answerEn}",
                                )
                            },
                            contentDescription = env.primary("सुनें", "Listen"),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (faqTruncated) {
            item {
            BloomOutlinedButton(
                text = env.primary("सभी सवाल दिखाएँ", "Show all questions"),
                onClick = { showAll = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            }
        }
        item {
        Spacer(Modifier.height(8.dp))
        DraftChip(env)
        Spacer(Modifier.height(28.dp))
        }
        }
    }
}

// ------------------------------------------------------------------ Visual care guides

@Composable
fun IllustratedGuidesScreen(env: AppEnv) {
    var deckName by rememberSaveable {
        mutableStateOf(
            if (lifecycleOf(env.profile) == Lifecycle.POSTPARTUM)
                GuideDeckKind.BreastfeedingHolds.name
            else GuideDeckKind.LabourPositions.name
        )
    }
    val deck = GuideDeckKind.entries.firstOrNull { it.name == deckName }
        ?: GuideDeckKind.LabourPositions
    val steps = guideStepsFor(deck)
    // Both deck illustrations download ahead, so switching decks is instant.
    LaunchedEffect(Unit) {
        BloomMedia.prefetch(env.context, listOf("v2/guides/labour-prep.webp", "v2/guides/partner-support.webp"))
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(env, "मुद्रा और देखभाल गाइड", "Visual care guides")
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
                "v2/guides/labour-prep.webp" else "v2/guides/partner-support.webp",
            tier = MediaTier.Cdn,
            contentDescription = env.primary(deck.titleHi, deck.titleEn),
            contentScale = ContentScale.Crop,
            maxDimensionPx = 960,
            modifier = Modifier.fillMaxWidth().aspectRatio(2.0f)
                .clip(RoundedCornerShape(24.dp)),
        )
        Spacer(Modifier.height(16.dp))
        steps.forEachIndexed { idx, step ->
            BloomCard(corner = 28) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp),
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
                    RowListenButton(
                        onClick = {
                            env.speak(
                                "${step.titleHi}। ${step.howToHi}",
                                "${step.titleEn}. ${step.howToEn}",
                            )
                        },
                        contentDescription = env.primary("सुनें", "Listen"),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    env.primary(step.howToHi, step.howToEn),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Spacer(Modifier.height(14.dp))
        }
        OfflineChip(env)
        Spacer(Modifier.height(28.dp))
    }
}

// ------------------------------------------------------------------ Practical Guides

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
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showAll by remember { mutableStateOf(false) }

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
    // Default view: saved guides first, then the first guides — not all
    // 51 cards at once. Search/filter/deep-link show every match.
    val guidesTruncated = query.isBlank() && selectedCat == "all" &&
        openArticleId.isEmpty() && !showAll
    val visibleGuides = if (guidesTruncated) {
        val savedFirst = filtered.filter { "guide:${it.second.id}" in savedIds }
        (savedFirst + filtered.filter { "guide:${it.second.id}" !in savedIds }).take(12)
    } else filtered
    // Prefetch the visible thumbnails (bounded, deduped) so the list
    // renders with images in place instead of popping in while scrolling.
    LaunchedEffect(visibleGuides) {
        BloomMedia.prefetch(env.context, visibleGuides.map { it.second.image })
    }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(env, "व्यावहारिक गाइड", "Practical guides")
        EnglishOnlyChip(
            env,
            "ये गाइड अभी अंग्रेज़ी में हैं",
            "These guides are in English for now",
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            BloomOutlinedButton(
                text = if (showFilters) env.primary("फ़िल्टर छिपाएँ", "Hide filters")
                else env.primary("फ़िल्टर", "Filters"),
                onClick = { showFilters = !showFilters },
            )
            if (!showFilters && selectedCat != "all") {
                Spacer(Modifier.width(12.dp))
                StatusPill(env.primary("फ़िल्टर चालू", "Filter on"), tone = PillTone.Apricot)
            }
        }
        if (showFilters) {
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCat == "all",
                    onClick = { selectedCat = "all" },
                    label = { Text(env.primary("सभी", "All")) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCat == cat.key,
                        onClick = { selectedCat = cat.key },
                        label = { Text(cat.title) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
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
            items(visibleGuides, key = { it.second.id }) { (_, art) ->
                val open = openArticleId == art.id
                val saveId = "guide:${art.id}"
                val isSaved = saveId in savedIds
                BloomCard(
                    color = if (open) MaterialTheme.colorScheme.surfaceContainerLow
                    else MaterialTheme.colorScheme.surfaceContainerLowest,
                    corner = 24,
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
                                .aspectRatio(1.8f)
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
                                modifier = Modifier.size(64.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                            Spacer(Modifier.width(14.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    art.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = if (open) Int.MAX_VALUE else 2,
                                    modifier = Modifier.weight(1f),
                                )
                                if (isSaved) {
                                    Icon(
                                        MaaIcons.Bookmark,
                                        contentDescription = env.primary("सहेजा गया", "Saved"),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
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
            if (guidesTruncated && filtered.size > visibleGuides.size) {
                item {
                    BloomOutlinedButton(
                        text = env.primary("सभी गाइड दिखाएँ", "Show all guides"),
                        onClick = { showAll = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
            item {
                DraftChip(env)
                Spacer(Modifier.height(8.dp))
                OfflineChip(env)
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}


// ------------------------------------------------------------------ Search Bloom

private data class Scored<T>(val score: Int, val item: T)

/** One rendered search row; [order] is the stable tie-break. */
private data class SearchRow(
    val score: Int,
    val order: Int,
    val section: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tone: PillTone,
    val onClick: () -> Unit,
)

/** Title matches outrank body mentions; exact/prefix titles win. */
private fun matchScore(q: String, title: String, body: String = ""): Int {
    val t = title.lowercase()
    val qq = q.lowercase()
    return when {
        t == qq -> 100
        t.startsWith(qq) -> 80
        t.contains(qq) -> 60
        body.contains(q, true) -> 20
        else -> 0
    }
}

private data class SearchResults(
    val topics: List<Scored<LearnTopic>> = emptyList(),
    val guides: List<Scored<PracticalGuideArticle>> = emptyList(),
    val daily: List<Scored<DailyArticle>> = emptyList(),
    val weeks: List<Scored<WeekGuide>> = emptyList(),
    val faqs: List<Scored<FaqItem>> = emptyList(),
    val recipes: List<Scored<Recipe>> = emptyList(),
    val meals: List<Scored<MealPlan25Recipe>> = emptyList(),
    val questions: List<Scored<SuggestedQuestion>> = emptyList(),
    val tips: List<Scored<QuickTip>> = emptyList(),
    val birthPlan: List<Scored<Pair<String, String>>> = emptyList(),
    val lists: List<Scored<Pair<String, String>>> = emptyList(),
    val names: List<Scored<CatalogBabyName>> = emptyList(),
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

    // Whole-index scan off the main thread; a new keystroke cancels the
    // old. Results are ranked (title > body) and capped at ~12 rows
    // total, so search is a shortlist, not a 12-section wall. Sections
    // that land on a hub instead of the tapped item (daily, tips,
    // birth plan, lists) carry a penalty and only survive on a strong
    // match or when nothing better exists.
    var results by remember { mutableStateOf(SearchResults()) }
    LaunchedEffect(q, catalogs) {
        results = withContext(Dispatchers.Default) {
            if (q.length < 2) SearchResults() else {
                val topics = learnTopics.filter {
                    it.titleEn.contains(q, true) || it.titleHi.contains(q) ||
                        it.summaryEn.contains(q, true) || it.summaryHi.contains(q) ||
                        it.bodyEn.contains(q, true) || it.bodyHi.contains(q)
                }.map {
                    Scored(
                        maxOf(
                            matchScore(q, it.titleEn, it.summaryEn + " " + it.bodyEn),
                            matchScore(q, it.titleHi, it.summaryHi + " " + it.bodyHi),
                        ), it,
                    )
                }.sortedByDescending { it.score }.take(6)
                val guides = allGuides.filter {
                    it.title.contains(q, true) || it.body.contains(q, true)
                }.map { Scored(matchScore(q, it.title, it.body), it) }
                    .sortedByDescending { it.score }.take(6)
                val daily = allDaily.filter { it.title.contains(q, true) }
                    .map { Scored(matchScore(q, it.title) - 30, it) }
                    .sortedByDescending { it.score }.take(6)
                val weeks = weekGuides.filter {
                    "week ${it.week}".contains(q, true) ||
                        "सप्ताह ${it.week}".contains(q) ||
                        it.babySizeEn.contains(q, true) || it.babySizeHi.contains(q) ||
                        it.babyEn.contains(q, true) || it.bodyEn.contains(q, true) ||
                        it.babyHi.contains(q) || it.bodyHi.contains(q) ||
                        it.nutritionEn.contains(q, true) || it.nutritionHi.contains(q)
                }.map {
                    Scored(
                        maxOf(
                            matchScore(q, "week ${it.week} ${it.babySizeEn}", it.babyEn + " " + it.bodyEn + " " + it.nutritionEn),
                            matchScore(q, "सप्ताह ${it.week} ${it.babySizeHi}", it.babyHi + " " + it.bodyHi + " " + it.nutritionHi),
                        ), it,
                    )
                }.sortedByDescending { it.score }.take(6)
                val faqs = pregnancyFaqs.filter {
                    it.questionEn.contains(q, true) || it.questionHi.contains(q) ||
                        it.answerEn.contains(q, true) || it.answerHi.contains(q)
                }.map {
                    Scored(
                        maxOf(
                            matchScore(q, it.questionEn, it.answerEn),
                            matchScore(q, it.questionHi, it.answerHi),
                        ), it,
                    )
                }.sortedByDescending { it.score }.take(6)
                val recipes = allRecipes58.filter {
                    it.titleEn.contains(q, true) || it.titleHi.contains(q) ||
                        it.noteEn.contains(q, true) || it.noteHi.contains(q) ||
                        it.ingredientsEn.any { ing -> ing.contains(q, true) } ||
                        it.ingredientsHi.any { ing -> ing.contains(q) }
                }.map {
                    Scored(
                        maxOf(
                            matchScore(q, it.titleEn, it.noteEn + " " + it.ingredientsEn.joinToString(" ")),
                            matchScore(q, it.titleHi, it.noteHi + " " + it.ingredientsHi.joinToString(" ")),
                        ), it,
                    )
                }.sortedByDescending { it.score }.take(6)
                val meals = allMeals.filter {
                    it.title.contains(q, true) || it.meal.contains(q, true) ||
                        it.ingredients.any { ing -> ing.contains(q, true) }
                }.map {
                    Scored(
                        matchScore(q, it.title, it.meal + " " + it.ingredients.joinToString(" ")),
                        it,
                    )
                }
                    .sortedByDescending { it.score }.take(6)
                val questions = questionCategories.flatMap { it.questions }.filter {
                    it.textEn.contains(q, true) || it.textHi.contains(q)
                }.map {
                    Scored(maxOf(matchScore(q, it.textEn), matchScore(q, it.textHi)), it)
                }.sortedByDescending { it.score }.take(5)
                val tips = (4..40).flatMap { quickTipsForWeek(it) }
                    .distinctBy { it.textEn }
                    .filter { it.textEn.contains(q, true) || it.textHi.contains(q) }
                    .map {
                        Scored(
                            maxOf(matchScore(q, it.textEn), matchScore(q, it.textHi)) - 30,
                            it,
                        )
                    }.sortedByDescending { it.score }.take(5)
                val birthPlan = birthPlanCategories.flatMap { cat ->
                    cat.items.filter {
                        it.labelEn.contains(q, true) || it.labelHi.contains(q) ||
                            cat.titleEn.contains(q, true) || cat.titleHi.contains(q)
                    }.map {
                        Scored(
                            maxOf(
                                matchScore(q, it.labelEn, cat.titleEn),
                                matchScore(q, it.labelHi, cat.titleHi),
                            ) - 30,
                            env.primary(it.labelHi, it.labelEn) to
                                env.primary(cat.titleHi, cat.titleEn),
                        )
                    }
                }.sortedByDescending { it.score }.take(5)
                val lists = (
                    listTemplates.flatMap { tpl ->
                        tpl.items.filter {
                            it.labelEn.contains(q, true) || it.labelHi.contains(q)
                        }.map {
                            Scored(
                                maxOf(
                                    matchScore(q, it.labelEn, tpl.titleEn),
                                    matchScore(q, it.labelHi, tpl.titleHi),
                                ) - 30,
                                env.primary(it.labelHi, it.labelEn) to
                                    env.primary(tpl.titleHi, tpl.titleEn),
                            )
                        }
                    } + shoppingCategories.flatMap { cat ->
                        cat.items.filter {
                            it.labelEn.contains(q, true) || it.labelHi.contains(q)
                        }.map {
                            Scored(
                                maxOf(
                                    matchScore(q, it.labelEn, cat.titleEn),
                                    matchScore(q, it.labelHi, cat.titleHi),
                                ) - 30,
                                env.primary(it.labelHi, it.labelEn) to
                                    env.primary(cat.titleHi, cat.titleEn),
                            )
                        }
                    } + weeklyTodoItems.filter {
                        it.labelEn.contains(q, true) || it.labelHi.contains(q)
                    }.map {
                        Scored(
                            maxOf(matchScore(q, it.labelEn), matchScore(q, it.labelHi)) - 30,
                            env.primary(it.labelHi, it.labelEn) to
                                env.primary("सप्ताह ${it.week} काम", "Week ${it.week} to-dos"),
                        )
                    }
                    ).sortedByDescending { it.score }.take(6)
                val names = BabyNamesCatalog.filter(allNames, query = q)
                    .map {
                        Scored(
                            maxOf(
                                matchScore(q, it.name, it.meaningEn + " " + it.origin),
                                matchScore(q, it.nameHi, it.meaningHi),
                            ),
                            it,
                        )
                    }.sortedByDescending { it.score }.take(6)
                // Global cap: keep the best ~12 rows across all sections.
                val sections: List<List<Scored<*>>> = listOf(
                    topics, guides, daily, weeks, faqs, recipes,
                    meals, questions, tips, birthPlan, lists, names,
                )
                val keep = IntArray(sections.size)
                sections.flatMapIndexed { idx, list ->
                    list.map { idx to it.score }
                }.sortedByDescending { it.second }.take(12)
                    .forEach { (idx, _) -> keep[idx]++ }
                SearchResults(
                    topics = topics.take(keep[0]),
                    guides = guides.take(keep[1]),
                    daily = daily.take(keep[2]),
                    weeks = weeks.take(keep[3]),
                    faqs = faqs.take(keep[4]),
                    recipes = recipes.take(keep[5]),
                    meals = meals.take(keep[6]),
                    questions = questions.take(keep[7]),
                    tips = tips.take(keep[8]),
                    birthPlan = birthPlan.take(keep[9]),
                    lists = lists.take(keep[10]),
                    names = names.take(keep[11]),
                )
            }
        }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp)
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
        Spacer(Modifier.height(16.dp))

        LazyColumn(Modifier.weight(1f)) {
            if (q.length < 2) {
                item {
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
                        suggestions.forEach { suggestion ->
                            FilterChip(
                                selected = false,
                                onClick = { query = suggestion },
                                label = { Text(suggestion) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            } else if (!loaded) {
                item {
                    Text(
                        env.primary("खोज तैयार हो रही है…", "Preparing search…"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (results.total == 0) {
                item {
                    EmptyState(
                        titleHindi = env.primary("कुछ नहीं मिला", "Nothing found"),
                        messageHindi = env.primary("दूसरा शब्द आज़माएँ।", "Try another word."),
                        actionHindi = env.primary("साफ़ करें", "Clear"),
                        onAction = { query = "" },
                        icon = MaaIcons.Search,
                    )
                }
            } else {
                // Rank order on screen, not fixed section order: the
                // best match is first, each row labelled with its
                // section instead of grouped under headers.
                val rows = buildList {
                    results.guides.forEach { scored ->
                        val g = scored.item
                        add(SearchRow(scored.score, size, env.primary("गाइड", "Guides"),
                            g.title, "", MaaIcons.Care, PillTone.Sage) {
                            NavPreselect.guideId = g.id
                            env.navigate(Route.PracticalGuides)
                        })
                    }
                    results.topics.forEach { scored ->
                        val t = scored.item
                        add(SearchRow(scored.score, size, env.primary("विषय", "Topics"),
                            env.primary(t.titleHi, t.titleEn), "",
                            MaaIcons.Learn, PillTone.Neutral) { env.openTopic(t.id) })
                    }
                    results.daily.forEach { scored ->
                        val d = scored.item
                        add(SearchRow(scored.score, size, env.primary("रोज़ का लेख", "Daily articles"),
                            d.title, env.primary("दिन ${d.day}", "Day ${d.day}"),
                            MaaIcons.Calendar, PillTone.Blush) { env.navigate(Route.DayByDay) })
                    }
                    results.weeks.forEach { scored ->
                        val w = scored.item
                        add(SearchRow(scored.score, size, env.primary("सप्ताह", "Weeks"),
                            env.primary(
                                "सप्ताह ${w.week}: ${w.babySizeHi}",
                                "Week ${w.week}: ${w.babySizeEn}",
                            ), "", MaaIcons.Calendar, PillTone.Blush) { env.openWeek(w.week) })
                    }
                    results.faqs.forEach { scored ->
                        val f = scored.item
                        add(SearchRow(scored.score, size, env.primary("सवाल-जवाब", "FAQs"),
                            env.primary(f.questionHi, f.questionEn), "",
                            MaaIcons.Learn, PillTone.Neutral) {
                            NavPreselect.faqQuery = f.id
                            env.navigate(Route.FaqHub)
                        })
                    }
                    results.recipes.forEach { scored ->
                        val r = scored.item
                        add(SearchRow(scored.score, size, env.primary("व्यंजन", "Recipes"),
                            env.primary(r.titleHi, r.titleEn),
                            env.primary("${r.minutes} मिनट", "${r.minutes} min"),
                            MaaIcons.Meal, PillTone.Neutral) { env.openRecipe(r.id) })
                    }
                    results.meals.forEach { scored ->
                        val m = scored.item
                        add(SearchRow(scored.score, size, env.primary("भोजन योजना", "Meal plan"),
                            m.title,
                            env.primary(
                                "दिन ${m.day} · ${m.minutes} मिनट",
                                "Day ${m.day} · ${m.meal} · ${m.minutes} min",
                            ),
                            MaaIcons.Meal, PillTone.Sage) {
                            NavPreselect.mealQuery = m.title
                            env.navigate(Route.MealPlans)
                        })
                    }
                    results.questions.forEach { scored ->
                        val sq = scored.item
                        add(SearchRow(scored.score, size, env.primary("डॉक्टर के सवाल", "Doctor questions"),
                            env.primary(sq.textHi, sq.textEn), "",
                            MaaIcons.Care, PillTone.Neutral) {
                            NavPreselect.questionKey = sq.key
                            env.navigate(Route.Questions)
                        })
                    }
                    results.tips.forEach { scored ->
                        val tip = scored.item
                        add(SearchRow(scored.score, size, env.primary("त्वरित सुझाव", "Quick tips"),
                            env.primary(tip.textHi, tip.textEn),
                            env.primary(
                                "सप्ताह ${tip.week} · ${tip.theme.labelHi}",
                                "Week ${tip.week} · ${tip.theme.labelEn}",
                            ),
                            MaaIcons.Leaf, PillTone.Apricot) { env.navigate(Route.QuickTips) })
                    }
                    results.birthPlan.forEach { scored ->
                        val (label, cat) = scored.item
                        add(SearchRow(scored.score, size, env.primary("जन्म योजना", "Birth plan"),
                            label, cat, MaaIcons.Prepare, PillTone.Neutral) {
                            env.navigate(Route.BirthPlan)
                        })
                    }
                    results.lists.forEach { scored ->
                        val (label, where) = scored.item
                        add(SearchRow(scored.score, size, env.primary("सूचियाँ", "Lists"),
                            label, where, MaaIcons.Check, PillTone.Neutral) {
                            env.navigate(Route.Lists)
                        })
                    }
                    results.names.forEach { scored ->
                        val n = scored.item
                        add(SearchRow(scored.score, size, env.primary("शिशु के नाम", "Baby names"),
                            if (env.hindi && n.nameHi != n.name) "${n.nameHi} (${n.name})" else n.name,
                            "${if (env.hindi && n.meaningHi.isNotBlank()) n.meaningHi else n.meaningEn} · ${n.origin}",
                            MaaIcons.Names, PillTone.Blush) {
                            NavPreselect.nameQuery = n.name
                            env.navigate(Route.BabyNames)
                        })
                    }
                }.sortedWith(
                    compareByDescending<SearchRow> { it.score }.thenBy { it.order }
                )
                if (results.guides.isNotEmpty() || results.daily.isNotEmpty() ||
                    results.meals.isNotEmpty()
                ) {
                    item {
                        EnglishOnlyChip(
                            env,
                            "कुछ परिणाम अभी अंग्रेज़ी में हैं",
                            "Some results are in English for now",
                        )
                    }
                }
                if (rows.size > 1) {
                    item {
                        Text(
                            env.primary("सबसे अच्छा मिलान पहले", "Best match first"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
                items(rows, key = { it.order }) { row ->
                    SectionRow(
                        titleHindi = row.title,
                        subtitle = row.section +
                            if (row.subtitle.isNotEmpty()) " · " + row.subtitle else "",
                        icon = row.icon,
                        tone = row.tone,
                        onClick = row.onClick,
                    )
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }
    }
}
