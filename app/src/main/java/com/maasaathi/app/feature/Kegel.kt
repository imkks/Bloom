package com.maasaathi.app.feature

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.KegelDay
import com.maasaathi.app.data.KegelLogic
import com.maasaathi.app.data.KegelStatistics
import com.maasaathi.app.data.KegelTraining
import com.maasaathi.app.data.MaaDatabase
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.sin

/**
 * Kegel (pelvic-floor) trainer — Lane A parity.
 * 20 levels, exact programme table (142 day-workouts; see KegelData header),
 * guided player with breathing-orb visual + vibration phase cues, no-lock
 * level/day jump, statistics. All copy EN/HI via env.primary(hi, en).
 * Content status: DRAFT, pending clinical review (stated in the UI).
 */

private enum class KegelView { HOME, PLAYER, LEVELS, DAYS }

@Composable
fun KegelScreen(env: AppEnv) {
    val kegelDao = remember { MaaDatabase.get(env.context).kegelDao() }
    var viewName by rememberSaveable { mutableStateOf(KegelView.HOME.name) }
    val view = KegelView.valueOf(viewName)
    var browseLevel by rememberSaveable { mutableStateOf(env.profile.kegelLevel) }

    val trainings by kegelDao.trainings().collectAsState(initial = emptyList())
    val stats by kegelDao.statistics().collectAsState(initial = emptyList())

    // System back steps inside Kegel first, mirroring the UI back row.
    BackHandler(enabled = view == KegelView.LEVELS || view == KegelView.DAYS) {
        viewName = if (view == KegelView.DAYS) KegelView.LEVELS.name
        else KegelView.HOME.name
    }
    val level = env.profile.kegelLevel.coerceIn(1, KegelLogic.LEVELS)
    val dayNum = env.profile.kegelDay.coerceIn(1, KegelLogic.daysInLevel(level))
    val today = KegelLogic.day(level, dayNum)

    when (view) {
        KegelView.PLAYER -> KegelPlayer(
            env = env, level = level, dayNum = dayNum, day = today,
            onExit = { viewName = KegelView.HOME.name },
            onComplete = {
                env.scope.launch {
                    val date = LocalDate.now().toEpochDay()
                    kegelDao.insertTraining(
                        KegelTraining(
                            level = level, day = dayNum, dateEpochDay = date,
                            completedEpochMs = System.currentTimeMillis()
                        )
                    )
                    val existing = kegelDao.statisticsForDate(date)
                    kegelDao.upsertStatistics(
                        KegelStatistics(
                            dateEpochDay = date,
                            seconds = (existing?.seconds ?: 0) +
                                KegelLogic.prescribedSeconds(today)
                        )
                    )
                    val (nextLevel, nextDay) = KegelLogic.next(level, dayNum)
                    env.updateProfile { it.copy(kegelLevel = nextLevel, kegelDay = nextDay) }
                }
            }
        )
        KegelView.LEVELS -> KegelLevels(
            env = env, trainings = trainings,
            currentLevel = level,
            onBack = { viewName = KegelView.HOME.name },
            onPickLevel = { browseLevel = it; viewName = KegelView.DAYS.name }
        )
        KegelView.DAYS -> KegelDays(
            env = env, level = browseLevel, trainings = trainings,
            currentLevel = level, currentDay = dayNum,
            onBack = { viewName = KegelView.LEVELS.name },
            onJump = { chosenDay ->
                env.updateProfile { it.copy(kegelLevel = browseLevel, kegelDay = chosenDay) }
                viewName = KegelView.HOME.name
            }
        )
        KegelView.HOME -> KegelHome(
            env = env, level = level, dayNum = dayNum, day = today,
            trainings = trainings, stats = stats,
            onStart = { viewName = KegelView.PLAYER.name },
            onLevels = { viewName = KegelView.LEVELS.name }
        )
    }
}

@Composable
private fun KegelHome(
    env: AppEnv,
    level: Int,
    dayNum: Int,
    day: KegelDay,
    trainings: List<KegelTraining>,
    stats: List<KegelStatistics>,
    onStart: () -> Unit,
    onLevels: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(
            env.primary("पेल्विक फ़्लोर (कीगल) अभ्यास", "Pelvic floor (Kegel) exercises"),
            style = MaterialTheme.typography.displaySmall
        )
        Text(
            env.primary(
                "20 स्तर · रोज़ एक छोटा अभ्यास। दर्द हो तो रुकें, दाई/डॉक्टर से पूछें।",
                "20 levels · one short workout a day. Stop if it hurts; ask your midwife or doctor."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        val minutes = (KegelLogic.workoutSeconds(day) + 59) / 60
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Text(
                env.primary(
                    "स्तर $level · दिन $dayNum / ${KegelLogic.daysInLevel(level)}",
                    "Level $level · Day $dayNum of ${KegelLogic.daysInLevel(level)}"
                ),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(6.dp))
            Text(
                env.primary(
                    "क्लासिक: ${day.squeezeSec} सेकंड कसें, ${day.relaxSec} सेकंड छोड़ें × ${day.repeats} बार",
                    "Classic: squeeze ${day.squeezeSec} sec, relax ${day.relaxSec} sec × ${day.repeats}"
                ),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                env.primary(
                    "पल्स: ${day.pulsesSec.joinToString(", ")} सेकंड की 3 श्रृंखलाएँ",
                    "Pulses: 3 series of ${day.pulsesSec.joinToString(", ")} sec"
                ),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                env.primary("लगभग $minutes मिनट", "About $minutes minutes"),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            MaaPrimaryButton(
                textHindi = env.primary("आज का अभ्यास शुरू करें", "Start today's workout"),
                textEnglish = env.secondary("आज का अभ्यास शुरू करें", "Start today's workout"),
                onClick = onStart,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
        MaaSecondaryButton(
            textHindi = env.primary("सभी स्तर देखें", "See all levels"),
            textEnglish = env.secondary("सभी स्तर देखें", "See all levels"),
            onClick = onLevels,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))
        Text(env.primary("आपकी प्रगति", "Your progress"),
            style = MaterialTheme.typography.titleLarge)
        val lifetimeMin = KegelLogic.lifetimeSeconds(stats) / 60
        val workoutDays = KegelLogic.workoutDays(stats)
        Text(
            env.primary(
                "कुल $lifetimeMin मिनट · $workoutDays दिन अभ्यास किया",
                "$lifetimeMin minutes in total · $workoutDays workout days"
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(10.dp))
        Last14DaysChart(env, stats)
        Spacer(Modifier.height(16.dp))

        // Per-level totals (only levels with any training, plus current).
        for (lvl in 1..KegelLogic.LEVELS) {
            val doneSec = KegelLogic.levelCompletedSeconds(lvl, trainings)
            if (doneSec == 0L && lvl != level) continue
            val status = when (KegelLogic.levelStatus(lvl, trainings)) {
                KegelLogic.LevelStatus.COMPLETE ->
                    env.primary("पूरा हुआ", "Complete")
                KegelLogic.LevelStatus.IN_PROGRESS ->
                    env.primary("चल रहा है", "In progress")
                KegelLogic.LevelStatus.NOT_STARTED ->
                    env.primary("शुरू नहीं हुआ", "Not started")
            }
            SectionRow(
                titleHindi = env.primary("स्तर $lvl · $status", "Level $lvl · $status"),
                subtitle = env.primary(
                    "${doneSec / 60} / ${KegelLogic.levelTotalSeconds(lvl) / 60} मिनट",
                    "${doneSec / 60} of ${KegelLogic.levelTotalSeconds(lvl) / 60} minutes"
                ),
                icon = MaaIcons.Leaf, tone = PillTone.Sage,
                onClick = onLevels
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "मसौदा सामग्री, चिकित्सकीय समीक्षा बाकी। इलाज का विकल्प नहीं।",
                "This content is a draft pending clinical review. These exercises do not replace medical care."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Last14DaysChart(env: AppEnv, stats: List<KegelStatistics>) {
    val days = KegelLogic.lastDays(stats, LocalDate.now(), 14)
    val maxSec = (days.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(60L)
    val summary = env.primary(
        "पिछले 14 दिन का चार्ट। कुल ${days.sumOf { it.second } / 60} मिनट।",
        "Chart of the last 14 days. ${days.sumOf { it.second } / 60} minutes in total."
    )
    val scheme = MaterialTheme.colorScheme
    Text(env.primary("पिछले 14 दिन", "Last 14 days"),
        style = MaterialTheme.typography.titleMedium)
    Canvas(
        Modifier.fillMaxWidth().height(110.dp).padding(top = 8.dp)
            .semantics { contentDescription = summary }
    ) {
        val slot = size.width / days.size
        val barW = slot * 0.62f
        days.forEachIndexed { i, (_, sec) ->
            val h = (sec.toFloat() / maxSec) * (size.height - 8f)
            drawRoundRect(
                color = if (sec > 0) scheme.secondary else scheme.secondaryContainer,
                topLeft = Offset(i * slot + (slot - barW) / 2, size.height - maxOf(h, 4f)),
                size = androidx.compose.ui.geometry.Size(barW, maxOf(h, 4f)),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2, barW / 2)
            )
        }
    }
}

@Composable
private fun KegelLevels(
    env: AppEnv,
    trainings: List<KegelTraining>,
    currentLevel: Int,
    onBack: () -> Unit,
    onPickLevel: (Int) -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { onBack() }
        Text(env.primary("सभी स्तर", "All levels"),
            style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary(
                "हर स्तर खुला है। क्रम से बढ़ना आसान रहता है।",
                "No level is locked — you can start at any level. Going in order is usually easier."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        for (lvl in 1..KegelLogic.LEVELS) {
            val status = when (KegelLogic.levelStatus(lvl, trainings)) {
                KegelLogic.LevelStatus.COMPLETE -> env.primary("पूरा हुआ", "Complete")
                KegelLogic.LevelStatus.IN_PROGRESS -> env.primary("चल रहा है", "In progress")
                KegelLogic.LevelStatus.NOT_STARTED -> env.primary("शुरू नहीं हुआ", "Not started")
            }
            SectionRow(
                titleHindi = env.primary(
                    "स्तर $lvl" + if (lvl == currentLevel) " · आप यहाँ हैं" else "",
                    "Level $lvl" + if (lvl == currentLevel) " · you are here" else ""
                ),
                subtitle = env.primary(
                    "${KegelLogic.daysInLevel(lvl)} दिन · $status",
                    "${KegelLogic.daysInLevel(lvl)} days · $status"
                ),
                icon = MaaIcons.Leaf,
                tone = if (lvl == currentLevel) PillTone.Blush else PillTone.Sage,
                onClick = { onPickLevel(lvl) }
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun KegelDays(
    env: AppEnv,
    level: Int,
    trainings: List<KegelTraining>,
    currentLevel: Int,
    currentDay: Int,
    onBack: () -> Unit,
    onJump: (Int) -> Unit
) {
    var confirmDay by rememberSaveable { mutableStateOf<Int?>(null) }
    val doneDays = trainings.filter { it.level == level }.map { it.day }.toSet()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        BloomBackButton(env.primary("पीछे", "Back")) { onBack() }
        Text(env.primary("स्तर $level के दिन", "Level $level days"),
            style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(14.dp))
        for (d in 1..KegelLogic.daysInLevel(level)) {
            val workout = KegelLogic.day(level, d)
            val marks = buildList {
                if (d in doneDays) add(env.primary("किया हुआ", "done"))
                if (level == currentLevel && d == currentDay)
                    add(env.primary("आज का दिन", "current day"))
            }.joinToString(" · ")
            SectionRow(
                titleHindi = env.primary("दिन $d", "Day $d"),
                subtitle = env.primary(
                    "कसें ${workout.squeezeSec} से. × ${workout.repeats} · पल्स ${workout.pulsesSec.joinToString("/")}" +
                        if (marks.isNotEmpty()) " · $marks" else "",
                    "Squeeze ${workout.squeezeSec}s × ${workout.repeats} · pulses ${workout.pulsesSec.joinToString("/")}" +
                        if (marks.isNotEmpty()) " · $marks" else ""
                ),
                icon = MaaIcons.Care, tone = PillTone.Blush,
                onClick = { confirmDay = d }
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    confirmDay?.let { d ->
        AlertDialog(
            onDismissRequest = { confirmDay = null },
            title = {
                Text(env.primary("यहाँ से शुरू करें?", "Start from here?"))
            },
            text = {
                Text(
                    env.primary(
                        "आपका वर्तमान अभ्यास स्तर $level, दिन $d हो जाएगा। पुराना रिकॉर्ड बना रहेगा।",
                        "Your current workout will become level $level, day $d. Your past record stays as it is."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { confirmDay = null; onJump(d) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("हाँ, यहाँ से शुरू करें", "Yes, start here")) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmDay = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("रहने दें", "Cancel")) }
            }
        )
    }
}

@Composable
private fun KegelPlayer(
    env: AppEnv,
    level: Int,
    dayNum: Int,
    day: KegelDay,
    onExit: () -> Unit,
    onComplete: () -> Unit
) {
    val phases = remember(day) { KegelLogic.phases(day) }
    var elapsedMs by rememberSaveable { mutableLongStateOf(0L) }
    var paused by rememberSaveable { mutableStateOf(false) }
    var logged by rememberSaveable { mutableStateOf(false) }
    var confirmExit by rememberSaveable { mutableStateOf(false) }
    var lastPhaseIndex by rememberSaveable { mutableStateOf(-1) }

    val state = KegelLogic.phaseAt(phases, elapsedMs)
    BackHandler {
        if (state.finished || elapsedMs == 0L) onExit() else confirmExit = true
    }

    LaunchedEffect(paused, state.finished) {
        while (!paused && !state.finished) {
            delay(100)
            elapsedMs += 100
        }
    }
    // Vibration cue on each phase change.
    LaunchedEffect(state.phaseIndex) {
        if (state.phaseIndex != lastPhaseIndex) {
            lastPhaseIndex = state.phaseIndex
            if (state.phase.vibrateMs > 0) vibrate(env.context, state.phase.vibrateMs)
        }
    }
    LaunchedEffect(state.finished) {
        if (state.finished && !logged) {
            logged = true
            onComplete()
        }
    }

    val phaseLabel = when (state.phase.kind) {
        KegelLogic.PhaseKind.GET_READY -> env.primary("तैयार हो जाएँ…", "Get ready…")
        KegelLogic.PhaseKind.SQUEEZE -> env.primary("कसें", "Squeeze")
        KegelLogic.PhaseKind.RELAX -> env.primary("छोड़ें", "Relax")
        KegelLogic.PhaseKind.REST -> env.primary("आराम करें, साँस लें", "Rest and breathe")
        KegelLogic.PhaseKind.PULSES ->
            if (state.pulseSqueezing) env.primary("कसें", "Squeeze")
            else env.primary("छोड़ें", "Relax")
        KegelLogic.PhaseKind.FINISHED -> env.primary("हो गया", "Finished")
    }
    val phaseDetail = when (state.phase.kind) {
        KegelLogic.PhaseKind.SQUEEZE, KegelLogic.PhaseKind.RELAX ->
            env.primary(
                "${state.phase.index} / ${day.repeats} बार",
                "Rep ${state.phase.index} of ${day.repeats}"
            )
        KegelLogic.PhaseKind.PULSES ->
            env.primary(
                "पल्स श्रृंखला ${state.phase.index} / ${day.pulsesSec.size} — जल्दी-जल्दी कसें और छोड़ें",
                "Pulses series ${state.phase.index} of ${day.pulsesSec.size} — squeeze and release quickly"
            )
        else -> ""
    }
    val remainingSec = (state.remainingInPhaseMs + 999) / 1000
    val totalLeftSec = ((state.totalMs - state.totalElapsedMs) + 999) / 1000

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            BloomBackButton(env.primary("पीछे", "Back")) {
                if (state.finished || elapsedMs == 0L) onExit() else confirmExit = true
            }
        }
        Text(
            env.primary("स्तर $level · दिन $dayNum", "Level $level · Day $dayNum"),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))

        BreathingOrb(
            env = env,
            state = state,
            label = phaseLabel,
            remainingSec = remainingSec
        )
        Spacer(Modifier.height(14.dp))
        Text(phaseLabel, style = MaterialTheme.typography.displaySmall)
        if (phaseDetail.isNotEmpty()) {
            Text(phaseDetail, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!state.finished) {
            Text(
                env.primary(
                    "इस चरण में $remainingSec सेकंड · कुल ${totalLeftSec / 60}:${"%02d".format(totalLeftSec % 60)} बाकी",
                    "$remainingSec sec in this phase · ${totalLeftSec / 60}:${"%02d".format(totalLeftSec % 60)} left in total"
                ),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            Text(
                env.primary(
                    "बहुत बढ़िया। आज का अभ्यास रिकॉर्ड हो गया है।",
                    "Well done. Today's workout has been recorded."
                ),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Spacer(Modifier.height(22.dp))

        if (state.finished) {
            MaaPrimaryButton(
                textHindi = env.primary("हो गया", "Done"),
                textEnglish = env.secondary("हो गया", "Done"),
                onClick = onExit,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MaaPrimaryButton(
                    textHindi = if (paused) env.primary("फिर शुरू करें", "Resume")
                    else env.primary("रोकें", "Pause"),
                    textEnglish = if (paused) env.secondary("फिर शुरू करें", "Resume")
                    else env.secondary("रोकें", "Pause"),
                    onClick = { paused = !paused },
                    modifier = Modifier.weight(1f)
                )
                MaaSecondaryButton(
                    textHindi = env.primary("अभ्यास छोड़ें", "End workout"),
                    textEnglish = env.secondary("अभ्यास छोड़ें", "End workout"),
                    onClick = { confirmExit = true },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                env.primary(
                    "दर्द हो तो तुरंत रुक जाएँ। सामान्य साँस लेते रहें, साँस न रोकें।",
                    "Stop at once if it hurts. Keep breathing normally; do not hold your breath."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text(env.primary("अभ्यास छोड़ दें?", "Leave this workout?")) },
            text = {
                Text(
                    env.primary(
                        "अधूरा अभ्यास रिकॉर्ड नहीं होगा। आप बाद में फिर से शुरू कर सकती हैं।",
                        "An unfinished workout will not be recorded. You can start again later."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { confirmExit = false; onExit() },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("हाँ, छोड़ दें", "Yes, leave")) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmExit = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("अभ्यास जारी रखें", "Keep going")) }
            }
        )
    }
}

/**
 * Breathing orb, data-true: squeeze contracts the orb as the phase
 * progresses, relax lets it expand, pulses toggle every half second,
 * rest breathes slowly. Reduced-motion profile preference freezes the
 * breathing wobble; the arc always shows true phase progress.
 */
@Composable
private fun BreathingOrb(
    env: AppEnv,
    state: KegelLogic.PhaseState,
    label: String,
    remainingSec: Long
) {
    val reducedMotion = com.maasaathi.app.ui.components.rememberReducedMotion()
    val scheme = MaterialTheme.colorScheme
    val progress = state.phaseProgress
    val squeezeAmount = when (state.phase.kind) {
        KegelLogic.PhaseKind.SQUEEZE -> progress
        KegelLogic.PhaseKind.RELAX -> 1f - progress
        KegelLogic.PhaseKind.PULSES -> if (state.pulseSqueezing) 1f else 0f
        KegelLogic.PhaseKind.GET_READY -> progress * 0.3f
        KegelLogic.PhaseKind.REST ->
            if (reducedMotion) 0.25f
            else 0.25f + 0.15f * sin(progress * 2f * PI.toFloat() * 2f)
        KegelLogic.PhaseKind.FINISHED -> 0.4f
    }.coerceIn(0f, 1f)
    val squeezing = state.phase.kind == KegelLogic.PhaseKind.SQUEEZE ||
        state.phase.kind == KegelLogic.PhaseKind.PULSES
    val orbColor: Color = if (squeezing) scheme.primary else scheme.secondary
    val onOrbColor: Color = if (squeezing) scheme.onPrimary else scheme.onSecondary
    val description = env.primary(
        "$label, $remainingSec सेकंड बाकी",
        "$label, $remainingSec seconds left"
    )
    Box(
        Modifier.size(240.dp).semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val centre = Offset(size.width / 2, size.height / 2)
            val maxR = size.minDimension / 2 - 14f
            // Soft halo (static when reduced motion).
            drawCircle(
                color = scheme.primaryContainer,
                radius = maxR * (0.92f - 0.10f * squeezeAmount),
                center = centre
            )
            // Orb: contracts while squeezing.
            drawCircle(
                color = orbColor.copy(alpha = 0.85f),
                radius = maxR * (0.78f - 0.30f * squeezeAmount),
                center = centre
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = maxR * (0.78f - 0.30f * squeezeAmount) * 0.55f,
                center = centre
            )
            // True phase-progress arc.
            drawArc(
                color = scheme.primary,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(centre.x - maxR, centre.y - maxR),
                size = androidx.compose.ui.geometry.Size(maxR * 2, maxR * 2),
                style = Stroke(width = 7f)
            )
        }
        if (!state.finished) {
            Text(
                "$remainingSec",
                style = MaterialTheme.typography.displayMedium,
                color = onOrbColor
            )
        } else {
            Icon(
                com.maasaathi.app.ui.components.BloomIcons.Check,
                contentDescription = null, tint = onOrbColor,
                modifier = Modifier.size(56.dp),
            )
        }
    }
}

private fun vibrate(context: Context, ms: Long) {
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
    } catch (_: Exception) {
        // Vibration is a cue only; never let it break the workout.
    }
}
