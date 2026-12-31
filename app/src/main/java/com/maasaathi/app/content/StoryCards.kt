package com.maasaathi.app.content

/**
 * Bloom — tap-to-read bite-sized story cards engine (pure Kotlin, zero UI imports).
 *
 * Designed for calm, fast reading: short cards you can tap through in under a minute
 * instead of long wall-of-text articles. Includes:
 *  - [storyDeckForWeek]: 5-slide dynamic story for any week 4..42
 *  - [curatedStoryDecks]: 12 original EN+HI decks covering myths/facts, baby senses,
 *    nourishment, sleep, movement safety, partner support, breathing, and first days
 *  - [storyDeckFromPracticalGuide]: turns any bulleted practical guide into cards
 *  - [storyDeckFromDailyArticle]: turns any daily article into a short card stack
 *  - [storyDecksForStage]: stage-prioritized list respecting postpartum gating
 *
 * DRAFT — clinical and language review required before release.
 * Safety invariants: zero fetal-sex determination/selection phrasing, zero ungated
 * dosages or clinical thresholds, zero reduced-movement reassurance, zero hype.
 */

enum class StoryCategory(val key: String, val labelHi: String, val labelEn: String) {
    ForYourWeek("week", "इस सप्ताह", "For your week"),
    MythFact("myth", "सच या मिथक", "Myth or fact"),
    BabyWorld("baby", "शिशु की दुनिया", "Baby & senses"),
    YourBody("body", "आपका शरीर", "Your body"),
    Nourish("nourish", "पोषण", "Nourish"),
    DidYouKnow("dyk", "क्या आप जानती हैं", "Did you know"),
    ForPartner("partner", "साथी के लिए", "For partner"),
    CalmMind("calm", "मन और आराम", "Calm & rest"),
}

enum class StoryVisualTone { Ivory, Blush, Sage, Apricot }

data class StorySlide(
    val kickerHi: String,
    val kickerEn: String,
    val headlineHi: String,
    val headlineEn: String,
    val bodyHi: String,
    val bodyEn: String,
    val takeawayHi: String = "",
    val takeawayEn: String = "",
    val revealPromptHi: String = "",
    val revealPromptEn: String = "",
    val revealAnswerHi: String = "",
    val revealAnswerEn: String = "",
    val imagePath: String = "",
    val imageIsCore: Boolean = false,
)

data class StoryDeck(
    val id: String,
    val category: StoryCategory,
    val titleHi: String,
    val titleEn: String,
    val hookHi: String,
    val hookEn: String,
    val readSeconds: Int,
    val tone: StoryVisualTone,
    val coverImage: String = "",
    val coverIsCore: Boolean = false,
    val weekMin: Int = 1,
    val weekMax: Int = 42,
    val postpartumOk: Boolean = false,
    val slides: List<StorySlide>,
)

const val WEEK_STORY_PREFIX = "week_story_"

fun weekStoryId(week: Int): String = "$WEEK_STORY_PREFIX${week.coerceIn(4, 42)}"
fun storySaveId(deckId: String): String = "story:$deckId"
fun storyReadId(deckId: String): String = "story_read:$deckId"

fun storyDeckById(id: String): StoryDeck? = when {
    id.startsWith(WEEK_STORY_PREFIX) -> {
        val w = id.removePrefix(WEEK_STORY_PREFIX).toIntOrNull() ?: return null
        storyDeckForWeek(w)
    }
    else -> curatedStoryDecks.firstOrNull { it.id == id }
}

fun storyShareText(deck: StoryDeck, slide: StorySlide, hindi: Boolean): String {
    val title = if (hindi) deck.titleHi else deck.titleEn
    val head = if (hindi) slide.headlineHi else slide.headlineEn
    val body = if (hindi) slide.bodyHi else slide.bodyEn
    val answer = if (hindi) slide.revealAnswerHi else slide.revealAnswerEn
    val via = if (hindi) "— Bloom से साझा किया गया" else "— shared from Bloom"
    return buildString {
        append(title)
        append("\n\n")
        append(head)
        append("\n")
        append(body)
        if (answer.isNotBlank()) {
            append("\n")
            append(answer)
        }
        append("\n\n")
        append(via)
    }
}

/** 5-slide dynamic story deck for any pregnancy week 4..42. */
fun storyDeckForWeek(week: Int): StoryDeck {
    val w = week.coerceIn(4, 42)
    val guide = weekGuideFor(w)
    val fruit = fruitSizeForWeek(w)
    val cards = weekCardsFor(w)
    val fact = cards.firstOrNull { it.category == CardCategory.BabyFacts }
    val organ = cards.firstOrNull { it.category == CardCategory.BabyOrgans }
    val heroPath = "v2/heroes/week${w.toString().padStart(2, '0')}.webp"
    val fruitPath = RichResourceCatalogs.fruitPhotoAssetForWeek(w).orEmpty()
    val sizeHi = fruit?.let { "लगभग ${it.fruitHi} जैसा" } ?: guide.babySizeHi
    val sizeEn = fruit?.let { "About the size of a ${it.fruitEn}" } ?: guide.babySizeEn
    val dims = fruit?.let { f ->
        listOfNotNull(
            lengthLabel(f, inches = false),
            weightLabel(f, imperial = false),
        ).joinToString(" · ")
    }.orEmpty()
    val hookHi = if (dims.isNotEmpty()) "$sizeHi · $dims" else sizeHi
    val hookEn = if (dims.isNotEmpty()) "$sizeEn · $dims" else sizeEn

    val slides = listOf(
        StorySlide(
            kickerHi = "सप्ताह $w · शिशु का आकार",
            kickerEn = "Week $w · Baby's size",
            headlineHi = sizeHi,
            headlineEn = sizeEn,
            bodyHi = guide.babyHi,
            bodyEn = guide.babyEn,
            takeawayHi = if (dims.isNotEmpty()) "औसत अनुमान: $dims — हर शिशु अलग होता है।"
            else "हर शिशु की बढ़त अपनी गति से होती है।",
            takeawayEn = if (dims.isNotEmpty()) "Average estimate: $dims — every baby grows at their own pace."
            else "Every baby grows at their own gentle pace.",
            imagePath = heroPath,
        ),
        StorySlide(
            kickerHi = "शिशु की दुनिया",
            kickerEn = "Inside the womb",
            headlineHi = "इस सप्ताह क्या बन रहा है",
            headlineEn = "What is unfolding this week",
            bodyHi = fact?.bodyHi ?: organ?.bodyHi ?: guide.babyHi,
            bodyEn = fact?.bodyEn ?: organ?.bodyEn ?: guide.babyEn,
            takeawayHi = organ?.bodyHi?.takeIf { it != fact?.bodyHi }.orEmpty(),
            takeawayEn = organ?.bodyEn?.takeIf { it != fact?.bodyEn }.orEmpty(),
            imagePath = fruitPath,
        ),
        StorySlide(
            kickerHi = "आपका शरीर",
            kickerEn = "Your body",
            headlineHi = "अब आप क्या महसूस कर सकती हैं",
            headlineEn = "What you may notice now",
            bodyHi = guide.bodyHi,
            bodyEn = guide.bodyEn,
            takeawayHi = guide.careActionHi,
            takeawayEn = guide.careActionEn,
        ),
        StorySlide(
            kickerHi = "पोषण और आराम",
            kickerEn = "Nourish & rest",
            headlineHi = "छोटी आदत, बड़ा साथ",
            headlineEn = "One gentle habit for today",
            bodyHi = guide.nutritionHi,
            bodyEn = guide.nutritionEn,
            takeawayHi = guide.careActionHi,
            takeawayEn = guide.careActionEn,
        ),
        StorySlide(
            kickerHi = "साथी और जाँच",
            kickerEn = "Partner & visit",
            headlineHi = "अगली जाँच के लिए एक सवाल",
            headlineEn = "One question for your next visit",
            bodyHi = guide.questionHi,
            bodyEn = guide.questionEn,
            takeawayHi = guide.familyTaskHi,
            takeawayEn = guide.familyTaskEn,
        ),
    )

    return StoryDeck(
        id = weekStoryId(w),
        category = StoryCategory.ForYourWeek,
        titleHi = "सप्ताह $w: पाँच छोटे कार्ड",
        titleEn = "Week $w in 5 cards",
        hookHi = hookHi,
        hookEn = hookEn,
        readSeconds = 45,
        tone = StoryVisualTone.Blush,
        coverImage = heroPath,
        weekMin = w,
        weekMax = w,
        postpartumOk = false,
        slides = slides,
    )
}

/** 12 original EN+HI bite-sized tap-to-read decks (4–5 short slides each). */
val curatedStoryDecks: List<StoryDeck> = listOf(
    StoryDeck(
        id = "myth_check_1",
        category = StoryCategory.MythFact,
        titleHi = "पाँच आम मिथक, शांत जवाब",
        titleEn = "5 pregnancy myths, gently cleared",
        hookHi = "टैप करें और सच जानें",
        hookEn = "Tap to flip each common belief",
        readSeconds = 50,
        tone = StoryVisualTone.Apricot,
        coverImage = "v2/guides/nutrition.webp",
        postpartumOk = false,
        slides = listOf(
            StorySlide(
                kickerHi = "मिथक या सच",
                kickerEn = "Myth or fact",
                headlineHi = "क्या दो लोगों के बराबर खाना ज़रूरी है",
                headlineEn = "Do you need to eat for two",
                bodyHi = "बहुत से लोग थाली दोगुनी करने की सलाह देते हैं।",
                bodyEn = "People often suggest doubling your plate from day one.",
                revealPromptHi = "सच जानने के लिए टैप करें",
                revealPromptEn = "Tap to see what helps",
                revealAnswerHi = "मात्रा दोगुनी करने की बजाय पोषण की गुणवत्ता मायने रखती है। तीसरी तिमाही में भी केवल एक छोटे पौष्टिक नाश्ते जितनी अतिरिक्त ऊर्जा चाहिए होती है।",
                revealAnswerEn = "Quality matters more than doubling portions. Even late in pregnancy, extra needs are roughly one small nourishing snack.",
            ),
            StorySlide(
                kickerHi = "मिथक या सच",
                kickerEn = "Myth or fact",
                headlineHi = "नींद में पीठ के बल जाग जाएँ तो क्या होगा",
                headlineEn = "Waking up flat on your back",
                bodyHi = "तीसरी तिमाही में बहुत सी माताएँ रात को घबरा जाती हैं।",
                bodyEn = "Many women worry if they wake on their back after week 28.",
                revealPromptHi = "जवाब देखें",
                revealPromptEn = "Tap to see the answer",
                revealAnswerHi = "घबराएँ नहीं। आराम से दोबारा बाईं या दाईं करवट ले लें। मुख्य बात करवट लेकर सोना शुरू करना है।",
                revealAnswerEn = "Do not panic. Gently roll back onto your left or right side. Falling asleep on your side is what counts most.",
            ),
            StorySlide(
                kickerHi = "मिथक या सच",
                kickerEn = "Myth or fact",
                headlineHi = "पपीता और अनानास का सच",
                headlineEn = "What about papaya",
                bodyHi = "हर घर में पपीते को लेकर अलग-अलग बातें सुनने को मिलती हैं।",
                bodyEn = "Advice about papaya varies widely from family to family.",
                revealPromptHi = "फ़र्क जानें",
                revealPromptEn = "Tap to see the difference",
                revealAnswerHi = "पूरी तरह पका पपीता साधारण मात्रा में ठीक माना जाता है। कच्चा या अधपका हरा पपीता टालने की सलाह दी जाती है। संदेह हो तो दाई या डॉक्टर से पूछें।",
                revealAnswerEn = "Fully ripe papaya in ordinary food amounts is generally fine. Unripe green papaya is advised to avoid. Ask your clinician if unsure.",
            ),
            StorySlide(
                kickerHi = "मिथक या सच",
                kickerEn = "Myth or fact",
                headlineHi = "क्या हर सूजन ख़तरे का संकेत है",
                headlineEn = "Is all swelling a warning sign",
                bodyHi = "दिन के अंत में पैरों में हल्का भारीपन काफ़ी आम है।",
                bodyEn = "Tired ankles at the end of a long day are very common.",
                revealPromptHi = "कब ध्यान देना है",
                revealPromptEn = "Tap to see when to check",
                revealAnswerHi = "आराम करने से घटने वाली हल्की टखने की सूजन आम है। चेहरे, आँखों या हाथों की अचानक सूजन, तेज़ सिरदर्द या धुंधली नज़र में तुरंत अस्पताल जाएँ।",
                revealAnswerEn = "Mild ankle puffiness that eases with rest is common. Sudden face, eye, or hand swelling — or severe headache or blurred vision — needs urgent care.",
            ),
            StorySlide(
                kickerHi = "मिथक या सच",
                kickerEn = "Myth or fact",
                headlineHi = "क्या अल्ट्रासाउंड में रेडिएशन होता है",
                headlineEn = "Does ultrasound use radiation",
                bodyHi = "कई बार स्कैन कराने से पहले मन में हल्का संदेह रहता है।",
                bodyEn = "Some parents hesitate before scheduling routine scans.",
                revealPromptHi = "सच जानें",
                revealPromptEn = "Tap to see the fact",
                revealAnswerHi = "मेडिकल अल्ट्रासाउंड में एक्स-रे नहीं बल्कि ध्वनि तरंगें होती हैं। प्रशिक्षित स्वास्थ्यकर्मी द्वारा ज़रूरत पर किया गया स्कैन सुरक्षित माना जाता है।",
                revealAnswerEn = "Medical ultrasound uses sound waves, not X-rays or radiation. Routine scans performed by trained clinicians are considered safe.",
            ),
        ),
    ),
    StoryDeck(
        id = "baby_senses",
        category = StoryCategory.BabyWorld,
        titleHi = "शिशु दुनिया को कैसे पहचानता है",
        titleEn = "How your baby discovers the world",
        hookHi = "आवाज़, स्वाद, स्पर्श और रोशनी",
        hookEn = "Sound, taste, touch, and soft light",
        readSeconds = 40,
        tone = StoryVisualTone.Blush,
        coverImage = "v2/heroes/week24.webp",
        weekMin = 12,
        weekMax = 40,
        postpartumOk = false,
        slides = listOf(
            StorySlide(
                kickerHi = "इंद्रियाँ · स्पर्श",
                kickerEn = "Sense · Touch",
                headlineHi = "सबसे पहली भाषा स्पर्श है",
                headlineEn = "Touch comes first",
                bodyHi = "पहली तिमाही से ही शिशु की त्वचा स्पर्श के प्रति संवेदनशील होने लगती है और वह अपना चेहरा या अंगूठा छूने का अभ्यास करता है।",
                bodyEn = "Touch develops earliest in pregnancy. Long before birth, your baby explores their face, hands, and the soft walls of the womb.",
                takeawayHi = "पेट पर शांत हाथ रखना आपको और शिशु को जोड़ता है।",
                takeawayEn = "Resting a calm hand on your belly helps you tune in too.",
            ),
            StorySlide(
                kickerHi = "इंद्रियाँ · स्वाद",
                kickerEn = "Sense · Taste",
                headlineHi = "आपके खाने की हल्की महक",
                headlineEn = "Subtle hints of your meals",
                bodyHi = "शिशु थोड़ा-थोड़ा एम्नियोटिक द्रव निगलने का अभ्यास करता है। इसी से वह आपके रोज़मर्रा के भोजन के हल्के स्वाद महसूस करने लगता है।",
                bodyEn = "As your baby practises swallowing small sips of amniotic fluid, gentle notes of the flavours you eat reach them.",
            ),
            StorySlide(
                kickerHi = "इंद्रियाँ · आवाज़",
                kickerEn = "Sense · Sound",
                headlineHi = "आपकी आवाज़ सबसे परिचित गीत है",
                headlineEn = "Your voice is the melody they know",
                bodyHi = "दूसरी तिमाही के मध्य तक शिशु आपकी धड़कन की लय और आवाज़ की मधुर गूँज सुन सकता है। जन्म के बाद यही ध्वनि उसे सबसे ज़्यादा शांत करती है।",
                bodyEn = "By mid-second trimester, your heartbeat and voice filter through softly. After birth, that familiar voice often comforts them fastest.",
            ),
            StorySlide(
                kickerHi = "इंद्रियाँ · रोशनी",
                kickerEn = "Sense · Light",
                headlineHi = "रोशनी और अंधेरे का हल्का अंतर",
                headlineEn = "Warm light through the belly",
                bodyHi = "पलकें खुलने के बाद शिशु तेज़ धूप या कमरे की रोशनी की हल्की चमक महसूस कर सकता है। जन्म के समय वह ठीक आपकी गोद की दूरी सबसे साफ़ देखता है।",
                bodyEn = "Once eyelids open, baby senses gentle shifts between bright daylight and rest. At birth, focus is clearest right at feeding distance.",
            ),
        ),
    ),
    StoryDeck(
        id = "iron_pairing",
        category = StoryCategory.Nourish,
        titleHi = "आयरन और स्थिर ऊर्जा",
        titleEn = "Iron and steady energy",
        hookHi = "तीन आसान रसोई आदतें",
        hookEn = "Simple pairings from everyday meals",
        readSeconds = 35,
        tone = StoryVisualTone.Sage,
        coverImage = "v2/meals/day01.webp",
        postpartumOk = true,
        slides = listOf(
            StorySlide(
                kickerHi = "क्यों ज़रूरी है",
                kickerEn = "Why it matters",
                headlineHi = "शरीर अब ज़्यादा ख़ून बनाता है",
                headlineEn = "Your body builds extra blood now",
                bodyHi = "गर्भावस्था में रक्त की मात्रा काफ़ी बढ़ जाती है ताकि शिशु और प्लेसेंटा को ऑक्सीजन मिल सके। इसलिए आयरन की ज़रूरत भी बढ़ती है।",
                bodyEn = "Blood volume rises substantially to carry oxygen to baby and placenta, so steady iron stores help keep energy up.",
            ),
            StorySlide(
                kickerHi = "सही जोड़ी",
                kickerEn = "Smart pairing",
                headlineHi = "विटामिन C के साथ लें",
                headlineEn = "Pair greens and lentils with citrus",
                bodyHi = "दाल, पालक, चना या तिल के साथ नींबू, संतरा, आंवला या टमाटर जोड़ने से शरीर आयरन बेहतर ढंग से ले पाता है।",
                bodyEn = "Squeezing lemon on lentils, spinach, or chickpeas helps your body absorb plant-based iron far more effectively.",
            ),
            StorySlide(
                kickerHi = "समय का ध्यान",
                kickerEn = "Gentle spacing",
                headlineHi = "चाय और कॉफ़ी को थोड़ा अलग रखें",
                headlineEn = "Keep tea and coffee an hour away",
                bodyHi = "चाय और कॉफ़ी आयरन का अवशोषण धीमा कर सकती हैं। इन्हें भोजन और आयरन की गोली से कम से कम एक घंटे अलग रखें।",
                bodyEn = "Tea and coffee slow iron absorption. Enjoying them an hour apart from meals or your prescribed tablet makes a real difference.",
            ),
            StorySlide(
                kickerHi = "अपनी टीम से बात",
                kickerEn = "With your care team",
                headlineHi = "दवा खुद से न बदलें",
                headlineEn = "Check before changing any tablet",
                bodyHi = "यदि गोली से पेट में असहजता या कब्ज़ हो, तो उसे खुद बंद करने की बजाय अपनी दाई या डॉक्टर से आसान विकल्प पूछें।",
                bodyEn = "If your prescribed tablet upsets your stomach, ask your midwife or doctor about comfortable ways to take it rather than stopping alone.",
            ),
        ),
    ),
    StoryDeck(
        id = "better_sleep",
        category = StoryCategory.CalmMind,
        titleHi = "आज रात थोड़ी बेहतर नींद",
        titleEn = "Rest easier tonight",
        hookHi = "चार छोटे आरामदायक बदलाव",
        hookEn = "Four small shifts for tired evenings",
        readSeconds = 35,
        tone = StoryVisualTone.Ivory,
        coverImage = "v2/guides/sleep.webp",
        postpartumOk = false,
        slides = listOf(
            StorySlide(
                kickerHi = "आराम",
                kickerEn = "Comfort",
                headlineHi = "घुटनों के बीच एक तकिया",
                headlineEn = "A pillow between your knees",
                bodyHi = "करवट लेकर सोते समय घुटनों के बीच और पीठ के पीछे छोटा तकिया रखने से कमर और कूल्हों का तनाव घटता है।",
                bodyEn = "While resting on your side, a soft pillow between your knees and another behind your back takes pressure off hips and spine.",
            ),
            StorySlide(
                kickerHi = "शाम की आदत",
                kickerEn = "Evening wind-down",
                headlineHi = "पैर थोड़ा ऊँचे रखकर बैठें",
                headlineEn = "Elevate your feet briefly",
                bodyHi = "शाम को दस से पंद्रह मिनट पैर ऊँचे रखकर बैठने से भारीपन कम होता है और रात में बेचैनी घटती है।",
                bodyEn = "Ten to fifteen minutes with your feet gently raised in the evening softens heaviness before bedtime.",
            ),
            StorySlide(
                kickerHi = "पाचन",
                kickerEn = "Digestion",
                headlineHi = "हल्का रात का खाना, थोड़ा पहले",
                headlineEn = "Smaller dinners, slightly earlier",
                bodyHi = "लेटे रहने से लगभग दो घंटे पहले हल्का खाना लेने से सीने में जलन और भारीपन कम सताता है।",
                bodyEn = "Finishing a lighter meal about two hours before lying down often helps calm nighttime heartburn.",
            ),
            StorySlide(
                kickerHi = "देर रात जागना",
                kickerEn = "2 a.m. moments",
                headlineHi = "जग जाएँ तो खुद पर सख़्ती न करें",
                headlineEn = "Quiet rest still helps",
                bodyHi = "नींद टूटने पर स्क्रीन की तेज़ रोशनी से बचें। चार सेकंड साँस अंदर लें और छह सेकंड धीरे छोड़ें। आँखें बंद कर शांत लेटना भी आराम देता है।",
                bodyEn = "If sleep breaks at night, dim bright screens and try slow breathing: four seconds in, six seconds out. Quiet rest still counts.",
            ),
        ),
    ),
    StoryDeck(
        id = "baby_movements_rhythm",
        category = StoryCategory.BabyWorld,
        titleHi = "पहली फड़फड़ाहट से रोज़ की लय",
        titleEn = "From first flutters to rhythm",
        hookHi = "अपने शिशु का पैटर्न कैसे जानें",
        hookEn = "Learning your baby's own pattern",
        readSeconds = 40,
        tone = StoryVisualTone.Blush,
        coverImage = "v2/heroes/week28.webp",
        weekMin = 16,
        weekMax = 42,
        postpartumOk = false,
        slides = listOf(
            StorySlide(
                kickerHi = "पहली हलचल",
                kickerEn = "First flutters",
                headlineHi = "हल्की दस्तक या बुलबुले जैसा एहसास",
                headlineEn = "Soft bubbles or butterfly wings",
                bodyHi = "ज़्यादातर महिलाओं को पहली हलचल सप्ताह 16 से 24 के बीच महसूस होती है। शुरुआत में यह बिल्कुल हल्की लगती है।",
                bodyEn = "Most women feel first movements between weeks 16 and 24. Early on they can feel like soft flutters or gentle taps.",
            ),
            StorySlide(
                kickerHi = "पैटर्न पहचानें",
                kickerEn = "Know the pattern",
                headlineHi = "हर शिशु का अपना समय होता है",
                headlineEn = "Every baby has a personal rhythm",
                bodyHi = "तीसरी तिमाही तक आप पहचानने लगती हैं कि आपका शिशु कब ज़्यादा सक्रिय रहता है — अक्सर शांत लेटने पर या खाने के बाद।",
                bodyEn = "By the third trimester, you learn when your baby wakes and stretches — often right when you finally lie still.",
            ),
            StorySlide(
                kickerHi = "शांत ध्यान",
                kickerEn = "Check in gently",
                headlineHi = "दिन में एक शांत पल निकालें",
                headlineEn = "Take one quiet pause daily",
                bodyHi = "करवट लेकर आराम से लेटें और पेट पर हाथ रखें। Bloom के हलचल काउंटर से पैटर्न नोट करना आसान रहता है।",
                bodyEn = "Pause on your side with a hand on your belly. Using Bloom's kick counter makes it easy to remember your baby's usual rhythm.",
            ),
            StorySlide(
                kickerHi = "ज़रूरी सुरक्षा",
                kickerEn = "Important safety note",
                headlineHi = "हलचल कम लगे तो आज ही जाँच कराएँ",
                headlineEn = "Less movement needs care today",
                bodyHi = "यदि हलचल पहले से कम, धीमी या बदली हुई लगे, तो अगली सुबह तक इंतज़ार न करें। आज ही अपनी दाई, डॉक्टर या अस्पताल से संपर्क करें।",
                bodyEn = "If movements feel slower, fewer, or different from usual, do not wait until morning. Contact your midwife, doctor, or hospital today.",
                takeawayHi = "तुरंत मदद बटन हर स्क्रीन पर एक टैप की दूरी पर है।",
                takeawayEn = "The red Help button stays one tap away on every screen.",
            ),
        ),
    ),
    StoryDeck(
        id = "partner_five_ways",
        category = StoryCategory.ForPartner,
        titleHi = "साथी कैसे चुपचाप मदद कर सकता है",
        titleEn = "Five quiet ways a partner helps",
        hookHi = "छोटे काम जो सच में बोझ हल्का करते हैं",
        hookEn = "Practical support that feels steady",
        readSeconds = 40,
        tone = StoryVisualTone.Sage,
        coverImage = "v2/guides/partner-support.webp",
        postpartumOk = true,
        slides = listOf(
            StorySlide(
                kickerHi = "साथ · 1",
                kickerEn = "Step 1",
                headlineHi = "जाँच के सवाल पहले से लिखें",
                headlineEn = "Carry the question list to visits",
                bodyHi = "क्लीनिक में अक्सर मन के सवाल छूट जाते हैं। उन्हें नोट रखना और डॉक्टर के जवाब लिख लेना बड़ी मदद है।",
                bodyEn = "Clinic rooms move fast. Keeping the question list handy and writing down the clinician's answers removes mental load.",
            ),
            StorySlide(
                kickerHi = "साथ · 2",
                kickerEn = "Step 2",
                headlineHi = "अस्पताल का रास्ता खुद तय रखें",
                headlineEn = "Know the route and backup plan",
                bodyHi = "अस्पताल का पता, आपातकालीन नंबर और दूसरा वाहन विकल्प अपने फ़ोन में सेव रखें ताकि ज़रूरत के समय सोचना न पड़े।",
                bodyEn = "Save the hospital address, clinic phone, and backup transport in your phone so no one searches under pressure.",
            ),
            StorySlide(
                kickerHi = "साथ · 3",
                kickerEn = "Step 3",
                headlineHi = "बिना पूछे पानी और हल्का नाश्ता दें",
                headlineEn = "Refill water and keep snacks close",
                bodyHi = "एक भरा पानी का गिलास और कटा फल या भुना चना सामने रखने से ऊर्जा और आराम दोनों बने रहते हैं।",
                bodyEn = "Bringing a full glass of water and a simple snack without waiting to be asked is quiet everyday care.",
            ),
            StorySlide(
                kickerHi = "साथ · 4",
                kickerEn = "Step 4",
                headlineHi = "आराम का समय बचाकर रखें",
                headlineEn = "Protect quiet rest windows",
                bodyHi = "दिन के एक हिस्से के छोटे घर के काम सँभाल लेने से बिना झिझक आराम करने की जगह बनती है।",
                bodyEn = "Taking over one predictable chore each day creates real permission to lie down and recover.",
            ),
            StorySlide(
                kickerHi = "साथ · 5",
                kickerEn = "Step 5",
                headlineHi = "शिशु से धीमी आवाज़ में बात करें",
                headlineEn = "Speak softly close to baby",
                bodyHi = "जन्म से पहले और बाद — आपकी शांत, परिचित आवाज़ शिशु के लिए सुरक्षा और अपनापन बनाती है।",
                bodyEn = "Before birth and after, low calm tones become a familiar sound that helps soothe your baby.",
            ),
        ),
    ),
    StoryDeck(
        id = "five_min_snacks",
        category = StoryCategory.Nourish,
        titleHi = "पाँच मिनट के पौष्टिक नाश्ते",
        titleEn = "Five-minute nourishing snacks",
        hookHi = "जब भूख अचानक लगे और पकाने का मन न हो",
        hookEn = "Zero-fuss ideas for busy days",
        readSeconds = 35,
        tone = StoryVisualTone.Apricot,
        coverImage = "v2/meals/day05.webp",
        postpartumOk = true,
        slides = listOf(
            StorySlide(
                kickerHi = "नाश्ता · 1",
                kickerEn = "Idea 1",
                headlineHi = "भुना चना और नींबू",
                headlineEn = "Roasted chickpeas with lemon",
                bodyHi = "प्रोटीन और आयरन का कुरकुरा मेल। ऊपर से थोड़ा नींबू निचोड़ें और बैग में भी साथ रखें।",
                bodyEn = "Crunchy plant protein and iron with a squeeze of fresh lemon — easy to keep in a small tin by your bag.",
            ),
            StorySlide(
                kickerHi = "नाश्ता · 2",
                kickerEn = "Idea 2",
                headlineHi = "दही और मौसमी फल",
                headlineEn = "Plain yoghurt with seasonal fruit",
                bodyHi = "कैल्शियम और ठंडक का बढ़िया साथ। सुबह या दोपहर के भारीपन और जलन में आराम देता है।",
                bodyEn = "Cooling calcium and gentle hydration that sits comfortably on days when heartburn flares.",
            ),
            StorySlide(
                kickerHi = "नाश्ता · 3",
                kickerEn = "Idea 3",
                headlineHi = "खजूर और मुट्ठी भर मेवे",
                headlineEn = "A couple of dates with nuts",
                bodyHi = "धीरे-धीरे ऊर्जा देने वाला मीठा विकल्प। शाम की थकान में चाय की बजाय अच्छा साथ देता है।",
                bodyEn = "Steady natural energy for afternoon dips, paired with a glass of water.",
            ),
            StorySlide(
                kickerHi = "नाश्ता · 4",
                kickerEn = "Idea 4",
                headlineHi = "गरम पतली दाल या सूप",
                headlineEn = "A small warm mug of lentil broth",
                bodyHi = "हल्का, सुपाच्य और आरामदायक — ख़ासकर जब जी मिचलाए या ज़्यादा खाने का मन न हो।",
                bodyEn = "Simple, soothing, and easy to digest whenever full meals feel too heavy.",
            ),
            StorySlide(
                kickerHi = "नाश्ता · 5",
                kickerEn = "Idea 5",
                headlineHi = "केला और मूंगफली या बादाम पेस्ट",
                headlineEn = "Banana with nut butter",
                bodyHi = "तेज़ी से बनने वाला संतुलित नाश्ता — सोने से पहले हल्की भूख में भी आरामदायक।",
                bodyEn = "A quick balance of gentle carbs and healthy fats, helpful before bed or early mornings.",
            ),
        ),
    ),
    StoryDeck(
        id = "calm_breath_reset",
        category = StoryCategory.CalmMind,
        titleHi = "दो मिनट की शांत साँस",
        titleEn = "Two-minute breath reset",
        hookHi = "तनाव या देर रात की बेचैनी के लिए",
        hookEn = "A quiet pause for mind and shoulders",
        readSeconds = 30,
        tone = StoryVisualTone.Sage,
        postpartumOk = true,
        slides = listOf(
            StorySlide(
                kickerHi = "चरण · 1",
                kickerEn = "Step 1",
                headlineHi = "कंधे ढीले छोड़ें",
                headlineEn = "Drop your shoulders gently",
                bodyHi = "कुर्सी या बिस्तर पर सहारा लेकर बैठें। जबड़े को ढीला करें और हाथों को पेट या गोद पर आराम से रखें।",
                bodyEn = "Sit supported or rest on your side. Unclench your jaw and let your hands settle softly.",
            ),
            StorySlide(
                kickerHi = "चरण · 2",
                kickerEn = "Step 2",
                headlineHi = "चार तक गिनें, साँस अंदर लें",
                headlineEn = "Inhale softly for four counts",
                bodyHi = "नाक से धीरे साँस अंदर लें ताकि पेट और पसलियाँ हल्के से फैलें। ज़ोर लगाने की ज़रूरत नहीं है।",
                bodyEn = "Breathe in gently through your nose, letting ribs and belly soften outward without forcing.",
            ),
            StorySlide(
                kickerHi = "चरण · 3",
                kickerEn = "Step 3",
                headlineHi = "छह तक गिनें, धीरे छोड़ें",
                headlineEn = "Exhale slowly for six counts",
                bodyHi = "लंबी और धीमी छोड़ती साँस शरीर को शांत होने का संकेत देती है। यही लय प्रसव में भी बहुत साथ देती है।",
                bodyEn = "A longer exhale cues your body to slow down. This same rhythm often helps steady you during labour waves.",
            ),
            StorySlide(
                kickerHi = "चरण · 4",
                kickerEn = "Step 4",
                headlineHi = "पाँच शांत साँसों तक दोहराएँ",
                headlineEn = "Repeat for five slow rounds",
                bodyHi = "जल्दी न करें। अगर चिंता लगातार बनी रहे तो किसी भरोसेमंद व्यक्ति, दाई या डॉक्टर से बात करें।",
                bodyEn = "Take no rush. If worry or sadness lingers day after day, reaching out to someone trusted or your clinician helps.",
            ),
        ),
    ),
    StoryDeck(
        id = "body_wonder",
        category = StoryCategory.DidYouKnow,
        titleHi = "आपका शरीर कितना अद्भुत काम कर रहा है",
        titleEn = "Remarkable work your body does",
        hookHi = "चार तथ्य जो गर्व महसूस कराते हैं",
        hookEn = "Four quiet facts worth remembering",
        readSeconds = 35,
        tone = StoryVisualTone.Apricot,
        coverImage = "v2/belly/belly24.webp",
        postpartumOk = false,
        slides = listOf(
            StorySlide(
                kickerHi = "तथ्य · 1",
                kickerEn = "Fact 1",
                headlineHi = "लगभग आधा अधिक ख़ून",
                headlineEn = "Roughly 40–50% more blood volume",
                bodyHi = "आपका हृदय हर दिन अतिरिक्त रक्त पंप करता है ताकि माँ और शिशु दोनों तक पोषण और ऑक्सीजन पहुँचे। थकान लगना बिल्कुल स्वाभाविक है।",
                bodyEn = "Your circulation expands by nearly half to nourish baby and placenta. Feeling tired is a sign of real work happening inside.",
            ),
            StorySlide(
                kickerHi = "तथ्य · 2",
                kickerEn = "Fact 2",
                headlineHi = "एक नया अस्थायी अंग",
                headlineEn = "Your body builds a temporary organ",
                bodyHi = "प्लेसेंटा शून्य से तैयार होकर ऑक्सीजन, पोषण और सुरक्षात्मक एंटीबॉडी शिशु तक पहुँचाता है।",
                bodyEn = "The placenta grows from scratch to act as lungs, kitchen, and protective bridge throughout pregnancy.",
            ),
            StorySlide(
                kickerHi = "तथ्य · 3",
                kickerEn = "Fact 3",
                headlineHi = "नरम और लचीली खोपड़ी",
                headlineEn = "Flexible bones built for birth",
                bodyHi = "शिशु के सिर की हड्डियाँ जन्म के समय थोड़ी नरम और लचीली रहती हैं ताकि यात्रा सहज हो सके।",
                bodyEn = "A baby's skull plates stay soft and flexible so they can gently adjust during birth.",
            ),
            StorySlide(
                kickerHi = "तथ्य · 4",
                kickerEn = "Fact 4",
                headlineHi = "बिल्कुल चेहरे जितनी दूरी",
                headlineEn = "Focused on your face from day one",
                bodyHi = "जन्म के समय नवजात शिशु लगभग 20–30 सेमी दूर सबसे साफ़ देख सकता है — ठीक गोद में आपके चेहरे की दूरी।",
                bodyEn = "Newborns see clearest around 20–30 cm away — right at the natural distance of your face while feeding.",
            ),
        ),
    ),
    StoryDeck(
        id = "early_vs_practice",
        category = StoryCategory.YourBody,
        titleHi = "अभ्यास संकुचन या असली प्रसव",
        titleEn = "Practice waves vs real labour",
        hookHi = "तीन शांत संकेत, टैप करके परखें",
        hookEn = "Quick checks to discuss with your midwife",
        readSeconds = 40,
        tone = StoryVisualTone.Blush,
        coverImage = "v2/guides/labour-prep.webp",
        weekMin = 28,
        weekMax = 42,
        postpartumOk = false,
        slides = listOf(
            StorySlide(
                kickerHi = "जाँच · 1",
                kickerEn = "Check 1",
                headlineHi = "क्या समय के साथ लय बन रही है",
                headlineEn = "Are they settling into a rhythm",
                bodyHi = "पेट में हल्का खिंचाव या कसाव कभी-कभी दिन में महसूस होता है।",
                bodyEn = "Tightening across the belly can happen off and on in late pregnancy.",
                revealPromptHi = "अंतर देखें",
                revealPromptEn = "Tap to compare",
                revealAnswerHi = "ब्रेक्सटन हिक्स अक्सर अनियमित होते हैं। असली प्रसव संकुचन समय के साथ अधिक नियमित, लंबे और मज़बूत होते जाते हैं।",
                revealAnswerEn = "Practice tightenings usually stay irregular. Real labour contractions tend to grow more regular, longer, and stronger.",
            ),
            StorySlide(
                kickerHi = "जाँच · 2",
                kickerEn = "Check 2",
                headlineHi = "आराम करने पर क्या होता है",
                headlineEn = "Do they fade when you rest",
                bodyHi = "पानी पीकर थोड़ी देर करवट लेटने से कई बार कसाव शांत हो जाता है।",
                bodyEn = "Resting on your side with a glass of water is a common first pause.",
                revealPromptHi = "जवाब जानें",
                revealPromptEn = "Tap to see the difference",
                revealAnswerHi = "अभ्यास संकुचन आराम या स्थिति बदलने पर कम हो सकते हैं, जबकि असली संकुचन आराम के बावजूद जारी रहते हैं।",
                revealAnswerEn = "Practice waves often soften with rest or a warm wash. Active labour contractions keep coming either way.",
            ),
            StorySlide(
                kickerHi = "जाँच · 3",
                kickerEn = "Check 3",
                headlineHi = "पानी की थैली फटे तो क्या करें",
                headlineEn = "If your waters break",
                bodyHi = "हल्का रिसाव हो या तेज़ बहाव — समय, रंग और गंध नोट कर लें।",
                bodyEn = "Whether a trickle or a gush, notice the time, colour, and odour.",
                takeawayHi = "साफ़ पैड लगाएँ (टैम्पोन नहीं) और तुरंत अपनी दाई या अस्पताल को फ़ोन करें।",
                takeawayEn = "Use a clean pad and call your midwife or hospital promptly — urgently if green, brown, or bloody.",
            ),
            StorySlide(
                kickerHi = "भरोसा रखें",
                kickerEn = "Trust your instinct",
                headlineHi = "संदेह हो तो पूछ लेना हमेशा सही है",
                headlineEn = "Calling early is always okay",
                bodyHi = "अस्पताल पहुँचने में लगने वाले समय को ध्यान में रखें। कभी भी ख़ून आने या हलचल कम लगने पर इंतज़ार न करें।",
                bodyEn = "Keep travel time in mind. Never wait at home for bleeding, leaking fluid, or reduced baby movements.",
            ),
        ),
    ),
    StoryDeck(
        id = "bag_five_heroes",
        category = StoryCategory.ForYourWeek,
        titleHi = "अस्पताल के बैग की पाँच सबसे काम की चीज़ें",
        titleEn = "Five bag items parents love most",
        hookHi = "छोटे सामान जो बड़ा आराम देते हैं",
        hookEn = "Small comforts often forgotten",
        readSeconds = 30,
        tone = StoryVisualTone.Ivory,
        coverImage = "v2/guides/hospital-bag.webp",
        weekMin = 26,
        weekMax = 42,
        postpartumOk = false,
        slides = listOf(
            StorySlide(
                kickerHi = "बैग · 1",
                kickerEn = "Item 1",
                headlineHi = "लंबा फ़ोन चार्जर",
                headlineEn = "An extra-long phone charger",
                bodyHi = "अस्पताल के बिस्तर से बिजली का सॉकेट अक्सर थोड़ा दूर होता है। लंबा केबल बहुत काम आता है।",
                bodyEn = "Wall sockets sit awkwardly far from hospital beds — a long cable keeps family updates effortless.",
            ),
            StorySlide(
                kickerHi = "बैग · 2",
                kickerEn = "Item 2",
                headlineHi = "लिप बाम और पानी की बोतल",
                headlineEn = "Lip balm and a sipper bottle",
                bodyHi = "लंबे प्रसव और गहरी साँस के दौरान होंठ सूखना आम है। स्ट्रॉ वाली बोतल लेटे हुए भी आसान लगती है।",
                bodyEn = "Warm rooms and focused breathing dry lips fast. A straw bottle lets you sip without sitting fully up.",
            ),
            StorySlide(
                kickerHi = "बैग · 3",
                kickerEn = "Item 3",
                headlineHi = "मुलायम गरम मोज़े",
                headlineEn = "Soft warm socks",
                bodyHi = "हल्की ठंडक या एसी वाले कमरे में गरम पैर तुरंत आराम देते हैं।",
                bodyEn = "Delivery rooms can feel cool. Warm socks bring surprising comfort when resting.",
            ),
            StorySlide(
                kickerHi = "बैग · 4",
                kickerEn = "Item 4",
                headlineHi = "गर्भावस्था नोट्स और रिपोर्ट",
                headlineEn = "Your pregnancy notes in one folder",
                bodyHi = "सभी रिपोर्टें, पहचान पत्र और जन्म योजना की कॉपी बैग की सबसे ऊपर की जेब में रखें।",
                bodyEn = "Keep records, ID, and a copy of your birth preferences in the top pocket for easy reach.",
            ),
            StorySlide(
                kickerHi = "बैग · 5",
                kickerEn = "Item 5",
                headlineHi = "आगे से खुलने वाला ढीला कुर्ता",
                headlineEn = "A soft front-opening top",
                bodyHi = "त्वचा-से-त्वचा संपर्क और शुरुआती स्तनपान दोनों में ढीले और सामने से खुलने वाले कपड़े सबसे आरामदायक रहते हैं।",
                bodyEn = "Makes immediate skin-to-skin contact and early feeds calm and unhurried.",
            ),
        ),
    ),
    StoryDeck(
        id = "first_days_baby",
        category = StoryCategory.BabyWorld,
        titleHi = "शिशु के साथ पहले कुछ शांत दिन",
        titleEn = "Gentle first days with baby",
        hookHi = "गर्माहट, सुरक्षित नींद और आपका आराम",
        hookEn = "Warmth, safe sleep, and your healing",
        readSeconds = 40,
        tone = StoryVisualTone.Sage,
        coverImage = "v2/guides/newborn.webp",
        weekMin = 34,
        weekMax = 42,
        postpartumOk = true,
        slides = listOf(
            StorySlide(
                kickerHi = "पहला घंटा",
                kickerEn = "First warmth",
                headlineHi = "त्वचा-से-त्वचा संपर्क",
                headlineEn = "Skin-to-skin calms you both",
                bodyHi = "जहाँ सुरक्षित हो, शिशु को छाती पर रखने से उसका तापमान, साँस और धड़कन स्थिर रहती है और आप दोनों को सुकून मिलता है।",
                bodyEn = "When safe, holding baby against your bare chest helps steady their warmth, breathing, and heart rate.",
            ),
            StorySlide(
                kickerHi = "पहला दूध",
                kickerEn = "First drops",
                headlineHi = "गाढ़ा सुनहरा दूध अमूल्य है",
                headlineEn = "Small drops of colostrum pack protection",
                bodyHi = "शुरुआत में दूध कुछ बूंदों जैसा लगता है — यही शिशु के छोटे पेट के लिए ठीक होता है और सुरक्षा देता है।",
                bodyEn = "The earliest thick milk arrives in small drops, perfectly sized for a newborn's tiny tummy.",
            ),
            StorySlide(
                kickerHi = "सुरक्षित नींद",
                kickerEn = "Safe sleep",
                headlineHi = "हर नींद में पीठ के बल सुलाएँ",
                headlineEn = "Back to sleep, flat and clear",
                bodyHi = "शिशु को सख़्त, समतल सतह पर पीठ के बल सुलाएँ — बिना ढीले तकियों, भारी कंबल या खिलौनों के।",
                bodyEn = "Place baby on their back on a firm, flat surface for every sleep, free of loose pillows or heavy blankets.",
            ),
            StorySlide(
                kickerHi = "नाल की देखभाल",
                kickerEn = "Cord care",
                headlineHi = "साफ़ और सूखा रखें",
                headlineEn = "Keep the cord stump dry",
                bodyHi = "डायपर को नाल के नीचे मोड़ें और उस पर कोई घरेलू चीज़ न लगाएँ। लालिमा, पस या बदबू दिखे तो तुरंत दिखाएँ।",
                bodyEn = "Fold nappies below the stump and apply nothing unless advised. Seek care for redness, swelling, or odour.",
            ),
            StorySlide(
                kickerHi = "आपका उबार",
                kickerEn = "Your recovery",
                headlineHi = "आपका आराम भी उतना ही ज़रूरी है",
                headlineEn = "Healing takes gentle time",
                bodyHi = "तेज़ ख़ून, बुख़ार, तेज़ दर्द या दो हफ़्तों से अधिक उदासी रहे तो तुरंत अपनी दाई या डॉक्टर से संपर्क करें।",
                bodyEn = "Reach out promptly for heavy bleeding, fever, strong pain, or low mood that lasts beyond two weeks.",
            ),
        ),
    ),
)

/** Stage-prioritized story decks; strictly postpartum-safe when [postpartum] is true. */
fun storyDecksForStage(week: Int?, postpartum: Boolean): List<StoryDeck> {
    if (postpartum) {
        return curatedStoryDecks.filter { it.postpartumOk }
    }
    val w = week?.coerceIn(4, 42)
    val weekDeck = w?.let { listOf(storyDeckForWeek(it)) }.orEmpty()
    val rest = if (w == null) {
        curatedStoryDecks
    } else {
        val inRange = curatedStoryDecks.filter { w in it.weekMin..it.weekMax }
        val other = curatedStoryDecks.filter { w !in it.weekMin..it.weekMax }
        inRange + other
    }
    return weekDeck + rest
}

/** Converts a bulleted [PracticalGuideArticle] into a crisp 3–6 slide card deck. */
fun storyDeckFromPracticalGuide(
    article: PracticalGuideArticle,
    categoryTitle: String,
): StoryDeck {
    val cleaned = article.body.trim()
    val sections = cleaned.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
    val lead = sections.firstOrNull { !it.startsWith("•") }?.take(220)
        ?: article.title
    val bullets = sections
        .flatMap { it.lines() }
        .map { it.trim() }
        .filter { it.startsWith("•") || it.startsWith("-") }
        .map { it.removePrefix("•").removePrefix("-").trim() }
        .filter { it.isNotEmpty() }

    val slides = mutableListOf<StorySlide>()
    slides += StorySlide(
        kickerHi = categoryTitle,
        kickerEn = categoryTitle,
        headlineHi = article.title,
        headlineEn = article.title,
        bodyHi = lead,
        bodyEn = lead,
        imagePath = article.image,
    )
    val bodySlides = if (bullets.isNotEmpty()) {
        bullets.chunked(2).take(5).mapIndexed { idx, pair ->
            val joined = pair.joinToString("\n\n")
            StorySlide(
                kickerHi = "$categoryTitle · ${idx + 1}",
                kickerEn = "$categoryTitle · ${idx + 1}",
                headlineHi = pair.first().split(".", "—", ":").first().take(54).trim(),
                headlineEn = pair.first().split(".", "—", ":").first().take(54).trim(),
                bodyHi = joined,
                bodyEn = joined,
            )
        }
    } else {
        sections.drop(1).take(4).mapIndexed { idx, para ->
            StorySlide(
                kickerHi = "$categoryTitle · ${idx + 1}",
                kickerEn = "$categoryTitle · ${idx + 1}",
                headlineHi = article.title,
                headlineEn = article.title,
                bodyHi = para.take(260),
                bodyEn = para.take(260),
            )
        }
    }
    slides += bodySlides
    if (slides.size == 1) {
        slides += StorySlide(
            kickerHi = categoryTitle,
            kickerEn = categoryTitle,
            headlineHi = "Remember",
            headlineEn = "Remember",
            bodyHi = "General information only — check with your midwife or doctor for personal guidance.",
            bodyEn = "General information only — check with your midwife or doctor for personal guidance.",
        )
    }
    return StoryDeck(
        id = "guide_story_${article.id}",
        category = StoryCategory.YourBody,
        titleHi = article.title,
        titleEn = article.title,
        hookHi = "Tap through ${slides.size} quick cards",
        hookEn = "Tap through ${slides.size} quick cards",
        readSeconds = (slides.size * 10).coerceIn(25, 90),
        tone = StoryVisualTone.Ivory,
        coverImage = article.image,
        slides = slides,
    )
}

/** Converts a [DailyArticle] into a crisp tap-through card stack. */
fun storyDeckFromDailyArticle(article: DailyArticle, week: Int): StoryDeck {
    val lines = article.body.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val lead = lines.firstOrNull { !it.startsWith("•") }.orEmpty().ifBlank { article.title }
    val bullets = lines.filter { it.startsWith("•") }.map { it.removePrefix("•").trim() }
    val slides = mutableListOf(
        StorySlide(
            kickerHi = "Day ${article.day} · Week $week",
            kickerEn = "Day ${article.day} · Week $week",
            headlineHi = article.title.ifBlank { "Day ${article.day}" },
            headlineEn = article.title.ifBlank { "Day ${article.day}" },
            bodyHi = lead.take(240),
            bodyEn = lead.take(240),
            imagePath = article.image,
        )
    )
    bullets.chunked(2).take(3).forEachIndexed { idx, pair ->
        slides += StorySlide(
            kickerHi = "Day ${article.day} · Note ${idx + 1}",
            kickerEn = "Day ${article.day} · Note ${idx + 1}",
            headlineHi = pair.first().split(".", ":").first().take(52).trim(),
            headlineEn = pair.first().split(".", ":").first().take(52).trim(),
            bodyHi = pair.joinToString("\n\n"),
            bodyEn = pair.joinToString("\n\n"),
        )
    }
    if (article.todo.isNotBlank()) {
        slides += StorySlide(
            kickerHi = "Today's gentle step",
            kickerEn = "Today's gentle step",
            headlineHi = article.todo,
            headlineEn = article.todo,
            bodyHi = "Small consistent habits carry you through each week with steadiness.",
            bodyEn = "Small consistent habits carry you through each week with steadiness.",
        )
    }
    return StoryDeck(
        id = "daily_story_${article.day}",
        category = StoryCategory.ForYourWeek,
        titleHi = article.title.ifBlank { "Day ${article.day}" },
        titleEn = article.title.ifBlank { "Day ${article.day}" },
        hookHi = "${slides.size} quick cards for day ${article.day}",
        hookEn = "${slides.size} quick cards for day ${article.day}",
        readSeconds = (slides.size * 9).coerceIn(25, 75),
        tone = StoryVisualTone.Blush,
        coverImage = article.image,
        slides = slides,
    )
}
