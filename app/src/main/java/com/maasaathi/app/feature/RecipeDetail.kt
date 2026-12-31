package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.DietKind
import com.maasaathi.app.content.MealKind
import com.maasaathi.app.content.metaFor
import com.maasaathi.app.content.recipeById
import com.maasaathi.app.content.timingFor
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch

/**
 * Full recipe detail: total time + servings + diet, listen/save up top,
 * ingredients, steps, note, share. General information, not a diet
 * prescription.
 */
@Composable
fun RecipeDetailScreen(env: AppEnv, recipeId: String) {
    val recipe = recipeById(recipeId)
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val saveId = "recipe:$recipeId"
    val isFavourite = saved.any { it.topicId == saveId }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        if (recipe == null) {
            Spacer(Modifier.height(24.dp))
            Text(
                env.primary("यह व्यंजन नहीं मिला।", "Recipe not found."),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(16.dp))
            BloomOutlinedButton(
                text = env.primary("भोजन पर वापस", "Back to meals"),
                onClick = { env.goBack() },
                modifier = Modifier.fillMaxWidth(),
            )
            return@Column
        }
        val meta = metaFor(recipe)
        val timing = timingFor(recipe)
        Spacer(Modifier.height(16.dp))
        Text(
            when (recipe.meal) {
                MealKind.Breakfast -> env.primary("नाश्ता", "Breakfast")
                MealKind.Lunch -> env.primary("दोपहर का भोजन", "Lunch")
                MealKind.Dinner -> env.primary("रात का भोजन", "Dinner")
                MealKind.Snack -> env.primary("हल्का नाश्ता", "Snack")
            },
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(recipe.titleHi, recipe.titleEn),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(14.dp))
        // Generic illustration mapped by meal kind, never presented as
        // this dish: the v2 meal set is all vegetarian thalis (egg/meat
        // originals were adapted to paneer/besan), so it cannot imply
        // egg or meat for a Veg recipe. Caption says so on screen.
        BloomMediaImage(
            relativePath = when (recipe.meal) {
                MealKind.Breakfast -> "v2/meals/day20.webp" // millet porridge thali
                MealKind.Lunch -> "v2/meals/day13.webp" // chole thali
                MealKind.Dinner -> "v2/meals/day01.webp" // rajma + paneer thali
                MealKind.Snack -> "v2/meals/day17.webp" // smoothie-bowl thali
            },
            tier = MediaTier.Cdn,
            contentDescription = env.primary(
                "भोजन का सामान्य चित्र — यह व्यंजन नहीं है",
                "Generic meal illustration — not this dish",
            ),
            contentScale = ContentScale.Crop,
            maxDimensionPx = 960,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.7f)
                .clip(RoundedCornerShape(24.dp)),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "चित्र केवल उदाहरण है — यह व्यंजन नहीं है।",
                "Illustration only — not this dish.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPill(
                env.primary(
                    "${timing.prepMinutes + timing.cookMinutes} मिनट",
                    "${timing.prepMinutes + timing.cookMinutes} min",
                ), tone = PillTone.Apricot,
            )
            StatusPill(
                env.primary("${recipe.serves} लोगों के लिए", "Serves ${recipe.serves}"),
                tone = PillTone.Blush,
            )
            StatusPill(
                when (meta.diet) {
                    DietKind.Veg -> env.primary("शाकाहारी", "Veg")
                    DietKind.Egg -> env.primary("अंडा", "Egg")
                    DietKind.NonVeg -> env.primary("मांसाहारी", "Non-veg")
                }, tone = PillTone.Neutral,
            )
            if (meta.lowCost) {
                StatusPill(env.primary("कम खर्च", "Low-cost"), tone = PillTone.Neutral)
            }
        }
        Spacer(Modifier.height(16.dp))
        // Listen + Save up top, where cooking starts.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ListenButton(
                onClick = {
                    env.speak(
                        recipe.titleHi + "। " + recipe.stepsHi,
                        recipe.titleEn + ". " + recipe.stepsEn,
                    )
                },
                modifier = Modifier.weight(1f),
                labelHindi = env.primary("सुनें", "Listen"),
                durationText = env.listenDuration(recipe.stepsHi, recipe.stepsEn),
            )
            BloomOutlinedButton(
                text = if (isFavourite) env.primary("सहेजा गया", "Saved")
                else env.primary("सहेजें", "Save"),
                icon = if (isFavourite) MaaIcons.BookmarkFilled else MaaIcons.Bookmark,
                onClick = {
                    env.scope.launch {
                        if (isFavourite) env.dao.unsaveTopic(saveId)
                        else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
                    }
                },
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = {
                    val title = env.primary(recipe.titleHi, recipe.titleEn)
                    val ingredients = (if (env.hindi) recipe.ingredientsHi else recipe.ingredientsEn)
                        .joinToString("\n") { "• $it" }
                    val steps = env.primary(recipe.stepsHi, recipe.stepsEn)
                    shareText(
                        env.context,
                        "$title\n$ingredients\n$steps\n" +
                            env.primary("— Bloom से साझा किया गया", "— shared from Bloom"),
                        env.primary("व्यंजन साझा करें", "Share recipe"),
                    )
                },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    MaaIcons.Share,
                    contentDescription = env.primary("साझा करें", "Share"),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        BloomCard( corner = 28) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(MaaIcons.Leaf, tone = PillTone.Sage)
                Spacer(Modifier.width(14.dp))
                Text(
                    env.primary("सामग्री", "Ingredients"),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            Spacer(Modifier.height(12.dp))
            (if (env.hindi) recipe.ingredientsHi else recipe.ingredientsEn).forEach { item ->
                Text("•  $item", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(6.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 28) {
            Text(
                env.primary("बनाने की विधि", "How to make it"),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                env.primary(recipe.stepsHi, recipe.stepsEn),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary(recipe.noteHi, recipe.noteEn),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            env.primary(
                "अंडा, मांस, मछली पूरी तरह पकाएँ, सब्ज़ियाँ धोएँ।",
                "Cook eggs, meat and fish through; wash vegetables.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}
