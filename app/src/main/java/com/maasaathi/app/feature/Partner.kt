package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.fruitPhraseEn
import com.maasaathi.app.content.fruitPhraseHi
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.weekCardsFor
import com.maasaathi.app.content.weekGuideFor
import com.maasaathi.app.content.CardCategory
import com.maasaathi.app.content.birthPlanItemByKey
import com.maasaathi.app.data.BirthPlanStatus
import com.maasaathi.app.data.PregnancyCalendar
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.FruitVisual
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import java.time.LocalDate

/**
 * Lane D growth, offline only:
 *  - Partner view: a read-only summary on this phone (this week, how to
 *    support, next appointment, questions). No account, no sync.
 *  - Doctor/family summary: a text summary the user previews, confirms
 *    past a privacy warning, and shares through the system share sheet.
 *    Nothing leaves the phone unless the user shares it.
 */

/** Inputs for the doctor/family summary (all already on-device data). */
data class DoctorSummaryInput(
    val name: String,
    /** Null when no due date is saved — omitted, never invented. */
    val week: Int?,
    val trimester: Int?,
    val dueDateText: String?,
    val bloodGroup: String,
    val facilityName: String,
    val recentBp: List<String>,
    val recentWeights: List<String>,
    val recentSymptoms: List<String>,
    val nextAppointmentText: String?,
    val questions: List<String>,
    val hindi: Boolean,
    val recentBabyHeartRates: List<String> = emptyList(),
    val birthPlanWishes: List<String> = emptyList(),
)

/** Build the shareable summary text. Pure; sections with no data are omitted. */
fun doctorSummaryText(input: DoctorSummaryInput): String {
    val hi = input.hindi
    val lines = mutableListOf<String>()
    lines += if (hi) "गर्भावस्था सारांश — Bloom" else "Pregnancy summary — Bloom"
    if (input.name.isNotBlank()) lines += (if (hi) "नाम: " else "Name: ") + input.name
    if (input.week != null && input.trimester != null) {
        lines += if (hi) "सप्ताह ${input.week} · तिमाही ${input.trimester}"
        else "Week ${input.week} · Trimester ${input.trimester}"
    }
    if (input.dueDateText != null)
        lines += (if (hi) "संभावित तारीख़: " else "Due date (estimate): ") + input.dueDateText
    if (input.bloodGroup.isNotBlank())
        lines += (if (hi) "रक्त समूह: " else "Blood group: ") + input.bloodGroup
    if (input.facilityName.isNotBlank())
        lines += (if (hi) "क्लिनिक/अस्पताल: " else "Clinic/hospital: ") + input.facilityName
    fun section(titleHi: String, titleEn: String, items: List<String>) {
        if (items.isEmpty()) return
        lines += ""
        lines += if (hi) titleHi else titleEn
        items.forEach { lines += "• $it" }
    }
    section("हाल का रक्तचाप", "Recent blood pressure", input.recentBp)
    section("हाल का वज़न", "Recent weight", input.recentWeights)
    section("शिशु की धड़कन", "Recent baby heart rate", input.recentBabyHeartRates)
    section("हाल के लक्षण", "Recent symptoms", input.recentSymptoms)
    if (input.nextAppointmentText != null) {
        lines += ""
        lines += (if (hi) "अगली जाँच: " else "Next appointment: ") + input.nextAppointmentText
    }
    section("जन्म योजना की प्रमुख इच्छाएँ", "Birth plan preferences", input.birthPlanWishes)
    section("पूछने वाले सवाल", "Questions to ask", input.questions)
    lines += ""
    lines += if (hi)
        "Bloom नोट्स से — चिकित्सा सलाह नहीं।"
    else
        "From Bloom notes — not medical advice."
    return lines.joinToString("\n")
}

@Composable
private fun LaneHeader(env: AppEnv, titleHi: String, titleEn: String, subHi: String, subEn: String) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Spacer(Modifier.weight(1f))
        BloomWordmark()
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.width(72.dp))
    }
    Spacer(Modifier.height(16.dp))
    Text(env.primary(titleHi, titleEn), style = MaterialTheme.typography.displaySmall)
    Spacer(Modifier.height(8.dp))
    Text(
        env.primary(subHi, subEn),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(20.dp))
}

/** Read-only partner/family view on the same phone. */
@Composable
fun PartnerScreen(env: AppEnv) {
    val today = LocalDate.now()
    // No saved date: show the add-your-date state (as Timeline does).
    // Never invent a week or due date.
    val due = env.profile.dueDate
    val questions by env.dao.questions().collectAsState(initial = emptyList())
    val openQuestions = questions.filter { !it.asked }.take(5)
    if (due == null) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {
            LaneHeader(
                env,
                "साथी के लिए", "For your partner",
                "साथी या परिवार को दिखाएँ — इसी फ़ोन पर",
                "Show your partner or family — on this phone",
            )
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
                Text(
                    env.primary(
                        "अभी आपकी संभावित तारीख़ दर्ज नहीं है",
                        "Your estimated due date is not saved yet",
                    ),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    env.primary(
                        "तारीख़ डालते ही सप्ताह और साथ देने के सुझाव यहाँ दिखेंगे।",
                        "Add the date and the week and support ideas appear here.",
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
            if (openQuestions.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
                    Text(
                        env.primary("पूछने वाले सवाल", "Questions to ask"),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(8.dp))
                    openQuestions.forEach { q ->
                        Text("•  ${q.text}", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
        return
    }
    val week = PregnancyMath.contentWeek(due, today)
    val guide = weekGuideFor(week)
    val size = fruitSizeForWeek(week)
    val daysLeft = PregnancyCalendar.daysLeft(PregnancyMath.lmpFromDueDate(due), today)
    val nextAnc = PregnancyMath.nextAncContact(due, today)
    val movement = weekCardsFor(week).first { it.category == CardCategory.MomMovement }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        LaneHeader(
            env,
            "साथी के लिए", "For your partner",
            "साथी या परिवार को दिखाएँ — इसी फ़ोन पर",
            "Show your partner or family — on this phone",
        )
        BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 32) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (size != null) {
                    FruitVisual(
                        size = size,
                        contentDescription = if (env.hindi) fruitPhraseHi(size) else fruitPhraseEn(size),
                        diameter = 104.dp,
                    )
                    Spacer(Modifier.width(16.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        env.primary("इस सप्ताह", "This week"),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        env.primary("सप्ताह $week", "Week $week"),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        size?.let { if (env.hindi) fruitPhraseHi(it) else fruitPhraseEn(it) } ?: "",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        when {
                            daysLeft > 0 -> env.primary(
                                "संभावित तारीख़ ${env.fmtDateShort(due)} · $daysLeft दिन बाकी",
                                "Due ${env.fmtDateShort(due)} · $daysLeft days to go",
                            )
                            else -> env.primary(
                                "संभावित तारीख़ निकल चुकी है — शिशु किसी भी दिन आ सकता है",
                                "Past the due date — baby could arrive any day",
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(env.primary(guide.babyHi, guide.babyEn), style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(16.dp))
        BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 28) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(MaaIcons.Care, tone = PillTone.Sage)
                Spacer(Modifier.width(14.dp))
                Text(
                    env.primary("इस सप्ताह कैसे साथ दें", "How to support this week"),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(env.primary(guide.familyTaskHi, guide.familyTaskEn),
                style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            Text(env.primary(movement.bodyHi, movement.bodyEn),
                style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        SectionRow(
            titleHindi = env.primary("अगली जाँच", "Next appointment"),
            subtitle = listOfNotNull(
                nextAnc?.let { env.fmtDate(it) }
                    ?: env.primary("दाई या डॉक्टर से तारीख़ पूछें", "Ask the midwife or doctor for the date"),
                env.profile.facilityName.ifBlank { null },
            ).joinToString(" · "),
            icon = MaaIcons.Calendar, tone = PillTone.Sage,
            
            onClick = { env.navigate(Route.AncPlanner) },
        )
        if (openQuestions.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
                Text(
                    env.primary("पूछने वाले सवाल", "Questions to ask"),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(8.dp))
                openQuestions.forEach { q ->
                    Text("•  ${q.text}", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        MaaSecondaryButton(
            textHindi = env.primary("सप्ताह का कार्ड साझा करें", "Share the week card"),
            onClick = { env.navigate(Route.ShareWeek) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        SectionRow(
            titleHindi = env.primary("खतरे के लक्षण पहचानें", "Know the signs that need care now"),
            subtitle = env.primary(guide.dangerHi, guide.dangerEn),
            icon = MaaIcons.Warning, tone = PillTone.Apricot,
            cardColor = MaterialTheme.colorScheme.surfaceContainerLow,
            onClick = { env.navigate(Route.Danger) },
        )
        Spacer(Modifier.height(28.dp))
    }
}

/** Doctor/family summary: preview, privacy warning, then share. */
@Composable
fun DoctorSummaryScreen(env: AppEnv) {
    val today = LocalDate.now()
    // No saved date: week/due-date lines are left out of the summary,
    // never filled with an invented date.
    val due = env.profile.dueDate
    val week = due?.let { PregnancyMath.contentWeek(it, today) }
    val healthLogs by env.dao.healthLogs().collectAsState(initial = emptyList())
    val symptoms by env.dao.symptomLogs().collectAsState(initial = emptyList())
    val visits by env.dao.visits().collectAsState(initial = emptyList())
    val questions by env.dao.questions().collectAsState(initial = emptyList())
    val birthPlanSelections by env.birthPlanDao.selections().collectAsState(initial = emptyList())
    var showWarning by remember { mutableStateOf(false) }

    fun dateText(epochDay: Long): String = env.fmtDateShort(LocalDate.ofEpochDay(epochDay))
    val recentBp = (
        healthLogs.filter { it.kind == "bp" }.take(3).map {
            "${dateText(it.dateEpochDay)}: ${it.value1.toInt()}/${(it.value2 ?: 0.0).toInt()}"
        } + visits.filter { it.bpSystolic != null }.take(2).map {
            "${dateText(it.dateEpochDay)}: ${it.bpSystolic}/${it.bpDiastolic ?: "—"}"
        }
        ).take(4)
    val recentWeights = (
        healthLogs.filter { it.kind == "weight" }.take(3).map {
            "${dateText(it.dateEpochDay)}: ${it.value1} kg"
        } + visits.filter { it.weightKg != null }.take(2).map {
            "${dateText(it.dateEpochDay)}: ${it.weightKg} kg"
        }
        ).take(4)
    val recentSymptoms = symptoms.take(5).map {
        listOf(dateText(it.dateEpochDay), it.symptom, it.note)
            .filter { s -> s.isNotBlank() }.joinToString(" — ")
    }
    val nextVisit = visits.mapNotNull { it.nextDateEpochDay }
        .filter { it >= today.toEpochDay() }.minOrNull()
        ?.let { dateText(it) }
        ?: due?.let { PregnancyMath.nextAncContact(it, today) }?.let { env.fmtDate(it) }

    val recentBabyHr = visits.filter { it.babyHeartRateBpm != null }.take(3).map {
        "${dateText(it.dateEpochDay)}: ${it.babyHeartRateBpm} bpm"
    }
    val birthPlanWishes = birthPlanSelections
        .filter { it.status == BirthPlanStatus.PREFER || it.status == BirthPlanStatus.DISCUSS }
        .mapNotNull { sel ->
            val t = birthPlanItemByKey(sel.itemKey)
            val label = if (t != null) env.primary(t.labelHi, t.labelEn) else sel.customText
            if (label.isBlank()) null
            else if (sel.status == BirthPlanStatus.DISCUSS) {
                label + " (" + env.primary("चर्चा करें", "discuss") + ")"
            } else label
        }

    val summary = doctorSummaryText(
        DoctorSummaryInput(
            name = env.profile.name,
            week = week,
            trimester = week?.let { PregnancyCalendar.trimesterForWeek(it) },
            dueDateText = due?.let { env.fmtDate(it) },
            bloodGroup = env.profile.bloodGroup,
            facilityName = env.profile.facilityName,
            recentBp = recentBp,
            recentWeights = recentWeights,
            recentSymptoms = recentSymptoms,
            nextAppointmentText = nextVisit,
            questions = questions.filter { !it.asked }.map { it.text },
            hindi = env.hindi,
            recentBabyHeartRates = recentBabyHr,
            birthPlanWishes = birthPlanWishes,
        )
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        LaneHeader(
            env,
            "डॉक्टर / परिवार के लिए सारांश", "Summary for doctor / family",
            "पहले देखें, फिर साझा करें।",
            "Preview first — sharing is up to you.",
        )
        if (due == null) {
            Text(
                env.primary(
                    "तारीख़ दर्ज नहीं है, इसलिए सप्ताह और संभावित तारीख़ सारांश में नहीं हैं।",
                    "No due date saved, so week and due date are left out of the summary.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            MaaSecondaryButton(
                textHindi = env.primary("तारीख़ दर्ज करें", "Add your date"),
                onClick = { env.navigate(Route.Settings) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
        }
        BloomCard( corner = 28) {
            Text(summary, style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(16.dp))
        // One quiet line; the full warning lives in the share dialog.
        Text(
            env.primary(
                "स्वास्थ्य जानकारी — सिर्फ़ भरोसेमंद लोगों को।",
                "Health information — trusted people only.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सारांश साझा करें", "Share summary"),
            icon = MaaIcons.Care,
            onClick = { showWarning = true },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(28.dp))
    }

    if (showWarning) {
        AlertDialog(
            onDismissRequest = { showWarning = false },
            title = {
                Text(env.primary("साझा करने से पहले", "Before you share"))
            },
            text = {
                Text(
                    env.primary(
                        "इसमें आपका नाम, सप्ताह, रक्तचाप, वज़न, लक्षण और सवाल हो सकते हैं। जिसे भेजेंगी, वह इसे आगे भी भेज सकता है। क्या आप सच में साझा करना चाहती हैं?",
                        "This may include your name, week, blood pressure, weight, symptoms and questions. Whoever receives it could forward it. Do you really want to share?",
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showWarning = false
                    shareText(
                        env.context, summary,
                        env.primary("गर्भावस्था सारांश साझा करें", "Share pregnancy summary"),
                    )
                }) { Text(env.primary("हाँ, साझा करें", "Yes, share")) }
            },
            dismissButton = {
                TextButton(onClick = { showWarning = false }) {
                    Text(env.primary("नहीं, रहने दें", "No, keep it private"))
                }
            },
        )
    }
}
