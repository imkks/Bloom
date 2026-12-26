package com.maasaathi.app.feature

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.BabyNamesCatalog
import com.maasaathi.app.content.MealKind
import com.maasaathi.app.content.NameGroup
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.recipesFor
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import kotlinx.coroutines.launch

/**
 * Offline library screens:
 *  - [MealPlanScreen]: legacy starter meal ideas
 *  - [BabyNamesScreen]: 5,650+ curated global & Indian baby names with
 *    gender, cultural origin, A-Z jump bar, favourites shortlist, partner
 *    share, TTS pronunciation, and paginated rendering for low-RAM speed.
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
        recipesFor(meal).forEach { recipe ->
            val open = openId == recipe.id
            SectionRow(
                titleHindi = env.primary(recipe.titleHi, recipe.titleEn),
                subtitle = env.primary(
                    "${recipe.minutes} मिनट · ${recipe.serves} लोगों के लिए",
                    "${recipe.minutes} min · serves ${recipe.serves}",
                ) + " · " + env.primary(recipe.noteHi, recipe.noteEn),
                icon = MaaIcons.Meal,
                tone = PillTone.Neutral,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                onClick = { openId = if (open) "" else recipe.id },
                onListen = {
                    env.speak(
                        recipe.titleHi + "। " + recipe.stepsHi,
                        recipe.titleEn + ". " + recipe.stepsEn,
                    )
                },
            )
            if (open) {
                BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 24) {
                    Column {
                        Text(env.primary("सामग्री", "Ingredients"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        (if (env.hindi) recipe.ingredientsHi else recipe.ingredientsEn)
                            .forEach { item -> Text("•  $item", style = MaterialTheme.typography.bodyLarge) }
                        Spacer(Modifier.height(12.dp))
                        Text(env.primary("बनाने की विधि", "How to make it"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(env.primary(recipe.stepsHi, recipe.stepsEn), style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
fun BabyNamesScreen(env: AppEnv) {
    val catalog = remember { BabyNamesCatalog.load(env.context) }
    val origins = remember(catalog) { BabyNamesCatalog.origins(catalog) }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()

    var query by rememberSaveable { mutableStateOf("") }
    var groupName by rememberSaveable { mutableStateOf("All") }
    var selectedOrigin by rememberSaveable { mutableStateOf("All") }
    var selectedLetter by rememberSaveable { mutableStateOf("") }
    var favouritesOnly by rememberSaveable { mutableStateOf(false) }
    var visibleLimit by rememberSaveable { mutableIntStateOf(60) }

    val group = NameGroup.entries.firstOrNull { it.name == groupName }
    val originFilter = selectedOrigin.takeIf { it != "All" }
    val letterFilter = selectedLetter.firstOrNull()

    val filtered = remember(catalog, query, group, originFilter, letterFilter, favouritesOnly, savedIds) {
        BabyNamesCatalog.filter(
            names = catalog,
            query = query,
            group = group,
            origin = originFilter,
            letter = letterFilter,
            favouritesOnly = favouritesOnly,
            savedIds = savedIds,
        )
    }
    val favouriteCount = remember(catalog, savedIds) {
        catalog.count { it.saveId in savedIds || "name:${it.name.lowercase()}" in savedIds }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        LibraryHeader(
            env,
            "शिशु के नाम (${catalog.size})", "Baby names (${catalog.size})",
            "${origins.size} संस्कृतियों से नाम खोजें, अर्थ देखें, पसंदीदा सूची बनाएँ और साथी से साझा करें — सब ऑफ़लाइन।",
            "Browse names across ${origins.size} origins, see meanings, build a shortlist, and share with your partner — all offline.",
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it; visibleLimit = 60 },
            label = { Text(env.primary("नाम, अर्थ या मूल खोजें", "Search name, meaning, or origin")) },
            leadingIcon = { Icon(MaaIcons.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))

        // Gender + Favourites row
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = favouritesOnly,
                onClick = { favouritesOnly = !favouritesOnly; visibleLimit = 60 },
                label = { Text(env.primary("पसंदीदा ♥ ($favouriteCount)", "Favourites ♥ ($favouriteCount)")) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            listOf(
                "All" to env.primary("सभी", "All"),
                NameGroup.Girl.name to env.primary("लड़की", "Girl"),
                NameGroup.Boy.name to env.primary("लड़का", "Boy"),
                NameGroup.Unisex.name to env.primary("दोनों", "Unisex"),
            ).forEach { (key, label) ->
                FilterChip(
                    selected = groupName == key,
                    onClick = { groupName = key; visibleLimit = 60 },
                    label = { Text(label) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        // Cultural Origin chips
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedOrigin == "All",
                onClick = { selectedOrigin = "All"; visibleLimit = 60 },
                label = { Text(env.primary("सभी मूल", "All origins")) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            origins.forEach { origin ->
                val flagPath = RichResourceCatalogs.originFlagAsset(origin)
                FilterChip(
                    selected = selectedOrigin == origin,
                    onClick = { selectedOrigin = origin; visibleLimit = 60 },
                    leadingIcon = if (flagPath != null) {
                        {
                            BloomMediaImage(
                                relativePath = flagPath,
                                tier = MediaTier.Core,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                maxDimensionPx = 96,
                                modifier = Modifier
                                    .size(width = 22.dp, height = 15.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                        }
                    } else null,
                    label = { Text(origin) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        // A-Z quick letter jump bar
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = selectedLetter.isEmpty(),
                onClick = { selectedLetter = ""; visibleLimit = 60 },
                label = { Text(env.primary("A–Z", "A–Z")) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            ('A'..'Z').forEach { ch ->
                val s = ch.toString()
                FilterChip(
                    selected = selectedLetter == s,
                    onClick = { selectedLetter = if (selectedLetter == s) "" else s; visibleLimit = 60 },
                    label = { Text(s) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        if (favouriteCount > 0) {
            Spacer(Modifier.height(10.dp))
            BloomOutlinedButton(
                text = env.primary("पसंदीदा नाम साझा करें ($favouriteCount)", "Share favourite shortlist ($favouriteCount)"),
                icon = MaaIcons.Share,
                onClick = {
                    val favs = catalog.filter { it.saveId in savedIds || "name:${it.name.lowercase()}" in savedIds }
                    val lines = buildList {
                        add(if (env.hindi) "हमारे पसंदीदा शिशु के नाम — Bloom" else "Our Baby Name Shortlist — Bloom")
                        add("")
                        favs.forEach { n ->
                            val title = if (env.hindi && n.nameHi != n.name) "${n.nameHi} (${n.name})" else n.name
                            add("• $title — ${n.meaningEn} (${n.origin})")
                        }
                    }
                    shareText(env.context, lines.joinToString("\n"), env.primary("पसंदीदा नाम", "Baby name shortlist"))
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            env.primary("${filtered.size} नाम मिले · सहेजने के लिए दबाएँ", "${filtered.size} names · Tap any name to save"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            EmptyState(
                titleHindi = env.primary("कोई नाम नहीं मिला", "No matching names"),
                messageHindi = env.primary("फ़िल्टर बदलें या दूसरा शब्द लिखें।", "Adjust filters or try another search word."),
                actionHindi = env.primary("सभी फ़िल्टर हटाएँ", "Reset filters"),
                onAction = {
                    query = ""; groupName = "All"; selectedOrigin = "All"
                    selectedLetter = ""; favouritesOnly = false
                },
                icon = MaaIcons.Search,
            )
        } else {
            filtered.take(visibleLimit).forEach { item ->
                val legacyId = "name:${item.name.lowercase()}"
                val isSaved = item.saveId in savedIds || legacyId in savedIds
                val displayName = if (env.hindi && item.nameHi != item.name) "${item.nameHi} (${item.name})" else item.name
                val meaning = if (env.hindi && item.meaningHi.isNotBlank()) item.meaningHi else item.meaningEn
                SectionRow(
                    titleHindi = displayName + if (isSaved) " ♥" else "",
                    subtitle = "$meaning · ${item.origin}",
                    icon = MaaIcons.Names,
                    tone = if (isSaved) PillTone.Sage else PillTone.Blush,
                    cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    onClick = {
                        env.scope.launch {
                            if (isSaved) {
                                env.dao.unsaveTopic(item.saveId)
                                env.dao.unsaveTopic(legacyId)
                            } else {
                                env.dao.saveTopic(SavedTopic(item.saveId, System.currentTimeMillis()))
                            }
                        }
                    },
                    onListen = {
                        env.speak(
                            "${item.nameHi}। ${item.meaningHi.ifBlank { item.meaningEn }}",
                            "${item.name}. Meaning: ${item.meaningEn}",
                        )
                    },
                )
            }
            if (filtered.size > visibleLimit) {
                Spacer(Modifier.height(10.dp))
                BloomOutlinedButton(
                    text = env.primary(
                        "और नाम दिखाएँ (${filtered.size - visibleLimit} बाकी)",
                        "Show more names (${filtered.size - visibleLimit} more)",
                    ),
                    onClick = { visibleLimit += 80 },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        OfflineLine()
        Spacer(Modifier.height(28.dp))
    }
}
