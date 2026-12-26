package com.maasaathi.app.content

/**
 * Week-anchored pregnancy To-Dos (weeks 4..40, 148 original items) and
 * 10-category Baby Shopping catalog (85 original items, pure offline list —
 * no store links, no ads, no affiliate IDs).
 *
 * Original Bloom draft content — clinical & language review required.
 */

data class WeeklyTodoItem(
    val key: String,
    val week: Int,
    val labelHi: String,
    val labelEn: String,
)

private fun wt(week: Int, idx: Int, en: String, hi: String) =
    WeeklyTodoItem("wt_${week}_$idx", week, hi, en)

val weeklyTodoItems: List<WeeklyTodoItem> = listOf(
    wt(4, 1, "Confirm pregnancy and note your last period date", "गर्भावस्था की पुष्टि करें और आख़िरी माहवारी की तारीख़ लिखें"),
    wt(4, 2, "Ask your midwife or doctor about folic acid", "दाई या डॉक्टर से फोलिक एसिड के बारे में पूछें"),
    wt(4, 3, "Avoid alcohol, tobacco, and unprescribed medicines", "शराब, तंबाकू और बिना सलाह दवाओं से बचें"),
    wt(4, 4, "Start a quiet folder for all future test reports", "आने वाली रिपोर्टों के लिए एक अलग फ़ाइल बनाएँ"),

    wt(5, 1, "Book your first antenatal appointment", "अपनी पहली गर्भावस्था जाँच का समय लें"),
    wt(5, 2, "Keep plain crackers or dry snacks near the bed for nausea", "जी मिचलाने पर सुबह के लिए बिस्तर के पास सूखा नाश्ता रखें"),
    wt(5, 3, "Decide when and with whom you want to share your news", "तय करें कि खुशखबरी कब और किसे बतानी है"),
    wt(5, 4, "Swap excess caffeine for water or warm decaf drinks", "ज़्यादा चाय-कॉफ़ी की जगह पानी या हल्के पेय चुनें"),

    wt(6, 1, "Write down any current medicines to review at your visit", "पहली जाँच के लिए अपनी सभी चल रही दवाओं की सूची बनाएँ"),
    wt(6, 2, "Sip water steadily throughout the day", "दिन भर थोड़ा-थोड़ा पानी पीते रहें"),
    wt(6, 3, "Rest when fatigue hits — short naps help", "थकान लगने पर आराम करें — छोटी झपकी मदद करती है"),
    wt(6, 4, "Check food safety basics: thorough cooking and washed produce", "खाना अच्छी तरह पकाने और फल-सब्ज़ी धोने की आदत पक्की करें"),

    wt(7, 1, "Note family health history to share with your clinician", "जाँच में बताने के लिए परिवार का स्वास्थ्य इतिहास नोट करें"),
    wt(7, 2, "Switch to a comfortable, supportive bra as breasts feel tender", "आरामदायक और सहारे वाली ब्रा का चुनाव करें"),
    wt(7, 3, "Eat small, frequent meals rather than heavy ones", "एक साथ ज़्यादा खाने की बजाय थोड़ा-थोड़ा बार-बार खाएँ"),
    wt(7, 4, "Take your first private bump or journal memory", "अपनी पहली निजी डायरी या फ़ोटो याद सहेजें"),

    wt(8, 1, "Attend your booking check-up and ask about routine blood tests", "शुरुआती जाँच कराएँ और नियमित ख़ून जाँच के बारे में पूछें"),
    wt(8, 2, "Ask your care team about your first dating scan window", "पहले डेटिंग अल्ट्रासाउंड के समय के बारे में पूछें"),
    wt(8, 3, "Save your clinic and local emergency number in Bloom", "Bloom में क्लिनिक और स्थानीय आपातकालीन नंबर सहेजें"),
    wt(8, 4, "Check dental hygiene — gentle brushing helps sensitive gums", "दाँतों व मसूड़ों की कोमल देखभाल करें"),

    wt(9, 1, "Wear loose, breathable clothing around the waist", "कमर पर ढीले और हवादार कपड़े पहनें"),
    wt(9, 2, "Add fibre-rich whole grains and fruit to ease digestion", "पाचन के लिए साबुत अनाज और मौसमी फल शामिल करें"),
    wt(9, 3, "Share your Partner page with someone who supports you", "अपने साथी या परिवार को Partner पन्ना दिखाएँ"),
    wt(9, 4, "Review workplace or household rest breaks if needed", "काम या घर के बीच आराम के छोटे विराम तय करें"),

    wt(10, 1, "Ask your clinician about optional first-trimester screening", "पहली तिमाही की स्क्रीनिंग जाँच के विकल्प पूछें"),
    wt(10, 2, "Record your pre-pregnancy weight in Bloom for gain guidance", "वज़न बढ़त देखने के लिए शुरुआती वज़न Bloom में लिखें"),
    wt(10, 3, "Keep a water bottle beside you wherever you sit", "जहाँ बैठें वहाँ पानी की बोतल पास रखें"),
    wt(10, 4, "Avoid heavy chemical fumes or strong cleaning sprays", "तेज़ रासायनिक धुएँ और स्प्रे से दूरी रखें"),

    wt(11, 1, "Prepare questions before your 11–14 week ultrasound", "11–14 सप्ताह के अल्ट्रासाउंड से पहले अपने सवाल लिखें"),
    wt(11, 2, "Check maternity leave or workplace support policies", "काम पर मातृत्व अवकाश या सहायता नीति की जानकारी लें"),
    wt(11, 3, "Include iron- and calcium-rich home foods daily", "रोज़ के खाने में आयरन और कैल्शियम वाले भोजन जोड़ें"),
    wt(11, 4, "Take a gentle walk if your doctor says exercise is fine", "डॉक्टर की सलाह हो तो हल्की सैर करें"),

    wt(12, 1, "Log your dating scan and refine your estimated due date", "डेटिंग स्कैन दर्ज करें और संभावित तारीख़ अपडेट करें"),
    wt(12, 2, "Save a copy of blood group and haemoglobin results", "रक्त समूह और हीमोग्लोबिन रिपोर्ट सुरक्षित रखें"),
    wt(12, 3, "Celebrate reaching the end of the first trimester", "पहली तिमाही पूरी होने की ख़ुशी मनाएँ"),
    wt(12, 4, "Try level 1 of gentle pelvic floor (Kegel) exercises if advised", "सलाह हो तो हल्के पेल्विक फ़्लोर अभ्यास शुरू करें"),

    wt(13, 1, "Start browsing Bloom's Baby Names shortlist for fun", "आनंद के लिए शिशु के नामों की सूची देखना शुरू करें"),
    wt(13, 2, "Check comfortable flat footwear with good grip", "अच्छी पकड़ वाले आरामदायक चपटे जूते-चप्पल चुनें"),
    wt(13, 3, "Plan a simple weekly budget for baby essentials", "शिशु के ज़रूरी सामान का सादा बजट बनाएँ"),
    wt(13, 4, "Notice which foods feel best as nausea eases", "जी मिचलाना कम होने पर पौष्टिक भोजन बढ़ाएँ"),

    wt(14, 1, "Ask your clinician about iron and calcium supplements for trimester 2", "दूसरी तिमाही के लिए आयरन व कैल्शियम के बारे में पूछें"),
    wt(14, 2, "Moisturise dry or stretching skin after bathing", "नहाने के बाद सूखी त्वचा पर हल्का मॉइस्चराइज़र लगाएँ"),
    wt(14, 3, "Log a journal entry about how your energy feels this week", "इस सप्ताह की ऊर्जा और मन की बात डायरी में लिखें"),
    wt(14, 4, "Practice gentle posture — keep shoulders relaxed", "कमर सीधी और कंधे ढीले रखने का ध्यान रखें"),

    wt(15, 1, "Confirm the date for your mid-pregnancy anomaly scan", "मध्य-गर्भावस्था एनोमली स्कैन की तारीख़ पक्की करें"),
    wt(15, 2, "Use a cushion between knees if sleeping on your side", "करवट से सोते समय घुटनों के बीच तकिया रखें"),
    wt(15, 3, "Explore the Weekly Meal Planner for fresh home ideas", "नए घर के खाने के लिए साप्ताहिक भोजन योजना देखें"),
    wt(15, 4, "Keep up gentle daily movement or stretching", "हल्की सैर या खिंचाव जारी रखें"),

    wt(16, 1, "Attend your routine antenatal check-up and log BP & weight", "नियमित जाँच कराएँ और BP व वज़न दर्ज करें"),
    wt(16, 2, "Ask about vaccines recommended in the second trimester", "दूसरी तिमाही के सुझाए गए टीकों के बारे में पूछें"),
    wt(16, 3, "Start noticing subtle flutters — first movements vary widely", "हल्की फड़फड़ाहट पर ध्यान दें — हर माँ में समय अलग होता है"),
    wt(16, 4, "Capture this week's bump photo if you enjoy keeping a gallery", "चाहें तो इस सप्ताह की पेट की फ़ोटो सहेजें"),

    wt(17, 1, "Check if any local childbirth or parenting classes exist nearby", "आसपास प्रसव-पूर्व या अभिभावक कक्षाओं की जानकारी लें"),
    wt(17, 2, "Plan practical help at home for the weeks after birth", "प्रसव के बाद घर में मदद की व्यवस्था पर बात करें"),
    wt(17, 3, "Elevate your feet for 15 minutes in the evening if tired", "थकान होने पर शाम को 15 मिनट पैर थोड़ा ऊँचा रखें"),
    wt(17, 4, "Add protein-rich snacks like roasted chana, yoghurt, or nuts", "भुना चना, दही या मेवे जैसे प्रोटीन स्नैक्स लें"),

    wt(18, 1, "Prepare your questions for the 18–22 week anomaly scan", "18–22 सप्ताह के एनोमली स्कैन के लिए सवाल तैयार करें"),
    wt(18, 2, "Check your hospital or birth centre options with your partner", "साथी के साथ अस्पताल या जन्म केंद्र के विकल्प तय करें"),
    wt(18, 3, "Stay well hydrated to help prevent leg cramps", "पैरों की ऐंठन से बचने के लिए पर्याप्त पानी पिएँ"),
    wt(18, 4, "Review danger signs with your birth partner", "अपने जन्म साथी को ख़तरे के संकेत समझाएँ"),

    wt(19, 1, "Practice sleeping on your side as your bump grows", "पेट बढ़ने के साथ करवट से सोने की आदत बनाएँ"),
    wt(19, 2, "Wear loose cotton clothes in warm weather", "गर्मी में ढीले सूती कपड़े पहनें"),
    wt(19, 3, "Pair iron-rich meals with citrus fruit for better absorption", "आयरन वाले खाने के साथ नींबू या संतरा लें"),
    wt(19, 4, "Make time for one relaxing activity just for yourself", "सिर्फ़ अपने आराम के लिए थोड़ा समय निकालें"),

    wt(20, 1, "Record your anomaly scan measurements and placenta note", "एनोमली स्कैन की रिपोर्ट और प्लेसेंटा स्थिति दर्ज करें"),
    wt(20, 2, "Mark the halfway milestone — 20 weeks complete", "आधा सफ़र पूरा होने का पड़ाव मनाएँ"),
    wt(20, 3, "Review your Baby Shopping categories and pick only true essentials", "शिशु ख़रीदारी सूची से सिर्फ़ असली ज़रूरत की चीज़ें चुनें"),
    wt(20, 4, "Take a calm evening walk after dinner if comfortable", "आराम लगे तो रात के खाने के बाद हल्की सैर करें"),

    wt(21, 1, "Talk with your partner about who will accompany you to delivery", "तय करें कि प्रसव के समय साथ कौन रहेगा"),
    wt(21, 2, "Stretch calves gently before bed to reduce night cramps", "सोने से पहले पिंडलियों को हल्का स्ट्रेच करें"),
    wt(21, 3, "Check on your iron tablet routine — avoid tea right beside it", "आयरन गोली नियमित लें और उसके साथ चाय न पिएँ"),
    wt(21, 4, "Start noting which times of day baby seems most active", "ध्यान दें कि दिन के किस समय शिशु ज़्यादा सक्रिय रहता है"),

    wt(22, 1, "Ask your clinician when blood-sugar (glucose) screening happens", "दाई या डॉक्टर से ब्लड-शुगर जाँच के समय के बारे में पूछें"),
    wt(22, 2, "Read about common second-trimester discomforts in Explore", "Explore में दूसरी तिमाही के सामान्य बदलाव पढ़ें"),
    wt(22, 3, "Confirm backup transport options to your clinic or hospital", "अस्पताल जाने के लिए दूसरे वाहन का विकल्प भी तय रखें"),
    wt(22, 4, "Share a favourite baby name shortlist with your partner", "पसंदीदा नामों की सूची साथी के साथ साझा करें"),

    wt(23, 1, "Check if any travel plans fit within your doctor's advice", "किसी यात्रा की योजना से पहले डॉक्टर की सलाह लें"),
    wt(23, 2, "Keep small healthy snacks ready for sudden hunger", "अचानक भूख लगने पर खाने के लिए पौष्टिक नाश्ता पास रखें"),
    wt(23, 3, "Check your Emergency Card details in Prepare", "Prepare में अपना आपातकालीन कार्ड जाँचें"),
    wt(23, 4, "Practice slow belly breathing for 5 minutes a day", "रोज़ 5 मिनट धीमी गहरी साँस का अभ्यास करें"),

    wt(24, 1, "Ask about glucose tolerance screening and blood count check", "ग्लूकोज़ जाँच और ख़ून जाँच के बारे में पूछें"),
    wt(24, 2, "Review warning signs of preterm labour and high blood pressure", "समय से पहले प्रसव और उच्च रक्तचाप के संकेत पढ़ें"),
    wt(24, 3, "Think about newborn sleeping setup at home (safe, flat surface)", "घर में शिशु के सुरक्षित सोने की समतल जगह तय करें"),
    wt(24, 4, "Create a fresh offline JSON backup of your Bloom records", "Bloom की जानकारी का ताज़ा ऑफ़लाइन बैकअप बनाएँ"),

    wt(25, 1, "Begin exploring Bloom's structured Birth Plan wishes", "Bloom की जन्म योजना (Birth Plan) के विकल्प देखना शुरू करें"),
    wt(25, 2, "Check if you need support pillows for comfortable side sleep", "करवट से आरामदायक नींद के लिए तकियों की व्यवस्था करें"),
    wt(25, 3, "Ask about your next antenatal appointment schedule", "अगली नियमित जाँच की तारीख़ पक्की करें"),
    wt(25, 4, "Rest your legs and stay cool during hot afternoons", "दोपहर की गर्मी में ठंडक और आराम का ध्यान रखें"),

    wt(26, 1, "Attend your week 26 antenatal check-up", "सप्ताह 26 की नियमित जाँच कराएँ"),
    wt(26, 2, "Learn your baby's usual movement pattern", "अपने शिशु की रोज़ की हलचल का पैटर्न समझें"),
    wt(26, 3, "Discuss childcare plans for older children during birth, if any", "यदि बड़े बच्चे हों तो प्रसव के समय उनकी देखभाल तय करें"),
    wt(26, 4, "Read about signs of pre-eclampsia so you can act early", "प्री-एक्लैम्पसिया के लक्षण पहचानना सीखें"),

    wt(27, 1, "Ask your clinician about whooping-cough (Tdap) or recommended vaccines", "सुझाए गए टीकों (जैसे Tdap) के बारे में डॉक्टर से पूछें"),
    wt(27, 2, "Start gathering essential items for baby's clothes and wraps", "शिशु के नरम सूती कपड़े और लपेटने के कपड़े जुटाना शुरू करें"),
    wt(27, 3, "Check haemoglobin result and continue prescribed iron", "हीमोग्लोबिन जाँचें और बताई गई आयरन गोली जारी रखें"),
    wt(27, 4, "Prepare for entering the third trimester next week", "अगले सप्ताह तीसरी तिमाही के लिए तैयार हों"),

    wt(28, 1, "Welcome to trimester 3 — start noticing baby's daily movement rhythm", "तीसरी तिमाही में स्वागत — रोज़ की हलचल पर ध्यान दें"),
    wt(28, 2, "Ask about Rh-negative injection if your blood group is Rh-negative", "यदि रक्त समूह Rh-नेगेटिव हो तो इंजेक्शन के बारे में पूछें"),
    wt(28, 3, "Start setting aside a dedicated Hospital Bag in your room", "कमरे में अस्पताल के बैग के लिए एक अलग जगह तय करें"),
    wt(28, 4, "Read Bloom's Breastfeeding Holds illustrated guide", "Bloom में स्तनपान की मुद्राओं का गाइड देखें"),

    wt(29, 1, "Eat smaller evening meals to keep heartburn calmer at night", "रात की जलन कम करने के लिए शाम का खाना हल्का रखें"),
    wt(29, 2, "Review your Birth Plan choices with your birth partner", "जन्म साथी के साथ अपनी जन्म योजना के विकल्प देखें"),
    wt(29, 3, "Keep emergency cash and ID copies ready in your documents folder", "काग़ज़ात फ़ाइल में पहचान पत्र की प्रति और कुछ नक़दी रखें"),
    wt(29, 4, "Check your pelvic floor exercise routine", "पेल्विक फ़्लोर अभ्यास नियमित रखें"),

    wt(30, 1, "Attend your week 30 antenatal visit and check blood pressure", "सप्ताह 30 की जाँच कराएँ और रक्तचाप दर्ज करें"),
    wt(30, 2, "Pre-wash baby's clothes and wraps with mild fragrance-free soap", "शिशु के कपड़े हल्के बिना खुशबू वाले साबुन से धोकर रखें"),
    wt(30, 3, "Plan your route to hospital for both daytime and night-time", "दिन और रात दोनों के लिए अस्पताल पहुँचने का रास्ता तय करें"),
    wt(30, 4, "Read about labour positions and comfort breathing techniques", "प्रसव मुद्राओं और शांत साँस के तरीक़े पढ़ें"),

    wt(31, 1, "Confirm hospital registration papers and required IDs", "अस्पताल पंजीकरण और ज़रूरी पहचान पत्र पक्के करें"),
    wt(31, 2, "Stock easy nutritious home staples for the first postpartum week", "प्रसव के बाद पहले सप्ताह के लिए घर में पौष्टिक राशन रखें"),
    wt(31, 3, "Practice using Bloom's Contraction Timer so it feels familiar", "प्रसव दर्द टाइमर को एक बार देखकर परिचित हो जाएँ"),
    wt(31, 4, "Rest in the afternoon — your body is working hard", "दोपहर में थोड़ा विश्राम अवश्य करें"),

    wt(32, 1, "Start packing your Multi-Bag Hospital checklist (Mum, Baby, Partner, Docs)", "अस्पताल का बैग (माँ, शिशु, साथी, काग़ज़ात) पैक करना शुरू करें"),
    wt(32, 2, "Ask your clinician about a third-trimester growth scan if advised", "सलाह हो तो तीसरी तिमाही के ग्रोथ स्कैन के बारे में पूछें"),
    wt(32, 3, "Check baby's position at your visit", "जाँच में शिशु की स्थिति के बारे में पूछें"),
    wt(32, 4, "Write emergency phone numbers on paper as well as on your phone", "ज़रूरी फ़ोन नंबर फ़ोन के साथ काग़ज़ पर भी लिखें"),

    wt(33, 1, "Narrow down your favourite baby names shortlist", "पसंदीदा शिशु नामों की छोटी सूची बनाएँ"),
    wt(33, 2, "Check that a trusted blood donor contact is saved if needed", "ज़रूरत के लिए भरोसेमंद रक्तदाता का नंबर सहेजकर रखें"),
    wt(33, 3, "Review newborn safe-sleep basics with everyone helping at home", "घर में मदद करने वालों को नवजात की सुरक्षित नींद के नियम बताएँ"),
    wt(33, 4, "Keep taking short, comfortable breaks off your feet", "पैरों को आराम देने के लिए बीच-बीच में बैठें"),

    wt(34, 1, "Attend your week 34 visit and share your Doctor Summary if helpful", "सप्ताह 34 की जाँच में जाएँ और ज़रूरत हो तो सारांश दिखाएँ"),
    wt(34, 2, "Finish packing the Baby and Documents hospital bags", "शिशु और काग़ज़ात का बैग पूरी तरह पैक कर लें"),
    wt(34, 3, "Double-check who drives you at night if labour begins", "रात में प्रसव शुरू होने पर वाहन चालक का नंबर पक्का करें"),
    wt(34, 4, "Review signs of true labour vs practice tightenings", "असली प्रसव दर्द और हल्के संकुचन का अंतर फिर से पढ़ें"),

    wt(35, 1, "Ask your clinician about Group B Strep or late-pregnancy checks", "अंतिम सप्ताहों की ज़रूरी जाँचों के बारे में पूछें"),
    wt(35, 2, "Share your Birth Plan wishes with your midwife or doctor", "अपनी जन्म योजना दाई या डॉक्टर के साथ साझा करें"),
    wt(35, 3, "Keep your phone charger and power bank easy to grab", "फ़ोन चार्जर और पावर बैंक तुरंत उठाने लायक रखें"),
    wt(35, 4, "Set up baby's sleeping area and clean changing corner at home", "घर में शिशु के सोने और कपड़े बदलने की साफ़ जगह तैयार करें"),

    wt(36, 1, "Attend your week 36 visit — confirm baby is head-down", "सप्ताह 36 की जाँच कराएँ और शिशु की स्थिति पक्की करें"),
    wt(36, 2, "Complete packing Mum's and Partner's hospital bags", "माँ और जन्म साथी का अस्पताल बैग पूरा पैक करें"),
    wt(36, 3, "Place all maternity notes and scan reports on top of the bag", "सभी गर्भावस्था नोट्स और रिपोर्टें बैग के ऊपर रखें"),
    wt(36, 4, "Practice gentle pelvic tilts and calm breathing", "हल्का आरामदायक खिंचाव और गहरी साँस का अभ्यास करें"),

    wt(37, 1, "You have reached early term — keep hospital bags by the door", "प्रारंभिक पूर्ण अवधि पूरी — अस्पताल बैग तैयार रखें"),
    wt(37, 2, "Monitor baby's daily movement rhythm — never ignore a decrease", "शिशु की रोज़ की हलचल पर ध्यान दें — कमी को अनदेखा न करें"),
    wt(37, 3, "Confirm vehicle fuel or local transport availability", "वाहन या स्थानीय यातायात की उपलब्धता पक्की रखें"),
    wt(37, 4, "Rest, hydrate, and eat light nourishing meals", "आराम करें, पानी पिएँ और हल्का पौष्टिक भोजन लें"),

    wt(38, 1, "Attend your week 38 check-up and log blood pressure", "सप्ताह 38 की जाँच कराएँ और रक्तचाप लिखें"),
    wt(38, 2, "Keep your Emergency Card one tap away in Bloom", "Bloom में अपना आपातकालीन कार्ड तैयार रखें"),
    wt(38, 3, "Review when to go to hospital: regular contractions, waters, or bleeding", "अस्पताल जाने के संकेत दोहराएँ: नियमित दर्द, पानी या ख़ून"),
    wt(38, 4, "Save a fresh backup of your journal and bump gallery", "डायरी और फ़ोटो का ताज़ा बैकअप सहेज लें"),

    wt(39, 1, "Rest deeply — save your energy for labour", "भरपूर आराम करें — प्रसव के लिए ऊर्जा बचाएँ"),
    wt(39, 2, "Ask your clinician what happens if baby arrives after week 40", "सप्ताह 40 के बाद की योजना डॉक्टर से समझ लें"),
    wt(39, 3, "Keep light snacks and water ready for early labour at home", "शुरुआती प्रसव के लिए घर में हल्का नाश्ता और पानी रखें"),
    wt(39, 4, "Enjoy quiet moments talking or singing to your baby", "शिशु से बात करने या शांत संगीत सुनने के पल बिताएँ"),

    wt(40, 1, "Attend your week 40 check-up — due dates are only estimates", "सप्ताह 40 की जाँच कराएँ — संभावित तारीख़ केवल अनुमान है"),
    wt(40, 2, "Stay in close touch with your midwife or doctor if past due", "तारीख़ निकलने पर दाई या डॉक्टर के संपर्क में रहें"),
    wt(40, 3, "Keep watching baby's movements every day", "हर दिन शिशु की हलचल पर पूरा ध्यान दें"),
    wt(40, 4, "Once baby arrives, switch Bloom to Postpartum in Your Journey", "शिशु के आने के बाद ‘आपकी यात्रा’ में जन्म दर्ज करें"),
)

fun weeklyTodosForWeek(week: Int): List<WeeklyTodoItem> =
    weeklyTodoItems.filter { it.week == week.coerceIn(4, 40) }

// ---------------------------------------------------------------------------
// 10-Category Baby Shopping Catalog (85 original items, pure offline list)
// ---------------------------------------------------------------------------

data class ShoppingCategory(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    val items: List<ListTemplateItem>,
)

val shoppingCategories: List<ShoppingCategory> = listOf(
    ShoppingCategory(
        "shop_clothing", "शिशु के कपड़े", "Clothing",
        listOf(
            ListTemplateItem("sc_cl_1", "5–6 नरम सूती झबले / वन-पीस", "5–6 soft cotton bodysuits or vests"),
            ListTemplateItem("sc_cl_2", "5 पूरी बाजू के आरामदायक कपड़े", "5 long-sleeved sleepsuits"),
            ListTemplateItem("sc_cl_3", "4–5 जोड़ी मोज़े", "4–5 pairs of soft socks"),
            ListTemplateItem("sc_cl_4", "3 जोड़ी नरम मिटन्स", "3 pairs of scratch mittens"),
            ListTemplateItem("sc_cl_5", "2–3 सूती टोपियाँ", "2–3 soft cotton hats"),
            ListTemplateItem("sc_cl_6", "2 हल्के स्वेटर या कार्डिगन (मौसम अनुसार)", "2 light cardigans or warm layers"),
            ListTemplateItem("sc_cl_7", "4–5 मुलायम लपेटने के कपड़े (स्वैडल)", "4–5 breathable cotton swaddle wraps"),
            ListTemplateItem("sc_cl_8", "2 नरम सूती कंबल", "2 soft cotton cellular blankets"),
            ListTemplateItem("sc_cl_9", "घर लाने का आरामदायक जोड़ा", "Comfortable going-home outfit"),
            ListTemplateItem("sc_cl_10", "बिना खुशबू वाला हल्का डिटर्जेंट", "Mild fragrance-free laundry detergent"),
        ),
    ),
    ShoppingCategory(
        "shop_changing", "डायपर और सफ़ाई", "Changing & nappies",
        listOf(
            ListTemplateItem("sc_ch_1", "नवजात डायपर या 18–24 सूती लंगोट", "Newborn nappies or 18–24 cloth nappies"),
            ListTemplateItem("sc_ch_2", "साफ़ रुई के गोले और गुनगुने पानी की कटोरी", "Cotton wool and a small bowl for warm water"),
            ListTemplateItem("sc_ch_3", "बिना खुशबू वाले शिशु वाइप्स", "Fragrance-free water wipes"),
            ListTemplateItem("sc_ch_4", "वाटरप्रूफ़ चेंजिंग मैट / रबर शीट", "Washable waterproof changing mat"),
            ListTemplateItem("sc_ch_5", "डॉक्टर की सलाह से रैश क्रीम", "Gentle barrier cream (as advised)"),
            ListTemplateItem("sc_ch_6", "इस्तेमाल हुए डायपर/लंगोट के लिए ढक्कनदार बाल्टी", "Covered pail or wet bag for soiled nappies"),
            ListTemplateItem("sc_ch_7", "बाहर जाने के लिए छोटा चेंजिंग बैग", "Compact changing bag for outings"),
            ListTemplateItem("sc_ch_8", "सफ़ाई के लिए अतिरिक्त मुलायम तौलिए", "Extra soft wiping cloths"),
        ),
    ),
    ShoppingCategory(
        "shop_sleeping", "सुरक्षित नींद", "Safe sleeping",
        listOf(
            ListTemplateItem("sc_sl_1", "समतल, सख़्त गद्दे वाला पालना या सुरक्षित बिस्तर", "Firm, flat mattress in a cot or bassinet"),
            ListTemplateItem("sc_sl_2", "3–4 फिटेड सूती चादरें", "3–4 fitted cotton sheets"),
            ListTemplateItem("sc_sl_3", "2 वाटरप्रूफ़ मैट्रेस प्रोटेक्टर", "2 waterproof mattress protectors"),
            ListTemplateItem("sc_sl_4", "शिशु के लिए मच्छरदानी", "Breathable baby mosquito net"),
            ListTemplateItem("sc_sl_5", "हल्का स्लीप सैक या सुरक्षित पतला कंबल", "Lightweight sleep bag or tucked cellular blanket"),
            ListTemplateItem("sc_sl_6", "रात की हल्की रोशनी (नाइट लैंप)", "Soft warm night-light for feeds"),
        ),
    ),
    ShoppingCategory(
        "shop_breastfeeding", "स्तनपान की तैयारी", "Breastfeeding",
        listOf(
            ListTemplateItem("sc_bf_1", "2–3 आरामदायक नर्सिंग ब्रा", "2–3 supportive nursing bras"),
            ListTemplateItem("sc_bf_2", "धोकर दोबारा उपयोग होने वाले ब्रेस्ट पैड", "Washable or disposable breast pads"),
            ListTemplateItem("sc_bf_3", "आगे से खुलने वाले आरामदायक सूती कपड़े", "Front-opening breathable feeding tops"),
            ListTemplateItem("sc_bf_4", "पीठ और बाहों के सहारे के लिए तकिया", "Supportive pillow for comfortable posture"),
            ListTemplateItem("sc_bf_5", "4–6 मलमल के बर्प क्लॉथ", "4–6 muslin burp cloths"),
            ListTemplateItem("sc_bf_6", "माँ के लिए बड़ी पानी की बोतल", "Large water bottle for feeds"),
            ListTemplateItem("sc_bf_7", "निप्पल राहत क्रीम (यदि ज़रूरत हो)", "Soothing nipple balm (if needed)"),
            ListTemplateItem("sc_bf_8", "यदि काम पर लौटना हो तो ब्रेस्ट पंप और साफ़ कंटेनर", "Breast pump & storage containers (if expressing)"),
        ),
    ),
    ShoppingCategory(
        "shop_bottle", "बोतल से दूध (यदि चुना हो)", "Bottle feeding (if used)",
        listOf(
            ListTemplateItem("sc_bt_1", "4–6 धीमे प्रवाह (slow-flow) वाली बोतलें", "4–6 slow-flow feeding bottles"),
            ListTemplateItem("sc_bt_2", "बोतल और निप्पल साफ़ करने का ब्रश", "Bottle and teat cleaning brush"),
            ListTemplateItem("sc_bt_3", "उबालकर कीटाणुरहित करने का बर्तन या स्टेरिलाइज़र", "Dedicated pan or steriliser for boiling bottles"),
            ListTemplateItem("sc_bt_4", "साफ़ ढका हुआ सुखाने का स्टैंड", "Clean covered drying rack"),
            ListTemplateItem("sc_bt_5", "साफ़ स्टील चम्मच और कटोरी (वैकल्पिक)", "Clean steel cup and spoon (paladai option)"),
            ListTemplateItem("sc_bt_6", "4–5 नरम सूती बिब", "4–5 soft cotton bibs"),
        ),
    ),
    ShoppingCategory(
        "shop_bath_care", "नहलाना और देखभाल", "Bath & baby care",
        listOf(
            ListTemplateItem("sc_bc_1", "छोटा सुरक्षित बेबी बाथ टब", "Simple non-slip baby bath tub"),
            ListTemplateItem("sc_bc_2", "2 नरम हुड वाले सूती तौलिए", "2 soft hooded cotton towels"),
            ListTemplateItem("sc_bc_3", "नरम स्पंज या सूती कपड़ा", "Soft cotton washcloths"),
            ListTemplateItem("sc_bc_4", "बिना खुशबू वाला हल्का बेबी वॉश", "Mild fragrance-free baby wash"),
            ListTemplateItem("sc_bc_5", "गोल नोक वाली बेबी नेल क्लिपर / कैंची", "Blunt-tip baby nail clippers or file"),
            ListTemplateItem("sc_bc_6", "नरम ब्रश वाली बेबी कंघी", "Soft-bristle baby hairbrush"),
            ListTemplateItem("sc_bc_7", "डिजिटल थर्मामीटर", "Digital thermometer"),
            ListTemplateItem("sc_bc_8", "डॉक्टर की सलाह से हल्का मालिश तेल", "Simple gentle massage oil (if advised)"),
            ListTemplateItem("sc_bc_9", "साफ़ कपड़ों की टोकरी", "Clean laundry basket for baby clothes"),
        ),
    ),
    ShoppingCategory(
        "shop_safety", "सुरक्षा और स्वास्थ्य", "Safety & health",
        listOf(
            ListTemplateItem("sc_sf_1", "सॉकेट कवर और ढीले तार सुरक्षित करना", "Check safe room wiring and socket covers"),
            ListTemplateItem("sc_sf_2", "हाथ धोने का साबुन हर कमरे के पास", "Handwashing soap ready for visitors"),
            ListTemplateItem("sc_sf_3", "शिशु के स्वास्थ्य और टीकाकरण कार्ड की फ़ाइल", "Folder for baby's health & vaccine card"),
            ListTemplateItem("sc_sf_4", "आपातकालीन नंबर घर में साफ़ जगह पर", "Emergency numbers displayed clearly at home"),
            ListTemplateItem("sc_sf_5", "कमरे का आरामदायक तापमान और हवा की व्यवस्था", "Safe ventilation without direct harsh draughts"),
            ListTemplateItem("sc_sf_6", "बिजली जाने पर टॉर्च या रिचार्जेबल लैंप", "Torch or rechargeable lamp for power cuts"),
        ),
    ),
    ShoppingCategory(
        "shop_travel", "बाहर आना-जाना", "Travel & outings",
        listOf(
            ListTemplateItem("sc_tr_1", "कार हो तो पीछे की ओर मुँह वाली नवजात कार सीट", "Rear-facing infant car seat (if using a car)"),
            ListTemplateItem("sc_tr_2", "आरामदायक बेबी स्लिंग या सुरक्षित कैरियर", "Ergonomic baby wrap or carrier"),
            ListTemplateItem("sc_tr_3", "फ्लैट लेटने वाली प्रैम या स्ट्रॉलर (वैकल्पिक)", "Lie-flat pram or stroller (optional)"),
            ListTemplateItem("sc_tr_4", "धूप और हवा से बचाव के लिए हल्का सूती कपड़ा", "Light breathable sunshade cloth"),
            ListTemplateItem("sc_tr_5", "यात्रा के लिए अतिरिक्त कपड़े व डायपर पाउच", "Grab-and-go spare outfit & nappy pouch"),
        ),
    ),
    ShoppingCategory(
        "shop_nursery", "कमरे की व्यवस्था", "Room & organisation",
        listOf(
            ListTemplateItem("sc_nu_1", "शिशु के कपड़ों के लिए साफ़ अलमारी या दराज़", "Clean drawer or shelf for baby clothes"),
            ListTemplateItem("sc_nu_2", "स्तनपान के लिए आरामदायक कुर्सी और फुटस्टूल", "Comfortable chair and foot support for feeds"),
            ListTemplateItem("sc_nu_3", "बिस्तर के पास छोटा टेबल (पानी और ज़रूरी सामान)", "Bedside caddy for water, burp cloths, nappies"),
            ListTemplateItem("sc_nu_4", "हवादार पर्दे ताकि दिन की झपकी में आराम हो", "Light-filtering curtains for daytime naps"),
            ListTemplateItem("sc_nu_5", "साफ़ पेयजल और गर्म पानी का थर्मस", "Insulated flask for warm drinking water"),
        ),
    ),
    ShoppingCategory(
        "shop_comfort", "खेल और सुकून", "Comfort & early play",
        listOf(
            ListTemplateItem("sc_cm_1", "टमी टाइम के लिए साफ़ मोटी सूती चटाई", "Clean padded cotton mat for tummy time"),
            ListTemplateItem("sc_cm_2", "काले-सफ़ेद उच्च-कंट्रास्ट चित्र कार्ड", "High-contrast black-and-white visual cards"),
            ListTemplateItem("sc_cm_3", "हल्का, धोने योग्य नरम झुनझुना", "Light washable soft rattle"),
            ListTemplateItem("sc_cm_4", "लोरी या शांत संगीत के लिए सरल प्लेलिस्ट", "Simple soothing lullaby routine"),
            ListTemplateItem("sc_cm_5", "कपड़े की नरम चित्र-पुस्तक", "Soft cloth picture book"),
        ),
    ),
)

fun shoppingCategoryItemByKey(key: String?): ListTemplateItem? {
    if (key == null) return null
    return shoppingCategories.asSequence().flatMap { it.items.asSequence() }
        .firstOrNull { it.key == key }
}
