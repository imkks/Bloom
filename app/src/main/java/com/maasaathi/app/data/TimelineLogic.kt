package com.maasaathi.app.data

import java.time.LocalDate

/**
 * Calendar timeline logic (pure Kotlin, java.time only — no Android).
 *
 * All wording here is original Bloom content. Every date this produces is
 * guidance only: the date given by the user's own health worker, midwife
 * or doctor always wins over anything shown from this list.
 *
 * Sources merged into one sorted list:
 *  - antenatal contacts from [PregnancyMath.ancSchedule],
 *  - recorded visits and the "next visit" date noted on each record,
 *  - week milestones (every 4 weeks, with trimester notes),
 *  - the estimated due date,
 *  - [extraItems] supplied by the caller (e.g. ultrasound scan dates).
 */

enum class TimelineKind { AncContact, Visit, NextVisit, Scan, WeekMilestone, DueDate }

data class TimelineItem(
    val date: LocalDate,
    val kind: TimelineKind,
    val titleHi: String,
    val titleEn: String,
    val detailHi: String = "",
    val detailEn: String = "",
    val sourceId: String = ""
)

/** Weeks (from LMP) that get a milestone marker. Week 40 is the due-date item. */
val TIMELINE_MILESTONE_WEEKS = listOf(4, 8, 12, 16, 20, 24, 28, 32, 36)

/** Same-date ordering: appointments first, milestones, then the due date last. */
private fun kindOrder(kind: TimelineKind): Int = when (kind) {
    TimelineKind.AncContact -> 0
    TimelineKind.NextVisit -> 1
    TimelineKind.Scan -> 2
    TimelineKind.Visit -> 3
    TimelineKind.WeekMilestone -> 4
    TimelineKind.DueDate -> 5
}

/**
 * Build the full timeline. With a null [dueDate] only recorded visits and
 * [extraItems] can be shown (no ANC schedule, milestones or due date).
 * Result is sorted by date and exact duplicates are removed.
 */
fun buildTimeline(
    dueDate: LocalDate?,
    visits: List<VisitRecord>,
    extraItems: List<TimelineItem> = emptyList()
): List<TimelineItem> {
    val items = mutableListOf<TimelineItem>()

    if (dueDate != null) {
        val lmp = PregnancyMath.lmpFromDueDate(dueDate)

        PregnancyMath.ancSchedule(dueDate).forEachIndexed { index, date ->
            val week = PregnancyMath.ANC_CONTACT_WEEKS[index]
            items += TimelineItem(
                date = date,
                kind = TimelineKind.AncContact,
                titleHi = "सप्ताह $week की जाँच",
                titleEn = "Week $week check-up",
                detailHi = "गर्भावस्था की नियमित जाँच का सुझाया गया समय। " +
                    "आपकी स्वास्थ्य कार्यकर्ता, दाई या डॉक्टर की दी तारीख़ ही मानें।",
                detailEn = "Suggested time for a routine pregnancy check-up. " +
                    "Always follow the date your health worker, midwife or doctor gives you.",
                sourceId = "anc:$week"
            )
        }

        TIMELINE_MILESTONE_WEEKS.forEach { week ->
            items += milestoneItem(lmp.plusWeeks(week.toLong()), week)
        }

        items += TimelineItem(
            date = dueDate,
            kind = TimelineKind.DueDate,
            titleHi = "संभावित प्रसव तारीख़",
            titleEn = "Estimated due date",
            detailHi = "यह केवल अनुमान है — शिशु अक्सर कुछ दिन पहले या बाद में आता है। " +
                "अपना अस्पताल का बैग और वाहन की योजना तैयार रखें।",
            detailEn = "This is only an estimate — babies often arrive a few days " +
                "before or after. Keep your hospital bag and transport plan ready.",
            sourceId = "due-date"
        )
    }

    visits.forEach { visit ->
        val recorded = listOf(visit.place.trim(), visit.notes.trim())
            .filter { it.isNotEmpty() }.joinToString(" · ")
        items += TimelineItem(
            date = LocalDate.ofEpochDay(visit.dateEpochDay),
            kind = TimelineKind.Visit,
            titleHi = "जाँच की मुलाक़ात",
            titleEn = "Check-up visit",
            // Place/notes are the user's own words, shown as written in both languages.
            detailHi = recorded.ifBlank { "Bloom में दर्ज मुलाक़ात।" },
            detailEn = recorded.ifBlank { "Visit recorded in Bloom." },
            sourceId = "visit:${visit.id}"
        )
        visit.nextDateEpochDay?.let { nextEpochDay ->
            items += TimelineItem(
                date = LocalDate.ofEpochDay(nextEpochDay),
                kind = TimelineKind.NextVisit,
                titleHi = "अगली मुलाक़ात",
                titleEn = "Next visit",
                detailHi = visit.place.trim().ifBlank {
                    "आपके पिछले रिकॉर्ड में नोट की गई तारीख़।"
                },
                detailEn = visit.place.trim().ifBlank {
                    "Date noted on your last visit record."
                },
                sourceId = "visit-next:${visit.id}"
            )
        }
    }

    items += extraItems

    return items.distinct()
        .sortedWith(compareBy({ it.date }, { kindOrder(it.kind) }, { it.sourceId }))
}

private fun milestoneItem(date: LocalDate, week: Int): TimelineItem {
    val (titleHi, titleEn) = when (week) {
        28 -> "सप्ताह 28 — तीसरी तिमाही शुरू" to "Week 28 — third trimester begins"
        else -> "गर्भावस्था का सप्ताह $week" to "Week $week of pregnancy"
    }
    val (detailHi, detailEn) = when {
        week < 14 ->
            "पहली तिमाही। आराम करें, थोड़ा-थोड़ा खाएँ और अपनी पहली जाँच की योजना बनाएँ।" to
                "First trimester. Rest, eat little and often, and plan your first check-up."
        week < 28 ->
            "दूसरी तिमाही। नियमित जाँच जारी रखें और शिशु की हलचल पर ध्यान देना शुरू करें।" to
                "Second trimester. Keep up regular check-ups and start noticing your baby's movements."
        else ->
            "तीसरी तिमाही। प्रसव की जगह, वाहन और अस्पताल के बैग की तैयारी पक्की कर लें।" to
                "Third trimester. Confirm your place of birth, transport and hospital bag."
    }
    return TimelineItem(
        date = date,
        kind = TimelineKind.WeekMilestone,
        titleHi = titleHi,
        titleEn = titleEn,
        detailHi = detailHi,
        detailEn = detailEn,
        sourceId = "milestone:$week"
    )
}

/** Items today or later, soonest first. */
fun upcoming(items: List<TimelineItem>, today: LocalDate): List<TimelineItem> =
    items.filter { !it.date.isBefore(today) }
        .sortedWith(compareBy({ it.date }, { kindOrder(it.kind) }, { it.sourceId }))

/** Items before today, most recent first. */
fun past(items: List<TimelineItem>, today: LocalDate): List<TimelineItem> =
    items.filter { it.date.isBefore(today) }
        .sortedWith(
            compareByDescending<TimelineItem> { it.date }
                .thenBy { kindOrder(it.kind) }
                .thenBy { it.sourceId }
        )

/** The next item from today onwards, or null if there is none. */
fun nextItem(items: List<TimelineItem>, today: LocalDate): TimelineItem? =
    upcoming(items, today).firstOrNull()
