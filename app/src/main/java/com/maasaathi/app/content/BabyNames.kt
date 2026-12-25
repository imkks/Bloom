package com.maasaathi.app.content

/**
 * Bloom — offline baby-name browser. English-first; Hindi optional.
 *
 * A small starter list written for this app: names are common given names,
 * meanings are short original glosses and can vary by tradition and region.
 * Families should confirm meaning and spelling in their own language and
 * custom before choosing. No name here implies a preferred sex for the baby.
 */
enum class NameGroup { Girl, Boy, Unisex }

data class BabyName(
    val name: String,
    val nameHi: String,
    val group: NameGroup,
    val meaningHi: String,
    val meaningEn: String,
    val originHi: String,
    val originEn: String,
)

val babyNames: List<BabyName> = listOf(
    // Girls
    BabyName("Aanya", "आन्या", NameGroup.Girl, "कृपा, अनुग्रह", "Grace", "संस्कृत", "Sanskrit"),
    BabyName("Aarohi", "आरोही", NameGroup.Girl, "ऊपर उठती धुन", "A rising musical note", "संस्कृत", "Sanskrit"),
    BabyName("Aditi", "अदिति", NameGroup.Girl, "असीम, स्वतंत्र", "Boundless, free", "संस्कृत", "Sanskrit"),
    BabyName("Anaya", "अनया", NameGroup.Girl, "बिना समकक्ष", "Without equal", "संस्कृत", "Sanskrit"),
    BabyName("Avni", "अवनि", NameGroup.Girl, "धरती", "The earth", "संस्कृत", "Sanskrit"),
    BabyName("Diya", "दिया", NameGroup.Girl, "दीपक, प्रकाश", "Lamp, light", "हिंदी", "Hindi"),
    BabyName("Ira", "इरा", NameGroup.Girl, "धरती, वाणी", "Earth, speech", "संस्कृत", "Sanskrit"),
    BabyName("Ishita", "इशिता", NameGroup.Girl, "इच्छित, श्रेष्ठ", "Desired, superior", "संस्कृत", "Sanskrit"),
    BabyName("Kavya", "काव्या", NameGroup.Girl, "कविता", "Poetry", "संस्कृत", "Sanskrit"),
    BabyName("Kiara", "कियारा", NameGroup.Girl, "उज्ज्वल, प्रसिद्ध", "Bright, famous", "इतालवी / आयरिश", "Italian / Irish"),
    BabyName("Meera", "मीरा", NameGroup.Girl, "भक्ति में लीन संत-कवयित्री", "Saint-poet devoted in love", "भारतीय", "Indian"),
    BabyName("Myra", "मायरा", NameGroup.Girl, "प्रिय, अद्भुत", "Beloved, wonderful", "ग्रीक / लैटिन", "Greek / Latin"),
    BabyName("Navya", "नव्या", NameGroup.Girl, "नई, नवीन", "New, fresh", "संस्कृत", "Sanskrit"),
    BabyName("Pari", "परी", NameGroup.Girl, "परी, सुंदर", "Fairy, beautiful", "फ़ारसी", "Persian"),
    BabyName("Prisha", "प्रिशा", NameGroup.Girl, "प्रिय, ईश्वर का उपहार", "Beloved, God's gift", "संस्कृत", "Sanskrit"),
    BabyName("Saanvi", "सान्वी", NameGroup.Girl, "देवी लक्ष्मी का नाम", "A name of goddess Lakshmi", "संस्कृत", "Sanskrit"),
    BabyName("Sara", "सारा", NameGroup.Girl, "राजकुमारी", "Princess", "हिब्रू", "Hebrew"),
    BabyName("Shanaya", "शनाया", NameGroup.Girl, "पहली किरण", "First ray of light", "संस्कृत", "Sanskrit"),
    BabyName("Tara", "तारा", NameGroup.Girl, "तारा, मार्गदर्शक", "Star, guide", "संस्कृत", "Sanskrit"),
    BabyName("Vanya", "वान्या", NameGroup.Girl, "वन की, कृपामयी", "Of the forest, gracious", "संस्कृत / रूसी", "Sanskrit / Russian"),
    BabyName("Zara", "ज़ारा", NameGroup.Girl, "फूल, चमक", "Flower, radiance", "अरबी", "Arabic"),
    BabyName("Aisha", "आयशा", NameGroup.Girl, "जीवन से भरपूर", "Full of life", "अरबी", "Arabic"),
    BabyName("Fatima", "फ़ातिमा", NameGroup.Girl, "पवित्र, संयमी", "Pure, abstinent", "अरबी", "Arabic"),
    BabyName("Maryam", "मरियम", NameGroup.Girl, "प्रिय, पवित्र", "Beloved, pure", "अरबी / हिब्रू", "Arabic / Hebrew"),
    // Boys
    BabyName("Aarav", "आरव", NameGroup.Boy, "शांत ध्वनि", "Peaceful sound", "संस्कृत", "Sanskrit"),
    BabyName("Advait", "अद्वैत", NameGroup.Boy, "अद्वितीय, एक", "Unique, one without a second", "संस्कृत", "Sanskrit"),
    BabyName("Agastya", "अगस्त्य", NameGroup.Boy, "प्राचीन ऋषि का नाम", "Name of an ancient sage", "संस्कृत", "Sanskrit"),
    BabyName("Arjun", "अर्जुन", NameGroup.Boy, "उज्ज्वल, श्वेत", "Bright, shining", "संस्कृत", "Sanskrit"),
    BabyName("Atharv", "अथर्व", NameGroup.Boy, "ज्ञान, वेद का नाम", "Knowledge, a Veda", "संस्कृत", "Sanskrit"),
    BabyName("Dev", "देव", NameGroup.Boy, "दिव्य, देवता", "Divine", "संस्कृत", "Sanskrit"),
    BabyName("Dhruv", "ध्रुव", NameGroup.Boy, "अटल, ध्रुव तारा", "Steadfast, the pole star", "संस्कृत", "Sanskrit"),
    BabyName("Ishaan", "ईशान", NameGroup.Boy, "सूर्य, ईश्वर", "Sun, the divine", "संस्कृत", "Sanskrit"),
    BabyName("Kabir", "कबीर", NameGroup.Boy, "महान, संत-कवि", "Great; the saint-poet", "अरबी", "Arabic"),
    BabyName("Krishna", "कृष्ण", NameGroup.Boy, "श्याम, आकर्षक", "Dark, all-attractive", "संस्कृत", "Sanskrit"),
    BabyName("Laksh", "लक्ष", NameGroup.Boy, "लक्ष्य", "Aim, goal", "संस्कृत", "Sanskrit"),
    BabyName("Mohammed", "मोहम्मद", NameGroup.Boy, "प्रशंसनीय", "Praiseworthy", "अरबी", "Arabic"),
    BabyName("Noah", "नोआ", NameGroup.Boy, "विश्राम, शांति", "Rest, comfort", "हिब्रू", "Hebrew"),
    BabyName("Om", "ॐ", NameGroup.Boy, "पवित्र ध्वनि", "The sacred sound", "संस्कृत", "Sanskrit"),
    BabyName("Reyansh", "रेयांश", NameGroup.Boy, "प्रकाश की किरण", "Ray of light", "संस्कृत", "Sanskrit"),
    BabyName("Rudra", "रुद्र", NameGroup.Boy, "शिव का एक नाम", "A name of Shiva", "संस्कृत", "Sanskrit"),
    BabyName("Shaurya", "शौर्य", NameGroup.Boy, "वीरता", "Bravery", "संस्कृत", "Sanskrit"),
    BabyName("Veer", "वीर", NameGroup.Boy, "बहादुर", "Brave", "संस्कृत", "Sanskrit"),
    BabyName("Vihaan", "विहान", NameGroup.Boy, "भोर, नया आरंभ", "Dawn, new beginning", "संस्कृत", "Sanskrit"),
    BabyName("Vivaan", "विवान", NameGroup.Boy, "जीवन से भरपूर, सूर्य", "Full of life, the sun", "संस्कृत", "Sanskrit"),
    BabyName("Yusuf", "यूसुफ़", NameGroup.Boy, "ईश्वर बढ़ाए", "God shall increase", "अरबी / हिब्रू", "Arabic / Hebrew"),
    BabyName("Zain", "ज़ैन", NameGroup.Boy, "सुंदरता, शोभा", "Beauty, grace", "अरबी", "Arabic"),
    BabyName("Aditya", "आदित्य", NameGroup.Boy, "सूर्य", "The sun", "संस्कृत", "Sanskrit"),
    BabyName("Ethan", "ईथन", NameGroup.Boy, "मज़बूत, दृढ़", "Strong, firm", "हिब्रू", "Hebrew"),
    // Unisex
    BabyName("Akira", "अकीरा", NameGroup.Unisex, "उज्ज्वल, स्पष्ट", "Bright, clear", "जापानी", "Japanese"),
    BabyName("Alex", "एलेक्स", NameGroup.Unisex, "रक्षक", "Defender", "ग्रीक", "Greek"),
    BabyName("Amara", "अमारा", NameGroup.Unisex, "अमर, शाश्वत", "Eternal", "संस्कृत / लैटिन", "Sanskrit / Latin"),
    BabyName("Angel", "एंजेल", NameGroup.Unisex, "दूत, फ़रिश्ता", "Messenger, angel", "ग्रीक", "Greek"),
    BabyName("Ari", "अरी", NameGroup.Unisex, "सिंह, गरुड़", "Lion, eagle", "हिब्रू", "Hebrew"),
    BabyName("Jai", "जय", NameGroup.Unisex, "विजय", "Victory", "संस्कृत", "Sanskrit"),
    BabyName("Kiran", "किरण", NameGroup.Unisex, "प्रकाश की किरण", "Ray of light", "संस्कृत", "Sanskrit"),
    BabyName("Noor", "नूर", NameGroup.Unisex, "प्रकाश", "Light", "अरबी", "Arabic"),
    BabyName("Robin", "रॉबिन", NameGroup.Unisex, "उज्ज्वल कीर्ति, पक्षी", "Bright fame; a bird", "अंग्रेज़ी", "English"),
    BabyName("Sam", "सैम", NameGroup.Unisex, "सुना गया, नाम", "Heard, name", "हिब्रू", "Hebrew"),
    BabyName("Sky", "स्काय", NameGroup.Unisex, "आकाश", "The sky", "अंग्रेज़ी", "English"),
    BabyName("Tejas", "तेजस", NameGroup.Unisex, "तेज, चमक", "Radiance, brilliance", "संस्कृत", "Sanskrit"),
)
