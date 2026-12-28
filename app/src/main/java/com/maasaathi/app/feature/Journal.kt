package com.maasaathi.app.feature

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.maasaathi.app.data.CalendarMarker
import com.maasaathi.app.data.JournalEntry
import com.maasaathi.app.data.JournalSubtype
import com.maasaathi.app.data.JournalType
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.calendarMarkers
import com.maasaathi.app.data.filterJournalEntries
import com.maasaathi.app.data.journalSubtypeLabel
import com.maasaathi.app.data.journalTypeLabel
import com.maasaathi.app.data.monthGrid
import com.maasaathi.app.data.relativeDayLabel
import com.maasaathi.app.data.searchJournalNotes
import com.maasaathi.app.data.subtypesForType
import com.maasaathi.app.data.toggleJournalFilter
import com.maasaathi.app.data.validateJournalEntry
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields

/**
 * Journal + mood/symptom diary (Lane B, map §4.5): note / symptom /
 * mood / appointment entries, an editor with validation, note search
 * with highlighting, multi-select filters (Apply/Clear), and a month
 * calendar with markers for entries, LMP, due date and birth.
 * Everything stays on this phone.
 */

private enum class JournalView { Timeline, Calendar }

@Composable
fun JournalScreen(env: AppEnv) {
    val today = LocalDate.now()
    val entries by env.journalDao.entries().collectAsState(initial = emptyList())

    var viewName by rememberSaveable { mutableStateOf(JournalView.Timeline.name) }
    val view = JournalView.entries.firstOrNull { it.name == viewName } ?: JournalView.Timeline
    var query by rememberSaveable { mutableStateOf("") }
    var appliedFilters by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<JournalEntry?>(null) }
    var creating by remember { mutableStateOf<JournalEntry?>(null) }

    val searching = query.isNotBlank()
    val searchResults = remember(entries, query, env.hindi) {
        if (!searching) emptyList() else searchJournalNotes(
            entries, query,
            formattedDate = { fmtMonthDay(env, it.date) },
            relativeLabel = { relativeDayLabel(it.date, today, env.hindi) }
        )
    }
    val visible = remember(entries, appliedFilters) {
        filterJournalEntries(entries, appliedFilters)
    }
    val hasNoteToday = entries.any {
        it.type == JournalType.NOTE && it.dateEpochDay == today.toEpochDay()
    }
    val hasMoodToday = entries.any {
        it.type == JournalType.MOOD && it.dateEpochDay == today.toEpochDay()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        LaneBHeader(
            env, "मेरी डायरी", "My journal",
            "नोट · मनोदशा · लक्षण — आपके शब्दों में",
            "Notes · moods · symptoms — your words"
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(env.primary("खोजें", "Search")) },
            placeholder = {
                Text(env.primary("शब्द या तारीख़ लिखें…", "Type a word or a date…"))
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        )
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = view == JournalView.Timeline,
                onClick = { viewName = JournalView.Timeline.name },
                label = { Text(env.primary("समय-रेखा", "Timeline")) },
                modifier = Modifier.weight(1f).height(56.dp)
            )
            FilterChip(
                selected = view == JournalView.Calendar,
                onClick = { viewName = JournalView.Calendar.name },
                label = { Text(env.primary("कैलेंडर", "Calendar")) },
                modifier = Modifier.weight(1f).height(56.dp)
            )
            BloomOutlinedButton(
                text = env.primary("फ़िल्टर", "Filters") +
                    if (appliedFilters.isNotEmpty()) " (${appliedFilters.size})" else "",
                onClick = { showFilters = true },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))

        if (appliedFilters.isNotEmpty() && !searching) {
            BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 20) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        env.primary(
                            "फ़िल्टर चालू · ${visible.size} प्रविष्टियाँ",
                            "Filters on · ${visible.size} entries"
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { appliedFilters = emptySet() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(env.primary("साफ़ करें", "Clear")) }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        MaaPrimaryButton(
            textHindi = env.primary("नई प्रविष्टि जोड़ें", "Add an entry"),
            icon = MaaIcons.Check,
            onClick = {
                creating = JournalEntry(
                    dateEpochDay = today.toEpochDay(),
                    type = JournalType.NOTE
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        when {
            searching -> {
                Text(
                    env.primary(
                        "“$query” के लिए ${searchResults.size} नोट मिले",
                        "${searchResults.size} notes match “$query”"
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(12.dp))
                if (searchResults.isEmpty()) {
                    EmptyState(
                        titleHindi = env.primary("कोई नोट नहीं मिला", "No notes found"),
                        messageHindi = env.primary(
                            "दूसरा शब्द आज़माएँ। खोज सिर्फ़ नोट में होती है।",
                            "Try another word. Search looks in notes only."
                        )
                    )
                } else {
                    searchResults.forEach { entry ->
                        JournalEntryCard(env, entry, query, today) { editing = entry }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
            view == JournalView.Calendar -> {
                JournalCalendar(env, visible, today) { entry -> editing = entry }
                Spacer(Modifier.height(12.dp))
                BloomOutlinedButton(
                    text = env.primary("इस दिन के लिए प्रविष्टि जोड़ें", "Add an entry"),
                    onClick = {
                        creating = JournalEntry(
                            dateEpochDay = today.toEpochDay(), type = JournalType.NOTE
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            else -> {
                if (!hasMoodToday) {
                    QuickMoodCard(env) { subtype ->
                        env.scope.launch {
                            env.journalDao.insert(
                                JournalEntry(
                                    dateEpochDay = today.toEpochDay(),
                                    type = JournalType.MOOD,
                                    subtype = subtype,
                                    createdEpochMs = System.currentTimeMillis(),
                                    updatedEpochMs = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
                if (!hasNoteToday) {
                    BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 24) {
                        Text(
                            env.primary("आज का छोटा नोट?", "A small note for today?"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            env.primary(
                                "एक पंक्ति भी काफ़ी है।",
                                "One line is enough — how you feel, what happened, what to remember."
                            ),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.height(12.dp))
                        MaaSecondaryButton(
                            textHindi = env.primary("आज का नोट लिखें", "Write today's note"),
                            onClick = {
                                creating = JournalEntry(
                                    dateEpochDay = today.toEpochDay(), type = JournalType.NOTE
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
                if (visible.isEmpty()) {
                    EmptyState(
                        titleHindi = env.primary("अभी कोई प्रविष्टि नहीं", "Nothing here yet"),
                        messageHindi = env.primary(
                            "पहला नोट जोड़ें।",
                            "Add your first note, mood or symptom — this is your own diary."
                        ),
                        actionHindi = env.primary("प्रविष्टि जोड़ें", "Add an entry"),
                        onAction = {
                            creating = JournalEntry(
                                dateEpochDay = today.toEpochDay(), type = JournalType.NOTE
                            )
                        }
                    )
                } else {
                    visible.groupBy { it.dateEpochDay }
                        .entries.sortedByDescending { it.key }
                        .forEach { (epochDay, dayEntries) ->
                            val date = LocalDate.ofEpochDay(epochDay)
                            val relative = relativeDayLabel(date, today, env.hindi)
                            Text(
                                env.fmtDateShort(date) +
                                    if (relative.isNotEmpty()) " · $relative" else "",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(8.dp))
                            dayEntries.forEach { entry ->
                                JournalEntryCard(env, entry, "", today) { editing = entry }
                                Spacer(Modifier.height(12.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        OfflineLine(
            text = env.primary(
                "आपके रिकॉर्ड इसी फ़ोन में रहते हैं। चित्र एक बार डाउनलोड होते हैं, फिर ऑफ़लाइन चलते हैं।",
                "Your records stay on this phone. Illustrations download once, then work offline."
            )
        )
        Spacer(Modifier.height(28.dp))
    }

    if (showFilters) {
        JournalFilterDialog(
            env = env,
            initial = appliedFilters,
            onDismiss = { showFilters = false },
            onApply = { appliedFilters = it; showFilters = false }
        )
    }
    creating?.let { draft ->
        JournalEditor(env, draft, isNew = true, onDismiss = { creating = null })
    }
    editing?.let { entry ->
        JournalEditor(env, entry, isNew = false, onDismiss = { editing = null })
    }
}

@Composable
private fun JournalEntryCard(
    env: AppEnv,
    entry: JournalEntry,
    query: String,
    today: LocalDate,
    onClick: () -> Unit
) {
    val (typeHi, typeEn) = journalTypeLabel(entry.type)
    val (subHi, subEn) = journalSubtypeLabel(entry.subtype)
    // Type is named in words on the card; colour keeps its meanings
    // (sage = done, apricot = milestone, blush = baby).
    val tone = PillTone.Neutral
    val title = when {
        entry.name.isNotBlank() -> entry.name
        subEn.isNotEmpty() -> env.primary(subHi, subEn)
        else -> env.primary(typeHi, typeEn)
    }
    BloomCard(
        color = MaterialTheme.colorScheme.surfaceContainerLowest, corner = 24, onClick = onClick,
        modifier = Modifier.semantics {
            contentDescription = title + ", " + env.fmtDateShort(entry.date)
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(
                text = env.primary(typeHi, typeEn) +
                    if (subEn.isNotEmpty()) " · " + env.primary(subHi, subEn) else "",
                tone = tone
            )
            Spacer(Modifier.weight(1f))
            Text(
                listOf(
                    relativeDayLabel(entry.date, today, env.hindi)
                        .ifEmpty { env.fmtDateShort(entry.date) },
                    fmtTimeMinutes(env, entry.timeMinutes)
                ).filter { it.isNotEmpty() }.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
        HighlightedText(
            text = title, query = query,
            style = MaterialTheme.typography.titleMedium
        )
        if (entry.details.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            HighlightedText(text = entry.details, query = query)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickMoodCard(env: AppEnv, onPick: (String) -> Unit) {
    BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 24) {
        Text(
            env.primary("आज मन कैसा है?", "How is your mood today?"),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "जो सबसे ठीक लगे, चुनें। कोई सही-ग़लत नहीं है।",
                "Pick what fits best. There is no right or wrong."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            JournalSubtype.MOODS.forEach { subtype ->
                val (hi, en) = journalSubtypeLabel(subtype)
                FilterChip(
                    selected = false,
                    onClick = { onPick(subtype) },
                    label = { Text(env.primary(hi, en)) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalFilterDialog(
    env: AppEnv,
    initial: Set<String>,
    onDismiss: () -> Unit,
    onApply: (Set<String>) -> Unit
) {
    var draft by remember { mutableStateOf(initial) }

    @Composable
    fun chip(key: String, hi: String, en: String) {
        FilterChip(
            selected = key in draft,
            onClick = { draft = toggleJournalFilter(draft, key) },
            label = { Text(env.primary(hi, en)) },
            modifier = Modifier.heightIn(min = 48.dp)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(env.primary("क्या दिखाएँ?", "What to show?")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    env.primary(
                        "एक से ज़्यादा चुन सकती हैं। कुछ न चुनें तो सब दिखेगा।",
                        "You can choose more than one. Choose none to see everything."
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chip("type:${JournalType.NOTE}", "नोट", "Notes")
                    chip("type:${JournalType.APPOINTMENT}", "मुलाक़ातें", "Appointments")
                }
                Spacer(Modifier.height(16.dp))
                Text(env.primary("मनोदशा", "Moods"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chip("type:${JournalType.MOOD}", "सभी मनोदशाएँ", "All moods")
                    JournalSubtype.MOODS.forEach { subtype ->
                        val (hi, en) = journalSubtypeLabel(subtype)
                        chip("sub:$subtype", hi, en)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(env.primary("लक्षण", "Symptoms"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chip("type:${JournalType.SYMPTOM}", "सभी लक्षण", "All symptoms")
                    JournalSubtype.SYMPTOMS.forEach { subtype ->
                        val (hi, en) = journalSubtypeLabel(subtype)
                        chip("sub:$subtype", hi, en)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onApply(draft) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(env.primary("लागू करें", "Apply"))
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = { draft = emptySet() },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("साफ़ करें", "Clear")) }
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(env.primary("रद्द करें", "Cancel"))
                }
            }
        }
    )
}

// --------------------------------------------------------------- calendar

@Composable
private fun JournalCalendar(
    env: AppEnv,
    entries: List<JournalEntry>,
    today: LocalDate,
    onEntryClick: (JournalEntry) -> Unit
) {
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDay by remember { mutableStateOf(today) }

    val due = env.profile.dueDate
    val lmp = due?.let { PregnancyMath.lmpFromDueDate(it) }
    val markers = remember(entries, due, env.profile.babyBirthEpochDay) {
        calendarMarkers(entries, lmp, due, env.profile.babyBirthDate)
    }
    val firstDay = WeekFields.of(env.locale).firstDayOfWeek
    val weeks = remember(month, firstDay) { monthGrid(month, firstDay) }
    val monthTitle = month.format(
        DateTimeFormatter.ofPattern("MMMM yyyy", env.locale)
    )

    BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLowest, corner = 28) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = { month = month.minusMonths(1) },
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = env.primary("पिछला महीना", "Previous month") }
            ) {
                Icon(
                    com.maasaathi.app.ui.components.BloomIcons.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                        .graphicsLayer { rotationZ = 180f },
                )
            }
            Text(
                monthTitle,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = { month = month.plusMonths(1) },
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = env.primary("अगला महीना", "Next month") }
            ) {
                Icon(
                    com.maasaathi.app.ui.components.BloomIcons.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            (0..6).forEach { offset ->
                val day = DayOfWeek.of((firstDay.value - 1 + offset) % 7 + 1)
                Text(
                    day.getDisplayName(TextStyle.NARROW, env.locale),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        weeks.forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (date != null) {
                            CalendarDayCell(
                                env = env,
                                date = date,
                                isToday = date == today,
                                isSelected = date == selectedDay,
                                markers = markers[date].orEmpty(),
                                onClick = { selectedDay = date }
                            )
                        } else {
                            Spacer(Modifier.size(48.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        CalendarLegend(env)
    }

    Spacer(Modifier.height(16.dp))
    Text(
        env.fmtDate(selectedDay),
        style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(8.dp))
    val dayMarkers = markers[selectedDay].orEmpty()
    val special = listOfNotNull(
        if (CalendarMarker.Lmp in dayMarkers)
            env.primary("आख़िरी माहवारी का पहला दिन (अनुमानित)", "First day of last period (estimated)") else null,
        if (CalendarMarker.Due in dayMarkers)
            env.primary("संभावित प्रसव तारीख़ (अनुमान)", "Estimated due date") else null,
        if (CalendarMarker.Birth in dayMarkers)
            env.primary("शिशु का जन्मदिन", "Baby's birthday") else null
    )
    special.forEach { line ->
        StatusPill(text = line, tone = PillTone.Blush)
        Spacer(Modifier.height(8.dp))
    }
    val dayEntries = entries.filter { it.dateEpochDay == selectedDay.toEpochDay() }
    if (dayEntries.isEmpty() && special.isEmpty()) {
        Text(
            env.primary("इस दिन कोई प्रविष्टि नहीं है।", "No entries on this day."),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        dayEntries.forEach { entry ->
            JournalEntryCard(env, entry, "", today) { onEntryClick(entry) }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CalendarDayCell(
    env: AppEnv,
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    markers: Set<CalendarMarker>,
    onClick: () -> Unit
) {
    val markerNames = markers.map { markerLabel(env, it) }
    Column(
        Modifier.size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .then(
                if (isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                else Modifier
            )
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = env.fmtDateShort(date) +
                    if (markerNames.isNotEmpty()) ", " + markerNames.joinToString(", ") else ""
            }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            markers.take(4).forEach { marker ->
                Box(
                    Modifier.size(6.dp).clip(CircleShape)
                        .background(markerColor(marker))
                )
            }
        }
    }
}

@Composable
private fun markerColor(marker: CalendarMarker): Color {
    val scheme = MaterialTheme.colorScheme
    return when (marker) {
        CalendarMarker.Note -> scheme.primary
        CalendarMarker.Appointment -> scheme.tertiary
        CalendarMarker.Mood -> scheme.secondary
        // Distinct mid-tone hues for the remaining kinds; visible in
        // both themes and always named in the day's description.
        CalendarMarker.Symptom -> Color(0xFFB26A3B)
        CalendarMarker.Lmp -> Color(0xFF7A5C8E)
        CalendarMarker.Due -> scheme.error
        CalendarMarker.Birth -> Color(0xFF3E7CB1)
    }
}

private fun markerLabel(env: AppEnv, marker: CalendarMarker): String = when (marker) {
    CalendarMarker.Note -> env.primary("नोट", "Note")
    CalendarMarker.Appointment -> env.primary("मुलाक़ात", "Appointment")
    CalendarMarker.Mood -> env.primary("मनोदशा", "Mood")
    CalendarMarker.Symptom -> env.primary("लक्षण", "Symptom")
    CalendarMarker.Lmp -> env.primary("आख़िरी माहवारी", "Last period")
    CalendarMarker.Due -> env.primary("संभावित तारीख़", "Due date")
    CalendarMarker.Birth -> env.primary("जन्मदिन", "Birthday")
}

@Composable
private fun CalendarLegend(env: AppEnv) {
    val items = CalendarMarker.entries
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.chunked(4).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { marker ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(8.dp).clip(CircleShape)
                                .background(markerColor(marker))
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            markerLabel(env, marker),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------- editor

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalEditor(
    env: AppEnv,
    initial: JournalEntry,
    isNew: Boolean,
    onDismiss: () -> Unit
) {
    var type by rememberSaveable(initial.id, isNew) { mutableStateOf(initial.type) }
    var subtype by rememberSaveable(initial.id, isNew) { mutableStateOf(initial.subtype) }
    var name by rememberSaveable(initial.id, isNew) { mutableStateOf(initial.name) }
    var details by rememberSaveable(initial.id, isNew) { mutableStateOf(initial.details) }
    var dateEpochDay by rememberSaveable(initial.id, isNew) {
        mutableStateOf(initial.dateEpochDay)
    }
    var timeMinutes by rememberSaveable(initial.id, isNew) {
        mutableStateOf(initial.timeMinutes)
    }
    var error by remember { mutableStateOf("") }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    fun errorText(key: String): String = when (key) {
        "note_empty" -> env.primary(
            "कुछ लिखें — शीर्षक या विवरण में से एक ज़रूरी है।",
            "Write something — a title or some details."
        )
        "appointment_name_required" -> env.primary(
            "मुलाक़ात का नाम लिखें।", "Give the appointment a name."
        )
        "mood_required" -> env.primary("मनोदशा चुनें।", "Choose a mood.")
        "symptom_required" -> env.primary("लक्षण चुनें।", "Choose a symptom.")
        "name_too_long" -> env.primary("शीर्षक बहुत लंबा है।", "The title is too long.")
        "details_too_long" -> env.primary("विवरण बहुत लंबा है।", "The details are too long.")
        else -> env.primary("कुछ ठीक नहीं है — फिर देखें।", "Something looks off — please check.")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(22.dp)
            ) {
                Text(
                    if (isNew) env.primary("नई प्रविष्टि", "New entry")
                    else env.primary("प्रविष्टि बदलें", "Edit entry"),
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(16.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JournalType.ALL.forEach { t ->
                        val (hi, en) = journalTypeLabel(t)
                        FilterChip(
                            selected = type == t,
                            onClick = {
                                type = t
                                subtype = if (t == JournalType.MOOD &&
                                    subtype in JournalSubtype.MOODS) subtype
                                else if (t == JournalType.SYMPTOM &&
                                    subtype in JournalSubtype.SYMPTOMS) subtype
                                else JournalSubtype.NONE
                            },
                            label = { Text(env.primary(hi, en)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                val subtypes = subtypesForType(type)
                if (subtypes.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subtypes.forEach { sub ->
                            val (hi, en) = journalSubtypeLabel(sub)
                            FilterChip(
                                selected = subtype == sub,
                                onClick = { subtype = sub },
                                label = { Text(env.primary(hi, en)) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                DateTimeChooser(
                    env = env,
                    date = LocalDate.ofEpochDay(dateEpochDay),
                    timeMinutes = timeMinutes,
                    onDateClick = { showDate = true },
                    onTimeClick = { showTime = true },
                    onClearTime = { timeMinutes = null }
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = {
                        Text(
                            if (type == JournalType.APPOINTMENT)
                                env.primary("मुलाक़ात का नाम", "Appointment name")
                            else env.primary("शीर्षक (वैकल्पिक)", "Title (optional)")
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text(env.primary("विवरण", "Details")) },
                    placeholder = {
                        Text(env.primary("अपने शब्दों में लिखें…", "In your own words…"))
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (type == JournalType.APPOINTMENT) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        env.primary(
                            "याद दिलाने के लिए देखभाल में “मेरी मुलाक़ातें” इस्तेमाल करें।",
                            "For a reminder, use “My appointments” in Care."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        error,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(20.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("सहेजें", "Save"),
                    icon = MaaIcons.Check,
                    onClick = {
                        val errors = validateJournalEntry(
                            name, details, type, subtype, timeMinutes
                        )
                        if (errors.isNotEmpty()) {
                            error = errorText(errors.first())
                        } else {
                            val now = System.currentTimeMillis()
                            val entry = initial.copy(
                                dateEpochDay = dateEpochDay,
                                timeMinutes = timeMinutes,
                                name = name.trim(),
                                details = details.trim(),
                                type = type,
                                subtype = subtype,
                                createdEpochMs = if (isNew) now else initial.createdEpochMs,
                                updatedEpochMs = now
                            )
                            env.scope.launch {
                                if (isNew) env.journalDao.insert(entry)
                                else env.journalDao.update(entry)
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
                            Text(
                                env.primary("मिटाएँ", "Delete"),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 56.dp)
                    ) { Text(env.primary("रद्द करें", "Cancel")) }
                }
            }
        }
    }

    if (showDate) {
        LaneBDatePicker(
            env = env,
            initial = LocalDate.ofEpochDay(dateEpochDay),
            onDismiss = { showDate = false },
            onPick = { dateEpochDay = it.toEpochDay(); showDate = false }
        )
    }
    if (showTime) {
        LaneBTimePicker(
            env = env,
            initialMinutes = timeMinutes,
            onDismiss = { showTime = false },
            onPick = { timeMinutes = it; showTime = false }
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            env = env,
            titleHi = "यह प्रविष्टि मिटाएँ?", titleEn = "Delete this entry?",
            bodyHi = "मिटी हुई प्रविष्टि वापस नहीं आएगी।",
            bodyEn = "A deleted entry cannot be brought back.",
            confirmHi = "हाँ, मिटाएँ", confirmEn = "Yes, delete",
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                env.scope.launch { env.journalDao.delete(initial) }
                onDismiss()
            }
        )
    }
}
