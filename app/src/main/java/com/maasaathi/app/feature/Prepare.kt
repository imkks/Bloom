package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.Contact
import com.maasaathi.app.data.PlanField
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomProgressDots
import com.maasaathi.app.ui.components.BloomReadinessRing
import com.maasaathi.app.ui.components.SectionHeader
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.CallRow
import com.maasaathi.app.ui.components.ChecklistRow
import com.maasaathi.app.ui.components.MaaDestination
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.components.MaaScaffold
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.theme.BloomSerifFamily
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

@Composable
fun PrepareScreen(env: AppEnv) {
    val plan by env.dao.planFields().collectAsState(initial = emptyList())
    val planMap = plan.associate { it.key to it.value }
    val contacts by env.dao.contacts().collectAsState(initial = emptyList())
    val contactMap = contacts.associateBy { it.role }
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val bagTotal = BAG_GROUPS.sumOf { it.second.size }
    val bagDone = checklist.count { it.itemId.startsWith("bag_") && it.done }
    val planDone = PLAN_FIELDS.count { planMap[it.first]?.isNotBlank() == true }
    val readyTotal = PLAN_FIELDS.size + bagTotal
    val readyDone = planDone + bagDone

    MaaScaffold(
        selected = MaaDestination.Prepare,
        onDestinationSelected = { dest ->
            env.navigate(when (dest) {
                MaaDestination.Today -> Route.Today
                MaaDestination.Learn -> Route.Learn
                MaaDestination.Care -> Route.Care
                MaaDestination.Prepare -> Route.Prepare
            })
        },
        onGetHelp = { env.navigate(Route.Danger) },
        hindi = env.hindi,
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            BloomWordmark()
            Spacer(Modifier.height(16.dp))
            Text(
                env.primary("अपने शिशु से मिलने की तैयारी", "Preparing to meet your baby"),
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(20.dp))

            // Readiness bloom: one petal per preparation item, sage when
            // done, gold for the next — the signature ring, real data.
            BloomCard(
                color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 32,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BloomReadinessRing(
                        done = readyDone, total = readyTotal, size = 132.dp,
                        readyWord = env.primary("तैयार", "ready"),
                        contentDescription = env.primary(
                            "$readyTotal में से $readyDone तैयार",
                            "$readyDone of $readyTotal ready",
                        ),
                    )
                    Spacer(Modifier.width(20.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("जन्म की तैयारी", "Birth readiness"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            env.primary(
                                "$readyTotal में से $readyDone तैयार",
                                "$readyDone of $readyTotal ready",
                            ),
                            fontFamily = BloomSerifFamily,
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            env.primary(
                                "हर पंखुड़ी एक तैयारी है। हरी = हो गई, सुनहरी = अगली।",
                                "Each petal is one preparation. Green is done, gold is next.",
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            // Grouped plan fields: Where / Who / Getting there.
            val groups = listOf(
                Triple(
                    env.primary("कहाँ", "Where"),
                    listOf("facility", "backup_facility"), PillTone.Neutral,
                ),
                Triple(
                    env.primary("कौन", "Who"),
                    listOf("companion", "decision_maker", "blood_donor"), PillTone.Neutral,
                ),
                Triple(
                    env.primary("वहाँ कैसे पहुँचें", "Getting there"),
                    listOf("transport", "backup_transport", "money"), PillTone.Neutral,
                ),
            )
            groups.forEach { (groupTitle, keys, tone) ->
                val fields = PLAN_FIELDS.filter { it.first in keys }
                val groupDone = fields.count { planMap[it.first]?.isNotBlank() == true }
                Row(
                    Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(groupTitle, style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f))
                    Text(
                        env.primary(
                            "${fields.size} में से $groupDone",
                            "$groupDone of ${fields.size}",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(12.dp))
                BloomCard(corner = 24) {
                    fields.forEachIndexed { index, (key, labels) ->
                        var value by rememberSaveable(key) {
                            mutableStateOf(planMap[key] ?: "")
                        }
                        if (value.isEmpty() && !planMap[key].isNullOrEmpty()) {
                            value = planMap[key]!!
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                env.primary(labels.first, labels.second),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            StatusPill(
                                text = if (planMap[key]?.isNotBlank() == true)
                                    env.primary("तैयार", "Ready")
                                else env.primary("अभी नहीं", "Not yet"),
                                tone = if (planMap[key]?.isNotBlank() == true)
                                    PillTone.Sage else PillTone.Neutral,
                            )
                        }
                        FormField(env, labels.first, labels.second, value) { value = it }
                        TextButton(
                            onClick = {
                                env.scope.launch {
                                    env.dao.upsertPlanField(PlanField(key, value.trim()))
                                }
                            },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text(
                                env.primary("सहेजें", "Save") + " · " +
                                    env.primary(labels.first, labels.second)
                            )
                        }
                        if (index < fields.lastIndex) Spacer(Modifier.height(16.dp))
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Hospital bag progress card.
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            env.primary("अस्पताल का बैग", "Hospital bag"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            env.primary(
                                "$bagTotal में से $bagDone सामान तैयार",
                                "$bagDone of $bagTotal packed",
                            ),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    IconBadge(MaaIcons.Bag, tone = PillTone.Neutral)
                }
                Spacer(Modifier.height(16.dp))
                BloomProgressDots(
                    done = bagDone, total = bagTotal,
                    modifier = Modifier.fillMaxWidth().height(24.dp),
                    contentDescription = env.primary(
                        "$bagTotal में से $bagDone सामान तैयार",
                        "$bagDone of $bagTotal packed",
                    ),
                )
                Spacer(Modifier.height(16.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("पैकिंग जारी रखें", "Continue packing"),
                    icon = MaaIcons.Bag,
                    onClick = { env.navigate(Route.HospitalBag) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(16.dp))

            SectionRow(
                titleHindi = env.primary("काम और खरीदारी की सूची", "To-do & shopping lists"),
                subtitle = env.primary(
                    "अस्पताल, शिशु, जाँच और अपने कामों की तैयार सूचियाँ।",
                    "Ready-made lists for hospital, baby, tests and your own tasks.",
                ),
                icon = MaaIcons.Prepare, tone = PillTone.Neutral,
                onClick = { env.navigate(Route.Lists) },
            )
            Spacer(Modifier.height(16.dp))

            SectionRow(
                titleHindi = env.primary("बढ़ता पेट, हर सप्ताह", "Your bump, week by week"),
                subtitle = env.primary(
                    "सप्ताह 5 से शिशु के आने तक — एक फ़ोटो हर सप्ताह।",
                    "From week 5 until your baby arrives — one photo each week.",
                ),
                icon = MaaIcons.Care, tone = PillTone.Blush,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                onClick = { env.navigate(Route.Bump) },
            )
            Spacer(Modifier.height(16.dp))

            SectionRow(
                titleHindi = env.primary("आपकी यात्रा", "Your journey"),
                subtitle = env.primary(
                    "शिशु आ गया हो, विराम चाहिए हो, या कुछ बदल गया हो।",
                    "If your baby has arrived, you need a pause, or things have changed.",
                ),
                icon = MaaIcons.Leaf, tone = PillTone.Sage,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                onClick = { env.navigate(Route.Lifecycle) },
            )
            Spacer(Modifier.height(16.dp))

            // Shared note for the birth partner (serif editorial card).
            BloomCard(corner = 28) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(MaaIcons.Partner, tone = PillTone.Neutral)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        env.primary("साझा नोट", "Shared note"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    env.primary(
                        "आपके जन्म साथी के लिए — अस्पताल का पता सहेजकर रखें और वाहन तैयार रखें।",
                        "For your birth partner — save the hospital address and keep transport ready.",
                    ),
                    fontFamily = BloomSerifFamily,
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            Spacer(Modifier.height(24.dp))

            SectionHeader(env.primary("फ़ोन नंबर", "Phone numbers"))
            Text(
                env.primary(
                    "नंबर सिर्फ़ इसी फ़ोन में रहते हैं। अपने इलाके का सही आपातकालीन नंबर अपनी दाई या डॉक्टर से पूछकर लिखें।",
                    "Numbers stay only on this phone. Ask your midwife or doctor for your local emergency number.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            CONTACT_ROLES.forEach { (role, labels) ->
                var name by rememberSaveable("name-$role") {
                    mutableStateOf(contactMap[role]?.name ?: "")
                }
                var phone by rememberSaveable("phone-$role") {
                    mutableStateOf(contactMap[role]?.phone ?: "")
                }
                if (name.isEmpty()) contactMap[role]?.name?.takeIf { it.isNotEmpty() }?.let { name = it }
                if (phone.isEmpty()) contactMap[role]?.phone?.takeIf { it.isNotEmpty() }?.let { phone = it }
                BloomCard(corner = 24) {
                    Text(env.primary(labels.first, labels.second),
                        style = MaterialTheme.typography.titleMedium)
                    FormField(env, "नाम", "Name", name) { name = it }
                    FormField(env, "फ़ोन नंबर", "Phone number", phone, numeric = true) { phone = it }
                    TextButton(
                        onClick = {
                            env.scope.launch {
                                env.dao.upsertContact(Contact(role, name.trim(), phone.trim()))
                            }
                        },
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text(env.primary("नंबर सहेजें", "Save number") + " · " +
                            env.primary(labels.first, labels.second))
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
                }
                Spacer(Modifier.height(12.dp))
            }
            SectionRow(
                titleHindi = env.primary("आपातकालीन कार्ड", "Emergency card"),
                subtitle = env.primary(
                    "एक जगह सारी ज़रूरी जानकारी",
                    "All important information in one place",
                ),
                icon = MaaIcons.Warning, tone = PillTone.Apricot,
                cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
                onClick = { env.navigate(Route.EmergencyCard) },
            )
            Spacer(Modifier.height(16.dp))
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

@Composable
fun HospitalBagScreen(env: AppEnv) {
    val checklist by env.dao.checklist().collectAsState(initial = emptyList())
    val doneMap = checklist.associate { it.itemId to it.done }
    val total = BAG_GROUPS.sumOf { it.second.size }
    val done = BAG_GROUPS.sumOf { g -> g.second.count { doneMap[it.first] == true } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)
    ) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("अस्पताल का बैग", "Hospital bag"),
            style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary("$total में से $done सामान तैयार", "$done of $total items ready"),
            style = MaterialTheme.typography.titleMedium
        )
        BAG_GROUPS.forEach { (group, items) ->
            Spacer(Modifier.height(16.dp))
            Text(env.primary(group.first, group.second),
                style = MaterialTheme.typography.titleLarge)
            items.forEach { (id, labels) ->
                ChecklistRow(
                    labelHindi = env.primary(labels.first, labels.second),
                    labelEnglish = env.secondary(labels.first, labels.second),
                    checked = doneMap[id] == true,
                    onCheckedChange = { checked ->
                        env.scope.launch {
                            env.dao.upsertChecklist(
                                ChecklistState(id, checked, System.currentTimeMillis())
                            )
                        }
                    },
                    onListen = { env.speak(labels.first, labels.second) },
                    doneWord = env.primary("तैयार", "Ready"),
                    pendingWord = env.primary("अभी नहीं", "Not yet")
                )
            }
        }
        Spacer(Modifier.height(24.dp))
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
        Text(env.primary("आपातकालीन कार्ड", "Emergency card"),
            style = MaterialTheme.typography.displaySmall)
        Text(
            env.primary(
                "यह जानकारी सिर्फ़ इसी फ़ोन में है। किसी को भेजनी हो तो आप खुद भेजें।",
                "This information is only on this phone. Share it yourself if needed."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        EmergencyLine(env, "नाम", "Name", env.profile.name.ifBlank { "—" })
        EmergencyLine(env, "गर्भावस्था का सप्ताह", "Pregnancy week", week?.toString() ?: "—")
        EmergencyLine(env, "संभावित प्रसव तारीख़", "Estimated due date",
            due?.let { env.fmtDate(it) } ?: "—")
        EmergencyLine(env, "रक्त समूह", "Blood group",
            env.profile.bloodGroup.ifBlank { env.primary("पता नहीं", "Not known") })
        EmergencyLine(env, "प्रसव का अस्पताल", "Hospital for the birth",
            planMap["facility"]?.ifBlank { null } ?: env.profile.facilityName.ifBlank { "—" })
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
                    onClick = { env.call(c.phone) }
                )
                Spacer(Modifier.height(12.dp))
            }
        }
        MaaPrimaryButton(
            textHindi = env.primary("खतरे के लक्षण देखें", "See warning signs"),
            onClick = { env.navigate(Route.Danger) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun EmergencyLine(env: AppEnv, hi: String, en: String, value: String) {
    SectionRow(
        titleHindi = env.primary(hi, en),
        subtitle = value
    )
}
