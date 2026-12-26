package com.maasaathi.app.content

import com.maasaathi.app.data.PregnancyMath
import java.time.LocalDate

/**
 * Lane D — categorized week-guide cards (parity with the reference's
 * baby/mother category structure, map §3.2/§6.2; all text original).
 *
 * Categories:
 *  - Baby: what baby can do · awesome facts · organs & senses
 *  - Mom: symptoms & body · nutrition · movement & rest · interesting
 *
 * "What baby can do", symptoms and nutrition are the week's own
 * [WeekGuide] text (unique per week, 4..42). Facts/organs/movement/
 * interesting rotate through original band cards (10 bands of ~4 weeks)
 * so every week shows all seven categories without pretending a
 * day-precise milestone. Daily card selection follows the reference's
 * `week_day` keying: one card per (week, day-in-week), category
 * rotating by day; weeks past 40 reuse week 40's set (the reference
 * shows no daily card at 41/42 — Bloom keeps a gentle card instead,
 * documented divergence).
 *
 * DRAFT — clinical and language review required before release.
 * General information only; every pregnancy differs.
 */

enum class CardCategory(val groupHi: String, val groupEn: String, val titleHi: String, val titleEn: String) {
    BabyCanDo("आपका शिशु", "Your baby", "शिशु क्या कर सकता है", "What your baby can do"),
    BabyFacts("आपका शिशु", "Your baby", "कमाल की बातें", "Awesome facts"),
    BabyOrgans("आपका शिशु", "Your baby", "अंग और इंद्रियाँ", "Organs & senses"),
    MomSymptoms("आप", "You", "लक्षण और शरीर", "Symptoms & your body"),
    MomNutrition("आप", "You", "पोषण", "Nutrition"),
    MomMovement("आप", "You", "हलचल और आराम", "Movement & rest"),
    MomInteresting("आप", "You", "दिलचस्प बातें", "Interesting things"),
}

data class WeekCard(
    val id: String,
    val week: Int,
    val category: CardCategory,
    val bodyHi: String,
    val bodyEn: String,
)

/** Band index 0..9 for a week (4-week bands from week 4). */
fun cardBandForWeek(week: Int): Int = ((week.coerceIn(4, 42) - 4) / 4).coerceAtMost(9)

// Original band cards: facts / organs / movement / interesting, EN+HI.
// Index = band (weeks 4-7, 8-11, 12-15, 16-19, 20-23, 24-27, 28-31,
// 32-35, 36-39, 40-42).
private val babyFacts: List<Pair<String, String>> = listOf(
    "शिशु अभी आपकी उँगली के नाखून से भी छोटा है, फिर भी उसकी कोशिकाएँ हर दिन दोगुनी रफ़्तार से बढ़ रही हैं।" to
        "Your baby is smaller than your fingernail right now, yet their cells are multiplying every single day.",
    "इस समय शिशु की पूँछ जैसी शुरुआती बनावट गायब हो चुकी होती है और उँगलियाँ अलग-अलग दिखने लगती हैं।" to
        "By now the early tail-like structure has disappeared and tiny fingers are separating.",
    "शिशु अब अपने अंगूठे को मुँह के पास ला सकता है और चेहरे के भाव बनाने का अभ्यास करता है।" to
        "Your baby can bring a thumb near the mouth and is practising facial movements.",
    "शिशु की त्वचा पर मुलायम रोएँ (लैनुगो) उगते हैं जो उसे गर्म रखते हैं; ज़्यादातर जन्म से पहले झड़ जाते हैं।" to
        "Fine soft hair (lanugo) grows to keep your baby warm; most of it sheds before birth.",
    "शिशु अब निगलने का अभ्यास करता है और हर दिन थोड़ा-थोड़ा एमनियोटिक द्रव पीता है — यह सामान्य है।" to
        "Your baby practises swallowing and sips a little amniotic fluid each day — that is normal.",
    "शिशु की पलकें खुलने लगती हैं और वह रोशनी व अंधेरे का अंतर महसूस कर सकता है।" to
        "Your baby's eyelids begin to open, and they can sense light from dark.",
    "शिशु अब आपकी आवाज़ पहचानने लगता है — जन्म के बाद यही आवाज़ उसे सबसे ज़्यादा शांत करेगी।" to
        "Your baby is learning to recognise your voice — after birth it will be the sound that soothes them most.",
    "शिशु की हड्डियाँ मज़बूत होती जा रही हैं, पर खोपड़ी की हड्डियाँ नरम रहती हैं ताकि जन्म आसान हो।" to
        "Your baby's bones are hardening, but the skull bones stay flexible to make birth easier.",
    "शिशु अब हर दिन लगभग एक नींबू के वज़न जितना बढ़ सकता है — आख़िरी सप्ताहों में बढ़त सबसे तेज़ होती है।" to
        "Your baby may gain about a lemon's weight each day now — growth is fastest in the final weeks.",
    "जन्म के समय शिशु के शरीर में लगभग 300 हड्डियाँ होती हैं; बड़े होने पर कई जुड़कर 206 रह जाती हैं।" to
        "A newborn has about 300 bones; as they grow, many fuse into the adult 206.",
)

private val babyOrgans: List<Pair<String, String>> = listOf(
    "हृदय, मस्तिष्क और रीढ़ की शुरुआती बनावट तैयार हो रही है — इसीलिए शुरुआती सप्ताहों में फ़ोलिक एसिड इतना ज़रूरी है।" to
        "The heart, brain and spine are taking their first shape — which is why folic acid matters so much early on.",
    "सभी मुख्य अंग बन चुके होते हैं और अब वे बढ़ने व काम सीखने के चरण में हैं।" to
        "All the main organs have formed and are now growing and learning their jobs.",
    "गुर्दे पेशाब बनाने लगते हैं और आँतें पेट के अंदर अपनी जगह ले लेती हैं।" to
        "The kidneys start making urine and the intestines settle inside the belly.",
    "कान अपनी जगह पर आ जाते हैं और शिशु तेज़ आवाज़ों पर प्रतिक्रिया दे सकता है।" to
        "The ears move into place and your baby may react to loud sounds.",
    "शिशु के फेफड़ों में हवा की छोटी थैलियाँ बनने लगती हैं; साँस का अभ्यास भी शुरू होता है।" to
        "Tiny air sacs begin forming in the lungs, and breathing practice movements start.",
    "मस्तिष्क तेज़ी से बढ़ता है और शिशु की नींद-जागने की लय बनने लगती है।" to
        "The brain grows quickly and a sleep-wake rhythm begins to form.",
    "आँखें झपक सकती हैं और शिशु रोशनी की ओर मुड़ सकता है; फेफड़े और परिपक्व होते हैं।" to
        "The eyes can blink and your baby may turn towards light; the lungs keep maturing.",
    "शिशु की पकड़ मज़बूत होती है और वह अपने शरीर का तापमान संभालने का अभ्यास करता है।" to
        "Your baby's grip strengthens and they practise regulating their own temperature.",
    "फेफड़े लगभग तैयार हैं और शिशु जन्म के बाद साँस लेने के लिए अभ्यास जारी रखता है।" to
        "The lungs are nearly ready, and your baby keeps practising for the first breath.",
    "सभी अंग काम के लिए तैयार हैं; अब शिशु बस वज़न बढ़ाकर जन्म का इंतज़ार करता है।" to
        "Every organ is ready for work; now your baby simply gains weight and waits for birth.",
)

private val momMovement: List<Pair<String, String>> = listOf(
    "थकान ज़्यादा हो तो आराम करें। हल्की सैर और घर के हल्के काम, यदि डॉक्टर ने मना न किया हो, ठीक हैं।" to
        "Rest when tiredness hits. Gentle walks and light housework are fine unless your clinician advised otherwise.",
    "जी मिचलाने पर छोटे-छोटे भोजन लें और उठते समय धीरे-धीरे उठें ताकि चक्कर न आए।" to
        "Eat small, frequent meals for nausea, and get up slowly to avoid dizziness.",
    "ऊर्जा लौटने पर रोज़ 20-30 मिनट की सैर या हल्का व्यायाम अच्छा लगता है, यदि सलाह के विरुद्ध न हो।" to
        "As energy returns, a daily 20-30 minute walk or gentle exercise feels good, unless advised against.",
    "पेल्विक फ़्लोर के हल्के व्यायाम शुरू करने का अच्छा समय है; सही तरीका दाई से पूछ लें।" to
        "A good time to start gentle pelvic-floor exercises; ask your midwife for the right technique.",
    "पीठ दर्द से बचने के लिए बैठते समय सहारा लें और भारी सामान झुककर न उठाएँ।" to
        "Support your back when sitting and avoid bending to lift heavy things.",
    "करवट लेकर सोना अक्सर आरामदायक होता है; घुटनों के बीच तकिया रखने से मदद मिलती है।" to
        "Sleeping on your side is often most comfortable; a pillow between the knees helps.",
    "पैरों की सूजन के लिए पैर ऊँचे रखकर आराम करें और लंबे समय तक खड़े रहने से बचें।" to
        "Rest with feet raised for swollen ankles and avoid standing for long stretches.",
    "साँस फूलने पर धीरे-धीरे काम करें और बीच-बीच में बैठकर आराम करें — यह सामान्य है।" to
        "Work slowly and sit to rest often if you feel breathless — that is common now.",
    "हल्की सैर और सीढ़ियाँ, यदि आरामदायक हों, प्रसव की तैयारी में मदद कर सकती हैं।" to
        "Gentle walks and stairs, if comfortable, can help you prepare for labour.",
    "आराम सबसे ज़रूरी है। हल्की हलचल जारी रखें, पर शरीर के संकेत सुनें और ज़बरदस्ती न करें।" to
        "Rest matters most now. Keep moving gently, listen to your body, and never force it.",
)

private val momInteresting: List<Pair<String, String>> = listOf(
    "गर्भावस्था की गिनती आख़िरी माहवारी के पहले दिन से होती है — इसीलिए शुरुआती सप्ताहों में शिशु अभी बना भी नहीं होता।" to
        "Pregnancy is counted from the first day of your last period — so in the earliest weeks the baby has not even formed yet.",
    "पहली तिमाही के अंत तक गर्भपात का ख़तरा काफ़ी घट जाता है; कई लोग तभी परिवार को बताते हैं।" to
        "After the first trimester the risk of miscarriage drops a lot; many people share the news then.",
    "आपका गर्भाशय अब श्रोणि से ऊपर उठकर पेट में महसूस होने लगता है।" to
        "Your uterus has risen out of the pelvis and can be felt in your belly.",
    "कई माताओं को पहली हलचल तितली के पंख जैसी लगती है — 'क्विकनिंग' कहलाती है।" to
        "Many mothers describe the first movements as butterfly wings — called 'quickening'.",
    "आधी गर्भावस्था पूरी! इस समय की स्कैन में शिशु के अंग विस्तार से देखे जाते हैं।" to
        "Halfway there! The mid-pregnancy scan looks at your baby's organs in detail.",
    "आपके शरीर में ख़ून की मात्रा गर्भावस्था से पहले की तुलना में काफ़ी बढ़ चुकी होती है।" to
        "The amount of blood in your body has increased a lot compared with before pregnancy.",
    "तीसरी तिमाही शुरू — शिशु की हलचल का अपना ढर्रा बन जाता है; उसे पहचानना उपयोगी है।" to
        "The third trimester begins — your baby's movements settle into a pattern worth knowing.",
    "शिशु अब ज़्यादातर सिर नीचे की ओर मुड़ चुका होता है; दाई जाँच में स्थिति बताएँगी।" to
        "Your baby has usually turned head-down by now; your midwife will confirm the position.",
    "37 सप्ताह के बाद शिशु 'पूर्ण अवधि' के करीब माना जाता है; हर अतिरिक्त दिन उसे मज़बूत बनाता है।" to
        "After 37 weeks your baby is near full term; every extra day inside helps them grow stronger.",
    "केवल लगभग 1 में 20 शिशु ठीक संभावित तारीख़ पर जन्म लेते हैं — तारीख़ एक अनुमान है, वादा नहीं।" to
        "Only about 1 in 20 babies arrive on the exact due date — it is an estimate, not a promise.",
)

/** All seven categorized cards for [week] (clamped 4..42). */
fun weekCardsFor(week: Int): List<WeekCard> {
    val w = week.coerceIn(4, 42)
    val guide = weekGuideFor(w)
    val band = cardBandForWeek(w)
    fun card(cat: CardCategory, body: Pair<String, String>) =
        WeekCard(id = "w${w}_${cat.name}", week = w, category = cat, bodyHi = body.first, bodyEn = body.second)
    return listOf(
        card(CardCategory.BabyCanDo, guide.babyHi to guide.babyEn),
        card(CardCategory.BabyFacts, babyFacts[band]),
        card(CardCategory.BabyOrgans, babyOrgans[band]),
        card(CardCategory.MomSymptoms, guide.bodyHi to guide.bodyEn),
        card(CardCategory.MomNutrition, guide.nutritionHi to guide.nutritionEn),
        card(CardCategory.MomMovement, momMovement[band]),
        card(CardCategory.MomInteresting, momInteresting[band]),
    )
}

/**
 * The daily card for a `week_day` key: category rotates by day-in-week
 * (0..6) across the seven categories, so each day of the week surfaces a
 * different lens. Week is clamped to 4..40 for daily selection.
 */
fun dailyCardFor(week: Int, dayInWeek: Int): WeekCard {
    val w = week.coerceIn(4, 40)
    val day = ((dayInWeek % 7) + 7) % 7
    val cards = weekCardsFor(w)
    val picked = cards[day % cards.size]
    return picked.copy(id = "daily_w${w}_d${day}_${picked.category.name}")
}

/** Daily card for [today] given the estimated due date. */
fun dailyCardForDate(dueDate: LocalDate, today: LocalDate): WeekCard {
    val (completedWeeks, extraDays) = PregnancyMath.gestationalAge(dueDate, today)
    return dailyCardFor(completedWeeks + 1, extraDays)
}

/** SavedTopic id under which a liked/saved card is stored. */
fun cardSaveId(card: WeekCard): String = "card:" + card.id

/** Plain-text share body for a card (user-initiated share only). */
fun cardShareText(card: WeekCard, hindi: Boolean): String {
    val title = if (hindi) card.category.titleHi else card.category.titleEn
    val body = if (hindi) card.bodyHi else card.bodyEn
    val weekWord = if (hindi) "सप्ताह ${card.week}" else "Week ${card.week}"
    val via = if (hindi) "— Bloom से साझा किया गया" else "— shared from Bloom"
    return "$weekWord · $title\n$body\n$via"
}
