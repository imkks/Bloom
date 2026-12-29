package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.FruitSize
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.SizeLens
import com.maasaathi.app.content.WeekGuide
import com.maasaathi.app.content.lengthLabel
import com.maasaathi.app.content.sizeComparisonPhraseEn
import com.maasaathi.app.content.sizeComparisonPhraseHi
import com.maasaathi.app.content.storyDeckForWeek
import com.maasaathi.app.content.weightLabel
import com.maasaathi.app.data.Contact
import com.maasaathi.app.data.HealthLog
import com.maasaathi.app.data.JournalEntry
import com.maasaathi.app.data.JournalType
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PlanField
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.ui.components.BloomMark
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomMediaPlaceholder
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomPillChip
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.bloomClickable
import com.maasaathi.app.ui.theme.BloomRadii
import com.maasaathi.app.ui.theme.BloomSerifFamily
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Bloom interactive Material 3 drawers / bottom sheets:
 *  - [BloomMenuSheet]: profile summary, instant theme & text-size switchers, studio shortcuts
 *  - [BabySizeBottomSheet]: detailed baby size comparison popup with lens switcher
 *  - [QuickMoodNoteSheet]: optional 1-sentence reflection right over Today
 *  - [QuickBpBottomSheet]: 2-tap blood pressure logger right over Care
 *  - [QuickWeightBottomSheet]: quick weight logger right over Care
 *  - [PrepareFieldBottomSheet]: focused single-item editor for Prepare checklist rows
 *  - [PrepareContactBottomSheet]: focused editor + instant Call for emergency contacts
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloomMenuSheet(
    env: AppEnv,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val stage = lifecycleOf(env.profile)
    val week = env.profile.dueDate?.let { PregnancyMath.weekForDisplay(it, LocalDate.now()) }
    val name = env.profile.name.trim()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            // Profile header
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = scheme.primaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val initial = name.firstOrNull()?.uppercaseChar()?.toString()
                        if (initial != null) {
                            Text(
                                initial,
                                fontFamily = BloomSerifFamily,
                                style = MaterialTheme.typography.titleLarge,
                                color = scheme.onPrimaryContainer,
                            )
                        } else {
                            BloomMark(Modifier.size(22.dp), colour = scheme.onPrimaryContainer)
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        if (name.isNotEmpty()) name else "Bloom",
                        fontFamily = BloomSerifFamily,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        when {
                            stage == Lifecycle.PAUSED -> env.primary("ट्रैकिंग रुकी है", "Tracking paused")
                            stage == Lifecycle.POSTPARTUM -> env.primary("प्रसवोत्तर देखभाल", "Postpartum care")
                            week != null -> env.primary("सप्ताह $week · इस फ़ोन पर सुरक्षित", "Week $week · Saved on this phone")
                            else -> env.primary("इस फ़ोन पर सुरक्षित", "Saved on this phone")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))

            // Instant Appearance switcher
            Text(
                env.primary("दिखावट", "Appearance"),
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("system", "सिस्टम", "System"),
                    Triple("light", "आइवरी", "Ivory"),
                    Triple("dark", "रात्रि", "Plum night"),
                ).forEach { (mode, hi, en) ->
                    BloomPillChip(
                        label = env.primary(hi, en),
                        selected = env.profile.themeMode == mode,
                        onClick = { env.updateProfile { it.copy(themeMode = mode) } },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            // Instant Text size switcher
            Text(
                env.primary("अक्षर का आकार", "Text size"),
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(0.9f, "छोटा", "Compact"),
                    Triple(1.0f, "सामान्य", "Default"),
                    Triple(1.15f, "बड़ा", "Large"),
                ).forEach { (scale, hi, en) ->
                    BloomPillChip(
                        label = env.primary(hi, en),
                        selected = kotlin.math.abs(env.profile.textScale - scale) < 0.03f,
                        onClick = { env.updateProfile { it.copy(textScale = scale) } },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = scheme.outlineVariant)
            Spacer(Modifier.height(4.dp))

            // Studio shortcuts
            if (stage != Lifecycle.PAUSED) {
                QuietRow(
                    title = env.primary("शिशु स्टूडियो", "Baby studio"),
                    icon = MaaIcons.Care,
                    onClick = { onDismiss(); env.navigate(Route.BabyStudio) },
                )
            }
            QuietRow(
                title = env.primary("आपातकालीन कार्ड", "Emergency card"),
                icon = MaaIcons.Warning,
                onClick = { onDismiss(); env.navigate(Route.EmergencyCard) },
            )
            QuietRow(
                title = env.primary("डॉक्टर के लिए सारांश", "Summary for clinician"),
                icon = MaaIcons.Share,
                onClick = { onDismiss(); env.navigate(Route.DoctorSummary) },
            )
            QuietRow(
                title = env.primary("साथी का पन्ना", "Partner page"),
                icon = MaaIcons.Partner,
                onClick = { onDismiss(); env.navigate(Route.Partner) },
            )
            QuietRow(
                title = env.primary("सभी सेटिंग", "All settings"),
                icon = MaaIcons.Settings,
                onClick = { onDismiss(); env.navigate(Route.Settings) },
                showDivider = false,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BabySizeBottomSheet(
    env: AppEnv,
    week: Int,
    fruitSize: FruitSize,
    guide: WeekGuide,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lens = SizeLens.fromKey(env.profile.sizeGuideLens)
    val phrase = if (env.hindi) sizeComparisonPhraseHi(fruitSize, lens)
    else sizeComparisonPhraseEn(fruitSize, lens)
    val weightText = weightLabel(fruitSize, env.profile.weightUnit == "lb") ?: "—"
    val lengthText = lengthLabel(fruitSize, env.profile.lengthUnit == "in") ?: "—"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.size(116.dp),
                shape = RoundedCornerShape(24.dp),
                color = scheme.surfaceContainerLow,
                border = BorderStroke(1.dp, scheme.outlineVariant),
            ) {
                if (lens == SizeLens.Fruit) {
                    BloomMediaImage(
                        relativePath = RichResourceCatalogs.fruitPhotoAssetForWeek(fruitSize.week).orEmpty(),
                        tier = MediaTier.Cdn,
                        contentDescription = phrase,
                        contentScale = ContentScale.Crop,
                        maxDimensionPx = 640,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)),
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        BloomMediaPlaceholder(Modifier.fillMaxSize())
                        Icon(
                            if (lens == SizeLens.Sweet) MaaIcons.Meal else MaaIcons.Leaf,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                env.primary("सप्ताह $week · अनुमानित आकार", "Week $week · Approximate size"),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                phrase,
                fontFamily = BloomSerifFamily,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(12.dp))

            // Lens switcher
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SizeLens.entries.forEach { option ->
                    BloomPillChip(
                        label = env.primary(option.labelHi, option.labelEn),
                        selected = lens == option,
                        onClick = { env.updateProfile { it.copy(sizeGuideLens = option.key) } },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            // Metric strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = scheme.surfaceContainerLow,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            env.primary("वज़न", "Weight"),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(weightText, style = MaterialTheme.typography.titleMedium)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            env.primary("लंबाई", "Length"),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(lengthText, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                env.primary(guide.babyHi, guide.babyEn),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BloomOutlinedButton(
                    text = env.primary("शिशु स्टूडियो", "Baby studio"),
                    onClick = { onDismiss(); env.navigate(Route.BabyStudio) },
                    modifier = Modifier.weight(1f),
                    horizontalPadding = 10.dp,
                )
                MaaPrimaryButton(
                    textHindi = env.primary("5 कार्ड पढ़ें", "Read 5 cards"),
                    onClick = { onDismiss(); env.openStory(storyDeckForWeek(week)) },
                    modifier = Modifier.weight(1.25f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickMoodNoteSheet(
    env: AppEnv,
    moodLabel: String,
    moodSubtype: String,
    existingEntry: JournalEntry?,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var note by remember(existingEntry?.id) { mutableStateOf(existingEntry?.details.orEmpty()) }
    val today = LocalDate.now()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                env.primary("आज का छोटा नोट · $moodLabel", "Today's reflection · $moodLabel"),
                fontFamily = BloomSerifFamily,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                env.primary("केवल इस फ़ोन पर निजी रूप से सहेजा जाता है", "Saved privately on this phone"),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(env.primary("एक पंक्ति लिखें", "Write a short note")) },
                minLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            MaaPrimaryButton(
                textHindi = env.primary("नोट सहेजें", "Save note"),
                onClick = {
                    val now = System.currentTimeMillis()
                    env.scope.launch {
                        if (existingEntry != null) {
                            env.journalDao.update(
                                existingEntry.copy(
                                    subtype = moodSubtype,
                                    name = moodLabel,
                                    details = note.trim(),
                                    updatedEpochMs = now,
                                )
                            )
                        } else {
                            env.journalDao.insert(
                                JournalEntry(
                                    dateEpochDay = today.toEpochDay(),
                                    name = moodLabel,
                                    details = note.trim(),
                                    type = JournalType.MOOD,
                                    subtype = moodSubtype,
                                    createdEpochMs = now,
                                    updatedEpochMs = now,
                                )
                            )
                        }
                    }
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickBpBottomSheet(
    env: AppEnv,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sys by remember { mutableStateOf("") }
    var dia by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    env.primary("ब्लड प्रेशर दर्ज करें", "Log blood pressure"),
                    fontFamily = BloomSerifFamily,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    env.primary("इतिहास →", "History →"),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.primary,
                    modifier = Modifier.bloomClickable {
                        onDismiss()
                        env.navigate(Route.HealthLogs)
                    },
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = sys,
                    onValueChange = { sys = it.filter(Char::isDigit).take(3); error = false },
                    label = { Text(env.primary("ऊपर वाला", "Top number")) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = dia,
                    onValueChange = { dia = it.filter(Char::isDigit).take(3); error = false },
                    label = { Text(env.primary("नीचे वाला", "Bottom number")) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(env.primary("नोट (वैकल्पिक)", "Note (optional)")) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            if (error) {
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary("दोनों संख्याएँ सही से भरें", "Enter both BP numbers"),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.error,
                )
            }
            Spacer(Modifier.height(16.dp))
            MaaPrimaryButton(
                textHindi = env.primary("सहेजें", "Save reading"),
                onClick = {
                    val s = sys.toDoubleOrNull()
                    val d = dia.toDoubleOrNull()
                    if (s == null || d == null || s !in 40.0..260.0 || d !in 30.0..180.0) {
                        error = true
                    } else {
                        env.scope.launch {
                            env.dao.insertHealthLog(
                                HealthLog(
                                    dateEpochDay = LocalDate.now().toEpochDay(),
                                    kind = "bp",
                                    value1 = s,
                                    value2 = d,
                                    note = note.trim(),
                                )
                            )
                        }
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickWeightBottomSheet(
    env: AppEnv,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isLb = env.profile.weightUnit == "lb"
    var value by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    env.primary("वज़न दर्ज करें", "Log weight"),
                    fontFamily = BloomSerifFamily,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    env.primary("चार्ट →", "Chart →"),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.primary,
                    modifier = Modifier.bloomClickable {
                        onDismiss()
                        env.navigate(Route.Weight)
                    },
                )
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = value,
                onValueChange = {
                    value = it.filter { c -> c.isDigit() || c == '.' }.take(6)
                    error = false
                },
                label = {
                    Text(if (isLb) env.primary("वज़न (lb)", "Weight (lb)") else env.primary("वज़न (kg)", "Weight (kg)"))
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(env.primary("नोट (वैकल्पिक)", "Note (optional)")) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            if (error) {
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary("सही वज़न संख्या लिखें", "Enter a valid weight"),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.error,
                )
            }
            Spacer(Modifier.height(16.dp))
            MaaPrimaryButton(
                textHindi = env.primary("सहेजें", "Save weight"),
                onClick = {
                    val raw = value.toDoubleOrNull()
                    val kg = if (raw == null) null else if (isLb) raw * 0.453592 else raw
                    if (kg == null || kg !in 25.0..250.0) {
                        error = true
                    } else {
                        env.scope.launch {
                            env.dao.insertHealthLog(
                                HealthLog(
                                    dateEpochDay = LocalDate.now().toEpochDay(),
                                    kind = "weight",
                                    value1 = kg,
                                    note = note.trim(),
                                )
                            )
                        }
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrepareFieldBottomSheet(
    env: AppEnv,
    fieldKey: String,
    labelHi: String,
    labelEn: String,
    initialValue: String,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(fieldKey) { mutableStateOf(initialValue) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                env.primary(labelHi, labelEn),
                fontFamily = BloomSerifFamily,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text(env.primary("विवरण लिखें", "Add details")) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (initialValue.isNotBlank()) {
                    BloomOutlinedButton(
                        text = env.primary("हटाएँ", "Clear"),
                        onClick = {
                            env.scope.launch { env.dao.upsertPlanField(PlanField(fieldKey, "")) }
                            onDismiss()
                        },
                        modifier = Modifier.weight(0.8f),
                    )
                }
                MaaPrimaryButton(
                    textHindi = env.primary("सहेजें", "Save"),
                    onClick = {
                        env.scope.launch {
                            env.dao.upsertPlanField(PlanField(fieldKey, draft.trim()))
                        }
                        onDismiss()
                    },
                    modifier = Modifier.weight(1.3f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrepareContactBottomSheet(
    env: AppEnv,
    role: String,
    labelHi: String,
    labelEn: String,
    existing: Contact?,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(role) { mutableStateOf(existing?.name.orEmpty()) }
    var phone by remember(role) { mutableStateOf(existing?.phone.orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                env.primary(labelHi, labelEn),
                fontFamily = BloomSerifFamily,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(env.primary("नाम", "Name")) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(env.primary("फ़ोन नंबर", "Phone number")) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (phone.isNotBlank()) {
                    BloomOutlinedButton(
                        text = env.primary("फ़ोन करें", "Call"),
                        icon = MaaIcons.Call,
                        onClick = { env.call(phone.trim()) },
                        modifier = Modifier.weight(0.95f),
                    )
                }
                MaaPrimaryButton(
                    textHindi = env.primary("सहेजें", "Save"),
                    onClick = {
                        env.scope.launch {
                            env.dao.upsertContact(Contact(role, name.trim(), phone.trim()))
                        }
                        onDismiss()
                    },
                    modifier = Modifier.weight(1.3f),
                )
            }
        }
    }
}
