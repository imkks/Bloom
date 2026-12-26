package com.maasaathi.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Journal + user appointments (Lane B).
 *
 * Journal taxonomy follows the Pregnancy feature map §4.5: types
 * NOTE / SYMPTOM / MOOD / APPOINTMENT, 8 mood subtypes, 7 symptom
 * subtypes. Everything is stored only on this phone. The pure logic in
 * this file (filter / search / highlight / calendar / validation /
 * reminder maths) has no Android dependencies so it is unit-testable.
 *
 * Room schema (DB v3, see MaaDatabase.MIGRATION_2_3):
 * CREATE TABLE IF NOT EXISTS `journal_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `timeMinutes` INTEGER, `name` TEXT NOT NULL, `details` TEXT NOT NULL, `type` TEXT NOT NULL, `subtype` TEXT NOT NULL, `createdEpochMs` INTEGER NOT NULL, `updatedEpochMs` INTEGER NOT NULL)
 * CREATE TABLE IF NOT EXISTS `user_appointments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `timeMinutes` INTEGER, `place` TEXT NOT NULL, `notes` TEXT NOT NULL, `reminderMinutesBefore` INTEGER, `done` INTEGER NOT NULL, `createdEpochMs` INTEGER NOT NULL)
 */

object JournalType {
    const val NOTE = "NOTE"
    const val SYMPTOM = "SYMPTOM"
    const val MOOD = "MOOD"
    const val APPOINTMENT = "APPOINTMENT"
    val ALL = listOf(NOTE, SYMPTOM, MOOD, APPOINTMENT)
}

object JournalSubtype {
    const val NONE = "NONE"
    // Moods (8)
    const val HAPPY = "HAPPY"
    const val SAD = "SAD"
    const val ANXIOUS = "ANXIOUS"
    const val ANGRY = "ANGRY" // shown as "Irritable"
    const val EXCITED = "EXCITED"
    const val TIRED = "TIRED"
    const val CALM = "CALM"
    const val MOOD_SWINGS = "MOOD_SWINGS"
    // Symptoms (7)
    const val NAUSEA = "NAUSEA"
    const val VOMITING = "VOMITING"
    const val HEARTBURN = "HEARTBURN"
    const val BACKACHE = "BACKACHE"
    const val CONSTIPATION = "CONSTIPATION"
    const val HEADACHE = "HEADACHE"
    const val CRAMPING = "CRAMPING"

    val MOODS = listOf(HAPPY, SAD, ANXIOUS, ANGRY, EXCITED, TIRED, CALM, MOOD_SWINGS)
    val SYMPTOMS = listOf(NAUSEA, VOMITING, HEARTBURN, BACKACHE, CONSTIPATION, HEADACHE, CRAMPING)
}

/** (Hindi, English) label for a journal type. */
fun journalTypeLabel(type: String): Pair<String, String> = when (type) {
    JournalType.NOTE -> "नोट" to "Note"
    JournalType.SYMPTOM -> "लक्षण" to "Symptom"
    JournalType.MOOD -> "मनोदशा" to "Mood"
    JournalType.APPOINTMENT -> "मुलाक़ात" to "Appointment"
    else -> type to type
}

/** (Hindi, English) label for a mood/symptom subtype. */
fun journalSubtypeLabel(subtype: String): Pair<String, String> = when (subtype) {
    JournalSubtype.HAPPY -> "ख़ुश" to "Happy"
    JournalSubtype.SAD -> "उदास" to "Sad"
    JournalSubtype.ANXIOUS -> "चिंतित" to "Anxious"
    JournalSubtype.ANGRY -> "चिड़चिड़ापन" to "Irritable"
    JournalSubtype.EXCITED -> "उत्साहित" to "Excited"
    JournalSubtype.TIRED -> "थकान" to "Tired"
    JournalSubtype.CALM -> "शांत" to "Calm"
    JournalSubtype.MOOD_SWINGS -> "मनोदशा में बदलाव" to "Mood swings"
    JournalSubtype.NAUSEA -> "मतली" to "Nausea"
    JournalSubtype.VOMITING -> "उल्टी" to "Vomiting"
    JournalSubtype.HEARTBURN -> "सीने में जलन" to "Heartburn"
    JournalSubtype.BACKACHE -> "पीठ दर्द" to "Backache"
    JournalSubtype.CONSTIPATION -> "कब्ज़" to "Constipation"
    JournalSubtype.HEADACHE -> "सिरदर्द" to "Headache"
    JournalSubtype.CRAMPING -> "ऐंठन" to "Cramping"
    else -> "" to ""
}

fun subtypesForType(type: String): List<String> = when (type) {
    JournalType.MOOD -> JournalSubtype.MOODS
    JournalType.SYMPTOM -> JournalSubtype.SYMPTOMS
    else -> emptyList()
}

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    /** Minutes from midnight (0..1439), or null when no time was chosen. */
    val timeMinutes: Int? = null,
    val name: String = "",
    val details: String = "",
    val type: String = JournalType.NOTE,
    val subtype: String = JournalSubtype.NONE,
    val createdEpochMs: Long = 0,
    val updatedEpochMs: Long = 0
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(dateEpochDay)
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY dateEpochDay DESC, timeMinutes DESC, id DESC")
    fun entries(): Flow<List<JournalEntry>>

    @Insert suspend fun insert(entry: JournalEntry): Long
    @Update suspend fun update(entry: JournalEntry)
    @Delete suspend fun delete(entry: JournalEntry)

    @Query("SELECT * FROM journal_entries ORDER BY dateEpochDay ASC, id ASC")
    suspend fun exportAll(): List<JournalEntry>

    @Query("DELETE FROM journal_entries") suspend fun clearAllEntries()
    @Query("DELETE FROM journal_entries") suspend fun clearAll()
}

/**
 * Validation error keys for the journal editor; the UI maps each key to
 * a gentle EN/HI sentence. Empty list = valid.
 */
fun validateJournalEntry(
    name: String,
    details: String,
    type: String,
    subtype: String,
    timeMinutes: Int?
): List<String> {
    val errors = mutableListOf<String>()
    if (type !in JournalType.ALL) errors += "type_unknown"
    when (type) {
        JournalType.NOTE ->
            if (name.isBlank() && details.isBlank()) errors += "note_empty"
        JournalType.APPOINTMENT ->
            if (name.isBlank()) errors += "appointment_name_required"
        JournalType.MOOD ->
            if (subtype !in JournalSubtype.MOODS) errors += "mood_required"
        JournalType.SYMPTOM ->
            if (subtype !in JournalSubtype.SYMPTOMS) errors += "symptom_required"
    }
    if (type == JournalType.NOTE || type == JournalType.APPOINTMENT) {
        if (subtype != JournalSubtype.NONE) errors += "subtype_not_allowed"
    }
    if (timeMinutes != null && timeMinutes !in 0..1439) errors += "time_invalid"
    if (name.length > 200) errors += "name_too_long"
    if (details.length > 5000) errors += "details_too_long"
    return errors
}

// ------------------------------------------------------------- filtering
//
// Filter keys: "type:NOTE", "type:APPOINTMENT", "type:MOOD" (all moods),
// "type:SYMPTOM" (all symptoms), "sub:HAPPY", ... An entry is shown when
// ANY selected key matches it. An empty selection means "show everything".

fun journalFilterKeys(): List<String> =
    listOf("type:${JournalType.NOTE}", "type:${JournalType.APPOINTMENT}",
        "type:${JournalType.MOOD}") +
        JournalSubtype.MOODS.map { "sub:$it" } +
        listOf("type:${JournalType.SYMPTOM}") +
        JournalSubtype.SYMPTOMS.map { "sub:$it" }

private fun parentTypeOfSubtype(subtype: String): String? = when (subtype) {
    in JournalSubtype.MOODS -> JournalType.MOOD
    in JournalSubtype.SYMPTOMS -> JournalType.SYMPTOM
    else -> null
}

/**
 * Toggle one filter key, keeping "all moods/symptoms" and the individual
 * subtypes mutually exclusive (selecting All clears the individuals of
 * that group and vice versa), per the original's chip behaviour.
 */
fun toggleJournalFilter(selected: Set<String>, key: String): Set<String> {
    if (key in selected) return selected - key
    var next = selected + key
    when {
        key == "type:${JournalType.MOOD}" ->
            next = next - JournalSubtype.MOODS.map { "sub:$it" }.toSet()
        key == "type:${JournalType.SYMPTOM}" ->
            next = next - JournalSubtype.SYMPTOMS.map { "sub:$it" }.toSet()
        key.startsWith("sub:") -> {
            val parent = parentTypeOfSubtype(key.removePrefix("sub:"))
            if (parent != null) next = next - "type:$parent"
        }
    }
    return next
}

fun journalEntryMatchesFilter(entry: JournalEntry, selected: Set<String>): Boolean {
    if (selected.isEmpty()) return true
    return selected.any { key ->
        when {
            key.startsWith("type:") -> entry.type == key.removePrefix("type:")
            key.startsWith("sub:") -> entry.subtype == key.removePrefix("sub:")
            else -> false
        }
    }
}

fun filterJournalEntries(
    entries: List<JournalEntry>,
    selected: Set<String>
): List<JournalEntry> = entries.filter { journalEntryMatchesFilter(it, selected) }

// ---------------------------------------------------------------- search

/**
 * Timeline search (map §4.5): NOTE entries only, case-insensitive
 * substring over the formatted date, the relative-day label and the
 * details (Bloom also searches the note name). Newest first.
 */
fun searchJournalNotes(
    entries: List<JournalEntry>,
    query: String,
    formattedDate: (JournalEntry) -> String,
    relativeLabel: (JournalEntry) -> String
): List<JournalEntry> {
    val q = query.trim()
    if (q.isEmpty()) return emptyList()
    return entries
        .filter { it.type == JournalType.NOTE }
        .filter { entry ->
            listOf(entry.name, entry.details, formattedDate(entry), relativeLabel(entry))
                .any { it.contains(q, ignoreCase = true) }
        }
        .sortedWith(
            compareByDescending<JournalEntry> { it.dateEpochDay }
                .thenByDescending { it.timeMinutes ?: -1 }
                .thenByDescending { it.id }
        )
}

/** All case-insensitive occurrence ranges of [query] inside [text]. */
fun highlightRanges(text: String, query: String): List<IntRange> {
    val q = query.trim()
    if (q.isEmpty() || text.isEmpty()) return emptyList()
    val ranges = mutableListOf<IntRange>()
    var from = 0
    while (from <= text.length - q.length) {
        val idx = text.indexOf(q, from, ignoreCase = true)
        if (idx < 0) break
        ranges += idx until idx + q.length
        from = idx + q.length
    }
    return ranges
}

/** Relative-day label used by search + timeline grouping. */
fun relativeDayLabel(date: LocalDate, today: LocalDate, hindi: Boolean): String {
    val days = ChronoUnit.DAYS.between(date, today)
    return when {
        days == 0L -> if (hindi) "आज" else "Today"
        days == 1L -> if (hindi) "कल" else "Yesterday"
        days == -1L -> if (hindi) "कल" else "Tomorrow"
        days in 2..6 -> if (hindi) "$days दिन पहले" else "$days days ago"
        days in -6..-2 -> if (hindi) "${-days} दिन बाद" else "in ${-days} days"
        else -> ""
    }
}

// -------------------------------------------------------------- calendar

enum class CalendarMarker { Note, Appointment, Mood, Symptom, Lmp, Due, Birth }

/** Markers per day for the month calendar (notes / LMP / due / birth + more). */
fun calendarMarkers(
    entries: List<JournalEntry>,
    lmp: LocalDate?,
    due: LocalDate?,
    birth: LocalDate?
): Map<LocalDate, Set<CalendarMarker>> {
    val map = mutableMapOf<LocalDate, MutableSet<CalendarMarker>>()
    fun add(date: LocalDate?, marker: CalendarMarker) {
        if (date != null) map.getOrPut(date) { mutableSetOf() } += marker
    }
    entries.forEach { entry ->
        add(entry.date, when (entry.type) {
            JournalType.APPOINTMENT -> CalendarMarker.Appointment
            JournalType.MOOD -> CalendarMarker.Mood
            JournalType.SYMPTOM -> CalendarMarker.Symptom
            else -> CalendarMarker.Note
        })
    }
    add(lmp, CalendarMarker.Lmp)
    add(due, CalendarMarker.Due)
    add(birth, CalendarMarker.Birth)
    return map
}

/** Weeks of [month] as rows of 7 cells; null = padding outside the month. */
fun monthGrid(month: YearMonth, firstDayOfWeek: DayOfWeek): List<List<LocalDate?>> {
    val first = month.atDay(1)
    val lead = (first.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
    val cells = mutableListOf<LocalDate?>()
    repeat(lead) { cells += null }
    for (day in 1..month.lengthOfMonth()) cells += month.atDay(day)
    while (cells.size % 7 != 0) cells += null
    return cells.chunked(7)
}

// ----------------------------------------------------------- appointments

/**
 * A user-created appointment (clinic visit, scan, class, anything).
 * Distinct from the ANC planner's guidance schedule: this is the user's
 * own date/time, with an optional on-device reminder.
 */
@Entity(tableName = "user_appointments")
data class UserAppointment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateEpochDay: Long,
    /** Minutes from midnight, or null for an all-day appointment. */
    val timeMinutes: Int? = null,
    val place: String = "",
    val notes: String = "",
    /** Minutes before the appointment to remind; null = no reminder. */
    val reminderMinutesBefore: Int? = null,
    val done: Boolean = false,
    val createdEpochMs: Long = 0
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(dateEpochDay)
}

@Dao
interface AppointmentDao {
    @Query(
        "SELECT * FROM user_appointments " +
            "ORDER BY done ASC, dateEpochDay ASC, timeMinutes ASC, id ASC"
    )
    fun appointments(): Flow<List<UserAppointment>>

    @Insert suspend fun insert(appointment: UserAppointment): Long
    @Update suspend fun update(appointment: UserAppointment)
    @Delete suspend fun delete(appointment: UserAppointment)

    @Query("SELECT * FROM user_appointments ORDER BY dateEpochDay ASC, id ASC")
    suspend fun exportAll(): List<UserAppointment>

    @Query("DELETE FROM user_appointments") suspend fun clearAllAppointments()
}

/** Reminder choices offered in the editor (minutes before; null = none). */
val APPOINTMENT_REMINDER_OPTIONS: List<Int?> = listOf(null, 0, 60, 180, 1440)

fun validateAppointment(
    title: String,
    timeMinutes: Int?,
    reminderMinutesBefore: Int?
): List<String> {
    val errors = mutableListOf<String>()
    if (title.isBlank()) errors += "title_required"
    if (title.length > 200) errors += "title_too_long"
    if (timeMinutes != null && timeMinutes !in 0..1439) errors += "time_invalid"
    if (reminderMinutesBefore != null && reminderMinutesBefore !in 0..(7 * 24 * 60)) {
        errors += "reminder_invalid"
    }
    // A reminder needs a time of day to count back from.
    if (reminderMinutesBefore != null && timeMinutes == null) errors += "reminder_needs_time"
    return errors
}

/** Local date-time the appointment starts (09:00 when no time was chosen). */
fun appointmentStart(appointment: UserAppointment): LocalDateTime {
    val minutes = appointment.timeMinutes ?: (9 * 60)
    return appointment.date.atTime(minutes / 60, minutes % 60)
}

/** When the reminder should fire, or null when there is no reminder. */
fun appointmentReminderAt(appointment: UserAppointment): LocalDateTime? {
    val before = appointment.reminderMinutesBefore ?: return null
    if (appointment.timeMinutes == null) return null
    return appointmentStart(appointment).minusMinutes(before.toLong())
}

/**
 * Delay from [now] until the reminder, in milliseconds, or null when no
 * reminder should be scheduled (none chosen, or the moment has passed).
 */
fun appointmentReminderDelayMs(
    appointment: UserAppointment,
    now: LocalDateTime,
    zone: ZoneId
): Long? {
    val at = appointmentReminderAt(appointment) ?: return null
    val delay = at.atZone(zone).toInstant().toEpochMilli() -
        now.atZone(zone).toInstant().toEpochMilli()
    return delay.takeIf { it > 0 }
}

/** Upcoming (not done, today or later), soonest first. */
fun upcomingAppointments(
    appointments: List<UserAppointment>,
    today: LocalDate
): List<UserAppointment> = appointments
    .filter { !it.done && !it.date.isBefore(today) }
    .sortedWith(compareBy({ it.dateEpochDay }, { it.timeMinutes ?: 24 * 60 }, { it.id }))
