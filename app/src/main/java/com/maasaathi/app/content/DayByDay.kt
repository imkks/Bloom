package com.maasaathi.app.content

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Bloom — day-by-day pregnancy guide (offline, bundled content only).
 *
 * DRAFT — clinical and language review required before release.
 * Original plain-language content written for this app; no text or assets
 * are taken from any other pregnancy app. Development, body, nutrition and
 * care text is week-anchored and reused from [weekGuides]: it describes
 * the week as a whole, not a medical milestone for each single day, and
 * the UI must say so ("this week's guide").
 *
 * Baby sizes below are approximate, commonly published average values for
 * the week as a whole (early weeks: crown-to-rump length; later weeks:
 * head-to-heel length). They change weekly only — there is no honest
 * precise daily measurement to show. Every pregnancy differs; a size
 * here is not a measurement or a guarantee, and the clinician's or
 * scan's findings always win over this table.
 *
 * Hindi uses the respectful "आप" form. English is the default language;
 * Hindi shows only when the user chose it.
 */

/** First day shown by the day-by-day guide: day 1 is the LMP day. */
const val DAY_BY_DAY_MIN_DAY = 1

/** Last day shown: the end of week 42 (42 * 7). */
const val DAY_BY_DAY_MAX_DAY = 294

/**
 * Approximate average baby size for one week of pregnancy.
 *
 * [lengthCm] is approximate length in centimetres (crown-to-rump in the
 * early weeks, head-to-heel later) and [weightG] approximate weight in
 * grams. Either may be null in the earliest weeks, when the baby is far
 * too small for a meaningful number; [tinyHi]/[tinyEn] then carry a
 * plain-words description instead. Values are rounded averages, never a
 * promise about an individual baby.
 */
data class WeekSizeApprox(
    val week: Int,
    val lengthCm: Double?,
    val weightG: Int?,
    val tinyHi: String = "",
    val tinyEn: String = "",
)

/**
 * Week-anchored size table, weeks 4..42, one entry per week. Lane D:
 * values aligned to the exact parity tables in FruitSize.kt (length
 * weeks 5..42, weight weeks 7..42, week 8 weight 1.3 g rounded to 1 g
 * here); FruitSize.kt remains the precise source for display.
 */
val dayByDaySizes: List<WeekSizeApprox> = listOf(
    WeekSizeApprox(4, null, null,
        "अभी शिशु बहुत ही छोटा है — तिल के दाने से भी छोटा।",
        "Your baby is still tiny — smaller than a sesame seed."),
    WeekSizeApprox(5, 0.3, null,
        "अभी शिशु सरसों के दाने जितना छोटा है।",
        "Your baby is about as small as a mustard seed."),
    WeekSizeApprox(6, 0.5, null,
        "अभी शिशु मूँग के दाने जितना छोटा है।",
        "Your baby is about as small as a moong bean."),
    WeekSizeApprox(7, 1.0, 1,
        "अभी शिशु चने के दाने जितना छोटा है।",
        "Your baby is about as small as a chickpea."),
    WeekSizeApprox(8, 1.6, 1),
    WeekSizeApprox(9, 2.3, 2),
    WeekSizeApprox(10, 3.1, 4),
    WeekSizeApprox(11, 4.1, 8),
    WeekSizeApprox(12, 5.4, 14),
    WeekSizeApprox(13, 7.4, 24),
    WeekSizeApprox(14, 8.7, 44),
    WeekSizeApprox(15, 10.1, 70),
    WeekSizeApprox(16, 11.6, 100),
    WeekSizeApprox(17, 13.0, 142),
    WeekSizeApprox(18, 14.2, 190),
    WeekSizeApprox(19, 15.3, 240),
    // From here the length is head-to-heel, so it reads larger than the
    // crown-to-rump lengths above; it is still only an approximate average.
    WeekSizeApprox(20, 25.6, 300),
    WeekSizeApprox(21, 26.7, 360),
    WeekSizeApprox(22, 27.8, 430),
    WeekSizeApprox(23, 28.8, 500),
    WeekSizeApprox(24, 30.0, 600),
    WeekSizeApprox(25, 34.6, 670),
    WeekSizeApprox(26, 35.6, 760),
    WeekSizeApprox(27, 36.6, 880),
    WeekSizeApprox(28, 37.5, 1100),
    WeekSizeApprox(29, 38.6, 1150),
    WeekSizeApprox(30, 39.9, 1320),
    WeekSizeApprox(31, 41.1, 1500),
    WeekSizeApprox(32, 42.4, 1700),
    WeekSizeApprox(33, 43.8, 2000),
    WeekSizeApprox(34, 45.0, 2150),
    WeekSizeApprox(35, 46.3, 2400),
    WeekSizeApprox(36, 47.4, 2600),
    WeekSizeApprox(37, 48.5, 2900),
    WeekSizeApprox(38, 49.8, 3100),
    WeekSizeApprox(39, 50.6, 3300),
    WeekSizeApprox(40, 51.2, 3500),
    WeekSizeApprox(41, 51.7, 3597),
    WeekSizeApprox(42, 52.6, 3700),
)

/** Approximate size for [week], clamped to the supported 4..42 range. */
fun sizeForWeek(week: Int): WeekSizeApprox =
    dayByDaySizes.first { it.week == week.coerceIn(4, 42) }

/** One original day-by-day tip, in Hindi and English. */
data class DayTip(
    val hi: String,
    val en: String,
)

/**
 * Original tip pools, at least 14 per trimester, keyed by trimester
 * (1, 2, 3). General wellbeing prompts only — not medical advice for an
 * individual pregnancy.
 */
val trimesterTips: Map<Int, List<DayTip>> = mapOf(
    1 to listOf(
        DayTip("जी मिचलाए तो थोड़ी-थोड़ी मात्रा में बार-बार खाएँ; खाली पेट रहने से उल्टी बढ़ सकती है।",
            "If you feel sick, eat small amounts often; an empty stomach can make nausea worse."),
        DayTip("दिन भर थोड़ा-थोड़ा पानी पिएँ, खासकर उल्टी हो रही हो तो।",
            "Sip water through the day, especially if you are vomiting."),
        DayTip("पहली गर्भावस्था जाँच की तारीख़ जल्द लें और अपनी रिपोर्ट एक जगह रखें।",
            "Book your first pregnancy check-up soon and keep your reports together in one place."),
        DayTip("दाई या डॉक्टर की सलाह से फ़ोलिक एसिड नियमित लें।",
            "Take folic acid regularly, as advised by your midwife or doctor."),
        DayTip("थकान आम है — दिन में थोड़ी देर आराम करें और काम बाँटने में संकोच न करें।",
            "Tiredness is common — rest for a while in the day and do not hesitate to share the work."),
        DayTip("फल और सब्ज़ी अच्छी तरह धोकर खाएँ और खाना पूरी तरह पकाकर खाएँ।",
            "Wash fruit and vegetables well, and eat food that is thoroughly cooked."),
        DayTip("कोई नई दवाई या जड़ी-बूटी लेने से पहले दाई या डॉक्टर से पूछें।",
            "Ask your midwife or doctor before taking any new medicine or herbal remedy."),
        DayTip("शराब और धूम्रपान से दूर रहें; छोड़ने में कठिनाई हो तो अपनी दाई से मदद माँगें।",
            "Stay away from alcohol and smoking; if stopping is hard, ask your midwife for help."),
        DayTip("यदि डॉक्टर ने मना न किया हो तो रोज़ हल्की सैर शरीर और मन दोनों के लिए अच्छी है।",
            "Unless advised against it, a gentle daily walk is good for body and mind."),
        DayTip("ढीले, आरामदायक कपड़े पहनें; स्तनों में भारीपन हो तो सहारा देने वाला अंतःवस्त्र मदद करेगा।",
            "Wear loose, comfortable clothes; a supportive bra helps if your breasts feel heavy."),
        DayTip("मन में उठे सवाल एक जगह लिख लें ताकि जाँच पर पूछना न भूलें।",
            "Write your questions down in one place so you remember to ask them at your check-up."),
        DayTip("दाल, चना, सोयाबीन, दूध या दही जैसा प्रोटीन वाला खाना रोज़ के भोजन में रखें।",
            "Include a protein food such as lentils, beans, soy, milk or yoghurt in your daily meals."),
        DayTip("सोने का नियमित समय रखें और सोने से पहले मन शांत करने की आदत बनाएँ।",
            "Keep a regular sleep time and a calming routine before bed."),
        DayTip("किसी अपने को अपनी स्थिति बताएँ ताकि ज़रूरत पर साथ और मदद मिल सके।",
            "Tell someone close about your pregnancy so you have company and help when you need it."),
    ),
    2 to listOf(
        DayTip("लोहे के लिए हरी सब्ज़ी, दाल या तिल खाएँ और साथ में नींबू या संतरा जैसा विटामिन सी वाला खाना लें।",
            "For iron, eat greens, lentils or sesame, with a vitamin C food such as lemon or orange alongside."),
        DayTip("दूध, दही या रागी जैसे कैल्शियम वाले भोजन रोज़ शामिल करें।",
            "Include calcium foods such as milk, yoghurt or ragi every day."),
        DayTip("करवट लेकर सोने की आदत डालें; घुटनों के बीच तकिया रखने से आराम मिलता है।",
            "Get used to sleeping on your side; a pillow between the knees can help you rest."),
        DayTip("आने वाले सप्ताहों में शिशु की हलचल महसूस होने लग सकती है; जाँच पर इसका ज़िक्र करें।",
            "In the coming weeks you may begin to feel your baby move; mention it at your check-up."),
        DayTip("झुककर भारी सामान न उठाएँ; उठाना हो तो घुटने मोड़कर उठाएँ और मदद लें।",
            "Avoid bending to lift heavy things; bend your knees instead and ask for help."),
        DayTip("दाँतों की देखभाल करें — नरम ब्रश से धीरे-धीरे ब्रश करें और मसूड़ों में ख़ून आए तो बताएँ।",
            "Care for your teeth — brush gently with a soft brush and mention any bleeding gums."),
        DayTip("कब्ज़ हो तो रेशेदार खाना और पर्याप्त पानी लें और हल्की सैर करें।",
            "For constipation, eat fibre-rich food, drink enough water and take gentle walks."),
        DayTip("पैरों में सूजन हो तो पैर ऊँचे रखकर आराम करें; अचानक सूजन बढ़े तो दाई को बताएँ।",
            "If your feet swell, rest with them raised; tell your midwife if swelling suddenly increases."),
        DayTip("अगली जाँच और स्कैन की तारीख़ें याद रखें और रिपोर्ट साथ ले जाएँ।",
            "Remember your next check-up and scan dates, and take your reports with you."),
        DayTip("कुछ मिनट शांत बैठकर पेट पर हाथ रखें और शिशु से बात करें या गाना गाएँ।",
            "Sit quietly for a few minutes with a hand on your belly and talk or sing to your baby."),
        DayTip("आरामदायक, समतल जूते पहनें ताकि पीठ और पैरों पर ज़ोर न पड़े।",
            "Wear comfortable flat footwear so your back and feet are not strained."),
        DayTip("प्रसव के बारे में अपने मन की बातें परिवार और दाई से धीरे-धीरे साझा करना शुरू करें।",
            "Begin sharing your thoughts about the birth with your family and midwife."),
        DayTip("ढीले सूती कपड़े पहनें और त्वचा सूखी लगे तो साधारण तेल या क्रीम लगाएँ।",
            "Wear loose cotton clothes and use a plain oil or cream if your skin feels dry."),
        DayTip("घर के काम परिवार में बाँटें; आराम भी गर्भावस्था की देखभाल है।",
            "Share household work with the family; rest is part of pregnancy care too."),
    ),
    3 to listOf(
        DayTip("शिशु की हलचल का अपना सामान्य ढर्रा पहचानें; हलचल कम लगे तो देर न करें, तुरंत जाँच कराएँ।",
            "Learn your baby's usual pattern of movement; if movements reduce, get checked at once without delay."),
        DayTip("अस्पताल का थैला तैयार रखें — अपने और शिशु के कपड़े, रिपोर्ट और ज़रूरी काग़ज़ात समेत।",
            "Keep the hospital bag ready — clothes for you and the baby, reports and important papers."),
        DayTip("प्रसव के लिए अस्पताल, वाहन, चालक और पैसे की योजना परिवार के साथ पक्की कर लें।",
            "Confirm the plan for facility, vehicle, driver and money with your family."),
        DayTip("धीरे-धीरे गहरी साँस लेने का अभ्यास करें; यह प्रसव के समय काम आएगा।",
            "Practise slow, deep breathing; it will help you during labour."),
        DayTip("सीने में जलन हो तो थोड़ा-थोड़ा खाएँ और खाने के तुरंत बाद न लेटें।",
            "For heartburn, eat small amounts and avoid lying down right after eating."),
        DayTip("करवट लेकर सोएँ और घुटनों के बीच तकिया रखें; पीठ के पीछे भी सहारा रखें।",
            "Sleep on your side with a pillow between your knees and support behind your back."),
        DayTip("आपात स्थिति के नंबर — दाई, अस्पताल, वाहन — फ़ोन में और घर में लिखकर रखें।",
            "Keep emergency numbers — midwife, hospital, vehicle — saved in your phone and written at home."),
        DayTip("प्रसव के शुरुआती लक्षण जानें और अस्पताल कब जाना है, यह दाई से पूछकर पक्का करें।",
            "Learn the early signs of labour and confirm with your midwife when to go to hospital."),
        DayTip("तेज़ सिरदर्द, आँखों के सामने धुंधलापन या अचानक सूजन हो तो तुरंत जाँच कराएँ।",
            "Get checked at once for a severe headache, blurred vision or sudden swelling."),
        DayTip("प्रोटीन और लोहे वाला खाना जारी रखें और दी गई गोली नियमित समय पर लें।",
            "Keep eating protein- and iron-rich food and take your prescribed tablet at its regular time."),
        DayTip("शिशु के साफ़ कपड़े और ज़रूरी सामान पहले से तैयार करके रखें।",
            "Prepare clean clothes and essentials for the baby in advance."),
        DayTip("प्रसव के बाद मदद की योजना बनाएँ — कौन साथ रहेगा और खाने की व्यवस्था कौन करेगा।",
            "Plan help for after the birth — who will stay with you and who will arrange food."),
        DayTip("पैर ऊँचे रखकर आराम करें और लंबे समय तक खड़े रहने से बचें।",
            "Rest with your feet raised and avoid standing for long stretches."),
        DayTip("दाई या डॉक्टर से नियमित संपर्क में रहें, खासकर संभावित तारीख़ निकल जाने पर।",
            "Stay in regular contact with your midwife or doctor, especially if your due date passes."),
    ),
)

/** Trimester (1, 2 or 3) for a week of pregnancy: 1–13, 14–27, 28+. */
fun trimesterForWeek(week: Int): Int = when {
    week < 14 -> 1
    week < 28 -> 2
    else -> 3
}

/**
 * Day of pregnancy for [today] given the estimated [dueDate], where the
 * last menstrual period (LMP) is due date minus 280 days and day 1 is the
 * LMP day itself. The result is raw and unclamped: it can be zero or
 * negative before the LMP and greater than [DAY_BY_DAY_MAX_DAY] late in
 * pregnancy. Pass it through [guideForDay] for display, which clamps.
 */
fun dayOfPregnancy(dueDate: LocalDate, today: LocalDate): Int {
    val lmp = dueDate.minusDays(280)
    return (ChronoUnit.DAYS.between(lmp, today) + 1).toInt()
}

/** Calendar date of pregnancy [day] (clamped) given the estimated [dueDate]. */
fun dateForDay(dueDate: LocalDate, day: Int): LocalDate =
    dueDate.minusDays(280).plusDays((day.coerceIn(DAY_BY_DAY_MIN_DAY, DAY_BY_DAY_MAX_DAY) - 1).toLong())

/** Week of pregnancy (1..42) that [day] falls in; day 1..7 is week 1. */
fun weekForDay(day: Int): Int =
    (day.coerceIn(DAY_BY_DAY_MIN_DAY, DAY_BY_DAY_MAX_DAY) - 1) / 7 + 1

/** First day of [week] (clamped to 1..42), for jump-to-week navigation. */
fun firstDayOfWeek(week: Int): Int = (week.coerceIn(1, 42) - 1) * 7 + 1

/** Deterministic tip of the day: same day always gives the same tip. */
fun tipForDay(day: Int): DayTip {
    val clamped = day.coerceIn(DAY_BY_DAY_MIN_DAY, DAY_BY_DAY_MAX_DAY)
    val pool = trimesterTips.getValue(trimesterForWeek(weekForDay(clamped)))
    return pool[(clamped - 1) % pool.size]
}

/**
 * Everything the day-by-day screen shows for one day. [weekGuide] and
 * [size] are week-anchored (the same all week); [tip] and [focus] rotate
 * daily. [contentWeek] is [week] clamped to the 4..42 content range.
 */
data class DayGuide(
    val day: Int,
    val week: Int,
    val dayInWeek: Int,
    val contentWeek: Int,
    val trimester: Int,
    val weekGuide: WeekGuide,
    val size: WeekSizeApprox,
    val tip: DayTip,
    val focus: DailyFocus,
)

/**
 * Guide for pregnancy [day], clamped to
 * [DAY_BY_DAY_MIN_DAY]..[DAY_BY_DAY_MAX_DAY]. Deterministic: the same day
 * always returns an equal guide. Development/body/nutrition/care text
 * comes from the week's [WeekGuide] — it describes this week as a whole,
 * not a milestone for this single day.
 */
fun guideForDay(day: Int): DayGuide {
    val clamped = day.coerceIn(DAY_BY_DAY_MIN_DAY, DAY_BY_DAY_MAX_DAY)
    val week = weekForDay(clamped)
    val contentWeek = week.coerceIn(4, 42)
    return DayGuide(
        day = clamped,
        week = week,
        dayInWeek = (clamped - 1) % 7 + 1,
        contentWeek = contentWeek,
        trimester = trimesterForWeek(week),
        weekGuide = weekGuideFor(contentWeek),
        size = sizeForWeek(contentWeek),
        tip = tipForDay(clamped),
        focus = dailyFocuses[(clamped - 1) % dailyFocuses.size],
    )
}
