package com.maasaathi.app.feature

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.CalendarContract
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.scanKindLabel
import com.maasaathi.app.data.TimelineItem
import com.maasaathi.app.data.TimelineKind
import com.maasaathi.app.data.buildNamedMilestonesForTimeline
import com.maasaathi.app.data.buildTimeline
import com.maasaathi.app.data.past
import com.maasaathi.app.data.upcoming
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.RowListenButton
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Calendar timeline: antenatal contacts, recorded visits, scans (fed in by
 * the coordinator), week milestones and the estimated due date in one list.
 *
 * Bloom itself stays fully offline. The only way anything leaves the app is
 * the user tapping "Add to phone calendar", which hands a single event to
 * the phone's own calendar app via an insert intent — Bloom needs no
 * calendar permission and never reads the calendar back.
 */

private enum class TimelineFilter { All, Appointments, Milestones }

@Composable
fun TimelineScreen(env: AppEnv) {
    val today = LocalDate.now()
    val visits by env.dao.visits().collectAsState(initial = emptyList())
    var filterName by rememberSaveable { mutableStateOf(TimelineFilter.All.name) }
    val filter = TimelineFilter.entries.firstOrNull { it.name == filterName }
        ?: TimelineFilter.All
    var calendarFailed by rememberSaveable { mutableStateOf(false) }

    val scans by env.ultrasoundDao.records().collectAsState(initial = emptyList())
    val userAppointments by env.appointmentDao.appointments().collectAsState(initial = emptyList())
    val scanItems = scans.flatMap { record ->
        val (labelHi, labelEn) = scanKindLabel(record.scanKind)
        listOfNotNull(
            TimelineItem(
                date = LocalDate.ofEpochDay(record.dateEpochDay),
                kind = TimelineKind.Scan,
                titleHi = "अल्ट्रासाउंड: $labelHi",
                titleEn = "Ultrasound: $labelEn",
                detailHi = record.place,
                detailEn = record.place,
                sourceId = "scan:${record.id}"
            ),
            record.nextDateEpochDay?.let { next ->
                TimelineItem(
                    date = LocalDate.ofEpochDay(next),
                    kind = TimelineKind.Scan,
                    titleHi = "अगला अल्ट्रासाउंड",
                    titleEn = "Next ultrasound",
                    detailHi = record.place,
                    detailEn = record.place,
                    sourceId = "scan-next:${record.id}"
                )
            }
        )
    }
    val appointmentItems = userAppointments.map { apt ->
        TimelineItem(
            date = apt.date,
            kind = TimelineKind.NextVisit,
            titleHi = apt.title,
            titleEn = apt.title,
            detailHi = listOf(apt.place, apt.notes).filter { it.isNotBlank() }.joinToString(" · "),
            detailEn = listOf(apt.place, apt.notes).filter { it.isNotBlank() }.joinToString(" · "),
            sourceId = "apt:${apt.id}",
        )
    }
    val namedMilestones = buildNamedMilestonesForTimeline(env.profile.dueDate)
    val items = buildTimeline(
        dueDate = env.profile.dueDate,
        visits = visits,
        extraItems = scanItems + appointmentItems + namedMilestones
    )
    val visible = items.filter { item ->
        when (filter) {
            TimelineFilter.All -> true
            TimelineFilter.Appointments -> item.kind in setOf(
                TimelineKind.AncContact, TimelineKind.Visit,
                TimelineKind.NextVisit, TimelineKind.Scan
            )
            TimelineFilter.Milestones -> item.kind in setOf(
                TimelineKind.WeekMilestone, TimelineKind.DueDate
            )
        }
    }
    val comingUp = upcoming(visible, today)
    val earlier = past(visible, today)
    val next = comingUp.firstOrNull()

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
            env.primary("आपकी समय-रेखा", "Your timeline"),
            style = MaterialTheme.typography.displaySmall
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "जाँच, स्कैन और गर्भावस्था के पड़ाव — एक ही जगह, तारीख़ के क्रम में।",
                "Check-ups, scans and pregnancy milestones — in one place, in date order."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        SectionRow(
            titleHindi = env.primary("मेरी डायरी", "My journal"),
            subtitle = env.primary(
                "नोट, मनोदशा और लक्षण — खोज और कैलेंडर के साथ।",
                "Notes, moods and symptoms — with search and a calendar."
            ),
            icon = MaaIcons.Learn, tone = PillTone.Sage,
            cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            onClick = { env.navigate(Route.Journal) }
        )
        Spacer(Modifier.height(4.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                TimelineFilter.All to env.primary("सभी", "All"),
                TimelineFilter.Appointments to env.primary("मुलाक़ातें", "Appointments"),
                TimelineFilter.Milestones to env.primary("पड़ाव", "Milestones")
            ).forEach { (option, label) ->
                FilterChip(
                    selected = filter == option,
                    onClick = { filterName = option.name },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f).height(56.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        if (env.profile.dueDate == null) {
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    env.primary(
                        "अभी आपकी संभावित प्रसव तारीख़ दर्ज नहीं है",
                        "Your estimated due date is not saved yet"
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary(
                        "तारीख़ दर्ज होते ही जाँच का क्रम और सप्ताह के पड़ाव यहाँ अपने आप दिखेंगे। तब तक आपकी दर्ज मुलाक़ातें नीचे दिख रही हैं।",
                        "Once the date is saved, your check-up schedule and week milestones will appear here automatically. Until then, your recorded visits are shown below."
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("तारीख़ दर्ज करें", "Add your date"),
                    icon = MaaIcons.Calendar,
                    onClick = { env.navigate(Route.Settings) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        if (visible.isEmpty()) {
            Text(
                env.primary(
                    "यहाँ अभी कुछ नहीं है। जाँच का रिकॉर्ड जोड़ने या तारीख़ दर्ज करने पर आपकी समय-रेखा यहाँ बनेगी।",
                    "Nothing here yet. Your timeline will appear once you add a check-up record or save your date."
                ),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        if (comingUp.isNotEmpty()) {
            Text(
                env.primary("आने वाला समय", "Coming up"),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(12.dp))
            comingUp.forEach { item ->
                TimelineItemCard(
                    env = env,
                    item = item,
                    today = today,
                    highlighted = item == next,
                    showCalendarButton = true,
                    onCalendarFailed = { calendarFailed = true }
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        if (earlier.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                env.primary("पहले का समय", "Earlier"),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(12.dp))
            earlier.forEach { item ->
                TimelineItemCard(
                    env = env,
                    item = item,
                    today = today,
                    highlighted = false,
                    showCalendarButton = false,
                    onCalendarFailed = { calendarFailed = true }
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        if (calendarFailed) {
            Text(
                env.primary(
                    "इस फ़ोन में कैलेंडर ऐप नहीं मिला, इसलिए तारीख़ जोड़ी नहीं जा सकी। आप तारीख़ नोट करके रख सकती हैं — Bloom में यह सुरक्षित है।",
                    "No calendar app was found on this phone, so the date could not be added. You can note the date down — it stays safe in Bloom."
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "ये तारीख़ें केवल मार्गदर्शन हैं। आपकी स्वास्थ्य कार्यकर्ता, दाई या डॉक्टर की दी तारीख़ ही मानें।",
                "These dates are guidance only. Always follow the date your health worker, midwife or doctor gives you."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        OfflineLine(
            text = env.primary(
                "Bloom ऑफ़लाइन रहता है · कैलेंडर में तभी जाता है जब आप बटन दबाएँ",
                "Bloom stays offline · Goes to your calendar only when you tap the button"
            )
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun TimelineItemCard(
    env: AppEnv,
    item: TimelineItem,
    today: LocalDate,
    highlighted: Boolean,
    showCalendarButton: Boolean,
    onCalendarFailed: () -> Unit
) {
    val title = env.primary(item.titleHi, item.titleEn)
    val detail = env.primary(item.detailHi, item.detailEn)
    BloomCard(
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        corner = if (highlighted) 28 else 24
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(kindIcon(item.kind), tone = kindTone(item.kind))
            Spacer(Modifier.padding(horizontal = 7.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(kindLabel(env, item.kind), tone = kindTone(item.kind))
                    if (highlighted) {
                        Spacer(Modifier.padding(horizontal = 4.dp))
                        StatusPill(env.primary("अगला", "Next"), tone = PillTone.Apricot)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            RowListenButton(
                onClick = {
                    env.speak(
                        item.titleHi + "। " + env.fmtDate(item.date) + "। " + item.detailHi,
                        item.titleEn + ". " + env.fmtDate(item.date) + ". " + item.detailEn
                    )
                },
                contentDescription = env.primary("सुनें: $title", "Listen: $title")
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            env.fmtDateShort(item.date) + " · " + relativeLabel(env, item.date, today),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (detail.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(detail, style = MaterialTheme.typography.bodyLarge)
        }
        if (showCalendarButton) {
            Spacer(Modifier.height(14.dp))
            BloomOutlinedButton(
                text = env.primary("फ़ोन कैलेंडर में जोड़ें", "Add to phone calendar"),
                icon = MaaIcons.Calendar,
                onClick = {
                    if (!addToPhoneCalendar(env, item)) onCalendarFailed()
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            )
        }
    }
}

private fun kindLabel(env: AppEnv, kind: TimelineKind): String = when (kind) {
    TimelineKind.AncContact -> env.primary("जाँच", "Check-up")
    TimelineKind.Visit -> env.primary("दर्ज मुलाक़ात", "Visit recorded")
    TimelineKind.NextVisit -> env.primary("अगली मुलाक़ात", "Next visit")
    TimelineKind.Scan -> env.primary("स्कैन", "Scan")
    TimelineKind.WeekMilestone -> env.primary("पड़ाव", "Milestone")
    TimelineKind.DueDate -> env.primary("प्रसव तारीख़", "Due date")
}

private fun kindIcon(kind: TimelineKind): ImageVector = when (kind) {
    TimelineKind.AncContact, TimelineKind.NextVisit -> MaaIcons.Calendar
    TimelineKind.Visit, TimelineKind.DueDate -> MaaIcons.Care
    TimelineKind.Scan, TimelineKind.WeekMilestone -> MaaIcons.Leaf
}

private fun kindTone(kind: TimelineKind): PillTone = when (kind) {
    TimelineKind.AncContact -> PillTone.Apricot
    TimelineKind.Visit -> PillTone.Sage
    TimelineKind.NextVisit -> PillTone.Blush
    TimelineKind.Scan -> PillTone.Sage
    TimelineKind.WeekMilestone -> PillTone.Neutral
    TimelineKind.DueDate -> PillTone.Blush
}

private fun relativeLabel(env: AppEnv, date: LocalDate, today: LocalDate): String {
    val days = ChronoUnit.DAYS.between(today, date)
    return when {
        days == 0L -> env.primary("आज", "Today")
        days == 1L -> env.primary("कल", "Tomorrow")
        days > 1L -> env.primary("$days दिन बाद", "In $days days")
        days == -1L -> env.primary("कल था", "Yesterday")
        else -> env.primary("${-days} दिन पहले", "${-days} days ago")
    }
}

/**
 * Hand one event to the phone's calendar app. Default time 10:00 local for
 * one hour; the user can adjust it in their calendar before saving.
 * Returns false if no calendar app can take the intent.
 */
private fun addToPhoneCalendar(env: AppEnv, item: TimelineItem): Boolean {
    val beginMs = item.date.atTime(10, 0)
        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val endMs = beginMs + 60 * 60 * 1000L
    val description = listOf(
        env.primary(item.detailHi, item.detailEn),
        env.profile.facilityName.trim()
    ).filter { it.isNotBlank() }.joinToString("\n")
    val intent = Intent(Intent.ACTION_INSERT)
        .setData(CalendarContract.Events.CONTENT_URI)
        .putExtra(CalendarContract.Events.TITLE, env.primary(item.titleHi, item.titleEn))
        .putExtra(CalendarContract.Events.DESCRIPTION, description)
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginMs)
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMs)
        .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, false)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (env.profile.facilityName.isNotBlank() &&
        item.kind in setOf(
            TimelineKind.AncContact, TimelineKind.NextVisit, TimelineKind.Scan
        )
    ) {
        intent.putExtra(CalendarContract.Events.EVENT_LOCATION, env.profile.facilityName.trim())
    }
    return try {
        env.context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: Exception) {
        false
    }
}
