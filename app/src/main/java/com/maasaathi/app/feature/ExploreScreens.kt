package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.BabyNamesCatalog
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
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Explore Studio sub-screens (all 100% offline, EN + HI, TTS-enabled):
 *  - [QuickTipsScreen]: 6-theme weekly micro-tips across weeks 4..40
 *  - [FaqHubScreen]: searchable 36-Q&A pregnancy FAQ across 6 categories
 *  - [IllustratedGuidesScreen]: Labour Positions (8) + Breastfeeding Holds (6)
 *    with clean framed artwork placeholder slots
 *  - [UniversalSearchScreen]: instant search across weeks, topics, FAQs,
 *    58 recipes, 80 doctor questions, and 5,650 baby names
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
            "हर सप्ताह 6 छोटे, भरोसेमंद सुझाव — गतिविधि, पोषण, शिशु, शरीर और सेहत।",
            "6 bite-sized tips each week across activity, nutrition, baby, body, and health.",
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
        OfflineLine()
        Spacer(Modifier.height(28.dp))
    }
}

// ------------------------------------------------------------------ FAQ Hub

@Composable
fun FaqHubScreen(env: AppEnv) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCat by rememberSaveable { mutableStateOf("all") }
    var openId by rememberSaveable { mutableStateOf("") }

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
            "लक्षण, भोजन, नींद, स्कैन, प्रसव और नवजात से जुड़े आम सवालों के शांत उत्तर।",
            "Plain-language answers on symptoms, food, sleep, scans, labour, and newborn care.",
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

// ------------------------------------------------------------------ Illustrated Guides (with Placeholder Slots)

@Composable
fun IllustratedGuidesScreen(env: AppEnv) {
    var deckName by rememberSaveable { mutableStateOf(GuideDeckKind.LabourPositions.name) }
    val deck = GuideDeckKind.entries.firstOrNull { it.name == deckName }
        ?: GuideDeckKind.LabourPositions
    val steps = guideStepsFor(deck)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            "मुद्रा और देखभाल गाइड", "Visual care guides",
            "प्रसव की आरामदायक मुद्राएँ और स्तनपान के आसान तरीक़े — हर चरण के लिए साफ़ निर्देश।",
            "Comfort positions for labour and practical breastfeeding holds — clear step-by-step guidance.",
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
        steps.forEachIndexed { idx, step ->
            BloomCard(corner = 28) {
                // Clean artwork placeholder slot ready for final illustration drop-in
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().height(132.dp),
                ) {
                    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            StatusPill(
                                text = env.primary("चित्र स्थान ${idx + 1}", "Artwork placeholder ${idx + 1}"),
                                tone = PillTone.Neutral,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                env.primary(step.placeholderSpecHi, step.placeholderSpecEn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    env.primary(step.titleHi, step.titleEn),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    env.primary(step.whenHelpfulHi, step.whenHelpfulEn),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(8.dp))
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
        OfflineLine()
        Spacer(Modifier.height(28.dp))
    }
}

// ------------------------------------------------------------------ Practical Guides (7 categories, 51 articles)

@Composable
fun PracticalGuidesScreen(env: AppEnv) {
    val categories = remember { RichResourceCatalogs.practicalGuides(env.context) }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()

    var query by rememberSaveable { mutableStateOf("") }
    var selectedCat by rememberSaveable { mutableStateOf("all") }
    var openArticleId by rememberSaveable { mutableStateOf("") }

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

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            "व्यावहारिक गाइड (${allArticles.size})", "Practical pregnancy guides (${allArticles.size})",
            "खान-पान, व्यायाम, यात्रा, आराम, सुरक्षा और प्रसव पर रोज़मर्रा के सवालों के विस्तृत उत्तर।",
            "Everyday guidance across nutrition, sport, rest, environment, intimacy, problems, and childbirth.",
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(env.primary("गाइड खोजें (जैसे: योग, कॉफ़ी, यात्रा)", "Search guides (e.g. yoga, caffeine, travel)")) },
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
        if (filtered.isEmpty()) {
            EmptyState(
                titleHindi = env.primary("कोई गाइड नहीं मिला", "No matching guide"),
                messageHindi = env.primary("दूसरा शब्द आज़माएँ।", "Try a different keyword."),
                actionHindi = env.primary("खोज साफ़ करें", "Clear filter"),
                onAction = { query = ""; selectedCat = "all" },
                icon = MaaIcons.Search,
            )
        }
        filtered.forEach { (cat, art) ->
            val open = openArticleId == art.id
            val saveId = "guide:${art.id}"
            val isSaved = saveId in savedIds
            BloomCard(
                color = if (open) MaterialTheme.colorScheme.surfaceContainerLow
                else MaterialTheme.colorScheme.surfaceContainerLowest,
                corner = 26,
                onClick = { openArticleId = if (open) "" else art.id },
            ) {
                if (art.image.isNotBlank()) {
                    BloomMediaImage(
                        relativePath = art.image,
                        tier = MediaTier.Cdn,
                        contentDescription = art.title,
                        contentScale = ContentScale.Crop,
                        maxDimensionPx = 800,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (open) 1.55f else 2.2f)
                            .clip(RoundedCornerShape(18.dp)),
                    )
                    Spacer(Modifier.height(12.dp))
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(cat.title, tone = PillTone.Neutral)
                    if (isSaved) {
                        StatusPill(env.primary("सहेजा गया ♥", "Saved ♥"), tone = PillTone.Sage)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(art.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                if (open) {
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
                } else {
                    Text(
                        art.body.take(140).trimEnd() + if (art.body.length > 140) "…" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        OfflineLine()
        Spacer(Modifier.height(28.dp))
    }
}

// ------------------------------------------------------------------ Universal Offline Search

@Composable
fun UniversalSearchScreen(env: AppEnv) {
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim()
    val allNames = remember { BabyNamesCatalog.load(env.context) }
    val allGuides = remember { RichResourceCatalogs.practicalGuides(env.context).flatMap { it.articles } }

    val matchingGuides = remember(q, allGuides) {
        if (q.length < 2) emptyList()
        else allGuides.filter {
            it.title.contains(q, true) || it.body.contains(q, true)
        }.take(6)
    }

    val matchingTopics = remember(q) {
        if (q.length < 2) emptyList()
        else learnTopics.filter {
            it.titleEn.contains(q, true) || it.titleHi.contains(q) ||
                it.summaryEn.contains(q, true) || it.bodyEn.contains(q, true) ||
                it.bodyHi.contains(q)
        }.take(8)
    }
    val matchingFaqs = remember(q) {
        if (q.length < 2) emptyList()
        else pregnancyFaqs.filter {
            it.questionEn.contains(q, true) || it.questionHi.contains(q) ||
                it.answerEn.contains(q, true) || it.answerHi.contains(q)
        }.take(6)
    }
    val matchingWeeks = remember(q) {
        if (q.length < 2) emptyList()
        else weekGuides.filter {
            "week ${it.week}".contains(q, true) ||
                it.babySizeEn.contains(q, true) || it.babyEn.contains(q, true) ||
                it.bodyEn.contains(q, true) || it.babyHi.contains(q)
        }.take(6)
    }
    val matchingRecipes = remember(q) {
        if (q.length < 2) emptyList()
        else allRecipes58.filter {
            it.titleEn.contains(q, true) || it.titleHi.contains(q) ||
                it.noteEn.contains(q, true)
        }.take(6)
    }
    val matchingQuestions = remember(q) {
        if (q.length < 2) emptyList()
        else questionCategories.flatMap { it.questions }.filter {
            it.textEn.contains(q, true) || it.textHi.contains(q)
        }.take(5)
    }
    val matchingNames = remember(q, allNames) {
        if (q.length < 2) emptyList()
        else BabyNamesCatalog.filter(allNames, query = q).take(8)
    }
    val totalMatches = matchingTopics.size + matchingGuides.size + matchingFaqs.size + matchingWeeks.size +
        matchingRecipes.size + matchingQuestions.size + matchingNames.size

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ExploreSubHeader(
            env,
            "Bloom में खोजें", "Search Bloom",
            "सप्ताह, विषय, सवाल-जवाब, व्यंजन, डॉक्टर सवाल और 5,600+ नाम — सब ऑफ़लाइन तुरंत खोजें।",
            "Instant offline search across weeks, topics, FAQs, 58 recipes, doctor questions, and 5,600+ baby names.",
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(env.primary("कुछ भी लिखें (जैसे: आयरन, नींद, सप्ताह 20)", "Type anything (e.g. iron, sleep, week 20, Maya)")) },
            leadingIcon = { Icon(MaaIcons.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))

        if (q.length < 2) {
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    env.primary("कम-से-कम 2 अक्षर लिखें", "Type at least 2 letters"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary(
                        "कोशिश करें: जी मिचलाना, आयरन, स्तनपान, अल्ट्रासाउंड, खिचड़ी, आरव",
                        "Try: nausea, iron, breastfeeding, scan, sleep, Aria",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (totalMatches == 0) {
            EmptyState(
                titleHindi = env.primary("कुछ नहीं मिला", "Nothing found"),
                messageHindi = env.primary("दूसरा शब्द आज़माएँ।", "Try another word."),
                actionHindi = env.primary("साफ़ करें", "Clear"),
                onAction = { query = "" },
                icon = MaaIcons.Search,
            )
        } else {
            if (matchingTopics.isNotEmpty()) {
                Text(env.primary("विषय", "Topics"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                matchingTopics.forEach { t ->
                    SectionRow(
                        titleHindi = env.primary(t.titleHi, t.titleEn),
                        subtitle = env.primary(t.summaryHi, t.summaryEn),
                        icon = MaaIcons.Learn,
                        onClick = { env.openTopic(t.id) },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (matchingGuides.isNotEmpty()) {
                Text(env.primary("व्यावहारिक गाइड", "Practical guides"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                matchingGuides.forEach { g ->
                    SectionRow(
                        titleHindi = g.title,
                        subtitle = g.body.take(100),
                        icon = MaaIcons.Care,
                        tone = PillTone.Sage,
                        onClick = { env.navigate(Route.PracticalGuides) },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (matchingWeeks.isNotEmpty()) {
                Text(env.primary("सप्ताह गाइड", "Week guides"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                matchingWeeks.forEach { w ->
                    SectionRow(
                        titleHindi = env.primary("सप्ताह ${w.week}: ${w.babySizeHi}", "Week ${w.week}: ${w.babySizeEn}"),
                        subtitle = env.primary(w.babyHi, w.babyEn),
                        icon = MaaIcons.Calendar,
                        tone = PillTone.Blush,
                        onClick = { env.openWeek(w.week) },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (matchingFaqs.isNotEmpty()) {
                Text(env.primary("सवाल-जवाब (FAQ)", "FAQs"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                matchingFaqs.forEach { f ->
                    SectionRow(
                        titleHindi = env.primary(f.questionHi, f.questionEn),
                        subtitle = env.primary(f.answerHi, f.answerEn),
                        icon = MaaIcons.Learn,
                        onClick = { env.navigate(Route.FaqHub) },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (matchingRecipes.isNotEmpty()) {
                Text(env.primary("व्यंजन", "Recipes"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                matchingRecipes.forEach { r ->
                    SectionRow(
                        titleHindi = env.primary(r.titleHi, r.titleEn),
                        subtitle = env.primary(r.noteHi, r.noteEn),
                        icon = MaaIcons.Meal,
                        onClick = { env.openRecipe(r.id) },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (matchingQuestions.isNotEmpty()) {
                Text(env.primary("डॉक्टर से पूछने के सवाल", "Doctor questions"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                matchingQuestions.forEach { sq ->
                    SectionRow(
                        titleHindi = env.primary(sq.textHi, sq.textEn),
                        icon = MaaIcons.Care,
                        onClick = { env.navigate(Route.Questions) },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (matchingNames.isNotEmpty()) {
                Text(env.primary("शिशु के नाम", "Baby names"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                matchingNames.forEach { n ->
                    SectionRow(
                        titleHindi = if (env.hindi && n.nameHi != n.name) "${n.nameHi} (${n.name})" else n.name,
                        subtitle = "${n.meaningEn} · ${n.origin}",
                        icon = MaaIcons.Names,
                        tone = PillTone.Blush,
                        onClick = { env.navigate(Route.BabyNames) },
                    )
                }
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}
