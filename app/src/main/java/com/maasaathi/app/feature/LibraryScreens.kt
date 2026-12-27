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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.BabyNamesCatalog
import com.maasaathi.app.content.NameGroup
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * [BabyNamesScreen]: 12,498 names — search, gender, origin, A–Z,
 * favourites shortlist, partner share, pronunciation. The catalog parses
 * off the main thread; results render in a lazy list.
 * (The old MealPlanScreen was unreachable — Route.MealPlans opens the
 * meal planner — so the duplicate was removed.)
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
        LibraryHeader(
            env,
            "शिशु के नाम (${if (catalog.isEmpty()) 12498 else catalog.size})",
            "Baby names (${if (catalog.isEmpty()) 12498 else catalog.size})",
            "${origins.size} मूल · अर्थ · पसंदीदा ♥",
            "${origins.size} origins · meanings · favourites ♥",
        )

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
            env.primary("${filtered.size} नाम · दबाएँ = सहेजें ♥", "${filtered.size} names · tap = save ♥"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))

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
            item {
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
            item {
                Spacer(Modifier.height(14.dp))
                OfflineLine(
                    text = env.primary(
                        "रिकॉर्ड इसी फ़ोन में · चित्र एक बार डाउनलोड, फिर ऑफ़लाइन",
                        "Records stay on this phone · Illustrations download once, then offline",
                    ),
                )
                Spacer(Modifier.height(28.dp))
            }
            }
        }
    }
}
