package com.maasaathi.app.content

/**
 * Interactive Baby Studio content (weeks 4..40):
 *  - 3 tappable anatomy Points of Interest per week (111 entries, EN + HI)
 *    with normalized (x, y) pin coordinates over the placeholder stage.
 *  - Actual-size physical reference in centimetres (full length weeks 4..16;
 *    approximate foot length weeks 17..40 so the DPI-calibrated on-screen
 *    ruler always fits on a phone screen).
 *
 * Original Bloom draft content — clinical & language review required.
 */

data class AnatomyPoint(
    val id: String,
    val week: Int,
    val titleHi: String,
    val titleEn: String,
    val bodyHi: String,
    val bodyEn: String,
    /** Normalized pin position on the studio canvas (0f..1f). */
    val xFrac: Float,
    val yFrac: Float,
)

private fun poi(
    week: Int, idx: Int,
    titleEn: String, titleHi: String,
    bodyEn: String, bodyHi: String,
    x: Float, y: Float,
) = AnatomyPoint("poi_${week}_$idx", week, titleHi, titleEn, bodyHi, bodyEn, x, y)

val babyStudioPoints: List<AnatomyPoint> = listOf(
    poi(4, 1, "Implantation", "रोपण", "The tiny cluster of cells settles gently into the lining of the womb.", "कोशिकाओं का नन्हा समूह गर्भाशय की परत में धीरे से बसता है।", 0.50f, 0.44f),
    poi(4, 2, "Amniotic sac", "एम्नियोटिक थैली", "A warm protective cushion of fluid begins forming around the embryo.", "भ्रूण के चारों ओर सुरक्षा देने वाली तरल थैली बननी शुरू होती है।", 0.34f, 0.56f),
    poi(4, 3, "Early placenta", "प्रारंभिक प्लेसेंटा", "Outer cells start building the lifeline that will carry nourishment.", "बाहरी कोशिकाएँ पोषण पहुँचाने वाली प्लेसेंटा की नींव रखती हैं।", 0.66f, 0.58f),

    poi(5, 1, "Three layers", "तीन परतें", "Cells organise into three foundation layers for organs, bones, and skin.", "कोशिकाएँ अंगों, हड्डियों और त्वचा के लिए तीन परतों में बँटती हैं।", 0.48f, 0.36f),
    poi(5, 2, "Early heart tube", "प्रारंभिक हृदय नली", "A tiny heart tube takes shape at the centre and prepares to beat.", "बीच में एक नन्ही हृदय नली आकार लेती है और धड़कने की तैयारी करती है।", 0.52f, 0.52f),
    poi(5, 3, "Neural groove", "तंत्रिका रेखा", "The pathway that becomes the brain and spinal cord begins closing.", "मस्तिष्क और रीढ़ की हड्डी बनाने वाली नली बंद होने लगती है।", 0.36f, 0.60f),

    poi(6, 1, "First heartbeat", "पहली धड़कन", "The tiny heart begins a steady, rapid rhythm.", "नन्हा दिल तेज़ और नियमित लय में धड़कने लगता है।", 0.52f, 0.48f),
    poi(6, 2, "Facial buds", "चेहरे की कलियाँ", "Small spots appear where eyes, ears, and nose will take form.", "आँखों, कानों और नाक की जगह छोटे निशान उभरते हैं।", 0.46f, 0.30f),
    poi(6, 3, "Limb paddles", "हाथ-पैर के अंकुर", "Tiny buds on the sides mark the start of arms and legs.", "किनारों पर नन्हे अंकुर बाहों और पैरों की शुरुआत दिखाते हैं।", 0.66f, 0.58f),

    poi(7, 1, "Rapid brain growth", "मस्तिष्क का तेज़ विकास", "The head grows quickly as brain hemispheres expand.", "मस्तिष्क के दोनों भाग बढ़ने के साथ सिर तेज़ी से विकसित होता है।", 0.48f, 0.28f),
    poi(7, 2, "Hand plates", "हाथों के आकार", "Arm buds lengthen and flatten at the tips like little paddles.", "बाहों के सिरे चपटे होकर छोटे हाथों जैसा आकार लेते हैं।", 0.64f, 0.50f),
    poi(7, 3, "Umbilical cord", "गर्भनाल", "The cord carries oxygen and nutrients between placenta and baby.", "गर्भनाल प्लेसेंटा और शिशु के बीच ऑक्सीजन और पोषण ले जाती है।", 0.38f, 0.64f),

    poi(8, 1, "Webbed fingers", "जुड़ी हुई उँगलियाँ", "Tiny ridges appear along the hands where fingers will separate.", "हाथों पर नन्ही धारियाँ बनती हैं जहाँ से उँगलियाँ अलग होंगी।", 0.64f, 0.48f),
    poi(8, 2, "Eyelids & lips", "पलकें और होंठ", "Upper lip, nose tip, and delicate eyelids begin taking shape.", "ऊपरी होंठ, नाक की नोक और कोमल पलकें आकार लेने लगती हैं।", 0.46f, 0.30f),
    poi(8, 3, "First wiggles", "पहली हल्की हलचल", "Gentle spontaneous twitches start, though far too tiny to feel yet.", "हल्की हलचल शुरू हो जाती है, हालांकि अभी महसूस नहीं होती।", 0.44f, 0.62f),

    poi(9, 1, "Four heart chambers", "दिल के चार कक्ष", "Heart valves develop as all four chambers become distinct.", "दिल के चारों कक्ष स्पष्ट होते हैं और वाल्व बनने लगते हैं।", 0.50f, 0.48f),
    poi(9, 2, "Tiny ears", "नन्हे कान", "Outer ear shapes form on the sides of the head.", "सिर के दोनों ओर बाहरी कानों का आकार बनने लगता है।", 0.38f, 0.32f),
    poi(9, 3, "Soft joints", "कोमल जोड़", "Elbows, wrists, and knees begin to bend gently.", "कोहनियाँ, कलाइयाँ और घुटने धीरे-धीरे मुड़ने लगते हैं।", 0.62f, 0.64f),

    poi(10, 1, "Distinct digits", "अलग होती उँगलियाँ", "Webbing fades as individual fingers and toes separate cleanly.", "उँगलियों के बीच की झिल्ली हटती है और वे अलग दिखती हैं।", 0.65f, 0.52f),
    poi(10, 2, "Tooth buds", "दाँतों की कलियाँ", "Tiny buds form beneath the gums for future baby teeth.", "मसूड़ों के नीचे भविष्य के दूध के दाँतों की कलियाँ बनती हैं।", 0.46f, 0.32f),
    poi(10, 3, "Working kidneys", "गुर्दों की शुरुआत", "Kidneys settle into position and begin producing small amounts of urine.", "गुर्दे अपनी जगह आते हैं और हल्का काम शुरू करते हैं।", 0.42f, 0.60f),

    poi(11, 1, "Straightening posture", "सीधा होता शरीर", "The curved back begins to lengthen and uncurl slightly.", "मुड़ी हुई पीठ धीरे-धीरे सीधी और लंबी होने लगती है।", 0.44f, 0.52f),
    poi(11, 2, "Fingernail beds", "नाखूनों की नींव", "Delicate nail beds start forming at the tips of tiny fingers.", "नन्ही उँगलियों के सिरों पर नाखूनों की नींव पड़ती है।", 0.66f, 0.48f),
    poi(11, 3, "Swallowing practice", "निगलने का अभ्यास", "Baby begins taking tiny sips of amniotic fluid.", "शिशु एम्नियोटिक तरल की नन्ही घूँट लेना शुरू करता है।", 0.48f, 0.34f),

    poi(12, 1, "Active reflexes", "सक्रिय प्रतिक्रियाएँ", "Fingers can curl and toes flex in response to gentle touch.", "उँगलियाँ मुड़ने लगती हैं और हल्के स्पर्श पर प्रतिक्रिया होती है।", 0.64f, 0.50f),
    poi(12, 2, "Digestive practice", "पाचन का अभ्यास", "Gentle wave-like motions begin inside the developing intestines.", "विकसित होती आंतों में हल्की गति शुरू होती है।", 0.46f, 0.58f),
    poi(12, 3, "Clear profile", "स्पष्ट चेहरा", "Chin, nose bridge, and forehead show a recognisable human profile.", "ठोड़ी, नाक और माथे का सुंदर आकार उभर आता है।", 0.48f, 0.28f),

    poi(13, 1, "Unique fingerprints", "अनोखी उँगलियों के निशान", "Delicate ridges form on the fingertips — unique to your baby.", "उँगलियों के सिरों पर अनोखे निशान बनने लगते हैं।", 0.66f, 0.48f),
    poi(13, 2, "Vocal cords", "स्वर तंतु", "Tiny vocal cords take shape inside the throat.", "गले में नन्हे स्वर तंतु आकार लेने लगते हैं।", 0.48f, 0.38f),
    poi(13, 3, "Balanced proportions", "संतुलित अनुपात", "The body begins catching up with the size of the head.", "शरीर अब सिर के अनुपात में तेज़ी से बढ़ने लगता है।", 0.44f, 0.64f),

    poi(14, 1, "Facial expressions", "चेहरे के भाव", "Tiny muscles let baby squint, frown, and move the mouth.", "छोटी मांसपेशियाँ भौंहें सिकोड़ने और मुँह हिलाने में मदद करती हैं।", 0.48f, 0.28f),
    poi(14, 2, "Fine lanugo", "कोमल रोएँ", "A downy coat of fine hair starts protecting delicate skin.", "कोमल त्वचा की रक्षा के लिए महीन रोएँ उगने लगते हैं।", 0.36f, 0.54f),
    poi(14, 3, "Neck lengthening", "लंबी होती गर्दन", "The chin lifts slightly away from the chest as the neck grows.", "गर्दन बढ़ने से ठोड़ी छाती से थोड़ी ऊपर उठती है।", 0.50f, 0.38f),

    poi(15, 1, "Light awareness", "रोशनी का अहसास", "Even with fused eyelids, baby can sense bright light through the belly.", "बंद पलकों के बावजूद शिशु तेज़ रोशनी का हल्का अहसास कर सकता है।", 0.48f, 0.28f),
    poi(15, 2, "Hardening bones", "मज़बूत होती हड्डियाँ", "Soft cartilage steadily transforms into firmer bone.", "कोमल उपास्थि धीरे-धीरे मज़बूत हड्डी में बदलने लगती है।", 0.42f, 0.56f),
    poi(15, 3, "Taste buds", "स्वाद कलिकाएँ", "Taste buds appear on the tongue, sampling subtle flavours in fluid.", "जीभ पर स्वाद कलिकाएँ बनती हैं।", 0.54f, 0.34f),

    poi(16, 1, "Tiny ear bones", "कान की नन्ही हड्डियाँ", "Small inner-ear bones firm up, preparing baby to hear your voice.", "कान के अंदर की नन्ही हड्डियाँ मज़बूत होती हैं।", 0.38f, 0.30f),
    poi(16, 2, "Stronger heart", "मज़बूत दिल", "The heart pumps litres of blood steadily every day.", "दिल रोज़ नियमित रूप से रक्त पंप करता है।", 0.50f, 0.48f),
    poi(16, 3, "Stretching legs", "फैलते पैर", "Legs grow longer than the arms and kick with growing coordination.", "पैर अब बाहों से लंबे होते हैं और अधिक तालमेल से हिलते हैं।", 0.54f, 0.72f),

    poi(17, 1, "Early warmth fat", "गर्माहट की परत", "Subtle fat stores begin forming under the skin for future warmth.", "त्वचा के नीचे गर्माहट के लिए हल्की वसा परत बननी शुरू होती है।", 0.36f, 0.52f),
    poi(17, 2, "Stronger cord", "मज़बूत गर्भनाल", "The umbilical cord grows thicker and more resilient.", "गर्भनाल और अधिक मोटी व मज़बूत हो जाती है।", 0.40f, 0.64f),
    poi(17, 3, "Sucking practice", "चूसने का अभ्यास", "Baby practices sucking and swallowing movements.", "शिशु चूसने और निगलने का अभ्यास करता है।", 0.50f, 0.32f),

    poi(18, 1, "Hearing begins", "सुनने की शुरुआत", "Your heartbeat, digestion, and voice reach baby's ears.", "आपकी धड़कन और आवाज़ शिशु के कानों तक पहुँचने लगती है।", 0.38f, 0.30f),
    poi(18, 2, "Nerve myelin", "तंत्रिका सुरक्षा", "A protective sheath begins wrapping around nerve fibres.", "तंत्रिकाओं के चारों ओर सुरक्षात्मक परत बनने लगती है।", 0.48f, 0.46f),
    poi(18, 3, "Rolling & kicks", "करवट और किक", "Turns, stretches, and kicks grow noticeable — often felt as flutters.", "करवटें और हल्की किक अब तितली जैसी फड़फड़ाहट में महसूस हो सकती हैं।", 0.62f, 0.68f),

    poi(19, 1, "Protective vernix", "वर्निक्स परत", "A creamy protective coating shields baby's skin in the fluid.", "क्रीम जैसी सुरक्षात्मक परत शिशु की त्वचा की रक्षा करती है।", 0.36f, 0.52f),
    poi(19, 2, "Sensory zones", "संवेदी केंद्र", "Brain areas for touch, sound, taste, smell, and sight specialise.", "मस्तिष्क में स्पर्श, ध्वनि, स्वाद और दृष्टि के केंद्र विकसित होते हैं।", 0.48f, 0.26f),
    poi(19, 3, "Tiny hiccups", "नन्ही हिचकियाँ", "Practice breathing motions can trigger gentle rhythmic hiccups.", "साँस लेने के अभ्यास के दौरान हल्की हिचकियाँ हो सकती हैं।", 0.52f, 0.50f),

    poi(20, 1, "Sleep-wake rhythms", "नींद-जागने की लय", "Baby alternates between quiet rest periods and active play.", "शिशु शांत आराम और सक्रिय हलचल के बीच लय बनाने लगता है।", 0.48f, 0.28f),
    poi(20, 2, "Midpoint growth", "मध्य पड़ाव", "More energy now goes into steady weight gain and length.", "अब अधिक ऊर्जा नियमित वज़न और लंबाई बढ़ाने में लगती है।", 0.50f, 0.54f),
    poi(20, 3, "Tiny fingernails", "नन्हे नाखून", "Fingernails and toenails grow closer to the tips of the digits.", "हाथों और पैरों के नाखून सिरों तक पहुँचने लगते हैं।", 0.66f, 0.50f),

    poi(21, 1, "Coordinated kicks", "सधे हुए किक", "Arms and legs move with greater strength and rhythm.", "हाथ-पैर अधिक ताकत और तालमेल के साथ हिलते हैं।", 0.62f, 0.70f),
    poi(21, 2, "Eyebrows & lashes", "भौंहें और पलकें", "Fine eyebrows and delicate eyelashes become visible.", "महीन भौंहें और कोमल पलकें स्पष्ट होने लगती हैं।", 0.48f, 0.28f),
    poi(21, 3, "Bone marrow", "अस्थि मज्जा", "Bone marrow begins helping produce blood cells.", "अस्थि मज्जा रक्त कोशिकाएँ बनाने में मदद शुरू करती है।", 0.42f, 0.58f),

    poi(22, 1, "Sense of touch", "स्पर्श का अनुभव", "Baby touches face, hands, and cord to explore the world inside.", "शिशु अपना चेहरा, हाथ और गर्भनाल छूकर दुनिया को महसूस करता है।", 0.62f, 0.42f),
    poi(22, 2, "Growing lungs", "बढ़ते फेफड़े", "Tiny air branches multiply inside the lungs.", "फेफड़ों के भीतर नन्ही वायु नलियाँ बढ़ती जाती हैं।", 0.50f, 0.48f),
    poi(22, 3, "Recognising voices", "आवाज़ों की पहचान", "Familiar voices and gentle music become soothing cues.", "परिचित आवाज़ें और मधुर संगीत शिशु को शांत करते हैं।", 0.38f, 0.30f),

    poi(23, 1, "Inner-ear balance", "संतुलन की समझ", "Inner-ear structures help baby sense upside-down and gentle swaying.", "भीतरी कान शिशु को आपकी चाल और झूलने का अहसास कराते हैं।", 0.38f, 0.30f),
    poi(23, 2, "Lung surfactant starts", "सर्फैक्टेंट की शुरुआत", "Lungs begin preparing the substance that helps air sacs stay open.", "फेफड़े उस तत्व की तैयारी शुरू करते हैं जो साँस लेने में मदद करता है।", 0.50f, 0.48f),
    poi(23, 3, "Grip reflex", "पकड़ने की क्षमता", "Tiny hands can curl firmly around the cord or fingers.", "नन्हे हाथ अब मज़बूती से मुट्ठी बंद कर सकते हैं।", 0.65f, 0.52f),

    poi(24, 1, "Defined face", "सँवरता चेहरा", "Nose, lips, and cheeks look closer to a newborn's gentle features.", "नाक, होंठ और गाल नवजात जैसे कोमल दिखने लगते हैं।", 0.48f, 0.28f),
    poi(24, 2, "Airway branches", "वायु शाखाएँ", "Lung airways continue branching and preparing for first breaths.", "फेफड़ों की शाखाएँ पहली साँस की तैयारी करती रहती हैं।", 0.50f, 0.48f),
    poi(24, 3, "Steady fat buildup", "वसा का जमाव", "Skin gradually becomes less translucent as soft layers fill in.", "कोमल परतें बढ़ने से त्वचा धीरे-धीरे भरी हुई दिखने लगती है।", 0.38f, 0.58f),

    poi(25, 1, "Responding to sound", "आवाज़ पर प्रतिक्रिया", "Baby may turn or kick in response to your familiar voice.", "आपकी परिचित आवाज़ सुनकर शिशु हिल या किक मार सकता है।", 0.38f, 0.30f),
    poi(25, 2, "Capillaries form", "सूक्ष्म रक्त नलियाँ", "Tiny blood vessels fill the skin, giving a warm rosy tint.", "त्वचा में सूक्ष्म रक्त नलियाँ बढ़ने से गुलाबी रंगत आती है।", 0.44f, 0.54f),
    poi(25, 3, "Stronger spine", "मज़बूत रीढ़", "Vertebrae and ligaments align to support baby's growing body.", "रीढ़ के जोड़ और स्नायु शरीर को सहारा देने के लिए मज़बूत होते हैं।", 0.36f, 0.52f),

    poi(26, 1, "Opening eyes", "खुलती आँखें", "Eyelids begin separating so baby can open and close the eyes.", "पलकें अलग होने लगती हैं जिससे शिशु आँखें खोल-बंद कर सकता है।", 0.48f, 0.28f),
    poi(26, 2, "Practice breaths", "साँस का अभ्यास", "Chest muscles practice gentle inhaling and exhaling motions.", "छाती की मांसपेशियाँ साँस लेने-छोड़ने का अभ्यास करती हैं।", 0.52f, 0.48f),
    poi(26, 3, "Immune support", "प्रतिरक्षा की नींव", "Antibodies begin crossing from you to help protect baby after birth.", "जन्म के बाद सुरक्षा के लिए एंटीबॉडी शिशु तक पहुँचनी शुरू होती हैं।", 0.42f, 0.60f),

    poi(27, 1, "Brain folds", "मस्तिष्क की सिलवटें", "Brain tissue forms grooves and folds as connections multiply.", "तंत्रिका जुड़ाव बढ़ने के साथ मस्तिष्क में सिलवटें बनने लगती हैं।", 0.48f, 0.26f),
    poi(27, 2, "Dream sleep", "सपनों की नींद", "Rapid-eye-movement sleep cycles appear alongside quiet rest.", "शांत आराम के साथ गहरी नींद के चक्र शुरू हो जाते हैं।", 0.54f, 0.30f),
    poi(27, 3, "Lively stretches", "ऊर्जावान अंगड़ाई", "You may notice distinct patterns of lively movement each day.", "आप हर दिन हलचल का अपना एक अलग पैटर्न पहचान सकती हैं।", 0.62f, 0.68f),

    poi(28, 1, "Blinking eyelids", "झपकती पलकें", "Baby blinks and may squint gently if bright light shines on the belly.", "शिशु पलकें झपकाता है और तेज़ रोशनी पर हल्की प्रतिक्रिया दे सकता है।", 0.48f, 0.28f),
    poi(28, 2, "Chubbier cheeks", "भरे-भरे गाल", "Soft fat deposits smooth out wrinkled skin.", "कोमल वसा जमा होने से त्वचा चिकनी और भरी होने लगती है।", 0.52f, 0.34f),
    poi(28, 3, "Third trimester", "तीसरी तिमाही", "Baby enters the final stretch of steady weight and lung maturation.", "शिशु अब वज़न और फेफड़ों की परिपक्वता के अंतिम चरण में है।", 0.46f, 0.56f),

    poi(29, 1, "Temperature control", "तापमान नियंत्रण", "Brain and fat stores work together to prepare for warmth after birth.", "मस्तिष्क और वसा परत जन्म के बाद गर्माहट बनाए रखने की तैयारी करते हैं।", 0.48f, 0.28f),
    poi(29, 2, "Stronger bones", "कैल्शियम से मज़बूत हड्डियाँ", "Skeleton absorbs steady calcium from your diet to harden further.", "हड्डियाँ और मज़बूत होने के लिए आपके पोषण से कैल्शियम लेती हैं।", 0.42f, 0.56f),
    poi(29, 3, "Snugger space", "सिमटती जगह", "Kicks feel more like rolls, nudges, and stretches as baby grows.", "जगह कम होने से हलचल अब लुढ़कने और धक्के जैसी लग सकती है।", 0.60f, 0.66f),

    poi(30, 1, "Busy brain", "सक्रिय मस्तिष्क", "Billions of neural pathways wire up sight, sound, and movement.", "अरबों तंत्रिका जुड़ाव दृष्टि, ध्वनि और गति को जोड़ते हैं।", 0.48f, 0.26f),
    poi(30, 2, "Shedding lanugo", "झड़ते महीन रोएँ", "Fine body hair starts thinning as soft fat takes over warmth.", "महीन रोएँ धीरे-धीरे कम होने लगते हैं क्योंकि वसा गर्माहट देती है।", 0.36f, 0.52f),
    poi(30, 3, "Strong grip", "मज़बूत पकड़", "Hands open, close, and grasp with real newborn strength.", "नन्हे हाथ नवजात जैसी पकड़ के साथ खुलते और बंद होते हैं।", 0.64f, 0.50f),

    poi(31, 1, "Five senses active", "पाँचों इंद्रियाँ सक्रिय", "Baby senses light, voices, touch, and subtle tastes simultaneously.", "शिशु रोशनी, आवाज़, स्पर्श और स्वाद सबको महसूस कर सकता है।", 0.48f, 0.28f),
    poi(31, 2, "Steady weight gain", "नियमित वज़न बढ़ना", "Rapid growth adds gentle rounds to arms and legs.", "तेज़ विकास से बाहें और पैर गोल-मटोल होने लगते हैं।", 0.60f, 0.62f),
    poi(31, 3, "Turning head", "सिर घुमाना", "Baby can turn the head easily from side to side.", "शिशु आसानी से अपना सिर दाएँ-बाएँ घुमा सकता है।", 0.52f, 0.34f),

    poi(32, 1, "Soft toenails", "कोमल नाखून", "Fingernails and toenails reach the tips of fingers and toes.", "हाथों और पैरों के नाखून पूरी लंबाई तक पहुँच जाते हैं।", 0.62f, 0.74f),
    poi(32, 2, "Head-down practice", "नीचे की ओर रुख़", "Many babies begin settling head-down over the coming weeks.", "आने वाले हफ़्तों में कई शिशु सिर नीचे की स्थिति लेने लगते हैं।", 0.48f, 0.64f),
    poi(32, 3, "Digestive readiness", "पाचन की तैयारी", "Stomach and intestines are almost ready for milk feeds.", "पेट और आंतें दूध के पाचन के लिए लगभग तैयार हो जाती हैं।", 0.46f, 0.54f),

    poi(33, 1, "Pliable skull", "लचीली खोपड़ी", "Skull bones stay gently separated so birth is smoother.", "खोपड़ी की हड्डियाँ लचीली रहती हैं ताकि जन्म आसान हो।", 0.48f, 0.26f),
    poi(33, 2, "Coordinated sucking", "सुंदर तालमेल", "Sucking and swallowing coordinate cleanly for feeding.", "चूसने और निगलने का तालमेल स्तनपान के लिए तैयार होता है।", 0.52f, 0.34f),
    poi(33, 3, "Immune transfer", "सुरक्षा कवच", "More maternal antibodies cross the placenta each day.", "हर दिन माँ से अधिक सुरक्षात्मक एंटीबॉडी शिशु तक पहुँचते हैं।", 0.40f, 0.60f),

    poi(34, 1, "Thicker vernix", "गाढ़ी सुरक्षा परत", "Protective vernix thickens to keep skin soft for arrival.", "जन्म के लिए त्वचा को कोमल रखने हेतु सुरक्षा परत गाढ़ी होती है।", 0.38f, 0.52f),
    poi(34, 2, "Maturing lungs", "परिपक्व होते फेफड़े", "Air sacs and surfactant strengthen steadily.", "फेफड़ों की वायु थैलियाँ लगातार मज़बूत होती हैं।", 0.50f, 0.48f),
    poi(34, 3, "Clear sleep cycles", "स्पष्ट नींद चक्र", "Quiet rest and active stretching follow familiar daily times.", "शांत नींद और सक्रिय हलचल के समय पहचाने जाने लगते हैं।", 0.48f, 0.30f),

    poi(35, 1, "Kidneys & liver", "गुर्दे और यकृत", "Kidneys are fully formed and the liver processes gentle waste.", "गुर्दे पूरी तरह बन चुके हैं और यकृत सक्रिय हो जाता है।", 0.44f, 0.56f),
    poi(35, 2, "Rounded limbs", "गोल-मटोल हाथ-पैर", "Dimples appear at wrists, elbows, and knees.", "कलाइयों, कोहनियों और घुटनों पर कोमल मोड़ उभरते हैं।", 0.62f, 0.64f),
    poi(35, 3, "Cosy curled pose", "सिमटी हुई मुद्रा", "Baby tucks chin and knees close in a snug newborn curl.", "शिशु ठोड़ी और घुटने समेटकर आरामदायक मुद्रा में रहता है।", 0.50f, 0.46f),

    poi(36, 1, "Cheek muscles", "गालों की मांसपेशियाँ", "Sucking muscles strengthen, giving plump, adorable cheeks.", "चूसने की मांसपेशियाँ मज़बूत होकर गालों को भरा हुआ बनाती हैं।", 0.50f, 0.32f),
    poi(36, 2, "Warmth layer", "गर्माहट की परत", "Protective fat now makes up a meaningful share of body weight.", "सुरक्षात्मक वसा अब शरीर के वज़न का बड़ा हिस्सा बनाती है।", 0.38f, 0.54f),
    poi(36, 3, "Settling lower", "नीचे खिसकना", "Baby may begin dipping gently into the pelvis.", "शिशु धीरे-धीरे श्रोणि में नीचे की ओर आने लग सकता है।", 0.48f, 0.72f),

    poi(37, 1, "Early term", "प्रारंभिक पूर्ण अवधि", "Major organs are mature and ready for life outside.", "प्रमुख अंग परिपक्व होकर बाहरी दुनिया के लिए तैयार होते हैं।", 0.50f, 0.48f),
    poi(37, 2, "Rooting reflex", "दूध खोजने की प्रवृत्ति", "Baby practices turning the head toward gentle cheek touch.", "गाल के स्पर्श की ओर सिर घुमाने की स्वाभाविक प्रवृत्ति तैयार होती है।", 0.48f, 0.30f),
    poi(37, 3, "Firm grasp", "पक्की पकड़", "Tiny fingers hold tightly — ready to wrap around yours.", "नन्हीं उँगलियाँ आपकी उँगली थामने के लिए तैयार हैं।", 0.64f, 0.52f),

    poi(38, 1, "Clear skin", "साफ़ कोमल त्वचा", "Most fine lanugo has shed, leaving soft newborn skin.", "ज़्यादातर महीन रोएँ झड़ जाते हैं और कोमल त्वचा निखर आती है।", 0.38f, 0.52f),
    poi(38, 2, "Lung readiness", "फेफड़ों की पूर्ण तैयारी", "Surfactant levels peak to help baby take a strong first cry.", "पहली साँस और रोने के लिए फेफड़े पूरी तरह तैयार रहते हैं।", 0.50f, 0.48f),
    poi(38, 3, "Steady movements", "स्थिर हलचल", "You should still feel regular rolls and nudges right up to birth.", "जन्म तक नियमित हलचल महसूस होती रहनी चाहिए।", 0.60f, 0.68f),

    poi(39, 1, "Full term", "पूर्ण अवधि", "Brain, lungs, and skin continue fine-tuning for arrival.", "आगमन के लिए मस्तिष्क, फेफड़े और त्वचा पूरी तरह सँवरते हैं।", 0.48f, 0.28f),
    poi(39, 2, "Focused vision", "नज़दीकी दृष्टि", "Eyes are tuned to focus clearly at the exact distance of your face during feeds.", "आँखें गोद में आपके चेहरे की दूरी पर साफ़ देखने के लिए तैयार होती हैं।", 0.52f, 0.32f),
    poi(39, 3, "Ready to meet you", "मिलने की तैयारी", "Baby rests calmly while building final energy stores.", "शिशु अंतिम ऊर्जा सहेजते हुए शांत आराम करता है।", 0.48f, 0.58f),

    poi(40, 1, "Soft skull plates", "कोमल खोपड़ी", "Gentle soft spots (fontanelles) stay flexible for delivery and brain growth.", "सिर की कोमल जगहें प्रसव और मस्तिष्क विकास में मदद करती हैं।", 0.48f, 0.26f),
    poi(40, 2, "Newborn reflexes", "नवजात प्रवृत्तियाँ", "Over 70 gentle reflexes support breathing, feeding, and bonding.", "कई स्वाभाविक प्रवृत्तियाँ साँस लेने, दूध पीने और जुड़ाव में मदद करती हैं।", 0.52f, 0.50f),
    poi(40, 3, "Any day now", "किसी भी दिन", "Due dates are estimates — stay in touch with your midwife or doctor.", "संभावित तारीख़ केवल अनुमान है — दाई या डॉक्टर के संपर्क में रहें।", 0.48f, 0.70f),
)

fun anatomyPointsForWeek(week: Int): List<AnatomyPoint> =
    babyStudioPoints.filter { it.week == week.coerceIn(4, 40) }

/**
 * Actual-size reference for the DPI-calibrated on-screen ruler:
 *  - Weeks 4..16: full body length in cm (fits directly on a phone screen).
 *  - Weeks 17..40: approximate baby foot length in cm (1.8..8.0 cm),
 *    so the actual-size view stays physically true-to-scale on every phone.
 */
data class ActualSizeSpec(
    val week: Int,
    val lengthCm: Double,
    val isFootScale: Boolean,
    val labelHi: String,
    val labelEn: String,
)

fun actualSizeForWeek(week: Int): ActualSizeSpec {
    val w = week.coerceIn(4, 40)
    if (w <= 16) {
        val cm = fruitSizeForWeek(w)?.lengthCm ?: 0.2
        return ActualSizeSpec(
            week = w,
            lengthCm = cm.coerceAtLeast(0.2),
            isFootScale = false,
            labelHi = "शिशु की पूरी लंबाई (लगभग)",
            labelEn = "Baby's full length (approximate)",
        )
    }
    // Standard clinical approximate fetal foot length (cm), weeks 17..40.
    val footCmByWeek = mapOf(
        17 to 2.4, 18 to 2.7, 19 to 3.0, 20 to 3.3, 21 to 3.6, 22 to 3.9,
        23 to 4.2, 24 to 4.5, 25 to 4.7, 26 to 5.0, 27 to 5.2, 28 to 5.5,
        29 to 5.7, 30 to 5.9, 31 to 6.1, 32 to 6.3, 33 to 6.5, 34 to 6.8,
        35 to 7.0, 36 to 7.2, 37 to 7.4, 38 to 7.6, 39 to 7.8, 40 to 8.0,
    )
    return ActualSizeSpec(
        week = w,
        lengthCm = footCmByWeek[w] ?: 5.0,
        isFootScale = true,
        labelHi = "शिशु के नन्हे पैर की वास्तविक लंबाई (लगभग)",
        labelEn = "Baby's tiny foot at actual size (approximate)",
    )
}
