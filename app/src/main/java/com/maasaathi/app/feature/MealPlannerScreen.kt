package com.maasaathi.app.feature

import androidx.compose.foundation.clickable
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
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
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
 * Meal planner, three tabs: Today (today's menu, photo menu folded in
 * behind one door), This week (7-day plan with its grocery list as a
 * section underneath, so the list's controls sit with the list), and
 * All meals (browse). No content system was deleted in the merge:
 * saved meals still reuse SavedTopic ("recipe:<id>", photo-menu ids
 * included) and grocery ticks still reuse ChecklistState
 * ("grocery:<hash>"), so existing saves/ticks carry over unchanged.
 * Trimester is auto-only from the due date when known; the manual
 * choice exists only when there is no due date to derive it from.
 */

private enum class PlannerTab { Today, Week, All }

@Composable
fun MealPlannerScreen(env: AppEnv) {
    // Search deep link: a photo-menu title to open inside Today.
    val mealPreselect = remember { NavPreselect.mealQuery.also { NavPreselect.mealQuery = null } }
    var tabName by rememberSaveable { mutableStateOf(PlannerTab.Today.name) }
    // Legacy saved tab names from the 5-tab layout map onto the merge:
    // Plan25/Today17 -> Today (photo menu open for Plan25),
    // Grocery -> Week (grocery section open). Nothing is lost.
    var showPhotoMenu by rememberSaveable(key = "mealShowPhotoMenu") {
        mutableStateOf(tabName == "Plan25" || mealPreselect != null)
    }
    var showGrocery by rememberSaveable(key = "mealShowGrocery") {
        mutableStateOf(tabName == "Grocery")
    }
    val tab = when (tabName) {
        "Plan25", "Today17" -> PlannerTab.Today
        "Grocery" -> PlannerTab.Week
        else -> PlannerTab.entries.firstOrNull { it.name == tabName } ?: PlannerTab.Today
    }
    LaunchedEffect(mealPreselect) {
        if (mealPreselect != null) {
            tabName = PlannerTab.Today.name
            showPhotoMenu = true
        }
    }

    // Plan controls. Trimester defaults from the due date when known.
    val defaultTrimester = trimesterForDueDate(
        env.profile.dueDate?.toEpochDay(), LocalDate.now().toEpochDay(),
    ) ?: 1
    var trimesterChoice by rememberSaveable { mutableStateOf(defaultTrimester) }
    // Auto-only when the due date is known: a restored manual override
    // must not contradict her week or silently change plan + grocery.
    val trimester = if (env.profile.dueDate != null) defaultTrimester else trimesterChoice
    var dietName by rememberSaveable { mutableStateOf(DietFilter.All.name) }
    val dietFilter = DietFilter.entries.firstOrNull { it.name == dietName } ?: DietFilter.All
    var lowCostOnly by rememberSaveable { mutableStateOf(false) }
    var weekOffset by rememberSaveable { mutableStateOf(0) }
    var weekOpenKey by rememberSaveable { mutableStateOf("") }
    var showWeekControls by rememberSaveable { mutableStateOf(false) }

    // Browse controls.
    var mealName by rememberSaveable { mutableStateOf(MealKind.Breakfast.name) }
    val browseMeal = MealKind.entries.firstOrNull { it.name == mealName } ?: MealKind.Breakfast
    var vegOnly by rememberSaveable { mutableStateOf(false) }
    var browseLowCost by rememberSaveable { mutableStateOf(false) }
    var favouritesOnly by rememberSaveable { mutableStateOf(false) }
    var allOpenId by rememberSaveable { mutableStateOf("") }
    var showBrowseFilters by rememberSaveable { mutableStateOf(false) }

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
    LaunchedEffect(plan25Day, meals25, showPhotoMenu) {
        if (!showPhotoMenu || meals25.isEmpty()) return@LaunchedEffect
        val paths = meals25
            .filter { it.day == plan25Day || it.day == plan25Day + 1 }
            .sortedWith(compareBy({ it.day }, { it.slot }))
            .map { it.image }
        BloomMedia.prefetch(env.context, paths)
    }

    var preselectApplied by remember { mutableStateOf(false) }
    LaunchedEffect(meals25, mealPreselect) {
        if (!preselectApplied && mealPreselect != null && meals25.isNotEmpty()) {
            meals25.firstOrNull { it.title == mealPreselect }?.let { item ->
                plan25Day = item.day
                plan25OpenId = item.id
            }
            preselectApplied = true
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        PlannerHeader(env)

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                PlannerTab.Today to env.primary("आज", "Today"),
                PlannerTab.Week to env.primary("इस सप्ताह", "This week"),
                PlannerTab.All to env.primary("सभी भोजन", "All meals"),
            ).forEach { (kind, label) ->
                FilterChip(
                    selected = tab == kind,
                    onClick = { tabName = kind.name },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        when (tab) {
            PlannerTab.Today -> {
                // Today's menu, auto-chosen: just show the meals.
                val rotation = rotationDayForEpochDay(LocalDate.now().toEpochDay())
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
                        tone = PillTone.Neutral,
                        cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        onClick = { env.openRecipe(recipe.id) },
                        onListen = { speakRecipe(env, recipe) },
                    )
                    // No extra spacer: SectionRow adds its own 8dp gap.
                }
                Spacer(Modifier.height(8.dp))
                // Photo menu folded into Today behind one door: its
                // recipes, photos and saves are unchanged, they just
                // no longer compete as a separate tab/system.
                BloomOutlinedButton(
                    text = if (showPhotoMenu) env.primary("फ़ोटो मेनू छिपाएँ", "Hide photo menu")
                    else env.primary("फ़ोटो मेनू देखें", "See photo menu"),
                    onClick = { showPhotoMenu = !showPhotoMenu },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (showPhotoMenu) {
                    Spacer(Modifier.height(16.dp))
                    if (env.hindi) {
                        // Photo-menu titles/ingredients/steps have no Hindi
                        // text yet — label it instead of switching silently.
                        StatusPill(
                            env.primary("यह मेनू अभी अंग्रेज़ी में है", "This menu is in English for now"),
                            tone = PillTone.Apricot,
                        )
                        Spacer(Modifier.height(12.dp))
                    }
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
                    Spacer(Modifier.height(14.dp))
                    dayMeals.forEach { item ->
                        val open = plan25OpenId == item.id
                        val saveId = "recipe:${item.id}"
                        val isFav = saveId in savedIds
                        BloomCard(
                            color = if (open) MaterialTheme.colorScheme.surfaceContainerLow
                            else MaterialTheme.colorScheme.surfaceContainerLowest,
                            corner = 24,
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
                                        .aspectRatio(if (open) 1.55f else 2.6f)
                                        .clip(RoundedCornerShape(18.dp)),
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    when (item.meal) {
                                        "Breakfast" -> env.primary("नाश्ता", "Breakfast")
                                        "Lunch" -> env.primary("दोपहर का भोजन", "Lunch")
                                        "Dinner" -> env.primary("रात का भोजन", "Dinner")
                                        "Snack" -> env.primary("हल्का नाश्ता", "Snack")
                                        else -> item.meal
                                    },
                                    tone = PillTone.Apricot,
                                )
                                Text(
                                    env.primary(
                                        "${item.minutes} मिनट · ${item.servings} लोगों के लिए",
                                        "${item.minutes} min · serves ${item.servings}",
                                    ),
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
                                        text = if (isFav) env.primary("सहेजा गया", "Saved")
                                        else env.primary("सहेजें", "Save"),
                                        icon = MaaIcons.Bookmark,
                                        onClick = {
                                            env.scope.launch {
                                                if (isFav) env.dao.unsaveTopic(saveId)
                                                else env.dao.saveTopic(SavedTopic(saveId, System.currentTimeMillis()))
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    RowListenButton(
                                        onClick = {
                                            val spoken = item.title + ". " + item.steps.joinToString(" ")
                                            env.speak(spoken, spoken)
                                        },
                                        contentDescription = env.primary("सुनें", "Listen"),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
            PlannerTab.Week -> {
                // Trimester is auto-chosen from the due date; controls
                // wait behind one expander with the current choice shown.
                val trimesterLabel = when (trimester) {
                    1 -> env.primary("पहली तिमाही", "1st trimester")
                    2 -> env.primary("दूसरी तिमाही", "2nd trimester")
                    else -> env.primary("तीसरी तिमाही", "3rd trimester")
                }
                val dietLabel = when (dietFilter) {
                    DietFilter.All -> env.primary("सभी खाना", "All food")
                    DietFilter.VegOnly -> env.primary("शाकाहारी", "Veg")
                    DietFilter.EggOk -> env.primary("अंडा चलेगा", "Egg ok")
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        trimesterLabel + " · " + dietLabel +
                            if (lowCostOnly) env.primary(" · कम खर्च", " · Low-cost") else "",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    BloomOutlinedButton(
                        text = if (showWeekControls) env.primary("छिपाएँ", "Hide")
                        else env.primary("बदलें", "Change"),
                        onClick = { showWeekControls = !showWeekControls },
                    )
                }
                if (showWeekControls) {
                    Spacer(Modifier.height(12.dp))
                    // No trimester chips when the due date sets it.
                    if (env.profile.dueDate == null) {
                    ControlLabel(env, "तिमाही", "Trimester")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            1 to env.primary("पहली", "1st"),
                            2 to env.primary("दूसरी", "2nd"),
                            3 to env.primary("तीसरी", "3rd"),
                        ).forEach { (value, label) ->
                            FilterChip(
                                selected = trimester == value,
                                onClick = { trimesterChoice = value; weekOpenKey = "" },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    }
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
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    FilterChip(
                        selected = lowCostOnly,
                        onClick = { lowCostOnly = !lowCostOnly; weekOpenKey = "" },
                        label = { Text(env.primary("कम खर्च वाले", "Low-cost only")) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                if (weekOffset != 0) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (weekOffset == 1) env.primary("अगले सप्ताह की योजना", "Next week's plan")
                        else env.primary("आने वाले सप्ताह की योजना", "A coming week's plan"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.height(16.dp))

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
                if (weekOffset == 0) {
                    BloomOutlinedButton(
                        text = env.primary("अगला सप्ताह देखें", "See next week"),
                        onClick = { weekOffset += 1; weekOpenKey = "" },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    BloomOutlinedButton(
                        text = env.primary("वापस इस सप्ताह पर", "Back to this week"),
                        onClick = { weekOffset = 0; weekOpenKey = "" },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(8.dp))

                Spacer(Modifier.height(20.dp))
                // Grocery list as a section of the week it is built
                // from: same ticks, controls no longer on another tab.
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        env.primary("किराना सूची", "Grocery list"),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    BloomOutlinedButton(
                        text = if (showGrocery) env.primary("छिपाएँ", "Hide")
                        else env.primary("दिखाएँ", "Show"),
                        onClick = { showGrocery = !showGrocery },
                    )
                }
                if (showGrocery) {
                    Spacer(Modifier.height(12.dp))
                    val doneCount = groceries.count { checkedById[groceryItemId(it)] == true }
                    val groceryDietLabel = when (dietFilter) {
                        DietFilter.All -> env.primary("सभी खाना", "All food")
                        DietFilter.VegOnly -> env.primary("शाकाहारी", "Veg")
                        DietFilter.EggOk -> env.primary("अंडा चलेगा", "Egg ok")
                    }
                    Text(
                        (if (weekOffset == 0) env.primary(
                            "इस सप्ताह की योजना से",
                            "From this week's plan",
                        ) else env.primary(
                            "अगले सप्ताह की योजना से",
                            "From next week's plan",
                        )) + " · " + groceryDietLabel +
                            if (lowCostOnly) env.primary(" · कम खर्च", " · Low-cost") else "",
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
                    Spacer(Modifier.height(8.dp))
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
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BloomOutlinedButton(
                        text = if (showBrowseFilters) env.primary("फ़िल्टर छिपाएँ", "Hide filters")
                        else env.primary("फ़िल्टर", "Filters"),
                        onClick = { showBrowseFilters = !showBrowseFilters },
                    )
                    if (!showBrowseFilters && (vegOnly || browseLowCost || favouritesOnly)) {
                        Spacer(Modifier.width(12.dp))
                        StatusPill(env.primary("फ़िल्टर चालू", "Filter on"), tone = PillTone.Apricot)
                    }
                }
                if (showBrowseFilters) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = vegOnly,
                            onClick = { vegOnly = !vegOnly; allOpenId = "" },
                            label = { Text(env.primary("शाकाहारी", "Veg only")) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        )
                        FilterChip(
                            selected = browseLowCost,
                            onClick = { browseLowCost = !browseLowCost; allOpenId = "" },
                            label = { Text(env.primary("कम खर्च", "Low-cost")) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        )
                        FilterChip(
                            selected = favouritesOnly,
                            onClick = { favouritesOnly = !favouritesOnly; allOpenId = "" },
                            label = { Text(env.primary("सहेजे गए", "Saved")) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        )
                    }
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
                            "अभी कोई सहेजा भोजन नहीं है। किसी भोजन को खोलकर \"सहेजें\" दबाएँ।",
                            "No saved meals yet. Open a meal and tap \"Save\".",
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
                        subtitle = mealMetaLine(env, recipe, isFavourite),
                        icon = MaaIcons.Leaf,
                        tone = PillTone.Neutral,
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

        }

        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "अंडा, मांस, मछली पूरी तरह पकाएँ, सब्ज़ियाँ धोएँ; शुगर, रक्तचाप या एलर्जी हो तो डॉक्टर से पूछें।",
                "Cook eggs, meat and fish through, wash vegetables; ask your doctor about sugar, blood pressure or allergies.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun PlannerHeader(env: AppEnv) {
    Spacer(Modifier.height(8.dp))
    BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
    Spacer(Modifier.height(4.dp))
    Text(
        env.primary("भोजन", "Meals"),
        style = MaterialTheme.typography.headlineMedium,
    )
    Spacer(Modifier.height(12.dp))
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

/** "25 min · Veg" (+ "Saved") in the chosen language. Total time is the
 *  decision-relevant number; serves/low-cost live on the recipe. */
private fun mealMetaLine(env: AppEnv, recipe: Recipe, isFavourite: Boolean): String {
    val meta = metaFor(recipe)
    val timing = timingFor(recipe)
    val total = timing.prepMinutes + timing.cookMinutes
    val diet = when (meta.diet) {
        DietKind.Veg -> env.primary("शाकाहारी", "Veg")
        DietKind.Egg -> env.primary("अंडा", "Egg")
        DietKind.NonVeg -> env.primary("मांसाहारी", "Non-veg")
    }
    return env.primary("$total मिनट", "$total min") + " · " + diet +
        if (isFavourite) env.primary(" · सहेजा गया", " · Saved") else ""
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
            tone = PillTone.Neutral,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            // Kind + meta on one eyebrow line; title carries the row.
            Text(
                mealKindLabel(env, kind) + " · " +
                    mealMetaLine(env, recipe, isFavourite),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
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
                text = if (isFavourite) env.primary("सहेजा गया", "Saved")
                else env.primary("सहेजें", "Save"),
                onClick = onToggleFavourite,
                modifier = Modifier.weight(1f),
                icon = MaaIcons.Bookmark,
            )
            RowListenButton(
                onClick = { speakRecipe(env, recipe) },
                contentDescription = env.primary("सुनें", "Listen"),
            )
        }
    }
}
