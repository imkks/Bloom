package com.maasaathi.app.content

/**
 * Bloom — weekly meal planner over the bundled [recipes] (MealPlans.kt).
 *
 * DRAFT — clinical and language review required before release.
 * Original content written for this app; recipe metadata below is keyed by
 * recipe id so the [Recipe] data class stays untouched. General
 * information only, not a diet prescription: the trimester tags are a
 * gentle "often easier to face" guide (light, low-smell meals early on;
 * heavier, spicier or strong-smelling meals later), never a rule about
 * what someone may or may not eat. Portions, allergies, diabetes, blood
 * pressure and local food guidance vary, so readers are pointed to their
 * own midwife or doctor. Food-safety basics apply throughout — wash
 * produce, cook eggs/meat/seafood fully, serve hot, avoid alcohol.
 *
 * Pure Kotlin: no Android imports, so the planner is unit-testable and
 * fully offline.
 */

/** What a recipe contains, judged from its ingredient list. */
enum class DietKind { Veg, Egg, NonVeg }

/** Diet choice for a plan. [VegOnly] excludes egg and non-veg recipes;
 *  [EggOk] excludes only non-veg recipes. */
enum class DietFilter { All, VegOnly, EggOk }

/**
 * Planner metadata for one recipe.
 *
 * @param lowCost built from inexpensive staples (dal, rice, cracked
 *   wheat, sprouts, seasonal vegetables, soy chunks, eggs); paneer, fish,
 *   chicken and oats-based meals are not tagged low-cost.
 * @param trimesters trimesters (1..3) the meal is suggested for. Most
 *   meals suit all three; heavier or strong-smelling ones start at
 *   trimester 2, when nausea has often eased.
 */
data class RecipeMeta(
    val diet: DietKind,
    val lowCost: Boolean,
    val trimesters: Set<Int>,
)

private val allTrimesters = setOf(1, 2, 3)
private val laterTrimesters = setOf(2, 3)

/** Metadata for every recipe in [recipes], keyed by recipe id. */
val recipeMeta: Map<String, RecipeMeta> = mapOf(
    // ---- Breakfast ----
    // Cracked wheat + carrot/peas: cheap staples, light enough for T1.
    "veg_porridge" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Moong dal batter: cheap protein, suits every trimester.
    "moong_cheela" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Oats/milk/fruit cost more; the recipe itself notes it is a light
    // option for nauseous days, so it stays available from T1.
    "oats_milk_fruit" to RecipeMeta(DietKind.Veg, lowCost = false, allTrimesters),
    // Eggs, bread and seasonal vegetables are inexpensive; fully cooked.
    "egg_veg_toast" to RecipeMeta(DietKind.Egg, lowCost = true, allTrimesters),
    // Sprouted chickpeas (lightly boiled) + salad vegetables: cheap.
    "sprout_salad" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Ragi flour + milk/water + a little jaggery: cheap, light, calcium.
    "ragi_porridge" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // ---- Lunch ----
    // Dal, rice and leafy greens: the classic low-cost balanced plate.
    "dal_rice_greens" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Chickpeas are cheap but filling and can feel gassy/heavy while
    // nausea is common, so suggested from T2.
    "chickpea_curry" to RecipeMeta(DietKind.Veg, lowCost = true, laterTrimesters),
    // Rice + moong dal khichdi: cheap and deliberately light for T1.
    "veg_khichdi" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Soy chunks + seasonal vegetables: cheap vegetarian protein.
    "soy_veg_curry" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Fish costs more and its smell can be hard in T1; from T2.
    "fish_rice" to RecipeMeta(DietKind.NonVeg, lowCost = false, laterTrimesters),
    // Paneer costs more than dal/soy; calcium + protein all through.
    "paneer_veg" to RecipeMeta(DietKind.Veg, lowCost = false, allTrimesters),
    // ---- Dinner ----
    // Lentils + gourd/carrot soup: cheap and light for the evening.
    "lentil_soup_bread" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Seasonal vegetables + rice: cheap, uses up leftovers.
    "veg_stirfry_rice" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Chicken costs more; a spiced curry can be heavy/smell strong in T1.
    "chicken_curry" to RecipeMeta(DietKind.NonVeg, lowCost = false, laterTrimesters),
    // Cracked wheat in milk: cheap and light, incl. heartburn days (T3).
    "dalia_milk" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
    // Kidney beans are cheap but heavy/gassy for some; from T2.
    "bean_stew" to RecipeMeta(DietKind.Veg, lowCost = true, laterTrimesters),
    // Mixed vegetables + moong dal soup: cheap and light.
    "veg_soup_toast" to RecipeMeta(DietKind.Veg, lowCost = true, allTrimesters),
)

/** Metadata for [recipe]; every one of the 58 recipes has an entry
 *  (original 18 above, Lane D's 40 in Recipes58.kt). */
fun metaFor(recipe: Recipe): RecipeMeta =
    recipeMeta[recipe.id] ?: extraRecipeMeta[recipe.id]
    ?: RecipeMeta(DietKind.Veg, lowCost = false, allTrimesters)

/** One day of a plan: exactly one recipe per meal kind. */
data class DayPlan(
    val dayIndex: Int, // 0..6
    val breakfast: Recipe,
    val lunch: Recipe,
    val dinner: Recipe,
) {
    val meals: List<Recipe> get() = listOf(breakfast, lunch, dinner)
}

/** A full week: 7 days x (breakfast, lunch, dinner). */
data class WeekPlan(
    val trimester: Int,
    val dietFilter: DietFilter,
    val lowCostOnly: Boolean,
    val weekOffset: Int,
    val days: List<DayPlan>,
)

private fun DietFilter.allows(diet: DietKind): Boolean = when (this) {
    DietFilter.All -> true
    DietFilter.VegOnly -> diet == DietKind.Veg
    DietFilter.EggOk -> diet != DietKind.NonVeg
}

/**
 * Candidate recipes for one meal kind under the given filters, in bundled
 * [recipes] order.
 *
 * Fallback, only if a filtered pool would be empty (it never is with the
 * current 18 recipes — every meal kind keeps low-cost vegetarian options
 * in every trimester): relax low-cost first, then the trimester tag, and
 * only as a last resort the diet filter, so a plan always has 7 x 3 meals
 * instead of a blank slot. Diet is relaxed last because it is the
 * strongest user preference of the three.
 */
private fun poolFor(
    meal: MealKind,
    trimester: Int,
    dietFilter: DietFilter,
    lowCostOnly: Boolean,
): List<Recipe> {
    val ofMeal = recipesFor(meal)
    fun pick(useLowCost: Boolean, useTrimester: Boolean, useDiet: Boolean) =
        ofMeal.filter { recipe ->
            val meta = metaFor(recipe)
            (!useDiet || dietFilter.allows(meta.diet)) &&
                (!useLowCost || !lowCostOnly || meta.lowCost) &&
                (!useTrimester || trimester in meta.trimesters)
        }
    return pick(useLowCost = true, useTrimester = true, useDiet = true)
        .ifEmpty { pick(useLowCost = false, useTrimester = true, useDiet = true) }
        .ifEmpty { pick(useLowCost = false, useTrimester = false, useDiet = true) }
        .ifEmpty { ofMeal }
}

/**
 * Deterministic 7-day plan.
 *
 * Each meal kind rotates through its filtered pool least-used-first,
 * starting at a position shifted by [weekOffset] and re-rotating each
 * cycle per meal kind, so the three meals do not march in lockstep and
 * whole day-combinations do not simply repeat inside the week, so:
 *  - the same inputs always give the same plan;
 *  - "next week" (weekOffset + 1) gives a visibly different week;
 *  - repeats are spread as evenly as the pool allows — over 7 days each
 *    recipe in a pool appears either floor(7/pool) or ceil(7/pool) times,
 *    never on two neighbouring days when the pool has 2+ recipes;
 *  - no recipe appears twice in one day (a recipe belongs to exactly one
 *    meal kind, and each day takes one recipe per kind).
 *
 * [trimester] is coerced to 1..3. [weekOffset] may be any Int, including
 * negative ("previous week").
 */
fun weeklyPlan(
    trimester: Int,
    dietFilter: DietFilter = DietFilter.All,
    lowCostOnly: Boolean = false,
    weekOffset: Int = 0,
): WeekPlan {
    val tri = trimester.coerceIn(1, 3)
    val byMeal = listOf(MealKind.Breakfast, MealKind.Lunch, MealKind.Dinner).associateWith { meal ->
        val pool = poolFor(meal, tri, dietFilter, lowCostOnly)
        // Long arithmetic so extreme weekOffsets cannot overflow.
        val start = Math.floorMod(
            weekOffset.toLong() + meal.ordinal * 2L, pool.size.toLong(),
        ).toInt()
        // Greedy least-used rotation: always pick a least-used recipe
        // (ties broken by rotated pool order, re-rotated each cycle by a
        // per-meal shift so day combinations do not repeat inside the
        // week), never repeating yesterday's pick when the pool allows.
        // Least-used-first keeps counts within one of each other.
        val counts = IntArray(pool.size)
        var previous = -1
        List(7) { day ->
            val cycleShift = (day / pool.size) * (meal.ordinal * 2 + 1)
            val order = pool.indices.sortedWith(
                compareBy(
                    { counts[it] },
                    { Math.floorMod(it - start - cycleShift, pool.size) },
                )
            )
            val pick = order.firstOrNull { it != previous } ?: order.first()
            counts[pick]++
            previous = pick
            pool[pick]
        }
    }
    val days = List(7) { day ->
        DayPlan(
            dayIndex = day,
            breakfast = byMeal.getValue(MealKind.Breakfast)[day],
            lunch = byMeal.getValue(MealKind.Lunch)[day],
            dinner = byMeal.getValue(MealKind.Dinner)[day],
        )
    }
    return WeekPlan(tri, dietFilter, lowCostOnly, weekOffset, days)
}

/** Normalised form used for grocery de-duplication and checklist ids. */
fun normaliseIngredient(text: String): String =
    text.trim().replace(Regex("\\s+"), " ").lowercase()

/**
 * Aggregated shopping list for [plan]: every ingredient line of the
 * week's 21 meals, de-duplicated on the normalised text (trimmed,
 * whitespace-collapsed, case-insensitive) and kept in stable
 * first-appearance order (day by day, breakfast to dinner). The first
 * seen original wording is what is shown.
 */
fun groceryList(plan: WeekPlan, hindi: Boolean): List<String> {
    val seen = LinkedHashMap<String, String>()
    plan.days.forEach { day ->
        day.meals.forEach { recipe ->
            val lines = if (hindi) recipe.ingredientsHi else recipe.ingredientsEn
            lines.forEach { line ->
                val key = normaliseIngredient(line)
                if (key.isNotEmpty() && key !in seen) seen[key] = line.trim()
            }
        }
    }
    return seen.values.toList()
}

/**
 * Stable checklist id for a grocery line: `"grocery:"` plus the hashCode
 * of the normalised ingredient text. String.hashCode is specified by the
 * platform, so the id is identical across runs and app restarts. (The id
 * follows the displayed language's wording, so switching language starts
 * a fresh set of ticks for the translated lines.)
 */
fun groceryItemId(ingredient: String): String =
    "grocery:" + normaliseIngredient(ingredient).hashCode()

// trimesterForWeek(week) is defined in DayByDay.kt (same package, 1-13/14-27/28+).

/**
 * Trimester (1..3) from a due date, or null when the due date is unknown.
 * Epoch-day arithmetic only, mirroring PregnancyMath: a full term is 280
 * days and the displayed week is completed weeks + 1.
 */
fun trimesterForDueDate(dueDateEpochDay: Long?, todayEpochDay: Long): Int? {
    if (dueDateEpochDay == null) return null
    val daysPregnant = 280L - (dueDateEpochDay - todayEpochDay)
    val displayWeek = (Math.floorDiv(daysPregnant, 7L) + 1).toInt().coerceIn(1, 45)
    return trimesterForWeek(displayWeek)
}
