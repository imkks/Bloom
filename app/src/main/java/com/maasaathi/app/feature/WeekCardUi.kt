package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.FruitSize
import com.maasaathi.app.content.SizeLens
import com.maasaathi.app.content.WeekCard
import com.maasaathi.app.content.cardSaveId
import com.maasaathi.app.content.cardShareText
import com.maasaathi.app.content.lengthKindEn
import com.maasaathi.app.content.lengthKindHi
import com.maasaathi.app.content.lengthLabel
import com.maasaathi.app.content.sizeComparisonPhraseEn
import com.maasaathi.app.content.sizeComparisonPhraseHi
import com.maasaathi.app.content.weightLabel
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.FruitVisual
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.PillTone
import kotlinx.coroutines.launch

/**
 * Lane D shared card UI: fruit-size card (drawn visual + data-true
 * dimensions) and categorized week card with like/save + share.
 * Likes/saves reuse SavedTopic ("card:<id>") — no new tables.
 */

@Composable
fun FruitSizeCard(env: AppEnv, size: FruitSize, showShare: Boolean = true) {
    val lens = SizeLens.fromKey(env.profile.sizeGuideLens)
    val phrase = if (env.hindi) sizeComparisonPhraseHi(size, lens) else sizeComparisonPhraseEn(size, lens)
    val dimensions = listOfNotNull(
        lengthLabel(size, env.profile.lengthUnit == "in")?.let {
            it + " " + if (env.hindi) lengthKindHi(size) else lengthKindEn(size)
        },
        weightLabel(size, env.profile.weightUnit == "lb"),
    ).joinToString(" · ")
    BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 32) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FruitVisual(size = size, contentDescription = phrase, diameter = 120.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    env.primary("शिशु का आकार", "Baby's size"),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(4.dp))
                Text(phrase, style = MaterialTheme.typography.titleLarge)
                if (dimensions.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        (if (env.hindi) "लगभग " else "About ") + dimensions,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    env.primary(
                        "औसत अनुमान है — हर शिशु अलग होता है।",
                        "An average estimate — every baby differs.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SizeLens.entries.forEach { option ->
                FilterChip(
                    selected = lens == option,
                    onClick = { env.updateProfile { it.copy(sizeGuideLens = option.key) } },
                    label = { Text(env.primary(option.labelHi, option.labelEn)) },
                    modifier = Modifier.weight(1f).height(48.dp),
                )
            }
        }
        if (showShare) {
            Spacer(Modifier.height(12.dp))
            BloomOutlinedButton(
                text = env.primary("सप्ताह का कार्ड साझा करें", "Share week card"),
                icon = MaaIcons.Care,
                onClick = { env.navigate(Route.ShareWeek) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun WeekCardView(env: AppEnv, card: WeekCard, tone: PillTone = PillTone.Sage) {
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val saveId = cardSaveId(card)
    val isSaved = saved.any { it.topicId == saveId }
    BloomCard( corner = 28) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(
                if (tone == PillTone.Sage) MaaIcons.Leaf else MaaIcons.Care,
                tone = tone,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    env.primary(card.category.groupHi, card.category.groupEn),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    env.primary(card.category.titleHi, card.category.titleEn),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            env.primary(card.bodyHi, card.bodyEn),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomOutlinedButton(
                text = if (isSaved) env.primary("सहेजा गया ♥", "Saved ♥")
                else env.primary("पसंद · सहेजें", "Like · Save"),
                icon = MaaIcons.Bookmark,
                onClick = {
                    env.scope.launch {
                        if (isSaved) env.dao.unsaveTopic(saveId)
                        else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
                    }
                },
                modifier = Modifier.weight(1f),
            )
            BloomOutlinedButton(
                text = env.primary("साझा करें", "Share"),
                icon = MaaIcons.Care,
                onClick = {
                    shareText(
                        env.context,
                        cardShareText(card, env.hindi),
                        env.primary("कार्ड साझा करें", "Share card"),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
