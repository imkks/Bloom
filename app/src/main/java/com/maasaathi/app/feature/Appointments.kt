package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.maasaathi.app.data.APPOINTMENT_REMINDER_OPTIONS
import com.maasaathi.app.data.AppointmentReminderWorker
import com.maasaathi.app.data.UserAppointment
import com.maasaathi.app.data.relativeDayLabel
import com.maasaathi.app.data.upcomingAppointments
import com.maasaathi.app.data.validateAppointment
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * User-created appointments (Lane B): her own clinic visits, scans and
 * classes with optional on-device reminders. This sits beside the ANC
 * planner (guidance schedule) — these are the dates she chose herself.
 * Reminders are approximate (WorkManager) and the copy says so.
 */

@Composable
fun AppointmentsScreen(env: AppEnv) {
    val today = LocalDate.now()
    val appointments by env.appointmentDao.appointments()
        .collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<UserAppointment?>(null) }
    var creating by remember { mutableStateOf(false) }

    val upcoming = upcomingAppointments(appointments, today)
    val pastOrDone = appointments.filter { it !in upcoming }
        .sortedByDescending { it.dateEpochDay }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        LaneBHeader(
            env, "मेरी मुलाक़ातें", "My appointments",
            "अपनी जाँच, स्कैन और क्लास की तारीख़ें — चाहें तो याद भी दिलाएँगे।",
            "Your own check-ups, scans and classes — with a reminder if you like."
        )

        MaaPrimaryButton(
            textHindi = env.primary("मुलाक़ात जोड़ें", "Add an appointment"),
            icon = MaaIcons.Calendar,
            onClick = { creating = true },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        if (appointments.isEmpty()) {
            EmptyState(
                titleHindi = env.primary("अभी कोई मुलाक़ात नहीं", "No appointments yet"),
                messageHindi = env.primary(
                    "अगली जाँच या स्कैन की तारीख़ यहाँ रखें, ताकि याद रहे।",
                    "Keep your next check-up or scan date here so it is easy to remember."
                ),
                actionHindi = env.primary("मुलाक़ात जोड़ें", "Add an appointment"),
                onAction = { creating = true }
            )
        } else {
            if (upcoming.isNotEmpty()) {
                Text(env.primary("आने वाली", "Coming up"),
                    style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                upcoming.forEach { appointment ->
                    AppointmentCard(env, appointment, today) { editing = appointment }
                    Spacer(Modifier.height(12.dp))
                }
            }
            if (pastOrDone.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(env.primary("पिछली और हो चुकी", "Past and done"),
                    style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                pastOrDone.forEach { appointment ->
                    AppointmentCard(env, appointment, today) { editing = appointment }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        OfflineLine(
            text = env.primary(
                "सिर्फ़ इस फ़ोन में सहेजा गया · इंटरनेट के बिना चलता है",
                "Saved on this phone · Works without internet"
            )
        )
        Spacer(Modifier.height(28.dp))
    }

    if (creating) {
        AppointmentEditor(
            env = env,
            initial = UserAppointment(
                title = "", dateEpochDay = today.toEpochDay(),
                timeMinutes = 10 * 60, reminderMinutesBefore = 60
            ),
            isNew = true,
            onDismiss = { creating = false }
        )
    }
    editing?.let { appointment ->
        AppointmentEditor(
            env = env, initial = appointment, isNew = false,
            onDismiss = { editing = null }
        )
    }
}

@Composable
internal fun AppointmentCard(
    env: AppEnv,
    appointment: UserAppointment,
    today: LocalDate,
    onClick: () -> Unit
) {
    val relative = relativeDayLabel(appointment.date, today, env.hindi)
    BloomCard(
        color = if (appointment.done) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
        corner = 24, onClick = onClick,
        modifier = Modifier.semantics {
            contentDescription = appointment.title + ", " + env.fmtDateShort(appointment.date)
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(appointment.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOf(
                        env.fmtDateShort(appointment.date),
                        relative,
                        fmtTimeMinutes(env, appointment.timeMinutes)
                    ).filter { it.isNotEmpty() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (appointment.place.isNotBlank()) {
                    Text(
                        appointment.place,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (appointment.notes.isNotBlank()) {
                    Text(appointment.notes, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                if (appointment.done) {
                    StatusPill(env.primary("हो गया", "Done"), tone = PillTone.Sage)
                } else if (appointment.reminderMinutesBefore != null) {
                    StatusPill(
                        env.primary("याद दिलाएँगे", "Reminder on"), tone = PillTone.Blush
                    )
                }
                Checkbox(
                    checked = appointment.done,
                    onCheckedChange = { done ->
                        val updated = appointment.copy(done = done)
                        env.scope.launch { env.appointmentDao.update(updated) }
                        AppointmentReminderWorker.schedule(
                            env.context, updated,
                            env.profile.remindersEnabled,
                            env.profile.discreetNotifications, env.hindi
                        )
                    },
                    modifier = Modifier.semantics {
                        contentDescription = env.primary(
                            "हो गया चिह्नित करें: ${appointment.title}",
                            "Mark done: ${appointment.title}"
                        )
                    }
                )
            }
        }
    }
}

internal fun reminderOptionLabel(env: AppEnv, minutes: Int?): String = when (minutes) {
    null -> env.primary("याद न दिलाएँ", "No reminder")
    0 -> env.primary("उसी समय के आसपास", "Around the time")
    60 -> env.primary("लगभग 1 घंटा पहले", "About 1 hour before")
    180 -> env.primary("लगभग 3 घंटे पहले", "About 3 hours before")
    1440 -> env.primary("लगभग 1 दिन पहले", "About 1 day before")
    else -> env.primary("लगभग $minutes मिनट पहले", "About $minutes minutes before")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppointmentEditor(
    env: AppEnv,
    initial: UserAppointment,
    isNew: Boolean,
    onDismiss: () -> Unit
) {
    var title by rememberSaveable(initial.id, isNew) { mutableStateOf(initial.title) }
    var place by rememberSaveable(initial.id, isNew) { mutableStateOf(initial.place) }
    var notes by rememberSaveable(initial.id, isNew) { mutableStateOf(initial.notes) }
    var dateEpochDay by rememberSaveable(initial.id, isNew) {
        mutableStateOf(initial.dateEpochDay)
    }
    var timeMinutes by rememberSaveable(initial.id, isNew) {
        mutableStateOf(initial.timeMinutes)
    }
    var reminder by rememberSaveable(initial.id, isNew) {
        mutableStateOf(initial.reminderMinutesBefore)
    }
    var error by remember { mutableStateOf("") }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp)) {
                Text(
                    if (isNew) env.primary("नई मुलाक़ात", "New appointment")
                    else env.primary("मुलाक़ात बदलें", "Edit appointment"),
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(env.primary("नाम", "Name")) },
                    placeholder = {
                        Text(env.primary("जैसे: क्लिनिक जाँच", "For example: clinic check-up"))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
                Spacer(Modifier.height(12.dp))
                DateTimeChooser(
                    env = env,
                    date = LocalDate.ofEpochDay(dateEpochDay),
                    timeMinutes = timeMinutes,
                    onDateClick = { showDate = true },
                    onTimeClick = { showTime = true },
                    onClearTime = { timeMinutes = null; reminder = null }
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = place,
                    onValueChange = { place = it },
                    label = { Text(env.primary("जगह (वैकल्पिक)", "Place (optional)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(env.primary("नोट (वैकल्पिक)", "Notes (optional)")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Text(env.primary("याद दिलाएँ?", "Remind me?"),
                    style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    APPOINTMENT_REMINDER_OPTIONS.forEach { option ->
                        FilterChip(
                            selected = reminder == option,
                            onClick = { reminder = option },
                            label = { Text(reminderOptionLabel(env, option)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    env.primary(
                        "याद फ़ोन से ही आएगी, चुने समय के आसपास। गोपनीय सूचना चालू हो तो बंद स्क्रीन पर विवरण नहीं दिखेगा।",
                        "The reminder comes from this phone, around the time you chose. With discreet notifications on, no details show on the lock screen."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(error, style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(20.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("सहेजें", "Save"),
                    icon = MaaIcons.Check,
                    onClick = {
                        val errors = validateAppointment(title, timeMinutes, reminder)
                        if (errors.isNotEmpty()) {
                            error = when (errors.first()) {
                                "title_required" -> env.primary(
                                    "मुलाक़ात का नाम लिखें।", "Give the appointment a name."
                                )
                                "reminder_needs_time" -> env.primary(
                                    "याद के लिए समय भी चुनें।",
                                    "Choose a time so the reminder knows when to come."
                                )
                                else -> env.primary(
                                    "कुछ ठीक नहीं है — फिर देखें।",
                                    "Something looks off — please check."
                                )
                            }
                        } else {
                            val appointment = initial.copy(
                                title = title.trim(),
                                dateEpochDay = dateEpochDay,
                                timeMinutes = timeMinutes,
                                place = place.trim(),
                                notes = notes.trim(),
                                reminderMinutesBefore = reminder,
                                createdEpochMs = if (isNew) System.currentTimeMillis()
                                    else initial.createdEpochMs
                            )
                            env.scope.launch {
                                val saved = if (isNew) {
                                    appointment.copy(
                                        id = env.appointmentDao.insert(appointment)
                                    )
                                } else {
                                    env.appointmentDao.update(appointment)
                                    appointment
                                }
                                AppointmentReminderWorker.schedule(
                                    env.context, saved,
                                    env.profile.remindersEnabled,
                                    env.profile.discreetNotifications, env.hindi
                                )
                            }
                            onDismiss()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    if (!isNew) {
                        TextButton(
                            onClick = { confirmDelete = true },
                            modifier = Modifier.heightIn(min = 56.dp)
                        ) {
                            Text(env.primary("मिटाएँ", "Delete"),
                                color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 56.dp)) {
                        Text(env.primary("रद्द करें", "Cancel"))
                    }
                }
            }
        }
    }

    if (showDate) {
        LaneBDatePicker(
            env = env, initial = LocalDate.ofEpochDay(dateEpochDay),
            onDismiss = { showDate = false },
            onPick = { dateEpochDay = it.toEpochDay(); showDate = false }
        )
    }
    if (showTime) {
        LaneBTimePicker(
            env = env, initialMinutes = timeMinutes,
            onDismiss = { showTime = false },
            onPick = { timeMinutes = it; showTime = false }
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            env = env,
            titleHi = "यह मुलाक़ात मिटाएँ?", titleEn = "Delete this appointment?",
            bodyHi = "मुलाक़ात और उसका याद-दिलाना दोनों हट जाएँगे।",
            bodyEn = "The appointment and its reminder will both be removed.",
            confirmHi = "हाँ, मिटाएँ", confirmEn = "Yes, delete",
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                AppointmentReminderWorker.cancel(env.context, initial.id)
                env.scope.launch { env.appointmentDao.delete(initial) }
                onDismiss()
            }
        )
    }
}
