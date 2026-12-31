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

/**
 * Rich Milestone Timeline V2: named biological, scan, test, and preparation
 * milestones across weeks 4..40 (additive to [buildTimeline] so existing
 * schedule contracts stay intact).
 */
enum class MilestoneCategory(val key: String, val labelHi: String, val labelEn: String) {
    Baby("baby", "शिशु विकास", "Baby"),
    Care("care", "जाँच व स्कैन", "Scans & tests"),
    Prepare("prepare", "तैयारी", "Preparation"),
}

data class NamedMilestone(
    val week: Int,
    val category: MilestoneCategory,
    val titleHi: String,
    val titleEn: String,
    val detailHi: String,
    val detailEn: String,
)

val namedPregnancyMilestones: List<NamedMilestone> = listOf(
    NamedMilestone(5, MilestoneCategory.Care, "पहली जाँच बुक करें", "Book your first appointment", "गर्भावस्था की पुष्टि और शुरुआती ख़ून जाँच के लिए समय लें।", "Confirm pregnancy and plan early blood tests with your midwife or doctor."),
    NamedMilestone(6, MilestoneCategory.Baby, "शिशु का दिल धड़कना शुरू", "Baby's heart begins beating", "नन्हा दिल तेज़ और नियमित लय में धड़कने लगता है।", "The tiny heart tube starts its rapid, steady beat."),
    NamedMilestone(8, MilestoneCategory.Baby, "उँगलियाँ व चेहरे के आकार", "Fingers and facial features form", "नन्ही पलकें, होंठ और उँगलियों की धारियाँ उभरने लगती हैं।", "Tiny eyelids, lips, and finger ridges begin taking shape."),
    NamedMilestone(10, MilestoneCategory.Baby, "मुख्य अंग तैयार", "All major organs formed", "भ्रूण अब भ्रूण से फ़ीटस चरण में प्रवेश करता है।", "Baby moves from embryo to fetus as major organs settle in place."),
    NamedMilestone(12, MilestoneCategory.Care, "डेटिंग अल्ट्रासाउंड विंडो", "Dating scan window (11–14 wks)", "संभावित प्रसव तारीख़ पक्की करने का सामान्य समय।", "Usual window to confirm estimated due date and early development."),
    NamedMilestone(14, MilestoneCategory.Baby, "दूसरी तिमाही की शुरुआत", "Second trimester begins", "कई महिलाओं में सुबह की थकान व जी मिचलाना हल्का होने लगता है।", "Energy often begins lifting as baby grows steadily."),
    NamedMilestone(16, MilestoneCategory.Baby, "सुनने की तैयारी", "Tiny ear bones firm up", "आने वाले हफ़्तों में शिशु आपकी आवाज़ सुनने के लिए तैयार होता है।", "Inner-ear structures mature ahead of hearing your voice."),
    NamedMilestone(18, MilestoneCategory.Baby, "पहली हल्की हलचल", "First flutters may begin", "सप्ताह 16–24 के बीच कई माताएँ पहली फड़फड़ाहट महसूस करती हैं।", "Many parents feel first subtle movements between weeks 16 and 24."),
    NamedMilestone(20, MilestoneCategory.Care, "एनोमली (मध्य-गर्भावस्था) स्कैन", "Mid-pregnancy anomaly scan", "शिशु के अंगों, विकास और प्लेसेंटा स्थिति की विस्तृत जाँच।", "Detailed check of baby's growth, anatomy, and placenta position."),
    NamedMilestone(20, MilestoneCategory.Baby, "आधा सफ़र पूरा!", "Halfway milestone!", "अब अधिक ऊर्जा शिशु का वज़न और लंबाई बढ़ाने में लगती है।", "You are halfway there — baby focuses on steady weight gain."),
    NamedMilestone(24, MilestoneCategory.Care, "ब्लड शुगर (ग्लूकोज़) जाँच विंडो", "Glucose screening window (24–28 wks)", "गर्भकालीन शुगर और हीमोग्लोबिन जाँच का सामान्य समय।", "Common window for gestational diabetes and haemoglobin checks."),
    NamedMilestone(26, MilestoneCategory.Baby, "आँखें खुलनी शुरू", "Eyelids begin opening", "शिशु पलकें झपकाना और आवाज़ों पर प्रतिक्रिया देना शुरू करता है।", "Baby begins opening eyelids and reacting to familiar sounds."),
    NamedMilestone(28, MilestoneCategory.Baby, "तीसरी तिमाही की शुरुआत", "Third trimester begins", "रोज़ की हलचल का पैटर्न पहचानें — कमी लगे तो तुरंत दिखाएँ।", "Notice baby's daily movement rhythm — always report a decrease."),
    NamedMilestone(28, MilestoneCategory.Care, "टीके और Rh जाँच", "Third-trimester vaccines & blood check", "सलाह के अनुसार Tdap/टिटनेस और Rh-नेगेटिव जाँच।", "Discuss recommended vaccines (e.g. whooping cough) and blood checks."),
    NamedMilestone(30, MilestoneCategory.Prepare, "जन्म योजना पर चर्चा", "Review your birth plan", "साथी के साथ अपनी जन्म इच्छाएँ देखें और अस्पताल रास्ता पक्का करें।", "Share your birth wishes with your partner and confirm hospital transport."),
    NamedMilestone(32, MilestoneCategory.Prepare, "अस्पताल बैग पैक करना शुरू करें", "Start packing hospital bags", "माँ, शिशु, साथी और काग़ज़ात के बैग तैयार करना शुरू करें।", "Begin packing Mum, Baby, Partner, and Documents bags."),
    NamedMilestone(34, MilestoneCategory.Care, "अंतिम चरण की जाँच", "Late-pregnancy check-up", "डॉक्टर के साथ जन्म योजना और प्रसव संकेतों पर बात करें।", "Discuss your birth plan and when to head to hospital."),
    NamedMilestone(36, MilestoneCategory.Baby, "सिर नीचे आने का समय", "Checking head-down position", "अधिकतर शिशु इस समय तक जन्म के लिए सिर नीचे कर लेते हैं।", "Most babies settle head-down in preparation for arrival."),
    NamedMilestone(36, MilestoneCategory.Prepare, "अस्पताल बैग और काग़ज़ात तैयार", "Bags & documents ready by the door", "सभी रिपोर्टें, पहचान पत्र और आपातकालीन नंबर एक साथ रखें।", "Keep maternity notes, IDs, and emergency card ready to grab."),
    NamedMilestone(37, MilestoneCategory.Baby, "प्रारंभिक पूर्ण अवधि (Early term)", "Early term reached", "प्रमुख अंग परिपक्व हो चुके हैं — शिशु जल्द मिलने को तैयार है।", "Major organs are mature and ready for life outside."),
    NamedMilestone(39, MilestoneCategory.Baby, "पूर्ण अवधि (Full term)", "Full term reached", "आराम करें, पानी पिएँ और अपने शरीर के संकेतों पर ध्यान दें।", "Rest deeply, stay hydrated, and stay in touch with your care team."),
    NamedMilestone(40, MilestoneCategory.Care, "संभावित प्रसव तारीख़", "Estimated due date", "केवल अनुमान है — यदि तारीख़ निकल जाए तो दाई या डॉक्टर के संपर्क में रहें।", "Only an estimate — stay in close touch with your midwife or doctor if past due."),
)

fun buildNamedMilestonesForTimeline(dueDate: LocalDate?): List<TimelineItem> {
    if (dueDate == null) return emptyList()
    val lmp = PregnancyMath.lmpFromDueDate(dueDate)
    return namedPregnancyMilestones.mapIndexed { idx, m ->
        TimelineItem(
            date = lmp.plusWeeks(m.week.toLong()),
            kind = when (m.category) {
                MilestoneCategory.Care -> TimelineKind.Scan
                else -> TimelineKind.WeekMilestone
            },
            titleHi = "सप्ताह ${m.week}: ${m.titleHi}",
            titleEn = "Week ${m.week}: ${m.titleEn}",
            detailHi = m.detailHi,
            detailEn = m.detailEn,
            sourceId = "v2milestone:${m.week}:${m.category.key}:$idx",
        )
    }
}
