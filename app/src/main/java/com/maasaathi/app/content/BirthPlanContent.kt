package com.maasaathi.app.content

import com.maasaathi.app.data.HospitalBagKind

/**
 * Structured Birth Plan (14 categories, 78 original preferences) and
 * Multi-Bag Hospital Packing templates (4 bags, 65 original items).
 *
 * Original Bloom draft content — clinical & language review required.
 * Preferences are conversation starters with a midwife or doctor, never
 * rigid guarantees, because birth plans adapt to keep mother and baby safe.
 */

data class BirthPlanItemTemplate(
    val key: String,
    val labelHi: String,
    val labelEn: String,
)

data class BirthPlanCategory(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    val items: List<BirthPlanItemTemplate>,
)

val birthPlanCategories: List<BirthPlanCategory> = listOf(
    BirthPlanCategory(
        "environment", "माहौल और कमरा", "Birth environment",
        listOf(
            BirthPlanItemTemplate("env_hospital", "अस्पताल या जन्म केंद्र में प्रसव", "Give birth at a hospital or birth centre"),
            BirthPlanItemTemplate("env_home_long", "जब तक सुरक्षित हो, शुरुआती प्रसव घर पर बिताना", "Stay at home during early labour while safe"),
            BirthPlanItemTemplate("env_dim_light", "कमरे में हल्की और शांत रोशनी", "Keep lighting soft and dim where possible"),
            BirthPlanItemTemplate("env_quiet", "कमरे में शांति और कम शोर", "Keep the room calm and quiet"),
            BirthPlanItemTemplate("env_music", "अपना पसंद का संगीत या प्रार्थना सुनना", "Play my own music or calming audio"),
            BirthPlanItemTemplate("env_female_staff", "संभव हो तो महिला दाई या डॉक्टर", "Prefer female midwife or doctor if available"),
            BirthPlanItemTemplate("env_private", "संभव हो तो निजी कमरा", "Prefer a private room if available"),
        ),
    ),
    BirthPlanCategory(
        "companions", "साथी और परिवार", "Companions & support",
        listOf(
            BirthPlanItemTemplate("comp_partner", "जन्म साथी को प्रसव के दौरान साथ रखना", "Have my birth partner with me throughout labour"),
            BirthPlanItemTemplate("comp_family", "माँ या भरोसेमंद परिजन को साथ रखना", "Have a family member or trusted companion present"),
            BirthPlanItemTemplate("comp_doula", "डौला या जन्म सहायक को साथ रखना", "Have a doula or birth supporter with me"),
            BirthPlanItemTemplate("comp_essential_only", "कमरे में केवल ज़रूरी स्वास्थ्यकर्मी हों", "Keep only essential care staff in the room"),
            BirthPlanItemTemplate("comp_no_students", "जाँच से पहले प्रशिक्षुओं के लिए मेरी अनुमति लें", "Ask my permission before students observe"),
            BirthPlanItemTemplate("comp_visitors_later", "मुलाक़ातियों को प्रसव के बाद आराम के समय के बाद बुलाना", "Wait for visitors until we have rested"),
        ),
    ),
    BirthPlanCategory(
        "labour_movement", "प्रसव के दौरान गतिविधि", "During labour",
        listOf(
            BirthPlanItemTemplate("lab_walk", "जहाँ सुरक्षित हो, टहलना और स्थिति बदलना", "Move around and change positions freely when safe"),
            BirthPlanItemTemplate("lab_eat_drink", "सलाह के अनुसार हल्का पानी या पेय लेना", "Sip water or light fluids as advised"),
            BirthPlanItemTemplate("lab_warm_shower", "गर्म स्नान या सिंकाई का उपयोग", "Use a warm shower or warm compress for comfort"),
            BirthPlanItemTemplate("lab_breathing", "साँस और ध्यान की तकनीकों का उपयोग", "Use breathing and relaxation techniques"),
            BirthPlanItemTemplate("lab_ball", "जन्म बॉल या सहारे का उपयोग", "Use a birthing ball or support cushion"),
            BirthPlanItemTemplate("lab_explain_first", "हर जाँच से पहले सरल शब्दों में समझाएँ", "Explain every check or procedure before doing it"),
        ),
    ),
    BirthPlanCategory(
        "pain_relief", "दर्द में राहत के विकल्प", "Pain relief choices",
        listOf(
            BirthPlanItemTemplate("pain_non_med", "पहले बिना दवा के तरीक़े आज़माना (साँस, मालिश)", "Try non-medical comfort first (breathing, massage)"),
            BirthPlanItemTemplate("pain_ask_not_offer", "दवा तभी दें जब मैं पूछूँ या चर्चा हो", "Discuss pain relief options with me when I ask"),
            BirthPlanItemTemplate("pain_gas", "गैस और हवा (जहाँ उपलब्ध हो) के बारे में जानना", "Open to gas and air where available"),
            BirthPlanItemTemplate("pain_epidural", "एपिड्यूरल विकल्प के लिए तैयार", "Open to an epidural if I choose it"),
            BirthPlanItemTemplate("pain_avoid_epidural", "यदि संभव हो तो एपिड्यूरल से बचना", "Prefer to avoid an epidural if manageable"),
            BirthPlanItemTemplate("pain_flexible", "प्रसव के समय स्थिति के अनुसार निर्णय बदलना", "Stay flexible and decide as labour progresses"),
        ),
    ),
    BirthPlanCategory(
        "monitoring", "शिशु की निगरानी", "Baby monitoring",
        listOf(
            BirthPlanItemTemplate("mon_intermittent", "सुरक्षित होने पर समय-समय पर धड़कन की जाँच", "Prefer intermittent heartbeat checks when safe"),
            BirthPlanItemTemplate("mon_mobile", "निगरानी के दौरान हिलने-डुलने की सुविधा", "Prefer mobile monitoring if continuous checks are needed"),
            BirthPlanItemTemplate("mon_explain", "मॉनिटर की रीडिंग सरल शब्दों में बताएँ", "Explain what the monitoring shows in plain language"),
            BirthPlanItemTemplate("mon_minimal_exams", "आंतरिक जाँच केवल ज़रूरी होने पर और अनुमति से", "Keep internal exams to what is needed, with consent"),
        ),
    ),
    BirthPlanCategory(
        "induction", "प्रसव शुरू करना और गति बढ़ाना", "Induction & speeding labour",
        listOf(
            BirthPlanItemTemplate("ind_spontaneous", "सुरक्षित होने पर स्वाभाविक शुरुआत का इंतज़ार", "Wait for labour to start naturally while safe"),
            BirthPlanItemTemplate("ind_discuss_options", "यदि इंडक्शन ज़रूरी हो तो सभी विकल्प समझाएँ", "Discuss all options and reasons if induction is advised"),
            BirthPlanItemTemplate("ind_waters", "पानी की थैली स्वतः फटने देना जब तक सुरक्षित हो", "Let waters break naturally unless medically advised"),
            BirthPlanItemTemplate("ind_time_decide", "गैर-आपात फ़ैसलों से पहले साथी से बात का समय", "Have a few minutes with my partner before non-urgent decisions"),
        ),
    ),
    BirthPlanCategory(
        "delivery", "शिशु के जन्म के समय", "Delivery positions & pushing",
        listOf(
            BirthPlanItemTemplate("del_upright", "बैठकर, खड़े होकर या करवट से जन्म देना", "Give birth upright, kneeling, or side-lying if safe"),
            BirthPlanItemTemplate("del_own_pace", "शरीर के संकेत के अनुसार ज़ोर लगाना", "Follow my body's urge to push with gentle guidance"),
            BirthPlanItemTemplate("del_mirror", "शिशु को आते देखने के लिए शीशे का विकल्प", "Option to use a mirror or touch baby's head"),
            BirthPlanItemTemplate("del_catch", "संभव हो तो साथी या मैं शिशु को थामें", "Have my partner or me help receive baby if safe"),
            BirthPlanItemTemplate("del_gender", "हमें खुद शिशु का लिंग देखने दें", "Let us discover whether baby is a boy or girl ourselves"),
        ),
    ),
    BirthPlanCategory(
        "tearing_care", "पेरिनियम की देखभाल", "Tearing & episiotomy care",
        listOf(
            BirthPlanItemTemplate("tear_warm_cloth", "जन्म के समय गर्म गीले कपड़े का सहारा", "Use a warm compress to support the perineum"),
            BirthPlanItemTemplate("tear_avoid_epi", "केवल चिकित्सकीय ज़रूरत पर ही एपिसियोटॉमी", "Use episiotomy only when clinically necessary"),
            BirthPlanItemTemplate("tear_numbing", "टांके ज़रूरी हों तो पहले सुन्न करने की दवा", "Use local numbing before any stitches if needed"),
            BirthPlanItemTemplate("tear_discuss", "आगे की देखभाल की साफ़ जानकारी दें", "Give clear instructions for healing afterward"),
        ),
    ),
    BirthPlanCategory(
        "c_section", "यदि सिज़ेरियन (C-section) हो", "If a caesarean birth is needed",
        listOf(
            BirthPlanItemTemplate("cs_partner", "संभव हो तो जन्म साथी मेरे पास रहें", "Have my birth partner beside me if permitted"),
            BirthPlanItemTemplate("cs_awake", "सुरक्षित होने पर रीढ़ की सुन्नता में जाग्रत रहना", "Stay awake with regional anaesthesia if safe"),
            BirthPlanItemTemplate("cs_narrate", "प्रक्रिया के दौरान धीरे-धीरे बताते रहें", "Explain what is happening step by step"),
            BirthPlanItemTemplate("cs_lower_drape", "जन्म के क्षण पर्दा नीचे करके शिशु को दिखाएँ", "Lower the drape or hold baby up so I can see right away"),
            BirthPlanItemTemplate("cs_skin_to_skin", "सुरक्षित होते ही त्वचा-से-त्वचा संपर्क", "Have skin-to-skin as soon as medically safe"),
            BirthPlanItemTemplate("cs_partner_hold", "मैं न पकड़ पाऊँ तो साथी शिशु को थामें", "Have my birth partner hold baby if I cannot right away"),
        ),
    ),
    BirthPlanCategory(
        "cord_care", "गर्भनाल की देखभाल", "Umbilical cord",
        listOf(
            BirthPlanItemTemplate("cord_delayed", "सुरक्षित होने पर गर्भनाल काटने में देरी (delayed clamping)", "Delayed cord clamping while safe for baby"),
            BirthPlanItemTemplate("cord_partner_cut", "संभव हो तो जन्म साथी गर्भनाल काटें", "Have my birth partner cut the cord if possible"),
            BirthPlanItemTemplate("cord_placenta_natural", "प्लेसेंटा निकालने के विकल्पों पर पहले बात", "Discuss physiological vs managed delivery of placenta"),
            BirthPlanItemTemplate("cord_keep_calm", "जन्म के तुरंत बाद शांति और समय दें", "Keep the first moments unhurried where safe"),
        ),
    ),
    BirthPlanCategory(
        "after_birth", "जन्म के तुरंत बाद", "Immediately after birth",
        listOf(
            BirthPlanItemTemplate("aft_skin_to_skin", "तुरंत त्वचा-से-त्वचा संपर्क (पहला सुनहरा घंटा)", "Immediate skin-to-skin contact right after birth"),
            BirthPlanItemTemplate("aft_delay_weigh", "सुरक्षित होने पर वज़न व जाँच थोड़ी देर बाद", "Delay routine weighing/measuring after first cuddle if safe"),
            BirthPlanItemTemplate("aft_delay_bath", "पहले 24 घंटे स्नान टालना", "Delay baby's first bath for at least 24 hours"),
            BirthPlanItemTemplate("aft_room_in", "शिशु हमेशा मेरे साथ कमरे में रहे", "Keep baby in the room with me at all times"),
            BirthPlanItemTemplate("aft_vitamin_k", "नवजात जाँच और विटामिन K पर स्पष्ट चर्चा", "Explain newborn checks and vitamin K before giving"),
            BirthPlanItemTemplate("aft_quiet_bonding", "परिवार से पहले माँ-साथी-शिशु का शांत समय", "Quiet bonding time before visitors enter"),
        ),
    ),
    BirthPlanCategory(
        "feeding", "शिशु का पोषण", "Feeding choices",
        listOf(
            BirthPlanItemTemplate("feed_breast", "केवल स्तनपान की शुरुआत करना चाहती हूँ", "Plan to breastfeed exclusively"),
            BirthPlanItemTemplate("feed_first_hour", "पहले घंटे में स्तनपान में मदद चाहिए", "Ask for hands-on help with the first latch"),
            BirthPlanItemTemplate("feed_no_supplement", "चिकित्सकीय कारण के बिना फ़ॉर्मूला या पानी न दें", "Do not give formula or water unless medically needed and discussed"),
            BirthPlanItemTemplate("feed_expressed", "आवश्यकता पर निकाला गया माँ का दूध या फ़ॉर्मूला", "Open to expressed milk or formula feeding"),
            BirthPlanItemTemplate("feed_lactation", "छुट्टी से पहले स्तनपान सलाहकार से मिलना", "Meet a feeding supporter before going home"),
        ),
    ),
    BirthPlanCategory(
        "photos_privacy", "फ़ोटो और गोपनीयता", "Photos & privacy",
        listOf(
            BirthPlanItemTemplate("pho_after_only", "केवल जन्म के बाद शिशु के साथ फ़ोटो", "Photos only after baby is born"),
            BirthPlanItemTemplate("pho_no_video", "प्रसव का वीडियो नहीं बनाना", "No video recording during labour"),
            BirthPlanItemTemplate("pho_private_share", "मेरी अनुमति के बिना कोई फ़ोटो साझा न हो", "No photos shared with others without my permission"),
            BirthPlanItemTemplate("pho_modesty", "पर्दे और शारीरिक गोपनीयता का ध्यान रखें", "Respect privacy and modesty during checks"),
        ),
    ),
    BirthPlanCategory(
        "equipment", "सहायक साधन और संस्कृति", "Comfort & cultural wishes",
        listOf(
            BirthPlanItemTemplate("eq_own_clothes", "प्रसव में अपने आरामदायक कपड़े पहनना", "Wear my own comfortable clothes where allowed"),
            BirthPlanItemTemplate("eq_pillow", "अपना तकिया या कंबल साथ रखना", "Bring my own pillow or shawl"),
            BirthPlanItemTemplate("eq_cultural", "पारिवारिक या धार्मिक परंपरा का सम्मान (नोट में लिखें)", "Honour a family or cultural tradition (see notes)"),
            BirthPlanItemTemplate("eq_language", "स्पष्ट और सरल भाषा में संवाद", "Use plain, calm language — ask if interpreter needed"),
        ),
    ),
)

fun birthPlanItemByKey(key: String): BirthPlanItemTemplate? =
    birthPlanCategories.asSequence().flatMap { it.items.asSequence() }
        .firstOrNull { it.key == key }

// ---------------------------------------------------------------------------
// Multi-Bag Hospital Packing Templates (4 bags, 65 original items)
// ---------------------------------------------------------------------------

data class HospitalBagTemplateItem(
    val key: String,
    val bag: String,
    val labelHi: String,
    val labelEn: String,
    val optional: Boolean = false,
)

data class HospitalBagSection(
    val bag: String,
    val titleHi: String,
    val titleEn: String,
    val items: List<HospitalBagTemplateItem>,
)

val hospitalBagTemplates: List<HospitalBagSection> = listOf(
    HospitalBagSection(
        HospitalBagKind.MUM, "माँ के लिए", "For mum",
        listOf(
            HospitalBagTemplateItem("hbag_m_gown", HospitalBagKind.MUM, "प्रसव के लिए ढीला, आरामदायक सूती कुर्ता या गाउन", "Loose comfortable cotton gown or shirt for labour"),
            HospitalBagTemplateItem("hbag_m_clothes", HospitalBagKind.MUM, "आगे खुलने वाले 2–3 आरामदायक कपड़े (स्तनपान के लिए)", "2–3 front-opening comfortable outfits for feeding"),
            HospitalBagTemplateItem("hbag_m_going_home", HospitalBagKind.MUM, "घर लौटते समय पहनने के ढीले कपड़े", "Loose outfit for going home"),
            HospitalBagTemplateItem("hbag_m_pads", HospitalBagKind.MUM, "मैटरनिटी सैनिटरी पैड (2 पैकेट)", "Maternity sanitary pads (2 packs)"),
            HospitalBagTemplateItem("hbag_m_underwear", HospitalBagKind.MUM, "4–5 ढीले सूती अंडरगारमेंट", "4–5 loose cotton underwear"),
            HospitalBagTemplateItem("hbag_m_bra", HospitalBagKind.MUM, "2 आरामदायक नर्सिंग ब्रा", "2 comfortable nursing bras"),
            HospitalBagTemplateItem("hbag_m_breast_pads", HospitalBagKind.MUM, "ब्रेस्ट पैड", "Breast pads", optional = true),
            HospitalBagTemplateItem("hbag_m_slippers", HospitalBagKind.MUM, "आसानी से पहनने वाली फिसलन-रहित चप्पल", "Easy slip-on non-slip slippers"),
            HospitalBagTemplateItem("hbag_m_socks", HospitalBagKind.MUM, "गर्म मोज़े", "Warm socks", optional = true),
            HospitalBagTemplateItem("hbag_m_shawl", HospitalBagKind.MUM, "हल्की शॉल या दुपट्टा", "Light shawl or cardigan"),
            HospitalBagTemplateItem("hbag_m_towel", HospitalBagKind.MUM, "गहरे रंग का नरम तौलिया", "Soft dark-coloured towel"),
            HospitalBagTemplateItem("hbag_m_toiletries", HospitalBagKind.MUM, "टूथब्रश, पेस्ट, हल्का साबुन, फेसवॉश", "Toothbrush, toothpaste, mild soap, face wash"),
            HospitalBagTemplateItem("hbag_m_comb", HospitalBagKind.MUM, "कंघी और हेयर बैंड / क्लिप", "Comb and hair ties"),
            HospitalBagTemplateItem("hbag_m_lip_balm", HospitalBagKind.MUM, "लिप बाम और मॉइस्चराइज़र", "Lip balm and moisturiser", optional = true),
            HospitalBagTemplateItem("hbag_m_nipple_cream", HospitalBagKind.MUM, "डॉक्टर की सलाह से निप्पल क्रीम", "Soothing nipple balm (if advised)", optional = true),
            HospitalBagTemplateItem("hbag_m_peri_bottle", HospitalBagKind.MUM, "गुनगुने पानी से धोने के लिए स्वच्छ बोतल", "Clean rinse bottle for postnatal comfort", optional = true),
            HospitalBagTemplateItem("hbag_m_water", HospitalBagKind.MUM, "स्ट्रॉ या आसान ढक्कन वाली पानी की बोतल", "Water bottle with easy spout or straw"),
            HospitalBagTemplateItem("hbag_m_snacks", HospitalBagKind.MUM, "हल्का सूखा नाश्ता (खजूर, मखाना, बिस्किट)", "Light snacks (dates, nuts, crackers)"),
            HospitalBagTemplateItem("hbag_m_meds", HospitalBagKind.MUM, "नियमित चल रही दवाएँ", "Any regular prescribed medicines"),
            HospitalBagTemplateItem("hbag_m_glasses", HospitalBagKind.MUM, "चश्मा (यदि पहनती हों)", "Glasses (if worn)", optional = true),
            HospitalBagTemplateItem("hbag_m_charger", HospitalBagKind.MUM, "फ़ोन और लंबा चार्जर केबल", "Phone and long charging cable"),
            HospitalBagTemplateItem("hbag_m_earplugs", HospitalBagKind.MUM, "ईयरप्लग और आई मास्क (वार्ड में आराम के लिए)", "Earplugs and eye mask for ward rest", optional = true),
            HospitalBagTemplateItem("hbag_m_pillow", HospitalBagKind.MUM, "अपना पसंदीदा तकिया", "Your own pillow", optional = true),
            HospitalBagTemplateItem("hbag_m_laundry", HospitalBagKind.MUM, "गंदे कपड़ों के लिए अलग थैला", "Separate bag for used laundry"),
            HospitalBagTemplateItem("hbag_m_tissues", HospitalBagKind.MUM, "टिश्यू पेपर और गीले वाइप्स", "Tissues and gentle wipes"),
            HospitalBagTemplateItem("hbag_m_fan", HospitalBagKind.MUM, "छोटा हाथ का पंखा या ठंडा कपड़ा", "Small hand fan or cool facecloth", optional = true),
            HospitalBagTemplateItem("hbag_m_notebook", HospitalBagKind.MUM, "छोटी डायरी और पेन", "Small notebook and pen", optional = true),
            HospitalBagTemplateItem("hbag_m_book", HospitalBagKind.MUM, "शांत संगीत या पढ़ने की किताब", "Calming playlist or book", optional = true),
        ),
    ),
    HospitalBagSection(
        HospitalBagKind.BABY, "शिशु के लिए", "For baby",
        listOf(
            HospitalBagTemplateItem("hbag_b_bodysuits", HospitalBagKind.BABY, "4–5 नरम सूती कपड़े / रोम्पर (धुले हुए)", "4–5 pre-washed soft cotton outfits"),
            HospitalBagTemplateItem("hbag_b_sleepsuits", HospitalBagKind.BABY, "3–4 पूरी बाजू के आरामदायक कपड़े", "3–4 long-sleeved sleepsuits"),
            HospitalBagTemplateItem("hbag_b_wraps", HospitalBagKind.BABY, "3–4 साफ़ मुलायम सूती लपेटने के कपड़े (स्वैडल)", "3–4 clean soft cotton wraps or swaddles"),
            HospitalBagTemplateItem("hbag_b_blanket", HospitalBagKind.BABY, "मौसम के अनुसार नरम कंबल", "Season-appropriate baby blanket"),
            HospitalBagTemplateItem("hbag_b_caps", HospitalBagKind.BABY, "2 नरम सूती टोपी", "2 soft cotton hats"),
            HospitalBagTemplateItem("hbag_b_socks", HospitalBagKind.BABY, "3 जोड़ी मोज़े और मिटन्स", "3 pairs of socks and scratch mittens"),
            HospitalBagTemplateItem("hbag_b_nappies", HospitalBagKind.BABY, "नवजात डायपर या सूती लंगोट (15–20)", "Newborn nappies or soft cloth nappies (15–20)"),
            HospitalBagTemplateItem("hbag_b_cotton", HospitalBagKind.BABY, "साफ़ रुई और कोमल पोंछने का कपड़ा", "Cotton wool and soft wiping cloths"),
            HospitalBagTemplateItem("hbag_b_wipes", HospitalBagKind.BABY, "बिना खुशबू वाले शिशु वाइप्स", "Fragrance-free newborn wipes", optional = true),
            HospitalBagTemplateItem("hbag_b_burp", HospitalBagKind.BABY, "3–4 मलमल के छोटे कपड़े (बर्प क्लॉथ)", "3–4 soft muslin burp cloths"),
            HospitalBagTemplateItem("hbag_b_towel", HospitalBagKind.BABY, "शिशु का नरम तौलिया", "Soft baby towel"),
            HospitalBagTemplateItem("hbag_b_going_home", HospitalBagKind.BABY, "घर ले जाने के लिए ख़ास कपड़े", "Going-home outfit for baby"),
            HospitalBagTemplateItem("hbag_b_diaper_cream", HospitalBagKind.BABY, "डॉक्टर की सलाह से रैश क्रीम", "Barrier cream (if advised)", optional = true),
            HospitalBagTemplateItem("hbag_b_bag", HospitalBagKind.BABY, "इस्तेमाल हुए कपड़ों के लिए छोटा थैला", "Small bag for soiled baby clothes"),
            HospitalBagTemplateItem("hbag_b_seat", HospitalBagKind.BABY, "कार से घर जाना हो तो शिशु कार सीट", "Infant car seat (if travelling by car)", optional = true),
            HospitalBagTemplateItem("hbag_b_feeding", HospitalBagKind.BABY, "यदि फ़ॉर्मूला चुना हो तो साफ़ बोतलें", "Sterilised bottles (if formula feeding)", optional = true),
        ),
    ),
    HospitalBagSection(
        HospitalBagKind.PARTNER, "जन्म साथी के लिए", "For birth partner",
        listOf(
            HospitalBagTemplateItem("hbag_p_clothes", HospitalBagKind.PARTNER, "बदलने के 1–2 जोड़ी साफ़ कपड़े", "1–2 changes of comfortable clothes"),
            HospitalBagTemplateItem("hbag_p_shoes", HospitalBagKind.PARTNER, "आरामदायक जूते या चप्पल", "Comfortable shoes or slippers"),
            HospitalBagTemplateItem("hbag_p_shawl", HospitalBagKind.PARTNER, "हल्की जैकेट या शॉल (अस्पताल ठंडा हो सकता है)", "Light layer or shawl for cool rooms"),
            HospitalBagTemplateItem("hbag_p_snacks", HospitalBagKind.PARTNER, "खाना और पानी की बोतल", "Food, snacks, and water bottle"),
            HospitalBagTemplateItem("hbag_p_phone", HospitalBagKind.PARTNER, "फ़ोन, पावर बैंक और चार्जर", "Phone, power bank, and charger"),
            HospitalBagTemplateItem("hbag_p_toiletries", HospitalBagKind.PARTNER, "टूथब्रश और ज़रूरी सामान", "Toothbrush and basic toiletries"),
            HospitalBagTemplateItem("hbag_p_contacts", HospitalBagKind.PARTNER, "परिवार और वाहन चालक के फ़ोन नंबर", "Family and transport phone numbers"),
            HospitalBagTemplateItem("hbag_p_cash", HospitalBagKind.PARTNER, "पार्किंग, चाय व यात्रा के लिए छुट्टे पैसे", "Small cash for parking, tea, and travel"),
            HospitalBagTemplateItem("hbag_p_meds", HospitalBagKind.PARTNER, "साथी की अपनी नियमित दवाएँ", "Partner's own regular medicines", optional = true),
            HospitalBagTemplateItem("hbag_p_massage", HospitalBagKind.PARTNER, "कमर मालिश के लिए हल्का तेल या लोशन", "Gentle massage oil or lotion", optional = true),
            HospitalBagTemplateItem("hbag_p_camera", HospitalBagKind.PARTNER, "पहली तस्वीर के लिए कैमरा या खाली स्टोरेज", "Camera or free phone storage for first photos", optional = true),
            HospitalBagTemplateItem("hbag_p_watch", HospitalBagKind.PARTNER, "प्रसव दर्द का समय नोट करने में मदद", "Ready to help time contractions"),
        ),
    ),
    HospitalBagSection(
        HospitalBagKind.DOCS, "काग़ज़ात और ज़रूरी फ़ाइल", "Documents & essentials",
        listOf(
            HospitalBagTemplateItem("hbag_d_notes", HospitalBagKind.DOCS, "गर्भावस्था के सभी नोट्स और कार्ड", "All pregnancy notes and maternity records"),
            HospitalBagTemplateItem("hbag_d_scans", HospitalBagKind.DOCS, "अल्ट्रासाउंड और ख़ून जाँच की सभी रिपोर्टें", "Ultrasound and blood test reports"),
            HospitalBagTemplateItem("hbag_d_birthplan", HospitalBagKind.DOCS, "आपकी जन्म योजना (Bloom से साझा की गई)", "Your birth plan (printed or on phone)"),
            HospitalBagTemplateItem("hbag_d_id", HospitalBagKind.DOCS, "पहचान पत्र (माँ और साथी दोनों का)", "Photo ID for mother and birth partner"),
            HospitalBagTemplateItem("hbag_d_insurance", HospitalBagKind.DOCS, "स्वास्थ्य कार्ड / बीमा काग़ज़ात (यदि हों)", "Health card or insurance papers (if applicable)", optional = true),
            HospitalBagTemplateItem("hbag_d_blood", HospitalBagKind.DOCS, "रक्त समूह की रिपोर्ट और दाता का नंबर", "Blood group report and donor contact"),
            HospitalBagTemplateItem("hbag_d_money", HospitalBagKind.DOCS, "आपातकालीन नक़दी और बैंक कार्ड", "Emergency cash and bank card"),
            HospitalBagTemplateItem("hbag_d_hospital_reg", HospitalBagKind.DOCS, "अस्पताल पंजीकरण पर्ची", "Hospital registration slip"),
            HospitalBagTemplateItem("hbag_d_pen", HospitalBagKind.DOCS, "फ़ॉर्म भरने के लिए पेन", "Pen for hospital forms"),
        ),
    ),
)

fun hospitalBagTemplateByKey(key: String?): HospitalBagTemplateItem? {
    if (key == null) return null
    return hospitalBagTemplates.asSequence().flatMap { it.items.asSequence() }
        .firstOrNull { it.key == key }
}
