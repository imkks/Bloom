package com.maasaathi.app.feature

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.LIST_KIND_SHOP
import com.maasaathi.app.content.LIST_KIND_TODO
import com.maasaathi.app.content.ListTemplate
import com.maasaathi.app.content.listProgress
import com.maasaathi.app.content.missingTemplateItems
import com.maasaathi.app.content.shoppingCategories
import com.maasaathi.app.content.shoppingCategoryItemByKey
import com.maasaathi.app.content.templateItemFor
import com.maasaathi.app.content.templatesForKind
import com.maasaathi.app.content.weeklyTodoItems
import com.maasaathi.app.content.weeklyTodosForWeek
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.UserListItem
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomProgressDots
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.EmptyState
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * To-do + shopping lists: the user's own persistent lists, with
 * ready-made templates she can add from. Everything stays on this
 * phone; the shopping list is only a list — nothing is bought, ordered
 * or linked from here.
 *
 * Integration note: uses `env.listsDao`, which the coordinator adds to
 * AppEnv (with the Room entity/DAO registration and v1 -> v2
 * migration). Until then this file does not compile standalone.
 */

/** Delete-undo snackbar shared by Lists, Hospital Bag and Birth Plan:
 *  shows [message] with an Undo action; runs [onUndo] only if tapped. */
internal suspend fun showUndoSnackbar(
    host: SnackbarHostState, message: String, undoLabel: String,
    onUndo: suspend () -> Unit,
) {
    val result = host.showSnackbar(
        message = message, actionLabel = undoLabel,
        duration = SnackbarDuration.Long, withDismissAction = true,
    )
    if (result == SnackbarResult.ActionPerformed) onUndo()
}

@Composable
private fun ListsHeader(env: AppEnv) {
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth()) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Spacer(Modifier.weight(1f))
        BloomWordmark()
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(1.dp).padding(horizontal = 36.dp))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        env.primary("मेरी सूचियाँ", "My lists"),
        style = MaterialTheme.typography.headlineMedium,
    )
    Spacer(Modifier.height(12.dp))
}

@Composable
fun ListsScreen(env: AppEnv) {
    var kind by rememberSaveable { mutableStateOf(LIST_KIND_TODO) }
    var draft by rememberSaveable { mutableStateOf("") }
    val itemsFlow = remember(kind) { env.listsDao.items(kind) }
    val items by itemsFlow.collectAsState(initial = emptyList())
    val snackbarHost = remember { SnackbarHostState() }
    val screenScope = rememberCoroutineScope()

    val doneCount = items.count { it.done }
    val totalCount = items.size
    val shopping = kind == LIST_KIND_SHOP
    val doneWord = if (shopping) env.primary("ले लिया", "Bought")
    else env.primary("हो गया", "Done")
    val pendingWord = env.primary("अभी नहीं", "Not yet")

    fun nextSortOrder(): Int = (items.maxOfOrNull { it.sortOrder } ?: -1) + 1

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        ListsHeader(env)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = kind == LIST_KIND_TODO,
                onClick = { kind = LIST_KIND_TODO },
                label = { Text(env.primary("करने के काम", "To-do")) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            )
            FilterChip(
                selected = kind == LIST_KIND_SHOP,
                onClick = { kind = LIST_KIND_SHOP },
                label = { Text(env.primary("ख़रीदारी", "Shopping")) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            )
        }
        Spacer(Modifier.height(16.dp))

        // Progress in words first; dots are only a support, never the
        // only signal.
        if (totalCount > 0) {
            val progressText = if (shopping) {
                env.primary(
                    "$totalCount में से $doneCount सामान ले लिया",
                    "$doneCount of $totalCount bought",
                )
            } else {
                env.primary(
                    "$totalCount में से $doneCount काम हो गया",
                    "$doneCount of $totalCount done",
                )
            }
            Row(
                Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    progressText,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                StatusPill(
                    text = "${(listProgress(doneCount, totalCount) * 100).toInt()}%",
                    tone = if (doneCount == totalCount) PillTone.Sage else PillTone.Neutral,
                )
            }
            if (totalCount <= 24) {
                Spacer(Modifier.height(8.dp))
                BloomProgressDots(
                    done = doneCount, total = totalCount,
                    modifier = Modifier.fillMaxWidth().height(24.dp),
                    contentDescription = progressText,
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        // Add your own item.
        OutlinedTextField(
            value = draft, onValueChange = { draft = it },
            label = {
                Text(
                    if (shopping) env.primary("सामान का नाम लिखें", "Write the item name")
                    else env.primary("अपना काम लिखें", "Write your task")
                )
            },
            singleLine = true, shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सूची में जोड़ें", "Add to list"),
            icon = MaaIcons.Prepare,
            enabled = draft.isNotBlank(),
            onClick = {
                val title = draft.trim()
                if (title.isNotEmpty()) {
                    val item = UserListItem(
                        kind = kind,
                        templateKey = null,
                        title = title,
                        done = false,
                        createdEpochMs = System.currentTimeMillis(),
                        sortOrder = nextSortOrder(),
                    )
                    draft = ""
                    env.scope.launch { env.listsDao.insert(item) }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))

        if (items.isEmpty()) {
            EmptyState(
                titleHindi = if (shopping)
                    env.primary("ख़रीदारी सूची खाली है", "Your shopping list is empty")
                else env.primary("कामों की सूची खाली है", "Your to-do list is empty"),
                messageHindi = env.primary(
                    "ऊपर जोड़ें, या नीचे से शुरू करें।",
                    "Add above, or start below.",
                ),
            )
        } else {
            items.forEach { item ->
                val templateItem = templateItemFor(item.templateKey)
                    ?: shoppingCategoryItemByKey(item.templateKey)
                val weeklyTodo = item.templateKey?.let { key ->
                    weeklyTodoItems.firstOrNull { it.key == key }
                }
                val label = when {
                    templateItem != null -> env.primary(templateItem.labelHi, templateItem.labelEn)
                    weeklyTodo != null -> env.primary(weeklyTodo.labelHi, weeklyTodo.labelEn)
                    else -> item.title.ifBlank { env.primary("बिना नाम का सामान", "Unnamed item") }
                }
                ChecklistRow(
                    labelHindi = label,
                    labelEnglish = when {
                        templateItem != null -> env.secondary(templateItem.labelHi, templateItem.labelEn)
                        weeklyTodo != null -> env.secondary(weeklyTodo.labelHi, weeklyTodo.labelEn)
                        else -> ""
                    },
                    checked = item.done,
                    onCheckedChange = { checked ->
                        env.scope.launch {
                            env.listsDao.update(item.copy(done = checked))
                        }
                    },
                    onListen = {
                        when {
                            templateItem != null -> env.speak(templateItem.labelHi, templateItem.labelEn)
                            weeklyTodo != null -> env.speak(weeklyTodo.labelHi, weeklyTodo.labelEn)
                            else -> env.speak(item.title, item.title)
                        }
                    },
                    showDivider = false,
                    doneWord = doneWord,
                    pendingWord = pendingWord,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    val deleteLabel = env.primary("हटाएँ", "Delete")
                    TextButton(
                        onClick = {
                            val removed = item
                            val removedLabel = label
                            screenScope.launch {
                                env.listsDao.delete(removed)
                                showUndoSnackbar(
                                    snackbarHost,
                                    env.primary(
                                        "हटाया गया: $removedLabel",
                                        "Removed: $removedLabel",
                                    ),
                                    env.primary("वापस लाएँ", "Undo"),
                                ) { env.listsDao.insert(removed.copy(id = 0)) }
                            }
                        },
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "$deleteLabel: $label" },
                    ) {
                        Text(deleteLabel)
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        Spacer(Modifier.height(12.dp))
        val existingKeys = items.mapNotNull { it.templateKey }
        val existingSet = existingKeys.toSet()

        // This week only, auto-rolled — no week stepper to browse.
        // One tap adds the week's tasks; true auto-insert is unsafe
        // without a dismissed-marker (deleted tasks would resurrect).
        if (!shopping && env.profile.dueDate == null) {
            // No saved date: no invented week. The list above still works.
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    env.primary(
                        "साप्ताहिक काम के लिए तारीख़ दर्ज करें",
                        "Add your date for weekly tasks",
                    ),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    env.primary(
                        "तारीख़ डालते ही इस सप्ताह के काम यहाँ दिखेंगे।",
                        "Once your date is saved, this week's tasks appear here.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("तारीख़ दर्ज करें", "Add your date"),
                    icon = MaaIcons.Calendar,
                    onClick = { env.navigate(Route.Settings) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(16.dp))
        } else if (!shopping) {
            val due = env.profile.dueDate!!
            val currentWeek = PregnancyMath.contentWeek(due, LocalDate.now()).coerceIn(4, 40)
            val weekItems = weeklyTodosForWeek(currentWeek)
            val missingWeek = weekItems.filter { it.key !in existingSet }
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    env.primary("इस सप्ताह · सप्ताह $currentWeek", "This week · Week $currentWeek"),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(8.dp))
                weekItems.forEach { wt ->
                    val added = wt.key in existingSet
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "• " + env.primary(wt.labelHi, wt.labelEn),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        if (added) {
                            StatusPill(env.primary("जुड़ा", "Added"), tone = PillTone.Sage)
                        } else {
                            TextButton(
                                onClick = {
                                    env.scope.launch {
                                        env.listsDao.insert(
                                            UserListItem(
                                                kind = LIST_KIND_TODO,
                                                templateKey = wt.key,
                                                title = "",
                                                done = false,
                                                createdEpochMs = System.currentTimeMillis(),
                                                sortOrder = nextSortOrder(),
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) { Text(env.primary("+ जोड़ें", "+ Add")) }
                        }
                    }
                }
                if (missingWeek.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    MaaSecondaryButton(
                        textHindi = env.primary(
                            "इस सप्ताह के काम जोड़ें (${missingWeek.size})",
                            "Add this week's tasks (${missingWeek.size})",
                        ),
                        icon = MaaIcons.Prepare,
                        onClick = {
                            val base = nextSortOrder()
                            val now = System.currentTimeMillis()
                            env.scope.launch {
                                env.listsDao.insertAll(
                                    missingWeek.mapIndexed { i, wt ->
                                        UserListItem(
                                            kind = LIST_KIND_TODO,
                                            templateKey = wt.key,
                                            title = "",
                                            done = false,
                                            createdEpochMs = now,
                                            sortOrder = base + i,
                                        )
                                    }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        } else {
            // Baby essentials: one tap adds all; category browsing demoted
            // behind the expander below.
            val allEssentials = shoppingCategories.flatMap { it.items }
            val missingEssentials = allEssentials.filter { it.key !in existingSet }
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    env.primary("शिशु का ज़रूरी सामान", "Baby essentials"),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    env.primary(
                        "${allEssentials.size} में से ${allEssentials.size - missingEssentials.size} जुड़ा",
                        "${allEssentials.size - missingEssentials.size} of ${allEssentials.size} added",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                MaaSecondaryButton(
                    textHindi = if (missingEssentials.isNotEmpty()) env.primary(
                        "ज़रूरी सामान जोड़ें (${missingEssentials.size})",
                        "Add baby essentials (${missingEssentials.size})",
                    ) else env.primary("सब जुड़ चुका है", "All essentials added"),
                    icon = MaaIcons.Bag,
                    enabled = missingEssentials.isNotEmpty(),
                    onClick = {
                        val base = nextSortOrder()
                        val now = System.currentTimeMillis()
                        env.scope.launch {
                            env.listsDao.insertAll(
                                missingEssentials.mapIndexed { i, item ->
                                    UserListItem(
                                        kind = LIST_KIND_SHOP,
                                        templateKey = item.key,
                                        title = "",
                                        done = false,
                                        createdEpochMs = now,
                                        sortOrder = base + i,
                                    )
                                }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        // Categories + templates live behind one expander.
        var showMore by rememberSaveable { mutableStateOf(false) }
        TextButton(
            onClick = { showMore = !showMore },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(
                if (showMore) env.primary("अतिरिक्त सूचियाँ छिपाएँ", "Hide extra lists")
                else env.primary("और सूचियाँ", "More lists"),
            )
        }
        if (showMore) {
            Spacer(Modifier.height(8.dp))
            if (shopping) {
                var shopCatKey by rememberSaveable { mutableStateOf(shoppingCategories.first().key) }
                Text(
                    env.primary("श्रेणी के अनुसार", "By category"),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    shoppingCategories.forEach { cat ->
                        FilterChip(
                            selected = shopCatKey == cat.key,
                            onClick = { shopCatKey = cat.key },
                            label = { Text(env.primary(cat.titleHi, cat.titleEn)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                val activeCat = shoppingCategories.firstOrNull { it.key == shopCatKey }
                    ?: shoppingCategories.first()
                val missingCatItems = activeCat.items.filter { it.key !in existingSet }
                BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            env.primary(activeCat.titleHi, activeCat.titleEn),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        if (missingCatItems.isNotEmpty()) {
                            BloomOutlinedButton(
                                text = env.primary(
                                    "सब जोड़ें (${missingCatItems.size})",
                                    "Add all (${missingCatItems.size})",
                                ),
                                onClick = {
                                    val base = nextSortOrder()
                                    val now = System.currentTimeMillis()
                                    env.scope.launch {
                                        env.listsDao.insertAll(
                                            missingCatItems.mapIndexed { i, item ->
                                                UserListItem(
                                                    kind = LIST_KIND_SHOP,
                                                    templateKey = item.key,
                                                    title = "",
                                                    done = false,
                                                    createdEpochMs = now,
                                                    sortOrder = base + i,
                                                )
                                            }
                                        )
                                    }
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    activeCat.items.forEach { item ->
                        val added = item.key in existingSet
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "• " + env.primary(item.labelHi, item.labelEn),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                            if (added) {
                                StatusPill(env.primary("जुड़ा", "Added"), tone = PillTone.Sage)
                            } else {
                                TextButton(
                                    onClick = {
                                        env.scope.launch {
                                            env.listsDao.insert(
                                                UserListItem(
                                                    kind = LIST_KIND_SHOP,
                                                    templateKey = item.key,
                                                    title = "",
                                                    done = false,
                                                    createdEpochMs = System.currentTimeMillis(),
                                                    sortOrder = nextSortOrder(),
                                                )
                                            )
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) { Text("+") }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            templatesForKind(kind).forEach { template ->
                TemplateCard(
                    env = env,
                    template = template,
                    missingCount = missingTemplateItems(existingKeys, template).size,
                    cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    onAdd = {
                        val missing = missingTemplateItems(existingKeys, template)
                        if (missing.isNotEmpty()) {
                            val base = nextSortOrder()
                            val now = System.currentTimeMillis()
                            val rows = missing.mapIndexed { i, templateItem ->
                                UserListItem(
                                    kind = template.kind,
                                    templateKey = templateItem.key,
                                    title = "",
                                    done = false,
                                    createdEpochMs = now,
                                    sortOrder = base + i,
                                )
                            }
                            env.scope.launch { env.listsDao.insertAll(rows) }
                        }
                    },
                )
                Spacer(Modifier.height(14.dp))
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            env.primary(
                "सिर्फ़ सुझाव — काम का न हो तो हटाएँ।",
                "Suggestions only — delete what does not apply.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }
    SnackbarHost(
        hostState = snackbarHost,
        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
    )
    }
}

@Composable
private fun TemplateCard(
    env: AppEnv,
    template: ListTemplate,
    missingCount: Int,
    cardColor: androidx.compose.ui.graphics.Color,
    onAdd: () -> Unit,
) {
    BloomCard(color = cardColor, corner = 24) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                env.primary(template.titleHi, template.titleEn),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            StatusPill(
                text = env.primary(
                    "${template.items.size} सामान",
                    "${template.items.size} items",
                ),
                tone = PillTone.Blush,
            )
        }
        Spacer(Modifier.height(10.dp))
        template.items.forEach { templateItem ->
            Text(
                "•  " + env.primary(templateItem.labelHi, templateItem.labelEn),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(16.dp))
        if (missingCount > 0) {
            MaaSecondaryButton(
                textHindi = env.primary(
                    "$missingCount सामान जोड़ें",
                    "Add $missingCount items",
                ),
                icon = MaaIcons.Bag,
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            MaaSecondaryButton(
                textHindi = env.primary("सब जुड़ चुका है", "All items added"),
                icon = MaaIcons.Check,
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
