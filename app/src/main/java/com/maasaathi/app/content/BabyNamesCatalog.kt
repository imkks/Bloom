package com.maasaathi.app.content

import android.content.Context
import com.maasaathi.app.data.JsonMini
import com.maasaathi.app.data.JsonValue

/**
 * High-reach offline Baby Names catalog (5,650+ curated international + Indian
 * names bundled in assets/data/baby_names.json, ~276 KB uncompressed).
 *
 * Pure Kotlin parsing via [JsonMini] so unit tests exercise the exact same
 * parser as Android runtime with zero external dependencies.
 */

data class CatalogBabyName(
    val id: String,
    val name: String,
    val nameHi: String,
    val group: NameGroup,
    val origin: String,
    val meaningEn: String,
    val meaningHi: String = "",
) {
    val firstLetter: Char get() = name.firstOrNull()?.uppercaseChar() ?: '#'
    val saveId: String get() = "name:${name.lowercase()}:${group.name.lowercase()}"
}

object BabyNamesCatalog {
    @Volatile private var cached: List<CatalogBabyName>? = null

    /** Starter fallback list converted to [CatalogBabyName] (pure JVM safe). */
    fun starterFallback(): List<CatalogBabyName> = babyNames.map { n ->
        CatalogBabyName(
            id = "${n.name.lowercase()}_${n.group.name.lowercase()}",
            name = n.name,
            nameHi = n.nameHi,
            group = n.group,
            origin = when {
                n.originEn.contains("Sanskrit", true) ||
                    n.originEn.contains("Hindi", true) ||
                    n.originEn.contains("Indian", true) -> "Indian"
                n.originEn.contains("Arabic", true) -> "Arabic & Muslim"
                else -> n.originEn
            },
            meaningEn = n.meaningEn,
            meaningHi = n.meaningHi,
        )
    }

    /** Parse compact JSON array of `[name, gender, origin, meaning, optional_hi]`. */
    fun parseBabyNamesJson(jsonText: String): List<CatalogBabyName> {
        val root = JsonMini.parse(jsonText) as? JsonValue.Arr ?: return emptyList()
        val out = ArrayList<CatalogBabyName>(root.items.size)
        val starterByName = babyNames.associateBy { it.name.lowercase() }
        for (item in root.items) {
            val row = (item as? JsonValue.Arr)?.items ?: continue
            if (row.size < 4) continue
            val name = (row[0] as? JsonValue.Str)?.value?.trim().orEmpty()
            if (name.isEmpty()) continue
            val genderCode = (row[1] as? JsonValue.Str)?.value.orEmpty()
            val group = when (genderCode) {
                "G" -> NameGroup.Girl
                "B" -> NameGroup.Boy
                else -> NameGroup.Unisex
            }
            val origin = (row[2] as? JsonValue.Str)?.value?.trim().orEmpty()
            val meaningEn = (row[3] as? JsonValue.Str)?.value?.trim().orEmpty()
            val starter = starterByName[name.lowercase()]
            val hiCol = if (row.size >= 5) (row[4] as? JsonValue.Str)?.value?.trim().orEmpty() else ""
            val nameHi = hiCol.ifBlank { starter?.nameHi ?: name }
            val meaningHi = starter?.meaningHi ?: ""
            out.add(
                CatalogBabyName(
                    id = "${name.lowercase()}_${group.name.lowercase()}",
                    name = name,
                    nameHi = nameHi,
                    group = group,
                    origin = origin,
                    meaningEn = meaningEn,
                    meaningHi = meaningHi,
                )
            )
        }
        return out
    }

    fun load(context: Context): List<CatalogBabyName> {
        cached?.let { return it }
        val loaded = try {
            context.assets.open("data/baby_names.json").bufferedReader(Charsets.UTF_8)
                .use { parseBabyNamesJson(it.readText()) }
        } catch (_: Exception) {
            starterFallback()
        }
        val final = if (loaded.isEmpty()) starterFallback() else loaded
        cached = final
        return final
    }

    fun origins(names: List<CatalogBabyName>): List<String> =
        names.map { it.origin }.distinct().sortedWith(
            compareBy<String>({ if (it == "Indian") 0 else 1 }, { it })
        )

    fun filter(
        names: List<CatalogBabyName>,
        query: String = "",
        group: NameGroup? = null,
        origin: String? = null,
        letter: Char? = null,
        favouritesOnly: Boolean = false,
        savedIds: Set<String> = emptySet(),
    ): List<CatalogBabyName> {
        val q = query.trim()
        return names.filter { n ->
            (group == null || n.group == group) &&
                (origin == null || n.origin == origin) &&
                (letter == null || n.firstLetter == letter) &&
                (!favouritesOnly || n.saveId in savedIds || "name:${n.name.lowercase()}" in savedIds) &&
                (q.isEmpty() ||
                    n.name.contains(q, ignoreCase = true) ||
                    n.nameHi.contains(q) ||
                    n.meaningEn.contains(q, ignoreCase = true) ||
                    n.meaningHi.contains(q) ||
                    n.origin.contains(q, ignoreCase = true))
        }
    }
}
