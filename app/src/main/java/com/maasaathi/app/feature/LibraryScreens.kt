package com.maasaathi.app.feature

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.maasaathi.app.content.NameGroup
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.RowListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.components.PillTone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * [BabyNamesScreen]: search + gender/saved up front; origin and
 * A–Z behind one "More filters" expander. Saved shortlist, partner
 * share, pronunciation. The catalog parses off the main thread;
 * results render in a lazy list.
 * (The old MealPlanScreen was unreachable — Route.MealPlans opens the
 * meal planner — so the duplicate was removed.)
 */

@Composable
private fun LibraryHeader(env: AppEnv, titleHi: String, titleEn: String) {
    Spacer(Modifier.height(12.dp))
    BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
    Spacer(Modifier.height(8.dp))
    Text(env.primary(titleHi, titleEn), style = MaterialTheme.typography.displaySmall)
    Spacer(Modifier.height(16.dp))
}

@Composable
fun BabyNamesScreen(env: AppEnv) {
    val catalog by produceState(initialValue = emptyList()) {
        value = withContext(Dispatchers.IO) { BabyNamesCatalog.load(env.context) }
    }
    val origins = remember(catalog) { BabyNamesCatalog.origins(catalog) }
    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()

    // Search deep link: land on the exact name, once.
    val preselect = remember { NavPreselect.nameQuery.also { NavPreselect.nameQuery = null } }
    var query by rememberSaveable { mutableStateOf(preselect ?: "") }
    var groupName by rememberSaveable { mutableStateOf("All") }
    var selectedOrigin by rememberSaveable { mutableStateOf("All") }
    var selectedLetter by rememberSaveable { mutableStateOf("") }
    var favouritesOnly by rememberSaveable { mutableStateOf(false) }
    var showMoreFilters by rememberSaveable { mutableStateOf(false) }
    var visibleLimit by rememberSaveable { mutableIntStateOf(60) }

    val group = NameGroup.entries.firstOrNull { it.name == groupName }
    val originFilter = selectedOrigin.takeIf { it != "All" }
    val letterFilter = selectedLetter.firstOrNull()

    val filtered by produceState(
        initialValue = emptyList(),
        catalog, query, group, originFilter, letterFilter, favouritesOnly, savedIds,
    ) {
        value = withContext(Dispatchers.Default) {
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
    }
    val favouriteCount = remember(catalog, savedIds) {
        catalog.count { it.saveId in savedIds || "name:${it.name.lowercase()}" in savedIds }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp)
    ) {
        LibraryHeader(env, "शिशु के नाम", "Baby names")
        if (env.hindi && catalog.any { it.meaningHi.isBlank() }) {
            StatusPill(
                env.primary("कुछ अर्थ अभी अंग्रेज़ी में हैं", "Some meanings are in English for now"),
                tone = PillTone.Apricot,
            )
            Spacer(Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it; visibleLimit = 60 },
            label = { Text(env.primary("नाम, अर्थ, मूल", "Name, meaning, origin")) },
            leadingIcon = { Icon(MaaIcons.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))

        // Gender + Saved row
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = favouritesOnly,
                onClick = { favouritesOnly = !favouritesOnly; visibleLimit = 60 },
                label = { Text(env.primary("सहेजे गए ($favouriteCount)", "Saved ($favouriteCount)")) },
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

        // Origin + A–Z live behind one expander; search and
        // gender/saved are the doors she actually uses first.
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BloomOutlinedButton(
                text = if (showMoreFilters) env.primary("फ़िल्टर छिपाएँ", "Hide filters")
                else env.primary("और फ़िल्टर", "More filters"),
                onClick = { showMoreFilters = !showMoreFilters },
            )
            if (!showMoreFilters && (selectedOrigin != "All" || selectedLetter.isNotEmpty())) {
                Spacer(Modifier.width(12.dp))
                StatusPill(env.primary("फ़िल्टर चालू", "Filter on"), tone = PillTone.Apricot)
            }
        }
        if (showMoreFilters) {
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
        }

        if (favouriteCount > 0) {
            Spacer(Modifier.height(10.dp))
            BloomOutlinedButton(
                text = env.primary("सहेजे नाम साझा करें ($favouriteCount)", "Share saved names ($favouriteCount)"),
                icon = MaaIcons.Share,
                onClick = {
                    val favs = catalog.filter { it.saveId in savedIds || "name:${it.name.lowercase()}" in savedIds }
                    val lines = buildList {
                        add(if (env.hindi) "हमारे सहेजे गए शिशु के नाम — Bloom" else "Our saved baby names — Bloom")
                        add("")
                        favs.forEach { n ->
                            val title = if (env.hindi && n.nameHi != n.name) "${n.nameHi} (${n.name})" else n.name
                            add("• $title — ${if (env.hindi && n.meaningHi.isNotBlank()) n.meaningHi else n.meaningEn} (${n.origin})")
                        }
                    }
                    shareText(env.context, lines.joinToString("\n"), env.primary("सहेजे गए नाम", "Saved names"))
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(12.dp))

        if (catalog.isEmpty()) {
            Text(
                env.primary("नाम लोड हो रहे हैं…", "Loading names…"),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (filtered.isEmpty()) {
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
            LazyColumn(Modifier.weight(1f)) {
            items(filtered.take(visibleLimit), key = { it.id }) { item ->
                val legacyId = "name:${item.name.lowercase()}"
                val isSaved = item.saveId in savedIds || legacyId in savedIds
                val displayName = if (env.hindi && item.nameHi != item.name) "${item.nameHi} (${item.name})" else item.name
                val meaning = if (env.hindi && item.meaningHi.isNotBlank()) item.meaningHi else item.meaningEn
                BloomCard(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    corner = 24,
                    contentPadding = PaddingValues(14.dp),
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
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                displayName,
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                "$meaning · ${item.origin}" +
                                    if (isSaved) " · " + env.primary("सहेजा गया", "Saved") else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            if (isSaved) MaaIcons.BookmarkFilled else MaaIcons.Bookmark,
                            contentDescription = if (isSaved)
                                env.primary("सहेजा गया — हटाने के लिए दबाएँ", "Saved — tap to remove")
                            else env.primary("सहेजा नहीं गया — सहेजने के लिए दबाएँ", "Not saved — tap to save"),
                            tint = if (isSaved) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                        RowListenButton(
                            onClick = {
                                env.speak(
                                    "${item.nameHi}। ${item.meaningHi.ifBlank { item.meaningEn }}",
                                    "${item.name}. Meaning: ${item.meaningEn}",
                                )
                            },
                            contentDescription = env.primary("सुनें", "Listen"),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            item {
            if (filtered.size > visibleLimit) {
                Spacer(Modifier.height(10.dp))
                BloomOutlinedButton(
                    text = env.primary("और नाम दिखाएँ", "Show more names"),
                    onClick = { visibleLimit += 80 },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            }
            item {
                Spacer(Modifier.height(28.dp))
            }
            }
        }
    }
}
