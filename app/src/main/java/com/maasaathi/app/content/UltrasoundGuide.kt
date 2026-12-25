package com.maasaathi.app.content

import java.time.LocalDate

/**
 * Bloom — ultrasound (scan) guide and tracker helpers.
 *
 * DRAFT — clinical review required before release.
 * Original plain-language content written for this app. General information
 * only: which scans are offered, and when, varies by place and by each
 * pregnancy. The local protocol and the advice of the mother's own midwife
 * or doctor always win over the typical windows below.
 *
 * Safety: scans in Bloom are about the health of the mother and baby.
 * Bloom does not record or predict the baby's sex, and nothing here is a
 * way to find it out. Local rules about scans must be followed.
 *
 * Pure Kotlin (java.time only) so the schedule math is unit-testable and
 * reusable from the timeline. No Android or Room types here: callers pass
 * plain dates extracted from records.
 */

/** One scan kind the tracker can record. [key] is what is stored in Room. */
data class ScanKindLabel(
    val key: String,
    /** Full name shown on records and in the guide. */
    val titleHi: String,
    val titleEn: String,
    /** Short name that fits on a selection chip. */
    val shortHi: String,
    val shortEn: String,
)

/** Every storable scan kind, in the order chips should show them. */
val ultrasoundScanKinds: List<ScanKindLabel> = listOf(
    ScanKindLabel(
        key = "dating",
        titleHi = "शुरुआती / तारीख़ वाला स्कैन",
        titleEn = "Early / dating scan",
        shortHi = "शुरुआती",
        shortEn = "Early",
    ),
    ScanKindLabel(
        key = "nt",
        titleHi = "NT स्कैन (गर्दन के पीछे की परत)",
        titleEn = "NT scan (fluid at the back of the neck)",
        shortHi = "NT",
        shortEn = "NT",
    ),
    ScanKindLabel(
        key = "anomaly",
        titleHi = "विस्तृत स्कैन (शरीर की बनावट)",
        titleEn = "Detailed / anomaly scan",
        shortHi = "विस्तृत",
        shortEn = "Detailed",
    ),
    ScanKindLabel(
        key = "growth",
        titleHi = "वृद्धि स्कैन (शिशु का आकार)",
        titleEn = "Growth scan",
        shortHi = "वृद्धि",
        shortEn = "Growth",
    ),
    ScanKindLabel(
        key = "late",
        titleHi = "अंतिम समय का स्कैन",
        titleEn = "Late / term scan",
        shortHi = "अंतिम",
        shortEn = "Late",
    ),
    ScanKindLabel(
        key = "other",
        titleHi = "कोई और स्कैन",
        titleEn = "Other scan",
        shortHi = "और",
        shortEn = "Other",
    ),
)

/**
 * Full (Hindi, English) label for a stored scan-kind [key].
 * Unknown keys fall back to "other" so old or future data still displays.
 */
fun scanKindLabel(key: String): Pair<String, String> {
    val found = ultrasoundScanKinds.firstOrNull { it.key == key }
        ?: ultrasoundScanKinds.last()
    return found.titleHi to found.titleEn
}

/** One typical scan in the schedule guide. */
data class UltrasoundScanInfo(
    /** Matches the stored scanKind key. */
    val key: String,
    val titleHi: String,
    val titleEn: String,
    /** Typical timing in words, e.g. "About 11–14 weeks". */
    val windowHi: String,
    val windowEn: String,
    /** What the scan is for, in plain language. */
    val purposeHi: String,
    val purposeEn: String,
    /** One practical preparation tip. */
    val prepHi: String,
    val prepEn: String,
    /** Window start as gestational age in days (weeks * 7 + days). */
    val windowStartGestationalDays: Int,
    /** Window end (inclusive) as gestational age in days. */
    val windowEndGestationalDays: Int,
)

/**
 * Typical scan schedule. Windows are guidance only: not every scan is
 * offered everywhere, and extra or fewer scans can both be normal.
 */
val ultrasoundSchedule: List<UltrasoundScanInfo> = listOf(
    UltrasoundScanInfo(
        key = "dating",
        titleHi = "शुरुआती / तारीख़ वाला स्कैन",
        titleEn = "Early / dating scan",
        windowHi = "आमतौर पर शुरुआती हफ़्तों में, लगभग 6–10 सप्ताह",
        windowEn = "Usually in the first weeks, often around 6–10 weeks",
        purposeHi = "यह स्कैन देखता है कि गर्भावस्था गर्भाशय में है और कितने सप्ताह की है। " +
            "इससे संभावित प्रसव तारीख़ का अंदाज़ा ठीक करने में मदद मिलती है, ख़ासकर जब " +
            "आख़िरी माहवारी की तारीख़ याद न हो। बहुत शुरुआती स्कैन में सब कुछ साफ़ न दिखे, " +
            "तो कुछ दिन बाद फिर बुलाया जा सकता है — यह आम बात है।",
        purposeEn = "This scan checks that the pregnancy is in the womb and how many " +
            "weeks along it is. It helps refine the estimated due date, especially if " +
            "the last period date is not known. If a very early scan is not clear yet, " +
            "you may be asked to come back in a few days — that is common.",
        prepHi = "अपने गर्भावस्था नोट्स साथ ले जाएँ। केंद्र से पूछ लें कि पेशाब रोककर आना है या नहीं, " +
            "क्योंकि शुरुआती स्कैन में कभी-कभी भरा मूत्राशय तस्वीर साफ़ करता है।",
        prepEn = "Bring your pregnancy notes. Ask the centre whether you should come " +
            "with a full bladder, as that sometimes makes an early scan clearer.",
        windowStartGestationalDays = 6 * 7,
        windowEndGestationalDays = 9 * 7 + 6,
    ),
    UltrasoundScanInfo(
        key = "nt",
        titleHi = "NT स्कैन (गर्दन के पीछे की परत)",
        titleEn = "NT scan (fluid at the back of the neck)",
        windowHi = "लगभग 11–14 सप्ताह",
        windowEn = "About 11–14 weeks",
        purposeHi = "इस स्कैन में शिशु की गर्दन के पीछे की पतली तरल परत नापी जाती है। " +
            "कभी-कभी साथ में ख़ून की जाँच भी होती है। यह कुछ स्थितियों की संभावना का " +
            "अंदाज़ा देने वाली जाँच है, पक्का जवाब नहीं। परिणाम का मतलब आपकी दाई या " +
            "डॉक्टर समझाएँगे और ज़रूरत हो तो आगे की जाँच के बारे में बताएँगे।",
        purposeEn = "This scan measures the thin layer of fluid at the back of the " +
            "baby's neck, sometimes together with a blood test. It estimates the " +
            "chance of some conditions; it is not a definite answer. Your midwife " +
            "or doctor will explain what the result means and whether any further " +
            "test is offered.",
        prepHi = "यह स्कैन समय पर होना ज़रूरी है, क्योंकि परत सिर्फ़ इन्हीं हफ़्तों में नापी " +
            "जा सकती है। तारीख़ मिलते ही नोट कर लें और पिछली रिपोर्ट साथ ले जाएँ।",
        prepEn = "Timing matters for this scan, because the fluid can only be " +
            "measured in these weeks. Note the date as soon as you get it and " +
            "bring any earlier report with you.",
        windowStartGestationalDays = 11 * 7,
        windowEndGestationalDays = 13 * 7 + 6,
    ),
    UltrasoundScanInfo(
        key = "anomaly",
        titleHi = "विस्तृत स्कैन (शरीर की बनावट)",
        titleEn = "Detailed / anomaly scan",
        windowHi = "लगभग 18–22 सप्ताह",
        windowEn = "About 18–22 weeks",
        purposeHi = "यह लंबा और बारीक स्कैन है जिसमें शिशु के अंग, हड्डियाँ, दिल, " +
            "नाल (प्लेसेंटा) और आसपास का पानी देखा जाता है। इससे कई बनावट संबंधी " +
            "समस्याएँ समय पर पता चल सकती हैं, पर हर समस्या स्कैन में नहीं दिखती। " +
            "शिशु की स्थिति के कारण कभी-कभी दोबारा बुलाया जाता है।",
        purposeEn = "This is a longer, detailed scan that looks at the baby's " +
            "organs, bones and heart, the placenta and the fluid around the baby. " +
            "It can find many structural problems in good time, but not everything " +
            "can be seen on a scan. Sometimes you are asked to return because of " +
            "the baby's position.",
        prepHi = "इसके लिए थोड़ा अधिक समय रखकर जाएँ और ढीले, आरामदायक कपड़े पहनें। " +
            "खाना सामान्य रूप से खा सकती हैं, जब तक केंद्र कुछ और न कहे।",
        prepEn = "Allow extra time for this appointment and wear loose, " +
            "comfortable clothes. You can usually eat normally unless the centre " +
            "tells you otherwise.",
        windowStartGestationalDays = 18 * 7,
        windowEndGestationalDays = 22 * 7 + 6,
    ),
    UltrasoundScanInfo(
        key = "growth",
        titleHi = "वृद्धि स्कैन (शिशु का आकार)",
        titleEn = "Growth scan",
        windowHi = "तीसरी तिमाही में, अक्सर लगभग 28–34 सप्ताह, यदि सलाह दी जाए",
        windowEn = "In the third trimester, often around 28–34 weeks, if advised",
        purposeHi = "इस स्कैन में शिशु का आकार नापकर देखा जाता है कि वृद्धि ठीक गति से " +
            "हो रही है या नहीं। साथ में पानी की मात्रा, नाल और शिशु की स्थिति भी देखी " +
            "जा सकती है। हर गर्भावस्था में यह स्कैन ज़रूरी नहीं होता; दाई या डॉक्टर " +
            "ज़रूरत के हिसाब से सलाह देते हैं।",
        purposeEn = "This scan measures the baby's size to see whether growth is " +
            "keeping a healthy pace. The fluid, placenta and the baby's position " +
            "may also be checked. Not every pregnancy needs this scan; your " +
            "midwife or doctor advises it when there is a reason.",
        prepHi = "पिछली रिपोर्टें साथ ले जाएँ, ताकि आकार की तुलना पहले के नाप से हो सके। " +
            "रिपोर्ट में लिखे नाप आप यहाँ नोट कर सकती हैं।",
        prepEn = "Bring your earlier reports so the new measurements can be " +
            "compared with the old ones. You can note the measurements from the " +
            "report here in Bloom.",
        windowStartGestationalDays = 28 * 7,
        windowEndGestationalDays = 34 * 7 + 6,
    ),
    UltrasoundScanInfo(
        key = "late",
        titleHi = "अंतिम समय का स्कैन",
        titleEn = "Late / term scan",
        windowHi = "लगभग 36 सप्ताह के बाद, केवल यदि सलाह दी जाए",
        windowEn = "From about 36 weeks, only if advised",
        purposeHi = "प्रसव के नज़दीक कभी-कभी शिशु की स्थिति (सिर नीचे है या नहीं), " +
            "आकार और पानी की मात्रा देखने के लिए स्कैन की सलाह दी जाती है। इससे " +
            "प्रसव की योजना बनाने में मदद मिलती है। यह स्कैन हर किसी के लिए नहीं होता।",
        purposeEn = "Near the end of pregnancy a scan is sometimes advised to " +
            "check the baby's position (for example, whether the head is down), " +
            "size and fluid. This helps plan the birth. It is not needed for " +
            "everyone.",
        prepHi = "अपने गर्भावस्था नोट्स और सारी रिपोर्टें साथ रखें, ताकि प्रसव की योजना " +
            "पर उसी समय बात हो सके।",
        prepEn = "Keep your pregnancy notes and all reports with you, so the " +
            "birth plan can be discussed at the same visit.",
        windowStartGestationalDays = 36 * 7,
        windowEndGestationalDays = 40 * 7 + 6,
    ),
)

/** Safety copy shown with the guide. (Hindi, English) */
val ultrasoundSafetyNote: Pair<String, String> =
    ("स्कैन माँ और शिशु की सेहत के लिए होता है। Bloom शिशु का लिंग न दर्ज करता है, " +
        "न उसका अंदाज़ा लगाता है। कौन-सा स्कैन कब होगा, यह स्थानीय नियम और आपकी दाई " +
        "या डॉक्टर की सलाह से तय होता है — वही सबसे ऊपर है।") to
        ("Scans are for the health of the mother and baby. Bloom does not record " +
            "or predict the baby's sex. Which scans happen, and when, is decided " +
            "by local protocol and your midwife's or doctor's advice — that " +
            "always comes first.")

/** Draft / not-medical-advice disclaimer. (Hindi, English) */
val ultrasoundDisclaimer: Pair<String, String> =
    ("यह सामान्य जानकारी है, चिकित्सा सलाह नहीं, और अभी समीक्षा के लिए प्रारूप है। " +
        "अपनी रिपोर्ट का मतलब अपनी दाई या डॉक्टर से पूछें। कोई तकलीफ़ हो तो स्कैन की " +
        "तारीख़ का इंतज़ार न करें; तुरंत संपर्क करें।") to
        ("This is general information, not medical advice, and is a draft " +
            "awaiting clinical review. Ask your midwife or doctor what your " +
            "report means. If you have any problem, do not wait for a scan " +
            "date; get in touch at once.")

/** A suggested calendar window for one schedule item. */
data class SuggestedScanWindow(
    val info: UltrasoundScanInfo,
    val start: LocalDate,
    val end: LocalDate,
)

/**
 * Suggested calendar dates for [info] from the estimated [dueDate].
 * Gestational age counts from 280 days before the due date, matching
 * PregnancyMath. The due date is an estimate, so these dates are too.
 */
fun suggestedScanWindow(info: UltrasoundScanInfo, dueDate: LocalDate): SuggestedScanWindow {
    val lmp = dueDate.minusDays(280)
    return SuggestedScanWindow(
        info = info,
        start = lmp.plusDays(info.windowStartGestationalDays.toLong()),
        end = lmp.plusDays(info.windowEndGestationalDays.toLong()),
    )
}

/** Suggested windows for the whole schedule, in schedule order. */
fun suggestedScanWindows(dueDate: LocalDate): List<SuggestedScanWindow> =
    ultrasoundSchedule.map { suggestedScanWindow(it, dueDate) }

/** The next scan worth surfacing, e.g. on the timeline. */
data class UpcomingScan(
    val date: LocalDate,
    /** Scan-kind key when known; null for a clinician-set next date. */
    val kindKey: String?,
    /** True when [date] came from a record's next-scan date. */
    val fromRecord: Boolean,
)

/**
 * Next upcoming scan for reminders/timeline reuse.
 *
 * A clinician-set next date recorded by the mother always wins: the
 * earliest [recordedNextDates] on or after [today] is returned as-is.
 * Otherwise, if [dueDate] is known, the earliest schedule window that has
 * not yet ended (skipping kinds in [completedKinds]) is suggested, dated
 * at its window start — or [today] if the window is already open.
 * Returns null when nothing is upcoming.
 */
fun nextUpcomingScan(
    recordedNextDates: Collection<LocalDate?>,
    dueDate: LocalDate?,
    today: LocalDate,
    completedKinds: Set<String> = emptySet(),
): UpcomingScan? {
    val recorded = recordedNextDates.filterNotNull()
        .filter { !it.isBefore(today) }
        .minOrNull()
    if (recorded != null) {
        return UpcomingScan(date = recorded, kindKey = null, fromRecord = true)
    }
    if (dueDate == null) return null
    val next = suggestedScanWindows(dueDate).firstOrNull { window ->
        window.info.key !in completedKinds && !window.end.isBefore(today)
    } ?: return null
    return UpcomingScan(
        date = if (next.start.isBefore(today)) today else next.start,
        kindKey = next.info.key,
        fromRecord = false,
    )
}
