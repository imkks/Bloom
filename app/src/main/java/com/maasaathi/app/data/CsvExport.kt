package com.maasaathi.app.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * CSV export (pure Kotlin): the five legacy files (map §7.5) with the
 * legacy defects fixed —
 *  - appointment name/details are included (legacy wrote an empty note),
 *  - the kegel file no longer has the stray `}` in every row,
 *  - dates are ISO (`yyyy-MM-dd`, datetimes `yyyy-MM-dd HH:mm:ss`),
 *  - weight carries a separate unit column instead of a `70.5kg` suffix,
 *  - spreadsheet formula injection is neutralized: a text cell whose
 *    first character is `=`, `+`, `-`, `@`, tab or CR is prefixed with
 *    an apostrophe so Excel/Sheets show it as text, never a formula.
 * Fields are quoted per RFC 4180 when they contain comma/quote/newline.
 */
object CsvExport {

    data class CsvFile(val fileName: String, val content: String)

    fun all(snapshot: BloomSnapshot, zone: ZoneId): List<CsvFile> = listOf(
        CsvFile("Notes.csv", notes(snapshot)),
        CsvFile("Weight Tracker.csv", weights(snapshot)),
        CsvFile("Kick Counter.csv", kicks(snapshot, zone)),
        CsvFile("Kegel Exercise Trainer.csv", kegel(snapshot)),
        CsvFile("Contraction Counter.csv", contractions(snapshot, zone))
    )

    /** Journal, newest first (legacy order). */
    fun notes(snapshot: BloomSnapshot): String {
        val rows = snapshot.journal
            .sortedWith(compareByDescending<JournalEntry> { it.dateEpochDay }
                .thenByDescending { it.timeMinutes ?: -1 })
            .map { j ->
                listOf(
                    isoDate(j.dateEpochDay),
                    j.timeMinutes?.let {
                        LocalTime.ofSecondOfDay(it.toLong() * 60)
                            .format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    } ?: "",
                    j.type,
                    if (j.subtype == "NONE") "" else j.subtype,
                    j.name,
                    j.details
                )
            }
        return csv(listOf("Date", "Time", "Type", "Subtype", "Name", "Note"), rows)
    }

    /** Weight history, oldest first. Health weight logs win per date;
     *  visit weights fill gaps (same merge as .apt export). */
    fun weights(snapshot: BloomSnapshot): String {
        val byDate = sortedMapOf<Long, Double>()
        for (v in snapshot.visits) v.weightKg?.let { byDate[v.dateEpochDay] = it }
        for (h in snapshot.health) {
            if (h.kind == "weight") byDate[h.dateEpochDay] = h.value1
        }
        val rows = byDate.entries.map { (day, kg) ->
            listOf(isoDate(day), trimNumber(kg), "kg")
        }
        return csv(listOf("Date", "Weight", "Unit"), rows)
    }

    /** Kick (movement) sessions, oldest first. */
    fun kicks(snapshot: BloomSnapshot, zone: ZoneId): String {
        val rows = snapshot.movement.sortedBy { it.startEpochMs }.map { m ->
            listOf(
                isoDateTime(m.startEpochMs, zone),
                m.endEpochMs?.let { isoDateTime(it, zone) } ?: "",
                m.count.toString()
            )
        }
        return csv(listOf("Session Start", "Session End", "Baby's kicks"), rows)
    }

    /** Kegel daily totals, oldest first. Duration is total time that day
     *  (the legacy header said "Lifetime duration" but wrote per-day
     *  seconds, plus a stray `}`; both are fixed here). */
    fun kegel(snapshot: BloomSnapshot): String {
        val rows = snapshot.kegelStatistics.sortedBy { it.dateEpochDay }.map { s ->
            listOf(isoDate(s.dateEpochDay), formatDuration(s.seconds), s.seconds.toString())
        }
        return csv(listOf("Date", "Duration", "Duration (seconds)"), rows)
    }

    /** Contractions grouped by session, oldest first; open end is empty. */
    fun contractions(snapshot: BloomSnapshot, zone: ZoneId): String {
        val rows = snapshot.contractionEvents
            .sortedWith(compareBy({ it.sessionStartEpochMs }, { it.startEpochMs }))
            .map { e ->
                listOf(
                    isoDateTime(e.sessionStartEpochMs, zone),
                    isoDateTime(e.startEpochMs, zone),
                    e.endEpochMs?.let { isoDateTime(it, zone) } ?: "",
                    e.endEpochMs?.let { ((it - e.startEpochMs) / 1000).toString() } ?: ""
                )
            }
        return csv(
            listOf("Session", "Contraction Start", "Contraction End", "Duration (seconds)"),
            rows
        )
    }

    fun formatDuration(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0)
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, sec)
        else "%02d:%02d".format(m, sec)
    }

    private fun isoDate(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ISO_LOCAL_DATE)

    private fun isoDateTime(epochMs: Long, zone: ZoneId): String =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMs), zone)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

    private fun trimNumber(v: Double): String =
        if (v == Math.floor(v)) v.toLong().toString() else v.toString()

    internal fun csv(header: List<String>, rows: List<List<String>>): String {
        val sb = StringBuilder()
        sb.append(header.joinToString(",") { escape(it) }).append("\r\n")
        for (row in rows) {
            sb.append(row.joinToString(",") { escape(it) }).append("\r\n")
        }
        return sb.toString()
    }

    /** RFC 4180 quoting + formula-injection neutralization. */
    fun escape(cell: String): String {
        var value = cell
        val first = value.firstOrNull()
        if (first != null && first in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            value = "'$value"
        }
        return if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }
}
