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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.questionCategories
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.Question
import com.maasaathi.app.data.VisitRecord
import com.maasaathi.app.data.isOverdue
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.data.upcomingAppointments
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomRingMini
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.CareThreadStep
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.ClinicTokenCard
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.KnotState
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.HubSettingsButton
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.ReselectScrollEffect
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.components.VerticalCareThread
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Suggested doctor questions, counted from content — never hardcoded. */
val suggestedQuestionCount: Int get() = questionCategories.sumOf { it.questions.size }

/**
 * Care — clinic card first: next check-up date large on the care thread,
 * tracker tiles showing last real values, appointments, doctor questions.
 * Paused/loss is fenced behind a user-paced "show everything".
 */
@Composable
fun CareScreen(env: AppEnv) {
    val today = LocalDate.now()
    val due = env.profile.dueDate ?: today.plusWeeks(16)
    val displayWeek = PregnancyMath.weekForDisplay(due, today)
    val nextAnc = PregnancyMath.nextAncContact(due, today)
    val healthLogs by env.dao.healthLogs().collectAsState(initial = emptyList())
    val movements by env.dao.movementSessions().collectAsState(initial = emptyList())
    val contractions by env.dao.contractionSessions().collectAsState(initial = emptyList())
    val lastWeight = healthLogs.firstOrNull { it.kind == "weight" }
    val lastBp = healthLogs.firstOrNull { it.kind == "bp" }
    val lastMovement = movements.firstOrNull()
    val lastContraction = contractions.firstOrNull()
    val myAppointments by env.appointmentDao.appointments().collectAsState(initial = emptyList())
    val upcomingMine = upcomingAppointments(myAppointments, today)
    var showEverything by rememberSaveable { mutableStateOf(false) }
    val fenced = lifecycleOf(env.profile) == Lifecycle.PAUSED && !showEverything

    MaaScaffold(
        selected = MaaDestination.Care,
        onDestinationSelected = { dest ->
            env.navigate(
                when (dest) {
                    MaaDestination.Today -> Route.Today
                    MaaDestination.Learn -> Route.Learn
                    MaaDestination.Care -> Route.Care
                    MaaDestination.Prepare -> Route.Prepare
                }
            )
        },
        onGetHelp = { env.navigate(Route.Danger) },
        hindi = env.hindi,
    ) { padding ->
        val scrollState = rememberScrollState()
        ReselectScrollEffect(env.reselectTick, scrollState)
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(scrollState).padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    env.primary("देखभाल", "Care"),
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.weight(1f),
                )
                HubSettingsButton(env.hindi) { env.navigate(Route.Settings) }
                if (!fenced) {
                    BloomRingMini(
                        currentWeek = displayWeek,
                        contentDescription = env.primary(
                            "सप्ताह $displayWeek, कुल 40", "Week $displayWeek of 40",
                        ),
                    )
                }
            }

            if (fenced) {
                Spacer(Modifier.height(16.dp))
                QuietRow(
                    title = env.primary("निजी डायरी", "Private journal"),
                    subtitle = env.primary("केवल इस फ़ोन पर", "Only on this phone"),
                    icon = MaaIcons.Journal,
                    onClick = { env.navigate(Route.Journal) },
                )
                QuietRow(
                    title = env.primary("उबार और तुरंत मदद", "Recovery and urgent help"),
                    subtitle = env.primary(
                        "अधिक ख़ून, बुख़ार, तेज़ दर्द या चक्कर में तुरंत चिकित्सक से मिलें",
                        "Get medical care right away for heavy bleeding, fever, strong pain, or faintness",
                    ),
                    icon = MaaIcons.Warning,
                    onClick = { env.navigate(Route.Danger) },
                )
                QuietRow(
                    title = env.primary("यात्रा के विकल्प", "Journey options"),
                    icon = MaaIcons.Leaf,
                    onClick = { env.navigate(Route.Lifecycle) },
                    showDivider = false,
                )
                Spacer(Modifier.height(16.dp))
                BloomOutlinedButton(
                    text = env.primary("सब कुछ दिखाएँ", "Show everything"),
                    onClick = { showEverything = true },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                return@Column
            }

            if (isOverdue(env.profile, today)) {
                Spacer(Modifier.height(16.dp))
                OverdueCard(env)
            }
            Spacer(Modifier.height(18.dp))

            // Clinic card: next date large, care thread under it.
            BloomCard(
                color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 32,
                onClick = { env.navigate(Route.AncPlanner) },
            ) {
                Text(
                    env.primary("अगली जाँच", "Next check-up"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    nextAnc?.let { env.fmtDate(it) }
                        ?: env.primary("दाई या डॉक्टर से तारीख़ पूछें", "Ask your midwife or doctor"),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    env.profile.facilityName.ifBlank {
                        env.primary("क्लीनिक या अस्पताल", "Clinic or hospital")
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                val schedule = PregnancyMath.ancSchedule(due)
                val nextIndex = schedule.indexOfFirst { it == nextAnc }
                    .takeIf { it >= 0 } ?: schedule.lastIndex
                val window = (nextIndex - 1..nextIndex + 2).filter { it in schedule.indices }
                VerticalCareThread(
                    steps = window.map { i ->
                        val date = schedule[i]
                        val week = PregnancyMath.ANC_CONTACT_WEEKS[i]
                        CareThreadStep(
                            labelHindi = env.primary("सप्ताह $week की जाँच", "Week $week check-up"),
                            state = when {
                                date.isBefore(today) -> KnotState.Done
                                date == nextAnc -> KnotState.Current
                                else -> KnotState.Upcoming
                            },
                            detail = env.fmtDateShort(date),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    doneWord = env.primary("हो गई", "Done"),
                    nextWord = env.primary("अगली", "Next"),
                    upcomingWord = env.primary("आने वाली", "Upcoming"),
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    env.primary("देखभाल योजना देखें", "See the care plan"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(10.dp))
            BloomOutlinedButton(
                text = env.primary("डॉक्टर के सवाल चुनें", "Pick doctor questions"),
                onClick = { env.navigate(Route.Questions) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(22.dp))

            // Trackers: last real value on each tile, one tap to log.
            SectionHeader(env.primary("आज दर्ज करें", "Log today"))
            // Four core trackers as tiles: the ones a worried or clinic
            // moment reaches for. The rest are quiet rows, not equals.
            CareToolGridRow(
                left = CareToolTile(
                    env.primary("हलचल", "Kicks"),
                    lastMovement?.let { env.primary("आख़िरी: ${it.count}", "Last: ${it.count}") }
                        ?: env.primary("गिनें", "Count"),
                    MaaIcons.Kick, PillTone.Neutral,
                ) { env.navigate(Route.Movement) },
                right = CareToolTile(
                    env.primary("प्रसव दर्द", "Contractions"),
                    lastContraction?.let {
                        env.fmtDateShort(LocalDate.ofEpochDay(it.startEpochMs / 86_400_000))
                    } ?: env.primary("टाइमर", "Timer"),
                    MaaIcons.Contraction, PillTone.Neutral,
                ) { env.navigate(Route.Contractions) },
            )
            Spacer(Modifier.height(10.dp))
            CareToolGridRow(
                left = CareToolTile(
                    env.primary("BP और शुगर", "BP & sugar"),
                    lastBp?.let { "BP ${it.value1.toInt()}/${it.value2?.toInt() ?: "—"}" }
                        ?: env.primary("लॉग", "Log"),
                    MaaIcons.HeartPulse, PillTone.Neutral,
                ) { env.navigate(Route.HealthLogs) },
                right = CareToolTile(
                    env.primary("वज़न", "Weight"),
                    lastWeight?.let { "${trimNum(it.value1)} kg" }
                        ?: env.primary("चार्ट", "Chart"),
                    MaaIcons.Weight, PillTone.Neutral,
                ) { env.navigate(Route.Weight) },
            )
            Spacer(Modifier.height(8.dp))
            QuietRow(
                title = env.primary("डायरी", "Journal"),
                subtitle = env.primary("नोट और मन की बात", "Notes and how you feel"),
                icon = MaaIcons.Journal,
                onClick = { env.navigate(Route.Journal) },
            )
            QuietRow(
                title = env.primary("अल्ट्रासाउंड", "Scans"),
                subtitle = env.primary("रिकॉर्ड", "Records"),
                icon = MaaIcons.Ultrasound,
                onClick = { env.navigate(Route.Ultrasound) },
            )
            QuietRow(
                title = env.primary("कीगल", "Kegel"),
                subtitle = env.primary(
                    "स्तर ${env.profile.kegelLevel} / 20",
                    "Level ${env.profile.kegelLevel} / 20",
                ),
                icon = MaaIcons.Kegel,
                onClick = { env.navigate(Route.Kegel) },
            )
            QuietRow(
                title = env.primary("बढ़ता पेट", "Bump"),
                subtitle = env.primary("फ़ोटो", "Photos"),
                icon = MaaIcons.Camera,
                onClick = { env.navigate(Route.Bump) },
            )
            QuietRow(
                title = env.primary("लक्षण और सभी ट्रैकर", "Symptoms and all trackers"),
                icon = MaaIcons.Symptom,
                onClick = { env.navigate(Route.Trackers) },
                showDivider = false,
            )
            Spacer(Modifier.height(18.dp))

            SectionHeader(env.primary("मुलाक़ातें", "Appointments"))
            if (upcomingMine.isNotEmpty()) {
                upcomingMine.take(2).forEach { appointment ->
                    AppointmentCard(env, appointment, today) {
                        env.navigate(Route.Appointments)
                    }
                    Spacer(Modifier.height(10.dp))
                }
            } else {
                SectionRow(
                    titleHindi = env.primary("मुलाक़ात जोड़ें", "Add an appointment"),
                    subtitle = env.primary("जाँच, स्कैन या क्लास", "Check-up, scan, or class"),
                    icon = MaaIcons.Calendar, tone = PillTone.Apricot,
                    cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    onClick = { env.navigate(Route.Appointments) },
                )
            }
            SectionRow(
                titleHindi = env.primary("जाँच रिकॉर्ड जोड़ें", "Add check-up record"),
                subtitle = env.primary("BP, वज़न, शिशु धड़कन", "BP, weight, baby heart rate"),
                icon = MaaIcons.HeartPulse, tone = PillTone.Neutral,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                onClick = { env.navigate(Route.VisitForm) },
            )
            QuietRow(
                title = env.primary("डॉक्टर के लिए सारांश", "Summary for your doctor"),
                subtitle = env.primary("जाँच पर दिखाएँ", "Show at your check-up"),
                icon = MaaIcons.Share,
                onClick = { env.navigate(Route.DoctorSummary) },
            )
            QuietRow(
                title = env.primary("समय-रेखा", "Timeline"),
                icon = MaaIcons.Calendar,
                onClick = { env.navigate(Route.Timeline) },
                showDivider = false,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

private data class CareToolTile(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tone: PillTone,
    val onClick: () -> Unit,
)

@Composable
private fun CareToolGridRow(left: CareToolTile, right: CareToolTile) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(left, right).forEach { tile ->
            BloomCard(modifier = Modifier.weight(1f), corner = 24, onClick = tile.onClick) {
                IconBadge(tile.icon, tone = tile.tone)
                Spacer(Modifier.height(10.dp))
                Text(tile.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Spacer(Modifier.height(2.dp))
                Text(
                    tile.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
    }
}

val ANC_PREP_ITEMS = listOf(
    "anc_mcp" to ("गर्भावस्था नोट्स साथ रखें" to "Keep your pregnancy notes with you"),
    "anc_reports" to ("पिछली रिपोर्टें" to "Previous reports"),
    "anc_meds" to ("दवाओं की सूची" to "List of your medicines"),
    "anc_money" to ("आने-जाने के लिए पैसे और वाहन" to "Money and transport for travel"),
    "anc_companion" to ("साथ चलने वाला व्यक्ति" to "Person to go with you")
)

@Composable
fun AncPlannerScreen(env: AppEnv) {
    val today = LocalDate.now()
    val due = env.profile.dueDate ?: today.plusWeeks(16)
    val schedule = PregnancyMath.ancSchedule(due)
    val next = PregnancyMath.nextAncContact(due, today)
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val doneMap = checklist.associate { it.itemId to it.done }
    val visits by env.dao.visits().collectAsState(initial = emptyList())
    var showWhat by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(
            env.primary("आपकी देखभाल की योजना", "Your care plan"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(12.dp))
        ClinicTokenCard(
            titleHindi = env.primary("अगली जाँच", "Next check-up"),
            titleEnglish = env.secondary("अगली जाँच", "Next appointment"),
            dateText = next?.let { env.fmtDate(it) }
                ?: env.primary("अपनी दाई या डॉक्टर से अगली तारीख़ पूछें", "Ask your midwife or doctor for the next date"),
            placeText = env.profile.facilityName.ifBlank {
                env.primary("क्लीनिक या अस्पताल", "Clinic or hospital")
            },
            bodyText = env.primary(
                "नोट्स या रिपोर्ट न मिले, तो भी जाँच के लिए जाएँ और अपनी दाई या डॉक्टर को बताएँ।",
                "Even if you cannot find your notes or reports, still go to the appointment and tell your midwife or doctor."
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(env.primary("याद दिलाएँ", "Remind me"), style = MaterialTheme.typography.titleMedium)
                Text(
                    if (env.profile.remindersEnabled) env.primary("चालू", "On")
                    else env.primary("बंद", "Off"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = env.profile.remindersEnabled,
                onCheckedChange = { on -> env.updateProfile { it.copy(remindersEnabled = on) } }
            )
        }
        Spacer(Modifier.height(8.dp))
        MaaPrimaryButton(
            textHindi = env.primary("जाँच में क्या होगा?", "What will happen?"),
            textEnglish = env.secondary("जाँच में क्या होगा?", "What will happen?"),
            onClick = { showWhat = true },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("पूछने के लिए सवाल", "Questions to ask"),
            icon = MaaIcons.Learn,
            onClick = { env.navigate(Route.Questions) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))
        Text(
            env.primary("जाने से पहले तैयार रखें", "Get ready before you go"),
            style = MaterialTheme.typography.titleLarge,
        )
        ANC_PREP_ITEMS.forEach { (id, labels) ->
            ChecklistRow(
                labelHindi = env.primary(labels.first, labels.second),
                labelEnglish = env.secondary(labels.first, labels.second),
                checked = doneMap[id] == true,
                onCheckedChange = { checked ->
                    env.scope.launch {
                        env.dao.upsertChecklist(ChecklistState(id, checked, System.currentTimeMillis()))
                    }
                },
                onListen = { env.speak(labels.first, labels.second) },
                doneWord = env.primary("हो गया", "Done"),
                pendingWord = env.primary("बाकी है", "Not yet"),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("जाँच का क्रम", "Appointment timeline"), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        VerticalCareThread(
            steps = schedule.mapIndexed { i, date ->
                val week = PregnancyMath.ANC_CONTACT_WEEKS[i]
                CareThreadStep(
                    labelHindi = env.primary("सप्ताह $week की जाँच", "Week $week appointment"),
                    labelEnglish = "",
                    state = when {
                        date.isBefore(today) -> KnotState.Done
                        date == next -> KnotState.Current
                        else -> KnotState.Upcoming
                    },
                    detail = env.fmtDateShort(date),
                )
            },
            modifier = Modifier.fillMaxWidth(),
            doneWord = env.primary("हो गई", "Done"),
            nextWord = env.primary("अगली", "Next"),
            upcomingWord = env.primary("आने वाली", "Upcoming"),
        )
        Spacer(Modifier.height(16.dp))
        Text(env.primary("पिछली जाँच का रिकॉर्ड", "Last check-up record"), style = MaterialTheme.typography.titleLarge)
        val last = visits.firstOrNull()
        if (last == null) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No record yet."), style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(
                listOfNotNull(
                    env.fmtDate(LocalDate.ofEpochDay(last.dateEpochDay)),
                    last.weightKg?.let { env.primary("वज़न $it किग्रा", "Weight $it kg") },
                    if (last.bpSystolic != null && last.bpDiastolic != null)
                        "BP ${last.bpSystolic}/${last.bpDiastolic}" else null,
                    last.babyHeartRateBpm?.let { env.primary("शिशु धड़कन $it bpm", "Baby HR $it bpm") },
                    last.haemoglobin?.let { env.primary("हीमोग्लोबिन $it", "Hb $it") },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Spacer(Modifier.height(12.dp))
        MaaPrimaryButton(
            textHindi = env.primary("जाँच का रिकॉर्ड जोड़ें", "Add check-up record"),
            textEnglish = env.secondary("जाँच का रिकॉर्ड जोड़ें", "Add check-up record"),
            onClick = { env.navigate(Route.VisitForm) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
    }

    if (showWhat) {
        AlertDialog(
            onDismissRequest = { showWhat = false },
            title = { Text(env.primary("जाँच में क्या होगा?", "What will happen at the check-up?")) },
            text = {
                Text(
                    env.primary(
                        "वहाँ वज़न, ब्लड प्रेशर, शिशु की धड़कन और ज़रूरी जाँच हो सकती है। हर बार सभी जाँच नहीं होतीं। अपनी दाई या डॉक्टर से पूछें कि आज कौन-सी जाँच हुई और क्यों।",
                        "Weight, blood pressure, baby's heartbeat, and routine tests may be done. Not every test happens at every visit. Ask your midwife or doctor what each check means.",
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { showWhat = false }) { Text(env.primary("ठीक है", "OK")) }
            },
        )
    }
}

@Composable
fun VisitFormScreen(env: AppEnv) {
    var place by rememberSaveable { mutableStateOf(env.profile.facilityName) }
    var weight by rememberSaveable { mutableStateOf("") }
    var bpSys by rememberSaveable { mutableStateOf("") }
    var bpDia by rememberSaveable { mutableStateOf("") }
    var babyHr by rememberSaveable { mutableStateOf("") }
    var hb by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    val visits by env.dao.visits().collectAsState(initial = emptyList())

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("जाँच का रिकॉर्ड", "Check-up record"), style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary("यह भरना ज़रूरी नहीं है। जो पता हो, वही भरें।", "Filling this in is optional. Fill only what you know."),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(16.dp))
        FormField(env, "जाँच की जगह", "Place of check-up", place) { place = it }
        FormField(env, "वज़न (किलोग्राम)", "Weight (kg)", weight, numeric = true) { weight = it }
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                FormField(env, "BP ऊपर वाला", "BP systolic", bpSys, numeric = true) { bpSys = it }
            }
            Spacer(Modifier.padding(6.dp))
            Column(Modifier.weight(1f)) {
                FormField(env, "BP नीचे वाला", "BP diastolic", bpDia, numeric = true) { bpDia = it }
            }
        }
        FormField(
            env,
            "शिशु की धड़कन (bpm, वैकल्पिक)",
            "Baby's heart rate (bpm, optional)",
            babyHr,
            numeric = true,
        ) { babyHr = it }
        FormField(env, "हीमोग्लोबिन (खून की जाँच)", "Haemoglobin", hb, numeric = true) { hb = it }
        FormField(env, "कोई और बात", "Anything else", notes) { notes = it }
        Spacer(Modifier.height(16.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सहेजें", "Save"),
            textEnglish = env.secondary("सहेजें", "Save"),
            onClick = {
                val parsedHr = babyHr.toIntOrNull()?.takeIf { it in 40..240 }
                env.scope.launch {
                    env.dao.insertVisit(
                        VisitRecord(
                            dateEpochDay = LocalDate.now().toEpochDay(),
                            place = place.trim(),
                            weightKg = weight.toDoubleOrNull(),
                            bpSystolic = bpSys.toIntOrNull(),
                            bpDiastolic = bpDia.toIntOrNull(),
                            haemoglobin = hb.toDoubleOrNull(),
                            notes = notes.trim(),
                            babyHeartRateBpm = parsedHr,
                        )
                    )
                    saved = true
                    weight = ""; bpSys = ""; bpDia = ""; babyHr = ""; hb = ""; notes = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (saved) {
            Text(
                env.primary("सहेज लिया गया ✓", "Saved ✓"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("पुराने रिकॉर्ड", "Past records"), style = MaterialTheme.typography.titleLarge)
        if (visits.isEmpty()) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No records yet."), style = MaterialTheme.typography.bodyLarge)
        }
        visits.forEach { v ->
            SectionRow(
                titleHindi = env.fmtDate(LocalDate.ofEpochDay(v.dateEpochDay)),
                subtitle = listOfNotNull(
                    v.place.takeIf { it.isNotBlank() },
                    v.weightKg?.let { "$it kg" },
                    if (v.bpSystolic != null) "BP ${v.bpSystolic}/${v.bpDiastolic ?: "—"}" else null,
                    v.babyHeartRateBpm?.let { env.primary("धड़कन $it bpm", "Baby HR $it bpm") },
                    v.haemoglobin?.let { "Hb $it" },
                    v.notes.takeIf { it.isNotBlank() },
                ).joinToString(" · "),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun FormField(
    env: AppEnv, hi: String, en: String, value: String,
    numeric: Boolean = false, onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(env.primary(hi, en)) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = if (numeric) androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
        ) else androidx.compose.foundation.text.KeyboardOptions.Default,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    )
}

val DEFAULT_QUESTIONS = listOf(
    "मेरी अगली जाँच कब है?" to "When is my next check-up?",
    "मुझे कौन-सी दवा, कब तक लेनी है?" to "Which medicine should I take, and until when?",
    "मेरी रिपोर्ट का मतलब क्या है?" to "What does my report mean?",
    "खतरे का लक्षण हो, तो मैं कहाँ जाऊँ और किसे फ़ोन करूँ?" to
        "If I have a danger sign, where should I go and whom should I call?",
    "प्रसव के लिए कहाँ जाना है और वाहन कैसे मिलेगा?" to
        "Where should I go for delivery, and how will I get transport?"
)

/**
 * Upgraded Questions for Doctor/Midwife:
 *  - My Questions tab: add custom questions, check off as asked, AND save the
 *    clinician's written answer right beneath each question.
 *  - Suggested tab: categorized questions across 8 clinical topics with 1-tap add.
 */
@Composable
fun QuestionsScreen(env: AppEnv) {
    val questions by env.dao.questions().collectAsState(initial = emptyList())
    val existingTemplateKeys = questions.mapNotNull { it.templateKey }.toSet()
    // Search deep link: land on Suggested, in the question's category.
    val preselectKey = remember { NavPreselect.questionKey.also { NavPreselect.questionKey = null } }
    var tab by rememberSaveable { mutableStateOf(if (preselectKey != null) "suggested" else "mine") }
    var selectedCat by rememberSaveable {
        mutableStateOf(
            questionCategories.firstOrNull { cat -> cat.questions.any { it.key == preselectKey } }?.key
                ?: questionCategories.first().key
        )
    }
    var newQuestion by rememberSaveable { mutableStateOf("") }
    var editingAnswerId by rememberSaveable { mutableStateOf(-1L) }
    var answerDraft by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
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
        Text(env.primary("पूछने के लिए सवाल", "Questions for your visit"), style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "जाँच से पहले अपने सवाल चुनें और डॉक्टर के जवाब यहीं सहेज लें।",
                "Pick questions before your visit and save your midwife or doctor's answers right below.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = tab == "mine",
                onClick = { tab = "mine" },
                label = { Text(env.primary("मेरे सवाल (${questions.size})", "My questions (${questions.size})")) },
                modifier = Modifier.weight(1f).height(52.dp),
            )
            FilterChip(
                selected = tab == "suggested",
                onClick = { tab = "suggested" },
                label = { Text(env.primary("सुझाए सवाल ($suggestedQuestionCount)", "Suggested ($suggestedQuestionCount)")) },
                modifier = Modifier.weight(1f).height(52.dp),
            )
        }
        Spacer(Modifier.height(14.dp))

        if (tab == "mine") {
            ListenButton(
                labelHindi = env.primary("मेरे सवाल सुनें", "Listen to my questions"),
                onClick = {
                    val list = if (questions.isNotEmpty()) questions.map { it.text }
                    else DEFAULT_QUESTIONS.map { env.primary(it.first, it.second) }
                    env.speak(list.joinToString("। "), list.joinToString(". "))
                },
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = newQuestion,
                onValueChange = { newQuestion = it },
                label = { Text(env.primary("अपना सवाल लिखें", "Write your own question")) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            MaaPrimaryButton(
                textHindi = env.primary("सवाल जोड़ें", "Add question"),
                enabled = newQuestion.isNotBlank(),
                onClick = {
                    val text = newQuestion.trim()
                    if (text.isNotEmpty()) {
                        env.scope.launch {
                            env.dao.insertQuestion(
                                Question(
                                    text = text,
                                    createdEpochMs = System.currentTimeMillis(),
                                    category = "custom",
                                )
                            )
                        }
                        newQuestion = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))

            if (questions.isEmpty()) {
                BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                    Text(
                        env.primary("अभी कोई सहेजा सवाल नहीं", "No saved questions yet"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        env.primary(
                            "ऊपर अपना सवाल लिखें या सुझाए सवालों से चुनें।",
                            "Write your own above, or pick from the suggested questions.",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                questions.forEach { q ->
                    BloomCard(corner = 24) {
                        ChecklistRow(
                            labelHindi = q.text,
                            checked = q.asked,
                            onCheckedChange = { asked ->
                                env.scope.launch { env.dao.updateQuestion(q.copy(asked = asked)) }
                            },
                            onListen = { env.speak(q.text, q.text) },
                            doneWord = env.primary("पूछ लिया", "Asked"),
                            pendingWord = env.primary("पूछना है", "To ask"),
                        )
                        if (q.answer.isNotBlank() && editingAnswerId != q.id) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                env.primary("जवाब: ", "Answer: ") + q.answer,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (editingAnswerId == q.id) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = answerDraft,
                                onValueChange = { answerDraft = it },
                                label = { Text(env.primary("डॉक्टर / दाई का जवाब लिखें", "Write clinician's answer")) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MaaPrimaryButton(
                                    textHindi = env.primary("जवाब सहेजें", "Save answer"),
                                    onClick = {
                                        env.scope.launch {
                                            env.dao.updateQuestion(q.copy(answer = answerDraft.trim(), asked = true))
                                        }
                                        editingAnswerId = -1L
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                BloomOutlinedButton(
                                    text = env.primary("रद्द करें", "Cancel"),
                                    onClick = { editingAnswerId = -1L },
                                )
                            }
                        } else {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(
                                    onClick = {
                                        editingAnswerId = q.id
                                        answerDraft = q.answer
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(
                                        if (q.answer.isBlank()) env.primary("जवाब लिखें", "Add answer")
                                        else env.primary("जवाब बदलें", "Edit answer"),
                                    )
                                }
                                TextButton(
                                    onClick = { env.scope.launch { env.dao.deleteQuestion(q) } },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(env.primary("हटाएँ", "Delete"))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        } else {
            // Suggested questions across 8 categories
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                questionCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCat == cat.key,
                        onClick = { selectedCat = cat.key },
                        label = { Text(env.primary(cat.titleHi, cat.titleEn)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            val cat = questionCategories.firstOrNull { it.key == selectedCat } ?: questionCategories.first()
            cat.questions.forEach { sq ->
                val alreadyAdded = sq.key in existingTemplateKeys
                BloomCard(corner = 24) {
                    Text(env.primary(sq.textHi, sq.textEn), style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        if (alreadyAdded) {
                            StatusPill(env.primary("सूची में जुड़ा ✓", "Added ✓"), tone = PillTone.Sage)
                        } else {
                            BloomOutlinedButton(
                                text = env.primary("+ मेरे सवालों में जोड़ें", "+ Add to my questions"),
                                onClick = {
                                    env.scope.launch {
                                        env.dao.insertQuestion(
                                            Question(
                                                text = env.primary(sq.textHi, sq.textEn),
                                                asked = false,
                                                createdEpochMs = System.currentTimeMillis(),
                                                category = cat.key,
                                                templateKey = sq.key,
                                            )
                                        )
                                    }
                                },
                            )
                        }
                        TextButton(
                            onClick = { env.speak(sq.textHi, sq.textEn) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) { Text(env.primary("सुनें", "Listen")) }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

private fun trimNum(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString()
    else value.toString()
