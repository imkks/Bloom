package com.maasaathi.app.feature

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.DietFilter
import com.maasaathi.app.content.DietKind
import com.maasaathi.app.content.MealKind
import com.maasaathi.app.content.Recipe
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.groceryItemId
import com.maasaathi.app.content.groceryList
import com.maasaathi.app.content.metaFor
import com.maasaathi.app.content.rotationDayForEpochDay
import com.maasaathi.app.content.timingFor
import com.maasaathi.app.content.recipesFor
import com.maasaathi.app.content.trimesterForDueDate
import com.maasaathi.app.content.weeklyPlan
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMedia
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.RowListenButton
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Weekly meal planner: a deterministic 7-day plan over the bundled meal
 * ideas, a browsable recipe list with favourites, and a grocery list
 * built from the current plan. Meal photos download once, then work
 * offline from cache; favourites reuse SavedTopic
 * ("recipe:<id>") and grocery ticks reuse ChecklistState
 * ("grocery:<hash>"), so no new tables are needed. English-first with
 * Hindi optional, like the rest of Learn. This screen is a superset of
 * the older MealPlanScreen and replaces it at Route.MealPlans.
 */

private enum class PlannerTab { Plan25, Today17, Week, All, Grocery }

@Composable
fun MealPlannerScreen(env: AppEnv) {
    var tabName by rememberSaveable { mutableStateOf(PlannerTab.Week.name) }
    val tab = PlannerTab.entries.firstOrNull { it.name == tabName } ?: PlannerTab.Week

    // Plan controls. Trimester defaults from the due date when known.
    val defaultTrimester = trimesterForDueDate(
        env.profile.dueDate?.toEpochDay(), LocalDate.now().toEpochDay(),
    ) ?: 1
    var trimester by rememberSaveable { mutableStateOf(defaultTrimester) }
    var dietName by rememberSaveable { mutableStateOf(DietFilter.All.name) }
    val dietFilter = DietFilter.entries.firstOrNull { it.name == dietName } ?: DietFilter.All
    var lowCostOnly by rememberSaveable { mutableStateOf(false) }
    var weekOffset by rememberSaveable { mutableStateOf(0) }
    var weekOpenKey by rememberSaveable { mutableStateOf("") }

    // Browse controls.
    var mealName by rememberSaveable { mutableStateOf(MealKind.Breakfast.name) }
    val browseMeal = MealKind.entries.firstOrNull { it.name == mealName } ?: MealKind.Breakfast
    var vegOnly by rememberSaveable { mutableStateOf(false) }
    var browseLowCost by rememberSaveable { mutableStateOf(false) }
    var favouritesOnly by rememberSaveable { mutableStateOf(false) }
    var allOpenId by rememberSaveable { mutableStateOf("") }

    val saved by env.dao.savedTopics().collectAsState(initial = emptyList())
    val savedIds = saved.map { it.topicId }.toSet()
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val checkedById = checklist.associate { it.itemId to it.done }

    val plan = weeklyPlan(trimester, dietFilter, lowCostOnly, weekOffset)
    val groceries = groceryList(plan, env.hindi)

    fun toggleFavourite(recipe: Recipe) {
        val saveId = "recipe:" + recipe.id
        env.scope.launch {
            if (saveId in savedIds) env.dao.unsaveTopic(saveId)
            else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
        }
    }

    var plan25Day by rememberSaveable {
        mutableIntStateOf(((LocalDate.now().toEpochDay().toInt() % 25) + 25) % 25 + 1)
    }
    var plan25OpenId by rememberSaveable { mutableStateOf("") }
    // Meal catalog parses off the main thread (cached after first load).
    val meals25 by produceState(
        initialValue = emptyList<com.maasaathi.app.content.MealPlan25Recipe>(),
    ) {
        value = withContext(Dispatchers.IO) {
            RichResourceCatalogs.mealPlan25(env.context)
        }
    }
    // Prefetch the visible day's meal photos plus the next day's, bounded.
    LaunchedEffect(plan25Day, meals25) {
        if (meals25.isEmpty()) return@LaunchedEffect
        val paths = meals25
            .filter { it.day == plan25Day || it.day == plan25Day + 1 }
            .sortedWith(compareBy({ it.day }, { it.slot }))
            .map { it.image }
        BloomMedia.prefetch(env.context, paths)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        PlannerHeader(env)

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                PlannerTab.Plan25 to env.primary("25-दिन मेनू", "25-day photo plan"),
                PlannerTab.Today17 to env.primary("आज का मेनू", "Today's menu"),
                PlannerTab.Week to env.primary("इस सप्ताह", "This week"),
                PlannerTab.All to env.primary("सभी भोजन", "All meals"),
                PlannerTab.Grocery to env.primary("किराना सूची", "Grocery list"),
            ).forEach { (kind, label) ->
                FilterChip(
                    selected = tab == kind,
                    onClick = { tabName = kind.name },
                    label = { Text(label) },
                    modifier = Modifier.height(52.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        when (tab) {
            PlannerTab.Plan25 -> {
                val dayMeals = meals25.filter { it.day == plan25Day }.sortedBy { it.slot }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    BloomOutlinedButton(
                        text = env.primary("← पिछला दिन", "← Prev"),
                        onClick = { if (plan25Day > 1) { plan25Day -= 1; plan25OpenId = "" } },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    Text(
                        env.primary("दिन $plan25Day / 25", "Day $plan25Day of 25"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    BloomOutlinedButton(
                        text = env.primary("अगला दिन →", "Next →"),
                        onClick = { if (plan25Day < 25) { plan25Day += 1; plan25OpenId = "" } },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    (1..25).forEach { d ->
                        FilterChip(
                            selected = d == plan25Day,
                            onClick = { plan25Day = d; plan25OpenId = "" },
                            label = { Text("$d") },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                dayMeals.forEach { item ->
                    val open = plan25OpenId == item.id
                    val saveId = "recipe:${item.id}"
                    val isFav = saveId in savedIds
                    BloomCard(
                        color = if (open) MaterialTheme.colorScheme.surfaceContainerLow
                        else MaterialTheme.colorScheme.surfaceContainerLowest,
                        corner = 26,
                        onClick = { plan25OpenId = if (open) "" else item.id },
                    ) {
                        if (item.image.isNotBlank()) {
                            BloomMediaImage(
                                relativePath = item.image,
                                tier = MediaTier.Cdn,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                maxDimensionPx = 800,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(if (open) 1.55f else 2.1f)
                                    .clip(RoundedCornerShape(18.dp)),
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(item.meal, tone = PillTone.Apricot)
                            Text(
                                "${item.minutes} min · serves ${item.servings}" + if (isFav) " · ♥" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(item.title, style = MaterialTheme.typography.titleLarge)
                        if (open) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                env.primary("सामग्री", "Ingredients"),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(6.dp))
                            item.ingredients.forEach { ing ->
                                Text("•  $ing", style = MaterialTheme.typography.bodyLarge)
                            }
                            if (item.steps.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    env.primary("बनाने की विधि", "Method"),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Spacer(Modifier.height(6.dp))
                                item.steps.forEachIndexed { idx, step ->
                                    Text(
                                        "${idx + 1}. $step",
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(bottom = 6.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BloomOutlinedButton(
                                    text = if (isFav) env.primary("सहेजा गया ♥", "Saved ♥")
                                    else env.primary("पसंदीदा बनाएँ", "Save"),
                                    icon = MaaIcons.Bookmark,
                                    onClick = {
                                        env.scope.launch {
                                            if (isFav) env.dao.unsaveTopic(saveId)
                                            else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                ListenButton(
                                    onClick = {
                                        val spoken = item.title + ". " + item.steps.joinToString(" ")
                                        env.speak(spoken, spoken)
                                    },
                                    labelHindi = env.primary("सुनें", "Listen"),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            PlannerTab.Today17 -> {
                // Lane D: 17-day x 5-slot rotation (epochDay % 17).
                val rotation = rotationDayForEpochDay(LocalDate.now().toEpochDay())
                Text(
                    env.primary(
                        "17 दिनों का घूमता मेनू — नाश्ता, हल्का नाश्ता, दोपहर, हल्का नाश्ता, रात। किसी भोजन पर दबाकर पूरी विधि देखें।",
                        "A rotating 17-day menu — breakfast, snack, lunch, snack, dinner. Tap a meal for the full recipe.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                val slotLabels = listOf(
                    env.primary("नाश्ता", "Breakfast"),
                    env.primary("हल्का नाश्ता", "Morning snack"),
                    env.primary("दोपहर का भोजन", "Lunch"),
                    env.primary("हल्का नाश्ता", "Evening snack"),
                    env.primary("रात का भोजन", "Dinner"),
                )
                rotation.recipes.forEachIndexed { index, recipe ->
                    SectionRow(
                        titleHindi = slotLabels[index] + ": " +
                            env.primary(recipe.titleHi, recipe.titleEn),
                        subtitle = mealMetaLine(
                            env, recipe, ("recipe:" + recipe.id) in savedIds,
                        ),
                        icon = MaaIcons.Leaf,
                        tone = listOf(PillTone.Apricot, PillTone.Blush, PillTone.Sage)[index % 3],
                        cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        onClick = { env.openRecipe(recipe.id) },
                        onListen = { speakRecipe(env, recipe) },
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
            PlannerTab.Week -> {
                ControlLabel(env, "तिमाही चुनें", "Choose trimester")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        1 to env.primary("पहली", "1st"),
                        2 to env.primary("दूसरी", "2nd"),
                        3 to env.primary("तीसरी", "3rd"),
                    ).forEach { (value, label) ->
                        FilterChip(
                            selected = trimester == value,
                            onClick = { trimester = value; weekOpenKey = "" },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f).height(56.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                ControlLabel(env, "खान-पान", "Food choice")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        DietFilter.All to env.primary("सभी", "All"),
                        DietFilter.VegOnly to env.primary("शाकाहारी", "Veg"),
                        DietFilter.EggOk to env.primary("अंडा चलेगा", "Egg ok"),
                    ).forEach { (value, label) ->
                        FilterChip(
                            selected = dietFilter == value,
                            onClick = { dietName = value.name; weekOpenKey = "" },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f).height(56.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = lowCostOnly,
                        onClick = { lowCostOnly = !lowCostOnly; weekOpenKey = "" },
                        label = { Text(env.primary("कम खर्च वाले", "Low-cost only")) },
                        modifier = Modifier.weight(1f).height(56.dp),
                    )
                    MaaSecondaryButton(
                        textHindi = env.primary("अगला सप्ताह", "Next week"),
                        onClick = { weekOffset += 1; weekOpenKey = "" },
                        modifier = Modifier.weight(1f),
                        icon = MaaIcons.ChevronRight,
                    )
                }
                if (weekOffset != 0) {
                    Spacer(Modifier.height(8.dp))
                    BloomOutlinedButton(
                        text = env.primary("वापस इस सप्ताह पर", "Back to this week"),
                        onClick = { weekOffset = 0; weekOpenKey = "" },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    when {
                        weekOffset == 0 -> env.primary(
                            "इस सप्ताह की योजना — किसी भोजन पर दबाकर विधि देखें।",
                            "This week's plan — tap a meal to see how to make it.",
                        )
                        weekOffset == 1 -> env.primary(
                            "अगले सप्ताह की योजना — किसी भोजन पर दबाकर विधि देखें।",
                            "Next week's plan — tap a meal to see how to make it.",
                        )
                        else -> env.primary(
                            "आने वाले सप्ताह की योजना — किसी भोजन पर दबाकर विधि देखें।",
                            "A coming week's plan — tap a meal to see how to make it.",
                        )
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))

                plan.days.forEach { day ->
                    BloomCard(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        corner = 28,
                    ) {
                        Text(
                            env.primary("दिन ${day.dayIndex + 1}", "Day ${day.dayIndex + 1}"),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Spacer(Modifier.height(4.dp))
                        listOf(
                            MealKind.Breakfast to day.breakfast,
                            MealKind.Lunch to day.lunch,
                            MealKind.Dinner to day.dinner,
                        ).forEachIndexed { index, (kind, recipe) ->
                            val key = "d${day.dayIndex}:${recipe.id}"
                            val open = weekOpenKey == key
                            PlanMealRow(
                                env = env,
                                kind = kind,
                                recipe = recipe,
                                isFavourite = ("recipe:" + recipe.id) in savedIds,
                                open = open,
                                onToggleOpen = { weekOpenKey = if (open) "" else key },
                            )
                            if (open) {
                                RecipeDetail(
                                    env = env,
                                    recipe = recipe,
                                    isFavourite = ("recipe:" + recipe.id) in savedIds,
                                    onToggleFavourite = { toggleFavourite(recipe) },
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            if (index < 2) HorizontalDivider()
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            PlannerTab.All -> {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        MealKind.Breakfast to env.primary("नाश्ता", "Breakfast"),
                        MealKind.Lunch to env.primary("दोपहर", "Lunch"),
                        MealKind.Dinner to env.primary("रात", "Dinner"),
                        MealKind.Snack to env.primary("हल्का", "Snacks"),
                    ).forEach { (kind, label) ->
                        FilterChip(
                            selected = browseMeal == kind,
                            onClick = { mealName = kind.name; allOpenId = "" },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f).height(56.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = vegOnly,
                        onClick = { vegOnly = !vegOnly; allOpenId = "" },
                        label = { Text(env.primary("शाकाहारी", "Veg only")) },
                        modifier = Modifier.weight(1f).height(56.dp),
                    )
                    FilterChip(
                        selected = browseLowCost,
                        onClick = { browseLowCost = !browseLowCost; allOpenId = "" },
                        label = { Text(env.primary("कम खर्च", "Low-cost")) },
                        modifier = Modifier.weight(1f).height(56.dp),
                    )
                    FilterChip(
                        selected = favouritesOnly,
                        onClick = { favouritesOnly = !favouritesOnly; allOpenId = "" },
                        label = { Text(env.primary("पसंदीदा", "Favourites")) },
                        modifier = Modifier.weight(1f).height(56.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))

                val shown = recipesFor(browseMeal).filter { recipe ->
                    val meta = metaFor(recipe)
                    (!vegOnly || meta.diet == DietKind.Veg) &&
                        (!browseLowCost || meta.lowCost) &&
                        (!favouritesOnly || ("recipe:" + recipe.id) in savedIds)
                }
                if (shown.isEmpty()) {
                    Text(
                        if (favouritesOnly) env.primary(
                            "अभी कोई पसंदीदा भोजन नहीं है। किसी भोजन को खोलकर \"पसंदीदा बनाएँ\" दबाएँ।",
                            "No favourite meals yet. Open a meal and tap \"Save favourite\".",
                        ) else env.primary(
                            "इस छाँट में कोई भोजन नहीं मिला। कोई छाँट हटाकर देखें।",
                            "No meals match these filters. Try removing a filter.",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
                shown.forEachIndexed { index, recipe ->
                    val open = allOpenId == recipe.id
                    val isFavourite = ("recipe:" + recipe.id) in savedIds
                    SectionRow(
                        titleHindi = env.primary(recipe.titleHi, recipe.titleEn),
                        subtitle = mealMetaLine(env, recipe, isFavourite) +
                            " · " + env.primary(recipe.noteHi, recipe.noteEn),
                        icon = MaaIcons.Leaf,
                        tone = if (index % 2 == 0) PillTone.Sage else PillTone.Apricot,
                        cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        onClick = { allOpenId = if (open) "" else recipe.id },
                        onListen = { speakRecipe(env, recipe) },
                    )
                    if (open) {
                        RecipeDetail(
                            env = env,
                            recipe = recipe,
                            isFavourite = isFavourite,
                            onToggleFavourite = { toggleFavourite(recipe) },
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            PlannerTab.Grocery -> {
                val doneCount = groceries.count { checkedById[groceryItemId(it)] == true }
                Text(
                    env.primary(
                        "यह सूची ऊपर चुनी गई सप्ताह-योजना से अपने आप बनी है। योजना बदलनी हो तो \"इस सप्ताह\" में छाँट बदलें।",
                        "This list is built automatically from the week plan you chose. To change it, change the filters in \"This week\".",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    env.primary(
                        "${groceries.size} में से $doneCount हो गए",
                        "$doneCount of ${groceries.size} done",
                    ),
                    style = MaterialTheme.typography.titleLarge,
                )
                if (groceries.isNotEmpty() && doneCount == groceries.size) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        env.primary(
                            "सब सामान हो गया। अच्छा किया!",
                            "Everything is ticked off. Well done!",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(12.dp))
                groceries.forEach { item ->
                    val itemId = groceryItemId(item)
                    ChecklistRow(
                        labelHindi = item,
                        checked = checkedById[itemId] == true,
                        onCheckedChange = { checked ->
                            env.scope.launch {
                                env.dao.upsertChecklist(
                                    ChecklistState(itemId, checked, System.currentTimeMillis())
                                )
                            }
                        },
                        onListen = { env.speak(item, item) },
                        doneWord = env.primary("हो गया", "Done"),
                        pendingWord = env.primary("बाकी है", "Not yet"),
                    )
                }
                Text(
                    env.primary(
                        "निशान इसी फ़ोन में सहेजे जाते हैं। मात्रा अपने परिवार के हिसाब से घटाएँ-बढ़ाएँ।",
                        "Ticks are saved on this phone. Adjust quantities for your family size.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "यह सामान्य जानकारी है, आहार-योजना नहीं। शुगर, रक्तचाप या एलर्जी हो तो अपनी दाई या डॉक्टर से पूछें। अंडा, मांस और मछली हमेशा पूरी तरह पकाकर और गर्म खाएँ, और सब्ज़ियाँ धोकर इस्तेमाल करें।",
                "This is general information, not a diet plan. If you have blood-sugar, blood-pressure or allergy concerns, ask your midwife or doctor. Always cook eggs, meat and fish thoroughly, eat food hot, and wash vegetables before use.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun PlannerHeader(env: AppEnv) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth()) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Spacer(Modifier.weight(1f))
        BloomWordmark()
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(1.dp).padding(horizontal = 36.dp))
    }
    Spacer(Modifier.height(8.dp))
    Text(
        env.primary("साप्ताहिक भोजन योजना", "Weekly meal planner"),
        style = MaterialTheme.typography.displaySmall,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        env.primary(
            "घर के सादे भोजन, पसंदीदा और किराना सूची। फ़ोटो एक बार डाउनलोड, फिर ऑफ़लाइन।",
            "Simple home meals, favourites and a grocery list. Photos download once, then offline.",
        ),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun ControlLabel(env: AppEnv, hi: String, en: String) {
    Text(env.primary(hi, en), style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
}

private fun mealKindLabel(env: AppEnv, kind: MealKind): String = when (kind) {
    MealKind.Breakfast -> env.primary("नाश्ता", "Breakfast")
    MealKind.Lunch -> env.primary("दोपहर का भोजन", "Lunch")
    MealKind.Dinner -> env.primary("रात का भोजन", "Dinner")
    MealKind.Snack -> env.primary("हल्का नाश्ता", "Snack")
}

/** "25 min · serves 2 · Veg · Low-cost · Favourite" in the chosen language. */
private fun mealMetaLine(env: AppEnv, recipe: Recipe, isFavourite: Boolean): String {
    val meta = metaFor(recipe)
    val tags = mutableListOf(
        when (meta.diet) {
            DietKind.Veg -> env.primary("शाकाहारी", "Veg")
            DietKind.Egg -> env.primary("अंडा", "Egg")
            DietKind.NonVeg -> env.primary("मांसाहारी", "Non-veg")
        }
    )
    if (meta.lowCost) tags += env.primary("कम खर्च", "Low-cost")
    if (isFavourite) tags += env.primary("पसंदीदा", "Favourite")
    val timing = timingFor(recipe)
    return env.primary(
        "तैयारी ${timing.prepMinutes} + पकाना ${timing.cookMinutes} मिनट · ${recipe.serves} लोगों के लिए",
        "Prep ${timing.prepMinutes} + cook ${timing.cookMinutes} min · serves ${recipe.serves}",
    ) + " · " + tags.joinToString(" · ")
}

private fun speakRecipe(env: AppEnv, recipe: Recipe) {
    env.speak(
        recipe.titleHi + "। " + recipe.stepsHi,
        recipe.titleEn + ". " + recipe.stepsEn,
    )
}

/** One meal inside a day card: whole row expands, speaker stays separate. */
@Composable
private fun PlanMealRow(
    env: AppEnv,
    kind: MealKind,
    recipe: Recipe,
    isFavourite: Boolean,
    open: Boolean,
    onToggleOpen: () -> Unit,
) {
    val title = env.primary(recipe.titleHi, recipe.titleEn)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onToggleOpen)
            .semantics {
                contentDescription = mealKindLabel(env, kind) + ": " + title + ", " +
                    if (open) env.primary("विधि खुली है", "recipe open")
                    else env.primary("विधि देखने के लिए दबाएँ", "tap to see the recipe")
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(
            MaaIcons.Leaf,
            tone = when (kind) {
                MealKind.Breakfast -> PillTone.Apricot
                MealKind.Lunch -> PillTone.Sage
                MealKind.Dinner -> PillTone.Blush
                MealKind.Snack -> PillTone.Apricot
            },
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                mealKindLabel(env, kind),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                mealMetaLine(env, recipe, isFavourite),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        RowListenButton(
            onClick = { speakRecipe(env, recipe) },
            contentDescription = env.primary("सुनें: ", "Listen: ") + title,
        )
        Icon(
            MaaIcons.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Expanded recipe: ingredients, method, note, favourite + listen. */
@Composable
private fun RecipeDetail(
    env: AppEnv,
    recipe: Recipe,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
) {
    BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 24, contentPadding = PaddingValues(16.dp)) {
        Text(
            env.primary("सामग्री", "Ingredients"),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(6.dp))
        (if (env.hindi) recipe.ingredientsHi else recipe.ingredientsEn)
            .forEach { item ->
                Text("•  $item", style = MaterialTheme.typography.bodyLarge)
            }
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary("बनाने की विधि", "How to make it"),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(recipe.stepsHi, recipe.stepsEn),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(recipe.noteHi, recipe.noteEn),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomOutlinedButton(
                text = if (isFavourite) env.primary("पसंदीदा हटाएँ", "Remove favourite")
                else env.primary("पसंदीदा बनाएँ", "Save favourite"),
                onClick = onToggleFavourite,
                modifier = Modifier.weight(1f),
                icon = MaaIcons.Bookmark,
            )
            ListenButton(
                onClick = { speakRecipe(env, recipe) },
                modifier = Modifier.weight(1f),
                labelHindi = env.primary("सुनें", "Listen"),
            )
        }
        Spacer(Modifier.height(8.dp))
        BloomOutlinedButton(
            text = env.primary("पूरी विधि खोलें", "Open full recipe"),
            onClick = { env.openRecipe(recipe.id) },
            modifier = Modifier.fillMaxWidth(),
            icon = MaaIcons.ChevronRight,
        )
    }
}
