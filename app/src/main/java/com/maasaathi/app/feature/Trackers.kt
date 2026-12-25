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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.ContractionEvent
import com.maasaathi.app.data.ContractionSession
import com.maasaathi.app.data.HealthLog
import com.maasaathi.app.data.MovementSession
import com.maasaathi.app.data.SessionLogic
import com.maasaathi.app.data.SymptomLog
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.theme.SageContainer
import com.maasaathi.app.ui.theme.SurfaceContainerLow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun TrackersScreen(env: AppEnv) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        BloomWordmark()
        Spacer(Modifier.height(14.dp))
        Text(env.primary("हल्की ट्रैकिंग", "Gentle tracking"), style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary("सभी ट्रैकर मुफ़्त हैं और बिना इंटरनेट के चलते हैं।",
                "All trackers are free and work without internet."),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        SectionRow(
            titleHindi = env.primary("शिशु की हलचल", "Baby movements"),
            subtitle = env.primary("हलचल गिनें और पैटर्न देखें", "Log movements and patterns"),
            icon = MaaIcons.Care, tone = PillTone.Blush,
            onClick = { env.navigate(Route.Movement) }
        )
        SectionRow(
            titleHindi = env.primary("प्रसव दर्द का समय", "Contraction timer"),
            subtitle = env.primary("दर्द शुरू और ख़त्म होने पर दबाएँ", "Tap when a contraction starts and ends"),
            icon = MaaIcons.Calendar, tone = PillTone.Sage,
            cardColor = SurfaceContainerLow,
            onClick = { env.navigate(Route.Contractions) }
        )
        SectionRow(
            titleHindi = env.primary("वज़न, BP और शुगर", "Weight, BP and sugar"),
            subtitle = env.primary("जाँच में मिले नंबर लिखकर रखें", "Write down numbers from appointments"),
            icon = MaaIcons.Leaf, tone = PillTone.Apricot,
            onClick = { env.navigate(Route.HealthLogs) }
        )
        SectionRow(
            titleHindi = env.primary("लक्षण, मन और नींद", "Symptoms, mood and sleep"),
            subtitle = env.primary("आज कैसा महसूस हो रहा है", "How you feel today"),
            icon = MaaIcons.Care, tone = PillTone.Sage,
            cardColor = SageContainer.copy(alpha = 0.45f),
            onClick = { env.navigate(Route.SymptomLog) }
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun MovementScreen(env: AppEnv) {
    var count by rememberSaveable { mutableIntStateOf(0) }
    var startMs by rememberSaveable { mutableLongStateOf(0L) }
    var elapsedSec by rememberSaveable { mutableLongStateOf(0L) }
    val sessions by env.dao.movementSessions().collectAsState(initial = emptyList())

    LaunchedEffect(startMs) {
        while (startMs > 0) {
            elapsedSec = (System.currentTimeMillis() - startMs) / 1000
            delay(1000)
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("शिशु की हलचल", "Baby movements"),
            style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary(
                "आराम से बैठें या लेटें। हर हलचल पर बड़ा बटन दबाएँ। कोई तय संख्या सुरक्षित होने का प्रमाण नहीं है — हलचल कम लगे या महसूस न हो, तो तुरंत मदद लें।",
                "Sit or lie comfortably. Tap the big button for each movement. No fixed count proves safety — if movement feels reduced or is not felt, get help immediately."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(20.dp))
        Text(
            env.primary("हलचल: $count", "Movements: $count"),
            style = MaterialTheme.typography.displayMedium
        )
        Text(
            env.primary("समय: ${elapsedSec / 60} मिनट ${elapsedSec % 60} सेकंड",
                "Time: ${elapsedSec / 60} min ${elapsedSec % 60} sec"),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        MaaPrimaryButton(
            textHindi = env.primary("हलचल हुई", "Movement felt"),
            textEnglish = env.secondary("हलचल हुई", "Movement felt"),
            onClick = {
                if (startMs == 0L) startMs = System.currentTimeMillis()
                count += 1
            },
            modifier = Modifier.fillMaxWidth().height(96.dp)
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MaaSecondaryButton(
                textHindi = env.primary("ख़त्म करें और सहेजें", "Finish and save"),
                textEnglish = env.secondary("ख़त्म करें और सहेजें", "Finish and save"),
                onClick = {
                    if (startMs > 0) {
                        env.scope.launch {
                            env.dao.insertMovement(
                                MovementSession(
                                    startEpochMs = startMs,
                                    endEpochMs = System.currentTimeMillis(),
                                    count = count
                                )
                            )
                        }
                    }
                    count = 0; startMs = 0; elapsedSec = 0
                },
                modifier = Modifier.weight(1f)
            )
            MaaSecondaryButton(
                textHindi = env.primary("मदद लें", "Get help"),
                textEnglish = env.secondary("मदद लें", "Get help"),
                onClick = { env.navigate(Route.Danger) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("पिछली बार", "Previous sessions"),
            style = MaterialTheme.typography.titleLarge)
        if (sessions.isEmpty()) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No records yet."),
                style = MaterialTheme.typography.bodyLarge)
        }
        sessions.forEach { s ->
            val mins = ((s.endEpochMs ?: s.startEpochMs) - s.startEpochMs) / 60000
            SectionRow(
                titleHindi = env.primary("${s.count} हलचल · $mins मिनट", "${s.count} movements · $mins min"),
                subtitle = java.time.Instant.ofEpochMilli(s.startEpochMs)
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                    .let { env.fmtDate(it) }
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ContractionScreen(env: AppEnv) {
    var sessionId by rememberSaveable { mutableLongStateOf(0L) }
    var currentStart by rememberSaveable { mutableLongStateOf(0L) }
    var nowMs by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    val events by if (sessionId > 0) env.dao.contractionEvents(sessionId)
        .collectAsState(initial = emptyList())
        else androidx.compose.runtime.remember {
            kotlinx.coroutines.flow.flowOf(emptyList<ContractionEvent>())
        }.collectAsState(initial = emptyList())

    LaunchedEffect(currentStart) {
        while (currentStart > 0) {
            nowMs = System.currentTimeMillis()
            delay(1000)
        }
    }

    val logic = events.map { SessionLogic.Contraction(it.startEpochMs, it.endEpochMs) }
    val avgDur = SessionLogic.averageDurationSec(logic)
    val avgInt = SessionLogic.averageIntervalSec(logic)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("प्रसव दर्द का समय", "Contraction timer"),
            style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary(
                "दर्द शुरू होने पर दबाएँ, ख़त्म होने पर फिर दबाएँ। यह समय सिर्फ़ जानकारी के लिए है — अस्पताल जाने का फ़ैसला अपनी दाई या डॉक्टर की सलाह से लें।",
                "Tap when pain starts, tap again when it ends. This timing is information only — decide about going to hospital with your midwife or doctor's advice."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(20.dp))
        if (currentStart > 0) {
            Text(
                env.primary("दर्द चल रहा है: ${(nowMs - currentStart) / 1000} सेकंड",
                    "Contraction: ${(nowMs - currentStart) / 1000} seconds"),
                style = MaterialTheme.typography.displaySmall
            )
        }
        if (avgDur != null || avgInt != null) {
            Text(
                listOfNotNull(
                    avgDur?.let { env.primary("औसत दर्द $it सेकंड", "Average duration $it sec") },
                    avgInt?.let { env.primary("औसत अंतर ${it / 60} मिनट ${it % 60} सेकंड",
                        "Average interval ${it / 60} min ${it % 60} sec") }
                ).joinToString(" · "),
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(Modifier.height(16.dp))
        MaaPrimaryButton(
            textHindi = if (currentStart == 0L)
                env.primary("दर्द शुरू हुआ", "Contraction started")
            else env.primary("दर्द ख़त्म हुआ", "Contraction ended"),
            textEnglish = if (currentStart == 0L)
                env.secondary("दर्द शुरू हुआ", "Contraction started")
            else env.secondary("दर्द ख़त्म हुआ", "Contraction ended"),
            onClick = {
                env.scope.launch {
                    if (currentStart == 0L) {
                        if (sessionId == 0L) {
                            sessionId = env.dao.insertContractionSession(
                                ContractionSession(startEpochMs = System.currentTimeMillis())
                            )
                        }
                        currentStart = System.currentTimeMillis()
                    } else {
                        env.dao.insertContractionEvent(
                            ContractionEvent(
                                sessionId = sessionId,
                                startEpochMs = currentStart,
                                endEpochMs = System.currentTimeMillis()
                            )
                        )
                        currentStart = 0
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(96.dp)
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MaaSecondaryButton(
                textHindi = env.primary("सत्र ख़त्म करें", "End session"),
                textEnglish = env.secondary("सत्र ख़त्म करें", "End session"),
                onClick = {
                    env.scope.launch {
                        if (sessionId > 0) {
                            env.dao.updateContractionSession(
                                ContractionSession(sessionId,
                                    events.firstOrNull()?.startEpochMs ?: System.currentTimeMillis(),
                                    System.currentTimeMillis())
                            )
                        }
                    }
                    sessionId = 0; currentStart = 0
                },
                modifier = Modifier.weight(1f)
            )
            MaaSecondaryButton(
                textHindi = env.primary("मदद लें", "Get help"),
                textEnglish = env.secondary("मदद लें", "Get help"),
                onClick = { env.navigate(Route.Danger) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("इस सत्र के दर्द", "Contractions in this session"),
            style = MaterialTheme.typography.titleLarge)
        if (events.isEmpty()) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No records yet."),
                style = MaterialTheme.typography.bodyLarge)
        }
        events.reversed().forEach { e ->
            val dur = ((e.endEpochMs ?: e.startEpochMs) - e.startEpochMs) / 1000
            SectionRow(
                titleHindi = env.primary("दर्द $dur सेकंड", "Contraction $dur sec"),
                subtitle = java.time.Instant.ofEpochMilli(e.startEpochMs)
                    .atZone(java.time.ZoneId.systemDefault()).toLocalTime()
                    .format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun HealthLogsScreen(env: AppEnv) {
    var kind by rememberSaveable { mutableStateOf("weight") }
    var v1 by rememberSaveable { mutableStateOf("") }
    var v2 by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    val logs by env.dao.healthLogs().collectAsState(initial = emptyList())

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("वज़न, BP और शुगर", "Weight, BP and sugar"),
            style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary(
                "ये नंबर सिर्फ़ रिकॉर्ड के लिए हैं। इनका मतलब अपनी दाई या डॉक्टर से पूछें।",
                "These numbers are only a record. Ask your midwife or doctor what they mean."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "weight" to env.primary("वज़न", "Weight"),
                "bp" to "BP",
                "sugar" to env.primary("शुगर", "Sugar")
            ).forEach { (k, label) ->
                FilterChip(
                    selected = kind == k, onClick = { kind = k; saved = false },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SageContainer,
                    ),
                    label = { Text(label, style = MaterialTheme.typography.titleMedium) },
                    modifier = Modifier.weight(1f).height(56.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        when (kind) {
            "weight" -> FormField(env, "वज़न (किलोग्राम)", "Weight (kg)", v1, numeric = true) { v1 = it }
            "bp" -> {
                FormField(env, "BP ऊपर वाला", "BP systolic", v1, numeric = true) { v1 = it }
                FormField(env, "BP नीचे वाला", "BP diastolic", v2, numeric = true) { v2 = it }
            }
            else -> FormField(env, "शुगर (mg/dL)", "Sugar (mg/dL)", v1, numeric = true) { v1 = it }
        }
        Spacer(Modifier.height(12.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सहेजें", "Save"),
            textEnglish = env.secondary("सहेजें", "Save"),
            onClick = {
                val value = v1.toDoubleOrNull()
                if (value != null) {
                    env.scope.launch {
                        env.dao.insertHealthLog(
                            HealthLog(
                                dateEpochDay = LocalDate.now().toEpochDay(),
                                kind = kind, value1 = value,
                                value2 = v2.toDoubleOrNull()
                            )
                        )
                        saved = true; v1 = ""; v2 = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (saved) {
            Text(env.primary("सहेज लिया गया ✓", "Saved ✓"),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("पुराने रिकॉर्ड", "Past records"),
            style = MaterialTheme.typography.titleLarge)
        if (logs.isEmpty()) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No records yet."),
                style = MaterialTheme.typography.bodyLarge)
        }
        logs.forEach { log ->
            val label = when (log.kind) {
                "weight" -> env.primary("वज़न ${log.value1} किलोग्राम", "Weight ${log.value1} kg")
                "bp" -> "BP ${log.value1.toInt()}/${log.value2?.toInt() ?: "—"}"
                else -> env.primary("शुगर ${log.value1.toInt()}", "Sugar ${log.value1.toInt()}")
            }
            SectionRow(
                titleHindi = label,
                subtitle = env.fmtDate(LocalDate.ofEpochDay(log.dateEpochDay))
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SymptomLogScreen(env: AppEnv) {
    var symptom by rememberSaveable { mutableStateOf("") }
    var mood by rememberSaveable { mutableStateOf("") }
    var sleep by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    val logs by env.dao.symptomLogs().collectAsState(initial = emptyList())

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("लक्षण, मन और नींद", "Symptoms, mood and sleep"),
            style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary(
                "आज कैसा महसूस हो रहा है, लिखकर रखें। खतरे का लक्षण हो तो यहाँ न लिखें — तुरंत मदद लें।",
                "Write how you feel today. If you have a danger sign, do not write it here — get help immediately."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        MaaSecondaryButton(
            textHindi = env.primary("खतरे के लक्षण देखें", "See danger signs"),
            textEnglish = env.secondary("खतरे के लक्षण देखें", "See danger signs"),
            onClick = { env.navigate(Route.Danger) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Text(env.primary("शरीर में कोई तकलीफ़?", "Any discomfort?"),
            style = MaterialTheme.typography.titleLarge)
        ChipRow(env, listOf(
            "कोई नहीं" to "None", "थकान" to "Tired", "जी मिचलाना" to "Nausea",
            "कमर दर्द" to "Back pain", "सिरदर्द" to "Headache", "पैरों में सूजन" to "Swollen feet"
        ), symptom) { symptom = it }
        Spacer(Modifier.height(12.dp))
        Text(env.primary("मन कैसा है?", "How is your mood?"),
            style = MaterialTheme.typography.titleLarge)
        ChipRow(env, listOf(
            "अच्छा" to "Good", "ठीक-ठाक" to "Okay", "उदास" to "Low", "चिंता" to "Worried"
        ), mood) { mood = it }
        Spacer(Modifier.height(12.dp))
        Text(env.primary("नींद कैसी रही?", "How was sleep?"),
            style = MaterialTheme.typography.titleLarge)
        ChipRow(env, listOf(
            "अच्छी" to "Good", "कम" to "Less", "बार-बार टूटी" to "Broken"
        ), sleep) { sleep = it }
        Spacer(Modifier.height(12.dp))
        FormField(env, "कोई और बात", "Anything else", note) { note = it }
        Spacer(Modifier.height(12.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सहेजें", "Save"),
            textEnglish = env.secondary("सहेजें", "Save"),
            onClick = {
                env.scope.launch {
                    env.dao.insertSymptomLog(
                        SymptomLog(
                            dateEpochDay = LocalDate.now().toEpochDay(),
                            symptom = symptom, mood = mood, sleep = sleep, note = note.trim()
                        )
                    )
                    saved = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (saved) {
            Text(env.primary("सहेज लिया गया ✓", "Saved ✓"),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("पुराने रिकॉर्ड", "Past records"),
            style = MaterialTheme.typography.titleLarge)
        logs.forEach { log ->
            SectionRow(
                titleHindi = listOf(log.symptom, log.mood, log.sleep)
                    .filter { it.isNotBlank() }.joinToString(" · ")
                    .ifBlank { env.primary("रिकॉर्ड", "Record") },
                subtitle = env.fmtDate(LocalDate.ofEpochDay(log.dateEpochDay)) +
                    if (log.note.isNotBlank()) " · ${log.note}" else ""
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ChipRow(
    env: AppEnv, options: List<Pair<String, String>>,
    selected: String, onSelect: (String) -> Unit
) {
    options.chunked(3).forEach { row ->
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.forEach { (hi, en) ->
                FilterChip(
                    selected = selected == hi,
                    onClick = { onSelect(hi) },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SageContainer,
                    ),
                    label = { Text(env.primary(hi, en)) },
                    modifier = Modifier.weight(1f).height(56.dp)
                )
            }
        }
    }
}
