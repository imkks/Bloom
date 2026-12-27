package com.maasaathi.app.feature

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomProgressDots
import com.maasaathi.app.ui.components.BloomReadinessRing
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.CallRow
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.HubSettingsButton
import com.maasaathi.app.ui.components.QuietRow
import com.maasaathi.app.ui.components.ReselectScrollEffect
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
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
 * Prepare — readiness ring with one next step, birth plan and bag as
 * tappable count cards, then getting-there plan and phone numbers behind
 * progressive disclosure (first unfinished group open, rest one tap).
 * Paused/loss is fenced behind a user-paced "show everything".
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
    var expandedGroup by rememberSaveable { mutableStateOf("") }
    var expandedRole by rememberSaveable { mutableStateOf("") }
    val fenced = lifecycleOf(env.profile) == Lifecycle.PAUSED && !showEverything

    val legacyBagTotal = BAG_GROUPS.sumOf { it.second.size }
    val legacyBagDone = checklist.count { it.itemId.startsWith("bag_") && it.done }
    val bagTotal = if (bagItems.isNotEmpty()) bagItems.size else legacyBagTotal
    val bagDone = if (bagItems.isNotEmpty()) bagItems.count { it.packed } else legacyBagDone
    val birthPlanChosen = birthPlanSelections.count { it.status != BirthPlanStatus.SKIP }
    val planDone = PLAN_FIELDS.count { planMap[it.first]?.isNotBlank() == true }
    val readyTotal = PLAN_FIELDS.size + bagTotal + 1 // +1 for birth plan started
    val readyDone = planDone + bagDone + if (birthPlanChosen > 0) 1 else 0

    val groups = listOf(
        Triple("where", env.primary("कहाँ", "Where"), listOf("facility", "backup_facility")),
        Triple("who", env.primary("कौन", "Who"), listOf("companion", "decision_maker", "blood_donor")),
        Triple("getting", env.primary("वहाँ कैसे पहुँचें", "Getting there"), listOf("transport", "backup_transport", "money")),
    )
    val firstOpenGroup = groups.firstOrNull { (_, _, keys) ->
        keys.any { planMap[it].isNullOrBlank() }
    }?.first ?: ""
    val openGroup = if (expandedGroup.isEmpty()) firstOpenGroup else expandedGroup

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
        val hubScope = rememberCoroutineScope()
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(scrollState).padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    env.primary("तैयारी", "Prepare"),
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.weight(1f),
                )
                HubSettingsButton(env.hindi) { env.navigate(Route.Settings) }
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
            Spacer(Modifier.height(18.dp))

            // Readiness: ring, count, one next step that acts.
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 32) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BloomReadinessRing(
                        done = readyDone, total = readyTotal, size = 124.dp,
                        readyWord = env.primary("तैयार", "ready"),
                        contentDescription = env.primary(
                            "$readyTotal में से $readyDone तैयार",
                            "$readyDone of $readyTotal ready",
                        ),
                    )
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary(
                                "$readyTotal में से $readyDone तैयार",
                                "$readyDone of $readyTotal ready",
                            ),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            env.primary("अगला कदम नीचे है", "Next step below"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                val nextStep: Pair<String, () -> Unit> = when {
                    planMap["facility"].isNullOrBlank() ->
                        env.primary("अपना अस्पताल लिखें", "Add your hospital") to
                            {
                                expandedGroup = "where"
                                hubScope.launch {
                                    scrollState.animateScrollTo(scrollState.maxValue)
                                }
                            }
                    birthPlanChosen == 0 ->
                        env.primary("जन्म योजना बनाएँ", "Build your birth plan") to
                            { env.navigate(Route.BirthPlan) }
                    bagDone < bagTotal ->
                        env.primary("बैग पैक करें ($bagDone/$bagTotal)", "Pack the bag ($bagDone/$bagTotal)") to
                            { env.navigate(Route.HospitalBag) }
                    planDone < PLAN_FIELDS.size ->
                        env.primary(
                            "योजना पूरी करें ($planDone/${PLAN_FIELDS.size})",
                            "Finish the plan ($planDone/${PLAN_FIELDS.size})",
                        ) to
                            {
                                expandedGroup = firstOpenGroup
                                hubScope.launch {
                                    scrollState.animateScrollTo(scrollState.maxValue)
                                }
                            }
                    else ->
                        env.primary("आपातकालीन कार्ड देखें", "See emergency card") to
                            { env.navigate(Route.EmergencyCard) }
                }
                MaaPrimaryButton(
                    textHindi = nextStep.first,
                    icon = MaaIcons.Prepare,
                    onClick = nextStep.second,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(14.dp))

            // Birth plan: the card is the button, count is the words.
            BloomCard(
                color = MaterialTheme.colorScheme.primaryContainer, corner = 28,
                onClick = { env.navigate(Route.BirthPlan) },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(MaaIcons.Journal, tone = PillTone.Blush)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("जन्म योजना", "Birth plan"),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            if (birthPlanChosen > 0) env.primary(
                                "$birthPlanChosen इच्छाएँ चुनीं",
                                "$birthPlanChosen wishes chosen",
                            ) else env.primary(
                                "माहौल, दर्द में राहत, स्तनपान",
                                "Room, pain relief, feeding",
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        MaaIcons.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            // Hospital bag: packed count large, dots, one tap in.
            BloomCard(
                color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28,
                onClick = { env.navigate(Route.HospitalBag) },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("अस्पताल का बैग", "Hospital bag"),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            env.primary(
                                "$bagTotal में से $bagDone पैक",
                                "$bagDone of $bagTotal packed",
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconBadge(MaaIcons.Bag, tone = PillTone.Neutral)
                }
                if (bagTotal in 1..24) {
                    Spacer(Modifier.height(12.dp))
                    BloomProgressDots(
                        done = bagDone, total = bagTotal,
                        modifier = Modifier.fillMaxWidth().height(24.dp),
                        contentDescription = env.primary(
                            "$bagTotal में से $bagDone सामान तैयार",
                            "$bagDone of $bagTotal packed",
                        ),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            QuietRow(
                title = env.primary("आपातकालीन कार्ड", "Emergency card"),
                subtitle = env.primary(
                    "अस्पताल, रक्त समूह, फ़ोन",
                    "Hospital, blood group, call",
                ),
                icon = MaaIcons.Warning,
                onClick = { env.navigate(Route.EmergencyCard) },
            )
            QuietRow(
                title = env.primary("काम व ख़रीदारी", "To-dos & shopping"),
                subtitle = env.primary("साप्ताहिक काम और शिशु सामान", "Weekly tasks and baby essentials"),
                icon = MaaIcons.Prepare,
                onClick = { env.navigate(Route.Lists) },
            )
            QuietRow(
                title = env.primary("साथी का पन्ना", "Partner page"),
                subtitle = env.primary("साथी क्या कर सकता है", "What your partner can do"),
                icon = MaaIcons.Partner,
                onClick = { env.navigate(Route.Partner) },
            )
            QuietRow(
                title = env.primary("आपकी यात्रा", "Your journey"),
                subtitle = env.primary(
                    "शिशु आ गया, विराम, या बदलाव",
                    "Baby arrived, a pause, or a change",
                ),
                icon = MaaIcons.Leaf,
                onClick = { env.navigate(Route.Lifecycle) },
                showDivider = false,
            )
            Spacer(Modifier.height(22.dp))

            // Getting there: one group open, the rest header + count.
            SectionHeader(env.primary("सुरक्षित पहुँच", "Getting there safely"))
            groups.forEach { (groupKey, groupTitle, keys) ->
                val fields = PLAN_FIELDS.filter { it.first in keys }
                val groupDone = fields.count { planMap[it.first]?.isNotBlank() == true }
                val isOpen = openGroup == groupKey
                Surface(
                    onClick = { expandedGroup = if (isOpen) "none" else groupKey },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            groupTitle,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "$groupDone/${fields.size}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            if (isOpen) MaaIcons.ChevronDown else MaaIcons.ChevronRight,
                            contentDescription = if (isOpen) {
                                env.primary("बंद करें", "Collapse")
                            } else {
                                env.primary("खोलें", "Expand")
                            },
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (isOpen) {
                    BloomCard(corner = 24) {
                        fields.forEachIndexed { index, (key, labels) ->
                            var value by rememberSaveable(key) { mutableStateOf(planMap[key] ?: "") }
                            if (value.isEmpty() && !planMap[key].isNullOrEmpty()) value = planMap[key]!!
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    env.primary(labels.first, labels.second),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                StatusPill(
                                    text = if (planMap[key]?.isNotBlank() == true)
                                        env.primary("तैयार", "Ready") else env.primary("अभी नहीं", "Not yet"),
                                    tone = if (planMap[key]?.isNotBlank() == true) PillTone.Sage else PillTone.Neutral,
                                )
                            }
                            FormField(env, labels.first, labels.second, value) { value = it }
                            TextButton(
                                onClick = {
                                    env.scope.launch { env.dao.upsertPlanField(PlanField(key, value.trim())) }
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(env.primary("सहेजें", "Save"))
                            }
                            if (index < fields.lastIndex) Spacer(Modifier.height(14.dp))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(12.dp))

            // Phone numbers: one row per person, call in place, edit on tap.
            SectionHeader(env.primary("फ़ोन नंबर", "Phone numbers"))
            Text(
                env.primary(
                    "नंबर केवल इस फ़ोन में रहते हैं।",
                    "Numbers stay only on this phone.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            CONTACT_ROLES.forEach { (role, labels) ->
                var name by rememberSaveable("name-$role") { mutableStateOf(contactMap[role]?.name ?: "") }
                var phone by rememberSaveable("phone-$role") { mutableStateOf(contactMap[role]?.phone ?: "") }
                if (name.isEmpty()) contactMap[role]?.name?.takeIf { it.isNotEmpty() }?.let { name = it }
                if (phone.isEmpty()) contactMap[role]?.phone?.takeIf { it.isNotEmpty() }?.let { phone = it }
                val isOpen = expandedRole == role
                BloomCard(corner = 24) {
                    Surface(
                        onClick = { expandedRole = if (isOpen) "" else role },
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    env.primary(labels.first, labels.second),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    listOf(name, phone).filter { it.isNotBlank() }
                                        .joinToString(" · ")
                                        .ifBlank { env.primary("नंबर जोड़ें", "Add number") },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                if (isOpen) MaaIcons.ChevronDown else MaaIcons.ChevronRight,
                                contentDescription = if (isOpen) {
                                    env.primary("बंद करें", "Collapse")
                                } else {
                                    env.primary("खोलें", "Expand")
                                },
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    if (phone.isNotBlank()) {
                        CallRow(
                            labelHindi = env.primary(labels.first, labels.second),
                            numberText = phone,
                            callWord = env.primary("फ़ोन करें", "Call"),
                            sagePill = role == "family",
                            onClick = { env.call(phone) },
                            showDivider = false,
                        )
                    }
                    if (isOpen) {
                        FormField(env, "नाम", "Name", name) { name = it }
                        FormField(env, "फ़ोन नंबर", "Phone number", phone, numeric = true) { phone = it }
                        TextButton(
                            onClick = {
                                env.scope.launch { env.dao.upsertContact(Contact(role, name.trim(), phone.trim())) }
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(env.primary("नंबर सहेजें", "Save number"))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(8.dp))
            OfflineLine(
                text = env.primary(
                    "आपके रिकॉर्ड इसी फ़ोन में रहते हैं। चित्र एक बार डाउनलोड होते हैं, फिर ऑफ़लाइन चलते हैं।",
                    "Your records stay on this phone. Illustrations download once, then work offline.",
                ),
            )
            Spacer(Modifier.height(20.dp))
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
    var customOptional by rememberSaveable { mutableStateOf(false) }

    val bagItems = allItems.filter { it.bag == selectedBag }
    val visibleItems = if (unpackedOnly) bagItems.filter { !it.packed } else bagItems
    val totalPacked = allItems.count { it.packed }
    val totalAll = allItems.size
    val section = hospitalBagTemplates.first { it.bag == selectedBag }
    val existingKeys = allItems.mapNotNull { it.templateKey }.toSet()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(env.primary("अस्पताल का बैग", "Hospital bag"), style = MaterialTheme.typography.displaySmall)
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
        Spacer(Modifier.height(14.dp))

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
                else env.primary("सुझाए सामान (${section.items.size})", "Suggested (${section.items.size})"),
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
                BloomCard(corner = 22) {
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
                            StatusPill(env.primary("जुड़ा ✓", "Added ✓"), tone = PillTone.Sage)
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
                Checkbox(checked = customOptional, onCheckedChange = { customOptional = it })
                Text(env.primary("वैकल्पिक सामान", "Mark as optional"), style = MaterialTheme.typography.bodyMedium)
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
                                        optional = customOptional,
                                        sortOrder = (bagItems.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                                        createdEpochMs = System.currentTimeMillis(),
                                    )
                                )
                            }
                            customLabel = ""
                            customOptional = false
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
                    Spacer(Modifier.height(6.dp))
                    Text(
                        env.primary(
                            "नीचे दबाकर इस बैग की तैयार सूची जोड़ें या ऊपर से अपना सामान लिखें।",
                            "Load the suggested starter list for this bag below or add your own items above.",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
            } else {
                visibleItems.forEach { item ->
                    val tpl = hospitalBagTemplateByKey(item.templateKey)
                    val displayLabel = if (tpl != null) env.primary(tpl.labelHi, tpl.labelEn) else item.label
                    BloomCard(corner = 22) {
                        ChecklistRow(
                            labelHindi = displayLabel + if (item.optional)
                                " (" + env.primary("वैकल्पिक", "optional") + ")" else "",
                            checked = item.packed,
                            onCheckedChange = { packed ->
                                env.scope.launch { env.hospitalBagDao.update(item.copy(packed = packed)) }
                            },
                            onListen = { env.speak(displayLabel, displayLabel) },
                            doneWord = env.primary("पैक", "Packed"),
                            pendingWord = env.primary("बाकी", "To pack"),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                onClick = { env.scope.launch { env.hospitalBagDao.delete(item) } },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) { Text(env.primary("हटाएँ", "Remove")) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        OfflineLine(
            text = env.primary(
                "आपके रिकॉर्ड इसी फ़ोन में रहते हैं। चित्र एक बार डाउनलोड होते हैं, फिर ऑफ़लाइन चलते हैं।",
                "Your records stay on this phone. Illustrations download once, then work offline.",
            ),
        )
        Spacer(Modifier.height(28.dp))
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
        Text(env.primary("आपातकालीन कार्ड", "Emergency card"), style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary(
                "यह जानकारी सिर्फ़ इसी फ़ोन में है। किसी को भेजनी हो तो आप खुद भेजें।",
                "This information is only on this phone. Share it yourself if needed."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        EmergencyLine(env, "नाम", "Name", env.profile.name.ifBlank { "—" })
        EmergencyLine(env, "गर्भावस्था का सप्ताह", "Pregnancy week", week?.toString() ?: "—")
        EmergencyLine(env, "संभावित प्रसव तारीख़", "Estimated due date", due?.let { env.fmtDate(it) } ?: "—")
        EmergencyLine(env, "रक्त समूह", "Blood group", env.profile.bloodGroup.ifBlank { env.primary("पता नहीं", "Not known") })
        EmergencyLine(env, "प्रसव का अस्पताल", "Hospital for the birth", planMap["facility"]?.ifBlank { null } ?: env.profile.facilityName.ifBlank { "—" })
        EmergencyLine(env, "वाहन", "Transport", planMap["transport"]?.ifBlank { null } ?: "—")
        EmergencyLine(env, "जन्म साथी", "Birth partner", planMap["companion"]?.ifBlank { null } ?: "—")
        Spacer(Modifier.height(16.dp))
        CONTACT_ROLES.forEach { (role, labels) ->
            val c = contacts.firstOrNull { it.role == role }
            if (c != null && c.phone.isNotBlank()) {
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
        MaaPrimaryButton(
            textHindi = env.primary("खतरे के लक्षण देखें", "See warning signs"),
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
