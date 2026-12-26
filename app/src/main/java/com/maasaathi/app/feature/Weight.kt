package com.maasaathi.app.feature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.HealthLog
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.WeightLogic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Weight intelligence — Lane A parity.
 * Pre-pregnancy weight + height (profile), BMI with the original cutoffs,
 * recommended-gain band per week/category, chart of records vs band,
 * one record per date (upsert), kg/lb + cm/in conversion.
 * Records live in health_logs (kind="weight", kg) so existing weight
 * entries from the Health Logs screen are the same data, not a copy.
 * Content status: DRAFT, pending clinical review (stated in the UI).
 */

@Composable
fun WeightScreen(env: AppEnv) {
    val records by env.dao.weightLogs().collectAsState(initial = emptyList())
    val profile = env.profile
    val lb = profile.weightUnit == "lb"
    val inches = profile.lengthUnit == "in"

    var preWeightInput by rememberSaveable(profile.prePregnancyWeightKg, lb) {
        mutableStateOf(
            profile.prePregnancyWeightKg?.let { fmt1(if (lb) WeightLogic.kgToLb(it) else it) } ?: ""
        )
    }
    var heightInput by rememberSaveable(profile.heightCm, inches) {
        mutableStateOf(
            profile.heightCm?.let { fmt1(if (inches) WeightLogic.cmToIn(it) else it) } ?: ""
        )
    }
    var recordDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var recordWeight by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var deleteTarget by rememberSaveable { mutableStateOf<Long?>(null) }

    fun displayWeight(kg: Double): String =
        if (lb) "${fmt1(WeightLogic.kgToLb(kg))} lb" else "${fmt1(kg)} kg"
    fun displayGain(kg: Double): String =
        if (lb) "${fmt1(WeightLogic.kgToLb(kg))} lb" else "${fmt1(kg)} kg"

    val preKg = profile.prePregnancyWeightKg
    val heightCm = profile.heightCm
    val bmi = if (preKg != null && heightCm != null) WeightLogic.bmi(preKg, heightCm) else null
    val category = bmi?.let { WeightLogic.category(it) }
    val dueDate = profile.dueDate
    val currentWeek = dueDate?.let {
        PregnancyMath.gestationalAge(it, LocalDate.now()).first.coerceIn(0, 42)
    }
    val latest = records.firstOrNull()
    val currentKg = latest?.value1 ?: preKg
    val gainKg = if (currentKg != null && preKg != null) currentKg - preKg else null

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("वज़न और बढ़त", "Weight and gain"),
            style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary(
                "गर्भावस्था से पहले के वज़न और लंबाई से एक सामान्य बढ़त-सीमा बनती है। यह सिर्फ़ जानकारी है — आपके लिए सही सलाह आपकी दाई या डॉक्टर ही दे सकते हैं।",
                "Your pre-pregnancy weight and height give a general gain range. This is information only — your midwife or doctor can advise what is right for you."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        // Unit toggles (stored in profile, shared with Settings).
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("kg" to "kg", "lb" to "lb").forEach { (unit, label) ->
                FilterChip(
                    selected = profile.weightUnit == unit,
                    onClick = { env.updateProfile { it.copy(weightUnit = unit) } },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    label = { Text(label, style = MaterialTheme.typography.titleMedium) },
                    modifier = Modifier.weight(1f).height(56.dp)
                )
            }
            listOf("cm" to "cm", "in" to "in").forEach { (unit, label) ->
                FilterChip(
                    selected = profile.lengthUnit == unit,
                    onClick = { env.updateProfile { it.copy(lengthUnit = unit) } },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    label = { Text(label, style = MaterialTheme.typography.titleMedium) },
                    modifier = Modifier.weight(1f).height(56.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        // Pre-pregnancy weight + height.
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Text(env.primary("शुरुआती जानकारी", "Starting point"),
                style = MaterialTheme.typography.titleLarge)
            FormField(
                env,
                if (lb) "गर्भावस्था से पहले का वज़न (lb)" else "गर्भावस्था से पहले का वज़न (kg)",
                if (lb) "Weight before pregnancy (lb)" else "Weight before pregnancy (kg)",
                preWeightInput, numeric = true
            ) { preWeightInput = it }
            FormField(
                env,
                if (inches) "लंबाई (इंच)" else "लंबाई (cm)",
                if (inches) "Height (inches)" else "Height (cm)",
                heightInput, numeric = true
            ) { heightInput = it }
            MaaPrimaryButton(
                textHindi = env.primary("सहेजें", "Save"),
                textEnglish = env.secondary("सहेजें", "Save"),
                onClick = {
                    val pre = preWeightInput.toDoubleOrNull()
                        ?.let { if (lb) WeightLogic.lbToKg(it) else it }
                    val height = heightInput.toDoubleOrNull()
                        ?.let { if (inches) WeightLogic.inToCm(it) else it }
                    message = when {
                        pre == null || !WeightLogic.isPlausiblePreWeightKg(pre) ->
                            env.primary(
                                "कृपया गर्भावस्था से पहले का सही वज़न लिखें।",
                                "Please enter a valid pre-pregnancy weight."
                            )
                        height == null || !WeightLogic.isPlausibleHeightCm(height) ->
                            env.primary(
                                "कृपया सही लंबाई लिखें।",
                                "Please enter a valid height."
                            )
                        else -> {
                            env.updateProfile {
                                it.copy(momPreWeightKg = pre, momHeightM = height?.div(100.0))
                            }
                            env.primary("सहेज लिया गया ✓", "Saved ✓")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(14.dp))

        // BMI + band summary.
        if (bmi != null && category != null && preKg != null) {
            val categoryLabel = when (category) {
                WeightLogic.BmiCategory.UNDER ->
                    env.primary("कम BMI समूह", "Lower BMI group")
                WeightLogic.BmiCategory.NORMAL ->
                    env.primary("मध्य BMI समूह", "Middle BMI group")
                WeightLogic.BmiCategory.OVER ->
                    env.primary("ऊँचा BMI समूह", "Higher BMI group")
                WeightLogic.BmiCategory.OBESE ->
                    env.primary("सबसे ऊँचा BMI समूह", "Highest BMI group")
            }
            val total = WeightLogic.totalBand(category)
            BloomCard {
                Text(
                    env.primary(
                        "BMI ${fmt1(bmi)} · $categoryLabel",
                        "BMI ${fmt1(bmi)} · $categoryLabel"
                    ),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                if (currentWeek != null) {
                    val band = WeightLogic.bandForWeek(category, currentWeek)
                    Text(
                        env.primary(
                            "सप्ताह $currentWeek तक सामान्य बढ़त: ${displayGain(band.minKg)} – ${displayGain(band.maxKg)}",
                            "Usual gain by week $currentWeek: ${displayGain(band.minKg)} – ${displayGain(band.maxKg)}"
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Text(
                    env.primary(
                        "पूरी गर्भावस्था में कुल सामान्य बढ़त: ${displayGain(total.minKg)} – ${displayGain(total.maxKg)}",
                        "Usual total gain over the whole pregnancy: ${displayGain(total.minKg)} – ${displayGain(total.maxKg)}"
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
                if (gainKg != null && currentKg != null) {
                    Text(
                        env.primary(
                            "अभी का वज़न ${displayWeight(currentKg)} · बढ़त ${displayGain(gainKg)}",
                            "Current weight ${displayWeight(currentKg)} · gain so far ${displayGain(gainKg)}"
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Text(
                    env.primary(
                        "सीमा से बाहर होना अपने आप में कोई समस्या नहीं है। अपनी अगली जाँच में इस बारे में पूछें।",
                        "Being outside the range is not by itself a problem. Ask about it at your next check-up."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))

            if (dueDate != null) {
                WeightChart(env, preKg, category, records, dueDate, lb)
                Spacer(Modifier.height(14.dp))
            } else {
                Text(
                    env.primary(
                        "चार्ट के लिए संभावित प्रसव तारीख़ चाहिए — वह सेटिंग में जोड़ें।",
                        "The chart needs your due date — add it in Settings."
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(14.dp))
            }
        }

        // Add / edit a record (one per date; saving replaces that date).
        BloomCard(color = MaterialTheme.colorScheme.secondaryContainer) {
            Text(env.primary("वज़न लिखें", "Log weight"),
                style = MaterialTheme.typography.titleLarge)
            FormField(env, "तारीख़ (YYYY-MM-DD)", "Date (YYYY-MM-DD)", recordDate) {
                recordDate = it
            }
            FormField(
                env,
                if (lb) "वज़न (lb)" else "वज़न (kg)",
                if (lb) "Weight (lb)" else "Weight (kg)",
                recordWeight, numeric = true
            ) { recordWeight = it }
            MaaPrimaryButton(
                textHindi = env.primary("वज़न सहेजें", "Save weight"),
                textEnglish = env.secondary("वज़न सहेजें", "Save weight"),
                onClick = {
                    val date = runCatching { LocalDate.parse(recordDate.trim()) }.getOrNull()
                    val kg = recordWeight.toDoubleOrNull()
                        ?.let { if (lb) WeightLogic.lbToKg(it) else it }
                    message = when {
                        date == null -> env.primary(
                            "तारीख़ YYYY-MM-DD के रूप में लिखें, जैसे 2026-12-26।",
                            "Write the date as YYYY-MM-DD, for example 2026-12-26."
                        )
                        date.isAfter(LocalDate.now()) -> env.primary(
                            "भविष्य की तारीख़ का वज़न नहीं लिखा जा सकता।",
                            "A future date cannot be logged yet."
                        )
                        kg == null || !WeightLogic.isPlausibleWeightKg(kg) -> env.primary(
                            "कृपया सही वज़न लिखें।",
                            "Please enter a valid weight."
                        )
                        else -> {
                            env.scope.launch {
                                env.dao.deleteWeightOnDate(date.toEpochDay())
                                env.dao.insertHealthLog(
                                    HealthLog(
                                        dateEpochDay = date.toEpochDay(),
                                        kind = "weight", value1 = kg
                                    )
                                )
                            }
                            recordWeight = ""
                            env.primary("सहेज लिया गया ✓", "Saved ✓")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                env.primary(
                    "एक तारीख़ का एक ही रिकॉर्ड रहता है — उसी तारीख़ पर फिर सहेजने से पुराना बदल जाता है।",
                    "One record per date — saving again on the same date replaces the old one."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (message.isNotEmpty()) {
            Text(
                message,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        Spacer(Modifier.height(20.dp))

        Text(env.primary("रिकॉर्ड", "Records"),
            style = MaterialTheme.typography.titleLarge)
        if (records.isEmpty()) {
            Text(env.primary("अभी कोई वज़न रिकॉर्ड नहीं है।", "No weight records yet."),
                style = MaterialTheme.typography.bodyLarge)
        }
        records.forEach { record ->
            val date = LocalDate.ofEpochDay(record.dateEpochDay)
            val weekLabel = dueDate?.let {
                val lmp = PregnancyMath.lmpFromDueDate(it)
                val wk = (ChronoUnit.DAYS.between(lmp, date) / 7).toInt()
                if (wk in 0..42) env.primary(" · सप्ताह $wk", " · week $wk") else ""
            } ?: ""
            SectionRow(
                titleHindi = displayWeight(record.value1) + weekLabel,
                subtitle = env.fmtDateShort(date) + env.primary(
                    " · बदलने के लिए दबाएँ", " · tap to edit"
                ),
                icon = MaaIcons.Leaf, tone = PillTone.Apricot,
                onClick = {
                    recordDate = date.toString()
                    recordWeight = fmt1(if (lb) WeightLogic.kgToLb(record.value1) else record.value1)
                    message = env.primary(
                        "ऊपर नया वज़न लिखकर सहेजें, या यह रिकॉर्ड हटाएँ।",
                        "Enter the corrected weight above and save, or delete this record."
                    )
                }
            )
            MaaSecondaryButton(
                textHindi = env.primary("यह रिकॉर्ड हटाएँ", "Delete this record"),
                textEnglish = env.secondary("यह रिकॉर्ड हटाएँ", "Delete this record"),
                onClick = { deleteTarget = record.id },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "यह सीमा BMI पर आधारित सामान्य जानकारी है, चिकित्सकीय सलाह नहीं। यह सामग्री मसौदा है और चिकित्सकीय समीक्षा बाकी है।",
                "This range is general BMI-based information, not medical advice. This content is a draft pending clinical review."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
    }

    deleteTarget?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(env.primary("रिकॉर्ड हटाएँ?", "Delete this record?")) },
            text = {
                Text(env.primary(
                    "यह वज़न रिकॉर्ड हट जाएगा। यह वापस नहीं आएगा।",
                    "This weight record will be removed. This cannot be undone."
                ))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        records.firstOrNull { it.id == id }?.let { record ->
                            env.scope.launch { env.dao.deleteHealthLog(record) }
                        }
                        deleteTarget = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("हाँ, हटाएँ", "Yes, delete")) }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteTarget = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("रहने दें", "Cancel")) }
            }
        )
    }
}

/**
 * Records vs recommended band, weeks 0..42. Band = pre-pregnancy weight
 * plus the category gain range; records plotted at their gestational week.
 */
@Composable
private fun WeightChart(
    env: AppEnv,
    preKg: Double,
    category: WeightLogic.BmiCategory,
    records: List<HealthLog>,
    dueDate: LocalDate,
    lb: Boolean
) {
    val table = WeightLogic.table(category)
    val lmp = PregnancyMath.lmpFromDueDate(dueDate)
    val points = records.mapNotNull { record ->
        val date = LocalDate.ofEpochDay(record.dateEpochDay)
        val week = ChronoUnit.DAYS.between(lmp, date) / 7.0
        if (week in 0.0..42.0) week to record.value1 else null
    }.sortedBy { it.first }

    val bandMin = preKg + table.minOf { it.minKg }
    val bandMax = preKg + table.maxOf { it.maxKg }
    val yMin = minOf(bandMin, points.minOfOrNull { it.second } ?: bandMin) - 1.0
    val yMax = maxOf(bandMax, points.maxOfOrNull { it.second } ?: bandMax) + 1.0

    fun fmtW(kg: Double) = if (lb) "${fmt1(WeightLogic.kgToLb(kg))} lb" else "${fmt1(kg)} kg"
    val summary = env.primary(
        "वज़न चार्ट: सप्ताह 0 से 42 तक सामान्य सीमा ${fmtW(bandMin)} से ${fmtW(bandMax)}। ${points.size} रिकॉर्ड।",
        "Weight chart: usual range ${fmtW(bandMin)} to ${fmtW(bandMax)} from week 0 to 42. ${points.size} records."
    )

    Text(env.primary("चार्ट — सामान्य सीमा और आपके रिकॉर्ड", "Chart — usual range and your records"),
        style = MaterialTheme.typography.titleMedium)
    Canvas(
        Modifier.fillMaxWidth().height(220.dp).padding(top = 8.dp)
            .semantics { contentDescription = summary }
    ) {
        fun x(week: Double): Float = (week / 42.0 * size.width).toFloat()
        fun y(kg: Double): Float =
            size.height - ((kg - yMin) / (yMax - yMin) * size.height).toFloat()

        // Band polygon.
        val band = Path().apply {
            table.forEachIndexed { week, b ->
                val px = x(week.toDouble()); val py = y(preKg + b.maxKg)
                if (week == 0) moveTo(px, py) else lineTo(px, py)
            }
            for (week in 42 downTo 0) {
                lineTo(x(week.toDouble()), y(preKg + table[week].minKg))
            }
            close()
        }
        drawPath(band, color = Color(0xFFDCE5D8))
        // Band edges.
        val upper = Path().apply {
            table.forEachIndexed { week, b ->
                val px = x(week.toDouble()); val py = y(preKg + b.maxKg)
                if (week == 0) moveTo(px, py) else lineTo(px, py)
            }
        }
        val lower = Path().apply {
            table.forEachIndexed { week, b ->
                val px = x(week.toDouble()); val py = y(preKg + b.minKg)
                if (week == 0) moveTo(px, py) else lineTo(px, py)
            }
        }
        drawPath(upper, color = Color(0xFF5F7161), style = Stroke(width = 2.5f))
        drawPath(lower, color = Color(0xFF5F7161), style = Stroke(width = 2.5f))
        // Pre-pregnancy baseline.
        drawLine(
            color = Color(0xFF5F7161).copy(alpha = 0.5f),
            start = Offset(0f, y(preKg)), end = Offset(size.width, y(preKg)),
            strokeWidth = 2f
        )
        // Records line + points.
        if (points.size > 1) {
            val line = Path().apply {
                points.forEachIndexed { i, (week, kg) ->
                    if (i == 0) moveTo(x(week), y(kg)) else lineTo(x(week), y(kg))
                }
            }
            drawPath(line, color = Color(0xFF8E3B52), style = Stroke(width = 4f))
        }
        points.forEach { (week, kg) ->
            drawCircle(color = Color(0xFF8E3B52), radius = 7f, center = Offset(x(week), y(kg)))
            drawCircle(color = androidx.compose.ui.graphics.Color.White, radius = 3f,
                center = Offset(x(week), y(kg)))
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(env.primary("सप्ताह 0", "Week 0"), style = MaterialTheme.typography.bodyMedium)
        Text(
            env.primary(
                "सीमा ${fmtW(bandMin)} – ${fmtW(bandMax)}",
                "Range ${fmtW(bandMin)} – ${fmtW(bandMax)}"
            ),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(env.primary("सप्ताह 42", "Week 42"), style = MaterialTheme.typography.bodyMedium)
    }
}

private fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)
