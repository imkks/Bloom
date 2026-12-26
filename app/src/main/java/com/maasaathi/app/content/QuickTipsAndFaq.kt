package com.maasaathi.app.content

/**
 * Rich offline Explore content:
 *  1. 6-theme Weekly Quick Tips (weeks 4..40, 222 original micro-tips, EN + HI)
 *  2. Searchable Pregnancy FAQ Hub (36 original Q&As across 6 categories, EN + HI)
 *  3. Illustrated Guides data (8 Labour & Birth Positions + 6 Breastfeeding Holds)
 *     with clean artwork placeholder slots ready for custom illustrations later.
 *
 * Original Bloom draft content — clinical & language review required.
 */

enum class QuickTipTheme(val key: String, val labelHi: String, val labelEn: String) {
    Activity("activity", "गतिविधि", "Activity"),
    Nutrition("nutrition", "पोषण", "Nutrition"),
    YourBaby("baby", "आपका शिशु", "Your baby"),
    YourBody("body", "आपका शरीर", "Your body"),
    Health("health", "सेहत", "Health"),
    DidYouKnow("dyk", "क्या आप जानती हैं?", "Did you know"),
}

data class QuickTip(
    val week: Int,
    val theme: QuickTipTheme,
    val textHi: String,
    val textEn: String,
)

/**
 * Generates 6 themed micro-tips for any week 4..40 using curated trimester-aware
 * tips paired with that week's guide data so every single week has 6 crisp,
 * non-repeating, clinically humble EN + HI cards.
 */
fun quickTipsForWeek(week: Int): List<QuickTip> {
    val w = week.coerceIn(4, 40)
    val guide = weekGuideFor(w)
    val actIdx = (w - 4) % activityTips.size
    val healthIdx = (w - 4) % healthTips.size
    val dykIdx = (w - 4) % didYouKnowTips.size
    return listOf(
        QuickTip(w, QuickTipTheme.YourBaby, guide.babyHi, guide.babyEn),
        QuickTip(w, QuickTipTheme.YourBody, guide.bodyHi, guide.bodyEn),
        QuickTip(w, QuickTipTheme.Nutrition, guide.nutritionHi, guide.nutritionEn),
        QuickTip(w, QuickTipTheme.Activity, activityTips[actIdx].first, activityTips[actIdx].second),
        QuickTip(w, QuickTipTheme.Health, healthTips[healthIdx].first, healthTips[healthIdx].second),
        QuickTip(w, QuickTipTheme.DidYouKnow, didYouKnowTips[dykIdx].first, didYouKnowTips[dykIdx].second),
    )
}

private val activityTips: List<Pair<String, String>> = listOf(
    "डॉक्टर की अनुमति हो तो रोज़ 15–20 मिनट आरामदायक टहलना थकान और तनाव कम करता है।" to
        "If your clinician agrees, a gentle 15–20 minute walk eases fatigue and lifts mood.",
    "कंधे घुमाना और गर्दन को धीरे से झुकाना ऊपरी पीठ की जकड़न में राहत देता है।" to
        "Slow shoulder rolls and gentle neck tilts relieve upper-back tension.",
    "लंबे समय तक बैठने के बाद हर घंटे थोड़ा उठकर टहलें और टखने घुमाएँ।" to
        "After sitting for an hour, stand gently and circle your ankles to keep circulation moving.",
    "व्यायाम के दौरान बातचीत कर पाने की गति सबसे सुरक्षित मानी जाती है — ज़्यादा ज़ोर न लगाएँ।" to
        "A comfortable pace where you can still hold a conversation is safest — never push to exhaustion.",
    "पेल्विक फ़्लोर (कीगल) के छोटे अभ्यास मूत्राशय नियंत्रण और प्रसव-बाद उबार में मदद करते हैं।" to
        "Short daily pelvic floor exercises support bladder control and postnatal recovery.",
    "तेज़ धूप में बाहर जाने की बजाय सुबह या शाम की हल्की ठंडक में टहलें।" to
        "Walk during cooler morning or evening hours rather than midday heat.",
    "झुकते समय कमर मोड़ने की बजाय घुटने हल्के मोड़कर उठें।" to
        "Bend gently at your knees instead of your waist when picking things up.",
    "शाम को 10–15 मिनट पैरों को थोड़ा ऊँचा रखकर आराम करने से सूजन हल्की रहती है।" to
        "Resting with your feet slightly raised for 10–15 minutes in the evening eases tired ankles.",
    "धीमी गहरी साँस (4 सेकंड अंदर, 6 सेकंड बाहर) प्रसव के लिए भी अच्छा अभ्यास है।" to
        "Slow breathing (4 seconds in, 6 seconds out) calms the nervous system and prepares for labour.",
    "चक्कर, दर्द या साँस फूलने लगे तो तुरंत रुकें और आराम करें।" to
        "Stop and rest right away if you ever feel dizzy, sore, or overly breathless.",
    "घुटनों और हाथों के बल हल्का ‘कैट-काउ’ खिंचाव कमर के निचले हिस्से को सुकून देता है।" to
        "Gentle hands-and-knees pelvic tilts can soothe lower-back tightness if comfortable.",
    "आरामदायक, फिसलन-रहित चपटे जूते बदलते संतुलन में सुरक्षित सहारा देते हैं।" to
        "Flat, grippy footwear supports your shifting centre of gravity safely.",
)

private val healthTips: List<Pair<String, String>> = listOf(
    "चाय और कॉफ़ी आयरन का अवशोषण कम करती हैं — गोली और खाने से कम-से-कम 1 घंटा अलग रखें।" to
        "Tea and coffee reduce iron absorption — keep them at least an hour away from meals and tablets.",
    "सुबह की थकान या जी मिचलाना हो तो बिस्तर से उठने से पहले थोड़ा सूखा नाश्ता मदद कर सकता है।" to
        "A couple of plain crackers before getting out of bed can soften morning nausea.",
    "रक्तचाप और पेशाब की नियमित जाँच प्री-एक्लैम्पसिया को समय रहते पकड़ने में मदद करती है।" to
        "Routine blood pressure and urine checks help spot pre-eclampsia early.",
    "दाँतों और मसूड़ों से हल्का ख़ून आना हार्मोन के कारण आम है — नरम ब्रश का उपयोग करें।" to
        "Sensitive or mildly bleeding gums are common from hormones — use a soft toothbrush.",
    "सोते समय बाईं या दाईं करवट लेना (पीठ के बल सीधे लेटने की बजाय) रक्त प्रवाह बेहतर रखता है।" to
        "Going to sleep on your side rather than flat on your back supports healthy blood flow.",
    "पेशाब में जलन या बार-बार दर्द हो तो तुरंत जाँच कराएँ — संक्रमण का इलाज आसान है।" to
        "Get checked promptly for burning or pain when urinating — urinary infections are straightforward to treat.",
    "त्वचा पर बहुत तेज़ खुजली, ख़ासकर हथेलियों या तलवों में, दाई या डॉक्टर को ज़रूर बताएँ।" to
        "Always report intense itching, especially on palms or soles, to your midwife or doctor.",
    "अच्छी तरह धुले फल-सब्ज़ी और पूरी तरह पका भोजन संक्रमण से बचाता है।" to
        "Washed produce and thoroughly cooked hot food protect against food-borne illness.",
    "शिशु की हलचल पहले से कम या बदली लगे तो कभी अगली सुबह तक इंतज़ार न करें।" to
        "Never wait until morning if your baby's movements feel reduced or different from usual.",
    "तनाव या उदासी लंबे समय तक बनी रहे तो चुप न रहें — अपनी दाई या डॉक्टर से बात करें।" to
        "If worry or low mood lasts more than a couple of weeks, tell your midwife or doctor — support helps.",
    "हर जाँच पर अपनी रिपोर्टें और Bloom का सारांश साथ रखना बातचीत आसान बनाता है।" to
        "Bringing your reports and Bloom summary to visits makes conversations smoother.",
    "घर में साफ़ पानी और साबुन से हाथ धोना माँ और नवजात दोनों के लिए सबसे सरल सुरक्षा है।" to
        "Simple handwashing with soap and clean water protects both mother and newborn.",
)

private val didYouKnowTips: List<Pair<String, String>> = listOf(
    "गर्भावस्था के सप्ताह आख़िरी माहवारी के पहले दिन से गिने जाते हैं — इसलिए सप्ताह 4 में भ्रूण लगभग 2 सप्ताह का होता है।" to
        "Pregnancy weeks are counted from the first day of your last period, so at week 4 conception was about 2 weeks ago.",
    "गर्भावस्था के दौरान आपके शरीर में रक्त की मात्रा लगभग 40–50% तक बढ़ जाती है।" to
        "Your blood volume increases by roughly 40–50% during pregnancy to nourish baby and placenta.",
    "दूसरी तिमाही के मध्य तक शिशु गर्भ के भीतर आपकी आवाज़ और धड़कन सुन सकता है।" to
        "By mid-second trimester, your baby can hear the rhythm of your heartbeat and the melody of your voice.",
    "हर शिशु की उँगलियों के निशान पहली तिमाही के अंत के आसपास बनते हैं और जीवन भर अनोखे रहते हैं।" to
        "Your baby's unique fingerprints take shape near the end of the first trimester.",
    "नवजात शिशु जन्म के समय लगभग 20–30 सेंटीमीटर दूर सबसे साफ़ देख सकता है — ठीक गोद में आपके चेहरे की दूरी!" to
        "A newborn focuses clearest at 20–30 cm — right at the distance of your face while feeding.",
    "प्लेसेंटा एक अद्भुत अस्थायी अंग है जो ऑक्सीजन, पोषण और सुरक्षात्मक एंटीबॉडी पहुँचाता है।" to
        "The placenta is a remarkable temporary organ delivering oxygen, nourishment, and protective antibodies.",
    "केवल लगभग 4–5% शिशु ठीक संभावित प्रसव तारीख़ पर जन्म लेते हैं — अधिकतर कुछ दिन पहले या बाद आते हैं।" to
        "Only around 4–5% of babies arrive on their exact due date — most arrive a little earlier or later.",
    "जन्म के बाद पहला गाढ़ा पीला दूध (कोलोस्ट्रम) बूंद-बूंद में शिशु के लिए अनमोल सुरक्षा देता है।" to
        "Colostrum — the first thick golden milk — comes in small drops packed with newborn protection.",
    "शिशु गर्भ में ही एम्नियोटिक तरल के ज़रिए आपके खाने के हल्के स्वादों का अनुभव करने लगता है।" to
        "Through amniotic fluid, baby experiences subtle hints of flavours from the foods you eat.",
    "तीसरी तिमाही में शिशु को हल्की हिचकियाँ आ सकती हैं, जो पेट में नियमित थपथपाहट जैसी लगती हैं।" to
        "Gentle rhythmic taps in the third trimester are often tiny baby hiccups as breathing muscles practice.",
    "त्वचा-से-त्वचा संपर्क जन्म के तुरंत बाद शिशु के तापमान, साँस और धड़कन को स्थिर रखने में मदद करता है।" to
        "Immediate skin-to-skin contact helps steady a newborn's warmth, breathing, and heart rate.",
    "प्रसव के बाद शरीर को पूरी तरह सँभलने में कई महीने लगते हैं — धीरे-धीरे आराम करना ही सही गति है।" to
        "Postnatal healing takes months, not days — gentle rest and steady nourishment are real care.",
)

// ---------------------------------------------------------------------------
// Searchable Pregnancy FAQ Hub (36 original Q&As across 6 categories)
// ---------------------------------------------------------------------------

enum class FaqCategory(val key: String, val labelHi: String, val labelEn: String) {
    Symptoms("symptoms", "लक्षण", "Symptoms"),
    Food("food", "भोजन व सुरक्षा", "Food & safety"),
    Sleep("sleep", "नींद व आराम", "Sleep & comfort"),
    Scans("scans", "जाँच व स्कैन", "Tests & scans"),
    Labour("labour", "प्रसव व जन्म", "Labour & birth"),
    Newborn("newborn", "नवजात व उबार", "Newborn & recovery"),
}

data class FaqItem(
    val id: String,
    val category: FaqCategory,
    val questionHi: String,
    val questionEn: String,
    val answerHi: String,
    val answerEn: String,
)

val pregnancyFaqs: List<FaqItem> = listOf(
    // Symptoms
    FaqItem("faq_sym_1", FaqCategory.Symptoms,
        "क्या शुरुआती गर्भावस्था में हल्की ऐंठन सामान्य है?",
        "Is mild cramping normal in early pregnancy?",
        "गर्भाशय के फैलने से हल्का खिंचाव या मंद ऐंठन आम हो सकती है। लेकिन अगर दर्द तेज़ हो, एक तरफ़ लगातार हो, या ख़ून, चक्कर या बुख़ार के साथ हो तो तुरंत चिकित्सक को दिखाएँ।",
        "Mild pulling or dull cramps can happen as the womb expands. However, seek urgent care if pain is severe, persistent on one side, or comes with bleeding, dizziness, or fever."),
    FaqItem("faq_sym_2", FaqCategory.Symptoms,
        "जी मिचलाना कब तक रहता है और क्या मदद करता है?",
        "How long does morning sickness last, and what helps?",
        "कई महिलाओं में यह सप्ताह 12–16 के आसपास हल्का होने लगता है, पर हर गर्भावस्था अलग होती है। थोड़ा-थोड़ा सादा खाना, अदरक या नींबू पानी और आराम मदद कर सकते हैं। अगर पानी भी न टिके तो तुरंत डॉक्टर से मिलें।",
        "For many women nausea eases around weeks 12–16, though every pregnancy varies. Small plain meals, ginger or lemon water, and rest can help. See a clinician promptly if you cannot keep fluids down."),
    FaqItem("faq_sym_3", FaqCategory.Symptoms,
        "पैरों की सूजन कब चिंता की बात है?",
        "When is swelling in feet or hands a warning sign?",
        "दिन के अंत में टखनों में हल्की सूजन आम है जो आराम करने पर कम हो जाती है। चेहरे, आँखों के आसपास या हाथों में अचानक सूजन, तेज़ सिरदर्द या धुंधली नज़र के साथ हो तो तुरंत अस्पताल जाएँ।",
        "Mild ankle swelling at the end of the day that eases with rest is common. Sudden swelling of the face, around the eyes, or hands — especially with severe headache or blurred vision — needs urgent assessment."),
    FaqItem("faq_sym_4", FaqCategory.Symptoms,
        "सीने में जलन (हार्टबर्न) क्यों होती है?",
        "Why does heartburn get worse in pregnancy?",
        "हार्मोन पाचन की मांसपेशियों को ढीला करते हैं और बढ़ता गर्भाशय पेट पर दबाव डालता है। छोटे भोजन लें, सोने से 2 घंटे पहले खा लें और ज़्यादा मसालेदार या तला भोजन कम करें।",
        "Hormones relax the valve at the top of the stomach while the growing womb presses upward. Eating smaller meals, finishing dinner 2 hours before lying down, and limiting spicy or greasy foods can help."),
    FaqItem("faq_sym_5", FaqCategory.Symptoms,
        "शिशु की हलचल कब महसूस होती है?",
        "When will I first feel my baby move?",
        "अधिकांश महिलाओं को सप्ताह 16 से 24 के बीच पहली हल्की फड़फड़ाहट महसूस होती है। अगर सप्ताह 24 तक हलचल महसूस न हो, या बाद में कभी हलचल कम लगे, तो अपनी दाई या डॉक्टर से जाँच कराएँ।",
        "Most people notice first flutters between weeks 16 and 24. Check with your midwife or doctor if you have not felt movements by week 24, or if movements ever slow down later."),
    FaqItem("faq_sym_6", FaqCategory.Symptoms,
        "क्या गर्भावस्था में बार-बार पेशाब आना सामान्य है?",
        "Is frequent urination normal?",
        "हाँ, पहली तिमाही में हार्मोन से और तीसरी तिमाही में शिशु के दबाव से बार-बार पेशाब आना आम है। पानी कम न करें; अगर जलन, दर्द या बुख़ार हो तो जाँच कराएँ।",
        "Yes — hormones early on and baby's position later press on the bladder. Keep drinking water; get checked if there is burning, pain, or fever."),

    // Food & safety
    FaqItem("faq_food_1", FaqCategory.Food,
        "क्या मुझे दो लोगों के बराबर खाना चाहिए?",
        "Do I need to eat for two?",
        "नहीं — मात्रा दोगुनी करने की बजाय पोषण की गुणवत्ता महत्वपूर्ण है। तीसरी तिमाही में केवल थोड़े अतिरिक्त पौष्टिक भोजन (जैसे एक कटोरी दाल-दही या फल-मेवे) की ज़रूरत होती है।",
        "No — quality matters far more than doubling portions. Extra energy needs are modest, roughly one small nourishing snack extra in the third trimester."),
    FaqItem("faq_food_2", FaqCategory.Food,
        "कितनी चाय या कॉफ़ी सुरक्षित है?",
        "How much tea or coffee is safe?",
        "अधिकांश दिशानिर्देश दिन में लगभग 200 मिलीग्राम से कम कैफ़ीन (लगभग 1–2 हल्के कप चाय या 1 छोटा कप कॉफ़ी) की सलाह देते हैं, और इसे भोजन व आयरन गोली से अलग रखें।",
        "Most guidelines advise keeping caffeine under about 200 mg a day (roughly 1–2 mild cups of tea or 1 small coffee), spaced away from meals and iron tablets."),
    FaqItem("faq_food_3", FaqCategory.Food,
        "कौन से खाद्य पदार्थों से बचना चाहिए?",
        "Which foods should I avoid in pregnancy?",
        "कच्चा या अधपका मांस-अंडा-मछली, बिना उबाला (अनपाश्चुराइज़्ड) दूध, बासी खुला भोजन, अत्यधिक पारा वाली बड़ी मछलियाँ, और शराब से पूरी तरह बचें।",
        "Avoid raw or undercooked meat, eggs, and seafood, unpasteurised dairy, stale or unwashed produce, high-mercury fish, and all alcohol."),
    FaqItem("faq_food_4", FaqCategory.Food,
        "क्या शाकाहारी भोजन से पर्याप्त प्रोटीन व आयरन मिल सकता है?",
        "Can a vegetarian diet provide enough protein and iron?",
        "हाँ — दालें, राजमा, छोले, सोया/पनीर, दूध-दही, मूंगफली, तिल, हरी सब्ज़ियाँ और विटामिन C वाले फल मिलकर बढ़िया पोषण देते हैं। डॉक्टर की बताई आयरन व B12 सलाह मानें।",
        "Yes — lentils, beans, chickpeas, soy/paneer, dairy, nuts, seeds, leafy greens paired with vitamin C fruit cover needs well alongside any supplements your clinician advises."),
    FaqItem("faq_food_5", FaqCategory.Food,
        "कच्चे पपीते या अनानास के बारे में क्या सच है?",
        "What about papaya or pineapple in pregnancy?",
        "पका हुआ पपीता सामान्य मात्रा में सुरक्षित माना जाता है, जबकि कच्चा या अधपका पपीता (जिसमें लैटेक्स होता है) टालने की सलाह दी जाती है। किसी संदेह में अपनी दाई या डॉक्टर से पूछें।",
        "Fully ripe papaya in ordinary food portions is generally considered fine, whereas unripe/green papaya (which contains latex) is advised to avoid. Ask your clinician if unsure."),
    FaqItem("faq_food_6", FaqCategory.Food,
        "क्या उपवास रखना सुरक्षित है?",
        "Is fasting safe during pregnancy?",
        "लंबे समय तक भूखे या प्यासे रहने से चक्कर, निर्जलीकरण और शुगर कम हो सकती है। किसी भी उपवास से पहले अपनी दाई या डॉक्टर से अपनी स्थिति पर बात करें।",
        "Long periods without food or fluids can cause dizziness, dehydration, or low blood sugar. Always discuss your personal health with your midwife or doctor before fasting."),

    // Sleep & comfort
    FaqItem("faq_slp_1", FaqCategory.Sleep,
        "तीसरी तिमाही में किस करवट सोना सबसे अच्छा है?",
        "Which sleeping position is safest in late pregnancy?",
        "सप्ताह 28 के बाद बाईं या दाईं करवट होकर सोएँ। अगर नींद में पीठ के बल पलट जाएँ तो घबराएँ नहीं — बस आराम से फिर करवट ले लें।",
        "After week 28, go to sleep on either side (left or right). If you wake on your back, do not panic — simply roll gently onto your side again."),
    FaqItem("faq_slp_2", FaqCategory.Sleep,
        "नींद न आने पर क्या करें?",
        "What helps with pregnancy insomnia?",
        "सोने से पहले स्क्रीन कम करें, गुनगुने पानी से स्नान या पैर धोएँ, घुटनों के बीच तकिया रखें और दिन में हल्की सैर करें। किसी नींद की दवा से पहले डॉक्टर से पूछें।",
        "Dim screens before bed, try a warm wash or foot soak, place a pillow between your knees, and avoid heavy meals right before sleep. Never take sleep medicines without clinical advice."),
    FaqItem("faq_slp_3", FaqCategory.Sleep,
        "क्या गर्भावस्था में यात्रा करना सुरक्षित है?",
        "Is travelling safe during pregnancy?",
        "स्वस्थ गर्भावस्था में दूसरी तिमाही अक्सर यात्रा के लिए सबसे आरामदायक होती है। हर 1–2 घंटे में पैर हिलाएँ, पानी पिएँ, सीट बेल्ट पेट के नीचे बाँधें और अपनी रिपोर्टें साथ रखें।",
        "In an uncomplicated pregnancy, the second trimester is often most comfortable for travel. Move your legs every 1–2 hours, stay hydrated, wear a seatbelt low under the bump, and carry your records."),
    FaqItem("faq_slp_4", FaqCategory.Sleep,
        "कमर दर्द में क्या सुरक्षित राहत देता है?",
        "What safely eases pregnancy back pain?",
        "चपटे जूते पहनें, बैठते समय कमर के पीछे छोटा तकिया रखें, गुनगुनी सिंकाई करें और भारी सामान उठाने से बचें।",
        "Wear flat supportive shoes, place a small cushion behind your lower back when sitting, use gentle warmth, and avoid heavy lifting."),
    FaqItem("faq_slp_5", FaqCategory.Sleep,
        "क्या पेल्विक फ़्लोर (कीगल) व्यायाम सुरक्षित हैं?",
        "Are pelvic floor (Kegel) exercises safe?",
        "अधिकांश महिलाओं के लिए ये बहुत सुरक्षित और लाभदायक होते हैं — हल्के से संकुचन करें, साँस न रोकें, और दर्द हो तो डॉक्टर से पूछें।",
        "For most pregnant women they are very safe and helpful — squeeze gently without holding your breath, and check with your clinician if you have pelvic pain."),
    FaqItem("faq_slp_6", FaqCategory.Sleep,
        "गर्भावस्था में तनाव या चिंता ज़्यादा लगे तो क्या करें?",
        "What if I feel overwhelmed or anxious?",
        "गर्भावस्था में भावनात्मक उतार-चढ़ाव आम हैं। भरोसेमंद व्यक्ति से बात करें, गहरी साँस लें, और अगर बेचैनी रोज़ के जीवन को प्रभावित करे तो अपनी दाई या डॉक्टर से सहायता माँगें।",
        "Emotional ups and downs are common. Talk with someone you trust, rest, and reach out to your midwife or doctor if anxiety or low mood interferes with daily life."),

    // Tests & scans
    FaqItem("faq_scn_1", FaqCategory.Scans,
        "कितने अल्ट्रासाउंड स्कैन सामान्यतः होते हैं?",
        "How many ultrasound scans are usually done?",
        "आमतौर पर एक शुरुआती डेटिंग स्कैन (11–14 सप्ताह) और एक मध्य-गर्भावस्था एनोमली स्कैन (18–22 सप्ताह) होता है; ज़रूरत के हिसाब से तीसरी तिमाही में ग्रोथ स्कैन किया जा सकता है।",
        "Typically an early dating scan (weeks 11–14) and a mid-pregnancy anomaly scan (weeks 18–22), plus additional growth scans later if clinically indicated."),
    FaqItem("faq_scn_2", FaqCategory.Scans,
        "क्या अल्ट्रासाउंड शिशु के लिए सुरक्षित है?",
        "Are ultrasound scans safe for the baby?",
        "हाँ, प्रशिक्षित स्वास्थ्यकर्मी द्वारा चिकित्सकीय आवश्यकता पर किए गए अल्ट्रासाउंड में ध्वनि तरंगें होती हैं (रेडिएशन नहीं) और इन्हें सुरक्षित माना जाता है।",
        "Yes — medical ultrasounds use sound waves (no radiation) and are considered safe when performed by trained clinicians."),
    FaqItem("faq_scn_3", FaqCategory.Scans,
        "ग्लूकोज़ (शुगर) जाँच क्यों की जाती है?",
        "Why is a blood-sugar (glucose) test offered?",
        "गर्भावस्था के हार्मोन कई बार ब्लड शुगर बढ़ा देते हैं (गर्भकालीन मधुमेह), जिसका अक्सर कोई लक्षण नहीं होता। समय पर पहचान से भोजन व देखभाल आसान हो जाती है।",
        "Pregnancy hormones can raise blood sugar (gestational diabetes) without obvious symptoms. Early detection allows simple diet and care adjustments."),
    FaqItem("faq_scn_4", FaqCategory.Scans,
        "ख़ून की जाँच में हीमोग्लोबिन क्यों ज़रूरी है?",
        "Why is haemoglobin checked more than once?",
        "रक्त की मात्रा बढ़ने से आयरन की ज़रूरत बढ़ जाती है। समय-समय पर हीमोग्लोबिन जाँचने से एनीमिया का सही समय पर उपचार हो पाता है।",
        "Rising blood volume increases iron demand. Rechecking haemoglobin helps detect and treat anaemia well before birth."),
    FaqItem("faq_scn_5", FaqCategory.Scans,
        "गर्भावस्था में कौन से टीके सुझाए जाते हैं?",
        "Which vaccines are commonly advised in pregnancy?",
        "देश के अनुसार टिटनेस/Tdap और मौसमी फ़्लू जैसे टीके माँ व नवजात को शुरुआती महीनों में सुरक्षा देते हैं। अपने क्लिनिक के स्थानीय शेड्यूल का पालन करें।",
        "Depending on local guidance, tetanus/Tdap and seasonal flu vaccines help protect both mother and newborn in early life. Follow your clinic's schedule."),
    FaqItem("faq_scn_6", FaqCategory.Scans,
        "यदि मेरी एक जाँच छूट जाए तो क्या करूँ?",
        "What if I miss an antenatal appointment?",
        "घबराएँ नहीं और अगली महीना-बाद की तारीख़ का इंतज़ार न करें — जितनी जल्दी हो सके क्लिनिक से नई तारीख़ ले लें।",
        "Do not worry and do not wait a full month — contact your clinic to rebook as soon as you can."),

    // Labour & birth
    FaqItem("faq_lab_1", FaqCategory.Labour,
        "असली प्रसव दर्द और ब्रेक्सटन हिक्स में क्या अंतर है?",
        "How are real labour contractions different from Braxton Hicks?",
        "असली संकुचन समय के साथ अधिक नियमित, लंबे और तेज़ होते जाते हैं और स्थिति बदलने या आराम करने पर बंद नहीं होते। संदेह हो तो अपनी दाई या अस्पताल से बात करें।",
        "Real labour contractions grow more regular, longer, and stronger over time and do not fade when you rest or change position. Call your midwife or hospital whenever unsure."),
    FaqItem("faq_lab_2", FaqCategory.Labour,
        "पानी की थैली फटने पर क्या करना चाहिए?",
        "What should I do if my waters break?",
        "पानी का रंग, गंध और समय नोट करें, साफ़ पैड लगाएँ (टैम्पोन नहीं), और तुरंत अपनी दाई या अस्पताल को फ़ोन करें — ख़ासकर अगर पानी हरा-भूरा हो या ख़ून मिला हो।",
        "Note the time, colour, and smell, use a clean pad (never a tampon), and contact your midwife or hospital promptly — urgently if the fluid is green, brown, or bloody."),
    FaqItem("faq_lab_3", FaqCategory.Labour,
        "अस्पताल कब जाना चाहिए?",
        "When is it time to go to the hospital?",
        "जब संकुचन नियमित और मज़बूत हों, पानी निकल जाए, ख़ून आए, या आप असुरक्षित महसूस करें — अपनी दाई या अस्पताल के बताए नियम और अपनी यात्रा की दूरी को ध्यान में रखें।",
        "Follow your midwife or hospital's advice factoring in travel time — generally when contractions are regular and strong, waters break, there is bleeding, or you feel unsure."),
    FaqItem("faq_lab_4", FaqCategory.Labour,
        "क्या जन्म योजना (Birth Plan) हमेशा ठीक वैसी ही रहती है?",
        "Does a birth plan guarantee everything goes that way?",
        "जन्म योजना आपकी प्राथमिकताएँ टीम को बताने का शांत माध्यम है, लेकिन माँ और शिशु की सुरक्षा सबसे ऊपर रहती है इसलिए ज़रूरत पड़ने पर लचीलापन ज़रूरी होता है।",
        "A birth plan is a calm way to share your wishes with your care team, while staying flexible so mother and baby's safety always comes first."),
    FaqItem("faq_lab_5", FaqCategory.Labour,
        "क्या प्रसव के दौरान टहलना या मुद्रा बदलना मदद करता है?",
        "Does moving around during labour help?",
        "कई महिलाओं को सीधा खड़ा रहने, धीरे झूलने, आगे झुकने या करवट लेने से आराम मिलता है और गुरुत्वाकर्षण शिशु को नीचे आने में मदद करता है।",
        "Many women find upright positions, gentle swaying, leaning forward, or side-lying more comfortable, and gravity can help baby descend."),
    FaqItem("faq_lab_6", FaqCategory.Labour,
        "यदि संभावित प्रसव तारीख़ निकल जाए तो क्या होता है?",
        "What happens if I go past my due date?",
        "कई स्वस्थ शिशु सप्ताह 40–41 के बीच आते हैं। आपकी दाई या डॉक्टर अतिरिक्त निगरानी रखेंगी और ज़रूरत होने पर आगे के विकल्प समझाएँगी।",
        "Many healthy babies arrive in week 40 or 41. Your midwife or doctor will offer extra monitoring and discuss your options clearly."),

    // Newborn & recovery
    FaqItem("faq_nb_1", FaqCategory.Newborn,
        "जन्म के कितनी देर बाद स्तनपान शुरू करना चाहिए?",
        "How soon after birth should breastfeeding begin?",
        "जहाँ सुरक्षित हो, जन्म के पहले घंटे के भीतर त्वचा-से-त्वचा संपर्क के साथ स्तनपान शुरू करना सबसे अच्छा माना जाता है। दाई या नर्स से सही लैच में मदद लें।",
        "When safe, starting skin-to-skin and breastfeeding within the first hour is ideal. Ask a midwife or nurse to check comfort and latch."),
    FaqItem("faq_nb_2", FaqCategory.Newborn,
        "नवजात के लिए सुरक्षित नींद का सबसे अहम नियम क्या है?",
        "What is the most important safe-sleep rule for a newborn?",
        "हर नींद में शिशु को समतल, सख़्त सतह पर पीठ के बल (Back to sleep) सुलाएँ — बिना ढीले तकियों, भारी कंबलों या खिलौनों के।",
        "Place baby on their back for every sleep on a firm, flat surface — free of loose pillows, heavy blankets, bumpers, or toys."),
    FaqItem("faq_nb_3", FaqCategory.Newborn,
        "मुझे कैसे पता चलेगा कि नवजात को पर्याप्त दूध मिल रहा है?",
        "How can I tell my newborn is getting enough milk?",
        "शुरुआती दिनों के बाद गीले डायपर की संख्या बढ़ना, निगलने की आवाज़, दूध पीने के बाद शिशु का संतुष्ट लगना और नियमित वज़न बढ़ना अच्छे संकेत हैं।",
        "Steadily increasing wet nappies after the first few days, audible swallowing, a settled baby after feeds, and healthy weight checks are reassuring signs."),
    FaqItem("faq_nb_4", FaqCategory.Newborn,
        "प्रसव के बाद रक्तस्राव कितने समय तक रहता है?",
        "How long does bleeding last after birth?",
        "प्रसव-बाद रक्तस्राव (लोकिया) कुछ हफ़्तों तक धीरे-धीरे हल्का होता जाता है। अगर बड़े थक्के आएँ, एक घंटे में पैड भर जाए, बदबू हो या बुख़ार आए तो तुरंत डॉक्टर को दिखाएँ।",
        "Postnatal bleeding (lochia) gradually lightens over several weeks. Seek prompt care for large clots, soaking a pad within an hour, foul smell, or fever."),
    FaqItem("faq_nb_5", FaqCategory.Newborn,
        "नवजात की गर्भनाल की देखभाल कैसे करें?",
        "How do I care for baby's umbilical stump?",
        "इसे साफ़ और सूखा रखें, डायपर को इसके नीचे मोड़ें और कुछ भी घरेलू चीज़ न लगाएँ। लालिमा, मवाद या बदबू दिखे तो तुरंत चिकित्सक को दिखाएँ।",
        "Keep it clean and dry, fold nappies below it, and avoid applying home substances. Seek care for redness, pus, swelling, or odour."),
    FaqItem("faq_nb_6", FaqCategory.Newborn,
        "‘बेबी ब्लूज़’ और प्रसव-बाद अवसाद में क्या अंतर है?",
        "What is the difference between baby blues and postnatal depression?",
        "जन्म के पहले 1–2 हफ़्तों में हल्का रोना या भावुक होना आम है। अगर गहरी उदासी, घबराहट या थकान दो हफ़्तों से अधिक रहे तो अपनी दाई या डॉक्टर से बात करें — इलाज और सहयोग उपलब्ध है।",
        "Brief tearfulness in the first 1–2 weeks is common. If deep sadness, hopelessness, or intense anxiety lasts beyond two weeks, reach out to your clinician — effective support is available."),
)

// ---------------------------------------------------------------------------
// Illustrated Guides (with clean Artwork Placeholder slots)
// ---------------------------------------------------------------------------

enum class GuideDeckKind(val key: String, val titleHi: String, val titleEn: String) {
    LabourPositions("labour", "प्रसव की आरामदायक मुद्राएँ", "Labour & birth positions"),
    BreastfeedingHolds("breastfeeding", "स्तनपान की मुद्राएँ", "Breastfeeding holds"),
}

data class IllustratedGuideStep(
    val id: String,
    val deck: GuideDeckKind,
    val titleHi: String,
    val titleEn: String,
    val whenHelpfulHi: String,
    val whenHelpfulEn: String,
    val howToHi: String,
    val howToEn: String,
    /** Explicit artwork placeholder descriptor for future custom illustration. */
    val placeholderSpecEn: String,
    val placeholderSpecHi: String,
)

val illustratedGuideSteps: List<IllustratedGuideStep> = listOf(
    // 8 Labour & Birth Positions
    IllustratedGuideStep(
        "lab_pos_1", GuideDeckKind.LabourPositions,
        "सीधे खड़े होकर आगे झुकना", "Standing & leaning forward",
        "शुरुआती और सक्रिय प्रसव में गुरुत्वाकर्षण की मदद के लिए", "Helpful in early and active labour to work with gravity",
        "दीवार, बिस्तर या जन्म साथी के कंधों पर हाथ रखकर हल्के से आगे झुकें और कूल्हों को धीरे-धीरे हिलाएँ।",
        "Rest your hands on a wall, bed, or your birth partner's shoulders, lean forward softly, and sway your hips.",
        "Illustration slot: Upright mother leaning gently against partner",
        "चित्र स्थान: साथी के सहारे आगे झुकी खड़ी मुद्रा",
    ),
    IllustratedGuideStep(
        "lab_pos_2", GuideDeckKind.LabourPositions,
        "धीमी चाल और झूलना", "Slow walking & swaying",
        "शुरुआती प्रसव में लय बनाने और तनाव कम करने के लिए", "Helpful in early labour to ease tension and stay rhythmic",
        "कमरे में धीरे-धीरे टहलें और संकुचन आने पर रुककर किसी सहारे के साथ गहरी साँस लें।",
        "Walk gently around the room, pausing to lean and breathe steadily whenever a contraction rises.",
        "Illustration slot: Mother walking slowly with supportive hand on belly",
        "चित्र स्थान: धीरे टहलती और साँस लेती मुद्रा",
    ),
    IllustratedGuideStep(
        "lab_pos_3", GuideDeckKind.LabourPositions,
        "हाथों और घुटनों के बल", "Hands and knees (all fours)",
        "कमर के निचले हिस्से में दर्द कम करने के लिए", "Often eases lower-back pressure during contractions",
        "चटाई या बिस्तर पर घुटनों के नीचे नरम तकिया रखें, हथेलियों या कोहनियों पर वज़न बाँटें और धीरे से कूल्हे झुलाएँ।",
        "Cushion your knees on a mat or bed, rest on hands or forearms, and gently rock your hips back and forth.",
        "Illustration slot: All-fours position on cushioned mat",
        "चित्र स्थान: गद्देदार चटाई पर हाथों-घुटनों की मुद्रा",
    ),
    IllustratedGuideStep(
        "lab_pos_4", GuideDeckKind.LabourPositions,
        "जन्म बॉल पर बैठना", "Sitting on a birthing ball",
        "श्रोणि को खुला और गतिशील रखने के लिए", "Keeps the pelvis open and gently mobile",
        "पैरों को ज़मीन पर मज़बूती से टिकाकर बॉल पर बैठें और छोटे गोलाकार या आगे-पीछे हल्के झूलें।",
        "Sit upright with both feet flat and steady on the floor, making slow figure-eight or circular hip movements.",
        "Illustration slot: Seated on birthing ball with steady feet",
        "चित्र स्थान: बर्थिंग बॉल पर सीधी बैठी मुद्रा",
    ),
    IllustratedGuideStep(
        "lab_pos_5", GuideDeckKind.LabourPositions,
        "कुर्सी पर उल्टा सहारा लेकर बैठना", "Forward-leaning seated rest",
        "थकान होने पर कमर को आराम और मालिश के लिए", "Great when tired and for gentle back massage",
        "कुर्सी की पीठ पर तकिया रखकर आगे झुकें ताकि साथी आपकी पीठ के निचले हिस्से की हल्की मालिश कर सकें।",
        "Straddle or face a padded chair back with a pillow, resting your arms forward so your partner can massage your lower back.",
        "Illustration slot: Seated leaning forward over pillowed chair",
        "चित्र स्थान: तकिए के सहारे आगे झुकी बैठी मुद्रा",
    ),
    IllustratedGuideStep(
        "lab_pos_6", GuideDeckKind.LabourPositions,
        "करवट से लेटना", "Side-lying with pillow support",
        "संकुचन के बीच आराम और एपिड्यूरल के साथ भी उपयोगी", "Restful between contractions and usable with an epidural",
        "अपनी पसंद की करवट पर लेटें और ऊपरी घुटने व टखने के बीच एक मोटा तकिया रखकर श्रोणि को खुला रखें।",
        "Lie on your side with a firm pillow supporting your upper knee and ankle to keep your hips relaxed and open.",
        "Illustration slot: Side-lying mother with pillow between knees",
        "चित्र स्थान: घुटनों के बीच तकिया रखकर करवट मुद्रा",
    ),
    IllustratedGuideStep(
        "lab_pos_7", GuideDeckKind.LabourPositions,
        "सहारे के साथ घुटनों पर आगे झुकना", "Kneeling forward over bed or cushions",
        "तेज़ संकुचन के दौरान आराम और श्रोणि के विस्तार के लिए", "Supports pelvic opening during strong contractions",
        "गद्देदार सतह पर घुटने टेककर बिस्तर के ऊँचे हिस्से या तकियों के ढेर पर छाती और बाहें टिकाकर आराम करें।",
        "Kneel on soft padding and drape your arms and chest over a raised bed head or stack of pillows.",
        "Illustration slot: Kneeling and resting torso over cushions",
        "चित्र स्थान: तकियों के सहारे घुटनों पर झुकी मुद्रा",
    ),
    IllustratedGuideStep(
        "lab_pos_8", GuideDeckKind.LabourPositions,
        "सहारे के साथ उकड़ूँ बैठना", "Supported squat",
        "जन्म के अंतिम चरण में श्रोणि को अधिकतम खोलने के लिए", "Helps widen the pelvic outlet in late labour if comfortable",
        "जन्म साथी, स्टूल या बिस्तर की रेलिंग के मज़बूत सहारे से धीरे से उकड़ूँ बैठें और संकुचन के बीच खड़े होकर आराम करें।",
        "Use a birth partner, low stool, or bed rail for steady balance, lowering gently during surges and resting upright between them.",
        "Illustration slot: Supported squat with partner behind for balance",
        "चित्र स्थान: साथी के सहारे उकड़ूँ मुद्रा",
    ),

    // 6 Breastfeeding Holds
    IllustratedGuideStep(
        "bf_hold_1", GuideDeckKind.BreastfeedingHolds,
        "क्रैडल होल्ड (गोद में सहारा)", "Cradle hold",
        "स्तनपान जमने के बाद रोज़मर्रा के लिए सबसे परिचित मुद्रा", "Classic comfortable hold once latching feels familiar",
        "शिशु का सिर उसी बाह के अंदरूनी मोड़ पर टिकाएँ जिस ओर दूध पिला रही हैं; शिशु का पेट आपके पेट से सटा रहे और नाक निप्पल के सामने हो।",
        "Rest baby's head in the crook of the arm on the feeding side, tummy-to-tummy, with baby's nose aligned opposite your nipple.",
        "Illustration slot: Mother in classic cradle breastfeeding hold",
        "चित्र स्थान: पारंपरिक गोद (क्रैडल) स्तनपान मुद्रा",
    ),
    IllustratedGuideStep(
        "bf_hold_2", GuideDeckKind.BreastfeedingHolds,
        "क्रॉस-क्रैडल होल्ड", "Cross-cradle hold",
        "शुरुआती दिनों में नवजात के सिर और लैच को सँभालने के लिए बढ़िया", "Ideal in the first days for clear view and gentle guidance",
        "दूसरी बाह से शिशु की पीठ और गर्दन के नीचे सहारा दें ताकि मुक्त हाथ से स्तन को हल्का आकार दे सकें।",
        "Support baby's back and base of neck with your opposite arm, keeping your other hand free to guide a deep, comfortable latch.",
        "Illustration slot: Cross-cradle hold supporting baby's shoulders",
        "चित्र स्थान: विपरीत हाथ से सहारा देती क्रॉस-क्रैडल मुद्रा",
    ),
    IllustratedGuideStep(
        "bf_hold_3", GuideDeckKind.BreastfeedingHolds,
        "बग़ल (रग्बी / क्लच) होल्ड", "Side / clutch (football) hold",
        "सिज़ेरियन टांकों पर दबाव से बचने और जुड़वाँ शिशुओं के लिए", "Keeps pressure off a caesarean wound and great for twins",
        "शिशु को बग़ल में तकिए पर लिटाएँ, पैर आपकी पीठ की ओर हों और सिर आपकी हथेली में सँभला रहे।",
        "Tuck baby along your side on a pillow with legs toward your back, supporting baby's neck and shoulders with your hand.",
        "Illustration slot: Side-clutch hold resting baby on pillow",
        "चित्र स्थान: बग़ल में तकिए के सहारे क्लच मुद्रा",
    ),
    IllustratedGuideStep(
        "bf_hold_4", GuideDeckKind.BreastfeedingHolds,
        "करवट से लेटकर स्तनपान", "Side-lying feeding",
        "रात में आराम के साथ दूध पिलाने और सिज़ेरियन के बाद सुकून के लिए", "Restful for night feeds and postnatal healing",
        "करवट पर लेटें, सिर और पीठ के पीछे तकिया लगाएँ और शिशु को अपने सामने पेट से पेट सटाकर लिटाएँ। दूध पिलाने के बाद शिशु को सुरक्षित पीठ के बल सुलाएँ।",
        "Lie on your side with pillows behind your back, placing baby facing you tummy-to-tummy. Return baby to a firm flat back-sleeping space afterward.",
        "Illustration slot: Side-lying mother and newborn facing each other",
        "चित्र स्थान: करवट पर लेटकर स्तनपान मुद्रा",
    ),
    IllustratedGuideStep(
        "bf_hold_5", GuideDeckKind.BreastfeedingHolds,
        "हल्का पीछे झुककर (लेड-बैक)", "Laid-back (biological) nurturing",
        "तेज़ दूध प्रवाह को शांत करने और स्वाभाविक लैच के लिए", "Helps calm a fast milk flow and triggers newborn reflexes",
        "तकियों के सहारे आराम से पीछे टिक जाएँ और शिशु को अपनी छाती पर पेट के बल लिटाकर खुद स्तन तक पहुँचने दें।",
        "Recline comfortably against pillows and let baby rest tummy-down on your chest so gravity and natural reflexes guide a deep latch.",
        "Illustration slot: Reclined mother with baby resting on chest",
        "चित्र स्थान: तकियों पर हल्का पीछे टिककर स्तनपान मुद्रा",
    ),
    IllustratedGuideStep(
        "bf_hold_6", GuideDeckKind.BreastfeedingHolds,
        "सीधा बैठकर (कोआला) होल्ड", "Upright (koala) hold",
        "बड़े होते शिशु या डकार/रिफ़्लक्स में आराम के लिए", "Comfortable for older babies or babies prone to spit-up",
        "शिशु को अपनी जाँघ पर सीधा बैठाकर पीठ और गर्दन को सहारा दें ताकि सिर स्तन के स्तर पर रहे।",
        "Seat baby upright straddling your thigh, supporting the back and neck firmly so baby faces the breast straight on.",
        "Illustration slot: Upright seated baby supported against mother",
        "चित्र स्थान: गोद में सीधे बैठाकर कोआला स्तनपान मुद्रा",
    ),
)

fun guideStepsFor(deck: GuideDeckKind): List<IllustratedGuideStep> =
    illustratedGuideSteps.filter { it.deck == deck }
