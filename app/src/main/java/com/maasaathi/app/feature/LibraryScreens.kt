package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.MealKind
import com.maasaathi.app.content.NameGroup
import com.maasaathi.app.content.babyNames
import com.maasaathi.app.content.recipesFor
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.theme.Blush
import com.maasaathi.app.ui.theme.SurfaceContainerLow
import com.maasaathi.app.ui.theme.SurfaceWhite
import kotlinx.coroutines.launch

/**
 * Offline library screens added for content parity: meal ideas and a
 * baby-name browser. All content is bundled in the app (no INTERNET),
 * English-first with Hindi optional, like the rest of Learn.
 */

@Composable
private fun LibraryHeader(env: AppEnv, titleHi: String, titleEn: String, subHi: String, subEn: String) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth()) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Spacer(Modifier.weight(1f))
        BloomWordmark()
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(1.dp).padding(horizontal = 36.dp))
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

@Composable
fun MealPlanScreen(env: AppEnv) {
    var mealName by rememberSaveable { mutableStateOf(MealKind.Breakfast.name) }
    val meal = MealKind.entries.firstOrNull { it.name == mealName } ?: MealKind.Breakfast
    var openId by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        LibraryHeader(
            env,
            "खाने के सुझाव", "Meal ideas",
            "घर के सादे, पौष्टिक भोजन — बिना इंटरनेट के, इस फ़ोन में।",
            "Simple, nourishing home meals — on this phone, without internet.",
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                MealKind.Breakfast to env.primary("नाश्ता", "Breakfast"),
                MealKind.Lunch to env.primary("दोपहर", "Lunch"),
                MealKind.Dinner to env.primary("रात", "Dinner"),
            ).forEach { (kind, label) ->
                FilterChip(
                    selected = meal == kind,
                    onClick = { mealName = kind.name; openId = "" },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f).height(56.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        recipesFor(meal).forEachIndexed { index, recipe ->
            val open = openId == recipe.id
            SectionRow(
                titleHindi = env.primary(recipe.titleHi, recipe.titleEn),
                subtitle = env.primary(
                    "${recipe.minutes} मिनट · ${recipe.serves} लोगों के लिए",
                    "${recipe.minutes} min · serves ${recipe.serves}",
                ) + " · " + env.primary(recipe.noteHi, recipe.noteEn),
                icon = MaaIcons.Leaf,
                tone = if (index % 2 == 0) PillTone.Sage else PillTone.Apricot,
                cardColor = if (index % 2 == 0) SurfaceWhite else SurfaceContainerLow,
                onClick = { openId = if (open) "" else recipe.id },
                onListen = {
                    env.speak(
                        recipe.titleHi + "। " + recipe.stepsHi,
                        recipe.titleEn + ". " + recipe.stepsEn,
                    )
                },
            )
            if (open) {
                BloomCard(color = Blush.copy(alpha = 0.35f), corner = 24) {
                    Column {
                        Text(
                            env.primary("सामग्री", "Ingredients"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        (if (env.hindi) recipe.ingredientsHi else recipe.ingredientsEn)
                            .forEach { item ->
                                Text("•  $item", style = MaterialTheme.typography.bodyLarge)
                            }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            env.primary("बनाने की विधि", "How to make it"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            env.primary(recipe.stepsHi, recipe.stepsEn),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "यह सामान्य जानकारी है, आहार-योजना नहीं। शुगर, रक्तचाप या एलर्जी हो तो अपनी दाई या डॉक्टर से पूछें। खाना हमेशा अच्छी तरह पकाकर और गर्म खाएँ।",
                "This is general information, not a diet plan. If you have blood-sugar, blood-pressure or allergy concerns, ask your midwife or doctor. Always eat food thoroughly cooked and hot.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
fun BabyNamesScreen(env: AppEnv) {
    var query by rememberSaveable { mutableStateOf("") }
    var groupName by rememberSaveable { mutableStateOf("All") }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()

    val filtered = babyNames.filter { n ->
        (groupName == "All" || n.group.name == groupName) &&
            (query.isBlank() ||
                n.name.contains(query, ignoreCase = true) ||
                n.nameHi.contains(query) ||
                n.meaningEn.contains(query, ignoreCase = true) ||
                n.meaningHi.contains(query))
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        LibraryHeader(
            env,
            "शिशु के नाम", "Baby names",
            "नाम छाँटें, अर्थ देखें और पसंदीदा नाम सहेजें — सब ऑफ़लाइन।",
            "Browse names, see meanings and save favourites — all offline.",
        )
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text(env.primary("नाम या अर्थ खोजें", "Search name or meaning")) },
            singleLine = true, shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "All" to env.primary("सभी", "All"),
                NameGroup.Girl.name to env.primary("लड़कियाँ", "Girls"),
                NameGroup.Boy.name to env.primary("लड़के", "Boys"),
                NameGroup.Unisex.name to env.primary("दोनों", "Unisex"),
            ).forEach { (key, label) ->
                FilterChip(
                    selected = groupName == key,
                    onClick = { groupName = key },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f).height(56.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (filtered.isEmpty()) {
            Text(
                env.primary("कोई नाम नहीं मिला। दूसरा शब्द लिखकर देखें।",
                    "No name found. Try another word."),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
        filtered.forEachIndexed { index, name ->
            val saveId = "name:" + name.name.lowercase()
            val isSaved = saveId in savedIds
            SectionRow(
                titleHindi = (if (env.hindi) name.nameHi else name.name) +
                    if (isSaved) "  ·  " + env.primary("सहेजा गया", "Saved") else "",
                subtitle = env.primary(name.meaningHi, name.meaningEn) +
                    " · " + env.primary(name.originHi, name.originEn),
                icon = MaaIcons.Care,
                tone = if (index % 2 == 0) PillTone.Blush else PillTone.Sage,
                cardColor = if (index % 2 == 0) SurfaceWhite else SurfaceContainerLow,
                onClick = {
                    env.scope.launch {
                        if (isSaved) env.dao.unsaveTopic(saveId)
                        else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
                    }
                },
                onListen = {
                    env.speak(
                        name.nameHi + "। अर्थ: " + name.meaningHi,
                        name.name + ". Meaning: " + name.meaningEn,
                    )
                },
            )
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "नाम का अर्थ परंपरा और क्षेत्र के अनुसार बदल सकता है। चुनने से पहले अपने परिवार और भाषा में अर्थ व वर्तनी पक्का कर लें। नाम सहेजने के लिए उस पर दबाएँ।",
                "Meanings can vary by tradition and region. Confirm meaning and spelling in your own language and family custom before choosing. Tap a name to save it.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}
