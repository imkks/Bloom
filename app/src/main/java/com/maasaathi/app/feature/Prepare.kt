package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.hospitalBagTemplateByKey
import com.maasaathi.app.content.hospitalBagTemplates
import com.maasaathi.app.data.BirthPlanStatus
import com.maasaathi.app.data.Contact
import com.maasaathi.app.data.HospitalBagItem
import com.maasaathi.app.data.HospitalBagKind
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.PlanField
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomCircleIconButton
import com.maasaathi.app.ui.components.BloomHeaderHelpPill
import com.maasaathi.app.ui.components.BloomMenuAvatarButton
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomProgressDots
import com.maasaathi.app.ui.components.BloomReadinessArc
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.CallRow
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.ReselectScrollEffect
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.components.bloomClickable
import com.maasaathi.app.ui.theme.BloomRadii
import com.maasaathi.app.ui.theme.BloomSerifFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

val PLAN_FIELDS = listOf(
    "facility" to ("प्रसव के लिए अस्पताल" to "Hospital for the birth"),
    "backup_facility" to ("दूसरा विकल्प" to "Backup hospital or clinic"),
    "transport" to ("वाहन और चालक" to "Vehicle and driver"),
    "backup_transport" to ("दूसरा वाहन विकल्प" to "Backup transport"),
    "companion" to ("जन्म साथी" to "Birth partner"),
    "decision_maker" to ("फ़ैसला लेने वाला व्यक्ति" to "Decision-maker"),
    "money" to ("पैसे कहाँ रखे हैं" to "Where money is kept"),
    "blood_donor" to ("ख़ून देने वाला व्यक्ति" to "Blood donor")
)

val CONTACT_ROLES = listOf(
    "asha" to ("दाई या डॉक्टर" to "Midwife or doctor"),
    "family" to ("जन्म साथी / परिवार" to "Birth partner / family"),
    "facility" to ("अस्पताल या क्लीनिक" to "Hospital or clinic"),
    "ambulance" to ("एम्बुलेंस / आपातकालीन" to "Ambulance / emergency"),
    "driver" to ("वाहन चालक" to "Driver"),
    "donor" to ("ख़ून देने वाला" to "Blood donor")
)

/**
 * Prepare — Stitch Elevated readiness studio:
 *  - Semi-circular BloomReadinessArc hero with Playfair count and
 *    interactive All / To do / Done segmented filter
 *  - Elevated Hospital Bag progress card with real linear bar, item chips,
 *    and "Continue packing →" rosewood pill
 *  - Birth Plan editorial card + Getting There grouped cards honoring the filter
 *  - Phone numbers + warm "For your birth partner" quote card.
 * Paused/loss remains strictly fenced behind "show everything".
 */
@Composable
fun PrepareScreen(env: AppEnv) {
    val plan by env.dao.planFields().collectAsState(initial = emptyList())
    val planMap = plan.associate { it.key to it.value }
    val contacts by env.dao.contacts().collectAsState(initial = emptyList())
    val contactMap = contacts.associateBy { it.role }
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val bagItems by env.hospitalBagDao.items().collectAsState(initial = emptyList())
    val birthPlanSelections by env.birthPlanDao.selections().collectAsState(initial = emptyList())
    var showEverything by rememberSaveable { mutableStateOf(false) }
    var readinessFilter by rememberSaveable { mutableStateOf("all") } // all | todo | done
    var showMenuSheet by rememberSaveable { mutableStateOf(false) }
    var editingFieldKey by rememberSaveable { mutableStateOf("") }
    var editingContactRole by rememberSaveable { mutableStateOf("") }
    var showRolePicker by rememberSaveable { mutableStateOf(false) }

    if (showMenuSheet) {
        BloomMenuSheet(env = env, onDismiss = { showMenuSheet = false })
    }
    if (editingFieldKey.isNotEmpty()) {
        val pair = PLAN_FIELDS.firstOrNull { it.first == editingFieldKey }
        if (pair != null) {
            PrepareFieldBottomSheet(
                env = env,
                fieldKey = pair.first,
                labelHi = pair.second.first,
                labelEn = pair.second.second,
                initialValue = planMap[pair.first].orEmpty(),
                onDismiss = { editingFieldKey = "" },
            )
        }
    }
    if (editingContactRole.isNotEmpty()) {
        val pair = CONTACT_ROLES.firstOrNull { it.first == editingContactRole }
        if (pair != null) {
            PrepareContactBottomSheet(
                env = env,
                role = pair.first,
                labelHi = pair.second.first,
                labelEn = pair.second.second,
                existing = contactMap[pair.first],
                onDismiss = { editingContactRole = "" },
            )
        }
    }
    val fenced = lifecycleOf(env.profile) == Lifecycle.PAUSED && !showEverything

    val legacyBagTotal = BAG_GROUPS.sumOf { it.second.size }
    val legacyBagDone = checklist.count { it.itemId.startsWith("bag_") && it.done }
    val bagTotal = if (bagItems.isNotEmpty()) bagItems.size else legacyBagTotal
    val bagDone = if (bagItems.isNotEmpty()) bagItems.count { it.packed } else legacyBagDone
    val bagPct = if (bagTotal > 0) ((bagDone * 100) / bagTotal).coerceIn(0, 100) else 0
    val birthPlanChosen = birthPlanSelections.count { it.status != BirthPlanStatus.SKIP }
    val planDone = PLAN_FIELDS.count { planMap[it.first]?.isNotBlank() == true }
    val bagReadyDone = when {
        bagItems.isEmpty() -> legacyBagDone.coerceAtMost(legacyBagTotal)
        bagDone >= bagTotal -> legacyBagTotal
        else -> (bagDone * legacyBagTotal / bagTotal).coerceAtMost(legacyBagTotal - 1)
    }
    val readyTotal = PLAN_FIELDS.size + legacyBagTotal + 1
    val readyDone = planDone + bagReadyDone + if (birthPlanChosen > 0) 1 else 0
    val todoCount = (readyTotal - readyDone).coerceAtLeast(0)
    val currentWeek = env.profile.dueDate?.let { PregnancyMath.weekForDisplay(it, LocalDate.now()) }

    val groups = listOf(
        Triple("where", env.primary("कहाँ", "Birth place & care"), listOf("facility", "backup_facility")),
        Triple("who", env.primary("कौन", "Support & contacts"), listOf("companion", "decision_maker", "blood_donor")),
        Triple("getting", env.primary("वहाँ कैसे पहुँचें", "Getting there safely"), listOf("transport", "backup_transport", "money")),
    )
    val scheme = MaterialTheme.colorScheme

    MaaScaffold(
        selected = MaaDestination.Prepare,
        onDestinationSelected = { dest ->
            env.navigate(
                when (dest) {
                    MaaDestination.Today -> Route.Today
                    MaaDestination.Learn -> Route.Learn
                    MaaDestination.Care -> Route.Care
                    MaaDestination.Prepare -> Route.Prepare
                }
            )
        },
        onGetHelp = { env.navigate(Route.Danger) },
        hindi = env.hindi,
    ) { padding ->
        val scrollState = rememberScrollState()
        ReselectScrollEffect(env.reselectTick, scrollState)
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(scrollState).padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BloomMenuAvatarButton(
                    name = env.profile.name,
                    contentDescription = env.primary("मेनू और सेटिंग", "Menu and settings"),
                    onClick = { showMenuSheet = true },
                )
                Text(
                    env.primary("तैयारी", "Prepare"),
                    fontFamily = BloomSerifFamily,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                )
                BloomHeaderHelpPill(
                    hindi = env.hindi,
                    onClick = { env.navigate(Route.Danger) },
                )
            }

            if (fenced) {
                Spacer(Modifier.height(16.dp))
                QuietRow(
                    title = env.primary("निजी डायरी", "Private journal"),
                    subtitle = env.primary("केवल इस फ़ोन पर", "Only on this phone"),
                    icon = MaaIcons.Journal,
                    onClick = { env.navigate(Route.Journal) },
                )
                QuietRow(
                    title = env.primary("उबार और तुरंत मदद", "Recovery and urgent help"),
                    subtitle = env.primary(
                        "अधिक ख़ून, बुख़ार, तेज़ दर्द या चक्कर में तुरंत चिकित्सक से मिलें",
                        "Get medical care right away for heavy bleeding, fever, strong pain, or faintness",
                    ),
                    icon = MaaIcons.Warning,
                    onClick = { env.navigate(Route.Danger) },
                )
                QuietRow(
                    title = env.primary("यात्रा के विकल्प", "Journey options"),
                    icon = MaaIcons.Leaf,
                    onClick = { env.navigate(Route.Lifecycle) },
                    showDivider = false,
                )
                Spacer(Modifier.height(16.dp))
                BloomOutlinedButton(
                    text = env.primary("सब कुछ दिखाएँ", "Show everything"),
                    onClick = { showEverything = true },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                return@Column
            }
            Spacer(Modifier.height(12.dp))

            // Hero Readiness Arc card (Stitch Prepare Elevated)
            BloomCard(corner = 28) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BloomReadinessArc(
                        done = readyDone,
                        total = readyTotal,
                        width = 228.dp,
                        height = 122.dp,
                        contentDescription = env.primary(
                            "$readyTotal में से $readyDone तैयार",
                            "$readyDone of $readyTotal ready",
                        ),
                        centerContent = {
                            Text(
                                env.primary(
                                    "$readyTotal में से $readyDone तैयार",
                                    "$readyDone of $readyTotal ready",
                                ),
                                fontFamily = BloomSerifFamily,
                                style = MaterialTheme.typography.headlineSmall,
                            )
                        },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (currentWeek != null) {
                            env.primary(
                                "सप्ताह $currentWeek के लिए अच्छी गति — कोई जल्दी नहीं",
                                "Right on pace for Week $currentWeek — no rush",
                            )
                        } else {
                            env.primary(
                                "अपनी गति से एक-एक कदम पूरा करें",
                                "Take each step gently at your own pace",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))

                    // Segmented filter: All | To do | Done
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(BloomRadii.pill),
                        color = scheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, scheme.outlineVariant),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(4.dp)) {
                            listOf(
                                Triple("all", "सभी ($readyTotal)", "All ($readyTotal)"),
                                Triple("todo", "बाकी ($todoCount)", "To do ($todoCount)"),
                                Triple("done", "हो गए ($readyDone)", "Done ($readyDone)"),
                            ).forEach { (key, hi, en) ->
                                val active = readinessFilter == key
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .bloomClickable { readinessFilter = key },
                                    shape = RoundedCornerShape(BloomRadii.pill),
                                    color = if (active) scheme.primary else Color.Transparent,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            env.primary(hi, en),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) scheme.onPrimary else scheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            // Hospital Bag elevated progress card (Stitch Prepare Elevated)
            val previewChips = remember(bagItems) {
                bagItems.sortedByDescending { it.packed }.take(3)
            }
            if (readinessFilter == "all" || (readinessFilter == "done" && bagDone >= bagTotal && bagTotal > 0) || (readinessFilter == "todo" && bagDone < bagTotal)) {
                BloomCard(
                    color = scheme.surfaceContainerLow,
                    corner = 26,
                    onClick = { env.navigate(Route.HospitalBag) },
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconBadge(MaaIcons.Bag, tone = PillTone.Blush)
                        Column(Modifier.weight(1f)) {
                            Text(
                                env.primary(
                                    "अस्पताल का बैग · $bagDone/$bagTotal पैक ($bagPct%)",
                                    "Hospital bag · $bagDone of $bagTotal packed ($bagPct%)",
                                ),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(BloomRadii.pill))
                            .background(scheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(bagPct / 100f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(BloomRadii.pill))
                                .background(scheme.primary)
                        )
                    }
                    if (previewChips.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            previewChips.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(BloomRadii.pill),
                                    color = scheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, scheme.outlineVariant),
                                ) {
                                    Text(
                                        item.label + if (item.packed) " ✓" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (item.packed) scheme.secondary else scheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    MaaPrimaryButton(
                        textHindi = if (bagDone == 0) env.primary("बैग पैक करना शुरू करें →", "Start packing →")
                        else env.primary("पैकिंग जारी रखें →", "Continue packing →"),
                        onClick = { env.navigate(Route.HospitalBag) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            // Birth plan card
            if (readinessFilter == "all" || (readinessFilter == "done" && birthPlanChosen > 0) || (readinessFilter == "todo" && birthPlanChosen == 0)) {
                BloomCard(
                    color = scheme.primaryContainer.copy(alpha = 0.5f),
                    corner = 24,
                    onClick = { env.navigate(Route.BirthPlan) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(MaaIcons.Journal, tone = PillTone.Blush)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                env.primary("जन्म योजना", "Birth preferences"),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                if (birthPlanChosen > 0) env.primary(
                                    "$birthPlanChosen इच्छाएँ चुनीं",
                                    "$birthPlanChosen wishes chosen",
                                ) else env.primary(
                                    "माहौल, दर्द में राहत, स्तनपान",
                                    "Room, pain relief, feeding",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            if (birthPlanChosen > 0) env.primary("देखें →", "Open →")
                            else env.primary("शुरू करें →", "Start →"),
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.primary,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            QuietRow(
                title = env.primary("आपातकालीन कार्ड", "Emergency card"),
                subtitle = env.primary("अस्पताल, रक्त समूह, फ़ोन", "Hospital, blood group, call"),
                icon = MaaIcons.Warning,
                onClick = { env.navigate(Route.EmergencyCard) },
            )
            QuietRow(
                title = env.primary("काम व ख़रीदारी", "To-dos & shopping"),
                subtitle = env.primary("साप्ताहिक काम और शिशु सामान", "Weekly tasks and baby essentials"),
                icon = MaaIcons.Prepare,
                onClick = { env.navigate(Route.Lists) },
                showDivider = false,
            )
            Spacer(Modifier.height(20.dp))

            // Compact grouped checklist rows — tapping any row opens PrepareFieldBottomSheet!
            groups.forEach { (_, groupTitle, keys) ->
                val allFields = PLAN_FIELDS.filter { it.first in keys }
                val groupDone = allFields.count { planMap[it.first]?.isNotBlank() == true }
                val visibleFields = when (readinessFilter) {
                    "done" -> allFields.filter { planMap[it.first]?.isNotBlank() == true }
                    "todo" -> allFields.filter { planMap[it.first].isNullOrBlank() }
                    else -> allFields
                }
                if (visibleFields.isEmpty()) return@forEach
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(groupTitle, style = MaterialTheme.typography.titleSmall)
                    Text(
                        env.primary("$groupDone/${allFields.size}", "$groupDone of ${allFields.size}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = scheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                ) {
                    Column {
                        visibleFields.forEachIndexed { idx, (key, labels) ->
                            val savedValue = planMap[key].orEmpty()
                            val isDone = savedValue.isNotBlank()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .bloomClickable { editingFieldKey = key }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(22.dp),
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    color = if (isDone) scheme.secondary else Color.Transparent,
                                    border = if (isDone) null else BorderStroke(1.5.dp, scheme.outline),
                                ) {
                                    if (isDone) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                MaaIcons.Check,
                                                contentDescription = null,
                                                tint = scheme.onSecondary,
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        env.primary(labels.first, labels.second),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                    if (isDone) {
                                        Text(
                                            savedValue,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                if (isDone) {
                                    StatusPill(env.primary("तैयार", "Ready"), tone = PillTone.Sage)
                                } else {
                                    Text(
                                        env.primary("जोड़ें →", "Add →"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.primary,
                                    )
                                }
                            }
                            if (idx < visibleFields.lastIndex) {
                                androidx.compose.material3.HorizontalDivider(
                                    color = scheme.outlineVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Compact Phone Numbers section — tapping opens PrepareContactBottomSheet!
            SectionHeader(env.primary("फ़ोन नंबर", "Phone numbers"))
            val visibleRoles = CONTACT_ROLES.filter { (role, _) ->
                val saved = contactMap[role]
                saved?.name?.isNotBlank() == true || saved?.phone?.isNotBlank() == true
            }
            val emptyRoles = CONTACT_ROLES.filter { it !in visibleRoles }
            if (visibleRoles.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = scheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                ) {
                    Column {
                        visibleRoles.forEachIndexed { idx, (role, labels) ->
                            val saved = contactMap[role]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .bloomClickable { editingContactRole = role }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        env.primary(labels.first, labels.second),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        listOfNotNull(
                                            saved?.name?.takeIf { it.isNotBlank() },
                                            saved?.phone?.takeIf { it.isNotBlank() },
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                                if (!saved?.phone.isNullOrBlank()) {
                                    Surface(
                                        modifier = Modifier.bloomClickable { env.call(saved!!.phone) },
                                        shape = RoundedCornerShape(BloomRadii.pill),
                                        color = if (role == "family") scheme.secondaryContainer else scheme.primaryContainer,
                                        contentColor = if (role == "family") scheme.onSecondaryContainer else scheme.onPrimaryContainer,
                                    ) {
                                        Text(
                                            env.primary("फ़ोन", "Call"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                            if (idx < visibleRoles.lastIndex) {
                                androidx.compose.material3.HorizontalDivider(
                                    color = scheme.outlineVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            if (emptyRoles.isNotEmpty()) {
                if (!showRolePicker) {
                    BloomOutlinedButton(
                        text = env.primary("+ फ़ोन नंबर जोड़ें", "+ Add a phone number"),
                        onClick = { showRolePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Text(
                        env.primary("यह नंबर किसका है?", "Whose number is this?"),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    emptyRoles.forEach { (role, labels) ->
                        QuietRow(
                            title = env.primary(labels.first, labels.second),
                            icon = MaaIcons.Partner,
                            onClick = {
                                showRolePicker = false
                                editingContactRole = role
                            },
                            showDivider = false,
                        )
                    }
                    TextButton(
                        onClick = { showRolePicker = false },
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) { Text(env.primary("रद्द करें", "Cancel")) }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Warm "For your birth partner" card
            Spacer(Modifier.height(14.dp))
            BloomCard(
                color = scheme.primaryContainer.copy(alpha = 0.42f),
                corner = 24,
            ) {
                Text(
                    env.primary("आपके जन्म साथी के लिए", "For your birth partner"),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    env.primary(
                        "अस्पताल का पता, क्लीनिक फ़ोन और तेज़ रास्ता अपने फ़ोन में सहेजें ताकि उस दिन सब शांत रहे।",
                        "Save the hospital address, clinic phone, and fastest route so the day stays calm.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))
                BloomOutlinedButton(
                    text = env.primary("जन्म सारांश साझा करें", "Share birth summary"),
                    icon = MaaIcons.Partner,
                    onClick = { env.navigate(Route.Partner) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

val BAG_GROUPS: List<Pair<Pair<String, String>, List<Pair<String, Pair<String, String>>>>> = listOf(
    ("आपके लिए" to "For you") to listOf(
        "bag_m_clothes" to ("साफ़ कपड़े (2 जोड़ी)" to "Clean clothes (2 sets)"),
        "bag_m_pad" to ("सैनिटरी पैड / साफ़ कपड़ा" to "Sanitary pads / clean cloth"),
        "bag_m_soap" to ("साबुन, तौलिया, कंघी" to "Soap, towel, comb"),
        "bag_m_food" to ("हल्का खाना और पानी की बोतल" to "Light food and water bottle")
    ),
    ("शिशु के लिए" to "For the baby") to listOf(
        "bag_b_clothes" to ("शिशु के नरम कपड़े" to "Soft baby clothes"),
        "bag_b_wrap" to ("शिशु को लपेटने का साफ़ कपड़ा" to "Clean cloth to wrap the baby"),
        "bag_b_cap" to ("टोपी और मोज़े" to "Cap and socks")
    ),
    ("काग़ज़ात" to "Documents") to listOf(
        "bag_d_mcp" to ("गर्भावस्था नोट्स" to "Pregnancy notes"),
        "bag_d_reports" to ("रिपोर्टें और अल्ट्रासाउंड" to "Reports and ultrasound"),
        "bag_d_id" to ("पहचान पत्र" to "Identity card"),
        "bag_d_money" to ("पैसे" to "Money")
    ),
    ("जन्म साथी के लिए" to "For your birth partner") to listOf(
        "bag_c_phone" to ("फ़ोन और चार्जर" to "Phone and charger"),
        "bag_c_food" to ("खाना-पानी" to "Food and water")
    )
)

/**
 * Multi-Bag Hospital Packing Studio (Room-backed, 4 bags, 65 original suggested
 * items + custom additions + Must-have / Optional tag + Unpacked filter).
 */
@Composable
fun HospitalBagScreen(env: AppEnv) {
    val allItems by env.hospitalBagDao.items().collectAsState(initial = emptyList())
    var selectedBag by rememberSaveable { mutableStateOf(HospitalBagKind.MUM) }
    var unpackedOnly by rememberSaveable { mutableStateOf(false) }
    var showSuggested by rememberSaveable { mutableStateOf(false) }
    var customLabel by rememberSaveable { mutableStateOf("") }
    val snackbarHost = remember { SnackbarHostState() }
    val screenScope = rememberCoroutineScope()

    val bagItems = allItems.filter { it.bag == selectedBag }
    val visibleItems = if (unpackedOnly) bagItems.filter { !it.packed } else bagItems
    val totalPacked = allItems.count { it.packed }
    val totalAll = allItems.size
    val section = hospitalBagTemplates.first { it.bag == selectedBag }
    val existingKeys = allItems.mapNotNull { it.templateKey }.toSet()

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(env.primary("अस्पताल का बैग", "Hospital bag"), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            if (totalAll > 0) env.primary(
                "कुल $totalAll में से $totalPacked सामान पैक हो गया",
                "$totalPacked of $totalAll total items packed",
            ) else env.primary(
                "माँ · शिशु · साथी · काग़ज़ात",
                "Mum · Baby · Partner · Documents",
            ),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(12.dp))

        // 4-bag selector chips
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            hospitalBagTemplates.forEach { sec ->
                val count = allItems.count { it.bag == sec.bag }
                val done = allItems.count { it.bag == sec.bag && it.packed }
                FilterChip(
                    selected = selectedBag == sec.bag,
                    onClick = { selectedBag = sec.bag },
                    label = {
                        Text(
                            env.primary(sec.titleHi, sec.titleEn) +
                                if (count > 0) " ($done/$count)" else "",
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        // Quick actions row: Add all essentials for this bag / Browse suggested / Unpacked filter
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomOutlinedButton(
                text = if (showSuggested) env.primary("मेरा बैग देखें", "Show my bag")
                else env.primary("और विचार (${section.items.size})", "More ideas (${section.items.size})"),
                onClick = { showSuggested = !showSuggested },
                modifier = Modifier.weight(1f),
            )
            FilterChip(
                selected = unpackedOnly,
                onClick = { unpackedOnly = !unpackedOnly },
                label = { Text(env.primary("सिर्फ़ बाकी", "Unpacked")) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
        Spacer(Modifier.height(14.dp))

        if (showSuggested) {
            val missingAll = section.items.filter { it.key !in existingKeys }
            if (missingAll.isNotEmpty()) {
                MaaPrimaryButton(
                    textHindi = env.primary(
                        "इस बैग के सभी ज़रूरी सामान जोड़ें (${missingAll.count { !it.optional }})",
                        "Add all essentials for this bag (${missingAll.count { !it.optional }})",
                    ),
                    icon = MaaIcons.Bag,
                    onClick = {
                        val essentials = missingAll.filter { !it.optional }
                        val baseOrder = (bagItems.maxOfOrNull { it.sortOrder } ?: -1) + 1
                        val now = System.currentTimeMillis()
                        env.scope.launch {
                            essentials.forEachIndexed { i, tpl ->
                                env.hospitalBagDao.insert(
                                    HospitalBagItem(
                                        bag = tpl.bag,
                                        templateKey = tpl.key,
                                        label = env.primary(tpl.labelHi, tpl.labelEn),
                                        packed = false,
                                        optional = tpl.optional,
                                        sortOrder = baseOrder + i,
                                        createdEpochMs = now,
                                    )
                                )
                            }
                        }
                        showSuggested = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
            }
            section.items.forEach { tpl ->
                val added = tpl.key in existingKeys
                BloomCard(corner = 24) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(env.primary(tpl.labelHi, tpl.labelEn), style = MaterialTheme.typography.bodyLarge)
                            if (tpl.optional) {
                                Text(
                                    env.primary("वैकल्पिक", "Optional"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        if (added) {
                            StatusPill(env.primary("जुड़ा", "Added"), tone = PillTone.Sage)
                        } else {
                            BloomOutlinedButton(
                                text = env.primary("+ जोड़ें", "+ Add"),
                                onClick = {
                                    env.scope.launch {
                                        env.hospitalBagDao.insert(
                                            HospitalBagItem(
                                                bag = tpl.bag,
                                                templateKey = tpl.key,
                                                label = env.primary(tpl.labelHi, tpl.labelEn),
                                                packed = false,
                                                optional = tpl.optional,
                                                sortOrder = (bagItems.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                                                createdEpochMs = System.currentTimeMillis(),
                                            )
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        } else {
            if (totalAll == 0) {
                val allEssentials = hospitalBagTemplates.flatMap { it.items }
                    .filter { !it.optional && it.key !in existingKeys }
                MaaPrimaryButton(
                    textHindi = env.primary(
                        "सभी बैग के ज़रूरी सामान जोड़ें (${allEssentials.size})",
                        "Add essentials — all bags (${allEssentials.size})",
                    ),
                    icon = MaaIcons.Bag,
                    onClick = {
                        val now = System.currentTimeMillis()
                        env.scope.launch {
                            allEssentials.forEachIndexed { i, tpl ->
                                env.hospitalBagDao.insert(
                                    HospitalBagItem(
                                        bag = tpl.bag,
                                        templateKey = tpl.key,
                                        label = env.primary(tpl.labelHi, tpl.labelEn),
                                        packed = false,
                                        optional = tpl.optional,
                                        sortOrder = i,
                                        createdEpochMs = now,
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
            }
            // Add custom item
            OutlinedTextField(
                value = customLabel,
                onValueChange = { customLabel = it },
                label = { Text(env.primary("अपना सामान जोड़ें", "Add your own item")) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                TextButton(
                    enabled = customLabel.isNotBlank(),
                    onClick = {
                        val txt = customLabel.trim()
                        if (txt.isNotEmpty()) {
                            env.scope.launch {
                                env.hospitalBagDao.insert(
                                    HospitalBagItem(
                                        bag = selectedBag,
                                        templateKey = null,
                                        label = txt,
                                        packed = false,
                                        optional = false,
                                        sortOrder = (bagItems.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                                        createdEpochMs = System.currentTimeMillis(),
                                    )
                                )
                            }
                            customLabel = ""
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(env.primary("+ बैग में जोड़ें", "+ Add to bag")) }
            }
            Spacer(Modifier.height(10.dp))

            if (bagItems.isEmpty()) {
                BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                    Text(
                        env.primary("इस बैग में अभी कोई सामान नहीं है", "This bag is empty so far"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (totalAll > 0) {
                    Spacer(Modifier.height(12.dp))
                    MaaPrimaryButton(
                        textHindi = env.primary("सुझाए ज़रूरी सामान भरें", "Load suggested essentials"),
                        icon = MaaIcons.Bag,
                        onClick = {
                            val essentials = section.items.filter { !it.optional }
                            val now = System.currentTimeMillis()
                            env.scope.launch {
                                essentials.forEachIndexed { i, tpl ->
                                    env.hospitalBagDao.insert(
                                        HospitalBagItem(
                                            bag = tpl.bag,
                                            templateKey = tpl.key,
                                            label = env.primary(tpl.labelHi, tpl.labelEn),
                                            packed = false,
                                            optional = tpl.optional,
                                            sortOrder = i,
                                            createdEpochMs = now,
                                        )
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    }
                }
            } else {
                visibleItems.forEach { item ->
                    val tpl = hospitalBagTemplateByKey(item.templateKey)
                    val displayLabel = if (tpl != null) env.primary(tpl.labelHi, tpl.labelEn) else item.label
                    // No outer card: ChecklistRow is already a surface.
                    // Remove trails word-only below it (no trailing slot
                    // in ChecklistRow; beside it the label would crush).
                    ChecklistRow(
                        labelHindi = displayLabel + if (item.optional)
                            " (" + env.primary("वैकल्पिक", "optional") + ")" else "",
                        checked = item.packed,
                        onCheckedChange = { packed ->
                            env.scope.launch { env.hospitalBagDao.update(item.copy(packed = packed)) }
                        },
                        onListen = { env.speak(displayLabel, displayLabel) },
                        showDivider = false,
                        doneWord = env.primary("पैक", "Packed"),
                        pendingWord = env.primary("बाकी", "To pack"),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        val removeLabel = env.primary("हटाएँ", "Remove")
                        TextButton(
                            onClick = {
                                val removed = item
                                val removedLabel = displayLabel
                                screenScope.launch {
                                    env.hospitalBagDao.delete(removed)
                                    showUndoSnackbar(
                                        snackbarHost,
                                        env.primary(
                                            "हटाया गया: $removedLabel",
                                            "Removed: $removedLabel",
                                        ),
                                        env.primary("वापस लाएँ", "Undo"),
                                    ) {
                                        env.hospitalBagDao.insert(
                                            removed.copy(id = 0),
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics { contentDescription = "$removeLabel: $displayLabel" },
                        ) { Text(removeLabel) }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        Spacer(Modifier.height(28.dp))
    }
    SnackbarHost(
        hostState = snackbarHost,
        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
    )
    }
}

@Composable
fun EmergencyCardScreen(env: AppEnv) {
    val contacts by env.dao.contacts().collectAsState(initial = emptyList())
    val plan by env.dao.planFields().collectAsState(initial = emptyList())
    val planMap = plan.associate { it.key to it.value }
    val due = env.profile.dueDate
    val week = due?.let { PregnancyMath.weekForDisplay(it, LocalDate.now()) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("आपातकालीन कार्ड", "Emergency card"), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        EmergencyLine(env, "नाम", "Name", env.profile.name.ifBlank { "—" })
        EmergencyLine(env, "गर्भावस्था का सप्ताह", "Pregnancy week", week?.toString() ?: "—")
        EmergencyLine(env, "संभावित प्रसव तारीख़", "Estimated due date", due?.let { env.fmtDate(it) } ?: "—")
        EmergencyLine(env, "रक्त समूह", "Blood group", env.profile.bloodGroup.ifBlank { env.primary("पता नहीं", "Not known") })
        EmergencyLine(env, "प्रसव का अस्पताल", "Hospital for the birth", planMap["facility"]?.ifBlank { null } ?: env.profile.facilityName.ifBlank { "—" })
        EmergencyLine(env, "वाहन", "Transport", planMap["transport"]?.ifBlank { null } ?: "—")
        EmergencyLine(env, "जन्म साथी", "Birth partner", planMap["companion"]?.ifBlank { null } ?: "—")
        Spacer(Modifier.height(16.dp))
        // Call is the primary action: ambulance first, then the saved
        // emergency number, then midwife/doctor. Warning signs demote.
        val ambulance = contacts.firstOrNull { it.role == "ambulance" && it.phone.isNotBlank() }
        val midwife = contacts.firstOrNull { it.role == "asha" && it.phone.isNotBlank() }
        val callTarget: Pair<String, String>? = when {
            ambulance != null ->
                env.primary("एम्बुलेंस को फ़ोन करें", "Call ambulance") to ambulance.phone
            env.profile.emergencyNumber.isNotBlank() ->
                env.primary("आपातकालीन नंबर पर फ़ोन करें", "Call emergency number") to
                    env.profile.emergencyNumber
            midwife != null ->
                env.primary("दाई या डॉक्टर को फ़ोन करें", "Call midwife or doctor") to midwife.phone
            else -> null
        }
        if (callTarget != null) {
            MaaPrimaryButton(
                textHindi = callTarget.first + " · " + callTarget.second,
                onClick = { env.call(callTarget.second) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
        } else {
            // No number saved anywhere: one clear next step, not just
            // warning signs. Phone numbers live on the Prepare screen.
            MaaPrimaryButton(
                textHindi = env.primary("आपातकालीन नंबर जोड़ें", "Add an emergency number"),
                onClick = { env.navigatePush(Route.Prepare) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                env.primary(
                    "नंबर जोड़ते ही यहाँ एक टैप में फ़ोन होगा।",
                    "Once a number is saved, calling is one tap from here.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
        CONTACT_ROLES.forEach { (role, labels) ->
            val c = contacts.firstOrNull { it.role == role }
            if (c != null && c.phone.isNotBlank() && c.phone != callTarget?.second) {
                CallRow(
                    labelHindi = env.primary(labels.first, labels.second),
                    numberText = listOf(c.name, c.phone).filter { it.isNotBlank() }.joinToString(" · "),
                    urgent = role == "ambulance",
                    callWord = env.primary("फ़ोन करें", "Call"),
                    sagePill = role == "family",
                    onClick = { env.call(c.phone) },
                )
                Spacer(Modifier.height(12.dp))
            }
        }
        BloomOutlinedButton(
            text = env.primary("खतरे के लक्षण देखें", "See warning signs"),
            onClick = { env.navigate(Route.Danger) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun EmergencyLine(env: AppEnv, hi: String, en: String, value: String) {
    SectionRow(titleHindi = env.primary(hi, en), subtitle = value)
}
