package com.maasaathi.app.content

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Lane D — fruit-size comparisons + baby dimensions, exact parity tables
 * (Pregnancy-Feature-Logic-Map §3.3, proven in the reference code).
 *
 *  - Fruit mapping weeks 4..42 (39 entries). Weeks 0..3 have no fruit.
 *  - Phrasing: week < 18 "size of", week >= 18 "weighs like".
 *  - Length (cm) weeks 5..42 and weight (g) weeks 7..42 are the
 *    reference's hardcoded runtime tables. Week 7 length is **1.0 cm**
 *    (the code value; the reference's dead JSON said 1.2 cm — code wins,
 *    documented here as the map instructs).
 *  - Length label: weeks <= 19 "crown to rump", >= 20 "head to toe"
 *    (that switch explains the 15.3 -> 25.6 cm jump at week 20).
 *  - Conversions: cm->in /2.54; g->oz /28.3495; g->lb /453.592; g->kg /1000.
 *
 * These are population averages for delight and orientation, never a
 * measurement of an individual baby; UI copy must keep the "about".
 * Fruit names are factual size comparisons; Hindi names are original
 * translations written for Bloom. DRAFT — clinical/language review.
 */

/** How the fruit visual should be drawn (Canvas shape family). */
enum class FruitShape { Seed, Berry, Round, Oval, Long, Bunch, Melon, Leafy }

/** One week's fruit comparison + dimensions. Nulls where the table has none. */
data class FruitSize(
    val week: Int,
    val fruitEn: String,
    val fruitHi: String,
    val shape: FruitShape,
    /** ARGB colour for the drawn fruit (flat illustration palette). */
    val colorArgb: Long,
    val lengthCm: Double?,
    val weightG: Double?,
) {
    /** True when phrasing is "weighs like" (week >= 18), else "size of". */
    val weighsLike: Boolean get() = week >= 18

    /** True when length is head-to-toe (week >= 20), else crown-to-rump. */
    val headToToe: Boolean get() = week >= 20
}

private fun fs(
    week: Int, en: String, hi: String, shape: FruitShape, color: Long,
    lengthCm: Double?, weightG: Double?,
) = FruitSize(week, en, hi, shape, color, lengthCm, weightG)

/** Exact table, weeks 4..42. Length from week 5, weight from week 7. */
val fruitSizes: List<FruitSize> = listOf(
    fs(4, "poppy seed", "खसखस का दाना", FruitShape.Seed, 0xFF6E5A66, null, null),
    fs(5, "sesame seed", "तिल का दाना", FruitShape.Seed, 0xFFD9C7A7, 0.3, null),
    fs(6, "pomegranate seed", "अनार का दाना", FruitShape.Seed, 0xFFB03050, 0.5, null),
    // Week 7 length 1.0 cm = reference code value (dead JSON said 1.2).
    fs(7, "blueberry", "ब्लूबेरी", FruitShape.Berry, 0xFF4A4E8F, 1.0, 1.0),
    fs(8, "raspberry", "रास्पबेरी", FruitShape.Berry, 0xFFC21847, 1.6, 1.3),
    fs(9, "cherry", "चेरी", FruitShape.Berry, 0xFFA3262E, 2.3, 2.0),
    fs(10, "green olive", "हरा जैतून", FruitShape.Oval, 0xFF7C9070, 3.1, 4.0),
    fs(11, "fig", "अंजीर", FruitShape.Oval, 0xFF6B4A71, 4.1, 8.0),
    fs(12, "lime", "नींबू", FruitShape.Round, 0xFF9DBE5A, 5.4, 14.0),
    fs(13, "peach", "आड़ू", FruitShape.Round, 0xFFF2B880, 7.4, 24.0),
    fs(14, "nectarine", "नेक्टरीन", FruitShape.Round, 0xFFF29B6C, 8.7, 44.0),
    fs(15, "apple", "सेब", FruitShape.Round, 0xFFC0392B, 10.1, 70.0),
    fs(16, "avocado", "एवोकाडो", FruitShape.Oval, 0xFF5F7161, 11.6, 100.0),
    fs(17, "pear", "नाशपाती", FruitShape.Oval, 0xFFB9C46B, 13.0, 142.0),
    fs(18, "bell pepper", "शिमला मिर्च", FruitShape.Round, 0xFFD94F30, 14.2, 190.0),
    fs(19, "pomegranate", "अनार", FruitShape.Round, 0xFF9E2A3C, 15.3, 240.0),
    fs(20, "ear of corn", "भुट्टा", FruitShape.Long, 0xFFF2C94C, 25.6, 300.0),
    fs(21, "grapefruit", "चकोतरा", FruitShape.Round, 0xFFF2A65A, 26.7, 360.0),
    fs(22, "zucchini", "तोरई", FruitShape.Long, 0xFF6FA287, 27.8, 430.0),
    fs(23, "large mango", "बड़ा आम", FruitShape.Oval, 0xFFF2A03D, 28.8, 500.0),
    fs(24, "papaya", "पपीता", FruitShape.Oval, 0xFFF28C4B, 30.0, 600.0),
    fs(25, "pomelo", "बड़ा चकोतरा", FruitShape.Round, 0xFFD9C46B, 34.6, 670.0),
    fs(26, "eggplant", "बैंगन", FruitShape.Oval, 0xFF5B3A6E, 35.6, 760.0),
    fs(27, "cauliflower", "फूलगोभी", FruitShape.Leafy, 0xFFEFE6D8, 36.6, 880.0),
    fs(28, "kabocha squash", "कद्दू", FruitShape.Round, 0xFF3E6B48, 37.5, 1100.0),
    fs(29, "butternut squash", "बटरनट कद्दू", FruitShape.Long, 0xFFE8B06B, 38.6, 1150.0),
    fs(30, "bunch of bananas", "केलों का गुच्छा", FruitShape.Bunch, 0xFFF2D24B, 39.9, 1320.0),
    fs(31, "coconut", "नारियल", FruitShape.Round, 0xFF8A6A4F, 41.1, 1500.0),
    fs(32, "bunch of grapes", "अंगूरों का गुच्छा", FruitShape.Bunch, 0xFF7A5C9E, 42.4, 1700.0),
    fs(33, "pineapple", "अनानास", FruitShape.Oval, 0xFFF2C94C, 43.8, 2000.0),
    fs(34, "cantaloupe", "खरबूजा", FruitShape.Melon, 0xFFF2B880, 45.0, 2150.0),
    fs(35, "honeydew melon", "मीठा खरबूजा", FruitShape.Melon, 0xFFCFE0B8, 46.3, 2400.0),
    fs(36, "napa cabbage", "चीनी पत्तागोभी", FruitShape.Leafy, 0xFFB9D29B, 47.4, 2600.0),
    fs(37, "green coconut", "हरा नारियल", FruitShape.Round, 0xFF7FA65A, 48.5, 2900.0),
    fs(38, "large cabbage", "बड़ी पत्तागोभी", FruitShape.Leafy, 0xFF9DBE8A, 49.8, 3100.0),
    fs(39, "small pumpkin", "छोटा कद्दू", FruitShape.Round, 0xFFE07B39, 50.6, 3300.0),
    fs(40, "watermelon", "तरबूज़", FruitShape.Melon, 0xFF3E7C4F, 51.2, 3500.0),
    fs(41, "big watermelon", "बड़ा तरबूज़", FruitShape.Melon, 0xFF35704A, 51.7, 3597.0),
    fs(42, "big watermelon", "बड़ा तरबूज़", FruitShape.Melon, 0xFF2F6B44, 52.6, 3700.0),
)

/** Fruit/dimensions for [week] clamped to 4..42, or null for weeks < 4. */
fun fruitSizeForWeek(week: Int): FruitSize? =
    if (week < 4) null else fruitSizes.first { it.week == week.coerceAtMost(42) }

/** "About the size of a peach" / "Weighs about as much as a papaya". */
fun fruitPhraseEn(size: FruitSize): String =
    if (size.weighsLike) "Weighs about as much as a ${size.fruitEn}"
    else "About the size of a ${size.fruitEn}"

/** Hindi equivalent of [fruitPhraseEn]. */
fun fruitPhraseHi(size: FruitSize): String =
    if (size.weighsLike) "वज़न लगभग ${size.fruitHi} जितना"
    else "आकार लगभग ${size.fruitHi} जितना"

// ---- Unit conversions (reference divisors, §3.3) ----

fun cmToInches(cm: Double): Double = cm / 2.54
fun gramsToOunces(g: Double): Double = g / 28.3495
fun gramsToPounds(g: Double): Double = g / 453.592
fun gramsToKg(g: Double): Double = g / 1000.0

/** Length label in the chosen unit: "7.4 cm" or "2.9 in". */
fun lengthLabel(size: FruitSize, inches: Boolean): String? {
    val cm = size.lengthCm ?: return null
    return if (inches) String.format(Locale.US, "%.1f in", cmToInches(cm))
    else String.format(Locale.US, "%.1f cm", cm)
}

/**
 * Weight label: grams under 1 kg ("240 g"), else kg ("1.5 kg");
 * imperial shows lb+oz once at/above a pound ("3 lb 5 oz"), else oz.
 */
fun weightLabel(size: FruitSize, imperial: Boolean): String? {
    val g = size.weightG ?: return null
    if (!imperial) {
        return if (g < 1000) "${g.roundToInt()} g"
        else String.format(Locale.US, "%.1f kg", gramsToKg(g))
    }
    val totalOz = gramsToOunces(g)
    return if (totalOz < 16) String.format(Locale.US, "%.1f oz", totalOz)
    else {
        val lb = (totalOz / 16).toInt()
        val oz = (totalOz - lb * 16).roundToInt()
        if (oz == 16) "${lb + 1} lb 0 oz" else "$lb lb $oz oz"
    }
}

/** "crown to rump" / "head to toe" (EN) for the length label. */
fun lengthKindEn(size: FruitSize): String =
    if (size.headToToe) "head to toe" else "crown to rump"

/** Hindi length-kind label. */
fun lengthKindHi(size: FruitSize): String =
    if (size.headToToe) "सिर से पैर तक" else "सिर से कमर तक"
