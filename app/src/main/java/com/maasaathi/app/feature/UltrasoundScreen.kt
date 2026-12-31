package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.scanKindLabel
import com.maasaathi.app.content.suggestedScanWindows
import com.maasaathi.app.content.ultrasoundDisclaimer
import com.maasaathi.app.content.ultrasoundSafetyNote
import com.maasaathi.app.content.ultrasoundScanKinds
import com.maasaathi.app.content.ultrasoundSchedule
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.UltrasoundRecord
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Ultrasound tracker: a plain-language scan schedule guide plus a private,
 * on-phone record of scans already done. Measurements are copied by hand
 * from the paper report (no photo attachment). Bloom never records or
 * predicts the baby's sex; local protocol and clinician advice win.
 */
@Composable
fun UltrasoundScreen(env: AppEnv) {
    val today = LocalDate.now()
    val records by env.ultrasoundDao.records().collectAsState(initial = emptyList())

    // Add-record form state. Dates are ISO strings, like onboarding.
    var scanDate by rememberSaveable { mutableStateOf(today.toString()) }
    var nextDate by rememberSaveable { mutableStateOf("") }
    var kindKey by rememberSaveable { mutableStateOf("other") }
    var place by rememberSaveable { mutableStateOf(env.profile.facilityName) }
    var weeks by rememberSaveable { mutableStateOf("") }
    var days by rememberSaveable { mutableStateOf("") }
    var measurements by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    var pickerFor by rememberSaveable { mutableStateOf("") } // "" | scan | next
    var deleteTargetId by rememberSaveable { mutableStateOf(-1L) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var showGuide by rememberSaveable { mutableStateOf(false) }

    val upcomingNext = records.mapNotNull { it.nextDateEpochDay }
        .map { LocalDate.ofEpochDay(it) }
        .filter { !it.isBefore(today) }
        .minOrNull()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(1.dp).padding(horizontal = 36.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary("अल्ट्रासाउंड स्कैन", "Ultrasound scans"),
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "आपके स्कैन रिकॉर्ड, और स्कैन कब होते हैं।",
                "Your scan records and when scans happen.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))

        if (upcomingNext != null) {
            BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 28) {
                StatusPill(
                    env.primary("अगला स्कैन", "Next scan"),
                    tone = PillTone.Apricot,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    env.fmtDate(upcomingNext),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary(
                        "जाने से पहले केंद्र से तारीख़ पक्की कर लें।",
                        "Confirm the date with the centre before you go.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(20.dp))
        }

        // ---- Past records -------------------------------------------------
        Text(
            env.primary("आपके स्कैन रिकॉर्ड", "Your scan records"),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(12.dp))
        if (records.isEmpty()) {
            Text(
                env.primary(
                    "अभी कोई रिकॉर्ड नहीं है।",
                    "No records yet.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
        }
        records.forEachIndexed { index, record ->
            val (kindHi, kindEn) = scanKindLabel(record.scanKind)
            BloomCard(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                corner = 24,
            ) {
                Text(
                    env.primary(kindHi, kindEn),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    env.fmtDate(LocalDate.ofEpochDay(record.dateEpochDay)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val details = listOfNotNull(
                    record.place.takeIf { it.isNotBlank() },
                    ultrasoundGestationalAgeText(env, record),
                    record.measurements.takeIf { it.isNotBlank() }?.let {
                        env.primary("नाप: $it", "Measurements: $it")
                    },
                    record.notes.takeIf { it.isNotBlank() },
                    record.nextDateEpochDay?.let {
                        env.primary(
                            "अगला स्कैन: ${env.fmtDateShort(LocalDate.ofEpochDay(it))}",
                            "Next scan: ${env.fmtDateShort(LocalDate.ofEpochDay(it))}",
                        )
                    },
                )
                details.forEach { line ->
                    Spacer(Modifier.height(4.dp))
                    Text(line, style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(12.dp))
                MaaSecondaryButton(
                    textHindi = env.primary("यह रिकॉर्ड मिटाएँ", "Delete this record"),
                    onClick = { deleteTargetId = record.id },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(12.dp))

        BloomOutlinedButton(
            text = env.primary("स्कैन का रिकॉर्ड जोड़ें", "Add a scan record"),
            onClick = { showForm = !showForm },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        if (showForm) {
            // ---- Add a record -------------------------------------------------
            Text(
                env.primary(
                    "वैकल्पिक। रिपोर्ट से भरें।",
                    "Optional. Copy from your report.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            BloomCard( corner = 28) {
                UltrasoundDateField(
                    env = env,
                    labelHi = "स्कैन की तारीख़",
                    labelEn = "Scan date",
                    isoDate = scanDate,
                    onClick = { pickerFor = "scan" },
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    env.primary("कौन-सा स्कैन था?", "Which scan was it?"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(8.dp))
                ultrasoundScanKinds.chunked(2).forEach { rowKinds ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowKinds.forEach { kind ->
                            FilterChip(
                                selected = kindKey == kind.key,
                                onClick = { kindKey = kind.key; saved = false },
                                label = { Text(env.primary(kind.shortHi, kind.shortEn)) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                UltrasoundField(
                    env, "स्कैन की जगह", "Place of scan", place,
                ) { place = it; saved = false }
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        UltrasoundField(
                            env, "सप्ताह (रिपोर्ट से)", "Weeks (from report)", weeks,
                            numeric = true,
                        ) { weeks = it.filter { c -> c.isDigit() }.take(2); saved = false }
                    }
                    Spacer(Modifier.padding(6.dp))
                    Column(Modifier.weight(1f)) {
                        UltrasoundField(
                            env, "दिन (रिपोर्ट से)", "Days (from report)", days,
                            numeric = true,
                        ) { days = it.filter { c -> c.isDigit() }.take(1); saved = false }
                    }
                }
                UltrasoundField(
                    env,
                    "नाप, जैसे रिपोर्ट में लिखा है",
                    "Measurements, as written on the report",
                    measurements,
                    minLines = 2,
                ) { measurements = it; saved = false }
                Text(
                    env.primary(
                        "रिपोर्ट के शब्द: CRL = शुरुआत में शिशु की लंबाई (सिर से नीचे तक)। BPD = शिशु के सिर की चौड़ाई। जैसे लिखा है, वैसा ही उतारें — मतलब दाई या डॉक्टर समझाएँगे।",
                        "Report words: CRL = baby's length (head to bottom) early on. BPD = width across the baby's head. Copy them as written — your midwife or doctor explains what they mean."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                UltrasoundField(
                    env, "कोई और बात", "Anything else", notes, minLines = 2,
                ) { notes = it; saved = false }
                Spacer(Modifier.height(8.dp))
                UltrasoundDateField(
                    env = env,
                    labelHi = "अगले स्कैन की तारीख़ (चाहें तो)",
                    labelEn = "Next scan date (optional)",
                    isoDate = nextDate,
                    onClick = { pickerFor = "next" },
                )
                if (nextDate.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    MaaSecondaryButton(
                        textHindi = env.primary("अगली तारीख़ हटाएँ", "Clear next date"),
                        onClick = { nextDate = ""; saved = false },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Spacer(Modifier.height(16.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("सहेजें", "Save"),
                    textEnglish = env.secondary("सहेजें", "Save"),
                    icon = MaaIcons.Check,
                    onClick = {
                        val scan = runCatching { LocalDate.parse(scanDate) }.getOrNull()
                        val next = if (nextDate.isEmpty()) null
                            else runCatching { LocalDate.parse(nextDate) }.getOrNull()
                        val w = if (weeks.isBlank()) null else weeks.toIntOrNull()
                        val d = if (days.isBlank()) null else days.toIntOrNull()
                        error = when {
                            scan == null -> env.primary(
                                "कृपया स्कैन की सही तारीख़ चुनें।",
                                "Please choose a correct scan date.",
                            )
                            scan.isAfter(today) -> env.primary(
                                "स्कैन की तारीख़ आज से आगे की नहीं हो सकती। आने वाले स्कैन की तारीख़ नीचे ‘अगले स्कैन की तारीख़’ में लिखें।",
                                "The scan date cannot be after today. Put an upcoming scan in “Next scan date” below.",
                            )
                            weeks.isNotBlank() && (w == null || w !in 0..45) -> env.primary(
                                "सप्ताह 0 से 45 के बीच लिखें, या खाली छोड़ दें।",
                                "Write weeks between 0 and 45, or leave it blank.",
                            )
                            days.isNotBlank() && (d == null || d !in 0..6) -> env.primary(
                                "दिन 0 से 6 के बीच लिखें, या खाली छोड़ दें।",
                                "Write days between 0 and 6, or leave it blank.",
                            )
                            nextDate.isNotEmpty() && next == null -> env.primary(
                                "कृपया अगले स्कैन की सही तारीख़ चुनें, या उसे हटा दें।",
                                "Please choose a correct next scan date, or clear it.",
                            )
                            next != null && next.isBefore(today) -> env.primary(
                                "अगले स्कैन की तारीख़ आज या उसके बाद की होनी चाहिए।",
                                "The next scan date should be today or later.",
                            )
                            else -> ""
                        }
                        if (error.isEmpty() && scan != null) {
                            env.scope.launch {
                                env.ultrasoundDao.insert(
                                    UltrasoundRecord(
                                        dateEpochDay = scan.toEpochDay(),
                                        scanKind = kindKey,
                                        place = place.trim(),
                                        gestationalWeeks = w,
                                        gestationalDays = d,
                                        measurements = measurements.trim(),
                                        notes = notes.trim(),
                                        nextDateEpochDay = next?.toEpochDay(),
                                        createdEpochMs = System.currentTimeMillis(),
                                    )
                                )
                                saved = true
                                scanDate = today.toString()
                                nextDate = ""
                                weeks = ""
                                days = ""
                                measurements = ""
                                notes = ""
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (saved) {
                    Text(
                        env.primary("सहेज लिया गया", "Saved"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        BloomOutlinedButton(
            text = env.primary("स्कैन कब-कब होते हैं?", "When do scans happen?"),
            onClick = { showGuide = !showGuide },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        if (showGuide) {
            // ---- Weekly 2D Ultrasound Reference Viewer --------------------
            UltrasoundReferenceGallery(env, today)
            Spacer(Modifier.height(20.dp))
            // ---- Schedule guide ----------------------------------------------
            Text(
                env.primary(ultrasoundSafetyNote.first, ultrasoundSafetyNote.second),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            val due = env.profile.dueDate
            if (due == null) {
                Text(
                    env.primary(
                        "संभावित प्रसव तारीख़ पता हो, तो हर स्कैन की सुझाई तारीख़ें यहाँ दिखेंगी।",
                        "When your estimated due date is known, suggested dates for each scan will show here.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
            }
            val windows = due?.let { suggestedScanWindows(it) }
            ultrasoundSchedule.forEachIndexed { index, info ->
                val window = windows?.getOrNull(index)
                BloomCard(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    corner = 24,
                ) {
                    StatusPill(
                        env.primary(info.windowHi, info.windowEn),
                        tone = PillTone.Neutral,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        env.primary(info.titleHi, info.titleEn),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        env.primary(info.purposeHi, info.purposeEn),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        env.primary("तैयारी: ", "Getting ready: ") +
                            env.primary(info.prepHi, info.prepEn),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (window != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            env.primary(
                                "आपकी तारीख़ के हिसाब से: ${env.fmtDateShort(window.start)} – ${env.fmtDateShort(window.end)}",
                                "For your dates: ${env.fmtDateShort(window.start)} – ${env.fmtDateShort(window.end)}",
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (!today.isBefore(window.start) && !today.isAfter(window.end)) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                env.primary(
                                    "यह समय अभी चल रहा है। अपनी दाई या डॉक्टर से पूछें कि यह स्कैन आपके लिए है या नहीं।",
                                    "This window is open now. Ask your midwife or doctor whether this scan is for you.",
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ListenButton(
                        labelHindi = env.primary("सुनें", "Listen"),
                        onClick = {
                            env.speak(
                                info.titleHi + "। " + info.windowHi + "। " +
                                    info.purposeHi + " तैयारी: " + info.prepHi,
                                info.titleEn + ". " + info.windowEn + ". " +
                                    info.purposeEn + " Getting ready: " + info.prepEn,
                            )
                        },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(8.dp))
            Text(
                env.primary(ultrasoundDisclaimer.first, ultrasoundDisclaimer.second),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(28.dp))
    }

    if (pickerFor.isNotEmpty()) {
        val initialIso = if (pickerFor == "scan") scanDate else nextDate
        UltrasoundDatePickerDialog(
            env = env,
            initialIso = initialIso,
            onDismiss = { pickerFor = "" },
            onPicked = { picked ->
                if (pickerFor == "scan") scanDate = picked else nextDate = picked
                pickerFor = ""
                saved = false
            },
        )
    }

    val deleteTarget = records.firstOrNull { it.id == deleteTargetId }
    if (deleteTarget != null) {
        val (kindHi, kindEn) = scanKindLabel(deleteTarget.scanKind)
        AlertDialog(
            onDismissRequest = { deleteTargetId = -1L },
            title = {
                Text(env.primary("यह रिकॉर्ड मिटाएँ?", "Delete this record?"))
            },
            text = {
                Text(
                    env.primary(
                        "${env.primary(kindHi, kindEn)} · ${env.fmtDateShort(LocalDate.ofEpochDay(deleteTarget.dateEpochDay))}। मिटाया गया रिकॉर्ड वापस नहीं आएगा।",
                        "${env.primary(kindHi, kindEn)} · ${env.fmtDateShort(LocalDate.ofEpochDay(deleteTarget.dateEpochDay))}. A deleted record cannot be brought back.",
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    env.scope.launch { env.ultrasoundDao.delete(deleteTarget) }
                    deleteTargetId = -1L
                }) { Text(env.primary("हाँ, मिटाएँ", "Yes, delete")) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetId = -1L }) {
                    Text(env.primary("रहने दें", "Keep it"))
                }
            },
        )
    }
}

private fun ultrasoundGestationalAgeText(env: AppEnv, record: UltrasoundRecord): String? {
    val w = record.gestationalWeeks
    val d = record.gestationalDays
    return when {
        w != null && d != null -> env.primary(
            "रिपोर्ट के अनुसार $w सप्ताह $d दिन",
            "$w weeks $d days on the report",
        )
        w != null -> env.primary(
            "रिपोर्ट के अनुसार $w सप्ताह",
            "$w weeks on the report",
        )
        d != null -> env.primary(
            "रिपोर्ट के अनुसार $d दिन",
            "$d days on the report",
        )
        else -> null
    }
}

/** Label + large date button; opens the picker via [onClick]. */
@Composable
private fun UltrasoundDateField(
    env: AppEnv,
    labelHi: String,
    labelEn: String,
    isoDate: String,
    onClick: () -> Unit,
) {
    Text(
        env.primary(labelHi, labelEn),
        style = MaterialTheme.typography.titleMedium,
    )
    Spacer(Modifier.height(8.dp))
    val parsed = if (isoDate.isEmpty()) null
        else runCatching { LocalDate.parse(isoDate) }.getOrNull()
    MaaSecondaryButton(
        textHindi = parsed?.let { env.fmtDate(it) }
            ?: env.primary("तारीख़ चुनें", "Choose a date"),
        icon = MaaIcons.Calendar,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UltrasoundDatePickerDialog(
    env: AppEnv,
    initialIso: String,
    onDismiss: () -> Unit,
    onPicked: (String) -> Unit,
) {
    val initial = runCatching { LocalDate.parse(initialIso) }.getOrNull()
        ?: LocalDate.now()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneId.of("UTC"))
            .toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { ms ->
                    onPicked(
                        Instant.ofEpochMilli(ms)
                            .atZone(ZoneId.of("UTC")).toLocalDate().toString()
                    )
                } ?: onDismiss()
            }) { Text(env.primary("ठीक है", "OK")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(env.primary("रद्द करें", "Cancel"))
            }
        },
    ) { DatePicker(state = state) }
}

@Composable
private fun UltrasoundReferenceGallery(env: AppEnv, today: LocalDate) {
    val due = env.profile.dueDate
    val initialWeek = due?.let { PregnancyMath.contentWeek(it, today).coerceIn(4, 40) } ?: 20
    var refWeek by rememberSaveable { mutableIntStateOf(initialWeek) }
    val extras = RichResourceCatalogs.weekExtrasFor(env.context, refWeek)
    val imagePath = extras?.us2dImage.orEmpty()

    BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
        StatusPill(
            text = env.primary("संदर्भ अल्ट्रासाउंड · सप्ताह $refWeek", "Reference ultrasound · Week $refWeek"),
            tone = PillTone.Blush,
        )
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0E0E10),
            modifier = Modifier.fillMaxWidth().aspectRatio(1.45f).clip(RoundedCornerShape(22.dp)),
        ) {
            BloomMediaImage(
                relativePath = imagePath,
                tier = MediaTier.Core,
                contentDescription = env.primary(
                    "सप्ताह $refWeek का संदर्भ अल्ट्रासाउंड",
                    "Week $refWeek reference ultrasound",
                ),
                contentScale = ContentScale.Fit,
                maxDimensionPx = 800,
                modifier = Modifier.fillMaxSize(),
                fallback = {
                    Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                        Text(
                            env.primary(
                                "इस सप्ताह के लिए संदर्भ स्कैन उपलब्ध नहीं है।",
                                "Reference scan is not available for this week.",
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                },
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BloomOutlinedButton(
                text = env.primary("← पिछला", "← Prev"),
                onClick = { if (refWeek > 4) refWeek -= 1 },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            Text(
                env.primary("सप्ताह $refWeek / 40", "Week $refWeek of 40"),
                style = MaterialTheme.typography.titleMedium,
            )
            BloomOutlinedButton(
                text = env.primary("अगला →", "Next →"),
                onClick = { if (refWeek < 40) refWeek += 1 },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "ये केवल उदाहरण चित्र हैं — आपका वास्तविक स्कैन अलग दिख सकता है।",
                "Illustrative reference scans only — your actual scan will look unique.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun UltrasoundField(
    env: AppEnv,
    hi: String,
    en: String,
    value: String,
    numeric: Boolean = false,
    minLines: Int = 1,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(env.primary(hi, en)) },
        singleLine = minLines == 1,
        minLines = minLines,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = if (numeric) KeyboardOptions(
            keyboardType = KeyboardType.Number
        ) else KeyboardOptions.Default,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    )
}
