package com.maasaathi.app.content

/**
 * Categorised suggested questions for midwife or doctor visits:
 * 8 categories, 80 original EN + HI questions.
 *
 * Original Bloom draft content — clinical & language review required.
 */

data class SuggestedQuestion(
    val key: String,
    val categoryKey: String,
    val textHi: String,
    val textEn: String,
)

data class QuestionCategory(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    val questions: List<SuggestedQuestion>,
)

private fun sq(key: String, cat: String, en: String, hi: String) =
    SuggestedQuestion(key, cat, hi, en)

val questionCategories: List<QuestionCategory> = listOf(
    QuestionCategory(
        "discomforts", "शरीर की तकलीफ़ें", "Not feeling well",
        listOf(
            sq("q_disc_1", "discomforts", "What safe options can help with ongoing nausea or vomiting?", "लगातार जी मिचलाने या उल्टी में कौन-से सुरक्षित उपाय मदद कर सकते हैं?"),
            sq("q_disc_2", "discomforts", "I feel very tired most days — should my iron or thyroid be checked?", "मुझे ज़्यादातर दिन बहुत थकान रहती है — क्या ख़ून या थायरॉइड जाँच करानी चाहिए?"),
            sq("q_disc_3", "discomforts", "What can I safely do for frequent heartburn or acidity?", "बार-बार सीने में जलन या एसिडिटी के लिए मैं सुरक्षित रूप से क्या कर सकती हूँ?"),
            sq("q_disc_4", "discomforts", "How can I ease constipation safely during pregnancy?", "गर्भावस्था में कब्ज़ से सुरक्षित राहत कैसे मिल सकती है?"),
            sq("q_disc_5", "discomforts", "When is swelling in my feet normal, and when should I get checked immediately?", "पैरों की सूजन कब सामान्य होती है और कब तुरंत जाँच करानी चाहिए?"),
            sq("q_disc_6", "discomforts", "I have been getting headaches — what signs mean I should call right away?", "मुझे सिरदर्द हो रहा है — किन संकेतों पर तुरंत संपर्क करना चाहिए?"),
            sq("q_disc_7", "discomforts", "Is my lower back or pelvic pain normal, and what stretches or support help?", "क्या कमर या कूल्हों का दर्द सामान्य है, और कौन-सा सहारा मदद करेगा?"),
            sq("q_disc_8", "discomforts", "I feel dizzy when standing up — could my blood pressure or haemoglobin be low?", "उठते समय चक्कर आते हैं — क्या मेरा रक्तचाप या हीमोग्लोबिन कम हो सकता है?"),
            sq("q_disc_9", "discomforts", "What helps with night-time leg cramps?", "रात में पैरों की ऐंठन में क्या मदद करता है?"),
            sq("q_disc_10", "discomforts", "I have been feeling anxious or low — what support is available for me?", "मेरा मन उदास या चिंतित रहता है — मेरे लिए क्या सहायता उपलब्ध है?"),
            sq("q_disc_11", "discomforts", "Is this vaginal discharge normal, or should it be checked for infection?", "क्या यह स्राव सामान्य है, या संक्रमण की जाँच होनी चाहिए?"),
            sq("q_disc_12", "discomforts", "I feel breathless on mild effort — is this expected at my week?", "हल्के काम में साँस फूलती है — क्या मेरे सप्ताह में यह सामान्य है?"),
        ),
    ),
    QuestionCategory(
        "baby_wellbeing", "शिशु के बारे में चिंताएँ", "Baby & growth",
        listOf(
            sq("q_baby_1", "baby_wellbeing", "Is my baby growing well for my current week?", "क्या मेरे सप्ताह के हिसाब से शिशु का विकास ठीक है?"),
            sq("q_baby_2", "baby_wellbeing", "When should I start noticing regular baby movements, and what pattern should I watch?", "मुझे शिशु की नियमित हलचल कब से महसूस होगी और किस पैटर्न पर ध्यान देना है?"),
            sq("q_baby_3", "baby_wellbeing", "What should I do straight away if baby's movements feel quieter than usual?", "अगर शिशु की हलचल पहले से कम लगे तो मुझे तुरंत क्या करना चाहिए?"),
            sq("q_baby_4", "baby_wellbeing", "Where is my placenta positioned, and does it affect my birth plan?", "मेरी प्लेसेंटा किस स्थिति में है, और क्या इससे प्रसव योजना पर असर पड़ेगा?"),
            sq("q_baby_5", "baby_wellbeing", "Is my amniotic fluid level healthy?", "क्या एम्नियोटिक तरल की मात्रा सामान्य है?"),
            sq("q_baby_6", "baby_wellbeing", "What position is my baby lying in right now?", "शिशु अभी किस स्थिति में है?"),
            sq("q_baby_7", "baby_wellbeing", "What did my latest ultrasound measurements show?", "मेरे पिछले अल्ट्रासाउंड की माप क्या बताती हैं?"),
            sq("q_baby_8", "baby_wellbeing", "Can we listen to my baby's heartbeat today?", "क्या आज हम शिशु की धड़कन सुन सकते हैं?"),
        ),
    ),
    QuestionCategory(
        "food_nutrition", "खाना-पीना और पोषण", "Food & nutrition",
        listOf(
            sq("q_food_1", "food_nutrition", "What daily protein and iron foods best fit my usual home diet?", "मेरे रोज़ के घर के खाने में प्रोटीन और आयरन के सबसे अच्छे स्रोत क्या हैं?"),
            sq("q_food_2", "food_nutrition", "Which local foods or drinks should I avoid during pregnancy?", "गर्भावस्था में किन स्थानीय खाने-पीने की चीज़ों से बचना चाहिए?"),
            sq("q_food_3", "food_nutrition", "How much tea or coffee is safe for me per day?", "मेरे लिए दिन में कितनी चाय या कॉफ़ी सुरक्षित है?"),
            sq("q_food_4", "food_nutrition", "Is my weight gain tracking well for my starting BMI?", "मेरे शुरुआती वज़न के अनुसार वज़न बढ़त ठीक चल रही है?"),
            sq("q_food_5", "food_nutrition", "If I have high blood sugar, what meal timing or adjustments do you advise?", "अगर ब्लड शुगर ज़्यादा हो, तो खाने के समय और चुनाव में क्या बदलाव करूँ?"),
            sq("q_food_6", "food_nutrition", "How much water should I aim to drink each day in this weather?", "इस मौसम में मुझे रोज़ लगभग कितना पानी पीना चाहिए?"),
            sq("q_food_7", "food_nutrition", "Are fasting days safe for me during pregnancy, or should I skip them?", "क्या गर्भावस्था में उपवास रखना मेरे लिए सुरक्षित है या टालना चाहिए?"),
            sq("q_food_8", "food_nutrition", "Are herbal teas or home remedies safe at this stage?", "क्या इस चरण में हर्बल चाय या घरेलू नुस्ख़े सुरक्षित हैं?"),
        ),
    ),
    QuestionCategory(
        "medicines", "दवाएँ, टीके और सप्लीमेंट", "Medicines & supplements",
        listOf(
            sq("q_med_1", "medicines", "Which daily supplements (iron, folic acid, calcium, vitamin D) should I take and when?", "मुझे कौन-से सप्लीमेंट (आयरन, फोलिक एसिड, कैल्शियम, विटामिन D) कब और कैसे लेने हैं?"),
            sq("q_med_2", "medicines", "Can I take my iron and calcium tablets together, or should I space them apart?", "क्या आयरन और कैल्शियम साथ ले सकती हूँ या उनके बीच अंतर रखना चाहिए?"),
            sq("q_med_3", "medicines", "Are my existing regular prescriptions safe to continue?", "क्या मेरी पहले से चल रही नियमित दवाएँ जारी रखना सुरक्षित है?"),
            sq("q_med_4", "medicines", "Which vaccines are recommended during pregnancy and in which week?", "गर्भावस्था में कौन-से टीके किस सप्ताह में लगवाने चाहिए?"),
            sq("q_med_5", "medicines", "What pain or fever medicine is safest if I get a cold or fever?", "बुख़ार या सर्दी होने पर कौन-सी दवा सबसे सुरक्षित है?"),
            sq("q_med_6", "medicines", "My iron tablet upsets my stomach — can we adjust the timing or form?", "आयरन की गोली से पेट ख़राब लगता है — क्या समय या प्रकार बदल सकते हैं?"),
            sq("q_med_7", "medicines", "Do I need a blood-group antibody (Rh) injection at any stage?", "क्या मुझे किसी चरण में Rh रक्त-समूह इंजेक्शन की ज़रूरत है?"),
            sq("q_med_8", "medicines", "Until when after birth should I continue my supplements?", "प्रसव के बाद कब तक सप्लीमेंट जारी रखने हैं?"),
        ),
    ),
    QuestionCategory(
        "skin_body", "शरीर, त्वचा और रोज़मर्रा", "Body, sleep & daily life",
        listOf(
            sq("q_body_1", "skin_body", "Is mild exercise or walking safe for me, and what movements should I avoid?", "क्या हल्की सैर या व्यायाम मेरे लिए सुरक्षित है और किन चीज़ों से बचना चाहिए?"),
            sq("q_body_2", "skin_body", "What sleeping positions are best as my bump grows?", "पेट बढ़ने पर सोने की कौन-सी करवट सबसे अच्छी रहती है?"),
            sq("q_body_3", "skin_body", "I have intense itching on my palms or soles — should I get a liver test?", "मेरी हथेलियों या तलवों में तेज़ खुजली है — क्या इसकी जाँच करानी चाहिए?"),
            sq("q_body_4", "skin_body", "Is travelling by bus, train, or flight safe at my current week?", "मेरे वर्तमान सप्ताह में बस, ट्रेन या हवाई यात्रा सुरक्षित है?"),
            sq("q_body_5", "skin_body", "Are hair dye, skincare creams, or salon treatments safe right now?", "क्या अभी हेयर डाई या त्वचा की क्रीम का उपयोग सुरक्षित है?"),
            sq("q_body_6", "skin_body", "Is sex safe during my pregnancy, or are there reasons to avoid it?", "क्या मेरी गर्भावस्था में शारीरिक संबंध सुरक्षित हैं?"),
            sq("q_body_7", "skin_body", "How much lifting or household work is safe for me now?", "अभी कितना वज़न उठाना या घर का काम करना मेरे लिए सुरक्षित है?"),
            sq("q_body_8", "skin_body", "When is it safe to start pelvic floor (Kegel) exercises?", "पेल्विक फ़्लोर (कीगल) अभ्यास कब से करना सुरक्षित है?"),
        ),
    ),
    QuestionCategory(
        "labour_birth", "प्रसव और जन्म", "Labour & birth",
        listOf(
            sq("q_lab_1", "labour_birth", "What exact signs tell me it is time to come to the hospital or birth centre?", "किन स्पष्ट संकेतों पर मुझे अस्पताल या जन्म केंद्र आना चाहिए?"),
            sq("q_lab_2", "labour_birth", "What should I do if my waters break before contractions start?", "अगर प्रसव दर्द शुरू होने से पहले पानी की थैली फट जाए तो क्या करूँ?"),
            sq("q_lab_3", "labour_birth", "Can my birth partner stay with me throughout labour and delivery?", "क्या मेरा जन्म साथी पूरे प्रसव और जन्म के दौरान मेरे साथ रह सकता है?"),
            sq("q_lab_4", "labour_birth", "What pain relief options are available at this facility?", "इस अस्पताल या केंद्र में दर्द से राहत के कौन-से विकल्प उपलब्ध हैं?"),
            sq("q_lab_5", "labour_birth", "Can we review my birth wishes together before week 36?", "क्या हम सप्ताह 36 से पहले मेरी जन्म योजना साथ देख सकते हैं?"),
            sq("q_lab_6", "labour_birth", "Under what circumstances would you recommend induction or a caesarean?", "किन स्थितियों में आप इंडक्शन या सिज़ेरियन की सलाह देंगी?"),
            sq("q_lab_7", "labour_birth", "Is immediate skin-to-skin contact and delayed cord clamping routine here?", "क्या यहाँ जन्म के तुरंत बाद त्वचा-से-त्वचा संपर्क और देर से नाल काटना सामान्य है?"),
            sq("q_lab_8", "labour_birth", "How can I tell true labour contractions from Braxton Hicks tightening?", "मैं असली प्रसव दर्द और झूठे संकुचन (Braxton Hicks) में अंतर कैसे पहचानूँ?"),
            sq("q_lab_9", "labour_birth", "What if I go past my estimated due date?", "अगर संभावित प्रसव तारीख़ निकल जाए तो आगे क्या प्रक्रिया होगी?"),
            sq("q_lab_10", "labour_birth", "Can I move around and choose my birth position if all is well?", "अगर सब ठीक हो तो क्या मैं टहल सकती हूँ और अपनी प्रसव मुद्रा चुन सकती हूँ?"),
            sq("q_lab_11", "labour_birth", "How long do mothers usually stay after a vaginal birth or caesarean?", "सामान्य प्रसव या सिज़ेरियन के बाद अस्पताल में कितने दिन रहना होता है?"),
            sq("q_lab_12", "labour_birth", "What if I had a previous caesarean — am I a candidate for VBAC?", "यदि पहले सिज़ेरियन हुआ हो, तो क्या सामान्य प्रसव संभव है?"),
        ),
    ),
    QuestionCategory(
        "appointments", "जाँच, रिपोर्ट और संपर्क", "Visits & emergencies",
        listOf(
            sq("q_apt_1", "appointments", "When is my next routine appointment, and what will happen there?", "मेरी अगली नियमित जाँच कब है और उसमें क्या-क्या होगा?"),
            sq("q_apt_2", "appointments", "What do my latest blood and urine test results mean?", "मेरी पिछली ख़ून और पेशाब की रिपोर्टों का क्या मतलब है?"),
            sq("q_apt_3", "appointments", "Which scans or screening tests are coming up next?", "आगे कौन-से स्कैन या जाँच होने वाले हैं?"),
            sq("q_apt_4", "appointments", "Which phone number should I call if I have a concern at night or on a weekend?", "रात या छुट्टी के दिन कोई परेशानी हो तो किस नंबर पर संपर्क करूँ?"),
            sq("q_apt_5", "appointments", "Which danger signs mean I should go straight to emergency care without waiting?", "किन ख़तरे के संकेतों पर बिना इंतज़ार सीधे आपातकालीन कक्ष जाना चाहिए?"),
            sq("q_apt_6", "appointments", "Should I bring any specific documents or reports when I come for delivery?", "प्रसव के लिए आते समय कौन-से ख़ास काग़ज़ात साथ लाने होंगे?"),
            sq("q_apt_7", "appointments", "How do I pre-register at the hospital for delivery?", "प्रसव के लिए अस्पताल में पहले से पंजीकरण कैसे करें?"),
            sq("q_apt_8", "appointments", "Who should I contact if I need to reschedule an appointment?", "मुलाक़ात की तारीख़ बदलनी हो तो किससे संपर्क करूँ?"),
            sq("q_apt_9", "appointments", "Can I get a written copy of my records to keep in my folder?", "क्या मुझे अपनी फ़ाइल के लिए रिपोर्टों की लिखित प्रति मिल सकती है?"),
            sq("q_apt_10", "appointments", "Are there local antenatal or breastfeeding classes you recommend?", "क्या कोई प्रसव-पूर्व या स्तनपान कक्षा है जिसकी आप सलाह देंगी?"),
        ),
    ),
    QuestionCategory(
        "general", "प्रसव के बाद और नवजात", "After birth & newborn",
        listOf(
            sq("q_gen_1", "general", "Who will help me get started with breastfeeding in the first hours?", "शुरुआती घंटों में स्तनपान शुरू करने में मेरी मदद कौन करेगा?"),
            sq("q_gen_2", "general", "When is my postnatal check-up and baby's first health check?", "मेरी प्रसव-बाद जाँच और शिशु की पहली जाँच कब होगी?"),
            sq("q_gen_3", "general", "What newborn tests and first vaccinations happen before discharge?", "छुट्टी से पहले नवजात की कौन-सी जाँच और पहले टीके लगते हैं?"),
            sq("q_gen_4", "general", "How do I care for baby's umbilical cord stump safely at home?", "घर पर शिशु की गर्भनाल की सुरक्षित देखभाल कैसे करें?"),
            sq("q_gen_5", "general", "What signs of jaundice or feeding difficulty in a newborn need prompt care?", "नवजात में पीलिया या दूध पीने की दिक्कत के किन संकेतों पर तुरंत दिखाएँ?"),
            sq("q_gen_6", "general", "What postnatal warning signs in myself should I watch for at home?", "घर लौटने के बाद अपने शरीर में किन ख़तरे के लक्षणों पर ध्यान दूँ?"),
            sq("q_gen_7", "general", "How can I safely recover my pelvic floor and core after birth?", "प्रसव के बाद मैं पेल्विक फ़्लोर और शरीर को सुरक्षित रूप से कैसे मज़बूत करूँ?"),
            sq("q_gen_8", "general", "What family-planning options are safe while breastfeeding?", "स्तनपान के दौरान परिवार नियोजन के कौन-से विकल्प सुरक्षित हैं?"),
            sq("q_gen_9", "general", "What are safe sleep practices for my newborn from day one?", "पहले दिन से नवजात के लिए सुरक्षित नींद के नियम क्या हैं?"),
            sq("q_gen_10", "general", "Where can I reach breastfeeding or postnatal emotional support after going home?", "घर जाने के बाद स्तनपान या मानसिक सहायता के लिए कहाँ संपर्क करूँ?"),
        ),
    ),
)

fun suggestedQuestionByKey(key: String?): SuggestedQuestion? {
    if (key == null) return null
    return questionCategories.asSequence().flatMap { it.questions.asSequence() }
        .firstOrNull { it.key == key }
}
