package com.maasaathi.app.content

import android.content.Context
import com.maasaathi.app.data.JsonMini
import com.maasaathi.app.data.JsonValue

/**
 * Pure-Kotlin loaders & models for Bloom's enriched offline JSON catalogs
 * under `app/src/main/assets/data/`:
 *  - `week_media_extras.json` (weeks 1..42 fetal/belly/2D/fruit image paths + twins + analyses)
 *  - `daily_articles.json`    (days 1..294 unique daily articles + weekly hero image + daily to-do)
 *  - `practical_guides.json`  (7 categories, 51 practical pregnancy guides + hero image)
 *  - `meal_plan_25d.json`     (25-day x 5-meal = 125 international recipes + dish photos)
 *
 * Uses [JsonMini] so JVM unit tests verify the exact same parsers as runtime.
 */

data class WeekMediaExtras(
    val week: Int,
    /** Core tier path, e.g. `weeks/week_20.webp`. */
    val fetalImage: String,
    /** CDN tier path, e.g. `v2/belly/belly20.webp`. */
    val bellyImage: String,
    /** Core tier path, e.g. `ultrasound_2d/uzi2d_week19.webp`. */
    val us2dImage: String,
    /** Core tier path, e.g. `ultrasound_2d/uzi2d_week19.webp`. */
    /** CDN tier path, e.g. `v2/fruit/grapefruit.webp`. */
    val babySizeImage: String,
    val twins: String,
    val analyses: String,
)

data class DailyArticle(
    val day: Int,
    val title: String,
    val body: String,
    /** CDN tier path, e.g. `v2/heroes/week15.webp`. */
    val image: String,
    val todo: String,
    val todoWeek: Int,
)

data class PracticalGuideArticle(
    val id: String,
    val title: String,
    val body: String,
    /** CDN tier path, e.g. `v2/guides/yoga.webp`. */
    val image: String,
)

data class PracticalGuideCategory(
    val key: String,
    val title: String,
    val summary: String,
    val articles: List<PracticalGuideArticle>,
)

data class MealPlan25Recipe(
    val id: String,
    val day: Int,
    val slot: Int,
    val meal: String,
    val title: String,
    /** CDN tier path, e.g. `v2/meals/day01.webp`. */
    val image: String,
    val minutes: Int,
    val servings: Int,
    val ingredients: List<String>,
    val steps: List<String>,
)

object RichResourceCatalogs {
    @Volatile private var cachedWeeks: Map<Int, WeekMediaExtras>? = null
    @Volatile private var cachedDays: Map<Int, DailyArticle>? = null
    @Volatile private var cachedGuides: List<PracticalGuideCategory>? = null
    @Volatile private var cachedMeals25: List<MealPlan25Recipe>? = null

    private fun JsonValue.Obj.str(key: String): String =
        (this[key] as? JsonValue.Str)?.value?.trim().orEmpty()

    private fun JsonValue.Obj.intVal(key: String, default: Int = 0): Int =
        (this[key] as? JsonValue.Num)?.asInt() ?: default

    private fun JsonValue.Obj.strList(key: String): List<String> =
        (this[key] as? JsonValue.Arr)?.items
            ?.mapNotNull { (it as? JsonValue.Str)?.value?.trim()?.takeIf(String::isNotEmpty) }
            .orEmpty()

    fun parseWeekMediaExtras(json: String): List<WeekMediaExtras> {
        val arr = JsonMini.parse(json) as? JsonValue.Arr ?: return emptyList()
        return arr.items.mapNotNull { item ->
            val obj = item as? JsonValue.Obj ?: return@mapNotNull null
            val wk = obj.intVal("week")
            if (wk <= 0) return@mapNotNull null
            WeekMediaExtras(
                week = wk,
                fetalImage = obj.str("fetal"),
                bellyImage = obj.str("belly"),
                us2dImage = obj.str("us2d"),
                babySizeImage = obj.str("babySize"),
                twins = obj.str("twins"),
                analyses = obj.str("analyses"),
            )
        }
    }

    fun parseDailyArticles(json: String): List<DailyArticle> {
        val arr = JsonMini.parse(json) as? JsonValue.Arr ?: return emptyList()
        return arr.items.mapNotNull { item ->
            val obj = item as? JsonValue.Obj ?: return@mapNotNull null
            val day = obj.intVal("day")
            if (day <= 0) return@mapNotNull null
            DailyArticle(
                day = day,
                title = obj.str("title"),
                body = obj.str("body"),
                image = obj.str("image"),
                todo = obj.str("todo"),
                todoWeek = obj.intVal("todoWeek", ((day - 1) / 7) + 1),
            )
        }
    }

    fun parsePracticalGuides(json: String): List<PracticalGuideCategory> {
        val arr = JsonMini.parse(json) as? JsonValue.Arr ?: return emptyList()
        return arr.items.mapNotNull { item ->
            val obj = item as? JsonValue.Obj ?: return@mapNotNull null
            val key = obj.str("key")
            if (key.isEmpty()) return@mapNotNull null
            val artItems = (obj["articles"] as? JsonValue.Arr)?.items.orEmpty()
            val articles = artItems.mapNotNull { aVal ->
                val aObj = aVal as? JsonValue.Obj ?: return@mapNotNull null
                val id = aObj.str("id")
                val title = aObj.str("title")
                if (id.isEmpty() || title.isEmpty()) return@mapNotNull null
                PracticalGuideArticle(
                    id = id,
                    title = title,
                    body = aObj.str("body"),
                    image = aObj.str("image"),
                )
            }
            PracticalGuideCategory(
                key = key,
                title = obj.str("title"),
                summary = obj.str("summary"),
                articles = articles,
            )
        }
    }

    fun parseMealPlan25(json: String): List<MealPlan25Recipe> {
        val arr = JsonMini.parse(json) as? JsonValue.Arr ?: return emptyList()
        return arr.items.mapNotNull { item ->
            val obj = item as? JsonValue.Obj ?: return@mapNotNull null
            val id = obj.str("id")
            val title = obj.str("title")
            if (id.isEmpty() || title.isEmpty()) return@mapNotNull null
            MealPlan25Recipe(
                id = id,
                day = obj.intVal("day", 1),
                slot = obj.intVal("slot", 0),
                meal = obj.str("meal"),
                title = title,
                image = obj.str("image"),
                minutes = obj.intVal("minutes", 15),
                servings = obj.intVal("servings", 2),
                ingredients = obj.strList("ingredients"),
                steps = obj.strList("steps"),
            )
        }
    }

    fun weekExtrasMap(context: Context): Map<Int, WeekMediaExtras> {
        cachedWeeks?.let { return it }
        val map = runCatching {
            context.assets.open("data/week_media_extras.json").bufferedReader(Charsets.UTF_8)
                .use { parseWeekMediaExtras(it.readText()) }
                .associateBy { it.week }
        }.getOrDefault(emptyMap())
        if (map.isNotEmpty()) cachedWeeks = map
        return map
    }

    fun weekExtrasFor(context: Context, week: Int): WeekMediaExtras? =
        weekExtrasMap(context)[week.coerceIn(1, 42)]

    fun dailyArticlesMap(context: Context): Map<Int, DailyArticle> {
        cachedDays?.let { return it }
        val map = runCatching {
            context.assets.open("data/daily_articles.json").bufferedReader(Charsets.UTF_8)
                .use { parseDailyArticles(it.readText()) }
                .associateBy { it.day }
        }.getOrDefault(emptyMap())
        if (map.isNotEmpty()) cachedDays = map
        return map
    }

    fun dailyArticleFor(context: Context, day: Int): DailyArticle? =
        dailyArticlesMap(context)[day]

    fun practicalGuides(context: Context): List<PracticalGuideCategory> {
        cachedGuides?.let { return it }
        val list = runCatching {
            context.assets.open("data/practical_guides.json").bufferedReader(Charsets.UTF_8)
                .use { parsePracticalGuides(it.readText()) }
        }.getOrDefault(emptyList())
        if (list.isNotEmpty()) cachedGuides = list
        return list
    }

    fun mealPlan25(context: Context): List<MealPlan25Recipe> {
        cachedMeals25?.let { return it }
        val list = runCatching {
            context.assets.open("data/meal_plan_25d.json").bufferedReader(Charsets.UTF_8)
                .use { parseMealPlan25(it.readText()) }
        }.getOrDefault(emptyList())
        if (list.isNotEmpty()) cachedMeals25 = list
        return list
    }

    /** CDN-tier fruit photo path mapped to Bloom's exact FruitSize weeks (4..42). */
    fun fruitPhotoAssetForWeek(week: Int): String? = when (week) {
        4 -> "v2/fruit/poppy_seed.webp"
        5 -> "v2/fruit/sesame_seed.webp"
        6 -> "v2/fruit/rice_seed.webp"
        7 -> "v2/fruit/blueberry.webp"
        8 -> "v2/fruit/raspberry.webp"
        9 -> "v2/fruit/cherry.webp"
        10 -> "v2/fruit/strawberry.webp"
        11 -> "v2/fruit/figs.webp"
        12 -> "v2/fruit/lime.webp"
        13 -> "v2/fruit/peach.webp"
        14 -> "v2/fruit/plum.webp"
        15 -> "v2/fruit/apple.webp"
        16 -> "v2/fruit/avocado.webp"
        17 -> "v2/fruit/orange.webp"
        18 -> "v2/fruit/pomegranate.webp"
        19 -> "v2/fruit/pomegranate.webp"
        20 -> "v2/fruit/corn.webp"
        21 -> "v2/fruit/grapefruit.webp"
        22 -> "v2/fruit/zuchini.webp"
        23 -> "v2/fruit/mango.webp"
        24 -> "v2/fruit/papaya.webp"
        25 -> "v2/fruit/pomelo.webp"
        26 -> "v2/fruit/eggplant.webp"
        27 -> "v2/fruit/cauliflower.webp"
        28 -> "v2/fruit/nutmeg_pumpkin.webp"
        29 -> "v2/fruit/nutmeg_pumpkin.webp"
        30 -> "v2/fruit/banana.webp"
        31 -> "v2/fruit/coconut.webp"
        32 -> "v2/fruit/broccoli.webp"
        33 -> "v2/fruit/pineapple.webp"
        34 -> "v2/fruit/cantaloupe.webp"
        35 -> "v2/fruit/melon_torpeda.webp"
        36 -> "v2/fruit/chinese_cabbage.webp"
        37 -> "v2/fruit/coconut.webp"
        38 -> "v2/fruit/cabbage.webp"
        39 -> "v2/fruit/pumpkin.webp"
        40 -> "v2/fruit/watermelon.webp"
        41 -> "v2/fruit/jackfruit.webp"
        42 -> "v2/fruit/durian.webp"
        else -> null
    }

    /** Core-tier regional flag asset path for a baby-name origin chip. */
    fun originFlagAsset(origin: String): String? {
        val o = origin.lowercase()
        return when {
            "indian" in o || "hindi" in o || "sanskrit" in o -> "flags/flag_ind.webp"
            "arab" in o || "muslim" in o -> "flags/flag_arab.webp"
            "american" in o -> "flags/flag_usa.webp"
            "english" in o || "british" in o -> "flags/flag_eng.webp"
            "australian" in o -> "flags/flag_aus.webp"
            "brazil" in o -> "flags/flag_bra.webp"
            "canadian" in o -> "flags/flag_can.webp"
            "chinese" in o -> "flags/flag_china.webp"
            "egypt" in o -> "flags/flag_egypt.webp"
            "finnish" in o -> "flags/flag_fin.webp"
            "french" in o -> "flags/flag_fre.webp"
            "german" in o -> "flags/flag_ger.webp"
            "greek" in o -> "flags/flag_gre.webp"
            "hebrew" in o || "jewish" in o -> "flags/flag_isr.webp"
            "iran" in o || "persian" in o -> "flags/flag_iran.webp"
            "italian" in o -> "flags/flag_ita.webp"
            "japanese" in o -> "flags/flag_jap.webp"
            "korean" in o -> "flags/flag_south_kor.webp"
            "norwegian" in o -> "flags/flag_norw.webp"
            "polish" in o -> "flags/flag_pol.webp"
            "portuguese" in o -> "flags/flag_port.webp"
            "russian" in o -> "flags/flag_rus.webp"
            "spanish" in o -> "flags/flag_spa.webp"
            "swedish" in o -> "flags/flag_swe.webp"
            "turkish" in o -> "flags/flag_tur.webp"
            else -> null
        }
    }
}
