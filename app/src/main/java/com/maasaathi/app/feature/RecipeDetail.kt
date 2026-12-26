package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.DietKind
import com.maasaathi.app.content.MealKind
import com.maasaathi.app.content.metaFor
import com.maasaathi.app.content.recipeById
import com.maasaathi.app.content.timingFor
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch

/**
 * Lane D: full recipe detail screen (all 58 recipes) — prep/cook time,
 * servings, tags, ingredients, steps, note, favourite, listen, share.
 * DRAFT content; general information, not a diet prescription.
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
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        if (recipe == null) {
            Spacer(Modifier.height(24.dp))
            Text(
                env.primary("यह व्यंजन नहीं मिला।", "Recipe not found."),
                style = MaterialTheme.typography.bodyLarge,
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPill(
                env.primary(
                    "तैयारी ${timing.prepMinutes} मिनट",
                    "Prep ${timing.prepMinutes} min",
                ), tone = PillTone.Apricot,
            )
            StatusPill(
                env.primary(
                    "पकाना ${timing.cookMinutes} मिनट",
                    "Cook ${timing.cookMinutes} min",
                ), tone = PillTone.Sage,
            )
            StatusPill(
                env.primary("${recipe.serves} लोगों के लिए", "Serves ${recipe.serves}"),
                tone = PillTone.Blush,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            StatusPill(
                env.primary(
                    "तिमाही ${meta.trimesters.sorted().joinToString(", ")}",
                    "Trimester ${meta.trimesters.sorted().joinToString(", ")}",
                ), tone = PillTone.Neutral,
            )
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
            Spacer(Modifier.height(12.dp))
            Text(
                env.primary(recipe.noteHi, recipe.noteEn),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomOutlinedButton(
                text = if (isFavourite) env.primary("पसंदीदा हटाएँ", "Remove favourite")
                else env.primary("पसंदीदा बनाएँ", "Save favourite"),
                icon = MaaIcons.Bookmark,
                onClick = {
                    env.scope.launch {
                        if (isFavourite) env.dao.unsaveTopic(saveId)
                        else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
                    }
                },
                modifier = Modifier.weight(1f),
            )
            ListenButton(
                onClick = {
                    env.speak(
                        recipe.titleHi + "। " + recipe.stepsHi,
                        recipe.titleEn + ". " + recipe.stepsEn,
                    )
                },
                modifier = Modifier.weight(1f),
                labelHindi = env.primary("सुनें", "Listen"),
            )
        }
        Spacer(Modifier.height(12.dp))
        BloomOutlinedButton(
            text = env.primary("व्यंजन साझा करें", "Share recipe"),
            icon = MaaIcons.Care,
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
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            env.primary(
                "यह सामान्य जानकारी है, आहार-योजना नहीं। अंडा, मांस और मछली पूरी तरह पकाकर खाएँ, सब्ज़ियाँ धोकर इस्तेमाल करें।",
                "This is general information, not a diet plan. Cook eggs, meat and fish thoroughly, and wash vegetables before use.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}
