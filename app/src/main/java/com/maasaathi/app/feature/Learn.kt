package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.StoryCategory
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.learnTopics
import com.maasaathi.app.content.lengthLabel
import com.maasaathi.app.content.storyDeckForWeek
import com.maasaathi.app.content.storyDeckFromPracticalGuide
import com.maasaathi.app.content.storyDecksForStage
import com.maasaathi.app.content.storySaveId
import com.maasaathi.app.content.weekCardsFor
import com.maasaathi.app.content.weekGuides
import com.maasaathi.app.content.weightLabel
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PregnancyCalendar
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomCircleIconButton
import com.maasaathi.app.ui.components.BloomHeaderHelpPill
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomMedia
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomMenuAvatarButton
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomPillChip
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.ReselectScrollEffect
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.components.bloomClickable
import com.maasaathi.app.ui.theme.BloomRadii
import com.maasaathi.app.ui.theme.BloomSerifFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Learn — editorial magazine & tap-to-read story card studio (Stitch Elevated):
 *  - Interactive week ribbon updates the arched editorial week hero & stats live
 *  - Quick Reads magazine feed with category pills, stacked lead story card,
 *    and 2-column tinted tap-to-read card decks (<1 min each)
 *  - Practical Guides horizontal card carousel that opens straight as tap cards
 *  - Compact library doors (Day by day, Food, Baby names, FAQs, Topics) below
 *  - Paused/loss remains strictly fenced; postpartum shows only postpartum-safe reads.
 */
@Composable
fun LearnScreen(env: AppEnv) {
    var showAllTopics by rememberSaveable { mutableStateOf(false) }
    var showEverything by rememberSaveable { mutableStateOf(false) }
    var selectedCategoryKey by rememberSaveable { mutableStateOf("all") }
    var showMenuSheet by rememberSaveable { mutableStateOf(false) }
    if (showMenuSheet) {
        BloomMenuSheet(env = env, onDismiss = { showMenuSheet = false })
    }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()
    val readStoryIds = checklist
        .filter { it.done && it.itemId.startsWith("story_read:") }
        .map { it.itemId.removePrefix("story_read:") }
        .toSet()

    val stage = lifecycleOf(env.profile)
    val fenced = stage == Lifecycle.PAUSED && !showEverything
    val postpartum = stage == Lifecycle.POSTPARTUM
    val currentWeek = env.profile.dueDate?.let {
        PregnancyMath.contentWeek(it, LocalDate.now())
    }
    var selectedWeek by rememberSaveable(currentWeek) { mutableIntStateOf(currentWeek ?: 0) }
    val activeWeek = if (selectedWeek in 4..42) selectedWeek else currentWeek
    val guide = activeWeek?.let { w -> weekGuides.firstOrNull { it.week == w } }
    val fruit = activeWeek?.let { fruitSizeForWeek(it) }

    val guideCategories by produceState(initialValue = emptyList()) {
        value = withContext(Dispatchers.IO) {
            RichResourceCatalogs.practicalGuides(env.context)
        }
    }
    val featuredGuides = remember(guideCategories) {
        guideCategories.flatMap { cat -> cat.articles.take(2).map { cat.title to it } }.take(8)
    }
    LaunchedEffect(featuredGuides) {
        BloomMedia.prefetch(env.context, featuredGuides.map { it.second.image })
    }

    val allStoryDecks = remember(activeWeek, postpartum) {
        storyDecksForStage(activeWeek, postpartum)
    }
    val filteredDecks = remember(allStoryDecks, selectedCategoryKey, savedIds) {
        when (selectedCategoryKey) {
            "all" -> allStoryDecks
            "saved" -> allStoryDecks.filter { storySaveId(it.id) in savedIds }
            else -> allStoryDecks.filter { it.category.key == selectedCategoryKey }
        }
    }
    val leadDeck = filteredDecks.firstOrNull()
    val gridDecks = filteredDecks.drop(1)

    val visibleTopics = if (showAllTopics) learnTopics else {
        val savedFirst = learnTopics.filter { it.id in savedIds }
        (savedFirst + learnTopics.filter { it.id !in savedIds }).take(6)
    }
    val scheme = MaterialTheme.colorScheme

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
                .verticalScroll(scrollState).padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BloomMenuAvatarButton(
                    name = env.profile.name,
                    contentDescription = env.primary("मेनू और सेटिंग", "Menu and settings"),
                    onClick = { showMenuSheet = true },
                )
                Text(
                    env.primary("सीखें", "Learn"),
                    fontFamily = BloomSerifFamily,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                )
                if (!fenced) {
                    BloomCircleIconButton(
                        icon = MaaIcons.Search,
                        contentDescription = env.primary("Bloom में खोजें", "Search Bloom"),
                        onClick = { env.navigate(Route.UniversalSearch) },
                    )
                }
                BloomHeaderHelpPill(
                    hindi = env.hindi,
                    onClick = { env.navigate(Route.Danger) },
                )
            }
            Spacer(Modifier.height(12.dp))

            if (fenced) {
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
            } else if (activeWeek != null && guide != null) {
                // Interactive horizontal week pill ribbon (Stitch Learn Elevated)
                val ribbonState = rememberScrollState()
                val density = LocalDensity.current
                LaunchedEffect(Unit) {
                    val itemPx = with(density) { 64.dp.toPx() }
                    ribbonState.scrollTo(
                        (((activeWeek - 4) - 2).coerceAtLeast(0) * itemPx).toInt()
                    )
                }
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(ribbonState),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    (4..42).forEach { w ->
                        val isSelected = w == activeWeek
                        val isPast = currentWeek != null && w < currentWeek
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .bloomClickable { selectedWeek = w },
                            shape = RoundedCornerShape(BloomRadii.pill),
                            color = if (isSelected) scheme.tertiaryContainer else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, scheme.tertiary) else null,
                        ) {
                            Column(
                                Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    if (isSelected) env.primary("सप्ताह $w", "Week $w") else "$w",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) scheme.onTertiaryContainer else scheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    Modifier.size(4.dp).clip(CircleShape).background(
                                        when {
                                            isSelected -> scheme.tertiary
                                            isPast -> scheme.secondary
                                            else -> Color.Transparent
                                        }
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))

                // Editorial arched week hero (Stitch Learn Elevated)
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 160.dp, topEnd = 160.dp,
                        bottomStart = 24.dp, bottomEnd = 24.dp,
                    ),
                    color = scheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .bloomClickable { env.openStory(storyDeckForWeek(activeWeek)) },
                ) {
                    BloomMediaImage(
                        relativePath = "v2/heroes/week${activeWeek.toString().padStart(2, '0')}.webp",
                        tier = MediaTier.Cdn,
                        contentDescription = env.primary(
                            "सप्ताह $activeWeek का शिशु चित्र",
                            "Baby illustration for week $activeWeek",
                        ),
                        contentScale = ContentScale.Crop,
                        maxDimensionPx = 960,
                        modifier = Modifier.fillMaxSize(),
                        fallback = {
                            BloomMediaImage(
                                relativePath = "weeks/week_${activeWeek.coerceIn(2, 42)}.webp",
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
                Spacer(Modifier.height(14.dp))

                val trimester = PregnancyCalendar.trimesterForWeek(activeWeek)
                Text(
                    env.primary("तिमाही $trimester · सप्ताह $activeWeek", "Trimester $trimester · Week $activeWeek"),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.tertiary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    env.primary(guide.babySizeHi, guide.babySizeEn),
                    fontFamily = BloomSerifFamily,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(Modifier.height(10.dp))

                // 3-column calm stat bar: Size | Weight | Length
                if (fruit != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = scheme.surfaceContainerLow,
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            StatCell(
                                label = env.primary("आकार", "Size"),
                                value = env.primary(fruit.fruitHi, fruit.fruitEn.replaceFirstChar { it.uppercase() }),
                                modifier = Modifier.weight(1f),
                            )
                            StatCell(
                                label = env.primary("वज़न", "Weight"),
                                value = weightLabel(fruit, env.profile.weightUnit == "lb") ?: "—",
                                modifier = Modifier.weight(1f),
                            )
                            StatCell(
                                label = env.primary("लंबाई", "Length"),
                                value = lengthLabel(fruit, env.profile.lengthUnit == "in") ?: "—",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Stitch Elevated inline audio bar + bookmark
                val audioTextHi = "सप्ताह $activeWeek। ${guide.babyHi} ${guide.bodyHi}"
                val audioTextEn = "Week $activeWeek. ${guide.babyEn} ${guide.bodyEn}"
                val listenDur = env.listenDuration(audioTextHi, audioTextEn)
                val weekSaveKey = "week_guide:$activeWeek"
                val weekSaved = weekSaveKey in savedIds
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .bloomClickable { env.speak(audioTextHi, audioTextEn) },
                        shape = RoundedCornerShape(BloomRadii.pill),
                        color = scheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, scheme.outlineVariant),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = CircleShape,
                                color = scheme.primary,
                                contentColor = scheme.onPrimary,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(MaaIcons.Listen, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    env.primary("सप्ताह $activeWeek सुनें", "Listen to Week $activeWeek"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(BloomRadii.pill))
                                        .background(scheme.outlineVariant)
                                ) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth(0.28f)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(BloomRadii.pill))
                                            .background(scheme.primary)
                                    )
                                }
                            }
                            Text(
                                listenDur,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(end = 6.dp),
                            )
                        }
                    }
                    BloomCircleIconButton(
                        icon = if (weekSaved) MaaIcons.BookmarkFilled else MaaIcons.Bookmark,
                        contentDescription = if (weekSaved) env.primary("सहेजा गया", "Saved") else env.primary("सहेजें", "Save"),
                        onClick = {
                            env.scope.launch {
                                if (weekSaved) env.dao.unsaveTopic(weekSaveKey)
                                else env.dao.saveTopic(SavedTopic(weekSaveKey, System.currentTimeMillis()))
                            }
                        },
                    )
                }
                Spacer(Modifier.height(10.dp))

                // Clean primary CTA + subtle full-guide link (no cramped 3-button row!)
                MaaPrimaryButton(
                    textHindi = env.primary("सप्ताह $activeWeek · 5 छोटे कार्ड पढ़ें", "Read Week $activeWeek in 5 cards"),
                    icon = MaaIcons.Learn,
                    onClick = { env.openStory(storyDeckForWeek(activeWeek)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        env.primary("पूरी सप्ताह गाइड पढ़ें →", "Read full week guide →"),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.primary,
                        modifier = Modifier
                            .bloomClickable { env.openWeek(activeWeek) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                Spacer(Modifier.height(22.dp))
            } else {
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
                Spacer(Modifier.height(20.dp))
            }

            // Tap-to-Read Quick Reads Magazine Feed (the heart of the content experience)
            Text(
                env.primary("छोटे कार्ड · तुरंत पढ़ें", "Quick reads"),
                fontFamily = BloomSerifFamily,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                env.primary(
                    "लंबे लेख नहीं — एक मिनट से कम में टैप करके पढ़ें",
                    "Short cards you can tap through in under a minute",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            // Horizontal category pills
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BloomPillChip(
                    label = env.primary("सभी", "All"),
                    selected = selectedCategoryKey == "all",
                    onClick = { selectedCategoryKey = "all" },
                )
                StoryCategory.entries
                    .filter { cat -> allStoryDecks.any { it.category == cat } }
                    .forEach { cat ->
                        BloomPillChip(
                            label = env.primary(cat.labelHi, cat.labelEn),
                            selected = selectedCategoryKey == cat.key,
                            onClick = { selectedCategoryKey = cat.key },
                        )
                    }
                BloomPillChip(
                    label = env.primary("सहेजे गए", "Saved"),
                    selected = selectedCategoryKey == "saved",
                    icon = MaaIcons.Bookmark,
                    onClick = { selectedCategoryKey = "saved" },
                )
            }
            Spacer(Modifier.height(14.dp))

            if (leadDeck == null) {
                EmptyState(
                    titleHindi = env.primary("अभी कोई सहेजा कार्ड नहीं", "No saved cards yet"),
                    messageHindi = env.primary(
                        "किसी भी कार्ड सेट पर बुकमार्क दबाकर यहाँ सहेजें।",
                        "Tap the bookmark icon on any card stack to keep it here.",
                    ),
                    actionHindi = env.primary("सभी कार्ड देखें", "See all reads"),
                    onAction = { selectedCategoryKey = "all" },
                    icon = MaaIcons.Bookmark,
                )
            } else {
                val leadSaveKey = storySaveId(leadDeck.id)
                val leadSaved = leadSaveKey in savedIds
                StoryDeckFeaturedCard(
                    env = env,
                    deck = leadDeck,
                    isRead = leadDeck.id in readStoryIds,
                    isSaved = leadSaved,
                    onToggleSave = {
                        env.scope.launch {
                            if (leadSaved) env.dao.unsaveTopic(leadSaveKey)
                            else env.dao.saveTopic(SavedTopic(leadSaveKey, System.currentTimeMillis()))
                        }
                    },
                    onClick = { env.openStory(leadDeck) },
                )
                Spacer(Modifier.height(14.dp))

                // 2-column visual magazine grid
                gridDecks.chunked(2).forEach { pair ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { deck ->
                            StoryDeckCompactCard(
                                env = env,
                                deck = deck,
                                isRead = deck.id in readStoryIds,
                                isSaved = storySaveId(deck.id) in savedIds,
                                onClick = { env.openStory(deck) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            // Practical Guides visual carousel -> opens directly as tap-through cards
            if (featuredGuides.isNotEmpty() && !postpartum) {
                Spacer(Modifier.height(18.dp))
                SectionHeader(
                    title = env.primary("चित्रित गाइड कार्ड", "Guides as cards"),
                    actionLabel = env.primary("सभी गाइड →", "All guides →"),
                    onAction = { env.navigate(Route.PracticalGuides) },
                )
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    featuredGuides.forEach { (catTitle, art) ->
                        Surface(
                            modifier = Modifier
                                .width(176.dp)
                                .bloomClickable {
                                    env.openStory(storyDeckFromPracticalGuide(art, catTitle))
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = scheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, scheme.outlineVariant),
                        ) {
                            Column {
                                if (art.image.isNotBlank()) {
                                    BloomMediaImage(
                                        relativePath = art.image,
                                        tier = MediaTier.Cdn,
                                        contentDescription = art.title,
                                        contentScale = ContentScale.Crop,
                                        maxDimensionPx = 480,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(96.dp)
                                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                                    )
                                }
                                Column(Modifier.padding(12.dp)) {
                                    Text(
                                        catTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.primary,
                                        maxLines = 1,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        art.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        env.primary("कार्ड में खोलें", "Tap cards"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            // Explore Library doors (everything stays 1 tap away)
            SectionHeader(env.primary("पुस्तकालय", "Explore library"))
            ExploreTileRow(
                left = ExploreTileSpec(
                    env.primary("दिन-दर-दिन", "Day by day"),
                    env.primary("हर दिन का साथ", "A companion each day"),
                    MaaIcons.Calendar, PillTone.Neutral,
                ) { env.navigate(Route.DayByDay) },
                right = ExploreTileSpec(
                    env.primary("शिशु स्टूडियो", "Baby studio"),
                    env.primary("आकार और विकास", "Size and anatomy"),
                    MaaIcons.Care, PillTone.Neutral,
                ) { env.navigate(Route.BabyStudio) },
            )
            Spacer(Modifier.height(10.dp))
            ExploreTileRow(
                left = ExploreTileSpec(
                    env.primary("भोजन", "Meals & nutrition"),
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
                QuietRow(
                    title = env.primary("त्वरित सुझाव", "Quick tips"),
                    subtitle = env.primary("इस सप्ताह के छोटे विचार", "Small ideas for this week"),
                    icon = MaaIcons.Leaf,
                    onClick = { env.navigate(Route.QuickTips) },
                    showDivider = false,
                )
            }
            Spacer(Modifier.height(22.dp))

            // Core reference topics (progressive)
            SectionHeader(env.primary("विषय", "Reference topics"))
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
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
