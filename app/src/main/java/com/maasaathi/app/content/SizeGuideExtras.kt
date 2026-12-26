package com.maasaathi.app.content

/**
 * 3-lens size comparison companion to [FruitSize] (weeks 4..42):
 * lets families switch between Fruit, Sweets & Treats, and Animals.
 *
 * Original Bloom content — DRAFT pending clinical & language review.
 * Comparisons are gentle approximations for delight and orientation only.
 */
enum class SizeLens(val key: String, val labelHi: String, val labelEn: String) {
    Fruit("fruit", "फल", "Fruit"),
    Sweet("sweet", "मिठाई", "Sweets"),
    Animal("animal", "नन्हा जीव", "Animals");

    companion object {
        fun fromKey(key: String): SizeLens =
            entries.firstOrNull { it.key == key } ?: Fruit
    }
}

data class SizeLensEntry(
    val week: Int,
    val sweetEn: String,
    val sweetHi: String,
    val animalEn: String,
    val animalHi: String,
)

val sizeLensEntries: List<SizeLensEntry> = listOf(
    SizeLensEntry(4, "sugar crystal", "चीनी का दाना", "tiny water droplet", "नन्हा जल-कण"),
    SizeLensEntry(5, "cake sprinkle", "मीठी सौंफ़ का दाना", "tiny tadpole", "नन्हा टैडपोल"),
    SizeLensEntry(6, "chocolate chip", "चॉकलेट चिप", "ladybird", "लेडीबर्ड"),
    SizeLensEntry(7, "jelly bean", "जेली बीन", "honeybee", "मधुमक्खी"),
    SizeLensEntry(8, "mint sweet", "पुदीने की गोली", "baby garden snail", "नन्हा घोंघा"),
    SizeLensEntry(9, "mini marshmallow", "छोटा मार्शमैलो", "bumblebee", "भौंरा"),
    SizeLensEntry(10, "chocolate truffle", "चॉकलेट ट्रफ़ल", "small butterfly", "छोटी तितली"),
    SizeLensEntry(11, "macaron", "मैकरॉन", "tree frog", "छोटा मेंढक"),
    SizeLensEntry(12, "gulab jamun", "गुलाब जामुन", "hummingbird", "हमिंगबर्ड"),
    SizeLensEntry(13, "cupcake", "कपकेक", "baby chick", "नन्हा चूज़ा"),
    SizeLensEntry(14, "warm scone", "गर्म स्कोन", "hamster", "हैम्स्टर"),
    SizeLensEntry(15, "glazed doughnut", "डोनट", "tiny hedgehog", "नन्हा हेजहॉग"),
    SizeLensEntry(16, "flaky croissant", "क्रोइसैंट", "chipmunk", "गिलहरी"),
    SizeLensEntry(17, "soft pretzel", "प्रेट्ज़ेल", "robin", "रॉबिन पक्षी"),
    SizeLensEntry(18, "cinnamon roll", "दालचीनी रोल", "sugar glider", "शुगर ग्लाइडर"),
    SizeLensEntry(19, "slice of pie", "पाई का टुकड़ा", "small duckling", "नन्हा बत्तख़"),
    SizeLensEntry(20, "ice-cream cone", "आइसक्रीम कोन", "tiny kitten", "नन्हा बिल्ली का बच्चा"),
    SizeLensEntry(21, "chocolate eclair", "एक्लेयर", "small squirrel", "गिलहरी"),
    SizeLensEntry(22, "waffle stack", "वॉफ़ल", "guinea pig", "गिनी पिग"),
    SizeLensEntry(23, "loaf of brioche", "मीठी ब्रेड", "baby rabbit", "नन्हा खरगोश"),
    SizeLensEntry(24, "fruit strudel", "फ्रूट स्ट्रूडेल", "red fox cub", "लोमड़ी का शावक"),
    SizeLensEntry(25, "layered tart", "फ्रूट टार्ट", "prairie dog", "प्रेयरी डॉग"),
    SizeLensEntry(26, "small sponge cake", "छोटा स्पंज केक", "baby otter", "नन्हा ऊदबिलाव"),
    SizeLensEntry(27, "sweet bread ring", "मीठी ब्रेड रिंग", "small puppy", "नन्हा पिल्ला"),
    SizeLensEntry(28, "celebration bundt cake", "बंड्ट केक", "baby owl", "नन्हा उल्लू"),
    SizeLensEntry(29, "berry cheesecake", "बेरी चीज़केक", "small koala joey", "नन्हा कोआला"),
    SizeLensEntry(30, "tray of brownies", "ब्राउनी ट्रे", "baby raccoon", "नन्हा रैकून"),
    SizeLensEntry(31, "tiered pastry", "पेस्ट्री केक", "small lamb", "नन्हा मेमना"),
    SizeLensEntry(32, "festive pudding", "उत्सव पुडिंग", "young bunny", "खरगोश"),
    SizeLensEntry(33, "two-layer cake", "दो-परत केक", "baby penguin", "नन्हा पेंगुइन"),
    SizeLensEntry(34, "honey cake", "शहद केक", "baby sloth", "नन्हा स्लॉथ"),
    SizeLensEntry(35, "celebration loaf", "बड़ा केक", "miniature dachshund", "छोटा पिल्ला"),
    SizeLensEntry(36, "festival sweet box", "मिठाई का बड़ा डिब्बा", "baby koala", "कोआला शावक"),
    SizeLensEntry(37, "birthday cake", "जन्मदिन का केक", "young red panda", "रेड पांडा"),
    SizeLensEntry(38, "two-tier cake", "दो-मंज़िला केक", "fluffy cat", "बड़ी बिल्ली"),
    SizeLensEntry(39, "wedding cake tier", "बड़ा उत्सव केक", "playful puppy", "पिल्ला"),
    SizeLensEntry(40, "grand celebration cake", "भव्य उत्सव केक", "small fox", "लोमड़ी"),
    SizeLensEntry(41, "grand celebration cake", "भव्य उत्सव केक", "small fox", "लोमड़ी"),
    SizeLensEntry(42, "grand celebration cake", "भव्य उत्सव केक", "small fox", "लोमड़ी"),
)

fun sizeLensForWeek(week: Int): SizeLensEntry? =
    if (week < 4) null else sizeLensEntries.first { it.week == week.coerceAtMost(42) }

fun sizeComparisonPhraseEn(size: FruitSize, lens: SizeLens): String {
    val extra = sizeLensForWeek(size.week)
    val item = when (lens) {
        SizeLens.Fruit -> size.fruitEn
        SizeLens.Sweet -> extra?.sweetEn ?: size.fruitEn
        SizeLens.Animal -> extra?.animalEn ?: size.fruitEn
    }
    return if (size.weighsLike && lens == SizeLens.Fruit) {
        "Weighs about as much as a $item"
    } else {
        "About the size of a $item"
    }
}

fun sizeComparisonPhraseHi(size: FruitSize, lens: SizeLens): String {
    val extra = sizeLensForWeek(size.week)
    val item = when (lens) {
        SizeLens.Fruit -> size.fruitHi
        SizeLens.Sweet -> extra?.sweetHi ?: size.fruitHi
        SizeLens.Animal -> extra?.animalHi ?: size.fruitHi
    }
    return if (size.weighsLike && lens == SizeLens.Fruit) {
        "वज़न लगभग $item जितना"
    } else {
        "आकार लगभग $item जितना"
    }
}
