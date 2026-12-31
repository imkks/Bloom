package com.maasaathi.app.feature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.ContractionEvent
import com.maasaathi.app.data.ContractionLogic
import com.maasaathi.app.data.ContractionSession
import com.maasaathi.app.data.HealthLog
import com.maasaathi.app.data.KickLogic
import com.maasaathi.app.data.MovementSession
import com.maasaathi.app.data.SessionLogic
import com.maasaathi.app.data.SymptomLog
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.SectionRow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Movement / contraction counters + health & symptom logs. (The old
 * Trackers hub screen was removed in R3: nothing navigated to it —
 * Care's tiles are the doors.)
 *
 * Lane A parity depth: counters persist every tap (process-death safe),
 * recover orphaned sessions on entry (kicks cap at 23h, contractions
 * discard after 3h), show ongoing notifications, and keep honest copy —
 * the kick goal of 10 never auto-completes and proves nothing about
 * safety; there is no contraction warning threshold anywhere.
 */

@Composable
fun MovementScreen(env: AppEnv) {
    val sessions by env.dao.movementSessions().collectAsState(initial = emptyList())
    var currentId by rememberSaveable { mutableLongStateOf(0L) }
    var recovered by rememberSaveable { mutableStateOf(false) }
    var notice by rememberSaveable { mutableStateOf("") }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    var manualTargetId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showManual by rememberSaveable { mutableStateOf(false) }

    val zone = ZoneId.systemDefault()
    val current = sessions.firstOrNull { it.id == currentId && it.inProgress }
    val count = current?.count ?: 0
    val startMs = current?.startEpochMs ?: 0L

    // Orphan recovery once per entry: resume a live counter (process death)
    // or cap-and-close one forgotten past 23h.
    LaunchedEffect(Unit) {
        if (!recovered) {
            recovered = true
            val now = System.currentTimeMillis()
            val open = env.dao.openMovementSessions()
            when (val result = KickLogic.recover(open, now)) {
                is KickLogic.Recovery.Resume -> {
                    currentId = result.session.id
                    KickLogic.staleOrphans(open, result.session.id, now)
                        .forEach { env.dao.updateMovement(it) }
                    TrackerNotifications.showKicks(
                        env.context, result.session.count,
                        env.hindi, env.profile.discreetNotifications
                    )
                    notice = env.primary(
                        "पिछली गिनती फिर से शुरू हो गई है।",
                        "Your previous counting has been resumed."
                    )
                }
                is KickLogic.Recovery.CapAndClose -> {
                    env.dao.updateMovement(result.session)
                    KickLogic.staleOrphans(open, null, now)
                        .forEach { env.dao.updateMovement(it) }
                    TrackerNotifications.cancelKicks(env.context)
                    notice = env.primary(
                        "पुरानी गिनती 23 घंटे पर बंद करके सहेज ली गई है।",
                        "An old count was closed at 23 hours and saved."
                    )
                }
                KickLogic.Recovery.None -> {
                    KickLogic.staleOrphans(open, null, now)
                        .forEach { env.dao.updateMovement(it) }
                }
            }
        }
    }

    LaunchedEffect(currentId) {
        while (currentId > 0) {
            nowMs = System.currentTimeMillis()
            delay(1000)
        }
    }

    val elapsedSec = if (startMs > 0) (nowMs - startMs) / 1000 else 0L
    val goalReached = KickLogic.goalState(count) == KickLogic.GoalState.GOAL_REACHED
    val todaySummary = KickLogic.todaySummary(sessions, LocalDate.now(), zone, nowMs)
    val grouped = KickLogic.groupByWeek(sessions, env.profile.dueDate, zone)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("शिशु की हलचल", "Baby movements"),
            style = MaterialTheme.typography.headlineMedium)
        Text(
            env.primary(
                "हर हलचल पर बड़ा बटन दबाएँ। कोई तय संख्या सुरक्षा का प्रमाण नहीं — हलचल कम लगे या महसूस न हो, तो तुरंत मदद लें।",
                "Tap the big button for each movement. No fixed count proves safety — if movement feels reduced or is not felt, get help immediately."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        if (notice.isNotEmpty()) {
            Text(notice, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 10.dp).semantics {
                    liveRegion = LiveRegionMode.Polite
                })
        }
        Spacer(Modifier.height(18.dp))

        // Goal ring (data-true: min(count,10)/10) + count + timer.
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KickRing(env, count)
            Column(Modifier.weight(1f)) {
                Text(
                    env.primary("हलचल: $count", "Movements: $count"),
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    env.primary(
                        "समय: ${KickLogic.formatElapsed(elapsedSec)}",
                        "Time: ${KickLogic.formatElapsed(elapsedSec)}"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (goalReached) env.primary(
                        "$count हलचल हो गईं। आप चाहें तो गिनती जारी रखें या ख़त्म करके सहेजें — यह संख्या अपने आप में सुरक्षा का प्रमाण नहीं है।",
                        "$count movements counted. You can keep counting or finish and save — this number alone does not prove safety."
                    ) else env.primary(
                        "लक्ष्य: ${KickLogic.GOAL} हलचल",
                        "Goal: ${KickLogic.GOAL} movements"
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        MaaPrimaryButton(
            textHindi = env.primary("हलचल हुई", "Movement felt"),
            textEnglish = env.secondary("हलचल हुई", "Movement felt"),
            onClick = {
                val now = System.currentTimeMillis()
                env.scope.launch {
                    val live = current
                    if (live == null) {
                        // First tap creates and persists the session at once.
                        val id = env.dao.insertMovement(
                            MovementSession(
                                startEpochMs = now, endEpochMs = now,
                                count = 1, inProgress = true
                            )
                        )
                        currentId = id
                        TrackerNotifications.showKicks(
                            env.context, 1, env.hindi, env.profile.discreetNotifications
                        )
                    } else {
                        // Every tap is persisted immediately.
                        val updated = live.copy(count = live.count + 1, endEpochMs = now)
                        env.dao.updateMovement(updated)
                        TrackerNotifications.showKicks(
                            env.context, updated.count,
                            env.hindi, env.profile.discreetNotifications
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp)
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MaaSecondaryButton(
                textHindi = env.primary("ख़त्म करें और सहेजें", "Finish and save"),
                textEnglish = env.secondary("ख़त्म करें और सहेजें", "Finish and save"),
                onClick = {
                    val live = current
                    if (live != null) {
                        env.scope.launch {
                            env.dao.updateMovement(
                                live.copy(
                                    endEpochMs = System.currentTimeMillis(),
                                    inProgress = false
                                )
                            )
                        }
                        TrackerNotifications.cancelKicks(env.context)
                        currentId = 0
                        notice = env.primary("सहेज लिया गया", "Saved")
                    }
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
        if (current != null) {
            Spacer(Modifier.height(10.dp))
            TextButton(
                onClick = { confirmReset = true },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(env.primary("यह गिनती हटाएँ", "Discard this count")) }
        }
        Spacer(Modifier.height(18.dp))

        // Today summary.
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Text(env.primary("आज का सार", "Today so far"),
                style = MaterialTheme.typography.titleLarge)
            Text(
                env.primary(
                    "${todaySummary.kicks} हलचल · ${todaySummary.minutes} मिनट · ${todaySummary.sessions} बार गिना",
                    "${todaySummary.kicks} movements · ${todaySummary.minutes} minutes · counted ${todaySummary.sessions} times"
                ),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Spacer(Modifier.height(14.dp))
        MaaSecondaryButton(
            textHindi = env.primary("पुरानी हलचल हाथ से जोड़ें", "Add past movements by hand"),
            textEnglish = env.secondary("पुरानी हलचल हाथ से जोड़ें", "Add past movements by hand"),
            onClick = { manualTargetId = null; showManual = true },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        Text(env.primary("रिकॉर्ड (सप्ताह के अनुसार)", "Records by week"),
            style = MaterialTheme.typography.titleLarge)
        if (grouped.isEmpty()) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No records yet."),
                style = MaterialTheme.typography.bodyLarge)
        }
        grouped.forEach { (week, weekSessions) ->
            Spacer(Modifier.height(10.dp))
            Text(
                if (week == 0) env.primary("सप्ताह तय नहीं", "Week not set")
                else env.primary("सप्ताह $week", "Week $week"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            weekSessions.forEach { s ->
                val mins = ((s.endEpochMs ?: s.startEpochMs) - s.startEpochMs) / 60000
                val start = Instant.ofEpochMilli(s.startEpochMs).atZone(zone)
                SectionRow(
                    titleHindi = env.primary(
                        "${s.count} हलचल · $mins मिनट",
                        "${s.count} movements · $mins min"
                    ),
                    subtitle = env.fmtDateShort(start.toLocalDate()) + " · " +
                        start.toLocalTime().format(
                            DateTimeFormatter.ofPattern("h:mm a", Locale.US)
                        ) + env.primary(" · बदलने के लिए दबाएँ", " · tap to edit"),
                    onClick = { manualTargetId = s.id; showManual = true }
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(env.primary("गिनती हटाएँ?", "Discard this count?")) },
            text = {
                Text(env.primary(
                    "चल रही गिनती हट जाएगी और रिकॉर्ड में नहीं रहेगी।",
                    "The count in progress will be deleted and will not appear in records."
                ))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        current?.let { live ->
                            env.scope.launch { env.dao.deleteMovement(live) }
                        }
                        TrackerNotifications.cancelKicks(env.context)
                        currentId = 0
                        confirmReset = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("हाँ, हटाएँ", "Yes, discard")) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmReset = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("रद्द करें", "Cancel")) }
            }
        )
    }

    if (showManual) {
        val existing = sessions.firstOrNull { it.id == manualTargetId }
        ManualKickDialog(
            env = env,
            existing = existing,
            onDismiss = { showManual = false },
            onSave = { countValue, fromMs, toMs ->
                env.scope.launch {
                    if (existing != null) {
                        env.dao.updateMovement(
                            existing.copy(
                                startEpochMs = fromMs, endEpochMs = toMs,
                                count = countValue, inProgress = false
                            )
                        )
                    } else {
                        env.dao.insertMovement(
                            MovementSession(
                                startEpochMs = fromMs, endEpochMs = toMs,
                                count = countValue, inProgress = false
                            )
                        )
                    }
                }
                showManual = false
                notice = env.primary("सहेज लिया गया", "Saved")
            },
            onDelete = existing?.let { record ->
                {
                    env.scope.launch { env.dao.deleteMovement(record) }
                    showManual = false
                }
            }
        )
    }
}

@Composable
private fun KickRing(env: AppEnv, count: Int) {
    val scheme = MaterialTheme.colorScheme
    val fraction = KickLogic.progressFraction(count)
    val description = env.primary(
        "लक्ष्य ${KickLogic.GOAL} में से $count हलचल",
        "$count of ${KickLogic.GOAL} movements towards the goal"
    )
    Box(
        Modifier.size(104.dp).semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 13f
            drawArc(
                color = scheme.primaryContainer, startAngle = -90f, sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke)
            )
            drawArc(
                color = scheme.primary, startAngle = -90f, sweepAngle = 360f * fraction,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke)
            )
        }
        Text("$count/${KickLogic.GOAL}", style = MaterialTheme.typography.titleLarge)
    }
}

/** Manual add/edit for a movement session: count + first/last date-times. */
@Composable
private fun ManualKickDialog(
    env: AppEnv,
    existing: MovementSession?,
    onDismiss: () -> Unit,
    onSave: (count: Int, fromMs: Long, toMs: Long) -> Unit,
    onDelete: (() -> Unit)?
) {
    val zone = ZoneId.systemDefault()
    val initialFrom = existing?.let {
        Instant.ofEpochMilli(it.startEpochMs).atZone(zone).toLocalDateTime()
    } ?: LocalDateTime.now().minusMinutes(30)
    val initialTo = existing?.let {
        Instant.ofEpochMilli(it.endEpochMs ?: it.startEpochMs).atZone(zone).toLocalDateTime()
    } ?: LocalDateTime.now()

    var countInput by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.count?.toString() ?: "")
    }
    var dateEpochDay by rememberSaveable(existing?.id) {
        mutableStateOf(initialFrom.toLocalDate().toEpochDay())
    }
    var fromMinutes by rememberSaveable(existing?.id) {
        mutableStateOf(initialFrom.hour * 60 + initialFrom.minute)
    }
    var toMinutes by rememberSaveable(existing?.id) {
        mutableStateOf(initialTo.hour * 60 + initialTo.minute)
    }
    // Which picker is open: "", "date", "from", "to".
    var picker by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existing != null) env.primary("रिकॉर्ड बदलें", "Edit record")
                else env.primary("पुरानी हलचल जोड़ें", "Add past movements")
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FormField(env, "हलचल की संख्या", "Number of movements", countInput,
                    numeric = true) { countInput = it }
                MaaSecondaryButton(
                    textHindi = env.primary("तारीख़: ", "Date: ") +
                        env.fmtDateShort(LocalDate.ofEpochDay(dateEpochDay)),
                    textEnglish = env.secondary("तारीख़: ", "Date: ") +
                        env.fmtDateShort(LocalDate.ofEpochDay(dateEpochDay)),
                    onClick = { picker = "date" },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                MaaSecondaryButton(
                    textHindi = env.primary("पहली हलचल: ", "First movement: ") +
                        fmtTimeMinutes(env, fromMinutes),
                    textEnglish = env.secondary("पहली हलचल: ", "First movement: ") +
                        fmtTimeMinutes(env, fromMinutes),
                    onClick = { picker = "from" },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                MaaSecondaryButton(
                    textHindi = env.primary("आख़िरी हलचल: ", "Last movement: ") +
                        fmtTimeMinutes(env, toMinutes),
                    textEnglish = env.secondary("आख़िरी हलचल: ", "Last movement: ") +
                        fmtTimeMinutes(env, toMinutes),
                    onClick = { picker = "to" },
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp))
                }
                if (onDelete != null) {
                    Spacer(Modifier.height(10.dp))
                    MaaSecondaryButton(
                        textHindi = env.primary("यह रिकॉर्ड हटाएँ", "Delete this record"),
                        textEnglish = env.secondary("यह रिकॉर्ड हटाएँ", "Delete this record"),
                        onClick = onDelete,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val countValue = countInput.trim().toIntOrNull()
                    val date = LocalDate.ofEpochDay(dateEpochDay)
                    val fromTime = LocalTime.of(fromMinutes / 60, fromMinutes % 60)
                    val toTime = LocalTime.of(toMinutes / 60, toMinutes % 60)
                    if (countValue == null) {
                        error = env.primary(
                            "कृपया हलचल की संख्या लिखें।",
                            "Please enter the number of movements."
                        )
                    } else {
                        val fromMs = LocalDateTime.of(date, fromTime)
                            .atZone(zone).toInstant().toEpochMilli()
                        val toMs = LocalDateTime.of(date, toTime)
                            .atZone(zone).toInstant().toEpochMilli()
                        error = when (
                            KickLogic.validateManual(
                                countValue, fromMs, toMs, System.currentTimeMillis()
                            )
                        ) {
                            KickLogic.ManualError.COUNT -> env.primary(
                                "हलचल की संख्या 1 से 999 के बीच होनी चाहिए।",
                                "The movement count must be between 1 and 999."
                            )
                            KickLogic.ManualError.ORDER -> env.primary(
                                "आख़िरी हलचल का समय पहली हलचल से पहले नहीं हो सकता।",
                                "The last movement cannot be before the first."
                            )
                            KickLogic.ManualError.FUTURE -> env.primary(
                                "भविष्य का समय नहीं लिखा जा सकता।",
                                "A future time cannot be logged yet."
                            )
                            KickLogic.ManualError.TOO_LONG -> env.primary(
                                "एक गिनती 23 घंटे से लंबी नहीं हो सकती।",
                                "One count cannot be longer than 23 hours."
                            )
                            null -> {
                                onSave(countValue, fromMs, toMs)
                                ""
                            }
                        }
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(env.primary("सहेजें", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(env.primary("रद्द करें", "Cancel"))
            }
        }
    )

    when (picker) {
        "date" -> LaneBDatePicker(
            env = env,
            initial = LocalDate.ofEpochDay(dateEpochDay),
            onDismiss = { picker = "" },
            onPick = { dateEpochDay = it.toEpochDay(); picker = "" }
        )
        "from" -> LaneBTimePicker(
            env = env, initialMinutes = fromMinutes,
            onDismiss = { picker = "" },
            onPick = { fromMinutes = it; picker = "" }
        )
        "to" -> LaneBTimePicker(
            env = env, initialMinutes = toMinutes,
            onDismiss = { picker = "" },
            onPick = { toMinutes = it; picker = "" }
        )
    }
}

@Composable
fun ContractionScreen(env: AppEnv) {
    val sessions by env.dao.contractionSessions().collectAsState(initial = emptyList())
    val allEvents by env.dao.allContractionEvents().collectAsState(initial = emptyList())
    var sessionId by rememberSaveable { mutableLongStateOf(0L) }
    var recovered by rememberSaveable { mutableStateOf(false) }
    var notice by rememberSaveable { mutableStateOf("") }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var deleteEventId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteSessionId by rememberSaveable { mutableStateOf<Long?>(null) }

    val zone = ZoneId.systemDefault()
    val events = allEvents.filter { it.sessionId == sessionId }
        .sortedBy { it.startEpochMs }
    val openEvent = events.lastOrNull { it.endEpochMs == null }
    val lastEvent = events.lastOrNull()
    val contracting = openEvent != null

    // Stale cleanup + orphan recovery once per entry.
    LaunchedEffect(Unit) {
        if (!recovered) {
            recovered = true
            val now = System.currentTimeMillis()
            val open = env.dao.openContractionSessions()
            val bySession = open.associateWith { env.dao.contractionEventsOnce(it.id) }
                .mapKeys { it.key.id }
            val (result, orphans) = ContractionLogic.recover(open, bySession, now)
            orphans.forEach { orphan ->
                env.dao.deleteContractionEventsForSession(orphan.id)
                env.dao.deleteContractionSession(orphan)
            }
            when (result) {
                is ContractionLogic.Recovery.Resume -> {
                    sessionId = result.session.id
                    TrackerNotifications.showContractions(
                        env.context, env.hindi, env.profile.discreetNotifications
                    )
                    notice = env.primary(
                        "पिछला समय फिर से शुरू हो गया है।",
                        "Your previous timing has been resumed."
                    )
                }
                is ContractionLogic.Recovery.Discard -> {
                    env.dao.deleteContractionEventsForSession(result.session.id)
                    env.dao.deleteContractionSession(result.session)
                    TrackerNotifications.cancelContractions(env.context)
                    notice = env.primary(
                        "3 घंटे से पुराना अधूरा रिकॉर्ड हटा दिया गया है।",
                        "An unfinished record older than 3 hours was removed."
                    )
                }
                ContractionLogic.Recovery.None -> Unit
            }
        }
    }

    LaunchedEffect(sessionId) {
        while (sessionId > 0) {
            nowMs = System.currentTimeMillis()
            delay(1000)
        }
    }

    val logic = events.map { SessionLogic.Contraction(it.startEpochMs, it.endEpochMs) }
    val avgDur = SessionLogic.averageDurationSec(logic)
    val avgInt = SessionLogic.averageIntervalSec(logic)
    val phaseStartMs = when {
        openEvent != null -> openEvent.startEpochMs
        lastEvent?.endEpochMs != null -> lastEvent.endEpochMs!!
        else -> 0L
    }
    val phaseSec = if (phaseStartMs > 0) (nowMs - phaseStartMs) / 1000 else 0L
    val history = ContractionLogic.groupSessions(sessions, allEvents)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("प्रसव दर्द का समय", "Contraction timer"),
            style = MaterialTheme.typography.headlineMedium)
        Text(
            env.primary(
                "शुरू पर दबाएँ, ख़त्म पर फिर।",
                "Tap at the start, tap again at the end."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        if (notice.isNotEmpty()) {
            Text(notice, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 10.dp).semantics {
                    liveRegion = LiveRegionMode.Polite
                })
        }
        Spacer(Modifier.height(18.dp))

        if (sessionId > 0) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BreathingRing(env, contracting, phaseSec)
                Column(Modifier.weight(1f)) {
                    Text(
                        when {
                            contracting -> env.primary(
                                "दर्द चल रहा है: ${ContractionLogic.formatTimer(phaseSec)}",
                                "Contraction: ${ContractionLogic.formatTimer(phaseSec)}"
                            )
                            lastEvent != null -> env.primary(
                                "आराम: ${ContractionLogic.formatTimer(phaseSec)}",
                                "Rest: ${ContractionLogic.formatTimer(phaseSec)}"
                            )
                            else -> env.primary("समय चल रहा है", "Timing started")
                        },
                        style = MaterialTheme.typography.displaySmall
                    )
                    if (avgDur != null || avgInt != null) {
                        Text(
                            listOfNotNull(
                                avgDur?.let {
                                    env.primary("औसत दर्द $it सेकंड", "Average duration $it sec")
                                },
                                avgInt?.let {
                                    env.primary(
                                        "औसत अंतर ${it / 60} मिनट ${it % 60} सेकंड",
                                        "Average interval ${it / 60} min ${it % 60} sec"
                                    )
                                }
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        env.primary(
                            "ये औसत सिर्फ़ जानकारी हैं — इनसे यह तय न करें कि अस्पताल कब जाना है।",
                            "These averages are information only — do not use them to decide when to go to hospital."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        MaaPrimaryButton(
            textHindi = if (!contracting)
                env.primary("दर्द शुरू हुआ", "Contraction started")
            else env.primary("दर्द ख़त्म हुआ", "Contraction ended"),
            textEnglish = if (!contracting)
                env.secondary("दर्द शुरू हुआ", "Contraction started")
            else env.secondary("दर्द ख़त्म हुआ", "Contraction ended"),
            onClick = {
                val now = System.currentTimeMillis()
                env.scope.launch {
                    when {
                        openEvent != null -> {
                            // Close the persisted open contraction.
                            env.dao.updateContractionEvent(
                                openEvent.copy(endEpochMs = now)
                            )
                        }
                        sessionId == 0L -> {
                            val id = env.dao.insertContractionSession(
                                ContractionSession(startEpochMs = now)
                            )
                            sessionId = id
                            // Persist the open contraction immediately.
                            env.dao.insertContractionEvent(
                                ContractionEvent(sessionId = id, startEpochMs = now)
                            )
                            TrackerNotifications.showContractions(
                                env.context, env.hindi, env.profile.discreetNotifications
                            )
                        }
                        else -> {
                            env.dao.insertContractionEvent(
                                ContractionEvent(sessionId = sessionId, startEpochMs = now)
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp)
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MaaSecondaryButton(
                textHindi = env.primary("समय ख़त्म करें", "Finish timing"),
                textEnglish = env.secondary("समय ख़त्म करें", "Finish timing"),
                onClick = {
                    val now = System.currentTimeMillis()
                    val liveSession = sessions.firstOrNull { it.id == sessionId }
                    env.scope.launch {
                        openEvent?.let {
                            env.dao.updateContractionEvent(it.copy(endEpochMs = now))
                        }
                        liveSession?.let {
                            env.dao.updateContractionSession(it.copy(endEpochMs = now))
                        }
                    }
                    TrackerNotifications.cancelContractions(env.context)
                    sessionId = 0
                    notice = env.primary("सहेज लिया गया", "Saved")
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

        if (events.isNotEmpty()) {
            Text(env.primary("पिछले 12 दर्द", "Last 12 contractions"),
                style = MaterialTheme.typography.titleLarge)
            ContractionChart(env, events, nowMs)
            Spacer(Modifier.height(8.dp))
            Text(
                env.primary(
                    "गहरा = दर्द · हल्का = आराम",
                    "Dark = contraction · Light = rest"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
        }

        Text(env.primary("पुराने रिकॉर्ड", "Past records"),
            style = MaterialTheme.typography.titleLarge)
        if (history.isEmpty()) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No records yet."),
                style = MaterialTheme.typography.bodyLarge)
        }
        history.forEach { group ->
            val isCurrent = group.session.id == sessionId
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    env.fmtDateShort(
                        Instant.ofEpochMilli(group.session.startEpochMs)
                            .atZone(zone).toLocalDate()
                    ) + if (isCurrent) env.primary(" · चल रहा है", " · in progress") else "",
                    style = MaterialTheme.typography.titleMedium
                )
                if (!isCurrent) {
                    TextButton(
                        onClick = { deleteSessionId = group.session.id },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(env.primary("रिकॉर्ड हटाएँ", "Delete record"))
                    }
                }
            }
            group.events.forEach { e ->
                val dur = ContractionLogic.durationSec(e, nowMs)
                val rest = ContractionLogic.restAfterSec(e, group.events)
                val startTime = Instant.ofEpochMilli(e.startEpochMs).atZone(zone)
                    .toLocalTime()
                    .format(DateTimeFormatter.ofPattern("h:mm:ss a", Locale.US))
                SectionRow(
                    titleHindi = env.primary(
                        "दर्द $dur सेकंड" +
                            (rest?.let { " · आराम ${it / 60}:${"%02d".format(it % 60)}" } ?: ""),
                        "Contraction $dur sec" +
                            (rest?.let { " · rest ${it / 60}:${"%02d".format(it % 60)}" } ?: "")
                    ),
                    subtitle = startTime +
                        if (e.endEpochMs == null)
                            env.primary(" · चल रहा है", " · in progress") else "",
                    onClick = if (isCurrent) null else ({ deleteEventId = e.id })
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    deleteEventId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteEventId = null },
            title = { Text(env.primary("यह दर्द हटाएँ?", "Delete this contraction?")) },
            text = {
                Text(env.primary(
                    "यह रिकॉर्ड हट जाएगा। यह वापस नहीं आएगा।",
                    "This record will be removed. This cannot be undone."
                ))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        allEvents.firstOrNull { it.id == id }?.let { event ->
                            env.scope.launch { env.dao.deleteContractionEvent(event) }
                        }
                        deleteEventId = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("हाँ, हटाएँ", "Yes, delete")) }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteEventId = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("रद्द करें", "Cancel")) }
            }
        )
    }

    deleteSessionId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteSessionId = null },
            title = { Text(env.primary("पूरा रिकॉर्ड हटाएँ?", "Delete the whole record?")) },
            text = {
                Text(env.primary(
                    "इस रिकॉर्ड के सभी दर्द के समय हट जाएँगे। यह वापस नहीं आएगा।",
                    "All contraction timings in this record will be removed. This cannot be undone."
                ))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        sessions.firstOrNull { it.id == id }?.let { session ->
                            env.scope.launch {
                                env.dao.deleteContractionEventsForSession(session.id)
                                env.dao.deleteContractionSession(session)
                            }
                        }
                        deleteSessionId = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("हाँ, हटाएँ", "Yes, delete")) }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteSessionId = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("रद्द करें", "Cancel")) }
            }
        )
    }
}

/**
 * Breathing ring, data-true: arc = seconds into the current minute of the
 * phase; colour distinguishes contraction (rose) from rest (sage). The
 * gentle breathing wobble is disabled by the reduced-motion preference.
 */
@Composable
private fun BreathingRing(env: AppEnv, contracting: Boolean, phaseSec: Long) {
    val reducedMotion = com.maasaathi.app.ui.components.rememberReducedMotion()
    val scheme = MaterialTheme.colorScheme
    val fraction = (phaseSec % 60) / 60f
    val wobble = if (reducedMotion) 0f
    else 0.03f * sin(phaseSec * 2f * PI.toFloat() / 8f)
    val color = if (contracting) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val description = if (contracting) env.primary(
        "दर्द चल रहा है, ${ContractionLogic.formatTimer(phaseSec)}",
        "Contraction in progress, ${ContractionLogic.formatTimer(phaseSec)}"
    ) else env.primary(
        "आराम का समय, ${ContractionLogic.formatTimer(phaseSec)}",
        "Resting, ${ContractionLogic.formatTimer(phaseSec)}"
    )
    Box(
        Modifier.size(96.dp).semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val centre = Offset(size.width / 2, size.height / 2)
            val maxR = size.minDimension / 2 - 8f
            drawCircle(
                color = if (contracting) scheme.primaryContainer else scheme.secondaryContainer,
                radius = maxR * (0.86f + wobble),
                center = centre
            )
            drawCircle(
                color = color.copy(alpha = 0.85f),
                radius = maxR * (0.62f + wobble),
                center = centre
            )
            drawArc(
                color = color, startAngle = -90f, sweepAngle = 360f * fraction,
                useCenter = false,
                topLeft = Offset(centre.x - maxR, centre.y - maxR),
                size = Size(maxR * 2, maxR * 2),
                style = Stroke(width = 7f)
            )
        }
        Text(
            ContractionLogic.formatTimer(phaseSec),
            style = MaterialTheme.typography.titleLarge,
            // onPrimary/onSecondary: white fails on the lightened
            // plum-night primary/secondary.
            color = if (contracting) scheme.onPrimary else scheme.onSecondary
        )
    }
}

@Composable
private fun ContractionChart(env: AppEnv, events: List<ContractionEvent>, nowMs: Long) {
    val bars = ContractionLogic.chartBars(events, nowMs)
    val yMax = ContractionLogic.chartYMaxSec(bars)
    val shown = bars.count { it.totalSec > 0 }
    val summary = env.primary(
        "पिछले $shown दर्द का चार्ट। सबसे लंबा दर्द ${bars.maxOfOrNull { it.durationSec } ?: 0} सेकंड।",
        "Chart of the last $shown contractions. Longest contraction ${bars.maxOfOrNull { it.durationSec } ?: 0} seconds."
    )
    val scheme = MaterialTheme.colorScheme
    Canvas(
        Modifier.fillMaxWidth().height(144.dp).padding(top = 10.dp)
            .semantics { contentDescription = summary }
    ) {
        val slot = size.width / bars.size
        val barW = slot * 0.6f
        bars.forEachIndexed { i, bar ->
            val x = i * slot + (slot - barW) / 2
            val durationH = (bar.durationSec / yMax * size.height).toFloat()
            val restH = (bar.restSec / yMax * size.height).toFloat()
            if (restH > 0f) {
                drawRoundRect(
                    color = scheme.secondaryContainer,
                    topLeft = Offset(x, size.height - durationH - restH),
                    size = Size(barW, restH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2, barW / 2)
                )
            }
            if (durationH > 0f) {
                drawRoundRect(
                    color = scheme.primary,
                    topLeft = Offset(x, size.height - durationH),
                    size = Size(barW, durationH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2, barW / 2)
                )
            } else if (bar.totalSec == 0L) {
                drawRoundRect(
                    color = scheme.primaryContainer,
                    topLeft = Offset(x, size.height - 4f),
                    size = Size(barW, 4f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
                )
            }
        }
    }
}

@Composable
fun HealthLogsScreen(env: AppEnv) {
    var kind by rememberSaveable { mutableStateOf("bp") }
    var v1 by rememberSaveable { mutableStateOf("") }
    var v2 by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    // Weight is not written here: the Weight screen (chart, date picker)
    // is the one weight door. This screen writes BP and sugar only.
    // A restored pre-R3 state could still hold kind="weight"; coerce it
    // so this screen can never write weight again.
    val safeKind = if (kind == "sugar") "sugar" else "bp"
    val logs by env.dao.healthLogs().collectAsState(initial = emptyList())
    val bpSugarLogs = logs.filter { it.kind != "weight" }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("BP और शुगर", "BP and sugar"),
            style = MaterialTheme.typography.headlineMedium)
        Text(
            env.primary(
                "सिर्फ़ रिकॉर्ड। मतलब दाई/डॉक्टर से पूछें।",
                "A record only. Ask your midwife or doctor what it means."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "bp" to "BP",
                "sugar" to env.primary("शुगर", "Sugar")
            ).forEach { (k, label) ->
                FilterChip(
                    selected = safeKind == k, onClick = { kind = k; saved = false },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    label = { Text(label, style = MaterialTheme.typography.titleMedium) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        when (safeKind) {
            "bp" -> {
                FormField(env, "BP ऊपर वाला", "BP top number", v1, numeric = true) { v1 = it }
                FormField(env, "BP नीचे वाला", "BP bottom number", v2, numeric = true) { v2 = it }
            }
            else -> FormField(env, "शुगर (mg/dL)", "Sugar (mg/dL)", v1, numeric = true) { v1 = it }
        }
        Spacer(Modifier.height(12.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सहेजें", "Save"),
            textEnglish = env.secondary("सहेजें", "Save"),
            onClick = {
                val raw = v1.toDoubleOrNull()
                if (raw != null) {
                    env.scope.launch {
                        env.dao.insertHealthLog(
                            HealthLog(
                                dateEpochDay = LocalDate.now().toEpochDay(),
                                kind = safeKind, value1 = raw,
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
            Text(env.primary("सहेज लिया गया", "Saved"),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp).semantics {
                    liveRegion = LiveRegionMode.Polite
                })
        }
        Spacer(Modifier.height(16.dp))
        // Quiet cross-link: weight has one home, with its chart.
        MaaSecondaryButton(
            textHindi = env.primary("वज़न चार्ट के साथ लिखें", "Log weight with its chart"),
            textEnglish = env.secondary("वज़न चार्ट के साथ लिखें", "Log weight with its chart"),
            onClick = { env.navigate(Route.Weight) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Text(env.primary("पुराने रिकॉर्ड", "Past records"),
            style = MaterialTheme.typography.titleLarge)
        if (bpSugarLogs.isEmpty()) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No records yet."),
                style = MaterialTheme.typography.bodyLarge)
        }
        bpSugarLogs.forEach { log ->
            val label = when (log.kind) {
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
            style = MaterialTheme.typography.headlineMedium)
        Text(
            env.primary(
                "आज कैसा लग रहा है? खतरे का लक्षण हो तो यहाँ न लिखें — तुरंत मदद लें।",
                "Write how you feel today. If you have a danger sign, do not write it here — get help immediately."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary(
                "यह रोज़ का रिकॉर्ड है। लंबे नोट डायरी में लिखें।",
                "This is your daily record. Longer notes go in your journal."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = { env.navigate(Route.Journal) },
            modifier = Modifier.heightIn(min = 48.dp)
        ) { Text(env.primary("डायरी खोलें", "Open journal")) }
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
        if (mood == "उदास" || mood == "चिंता") {
            Spacer(Modifier.height(12.dp))
            GentleSupportCard(env)
        }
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
            Text(env.primary("सहेज लिया गया", "Saved"),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp).semantics {
                    liveRegion = LiveRegionMode.Polite
                })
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
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    label = { Text(env.primary(hi, en)) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                )
            }
        }
    }
}
