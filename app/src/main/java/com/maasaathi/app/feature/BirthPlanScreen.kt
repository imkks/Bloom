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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.maasaathi.app.ui.components.OfflineLine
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
    var selectedTab by rememberSaveable { mutableStateOf("all_selected") }
    var customWish by rememberSaveable { mutableStateOf("") }

    val preferredCount = selections.count { it.status == BirthPlanStatus.PREFER }
    val discussCount = selections.count { it.status == BirthPlanStatus.DISCUSS }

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
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary("मेरी जन्म योजना", "My birth plan"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "अपनी इच्छाएँ चुनें ताकि दाई या डॉक्टर से शांत बातचीत हो सके। सुरक्षा सबसे पहले रहती है, इसलिए योजना लचीली होती है।",
                "Choose your preferences to guide calm conversations with your midwife or doctor. Safety always comes first, so birth plans stay flexible.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))

        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        env.primary(
                            "$preferredCount पसंद · $discussCount चर्चा करनी है",
                            "$preferredCount preferred · $discussCount to discuss",
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        env.primary(
                            "डॉक्टर सारांश में अपने आप जुड़ जाता है।",
                            "Automatically included in your Doctor Summary.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (preferredCount + discussCount > 0) {
                Spacer(Modifier.height(12.dp))
                BloomOutlinedButton(
                    text = env.primary("जन्म योजना साझा करें", "Share birth plan"),
                    icon = MaaIcons.Share,
                    onClick = {
                        val text = formatBirthPlanText(selections, env.hindi)
                        shareText(
                            env.context,
                            text,
                            env.primary("मेरी जन्म योजना", "My birth plan"),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        // Category horizontal ribbon
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedTab == "all_selected",
                onClick = { selectedTab = "all_selected" },
                label = {
                    Text(env.primary("मेरी चुनी हुई (${preferredCount + discussCount})", "Selected (${preferredCount + discussCount})"))
                },
                modifier = Modifier.heightIn(min = 48.dp),
            )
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
        Spacer(Modifier.height(16.dp))

        if (selectedTab == "all_selected") {
            val active = selections.filter { it.status != BirthPlanStatus.SKIP }
            if (active.isEmpty()) {
                BloomCard(corner = 24) {
                    Text(
                        env.primary("अभी कोई इच्छा नहीं चुनी गई", "No wishes selected yet"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        env.primary(
                            "ऊपर किसी भी श्रेणी (माहौल, साथी, दर्द में राहत, स्तनपान आदि) पर टैप करके अपनी पसंद चुनें, या नीचे अपनी बात लिखें।",
                            "Tap any category above (environment, companions, pain relief, feeding, etc.) to pick what matters to you, or add a custom wish below.",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                active.forEach { sel ->
                    val template = birthPlanItemByKey(sel.itemKey)
                    val title = if (template != null) env.primary(template.labelHi, template.labelEn)
                    else sel.customText
                    BloomCard(corner = 24) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            StatusPill(
                                text = if (sel.status == BirthPlanStatus.PREFER)
                                    env.primary("पसंद", "Prefer")
                                else env.primary("चर्चा करें", "Discuss"),
                                tone = if (sel.status == BirthPlanStatus.PREFER) PillTone.Sage else PillTone.Apricot,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                env.scope.launch { env.birthPlanDao.deleteKey(sel.itemKey) }
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(env.primary("हटाएँ", "Remove"))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        } else {
            val category = birthPlanCategories.firstOrNull { it.key == selectedTab }
            if (category != null) {
                Text(
                    env.primary(category.titleHi, category.titleEn),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(12.dp))
                category.items.forEach { item ->
                    val current = byKey[item.key]?.status
                    BloomCard(corner = 24) {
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
                                BirthPlanStatus.SKIP to env.primary("नहीं", "Skip"),
                            ).forEach { (status, label) ->
                                FilterChip(
                                    selected = current == status,
                                    onClick = {
                                        env.scope.launch {
                                            if (current == status) {
                                                env.birthPlanDao.deleteKey(item.key)
                                            } else {
                                                env.birthPlanDao.upsert(
                                                    BirthPlanSelection(
                                                        itemKey = item.key,
                                                        category = category.key,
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
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            env.primary("अपनी कोई और बात जोड़ें", "Add your own wish"),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = customWish,
            onValueChange = { customWish = it },
            label = { Text(env.primary("जैसे: सांस्कृतिक परंपरा या विशेष अनुरोध", "e.g. a cultural tradition or personal note")) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        MaaPrimaryButton(
            textHindi = env.primary("योजना में जोड़ें", "Add to birth plan"),
            icon = MaaIcons.Check,
            enabled = customWish.isNotBlank(),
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
        Spacer(Modifier.height(16.dp))
        OfflineLine(
            text = env.primary(
                "केवल इस फ़ोन में सुरक्षित · डॉक्टर सारांश के साथ साझा करने योग्य",
                "Saved on this phone · Ready to share with your midwife or doctor",
            )
        )
        Spacer(Modifier.height(28.dp))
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
