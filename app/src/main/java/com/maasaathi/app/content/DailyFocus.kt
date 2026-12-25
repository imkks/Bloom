package com.maasaathi.app.content

import com.maasaathi.app.data.PregnancyMath
import java.time.LocalDate

/**
 * Bloom — a small original "today" note that rotates by gestational day,
 * so the app has day-by-day texture offline without pretending each day
 * brings a medical milestone. General wellbeing prompts only.
 *
 * DRAFT — clinical and language review required before release.
 */
data class DailyFocus(
    val titleHi: String,
    val titleEn: String,
    val bodyHi: String,
    val bodyEn: String,
)

val dailyFocuses: List<DailyFocus> = listOf(
    DailyFocus("आज पानी का ध्यान रखें", "Mind your water today",
        "दिन भर थोड़ा-थोड़ा पानी पिएँ। पेशाब हल्का पीला रहे तो आमतौर पर पानी पर्याप्त है।",
        "Sip water through the day. Pale-yellow urine usually means you are drinking enough."),
    DailyFocus("आज हल्की सैर करें", "Take a gentle walk today",
        "यदि डॉक्टर ने मना न किया हो तो 15-20 मिनट की हल्की सैर शरीर और मन दोनों को अच्छा लगेगा।",
        "Unless advised against it, a gentle 15-20 minute walk is good for body and mind."),
    DailyFocus("आज प्रोटीन वाला खाना चुनें", "Choose a protein food today",
        "दाल, चना, सोयाबीन, दूध, दही या अंडा — किसी एक को आज के भोजन में ज़रूर शामिल करें।",
        "Include one protein food today — lentils, beans, soy, milk, yoghurt or egg."),
    DailyFocus("आज आराम को समय दें", "Make time to rest today",
        "दिन में थोड़ी देर पैर ऊँचे रखकर लेटें। आराम भी गर्भावस्था की देखभाल है।",
        "Lie down for a while with feet raised. Rest is part of pregnancy care too."),
    DailyFocus("आज शिशु से बात करें", "Talk to your baby today",
        "कुछ मिनट शांत बैठकर पेट पर हाथ रखें और शिशु से बात करें या गाना गाएँ।",
        "Sit quietly for a few minutes, hand on your belly, and talk or sing to your baby."),
    DailyFocus("आज हरी सब्ज़ी खाएँ", "Eat leafy greens today",
        "हरी पत्तेदार सब्ज़ी लोहे और फ़ोलेट का अच्छा स्रोत है। साथ में नींबू या संतरा लें।",
        "Leafy greens are a good source of iron and folate. Add lemon or citrus alongside."),
    DailyFocus("आज अपनी जाँच की तारीख़ देखें", "Check your next visit date",
        "अगली जाँच कब है, यह देख लें और सवाल मन में हों तो लिख लें।",
        "Look at when your next check-up is, and write down any questions you have."),
    DailyFocus("आज फल खाएँ", "Eat a fruit today",
        "मौसमी फल धोकर खाएँ। फल से रेशा, पानी और विटामिन मिलते हैं।",
        "Wash and eat a seasonal fruit for fibre, fluid and vitamins."),
    DailyFocus("आज पीठ का ध्यान रखें", "Care for your back today",
        "झुककर भारी सामान न उठाएँ। बैठते समय पीठ के पीछे सहारा रखें।",
        "Avoid bending to lift heavy things. Support your back when sitting."),
    DailyFocus("आज किसी अपने से बात करें", "Talk to someone close today",
        "मन की बात साझा करने से चिंता हल्की होती है। साथी, परिवार या दोस्त से बात करें।",
        "Sharing feelings lightens worry. Talk with your partner, family or a friend."),
    DailyFocus("आज गोली का समय याद रखें", "Remember your tablet today",
        "दाई या डॉक्टर की दी गोली नियमित समय पर लें। चाय-कॉफ़ी गोली के साथ न लें।",
        "Take your prescribed tablet at its regular time, not with tea or coffee."),
    DailyFocus("आज तैयारी का एक छोटा काम करें", "Do one small preparation today",
        "अस्पताल के थैले की सूची देखें या एक ज़रूरी नंबर फ़ोन में सहेजें। छोटा कदम भी तैयारी है।",
        "Check the hospital-bag list or save one important number. Small steps are preparation too."),
    DailyFocus("आज साँस का अभ्यास करें", "Practise breathing today",
        "कुछ मिनट धीरे-धीरे गहरी साँस लें और छोड़ें। यह प्रसव के समय भी काम आएगा।",
        "Breathe in and out slowly for a few minutes. It will help in labour too."),
    DailyFocus("आज खुद के लिए कुछ अच्छा करें", "Do something kind for yourself today",
        "पसंद का गाना, थोड़ी धूप या मनपसंद हल्का खाना — छोटी खुशियाँ भी ज़रूरी हैं।",
        "A favourite song, some sunlight or a light snack you love — small joys matter too."),
)

/** Rotating daily note for the given due date; stable within a day. */
fun dailyFocusFor(dueDate: LocalDate, today: LocalDate): DailyFocus {
    val (weeks, days) = PregnancyMath.gestationalAge(dueDate, today)
    val totalDays = weeks * 7 + days
    return dailyFocuses[totalDays % dailyFocuses.size]
}
