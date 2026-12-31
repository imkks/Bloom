package com.maasaathi.app.feature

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.birthPlanCategories
import com.maasaathi.app.content.birthPlanItemByKey
import com.maasaathi.app.data.BirthPlanSelection
import com.maasaathi.app.data.BirthPlanStatus
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.content.BirthPlanItemTemplate
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch

/**
 * Structured Birth Plan Builder (14 categories, 78 original preferences +
 * custom wishes). 100% free & offline — feeds directly into DoctorSummary
 * and has a one-tap shareable plain-text summary.
 */
@Composable
fun BirthPlanScreen(env: AppEnv) {
    val selections by env.birthPlanDao.selections().collectAsState(initial = emptyList())
    val byKey = selections.associateBy { it.itemKey }
    var selectedTab by rememberSaveable { mutableStateOf("starters") }
    var showCategories by rememberSaveable { mutableStateOf(false) }
    var showCustom by rememberSaveable { mutableStateOf(false) }
    var customWish by rememberSaveable { mutableStateOf("") }
    var showShareWarning by rememberSaveable { mutableStateOf(false) }

    val preferredCount = selections.count { it.status == BirthPlanStatus.PREFER }
    val discussCount = selections.count { it.status == BirthPlanStatus.DISCUSS }
    val snackbarHost = remember { SnackbarHostState() }
    val screenScope = rememberCoroutineScope()

    // Every wish delete (Remove button, or tapping the chosen chip
    // again) offers Undo, restoring the exact selection row.
    fun deleteWithUndo(sel: BirthPlanSelection, title: String) {
        screenScope.launch {
            env.birthPlanDao.deleteKey(sel.itemKey)
            showUndoSnackbar(
                snackbarHost,
                env.primary("हटाया गया: $title", "Removed: $title"),
                env.primary("वापस लाएँ", "Undo"),
            ) { env.birthPlanDao.upsert(sel) }
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            env.primary("मेरी जन्म योजना", "My birth plan"),
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "कुछ चुनें। दाई/डॉक्टर से बात करें।",
                "Pick a few. Talk them through.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        // Counts only; Share is the single primary at the bottom.
        if (preferredCount + discussCount > 0) {
            Text(
                env.primary(
                    "$preferredCount पसंद · $discussCount चर्चा करनी है",
                    "$preferredCount preferred · $discussCount to discuss",
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(14.dp))
        }

        // Starters first, selected next; 14 categories behind an expander.
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedTab == "starters",
                onClick = { selectedTab = "starters" },
                label = { Text(env.primary("शुरुआत के लिए", "Start with these")) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            )
            FilterChip(
                selected = selectedTab == "all_selected",
                onClick = { selectedTab = "all_selected" },
                label = {
                    Text(
                        env.primary(
                            "मेरी चुनी हुई (${preferredCount + discussCount})",
                            "Selected (${preferredCount + discussCount})",
                        )
                    )
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            )
        }
        TextButton(
            onClick = { showCategories = !showCategories },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(
                if (showCategories) env.primary("श्रेणियाँ छिपाएँ", "Hide categories")
                else env.primary(
                    "और विकल्प · ${birthPlanCategories.size} श्रेणियाँ",
                    "More choices · ${birthPlanCategories.size} categories",
                ),
            )
        }
        if (showCategories) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                birthPlanCategories.forEach { cat ->
                    val count = selections.count {
                        it.category == cat.key && it.status != BirthPlanStatus.SKIP
                    }
                    FilterChip(
                        selected = selectedTab == cat.key,
                        onClick = { selectedTab = cat.key },
                        label = {
                            Text(
                                env.primary(cat.titleHi, cat.titleEn) +
                                    if (count > 0) " ($count)" else "",
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(8.dp))

        when (selectedTab) {
            "starters" -> {
                // Eight curated wishes; tap Prefer/Discuss, tap again to clear.
                STARTER_WISH_KEYS.forEach { key ->
                    val category = birthPlanCategories.firstOrNull { cat ->
                        cat.items.any { it.key == key }
                    }
                    val item = category?.items?.firstOrNull { it.key == key }
                    if (category != null && item != null) {
                        WishCard(
                            env, item, category.key, byKey[item.key]?.status,
                            onClear = {
                                byKey[item.key]?.let { sel ->
                                    deleteWithUndo(
                                        sel,
                                        env.primary(item.labelHi, item.labelEn),
                                    )
                                }
                            },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
            "all_selected" -> {
                val active = selections.filter { it.status != BirthPlanStatus.SKIP }
                if (active.isEmpty()) {
                    BloomCard(corner = 24) {
                        Text(
                            env.primary("अभी कोई इच्छा नहीं चुनी गई", "No wishes selected yet"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                } else {
                    active.forEach { sel ->
                        val template = birthPlanItemByKey(sel.itemKey)
                        val title = if (template != null) {
                            env.primary(template.labelHi, template.labelEn)
                        } else sel.customText
                        BloomCard(corner = 24) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    title,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                StatusPill(
                                    text = if (sel.status == BirthPlanStatus.PREFER) {
                                        env.primary("पसंद", "Prefer")
                                    } else env.primary("चर्चा करें", "Discuss"),
                                    tone = if (sel.status == BirthPlanStatus.PREFER) {
                                        PillTone.Sage
                                    } else PillTone.Apricot,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            TextButton(
                                onClick = { deleteWithUndo(sel, title) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(env.primary("हटाएँ", "Remove"))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
            else -> {
                val category = birthPlanCategories.firstOrNull { it.key == selectedTab }
                if (category != null) {
                    Text(
                        env.primary(category.titleHi, category.titleEn),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(12.dp))
                    category.items.forEach { item ->
                        WishCard(
                            env, item, category.key, byKey[item.key]?.status,
                            onClear = {
                                byKey[item.key]?.let { sel ->
                                    deleteWithUndo(
                                        sel,
                                        env.primary(item.labelHi, item.labelEn),
                                    )
                                }
                            },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = { showCustom = !showCustom },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(env.primary("+ अपनी बात जोड़ें", "+ Add your own wish"))
        }
        if (showCustom) {
            OutlinedTextField(
                value = customWish,
                onValueChange = { customWish = it },
                label = {
                    Text(
                        env.primary(
                            "जैसे: सांस्कृतिक परंपरा या विशेष अनुरोध",
                            "e.g. a cultural tradition or personal note",
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            BloomOutlinedButton(
                text = env.primary("योजना में जोड़ें", "Add to birth plan"),
                icon = MaaIcons.Check,
                onClick = {
                    val text = customWish.trim()
                    if (text.isNotEmpty()) {
                        val now = System.currentTimeMillis()
                        env.scope.launch {
                            env.birthPlanDao.upsert(
                                BirthPlanSelection(
                                    itemKey = "custom:$now",
                                    category = "custom",
                                    customText = text,
                                    status = BirthPlanStatus.PREFER,
                                    updatedEpochMs = now,
                                )
                            )
                        }
                        customWish = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
        }

        if (preferredCount + discussCount > 0) {
            Spacer(Modifier.height(8.dp))
            // Share parity with DoctorSummary: preview the exact text
            // that will be sent, one quiet line, then a warning dialog
            // before anything leaves the phone.
            Text(
                env.primary("साझा करने से पहले देखें", "Preview before you share"),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            BloomCard(corner = 28) {
                Text(
                    formatBirthPlanText(selections, env.hindi),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                env.primary(
                    "निजी जानकारी — सिर्फ़ भरोसेमंद लोगों को।",
                    "Personal information — trusted people only.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            MaaPrimaryButton(
                textHindi = env.primary("जन्म योजना साझा करें", "Share birth plan"),
                icon = MaaIcons.Share,
                onClick = { showShareWarning = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(28.dp))
    }
    if (showShareWarning) {
        AlertDialog(
            onDismissRequest = { showShareWarning = false },
            title = {
                Text(env.primary("साझा करने से पहले", "Before you share"))
            },
            text = {
                Text(
                    env.primary(
                        "इसमें आपकी जन्म संबंधी पसंद और अपनी लिखी बातें होंगी। जिसे भेजेंगी, वह इसे आगे भी भेज सकता है। क्या आप सच में साझा करना चाहती हैं?",
                        "This includes your birth preferences and any wishes you wrote yourself. Whoever receives it could forward it. Do you really want to share?",
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showShareWarning = false
                    shareText(
                        env.context,
                        formatBirthPlanText(selections, env.hindi),
                        env.primary("मेरी जन्म योजना", "My birth plan"),
                    )
                }) { Text(env.primary("हाँ, साझा करें", "Yes, share")) }
            },
            dismissButton = {
                TextButton(onClick = { showShareWarning = false }) {
                    Text(env.primary("नहीं, रहने दें", "No, keep it private"))
                }
            },
        )
    }
    SnackbarHost(
        hostState = snackbarHost,
        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
    )
    }
}


/** Eight starter wishes shown first; the full catalogue stays behind
 *  "More choices". Keys must exist in [birthPlanCategories]. */
private val STARTER_WISH_KEYS = listOf(
    "comp_partner", "env_quiet", "lab_explain_first", "pain_ask_not_offer",
    "mon_minimal_exams", "cord_delayed", "aft_skin_to_skin", "feed_first_hour",
)

/** One wish: Prefer or Discuss. No Skip — not tapping is skipping;
 *  tapping the chosen chip again clears it. */
@Composable
private fun WishCard(
    env: AppEnv,
    item: BirthPlanItemTemplate,
    categoryKey: String,
    current: String?,
    onClear: () -> Unit,
) {
    BloomCard(corner = 24, contentPadding = PaddingValues(16.dp)) {
        Text(
            env.primary(item.labelHi, item.labelEn),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                BirthPlanStatus.PREFER to env.primary("पसंद", "Prefer"),
                BirthPlanStatus.DISCUSS to env.primary("चर्चा करें", "Discuss"),
            ).forEach { (status, label) ->
                FilterChip(
                    selected = current == status,
                    onClick = {
                        if (current == status) {
                            onClear()
                        } else {
                            env.scope.launch {
                                env.birthPlanDao.upsert(
                                    BirthPlanSelection(
                                        itemKey = item.key,
                                        category = categoryKey,
                                        status = status,
                                        updatedEpochMs = System.currentTimeMillis(),
                                    )
                                )
                            }
                        }
                    },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                )
            }
        }
    }
}

/** Pure formatter for sharing the birth plan or embedding it into Doctor Summary. */
fun formatBirthPlanText(selections: List<BirthPlanSelection>, hindi: Boolean): String {
    val preferred = selections.filter { it.status == BirthPlanStatus.PREFER }
    val discuss = selections.filter { it.status == BirthPlanStatus.DISCUSS }
    val lines = mutableListOf<String>()
    lines += if (hindi) "मेरी जन्म योजना — Bloom" else "My Birth Plan — Bloom"
    if (preferred.isNotEmpty()) {
        lines += ""
        lines += if (hindi) "मेरी प्राथमिकताएँ:" else "My preferences:"
        preferred.forEach { s ->
            val t = birthPlanItemByKey(s.itemKey)
            val label = if (t != null) (if (hindi) t.labelHi else t.labelEn) else s.customText
            if (label.isNotBlank()) lines += "• $label"
        }
    }
    if (discuss.isNotEmpty()) {
        lines += ""
        lines += if (hindi) "दाई या डॉक्टर से चर्चा करनी है:" else "To discuss with my midwife or doctor:"
        discuss.forEach { s ->
            val t = birthPlanItemByKey(s.itemKey)
            val label = if (t != null) (if (hindi) t.labelHi else t.labelEn) else s.customText
            if (label.isNotBlank()) lines += "• $label"
        }
    }
    lines += ""
    lines += if (hindi) "माँ और शिशु की सुरक्षा सबसे पहले है — आवश्यकता होने पर योजना बदल सकती है।"
    else "Mother and baby's safety always comes first — plans stay flexible as needed."
    return lines.joinToString("\n")
}
