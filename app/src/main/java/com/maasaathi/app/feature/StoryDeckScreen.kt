package com.maasaathi.app.feature

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.StoryCategory
import com.maasaathi.app.content.StoryDeck
import com.maasaathi.app.content.StorySlide
import com.maasaathi.app.content.StoryVisualTone
import com.maasaathi.app.content.storyDeckById
import com.maasaathi.app.content.storyDecksForStage
import com.maasaathi.app.content.storyReadId
import com.maasaathi.app.content.storySaveId
import com.maasaathi.app.content.storyShareText
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.ui.components.BloomCircleIconButton
import com.maasaathi.app.ui.components.BloomMark
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomMotion
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.ListenCircleButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.components.bloomClickable
import com.maasaathi.app.ui.components.rememberReducedMotion
import com.maasaathi.app.ui.theme.BloomRadii
import com.maasaathi.app.ui.theme.BloomSerifFamily
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Semantic tint pairing for a story card surface (light + dark safe). */
@Composable
internal fun storySurfaceColors(tone: StoryVisualTone): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (tone) {
        StoryVisualTone.Ivory -> scheme.surfaceContainerLowest to scheme.onSurface
        StoryVisualTone.Blush -> scheme.primaryContainer.copy(alpha = 0.52f) to scheme.onPrimaryContainer
        StoryVisualTone.Sage -> scheme.secondaryContainer.copy(alpha = 0.65f) to scheme.onSecondaryContainer
        StoryVisualTone.Apricot -> scheme.tertiaryContainer.copy(alpha = 0.62f) to scheme.onTertiaryContainer
    }
}

internal fun storyCategoryIcon(category: StoryCategory): ImageVector = when (category) {
    StoryCategory.ForYourWeek -> MaaIcons.Today
    StoryCategory.MythFact -> MaaIcons.Check
    StoryCategory.BabyWorld -> MaaIcons.HeartPulse
    StoryCategory.YourBody -> MaaIcons.Person
    StoryCategory.Nourish -> MaaIcons.Meal
    StoryCategory.DidYouKnow -> MaaIcons.Leaf
    StoryCategory.ForPartner -> MaaIcons.Partner
    StoryCategory.CalmMind -> MaaIcons.Moon
}

/**
 * Interactive tap-to-read card stack screen.
 * Supports swipe AND tap-left / tap-right navigation, segmented progress bar,
 * interactive tap-to-reveal Myth/Fact answers, TTS per card, bookmark saving,
 * sharing, and automatic completion marking with an "Up next" deck suggestion.
 */
@Composable
fun StoryDeckScreen(env: AppEnv, storyId: String) {
    val deck = remember(storyId) {
        val preloaded = NavPreselect.activeStoryDeck
        if (preloaded != null && preloaded.id == storyId) preloaded
        else storyDeckById(storyId)
    }
    if (deck == null || deck.slides.isEmpty()) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                env.primary("यह कार्ड सेट नहीं मिला।", "Story cards not found."),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(16.dp))
            BloomOutlinedButton(
                text = env.primary("वापस जाएँ", "Go back"),
                onClick = { env.goBack() },
            )
        }
        return
    }

    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { deck.slides.size })
    val revealedMap = remember(deck.id) { mutableStateMapOf<Int, Boolean>() }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val saveKey = storySaveId(deck.id)
    val isSaved = saved.any { it.topicId == saveKey }
    val currentSlide = deck.slides[pagerState.currentPage]
    val isLast = pagerState.currentPage == deck.slides.lastIndex

    // Mark deck read once user reaches the final card.
    LaunchedEffect(pagerState.currentPage, deck.id) {
        if (pagerState.currentPage == deck.slides.lastIndex) {
            env.dao.upsertChecklist(
                ChecklistState(storyReadId(deck.id), true, System.currentTimeMillis())
            )
        }
    }

    val week = env.profile.dueDate?.let { PregnancyMath.contentWeek(it, LocalDate.now()) }
    val postpartum = lifecycleOf(env.profile) == Lifecycle.POSTPARTUM
    val readIds = checklist.filter { it.done && it.itemId.startsWith("story_read:") }
        .map { it.itemId.removePrefix("story_read:") }.toSet()
    val upNextDeck = remember(deck.id, week, postpartum, readIds) {
        val pool = storyDecksForStage(week, postpartum).filter { it.id != deck.id }
        pool.firstOrNull { it.id !in readIds } ?: pool.firstOrNull()
    }

    fun stepTo(target: Int) {
        val clamped = target.coerceIn(0, deck.slides.lastIndex)
        scope.launch {
            if (reduced) pagerState.scrollToPage(clamped)
            else pagerState.animateScrollToPage(clamped)
        }
    }

    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(10.dp))
        // Segmented story progress bars
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            deck.slides.indices.forEach { index ->
                val done = index < pagerState.currentPage
                val active = index == pagerState.currentPage
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(BloomRadii.pill))
                        .background(
                            when {
                                done -> scheme.primary
                                active -> scheme.primary.copy(alpha = 0.72f)
                                else -> scheme.outlineVariant
                            }
                        )
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        // Top chrome row: Back + deck meta + Save
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BloomCircleIconButton(
                icon = MaaIcons.ArrowBack,
                contentDescription = env.primary("पीछे", "Back"),
                onClick = { env.goBack() },
            )
            Column(Modifier.weight(1f)) {
                Text(
                    env.primary(deck.category.labelHi, deck.category.labelEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary,
                    maxLines = 1,
                )
                Text(
                    env.primary(deck.titleHi, deck.titleEn),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BloomCircleIconButton(
                icon = if (isSaved) MaaIcons.BookmarkFilled else MaaIcons.Bookmark,
                contentDescription = if (isSaved) env.primary("सहेजा गया", "Saved")
                else env.primary("सहेजें", "Save"),
                onClick = {
                    scope.launch {
                        if (isSaved) env.dao.unsaveTopic(saveKey)
                        else env.dao.saveTopic(SavedTopic(saveKey, System.currentTimeMillis()))
                    }
                },
            )
        }
        Spacer(Modifier.height(14.dp))

        // Swipe + tap-left/right interactive card deck stage
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            pageSpacing = 12.dp,
        ) { page ->
            val slide = deck.slides[page]
            val revealed = revealedMap[page] == true
            val (cardBg, cardInk) = storySurfaceColors(deck.tone)
            Box(Modifier.fillMaxSize()) {
                // Subtle stacked card depth behind the active card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(24.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = (-4).dp),
                    shape = RoundedCornerShape(24.dp),
                    color = scheme.surfaceContainerHigh.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.7f)),
                ) {}

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(22.dp),
                        ) {
                            // Optional illustration or calm botanical accent
                            if (slide.imagePath.isNotBlank()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth().height(176.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    color = scheme.surfaceContainerLow,
                                ) {
                                    BloomMediaImage(
                                        relativePath = slide.imagePath,
                                        tier = if (slide.imageIsCore) MediaTier.Core else MediaTier.Cdn,
                                        contentDescription = env.primary(slide.headlineHi, slide.headlineEn),
                                        contentScale = ContentScale.Crop,
                                        maxDimensionPx = 960,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Spacer(Modifier.height(18.dp))
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    BloomMark(Modifier.size(22.dp), colour = scheme.primary)
                                    Text(
                                        "${page + 1} / ${deck.slides.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.height(20.dp))
                            }

                            // Kicker + Playfair headline + concise body
                            Text(
                                env.primary(slide.kickerHi, slide.kickerEn),
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.primary,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                env.primary(slide.headlineHi, slide.headlineEn),
                                fontFamily = BloomSerifFamily,
                                style = MaterialTheme.typography.headlineSmall,
                                color = cardInk,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                env.primary(slide.bodyHi, slide.bodyEn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurface,
                            )

                            // Interactive Myth/Fact tap-to-reveal block
                            if (slide.revealPromptEn.isNotBlank()) {
                                Spacer(Modifier.height(18.dp))
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .bloomClickable {
                                            revealedMap[page] = !revealed
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (revealed) scheme.secondaryContainer
                                    else scheme.surfaceContainerLowest,
                                    border = BorderStroke(
                                        1.dp,
                                        if (revealed) scheme.secondary.copy(alpha = 0.5f)
                                        else scheme.outlineVariant,
                                    ),
                                ) {
                                    Column(Modifier.padding(16.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                if (revealed) MaaIcons.Check else MaaIcons.ChevronRight,
                                                contentDescription = null,
                                                tint = if (revealed) scheme.secondary else scheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                if (revealed) env.primary("सच", "What helps")
                                                else env.primary(slide.revealPromptHi, slide.revealPromptEn),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (revealed) scheme.onSecondaryContainer else scheme.primary,
                                            )
                                        }
                                        AnimatedVisibility(
                                            visible = revealed,
                                            enter = if (reduced) fadeIn(tween(0)) else fadeIn(BloomMotion.spec(BloomMotion.enterMs)) + expandVertically(),
                                            exit = if (reduced) fadeOut(tween(0)) else fadeOut(BloomMotion.spec(BloomMotion.feedbackMs)) + shrinkVertically(),
                                        ) {
                                            Text(
                                                env.primary(slide.revealAnswerHi, slide.revealAnswerEn),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = scheme.onSecondaryContainer,
                                                modifier = Modifier.padding(top = 10.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            // Gentle takeaway callout
                            val takeaway = env.primary(slide.takeawayHi, slide.takeawayEn)
                            if (takeaway.isNotBlank()) {
                                Spacer(Modifier.height(18.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = scheme.surfaceContainerLowest.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, scheme.outlineVariant),
                                ) {
                                    Row(
                                        Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            MaaIcons.Leaf,
                                            contentDescription = null,
                                            tint = scheme.secondary,
                                            modifier = Modifier.size(18.dp).padding(top = 2.dp),
                                        )
                                        Text(
                                            takeaway,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = scheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(22.dp))
                            // Inline audio + share + counter row
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ListenCircleButton(
                                    onClick = {
                                        val answerHi = if (revealed) " ${slide.revealAnswerHi}" else ""
                                        val answerEn = if (revealed) " ${slide.revealAnswerEn}" else ""
                                        env.speak(
                                            "${slide.headlineHi}। ${slide.bodyHi}$answerHi",
                                            "${slide.headlineEn}. ${slide.bodyEn}$answerEn",
                                        )
                                    },
                                    contentDescription = env.primary("यह कार्ड सुनें", "Listen to card"),
                                )
                                BloomCircleIconButton(
                                    icon = MaaIcons.Share,
                                    contentDescription = env.primary("साझा करें", "Share"),
                                    onClick = {
                                        shareText(
                                            env.context,
                                            storyShareText(deck, slide, env.hindi),
                                            env.primary("कार्ड साझा करें", "Share card"),
                                        )
                                    },
                                )
                                Spacer(Modifier.weight(1f))
                                if (slide.imagePath.isNotBlank()) {
                                    Text(
                                        "${page + 1} / ${deck.slides.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                            }

                            // Invisible tap zones overlay idea: instead of overlaying the scroll area
                            // and eating button clicks, provide a calm tap hint on card 1.
                            if (page == 0 && deck.slides.size > 1) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    env.primary(
                                        "आगे बढ़ने के लिए बाएँ स्वाइप करें या अगला दबाएँ",
                                        "Swipe or tap Next to read the next card",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }

                        // Side tap strips along left/right edges (14% wide) for effortless one-hand tap-flipping
                        // without blocking the central reveal button, listen button, or scrolling.
                        Row(Modifier.fillMaxSize()) {
                            Box(
                                Modifier
                                    .width(42.dp)
                                    .fillMaxSize()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = page > 0,
                                        onClick = { stepTo(page - 1) },
                                    )
                            )
                            Spacer(Modifier.weight(1f))
                            Box(
                                Modifier
                                    .width(42.dp)
                                    .fillMaxSize()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = page < deck.slides.lastIndex,
                                        onClick = { stepTo(page + 1) },
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Bottom explicit accessible controls + Up Next on last slide
        Spacer(Modifier.height(6.dp))
        if (isLast && upNextDeck != null) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BloomOutlinedButton(
                    text = env.primary("हो गया", "Done"),
                    onClick = { env.goBack() },
                    modifier = Modifier.weight(0.85f),
                )
                MaaPrimaryButton(
                    textHindi = env.primary(
                        "अगला पढ़ें",
                        "Next read",
                    ),
                    icon = MaaIcons.ChevronRight,
                    onClick = { env.openStory(upNextDeck) },
                    modifier = Modifier.weight(1.35f),
                )
            }
        } else {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BloomOutlinedButton(
                    text = env.primary("पिछला", "Previous"),
                    onClick = { stepTo(pagerState.currentPage - 1) },
                    modifier = Modifier.weight(1f),
                )
                MaaPrimaryButton(
                    textHindi = if (isLast) env.primary("हो गया", "Done")
                    else env.primary("अगला कार्ड", "Next card"),
                    onClick = {
                        if (isLast) env.goBack()
                        else stepTo(pagerState.currentPage + 1)
                    },
                    modifier = Modifier.weight(1.35f),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

/**
 * Compact editorial story card used in horizontal carousels (Today & Learn)
 * and the 2-column magazine grid on Learn. Tapping opens [StoryDeckScreen].
 */
@Composable
fun StoryDeckCompactCard(
    env: AppEnv,
    deck: StoryDeck,
    isRead: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val (bg, ink) = storySurfaceColors(deck.tone)
    Surface(
        modifier = modifier
            .heightIn(min = 152.dp)
            .bloomClickable(onClick = onClick)
            .semantics {
                contentDescription = env.primary(deck.titleHi, deck.titleEn) +
                    ", ${deck.slides.size} " + env.primary("कार्ड", "cards")
            },
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.dp, scheme.outlineVariant),
    ) {
        Column(
            Modifier.padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = scheme.surfaceContainerLowest.copy(alpha = 0.85f),
                    modifier = Modifier.size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            storyCategoryIcon(deck.category),
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                if (isRead) {
                    StatusPill(env.primary("पढ़ा", "Read"), tone = PillTone.Sage)
                } else if (isSaved) {
                    Icon(
                        MaaIcons.BookmarkFilled,
                        contentDescription = env.primary("सहेजा गया", "Saved"),
                        tint = scheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                } else {
                    Text(
                        "${deck.slides.size} " + env.primary("कार्ड", "cards"),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Column {
                Text(
                    env.primary(deck.titleHi, deck.titleEn),
                    fontFamily = BloomSerifFamily,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    env.primary(deck.hookHi, deck.hookEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Full-width lead featured story card for the Learn magazine feed, with a
 * subtle stacked-card shadow strip underneath signalling tappable slides.
 */
@Composable
fun StoryDeckFeaturedCard(
    env: AppEnv,
    deck: StoryDeck,
    isRead: Boolean,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val (bg, ink) = storySurfaceColors(deck.tone)
    Box(modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(20.dp)
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(22.dp),
            color = scheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, scheme.outlineVariant),
        ) {}
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 7.dp)
                .bloomClickable(onClick = onClick),
            shape = RoundedCornerShape(26.dp),
            color = bg,
            border = BorderStroke(1.dp, scheme.outlineVariant),
        ) {
            Column {
                if (deck.coverImage.isNotBlank()) {
                    BloomMediaImage(
                        relativePath = deck.coverImage,
                        tier = if (deck.coverIsCore) MediaTier.Core else MediaTier.Cdn,
                        contentDescription = env.primary(deck.titleHi, deck.titleEn),
                        contentScale = ContentScale.Crop,
                        maxDimensionPx = 960,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
                    )
                }
                Column(Modifier.padding(18.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatusPill(
                            env.primary(deck.category.labelHi, deck.category.labelEn),
                            tone = if (deck.tone == StoryVisualTone.Sage) PillTone.Sage
                            else if (deck.tone == StoryVisualTone.Apricot) PillTone.Apricot
                            else PillTone.Blush,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (isRead) {
                                StatusPill(env.primary("पढ़ा", "Read"), tone = PillTone.Sage)
                            }
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .bloomClickable(onClick = onToggleSave),
                                shape = CircleShape,
                                color = scheme.surfaceContainerLowest.copy(alpha = 0.85f),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isSaved) MaaIcons.BookmarkFilled else MaaIcons.Bookmark,
                                        contentDescription = if (isSaved) env.primary("सहेजा गया", "Saved")
                                        else env.primary("सहेजें", "Save"),
                                        tint = scheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        env.primary(deck.titleHi, deck.titleEn),
                        fontFamily = BloomSerifFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = ink,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        env.primary(deck.hookHi, deck.hookEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            env.primary("कार्ड खोलें", "Tap to read") +
                                " · ${deck.slides.size} " +
                                env.primary("कार्ड", "cards") +
                                " · ${deck.readSeconds}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.primary,
                        )
                        Icon(
                            MaaIcons.ChevronRight,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
