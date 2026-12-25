package com.maasaathi.app.content

/**
 * Bloom — offline learn library (English-first, Hindi optional).
 *
 * DRAFT — clinical review required before release.
 * Original plain-language content written for this app. General information
 * only: no diagnosis, no medicine names with doses, and no promise that a
 * symptom is harmless. Care language is generic and international —
 * midwife, doctor, clinic, hospital / birth centre, birth partner and
 * local emergency services — with no country-specific programme content.
 * Local services, costs and rights vary by country; topics say so and
 * point readers to their own care team for local confirmation.
 */
data class LearnTopic(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val summaryHi: String,
    val summaryEn: String,
    /** Short paragraphs separated by a blank line. */
    val bodyHi: String,
    val bodyEn: String,
    val minutes: Int,
)

val learnTopics: List<LearnTopic> = listOf(
    LearnTopic(
        id = "nutrition",
        titleHi = "गर्भावस्था में खाना-पीना",
        titleEn = "Eating well in pregnancy",
        summaryHi = "घर का सादा, विविध और ताज़ा खाना माँ और शिशु दोनों के लिए अच्छा है।",
        summaryEn = "Simple, varied and fresh home food is good for both mother and baby.",
        bodyHi = "रोज़ के खाने में दाल, चना, सोयाबीन, दूध, दही या अंडा जैसे प्रोटीन वाले भोजन शामिल करें। हरी पत्तेदार सब्ज़ी, रंग-बिरंगी सब्ज़ियाँ और मौसमी फल भी लें।\n\nथोड़ी-थोड़ी मात्रा में बार-बार खाना जी मिचलाने और सीने की जलन में मदद कर सकता है। पर्याप्त पानी पिएँ और आयोडीन वाला नमक उपयोग करें, पर नमक अधिक न खाएँ।\n\nबासी या अधपका खाना न खाएँ। फल और सब्ज़ी धोकर खाएँ। तंबाकू और शराब से पूरी तरह बचें। कोई खाना बिल्कुल न खा पा रही हों या वज़न घट रहा हो तो अपनी दाई या डॉक्टर को बताएँ।",
        bodyEn = "Include protein foods in daily meals, such as lentils, beans, chickpeas, soy, milk, yoghurt or eggs. Also eat green leafy vegetables, colourful vegetables and seasonal fruit.\n\nEating small amounts often can help with nausea and heartburn. Drink enough water and use iodised salt, but do not eat too much salt.\n\nAvoid stale or undercooked food. Wash fruit and vegetables before eating. Avoid tobacco and alcohol completely. Tell your midwife or doctor if you cannot eat at all or are losing weight.",
        minutes = 3,
    ),
    LearnTopic(
        id = "anaemia_iron",
        titleHi = "ख़ून की कमी और लोहे की गोली",
        titleEn = "Anaemia and iron tablets",
        summaryHi = "ख़ून की कमी से थकान और प्रसव में जोखिम बढ़ सकता है; गोली नियमित लें।",
        summaryEn = "Anaemia can cause tiredness and raise risk at delivery; take tablets regularly.",
        bodyHi = "ख़ून की कमी होने पर थकान, चक्कर और साँस फूलना हो सकता है, पर बिना जाँच के इसका पता नहीं चलता। इसलिए गर्भावस्था की जाँच में ख़ून की जाँच ज़रूरी है।\n\nदाई या डॉक्टर जितनी गोली और जितने समय के लिए दें, उतनी ही नियमित लें। गोली से मल काला हो सकता है या हल्की कब्ज़ हो सकती है; यह आम है। चाय-कॉफ़ी गोली और खाने के साथ न लें।\n\nहरी सब्ज़ी, चना, तिल और खजूर जैसे लोहे वाले भोजन भी खाएँ, साथ में नींबू या संतरा लें। गोली से तेज़ उल्टी या पेट दर्द हो तो गोली खुद बंद न करें; दाई या डॉक्टर से पूछें।",
        bodyEn = "Anaemia can cause tiredness, dizziness and breathlessness, but it cannot be known without a test. That is why a blood test in pregnancy is important.\n\nTake exactly the tablets your midwife or doctor gives you, for as long as advised, and take them regularly. Stools may turn black or mild constipation may occur; this is common. Do not take tea or coffee with the tablet or with meals.\n\nAlso eat iron-rich foods such as greens, beans, lentils, sesame and dates, with a vitamin C food such as citrus fruit. If tablets cause severe vomiting or belly pain, do not stop on your own; ask your midwife or doctor.",
        minutes = 3,
    ),
    LearnTopic(
        id = "anc_visits",
        titleHi = "गर्भावस्था की जाँच",
        titleEn = "Pregnancy check-ups",
        summaryHi = "नियमित जाँच से माँ और शिशु की सेहत पर नज़र रहती है।",
        summaryEn = "Regular check-ups keep watch on the health of mother and baby.",
        bodyHi = "गर्भावस्था का पता चलते ही दाई, डॉक्टर या क्लिनिक से पहली जाँच की तारीख़ लें। इसके बाद जो तारीख़ें दी जाएँ, उन पर जाँच के लिए जाएँ। जाँच छूट जाए तो अगली तारीख़ का इंतज़ार न करें; जल्द जाएँ।\n\nजाँच में वज़न, रक्तचाप, पेट की जाँच और ज़रूरत अनुसार ख़ून-पेशाब की जाँच, टीका और गोली दी जा सकती है। हर बार अपने गर्भावस्था नोट्स और रिपोर्ट साथ ले जाएँ।\n\nजाँच की तारीख़ से पहले कोई तकलीफ़ हो तो तारीख़ का इंतज़ार न करें। अपनी दाई, डॉक्टर या क्लिनिक से तुरंत संपर्क करें, या स्थानीय आपातकालीन सेवा को फ़ोन करें।",
        bodyEn = "As soon as you know you are pregnant, book a first check-up with a midwife, doctor or clinic. After that, keep the appointments you are given. If a visit is missed, do not wait for the next date; go soon.\n\nA check-up may include weight, blood pressure, belly examination and, as needed, blood and urine tests, vaccines and tablets. Bring your pregnancy notes and any test results every time.\n\nIf any problem occurs before the visit date, do not wait for that date. Contact your midwife, doctor or clinic at once, or call your local emergency services.",
        minutes = 3,
    ),
    LearnTopic(
        id = "danger_signs",
        titleHi = "ख़तरे के संकेत: तुरंत अस्पताल जाएँ",
        titleEn = "Danger signs: go to hospital at once",
        summaryHi = "कुछ लक्षणों में देर करना ख़तरनाक हो सकता है।",
        summaryEn = "With some symptoms, delay can be dangerous.",
        bodyHi = "योनि से ख़ून आना, पानी जैसा स्राव निकलना, तेज़ पेट दर्द, तेज़ सिरदर्द, आँखों के सामने धुंधलापन, चेहरे या हाथों की अचानक सूजन, बुख़ार, दौरे पड़ना या साँस लेने में कठिनाई हो तो तुरंत अस्पताल जाएँ।\n\nशिशु की हलचल पहले से स्पष्ट रूप से कम हो जाए या बंद लगे तो घर पर इंतज़ार न करें। उल्टी इतनी हो कि पानी भी न रुके, या पेशाब बहुत कम हो, तो भी तुरंत जाँच कराएँ।\n\nरात हो या दिन, देर न करें। प्रसव साथी या परिवार के सदस्य को साथ लें, गर्भावस्था नोट्स ले जाएँ और पहले से तय वाहन का उपयोग करें, या स्थानीय आपातकालीन सेवा को फ़ोन करें। लक्षण हल्का लगे तब भी जाँच कराना सुरक्षित है।",
        bodyEn = "Go to hospital at once — or call your local emergency services — for vaginal bleeding, leaking watery fluid, severe belly pain, severe headache, blurred vision, sudden swelling of the face or hands, fever, convulsions or difficulty breathing.\n\nIf the baby's movements become clearly less than before or seem to stop, do not wait at home. Also get checked at once if vomiting is so severe that even water does not stay down, or urine becomes very little.\n\nDay or night, do not delay. Take your birth partner or a family member along, bring your pregnancy notes, and use the transport planned in advance. Getting checked is safer even if a symptom seems mild.",
        minutes = 3,
    ),
    LearnTopic(
        id = "birth_preparedness",
        titleHi = "प्रसव की तैयारी",
        titleEn = "Preparing for birth",
        summaryHi = "अस्पताल, वाहन, पैसे और प्रसव साथी पहले से तय करें।",
        summaryEn = "Decide the hospital, transport, money and birth partner in advance.",
        bodyHi = "प्रसव के लिए अस्पताल या जन्म केंद्र और एक विकल्प पहले से तय करें। वाहन, चालक का नंबर और रात में जाने का रास्ता परिवार के साथ तय रखें। कुछ पैसे अलग रखें और अपने देश का आपातकालीन नंबर नोट कर लें।\n\nएक थैले में गर्भावस्था नोट्स, रिपोर्ट, पहचान पत्र, साफ़ कपड़े, साबुन, तौलिया, सैनिटरी पैड, शिशु के गर्म कपड़े, टॉर्च और फ़ोन चार्जर रखें।\n\nप्रसव साथी का नाम-नंबर तैयार रखें। नियमित दर्द, पानी निकलना या ख़ून आना शुरू हो तो घर पर देर न करें।",
        bodyEn = "Decide where you plan to give birth — a hospital or birth centre — and one backup in advance. Fix the vehicle, the driver's number and the night route with your family, and note your country's emergency number. Keep some money aside.\n\nKeep in one bag your pregnancy notes, test results, ID, clean clothes, soap, a towel, sanitary pads, warm baby clothes, a torch and a phone charger.\n\nKeep your birth partner's name and number ready. If regular pains, leaking fluid or bleeding start, do not delay at home.",
        minutes = 3,
    ),
    LearnTopic(
        id = "breastfeeding",
        titleHi = "स्तनपान की शुरुआत",
        titleEn = "Starting breastfeeding",
        summaryHi = "जन्म के बाद जल्द स्तनपान शुरू करना शिशु के लिए अच्छा है।",
        summaryEn = "Starting breastfeeding soon after birth is good for the baby.",
        bodyHi = "जन्म के बाद जितनी जल्द हो सके, दाई या डॉक्टर की मदद से स्तनपान शुरू करें। शुरुआती गाढ़ा पीला दूध शिशु के लिए बहुत उपयोगी होता है; उसे फेंकें नहीं।\n\nशुरुआती महीनों में शिशु को केवल माँ का दूध दें, पानी भी नहीं, जब तक दाई या डॉक्टर कुछ और न कहें। शिशु माँगे तब और दिन-रात बार-बार दूध पिलाएँ।\n\nस्तन में तेज़ दर्द, सूजन, बुख़ार हो या शिशु दूध न पी पा रहा हो तो तुरंत दाई या डॉक्टर से मदद लें। बोतल से दूध पिलाने से संक्रमण का जोखिम बढ़ सकता है।",
        bodyEn = "Start breastfeeding as soon as possible after birth, with help from your midwife or doctor. The first thick yellow milk is very useful for the baby; do not throw it away.\n\nIn the early months give only mother's milk, not even water, unless your midwife or doctor says otherwise. Feed whenever the baby asks, day and night, many times.\n\nGet help from your midwife or doctor at once for severe breast pain, swelling or fever, or if the baby cannot feed. Bottle feeding can raise the risk of infection.",
        minutes = 3,
    ),
    LearnTopic(
        id = "newborn_care",
        titleHi = "नवजात शिशु की देखभाल",
        titleEn = "Caring for a newborn",
        summaryHi = "शिशु को गर्म, साफ़ और माँ के पास रखें।",
        summaryEn = "Keep the baby warm, clean and close to the mother.",
        bodyHi = "शिशु को माँ की छाती से लगाकर गर्म रखें और मौसम अनुसार कपड़े पहनाएँ। नाल को साफ़ और सूखा रखें; उस पर कुछ न लगाएँ, जब तक दाई या डॉक्टर न कहें।\n\nशिशु को छूने से पहले हाथ साबुन से धोएँ। टीके की तारीख़ शिशु के स्वास्थ्य रिकॉर्ड में देखकर समय पर लगवाएँ और शिशु का वज़न नियमित कराएँ।\n\nशिशु दूध न पिए, तेज़ साँस ले, शरीर बहुत ठंडा या गर्म लगे, दौरे पड़ें या नाल से बदबू-पस आए तो तुरंत अस्पताल जाएँ।",
        bodyEn = "Keep the baby warm against the mother's chest and dress the baby for the weather. Keep the cord clean and dry; do not apply anything on it unless your midwife or doctor says so.\n\nWash hands with soap before touching the baby. Check vaccine dates in your baby's health record, get vaccines on time and weigh the baby regularly.\n\nGo to hospital at once if the baby does not feed, breathes fast, feels very cold or hot, has convulsions, or the cord has a bad smell or pus.",
        minutes = 3,
    ),
    LearnTopic(
        id = "family_planning",
        titleHi = "प्रसव के बाद परिवार नियोजन",
        titleEn = "Family planning after birth",
        summaryHi = "अगली गर्भावस्था में अंतर रखने से माँ और शिशु की सेहत अच्छी रहती है।",
        summaryEn = "Spacing the next pregnancy keeps mother and baby healthier.",
        bodyHi = "प्रसव के बाद गर्भावस्था फिर जल्दी हो सकती है, इसलिए पहले से परिवार नियोजन पर बात करें। यह निर्णय महिला और परिवार का है; किसी दबाव में निर्णय न लें।\n\nकई सुरक्षित विकल्प उपलब्ध हैं। कौन-सा विकल्प आपके लिए ठीक है, यह आपकी सेहत और इच्छा पर निर्भर करता है। दाई या डॉक्टर से हर विकल्प के फ़ायदे और संभावित असर पूछें।\n\nकोई तरीका अपनाने के बाद तेज़ दर्द, अधिक ख़ून या बुख़ार हो तो तुरंत क्लिनिक जाएँ। तरीका बदलना या बंद करना हो तो पहले सलाह लें।",
        bodyEn = "Pregnancy can happen again soon after birth, so discuss family planning in advance. The decision belongs to the woman and family; do not decide under pressure.\n\nMany safe options are available. Which option suits you depends on your health and wishes. Ask your midwife or doctor about the benefits and possible effects of each option.\n\nAfter adopting a method, go to a clinic at once for severe pain, heavy bleeding or fever. Take advice before changing or stopping a method.",
        minutes = 3,
    ),
    LearnTopic(
        id = "mental_health",
        titleHi = "मन की सेहत और आराम",
        titleEn = "Mental wellbeing and rest",
        summaryHi = "चिंता और थकान होना आम है; मदद माँगना कमज़ोरी नहीं है।",
        summaryEn = "Worry and tiredness are common; asking for help is not weakness.",
        bodyHi = "गर्भावस्था में मन का बदलना, चिंता और नींद की कठिनाई आम है। दिन में कुछ आराम करें, हल्की सैर करें यदि दाई या डॉक्टर ने मना न किया हो, और परिवार से काम बाँटने को कहें।\n\nअपनी बात किसी भरोसेमंद व्यक्ति, दाई या डॉक्टर से साझा करें। लंबे समय तक बहुत उदासी, किसी काम में मन न लगना, या खुद को नुक़सान पहुँचाने के विचार आएँ तो तुरंत मदद लें और अकेली न रहें।\n\nघर में मारपीट या डर का माहौल हो तो किसी भरोसेमंद व्यक्ति, दाई या डॉक्टर को बताएँ। आपकी सुरक्षा सबसे ज़रूरी है।",
        bodyEn = "Mood changes, worry and sleep difficulty are common in pregnancy. Rest during the day, take a gentle walk if your midwife or doctor has not advised against it, and ask the family to share work.\n\nShare your feelings with a trusted person, your midwife or your doctor. If sadness lasts long, nothing feels enjoyable, or thoughts of harming yourself come, get help at once and do not stay alone.\n\nIf there is violence or fear at home, tell a trusted person, your midwife or your doctor. Your safety matters most.",
        minutes = 3,
    ),
    LearnTopic(
        id = "hygiene",
        titleHi = "साफ़-सफ़ाई और संक्रमण से बचाव",
        titleEn = "Hygiene and preventing infection",
        summaryHi = "साबुन से हाथ धोना और साफ़ पानी कई बीमारियों से बचाता है।",
        summaryEn = "Washing hands with soap and clean water prevents many illnesses.",
        bodyHi = "खाना बनाने और खाने से पहले, शौचालय के बाद और शिशु को छूने से पहले हाथ साबुन से धोएँ। पीने का पानी ढककर रखें और साफ़ बर्तन से निकालें।\n\nशौचालय का उपयोग करें और आस-पास गंदा पानी जमा न होने दें। रोज़ नहाएँ और साफ़ सूती कपड़े पहनें।\n\nपेशाब में जलन, तेज़ बदबूदार स्राव, खुजली या बुख़ार हो तो खुद दवा न लें; क्लिनिक में जाँच कराएँ।",
        bodyEn = "Wash hands with soap before cooking and eating, after using the toilet and before touching the baby. Keep drinking water covered and take it out with a clean vessel.\n\nUse a toilet and do not let dirty water collect nearby. Bathe daily and wear clean cotton clothes.\n\nFor burning urination, strong-smelling discharge, itching or fever, do not take medicine on your own; get checked at a clinic.",
        minutes = 2,
    ),
    LearnTopic(
        id = "rights_and_choices",
        titleHi = "देखभाल में आपके अधिकार और चुनाव",
        titleEn = "Your rights and choices in care",
        summaryHi = "सम्मानजनक देखभाल, जानकारी और अपनी पसंद — हर जगह आपके हक़ हैं।",
        summaryEn = "Respectful care, clear information and your own choices — wherever you live.",
        bodyHi = "आपको सम्मान के साथ देखभाल पाने, हर जाँच और इलाज के बारे में आसान भाषा में जानकारी पाने, और सवाल पूछने का हक़ है। कोई भी प्रक्रिया आपकी सहमति के बिना नहीं होनी चाहिए, सिवाय आपात स्थिति के।\n\nआप प्रसव साथी चुन सकती हैं, प्रसव की जगह और तरीके पर अपनी पसंद बता सकती हैं, और दूसरी राय भी माँग सकती हैं। अपनी पसंद गर्भावस्था नोट्स में लिखकर दाई या डॉक्टर से पहले बात कर लें।\n\nसेवाएँ, खर्च और नियम हर देश और क्षेत्र में अलग होते हैं। अपने क्षेत्र में क्या उपलब्ध है, खर्च कितना है और आपातकालीन नंबर क्या है — यह अपनी दाई, डॉक्टर या क्लिनिक से पहले पक्का कर लें।",
        bodyEn = "You have the right to respectful care, to clear information about every test and treatment in language you understand, and to ask questions. Nothing should be done without your consent, except in an emergency.\n\nYou can choose a birth partner, say where and how you would like to give birth, and ask for a second opinion. Write your preferences in your pregnancy notes and talk them through with your midwife or doctor in advance.\n\nServices, costs and rules differ by country and area. Confirm locally — with your midwife, doctor or clinic — what care is available near you, what it costs, and what your local emergency number is.",
        minutes = 3,
    ),
)

fun topicById(id: String): LearnTopic? = learnTopics.firstOrNull { it.id == id }
