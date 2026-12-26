package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.isOverdue
import com.maasaathi.app.data.upcomingAppointments
import com.maasaathi.app.data.Question
import com.maasaathi.app.data.VisitRecord
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomRingMini
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.CareThreadStep
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.ClinicTokenCard
import com.maasaathi.app.ui.components.KnotState
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.VerticalCareThread
import kotlinx.coroutines.launch
import java.time.LocalDate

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
    val myAppointments by env.appointmentDao.appointments()
        .collectAsState(initial = emptyList())
    val upcomingMine = upcomingAppointments(myAppointments, today)
    MaaScaffold(
        selected = MaaDestination.Care,
        onDestinationSelected = { dest ->
            env.navigate(when (dest) {
                MaaDestination.Today -> Route.Today
                MaaDestination.Learn -> Route.Learn
                MaaDestination.Care -> Route.Care
                MaaDestination.Prepare -> Route.Prepare
            })
        },
        onGetHelp = { env.navigate(Route.Danger) },
        hindi = env.hindi,
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            BloomWordmark()
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Text(
                    env.primary("आपकी देखभाल,\nनरमी से", "Your care,\nheld gently"),
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.weight(1f),
                )
                BloomCard(
                    modifier = Modifier.width(128.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BloomRingMini(
                            currentWeek = displayWeek,
                            contentDescription = env.primary(
                                "सप्ताह $displayWeek, कुल 40", "Week $displayWeek of 40",
                            ),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            env.primary("सप्ताह $displayWeek / 40", "Week $displayWeek of 40"),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            // The care thread is Care's signature: where she has been,
            // where she is, what comes next — real schedule, in words.
            BloomCard(
                color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 32,
            ) {
                Text(
                    env.primary("आपकी देखभाल का धागा", "Your care thread"),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    env.primary(
                        "हर जाँच इस धागे में एक गाँठ है।",
                        "Each appointment is a knot on this thread.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                val schedule = PregnancyMath.ancSchedule(due)
                val nextIndex = schedule.indexOfFirst { it == nextAnc }
                    .takeIf { it >= 0 } ?: schedule.lastIndex
                val window = (nextIndex - 1..nextIndex + 2)
                    .filter { it in schedule.indices }
                VerticalCareThread(
                    steps = window.map { i ->
                        val date = schedule[i]
                        val week = PregnancyMath.ANC_CONTACT_WEEKS[i]
                        CareThreadStep(
                            labelHindi = env.primary(
                                "सप्ताह $week की जाँच", "Week $week appointment",
                            ),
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
            }
            Spacer(Modifier.height(16.dp))
            // Next appointment card.
            BloomCard(corner = 28) {
                com.maasaathi.app.ui.components.StatusPill(
                    env.primary("अगली जाँच", "Next appointment"), tone = PillTone.Apricot,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    env.primary("दाई या डॉक्टर से मुलाक़ात", "Midwife or doctor appointment"),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    listOfNotNull(
                        nextAnc?.let { env.fmtDate(it) }
                            ?: env.primary("तारीख़ पूछें", "Ask for the date"),
                        env.profile.facilityName.ifBlank {
                            env.primary("क्लीनिक या अस्पताल", "Clinic or hospital")
                        },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("जाँच की योजना देखें", "See your care plan"),
                    icon = MaaIcons.Calendar,
                    onClick = { env.navigate(Route.AncPlanner) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                MaaSecondaryButton(
                    textHindi = env.primary("पूछने के लिए सवाल", "Questions to ask"),
                    icon = MaaIcons.Learn,
                    onClick = { env.navigate(Route.Questions) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(20.dp))
            SectionHeader(env.primary("हल्की ट्रैकिंग", "Gentle tracking"))
            SectionRow(
                titleHindi = env.primary("शिशु की हलचल", "Baby movements"),
                subtitle = lastMovement?.let {
                    env.primary(
                        "आख़िरी बार ${it.count} हलचल · ${env.fmtDateShort(java.time.LocalDate.ofEpochDay(it.startEpochMs / 86_400_000))}",
                        "Last session ${it.count} movements · ${env.fmtDateShort(java.time.LocalDate.ofEpochDay(it.startEpochMs / 86_400_000))}",
                    )
                } ?: env.primary("हलचल गिनें और पैटर्न देखें", "Log movements and patterns"),
                icon = MaaIcons.Kick, tone = PillTone.Blush,
                onClick = { env.navigate(Route.Trackers) },
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
            ) {
                BloomCard(
                    modifier = Modifier.weight(1f), corner = 24,
                    onClick = { env.navigate(Route.Contractions) },
                ) {
                    IconBadge(MaaIcons.Contraction, tone = PillTone.Neutral)
                    Spacer(Modifier.height(12.dp))
                    Text(env.primary("प्रसव दर्द", "Contractions"),
                        style = MaterialTheme.typography.titleMedium)
                    Text(
                        lastContraction?.let {
                            env.primary(
                                "आख़िरी ${env.fmtDateShort(java.time.LocalDate.ofEpochDay(it.startEpochMs / 86_400_000))}",
                                "Last ${env.fmtDateShort(java.time.LocalDate.ofEpochDay(it.startEpochMs / 86_400_000))}",
                            )
                        } ?: env.primary("समय नोट करें", "Timer"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                BloomCard(
                    modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24,
                    onClick = { env.navigate(Route.HealthLogs) },
                ) {
                    IconBadge(MaaIcons.Weight, tone = PillTone.Neutral)
                    Spacer(Modifier.height(12.dp))
                    Text(env.primary("वज़न और BP", "Weight & BP"),
                        style = MaterialTheme.typography.titleMedium)
                    Text(
                        listOfNotNull(
                            lastWeight?.let {
                                env.primary("वज़न ${trimNum(it.value1)} किग्रा",
                                    "Weight ${trimNum(it.value1)} kg")
                            },
                            lastBp?.let { "BP ${it.value1.toInt()}/${it.value2?.toInt() ?: "—"}" },
                        ).joinToString(" · ").ifBlank {
                            env.primary("नंबर लिखें", "Add entry")
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            SectionRow(
                titleHindi = env.primary("जाँच का रिकॉर्ड जोड़ें", "Add a check-up record"),
                subtitle = env.primary("यह भरना ज़रूरी नहीं है।", "Filling this in is optional."),
                icon = MaaIcons.Journal, tone = PillTone.Neutral,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                onClick = { env.navigate(Route.VisitForm) },
            )
            Spacer(Modifier.height(12.dp))
            SectionRow(
                titleHindi = env.primary("अल्ट्रासाउंड", "Ultrasound scans"),
                subtitle = env.primary(
                    "कौन-सा स्कैन कब होता है, और अपने स्कैन का रिकॉर्ड रखें।",
                    "Which scan happens when, and keep a record of your scans.",
                ),
                icon = MaaIcons.Ultrasound, tone = PillTone.Blush,
                onClick = { env.navigate(Route.Ultrasound) },
            )
            Spacer(Modifier.height(12.dp))
            SectionRow(
                titleHindi = env.primary("आपकी समय-रेखा", "Your timeline"),
                subtitle = env.primary(
                    "जाँच, स्कैन और पड़ाव एक जगह; चाहें तो फ़ोन कैलेंडर में जोड़ें।",
                    "Check-ups, scans and milestones in one place; add to your phone calendar if you like.",
                ),
                icon = MaaIcons.Calendar, tone = PillTone.Apricot,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                onClick = { env.navigate(Route.Timeline) },
            )
            if (isOverdue(env.profile, today)) {
                Spacer(Modifier.height(16.dp))
                OverdueCard(env)
            }
            Spacer(Modifier.height(24.dp))
            Text(env.primary("मेरी मुलाक़ातें", "My appointments"),
                style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            if (upcomingMine.isEmpty()) {
                SectionRow(
                    titleHindi = env.primary("अपनी मुलाक़ात जोड़ें", "Add your own appointment"),
                    subtitle = env.primary(
                        "जाँच, स्कैन या क्लास — चाहें तो याद भी दिलाएँगे।",
                        "A check-up, scan or class — with a reminder if you like.",
                    ),
                    icon = MaaIcons.Calendar, tone = PillTone.Apricot,
                    cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    onClick = { env.navigate(Route.Appointments) },
                )
            } else {
                upcomingMine.take(3).forEach { appointment ->
                    AppointmentCard(env, appointment, today) {
                        env.navigate(Route.Appointments)
                    }
                    Spacer(Modifier.height(12.dp))
                }
                SectionRow(
                    titleHindi = env.primary("सभी मुलाक़ातें देखें", "See all appointments"),
                    subtitle = env.primary(
                        "जोड़ें, बदलें या याद का समय चुनें।",
                        "Add, edit, or choose a reminder time.",
                    ),
                    icon = MaaIcons.Calendar, tone = PillTone.Apricot,
                    cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    onClick = { env.navigate(Route.Appointments) },
                )
            }
            Spacer(Modifier.height(12.dp))
            SectionRow(
                titleHindi = env.primary("मेरी डायरी", "My journal"),
                subtitle = env.primary(
                    "नोट, मनोदशा और लक्षण — सिर्फ़ इस फ़ोन में।",
                    "Notes, moods and symptoms — only on this phone.",
                ),
                icon = MaaIcons.Learn, tone = PillTone.Sage,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                onClick = { env.navigate(Route.Journal) },
            )
            Spacer(Modifier.height(12.dp))
            SectionRow(
                titleHindi = env.primary("बढ़ता पेट, हर सप्ताह", "Your bump, week by week"),
                subtitle = env.primary(
                    "हर सप्ताह एक फ़ोटो, आपकी अपनी गैलरी में।",
                    "One photo each week, in your own gallery.",
                ),
                icon = MaaIcons.Care, tone = PillTone.Blush,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                onClick = { env.navigate(Route.Bump) },
            )
            Spacer(Modifier.height(16.dp))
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
        Text(env.primary("आपकी देखभाल की योजना", "Your care plan"),
            style = MaterialTheme.typography.displaySmall)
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
                Text(env.primary("याद दिलाएँ", "Remind me"),
                    style = MaterialTheme.typography.titleMedium)
                Text(
                    if (env.profile.remindersEnabled) env.primary("चालू", "On")
                    else env.primary("बंद", "Off"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = env.profile.remindersEnabled,
                onCheckedChange = { on -> env.updateProfile { it.copy(remindersEnabled = on) } }
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            MaaPrimaryButton(
                textHindi = env.primary("जाँच में क्या होगा?", "What will happen?"),
                textEnglish = env.secondary("जाँच में क्या होगा?", "What will happen?"),
                onClick = { showWhat = true },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("पूछने के लिए सवाल", "Questions to ask"),
            icon = MaaIcons.Learn,
            onClick = { env.navigate(Route.Questions) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Text(env.primary("जाने से पहले तैयार रखें", "Get ready before you go"),
            style = MaterialTheme.typography.titleLarge)
        ANC_PREP_ITEMS.forEach { (id, labels) ->
            ChecklistRow(
                labelHindi = env.primary(labels.first, labels.second),
                labelEnglish = env.secondary(labels.first, labels.second),
                checked = doneMap[id] == true,
                onCheckedChange = { checked ->
                    env.scope.launch {
                        env.dao.upsertChecklist(
                            ChecklistState(id, checked, System.currentTimeMillis())
                        )
                    }
                },
                onListen = { env.speak(labels.first, labels.second) },
                doneWord = env.primary("हो गया", "Done"),
                pendingWord = env.primary("बाकी है", "Not yet")
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("जाँच का क्रम", "Appointment timeline"),
            style = MaterialTheme.typography.titleLarge)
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
                    detail = env.fmtDateShort(date)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            doneWord = env.primary("हो गई", "Done"),
            nextWord = env.primary("अगली", "Next"),
            upcomingWord = env.primary("आने वाली", "Upcoming")
        )
        Spacer(Modifier.height(16.dp))
        SectionRow(
            titleHindi = env.primary("स्थानीय क्लीनिक का दिन", "Local clinic day"),
            subtitle = env.profile.localHealthDay.ifBlank {
                env.primary(
                    "क्लीनिक के दिन इलाके के हिसाब से बदल सकते हैं। अपनी दाई या डॉक्टर से तारीख़ पक्की कर लें।",
                    "Clinic days vary by area. Confirm the date with your midwife or doctor."
                )
            },
            onClick = { env.navigate(Route.Settings) }
        )
        Spacer(Modifier.height(16.dp))
        Text(env.primary("पिछली जाँच का रिकॉर्ड", "Last check-up record"),
            style = MaterialTheme.typography.titleLarge)
        val last = visits.firstOrNull()
        if (last == null) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No record yet."),
                style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(
                listOfNotNull(
                    env.fmtDate(LocalDate.ofEpochDay(last.dateEpochDay)),
                    last.weightKg?.let { env.primary("वज़न $it किलोग्राम", "Weight $it kg") },
                    if (last.bpSystolic != null && last.bpDiastolic != null)
                        "BP ${last.bpSystolic}/${last.bpDiastolic}" else null,
                    last.haemoglobin?.let { env.primary("हीमोग्लोबिन $it", "Haemoglobin $it") }
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                env.primary(
                    "यह रिकॉर्ड सिर्फ़ जानकारी के लिए है। रिपोर्ट का मतलब अपनी दाई या डॉक्टर से पूछें।",
                    "This record is for information only. Ask your midwife or doctor what the report means."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))
        MaaPrimaryButton(
            textHindi = env.primary("जाँच का रिकॉर्ड जोड़ें", "Add check-up record"),
            textEnglish = env.secondary("जाँच का रिकॉर्ड जोड़ें", "Add check-up record"),
            onClick = { env.navigate(Route.VisitForm) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }

    if (showWhat) {
        AlertDialog(
            onDismissRequest = { showWhat = false },
            title = { Text(env.primary("जाँच में क्या होगा?", "What will happen at the check-up?")) },
            text = {
                Text(env.primary(
                    "वहाँ वज़न, ब्लड प्रेशर और ज़रूरी जाँच हो सकती है। हर बार सभी जाँच नहीं होतीं। अपनी दाई या डॉक्टर से पूछें कि आज कौन-सी जाँच हुई और क्यों। दवा मिले, तो पूछें कि वह कब तक और कैसे लेनी है।",
                    "Weight, blood pressure and necessary tests may be done there. Not every test is done every time. Ask your midwife or doctor which test was done today and why. If you receive medicine, ask how and until when to take it."
                ))
            },
            confirmButton = {
                TextButton(onClick = { showWhat = false }) {
                    Text(env.primary("ठीक है", "OK"))
                }
            }
        )
    }
}

@Composable
fun VisitFormScreen(env: AppEnv) {
    var place by rememberSaveable { mutableStateOf(env.profile.facilityName) }
    var weight by rememberSaveable { mutableStateOf("") }
    var bpSys by rememberSaveable { mutableStateOf("") }
    var bpDia by rememberSaveable { mutableStateOf("") }
    var hb by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    val visits by env.dao.visits().collectAsState(initial = emptyList())

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("जाँच का रिकॉर्ड", "Check-up record"),
            style = MaterialTheme.typography.displaySmall)
        Text(env.primary("यह भरना ज़रूरी नहीं है। जो पता हो, वही भरें।",
            "Filling this in is optional. Fill only what you know."),
            style = MaterialTheme.typography.bodyLarge)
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
        FormField(env, "हीमोग्लोबिन (खून की जाँच)", "Haemoglobin", hb, numeric = true) { hb = it }
        FormField(env, "कोई और बात", "Anything else", notes) { notes = it }
        Spacer(Modifier.height(16.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सहेजें", "Save"),
            textEnglish = env.secondary("सहेजें", "Save"),
            onClick = {
                env.scope.launch {
                    env.dao.insertVisit(
                        VisitRecord(
                            dateEpochDay = LocalDate.now().toEpochDay(),
                            place = place.trim(),
                            weightKg = weight.toDoubleOrNull(),
                            bpSystolic = bpSys.toIntOrNull(),
                            bpDiastolic = bpDia.toIntOrNull(),
                            haemoglobin = hb.toDoubleOrNull(),
                            notes = notes.trim()
                        )
                    )
                    saved = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (saved) {
            Text(env.primary("सहेज लिया गया ✓", "Saved ✓"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("पुराने रिकॉर्ड", "Past records"),
            style = MaterialTheme.typography.titleLarge)
        if (visits.isEmpty()) {
            Text(env.primary("अभी कोई रिकॉर्ड नहीं है।", "No records yet."),
                style = MaterialTheme.typography.bodyLarge)
        }
        visits.forEach { v ->
            SectionRow(
                titleHindi = env.fmtDate(LocalDate.ofEpochDay(v.dateEpochDay)),
                subtitle = listOfNotNull(
                    v.place.takeIf { it.isNotBlank() },
                    v.weightKg?.let { "$it kg" },
                    if (v.bpSystolic != null) "BP ${v.bpSystolic}/${v.bpDiastolic ?: "—"}" else null,
                    v.haemoglobin?.let { "Hb $it" },
                    v.notes.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun FormField(
    env: AppEnv, hi: String, en: String, value: String,
    numeric: Boolean = false, onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(env.primary(hi, en)) },
        singleLine = true,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        keyboardOptions = if (numeric) androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
        ) else androidx.compose.foundation.text.KeyboardOptions.Default,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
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

@Composable
fun QuestionsScreen(env: AppEnv) {
    val questions by env.dao.questions().collectAsState(initial = emptyList())
    var newQuestion by rememberSaveable { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("पूछने के लिए सवाल", "Questions to ask"),
            style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(12.dp))
        ListenButton(labelHindi = env.primary("सुनें", "Listen"), onClick = {
            val all = (DEFAULT_QUESTIONS.map { it.first } + questions.map { it.text })
                .joinToString(" ")
            val allEn = (DEFAULT_QUESTIONS.map { it.second } + questions.map { it.text })
                .joinToString(" ")
            env.speak(all, allEn)
        })
        Spacer(Modifier.height(16.dp))
        DEFAULT_QUESTIONS.forEach { (hi, en) ->
            SectionRow(
                titleHindi = env.primary(hi, en),
                onClick = { env.speak(hi, en) }
            )
        }
        questions.forEach { q ->
            ChecklistRow(
                labelHindi = q.text,
                checked = q.asked,
                onCheckedChange = { asked ->
                    env.scope.launch { env.dao.updateQuestion(q.copy(asked = asked)) }
                },
                onListen = { env.speak(q.text, q.text) }
            )
        }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = newQuestion, onValueChange = { newQuestion = it },
            label = { Text(env.primary("अपना सवाल जोड़ें", "Add your question")) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सवाल जोड़ें", "Add question"),
            textEnglish = env.secondary("सवाल जोड़ें", "Add question"),
            onClick = {
                if (newQuestion.isNotBlank()) {
                    env.scope.launch {
                        env.dao.insertQuestion(
                            Question(text = newQuestion.trim(),
                                createdEpochMs = System.currentTimeMillis())
                        )
                        newQuestion = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}

/** 62.0 -> "62", 62.5 -> "62.5" for tracker tile values. */
private fun trimNum(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString()
    else value.toString()
