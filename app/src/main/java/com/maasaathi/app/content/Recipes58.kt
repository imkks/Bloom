package com.maasaathi.app.content

/**
 * Lane D — recipe corpus expanded 18 -> 58 (parity count, map §4.6) plus
 * the 17-day x 5-slot rotation schedule as data.
 *
 * The original 18 live in MealPlans.kt ([recipes]); the 40 new original
 * recipes below (8 breakfast, 8 lunch, 8 dinner, 16 snacks) bring the
 * corpus to 58: [allRecipes58]. Every recipe carries prep/cook minutes
 * ([recipeTiming]), servings, ingredients, steps and diet/low-cost tags
 * ([extraRecipeMeta] merged into metaFor). Hindi titles, ingredients and
 * steps are written for every recipe.
 *
 * Rotation: 17 day-menus x 5 slots (Breakfast, Snack, Lunch, Snack,
 * Dinner) = 85 slots, every one of the 58 recipes used at least once.
 * Day index = epochDay % 17, independent of gestational age (reference
 * behaviour). Slot kinds always match the recipe's meal kind.
 *
 * DRAFT — clinical and language review required before release.
 * General information only, not a diet prescription. Food-safety basics
 * throughout: wash produce, cook eggs/meat/fish fully, serve hot, avoid
 * alcohol; sprouts are lightly boiled, never raw.
 */

/** Prep/cook split for one recipe (total = [Recipe.minutes]). */
data class RecipeTiming(val prepMinutes: Int, val cookMinutes: Int)

/** One new recipe with its timing and planner metadata. */
data class Recipe58Entry(
    val recipe: Recipe,
    val timing: RecipeTiming,
    val meta: RecipeMeta,
)

private val allTri = setOf(1, 2, 3)
private val laterTri = setOf(2, 3)

private fun entry(
    id: String, meal: MealKind, titleHi: String, titleEn: String,
    prep: Int, cook: Int, serves: Int,
    ingredientsHi: List<String>, ingredientsEn: List<String>,
    stepsHi: String, stepsEn: String, noteHi: String, noteEn: String,
    diet: DietKind, lowCost: Boolean, trimesters: Set<Int> = allTri,
): Recipe58Entry = Recipe58Entry(
    recipe = Recipe(
        id = id, meal = meal, titleHi = titleHi, titleEn = titleEn,
        minutes = prep + cook, serves = serves,
        ingredientsHi = ingredientsHi, ingredientsEn = ingredientsEn,
        stepsHi = stepsHi, stepsEn = stepsEn, noteHi = noteHi, noteEn = noteEn,
    ),
    timing = RecipeTiming(prep, cook),
    meta = RecipeMeta(diet, lowCost, trimesters),
)

val extraRecipeEntries: List<Recipe58Entry> = listOf(
    // ---- Breakfast (+8) ----
    entry("poha_veg", MealKind.Breakfast, "सब्ज़ी पोहा", "Vegetable poha", 10, 10, 2,
        listOf("2 कप पोहा", "1 प्याज़, 1 गाजर, मटर", "मूँगफली मुट्ठी भर", "हल्दी, नींबू, तेल"),
        listOf("2 cups flattened rice (poha)", "1 onion, 1 carrot, peas", "A handful of peanuts", "Turmeric, lemon, oil"),
        "पोहा धोकर छान लें। तेल में मूँगफली और सब्ज़ियाँ भूनें, हल्दी-नमक और पोहा मिलाकर 3 मिनट ढककर पकाएँ। नींबू निचोड़कर खाएँ।",
        "Rinse and drain the poha. Fry peanuts and vegetables in oil, add turmeric, salt and poha; cover and cook 3 minutes. Squeeze lemon over and eat.",
        "हल्का और जल्दी बनने वाला नाश्ता; मूँगफली से प्रोटीन भी मिलता है।",
        "A light, quick breakfast; peanuts add protein.", DietKind.Veg, true),
    entry("idli_sambar", MealKind.Breakfast, "इडली और सांभर", "Idli with sambar", 10, 20, 3,
        listOf("ताज़ा इडली घोल", "आधा कप अरहर दाल", "सब्ज़ियाँ — गाजर, लौकी", "इमली और सांभर मसाला"),
        listOf("Fresh idli batter", "Half a cup of toor dal", "Vegetables — carrot, bottle gourd", "Tamarind and sambar spices"),
        "इडली भाप में पूरी तरह पकाएँ। दाल और सब्ज़ियाँ नरम उबालकर इमली-मसाला मिलाएँ और उबालें। गर्म परोसें।",
        "Steam the idlis until fully cooked. Boil dal and vegetables soft, add tamarind and spices, simmer. Serve hot.",
        "भाप में बना हल्का भोजन; घोल ताज़ा हो और इडली पूरी पकी हो।",
        "Light steamed food; use fresh batter and cook idlis fully.", DietKind.Veg, true),
    entry("besan_cheela", MealKind.Breakfast, "बेसन का चीला", "Gram-flour pancake", 10, 15, 2,
        listOf("1 कप बेसन", "प्याज़, टमाटर, हरी धनिया", "अजवाइन और नमक", "1 छोटा चम्मच तेल"),
        listOf("1 cup gram flour", "Onion, tomato, coriander", "Carom seeds and salt", "1 tsp oil"),
        "बेसन का घोल बनाकर सब्ज़ियाँ मिलाएँ। तवे पर तेल लगाकर दोनों ओर से पूरी तरह पकाएँ।",
        "Make a batter, mix in the vegetables. Cook on a lightly oiled pan on both sides until fully done.",
        "प्रोटीन और रेशा दोनों; चटनी के साथ अच्छा लगता है।",
        "Protein and fibre together; good with chutney.", DietKind.Veg, true),
    entry("egg_bhurji_roti", MealKind.Breakfast, "अंडा भुर्जी और रोटी", "Scrambled eggs with flatbread", 5, 10, 1,
        listOf("2 अंडे", "प्याज़, टमाटर, हरी मिर्च (चाहें तो)", "1 छोटा चम्मच तेल", "रोटी"),
        listOf("2 eggs", "Onion, tomato, green chilli (optional)", "1 tsp oil", "Flatbread"),
        "प्याज़-टमाटर भूनें, फेंटे अंडे डालकर पूरी तरह पकाएँ — कच्चा हिस्सा न रहे। रोटी के साथ खाएँ।",
        "Fry onion and tomato, add beaten eggs and cook fully — no runny part. Eat with flatbread.",
        "अंडा हमेशा पूरी तरह पकाकर खाएँ।",
        "Always eat eggs fully cooked.", DietKind.Egg, true),
    entry("banana_oat_pancake", MealKind.Breakfast, "केला-ओट पैनकेक", "Banana oat pancakes", 5, 10, 1,
        listOf("आधा कप ओट्स", "1 पका केला", "1 अंडा या 3 बड़े चम्मच दूध", "चुटकी भर दालचीनी"),
        listOf("Half a cup of oats", "1 ripe banana", "1 egg or 3 tbsp milk", "A pinch of cinnamon"),
        "सब पीसकर घोल बनाएँ। तवे पर छोटे पैनकेक दोनों ओर से पूरी तरह पकाएँ।",
        "Blend everything into a batter. Cook small pancakes on both sides until fully set.",
        "बिना चीनी के मीठा; केला ऊर्जा देता है।",
        "Sweet without sugar; banana gives energy.", DietKind.Egg, false),
    entry("millet_upma", MealKind.Breakfast, "बाजरा उपमा", "Millet upma", 10, 20, 2,
        listOf("1 कप बाजरा रवा या टूटा बाजरा", "गाजर, मटर, प्याज़", "राई, करी पत्ता, तेल", "नमक और नींबू"),
        listOf("1 cup millet rava or cracked millet", "Carrot, peas, onion", "Mustard seeds, curry leaves, oil", "Salt and lemon"),
        "तेल में राई-करी पत्ता और सब्ज़ियाँ भूनें। बाजरा और 2.5 कप पानी डालकर नरम पकाएँ, नींबू मिलाएँ।",
        "Fry mustard, curry leaves and vegetables in oil. Add millet and 2.5 cups water; cook soft and add lemon.",
        "रेशा और लोहा; देर तक पेट भरा रहता है।",
        "Fibre and iron; keeps you full for longer.", DietKind.Veg, true),
    entry("curd_rice_bowl", MealKind.Breakfast, "दही-चावल कटोरा", "Curd rice bowl", 5, 15, 1,
        listOf("1 कप पका चावल", "आधा कप ताज़ा दही", "खीरा, गाजर कद्दूकस", "राई-करी पत्ता तड़का"),
        listOf("1 cup cooked rice", "Half a cup of fresh curd", "Grated cucumber and carrot", "Mustard and curry-leaf tempering"),
        "ठंडे चावल में दही और सब्ज़ियाँ मिलाएँ, ऊपर से तड़का डालें। तुरंत खाएँ, देर तक बाहर न रखें।",
        "Mix curd and vegetables into cooled rice, add tempering. Eat at once; do not leave it out.",
        "गर्मी और सीने की जलन में ठंडक देता है; दही ताज़ा हो।",
        "Cooling in heat and heartburn; use fresh curd.", DietKind.Veg, true),
    entry("sorghum_peanut_porridge", MealKind.Breakfast, "ज्वार-मूँगफली दलिया", "Sorghum and peanut porridge", 5, 20, 2,
        listOf("आधा कप ज्वार आटा", "2 बड़े चम्मच मूँगफली पाउडर", "2 कप पानी या दूध", "चुटकी नमक या गुड़"),
        listOf("Half a cup of sorghum flour", "2 tbsp peanut powder", "2 cups water or milk", "A pinch of salt or jaggery"),
        "आटा ठंडे पानी में घोलकर उबलते पानी में मिलाएँ। चलाते हुए गाढ़ा पकाएँ, मूँगफली पाउडर मिलाएँ।",
        "Mix flour in cold water, stir into boiling water. Cook thick, stirring; add peanut powder.",
        "ऊर्जा और प्रोटीन का सस्ता मेल।",
        "An inexpensive mix of energy and protein.", DietKind.Veg, true),
    // ---- Lunch (+8) ----
    entry("black_eyed_peas", MealKind.Lunch, "लोबिया तरी और चावल", "Black-eyed peas with rice", 10, 30, 3,
        listOf("1.5 कप उबला लोबिया", "प्याज़, टमाटर, अदरक", "मसाले और तेल", "चावल"),
        listOf("1.5 cups boiled black-eyed peas", "Onion, tomato, ginger", "Spices and oil", "Rice"),
        "मसाला भूनकर लोबिया और पानी डालें, 15 मिनट उबालें। चावल और सलाद के साथ खाएँ।",
        "Fry the spice base, add peas and water, simmer 15 minutes. Eat with rice and salad.",
        "प्रोटीन और रेशा; साथ में नींबू लें।",
        "Protein and fibre; add lemon alongside.", DietKind.Veg, true, laterTri),
    entry("palak_dal", MealKind.Lunch, "पालक दाल और रोटी", "Spinach dal with flatbread", 10, 25, 3,
        listOf("1 कप मूँग या मसूर दाल", "2 कप कटा पालक", "लहसुन, हल्दी, तेल", "रोटियाँ"),
        listOf("1 cup moong or red lentils", "2 cups chopped spinach", "Garlic, turmeric, oil", "Flatbreads"),
        "दाल नरम पकाएँ, पालक डालकर 5 मिनट और पकाएँ। लहसुन का तड़का लगाकर रोटी के साथ खाएँ।",
        "Cook dal soft, add spinach for 5 more minutes. Temper with garlic; eat with flatbread.",
        "लोहा और फ़ोलेट एक साथ; नींबू निचोड़ें।",
        "Iron and folate together; squeeze lemon over.", DietKind.Veg, true),
    entry("egg_curry_rice", MealKind.Lunch, "अंडा तरी और चावल", "Egg curry with rice", 10, 25, 2,
        listOf("4 उबले अंडे", "प्याज़, टमाटर, अदरक", "मसाले और तेल", "चावल"),
        listOf("4 boiled eggs", "Onion, tomato, ginger", "Spices and oil", "Rice"),
        "अंडे पूरी तरह उबालकर छीलें। मसाला भूनकर पानी डालें, अंडे डालकर 10 मिनट उबालें। चावल के साथ खाएँ।",
        "Hard-boil and peel the eggs. Fry the spice base, add water and eggs, simmer 10 minutes. Eat with rice.",
        "अंडा पूरी तरह पका हो — अंदर कच्चापन न रहे।",
        "Eggs must be fully cooked — no soft centre.", DietKind.Egg, true, laterTri),
    entry("veg_biryani", MealKind.Lunch, "सब्ज़ी बिरयानी और रायता", "Vegetable biryani with raita", 15, 30, 3,
        listOf("1.5 कप चावल", "मिली-जुली सब्ज़ियाँ और मटर", "दही, पुदीना, मसाले", "रायते के लिए दही-खीरा"),
        listOf("1.5 cups rice", "Mixed vegetables and peas", "Curd, mint, spices", "Curd and cucumber for raita"),
        "सब्ज़ियाँ मसाले में भूनें, चावल और पानी डालकर दम पर पकाएँ। रायते के साथ गर्म खाएँ।",
        "Fry vegetables in spices, add rice and water, cook covered on low heat. Eat hot with raita.",
        "एक बर्तन का पूरा भोजन; तेल कम रखें।",
        "A complete one-pot meal; keep the oil modest.", DietKind.Veg, true, laterTri),
    entry("chicken_rice_bowl", MealKind.Lunch, "चिकन-चावल कटोरा", "Chicken and rice bowl", 10, 30, 2,
        listOf("250 ग्राम चिकन", "1 कप चावल", "गाजर, मटर, प्याज़", "अदरक और मसाले"),
        listOf("250 g chicken", "1 cup rice", "Carrot, peas, onion", "Ginger and spices"),
        "चिकन मसाले में पूरी तरह पकाएँ — अंदर गुलाबी हिस्सा न रहे। पके चावल और सब्ज़ियों के साथ मिलाकर खाएँ।",
        "Cook chicken fully in spices — no pink inside. Mix with cooked rice and vegetables.",
        "मांस हमेशा पूरी तरह पकाकर गर्म खाएँ।",
        "Always eat meat fully cooked and hot.", DietKind.NonVeg, false, laterTri),
    entry("sprout_khichdi", MealKind.Lunch, "अंकुरित खिचड़ी", "Sprouted khichdi", 10, 25, 3,
        listOf("1 कप चावल", "1 कप अंकुरित मूँग", "गाजर, लौकी", "हल्दी, घी या तेल"),
        listOf("1 cup rice", "1 cup sprouted moong", "Carrot, bottle gourd", "Turmeric, ghee or oil"),
        "सब धोकर नरम पकाएँ — अंकुरित मूँग भी पूरी तरह पक जाए। दही के साथ गर्म खाएँ।",
        "Wash and cook everything soft — sprouts must cook through too. Eat hot with curd.",
        "अंकुरित दाल कच्ची न खाएँ; पकाकर ही खाएँ।",
        "Never eat sprouts raw in pregnancy; cook them.", DietKind.Veg, true),
    entry("lauki_chana", MealKind.Lunch, "लौकी-चना सब्ज़ी", "Bottle gourd with chickpeas", 10, 25, 3,
        listOf("1 लौकी, कटी हुई", "1 कप उबले चने", "टमाटर, अदरक, मसाले", "रोटियाँ"),
        listOf("1 bottle gourd, chopped", "1 cup boiled chickpeas", "Tomato, ginger, spices", "Flatbreads"),
        "मसाला भूनकर लौकी और चने डालें, नरम होने तक पकाएँ। रोटी के साथ खाएँ।",
        "Fry the spice base, add gourd and chickpeas, cook until tender. Eat with flatbread.",
        "पानी और रेशा अधिक; कब्ज़ में मददगार।",
        "High in fluid and fibre; helps constipation.", DietKind.Veg, true),
    entry("millet_roti_sabzi", MealKind.Lunch, "बाजरा रोटी और सब्ज़ी", "Millet flatbread with vegetables", 15, 20, 2,
        listOf("1.5 कप बाजरा आटा", "मौसमी सब्ज़ी 2 कप", "प्याज़, टमाटर, मसाले", "थोड़ा घी या तेल"),
        listOf("1.5 cups millet flour", "2 cups seasonal vegetables", "Onion, tomato, spices", "A little ghee or oil"),
        "गर्म पानी से आटा गूँधकर रोटियाँ सेंकें। सब्ज़ी मसाले में पकाकर साथ खाएँ।",
        "Knead flour with warm water and roll flatbreads. Cook vegetables in spices and eat together.",
        "बाजरे में लोहा और रेशा अच्छा होता है।",
        "Millet is a good source of iron and fibre.", DietKind.Veg, true),
    // ---- Dinner (+8) ----
    entry("cabbage_peas_roti", MealKind.Dinner, "पत्तागोभी-मटर और रोटी", "Cabbage and peas with flatbread", 10, 15, 2,
        listOf("3 कप कटी पत्तागोभी", "आधा कप मटर", "अदरक, हल्दी, तेल", "रोटियाँ"),
        listOf("3 cups chopped cabbage", "Half a cup of peas", "Ginger, turmeric, oil", "Flatbreads"),
        "तेल में अदरक और सब्ज़ियाँ भूनें, ढककर नरम पकाएँ। रोटी और दाल के साथ खाएँ।",
        "Fry ginger and vegetables in oil, cover and cook tender. Eat with flatbread and dal.",
        "सस्ती सब्ज़ी, रेशा भरपूर।",
        "An inexpensive vegetable, full of fibre.", DietKind.Veg, true),
    entry("egg_drop_soup", MealKind.Dinner, "अंडा-सब्ज़ी सूप", "Egg and vegetable soup", 5, 15, 2,
        listOf("2 अंडे", "गाजर, मटर, पालक", "अदरक और काली मिर्च", "3 कप पानी"),
        listOf("2 eggs", "Carrot, peas, spinach", "Ginger and black pepper", "3 cups water"),
        "सब्ज़ियाँ उबालें। फेंटे अंडे धीरे-धीरे डालकर चलाएँ और पूरी तरह पकाएँ। गर्म पिएँ।",
        "Boil the vegetables. Drizzle in beaten eggs, stirring, and cook fully. Drink hot.",
        "अंडा पूरी तरह पक जाए, तभी परोसें।",
        "Serve only once the egg is fully cooked.", DietKind.Egg, true),
    entry("pumpkin_dal", MealKind.Dinner, "कद्दू दाल और चावल", "Pumpkin dal with rice", 10, 25, 3,
        listOf("1 कप मसूर दाल", "2 कप कटा कद्दू", "लहसुन, हल्दी, तेल", "चावल"),
        listOf("1 cup red lentils", "2 cups chopped pumpkin", "Garlic, turmeric, oil", "Rice"),
        "दाल और कद्दू साथ नरम पकाएँ, लहसुन का तड़का लगाएँ। चावल के साथ खाएँ।",
        "Cook dal and pumpkin soft together, temper with garlic. Eat with rice.",
        "कद्दू से विटामिन ए मिलता है; हल्का भोजन।",
        "Pumpkin brings vitamin A; a light meal.", DietKind.Veg, true),
    entry("chicken_soup", MealKind.Dinner, "चिकन सूप", "Chicken soup", 10, 35, 2,
        listOf("200 ग्राम चिकन", "गाजर, प्याज़, अदरक", "काली मिर्च और नमक", "4 कप पानी"),
        listOf("200 g chicken", "Carrot, onion, ginger", "Black pepper and salt", "4 cups water"),
        "सब कुछ साथ उबालें जब तक चिकन पूरी तरह पक जाए। चिकन के टुकड़े निकालकर रेशे करें, सूप में वापस डालकर गर्म पिएँ।",
        "Boil everything until the chicken is fully cooked. Shred the chicken, return it to the soup and drink hot.",
        "थकान या सर्दी में आरामदायक; चिकन पूरी तरह पका हो।",
        "Comforting when tired or unwell; cook chicken fully.", DietKind.NonVeg, false, laterTri),
    entry("paneer_bhurji", MealKind.Dinner, "पनीर भुर्जी और रोटी", "Paneer scramble with flatbread", 5, 15, 2,
        listOf("150 ग्राम पनीर, मसला हुआ", "प्याज़, टमाटर, शिमला मिर्च", "हल्दी और मसाले", "रोटियाँ"),
        listOf("150 g paneer, crumbled", "Onion, tomato, capsicum", "Turmeric and spices", "Flatbreads"),
        "सब्ज़ियाँ भूनें, पनीर और मसाले डालकर 5 मिनट पकाएँ। रोटी के साथ खाएँ।",
        "Fry the vegetables, add paneer and spices, cook 5 minutes. Eat with flatbread.",
        "कैल्शियम और प्रोटीन; पनीर ताज़ा हो।",
        "Calcium and protein; use fresh paneer.", DietKind.Veg, false),
    entry("sweet_potato_curry", MealKind.Dinner, "शकरकंद तरी", "Sweet potato curry", 10, 25, 2,
        listOf("2 शकरकंद, कटे हुए", "प्याज़, टमाटर", "अदरक और मसाले", "रोटी या चावल"),
        listOf("2 sweet potatoes, chopped", "Onion, tomato", "Ginger and spices", "Flatbread or rice"),
        "मसाला भूनकर शकरकंद और पानी डालें, नरम होने तक पकाएँ। रोटी के साथ खाएँ।",
        "Fry the spice base, add sweet potato and water, cook until tender. Eat with flatbread.",
        "ऊर्जा और विटामिन ए का अच्छा स्रोत।",
        "A good source of energy and vitamin A.", DietKind.Veg, true),
    entry("fish_soup", MealKind.Dinner, "मछली सूप", "Fish soup", 10, 25, 2,
        listOf("200 ग्राम ताज़ी मछली", "टमाटर, प्याज़, अदरक", "हल्दी, काली मिर्च", "3 कप पानी"),
        listOf("200 g fresh fish", "Tomato, onion, ginger", "Turmeric, black pepper", "3 cups water"),
        "टमाटर-प्याज़ उबालकर मछली डालें और पूरी तरह पकाएँ — अंदर कच्चापन न रहे। गर्म पिएँ।",
        "Boil tomato and onion, add fish and cook fully — no raw centre. Drink hot.",
        "केवल ताज़ी, अच्छी तरह पकी मछली; संदेह हो तो न खाएँ।",
        "Only fresh, thoroughly cooked fish; if in doubt, skip it.", DietKind.NonVeg, false, laterTri),
    entry("millet_khichdi", MealKind.Dinner, "बाजरा खिचड़ी", "Millet khichdi", 10, 30, 3,
        listOf("1 कप बाजरा", "आधा कप मूँग दाल", "मिली-जुली सब्ज़ियाँ", "हल्दी, घी या तेल"),
        listOf("1 cup millet", "Half a cup of moong dal", "Mixed vegetables", "Turmeric, ghee or oil"),
        "बाजरा भिगोकर सबके साथ नरम पकाएँ। दही या छाछ के साथ गर्म खाएँ।",
        "Soak the millet, cook everything soft together. Eat hot with curd or buttermilk.",
        "रेशा और लोहा; रात के लिए भरपूर।",
        "Fibre and iron; filling for the evening.", DietKind.Veg, true),
    // ---- Snacks (16) ----
    entry("roasted_chana", MealKind.Snack, "भुना चना", "Roasted chickpeas", 2, 10, 1,
        listOf("1 कप उबले चने", "चुटकी नमक और चाट मसाला", "आधा नींबू"),
        listOf("1 cup boiled chickpeas", "A pinch of salt and chaat spice", "Half a lemon"),
        "चने तवे पर सूखा भूनें, मसाला और नींबू मिलाकर खाएँ।",
        "Dry-roast the chickpeas in a pan, toss with spice and lemon.",
        "प्रोटीन वाला कुरकुरा नाश्ता।",
        "A crunchy, protein-rich snack.", DietKind.Veg, true),
    entry("fruit_chaat", MealKind.Snack, "फल चाट", "Fruit chaat", 10, 0, 1,
        listOf("मौसमी फल — सेब, केला, पपीता", "आधा नींबू", "चुटकी काला नमक (चाहें तो)"),
        listOf("Seasonal fruit — apple, banana, papaya", "Half a lemon", "A pinch of black salt (optional)"),
        "फल धोकर काटें, नींबू मिलाकर तुरंत खाएँ।",
        "Wash and chop the fruit, add lemon and eat at once.",
        "फल हमेशा धोकर और ताज़ा काटकर खाएँ।",
        "Always wash fruit and eat it freshly cut.", DietKind.Veg, true),
    entry("buttermilk", MealKind.Snack, "छाछ", "Buttermilk", 5, 0, 1,
        listOf("आधा कप ताज़ा दही", "1 कप ठंडा पानी", "भुना जीरा और नमक", "पुदीना"),
        listOf("Half a cup of fresh curd", "1 cup cold water", "Roasted cumin and salt", "Mint"),
        "दही और पानी फेंटें, जीरा-नमक और पुदीना मिलाकर पिएँ।",
        "Whisk curd and water, add cumin, salt and mint, and drink.",
        "गर्मी में ठंडक और पानी की पूर्ति।",
        "Cooling and hydrating in hot weather.", DietKind.Veg, true),
    entry("boiled_egg_snack", MealKind.Snack, "उबला अंडा", "Boiled egg", 2, 12, 1,
        listOf("1-2 अंडे", "चुटकी नमक और काली मिर्च"),
        listOf("1-2 eggs", "A pinch of salt and black pepper"),
        "अंडे 10-12 मिनट उबालें ताकि ज़र्दी भी पूरी तरह पक जाए। छीलकर नमक-मिर्च के साथ खाएँ।",
        "Boil eggs 10-12 minutes so the yolk is fully set. Peel and eat with salt and pepper.",
        "आधा पका अंडा न खाएँ।",
        "Never eat a half-cooked egg.", DietKind.Egg, true),
    entry("peanut_chaat", MealKind.Snack, "मूँगफली चाट", "Peanut chaat", 5, 10, 1,
        listOf("आधा कप उबली मूँगफली", "प्याज़, टमाटर, खीरा", "नींबू और नमक"),
        listOf("Half a cup of boiled peanuts", "Onion, tomato, cucumber", "Lemon and salt"),
        "उबली मूँगफली में कटी सब्ज़ियाँ, नींबू और नमक मिलाकर खाएँ।",
        "Mix chopped vegetables, lemon and salt into boiled peanuts.",
        "प्रोटीन और अच्छे वसा; मात्रा संयम से।",
        "Protein and healthy fats; keep portions moderate.", DietKind.Veg, true),
    entry("banana_milk", MealKind.Snack, "केला-दूध", "Banana milk", 5, 0, 1,
        listOf("1 केला", "1 कप दूध", "चुटकी इलायची"),
        listOf("1 banana", "1 cup milk", "A pinch of cardamom"),
        "केला और दूध पीसकर इलायची मिलाएँ, तुरंत पिएँ।",
        "Blend banana and milk with cardamom; drink at once.",
        "शुगर की समस्या हो तो डॉक्टर से पूछकर लें।",
        "If you have blood-sugar problems, ask a doctor first.", DietKind.Veg, true),
    entry("dates_nuts", MealKind.Snack, "खजूर और मेवे", "Dates and nuts", 2, 0, 1,
        listOf("3-4 खजूर", "मुट्ठी भर बादाम या अखरोट"),
        listOf("3-4 dates", "A handful of almonds or walnuts"),
        "खजूर के बीज निकालकर मेवों के साथ खाएँ।",
        "Remove the date stones and eat with the nuts.",
        "लोहा और ऊर्जा; शुगर हो तो मात्रा डॉक्टर से पूछें।",
        "Iron and energy; ask a doctor about quantity if diabetic.", DietKind.Veg, false),
    entry("veg_sandwich", MealKind.Snack, "सब्ज़ी सैंडविच", "Vegetable sandwich", 10, 5, 1,
        listOf("2 स्लाइस ब्रेड", "खीरा, टमाटर, उबला आलू", "पुदीना चटनी", "चुटकी नमक-मिर्च"),
        listOf("2 slices of bread", "Cucumber, tomato, boiled potato", "Mint chutney", "A pinch of salt and pepper"),
        "ब्रेड पर चटनी लगाकर सब्ज़ियाँ रखें, हल्का सेंककर खाएँ।",
        "Spread chutney, layer the vegetables, toast lightly and eat.",
        "सब्ज़ियाँ धोकर इस्तेमाल करें।",
        "Wash vegetables before use.", DietKind.Veg, true),
    entry("corn_chaat", MealKind.Snack, "भुट्टा चाट", "Corn chaat", 5, 10, 1,
        listOf("1 कप उबले मक्का दाने", "नींबू, नमक, काली मिर्च", "प्याज़ और धनिया"),
        listOf("1 cup boiled corn kernels", "Lemon, salt, black pepper", "Onion and coriander"),
        "गरम मक्के में नींबू-मसाला और कटा प्याज़ मिलाकर खाएँ।",
        "Toss hot corn with lemon, spices and chopped onion.",
        "रेशा भरपूर, तेल के बिना।",
        "Full of fibre, with no oil.", DietKind.Veg, true),
    entry("sprout_chaat", MealKind.Snack, "अंकुरित चाट", "Sprout chaat", 5, 8, 1,
        listOf("1 कप अंकुरित मूँग", "खीरा, टमाटर, प्याज़", "नींबू और नमक"),
        listOf("1 cup sprouted moong", "Cucumber, tomato, onion", "Lemon and salt"),
        "अंकुरित मूँग हल्का उबालकर ठंडा करें, सब्ज़ियाँ और नींबू मिलाकर खाएँ।",
        "Lightly boil the sprouts, cool, mix with vegetables and lemon.",
        "कच्चे अंकुरित न खाएँ — हल्का उबाल ज़रूरी है।",
        "Do not eat raw sprouts — a light boil is essential.", DietKind.Veg, true),
    entry("ragi_cookies", MealKind.Snack, "रागी बिस्कुट", "Ragi cookies", 15, 20, 4,
        listOf("1 कप रागी आटा", "आधा कप गेहूँ आटा", "3 बड़े चम्मच गुड़ पाउडर", "3 बड़े चम्मच तेल या घी"),
        listOf("1 cup ragi flour", "Half a cup of wheat flour", "3 tbsp jaggery powder", "3 tbsp oil or ghee"),
        "सब मिलाकर आटा गूँधें, छोटे बिस्कुट बनाकर धीमी आँच पर कड़ाही या ओवन में सेंकें।",
        "Knead everything together, shape small cookies and bake in a covered pan or oven on low heat.",
        "कैल्शियम वाला घर का नाश्ता; मीठा संयम से।",
        "A homemade calcium snack; keep sweetness moderate.", DietKind.Veg, true),
    entry("curd_fruit_cup", MealKind.Snack, "दही-फल कटोरा", "Curd and fruit cup", 5, 0, 1,
        listOf("आधा कप ताज़ा दही", "कटा मौसमी फल", "1 छोटा चम्मच तिल"),
        listOf("Half a cup of fresh curd", "Chopped seasonal fruit", "1 tsp sesame"),
        "दही में फल और तिल मिलाकर तुरंत खाएँ।",
        "Mix fruit and sesame into curd and eat at once.",
        "कैल्शियम और विटामिन एक साथ।",
        "Calcium and vitamins together.", DietKind.Veg, true),
    entry("sesame_ladoo", MealKind.Snack, "तिल के लड्डू", "Sesame ladoos", 5, 15, 4,
        listOf("1 कप तिल", "आधा कप गुड़", "2 बड़े चम्मच मूँगफली"),
        listOf("1 cup sesame seeds", "Half a cup of jaggery", "2 tbsp peanuts"),
        "तिल और मूँगफली भूनकर दरदरा पीसें। गुड़ पिघलाकर मिलाएँ और छोटे लड्डू बनाएँ।",
        "Roast sesame and peanuts, grind coarse. Melt jaggery, mix and roll small ladoos.",
        "कैल्शियम और लोहा; दिन में 1-2 ही खाएँ।",
        "Calcium and iron; one or two a day is enough.", DietKind.Veg, true),
    entry("boiled_sweet_potato", MealKind.Snack, "उबली शकरकंद चाट", "Boiled sweet potato chaat", 5, 20, 1,
        listOf("1 शकरकंद", "नींबू, नमक, भुना जीरा"),
        listOf("1 sweet potato", "Lemon, salt, roasted cumin"),
        "शकरकंद उबालकर छीलें, काटकर नींबू-मसाला मिलाएँ।",
        "Boil and peel the sweet potato, chop and toss with lemon and spices.",
        "ऊर्जा और विटामिन ए; बिना तेल के।",
        "Energy and vitamin A, with no oil.", DietKind.Veg, true),
    entry("turmeric_milk", MealKind.Snack, "हल्दी दूध", "Turmeric milk", 2, 8, 1,
        listOf("1 कप दूध", "चुटकी हल्दी", "चुटकी काली मिर्च"),
        listOf("1 cup milk", "A pinch of turmeric", "A pinch of black pepper"),
        "दूध उबालकर हल्दी-मिर्च मिलाएँ, गुनगुना पिएँ।",
        "Boil the milk, stir in turmeric and pepper, drink warm.",
        "रात को आरामदायक; दूध उबला हुआ हो।",
        "Comforting at night; use boiled milk.", DietKind.Veg, true),
    entry("egg_veg_cups", MealKind.Snack, "अंडा-सब्ज़ी कप", "Egg and vegetable cups", 10, 15, 2,
        listOf("3 अंडे", "पालक, गाजर, प्याज़ बारीक कटे", "नमक और काली मिर्च"),
        listOf("3 eggs", "Finely chopped spinach, carrot, onion", "Salt and black pepper"),
        "अंडे फेंटकर सब्ज़ियाँ मिलाएँ, छोटे कटोरों में भाप या ओवन में पूरी तरह पकाएँ।",
        "Beat eggs with vegetables, cook fully in small cups by steaming or baking.",
        "अंडा पूरी तरह पका हो; प्रोटीन भरपूर।",
        "Cook eggs fully; rich in protein.", DietKind.Egg, true),
)

/** The 40 new recipes (breakfast/lunch/dinner/snack). */
val extraRecipes: List<Recipe> = extraRecipeEntries.map { it.recipe }

/** Full corpus: original 18 + new 40 = 58 recipes. */
val allRecipes58: List<Recipe> = recipes + extraRecipes

/** Planner metadata for the new recipes, keyed by id. */
val extraRecipeMeta: Map<String, RecipeMeta> =
    extraRecipeEntries.associate { it.recipe.id to it.meta }

/** Prep/cook split for all 58 recipes, keyed by id. */
val recipeTiming: Map<String, RecipeTiming> = mapOf(
    // Original 18: prep/cook split of their existing total minutes.
    "veg_porridge" to RecipeTiming(5, 15),
    "moong_cheela" to RecipeTiming(10, 15),
    "oats_milk_fruit" to RecipeTiming(3, 7),
    "egg_veg_toast" to RecipeTiming(5, 10),
    "sprout_salad" to RecipeTiming(5, 10),
    "ragi_porridge" to RecipeTiming(3, 12),
    "dal_rice_greens" to RecipeTiming(10, 25),
    "chickpea_curry" to RecipeTiming(10, 30),
    "veg_khichdi" to RecipeTiming(10, 20),
    "soy_veg_curry" to RecipeTiming(10, 20),
    "fish_rice" to RecipeTiming(10, 25),
    "paneer_veg" to RecipeTiming(10, 15),
    "lentil_soup_bread" to RecipeTiming(10, 20),
    "veg_stirfry_rice" to RecipeTiming(10, 15),
    "chicken_curry" to RecipeTiming(15, 30),
    "dalia_milk" to RecipeTiming(3, 17),
    "bean_stew" to RecipeTiming(10, 35),
    "veg_soup_toast" to RecipeTiming(10, 15),
) + extraRecipeEntries.associate { it.recipe.id to it.timing }

/** Timing for [recipe]; falls back to all-cook when unknown. */
fun timingFor(recipe: Recipe): RecipeTiming =
    recipeTiming[recipe.id] ?: RecipeTiming(0, recipe.minutes)

/** Recipe by id across the full 58 corpus, or null. */
fun recipeById(id: String): Recipe? = allRecipes58.firstOrNull { it.id == id }

// ---- 17-day x 5-slot rotation (data) ----

/** One rotation day: breakfast, morning snack, lunch, evening snack, dinner. */
data class RotationDay(
    val dayIndex: Int, // 0..16
    val breakfastId: String,
    val snackAmId: String,
    val lunchId: String,
    val snackPmId: String,
    val dinnerId: String,
) {
    val recipeIds: List<String> get() = listOf(breakfastId, snackAmId, lunchId, snackPmId, dinnerId)
    val recipes: List<Recipe> get() = recipeIds.mapNotNull { recipeById(it) }
}

const val ROTATION_DAYS = 17

/**
 * The 17 day-menus as data. Pools: 14 breakfasts, 16 snacks, 14 lunches,
 * 14 dinners; 85 slots cover all 58 recipes at least once (tested).
 */
val mealRotation17: List<RotationDay> = listOf(
    RotationDay(0, "veg_porridge", "roasted_chana", "dal_rice_greens", "fruit_chaat", "lentil_soup_bread"),
    RotationDay(1, "moong_cheela", "buttermilk", "chickpea_curry", "boiled_egg_snack", "veg_stirfry_rice"),
    RotationDay(2, "oats_milk_fruit", "peanut_chaat", "veg_khichdi", "banana_milk", "chicken_curry"),
    RotationDay(3, "egg_veg_toast", "dates_nuts", "soy_veg_curry", "veg_sandwich", "dalia_milk"),
    RotationDay(4, "sprout_salad", "corn_chaat", "fish_rice", "sprout_chaat", "bean_stew"),
    RotationDay(5, "ragi_porridge", "ragi_cookies", "paneer_veg", "curd_fruit_cup", "veg_soup_toast"),
    RotationDay(6, "poha_veg", "sesame_ladoo", "black_eyed_peas", "boiled_sweet_potato", "cabbage_peas_roti"),
    RotationDay(7, "idli_sambar", "turmeric_milk", "palak_dal", "egg_veg_cups", "egg_drop_soup"),
    RotationDay(8, "besan_cheela", "roasted_chana", "egg_curry_rice", "fruit_chaat", "pumpkin_dal"),
    RotationDay(9, "egg_bhurji_roti", "buttermilk", "veg_biryani", "boiled_egg_snack", "chicken_soup"),
    RotationDay(10, "banana_oat_pancake", "peanut_chaat", "chicken_rice_bowl", "banana_milk", "paneer_bhurji"),
    RotationDay(11, "millet_upma", "dates_nuts", "sprout_khichdi", "veg_sandwich", "sweet_potato_curry"),
    RotationDay(12, "curd_rice_bowl", "corn_chaat", "lauki_chana", "sprout_chaat", "fish_soup"),
    RotationDay(13, "sorghum_peanut_porridge", "ragi_cookies", "millet_roti_sabzi", "curd_fruit_cup", "millet_khichdi"),
    RotationDay(14, "veg_porridge", "sesame_ladoo", "dal_rice_greens", "boiled_sweet_potato", "lentil_soup_bread"),
    RotationDay(15, "poha_veg", "turmeric_milk", "palak_dal", "egg_veg_cups", "pumpkin_dal"),
    RotationDay(16, "idli_sambar", "roasted_chana", "veg_khichdi", "fruit_chaat", "millet_khichdi"),
)

/** Rotation day for an epoch day: `epochDay % 17` (floor-mod, any date). */
fun rotationDayForEpochDay(epochDay: Long): RotationDay =
    mealRotation17[Math.floorMod(epochDay, ROTATION_DAYS.toLong()).toInt()]
