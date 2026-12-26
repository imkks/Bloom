package com.maasaathi.app.feature

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.AppointmentReminderWorker
import com.maasaathi.app.data.BumpFiles
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.ReminderWorker
import com.maasaathi.app.data.birthWeek
import com.maasaathi.app.data.daysPastDue
import com.maasaathi.app.data.isOverdue
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.data.pauseTracking
import com.maasaathi.app.data.postpartumDays
import com.maasaathi.app.data.registerBirth
import com.maasaathi.app.data.resumeTracking
import com.maasaathi.app.data.startNewPregnancy
import com.maasaathi.app.data.stopTrackingProfile
import com.maasaathi.app.data.validateBirth
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.components.StatusPill
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Pregnancy lifecycle (Lane B): birth registration and the postpartum
 * welcome, a gentle private pathway if a pregnancy has ended, pause /
 * resume / start-new, stop-tracking with an exact wipe list, and calm
 * overdue copy. The user always controls her data; nothing here
 * diagnoses, predicts or assigns blame.
 *
 * Copy note: the loss-pathway and postpartum health wording is a draft
 * for clinical review, and is marked as such in the UI.
 */

private enum class LifecycleView { Main, Birth, Loss }

@Composable
fun LifecycleScreen(env: AppEnv) {
    var viewName by rememberSaveable { mutableStateOf(LifecycleView.Main.name) }
    val view = LifecycleView.entries.firstOrNull { it.name == viewName }
        ?: LifecycleView.Main
    var message by rememberSaveable { mutableStateOf("") }
    var confirmStop by rememberSaveable { mutableStateOf(false) }
    var startNewChoice by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            env.scope.launch {
                try {
                    val json = buildJournalExportJson(env)
                    env.context.contentResolver.openOutputStream(uri)?.use {
                        it.write(json.toByteArray(Charsets.UTF_8))
                    }
                    message = env.primary(
                        "डायरी की फ़ाइल सहेज ली गई ✓", "Journal file saved ✓"
                    )
                } catch (_: Exception) {
                    message = env.primary(
                        "फ़ाइल नहीं बन पाई। फिर कोशिश करें।",
                        "The file could not be made. Please try again."
                    )
                }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        when (view) {
            LifecycleView.Birth -> BirthRegistration(
                env = env,
                onBack = { viewName = LifecycleView.Main.name },
                onSaved = {
                    viewName = LifecycleView.Main.name
                    message = env.primary(
                        "बधाई हो ✓ जानकारी सहेज ली गई।",
                        "Congratulations ✓ Saved."
                    )
                }
            )
            LifecycleView.Loss -> LossPathway(
                env = env,
                onBack = { viewName = LifecycleView.Main.name },
                onExportJournal = { exportLauncher.launch("bloom-journal.json") },
                onPaused = {
                    viewName = LifecycleView.Main.name
                    message = env.primary(
                        "ठीक है। Bloom अब शांत रहेगा — जब चाहें, वापस आएँ।",
                        "Of course. Bloom will stay quiet now — come back whenever you wish."
                    )
                },
                onStartNew = { startNewChoice = true },
                onStop = { confirmStop = true }
            )
            LifecycleView.Main -> LifecycleMain(
                env = env,
                onBirth = { viewName = LifecycleView.Birth.name },
                onLoss = { viewName = LifecycleView.Loss.name },
                onExportJournal = { exportLauncher.launch("bloom-journal.json") },
                onStartNew = { startNewChoice = true },
                onStop = { confirmStop = true }
            )
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 20) {
                Text(message, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Spacer(Modifier.height(16.dp))
        OfflineLine(
            text = env.primary(
                "सिर्फ़ इस फ़ोन में सहेजा गया · इंटरनेट के बिना चलता है",
                "Saved on this phone · Works without internet"
            )
        )
        Spacer(Modifier.height(28.dp))
    }

    if (confirmStop) {
        ConfirmDialog(
            env = env,
            titleHi = "ट्रैकिंग बंद करके जानकारी मिटाएँ?",
            titleEn = "Stop tracking and delete?",
            bodyHi = "यह मिट जाएगा: डायरी, पेट की फ़ोटो, मुलाक़ातें, ट्रैकर, जाँच और स्कैन के रिकॉर्ड, सूचियाँ और योजनाएँ। " +
                "यह रहेगा: भाषा, इकाइयाँ, सेटिंग, सहेजे विषय और फ़ोन नंबर। मिटी जानकारी वापस नहीं आएगी।",
            bodyEn = "This deletes: your journal, bump photos, appointments, trackers, " +
                "check-up and scan records, lists and plans. This stays: language, units, " +
                "settings, saved topics and phone contacts. Deleted data cannot be brought back.",
            confirmHi = "हाँ, बंद करके मिटाएँ", confirmEn = "Yes, stop and delete",
            onDismiss = { confirmStop = false },
            onConfirm = {
                confirmStop = false
                env.scope.launch {
                    wipePregnancyData(env, keepJournalAndPhotos = false)
                    env.profileStore.update({ stopTrackingProfile(it) }, env.profile)
                    env.navigate(Route.OnboardingLanguage)
                }
            }
        )
    }

    if (startNewChoice) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { startNewChoice = false },
            title = { Text(env.primary("नई गर्भावस्था शुरू करें?", "Start a new pregnancy?")) },
            text = {
                Column {
                    Text(
                        env.primary(
                            "पिछली डायरी और फ़ोटो का क्या करें? फ़ैसला आपका है — दोनों ठीक हैं।",
                            "What should happen to your previous journal and photos? The choice is yours — both are okay."
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    MaaPrimaryButton(
                        textHindi = env.primary("डायरी और फ़ोटो रखें", "Keep journal and photos"),
                        onClick = {
                            startNewChoice = false
                            env.scope.launch {
                                cancelAllReminders(env)
                                env.profileStore.update(
                                    { startNewPregnancy(it) }, env.profile
                                )
                                env.navigate(Route.OnboardingDate)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    MaaSecondaryButton(
                        textHindi = env.primary("पिछली जानकारी मिटाकर शुरू करें", "Delete previous data and start"),
                        onClick = {
                            startNewChoice = false
                            env.scope.launch {
                                wipePregnancyData(env, keepJournalAndPhotos = false)
                                env.profileStore.update(
                                    { startNewPregnancy(it) }, env.profile
                                )
                                env.navigate(Route.OnboardingDate)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { startNewChoice = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(env.primary("अभी नहीं", "Not now")) }
            }
        )
    }
}

// ------------------------------------------------------------------- main

@Composable
private fun LifecycleMain(
    env: AppEnv,
    onBirth: () -> Unit,
    onLoss: () -> Unit,
    onExportJournal: () -> Unit,
    onStartNew: () -> Unit,
    onStop: () -> Unit
) {
    val today = LocalDate.now()
    val profile = env.profile
    when (lifecycleOf(profile)) {
        Lifecycle.POSTPARTUM -> {
            LaneBHeader(
                env, "शिशु आ गया है", "Your baby is here",
                "बधाई हो। अब आराम और अपने शिशु के साथ समय सबसे ज़रूरी है।",
                "Congratulations. Rest and time with your baby matter most now."
            )
            PostpartumCard(env, today)
            Spacer(Modifier.height(16.dp))
            SectionRow(
                titleHindi = env.primary("शिशु की पहली फ़ोटो", "Baby's first photo"),
                subtitle = env.primary(
                    "पेट की फ़ोटो गैलरी में “शिशु आ गया” जगह में रखें।",
                    "Keep it in the “Baby is here” place in your photo gallery."
                ),
                icon = MaaIcons.Care, tone = PillTone.Blush,
                onClick = { env.navigate(Route.Bump) }
            )
            SectionRow(
                titleHindi = env.primary("मेरी डायरी", "My journal"),
                subtitle = env.primary(
                    "इन दिनों की छोटी-छोटी बातें लिखें।",
                    "Write down the small moments of these days."
                ),
                icon = MaaIcons.Learn, tone = PillTone.Sage,
                onClick = { env.navigate(Route.Journal) }
            )
            Spacer(Modifier.height(8.dp))
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLowest, corner = 24) {
                Text(
                    env.primary("अपना भी ख़याल रखें", "Care for yourself too"),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary(
                        "प्रसव के बाद जाँच के लिए अपनी दाई या डॉक्टर से समय लें, ख़ासकर अगर दर्द, बुखार, ज़्यादा ख़ून या मन बहुत उदास हो। यह जानकारी मसौदा है — चिकित्सकीय समीक्षा बाकी है।",
                        "Book a post-birth check with your midwife or doctor, especially with pain, fever, heavy bleeding or lasting low mood. Draft wording — clinical review pending."
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(Modifier.height(16.dp))
            MaaSecondaryButton(
                textHindi = env.primary("जन्म की जानकारी बदलें", "Edit birth details"),
                onClick = onBirth,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            BloomOutlinedButton(
                text = env.primary("नई गर्भावस्था शुरू करें", "Start a new pregnancy"),
                onClick = onStartNew,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            BloomOutlinedButton(
                text = env.primary("ट्रैकिंग बंद करें और जानकारी मिटाएँ", "Stop tracking and delete data"),
                onClick = onStop,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Lifecycle.PAUSED -> {
            LaneBHeader(
                env, "ट्रैकिंग रुकी हुई है", "Tracking is paused",
                "आपकी जानकारी वैसी की वैसी है। कोई जल्दी नहीं है।",
                "Your information is just as you left it. There is no hurry."
            )
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    if (profile.pausedReason == Lifecycle.PAUSE_LOSS) env.primary(
                        "हमें खेद है। जब और जैसा ठीक लगे, तभी आगे बढ़ें — Bloom यहीं है, बिना किसी दबाव के।",
                        "We are so sorry. Move forward only when and how it feels right — Bloom is here, with no pressure."
                    ) else env.primary(
                        "याद दिलाने वाले संदेश बंद हैं। जब चाहें, वहीं से शुरू करें जहाँ छोड़ा था।",
                        "Reminders are off. Pick up where you left off whenever you wish."
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(Modifier.height(16.dp))
            MaaPrimaryButton(
                textHindi = env.primary("वहीं से फिर शुरू करें", "Resume where I left off"),
                onClick = {
                    env.updateProfile { resumeTracking(it) }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                env.primary(
                    "फिर शुरू करने पर रोज़ का याद-दिलाना चालू हो जाएगा — सेटिंग में कभी भी बदल सकती हैं।",
                    "Resuming turns the daily reminder back on — you can change it any time in Settings."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            SectionRow(
                titleHindi = env.primary("मेरी डायरी", "My journal"),
                subtitle = env.primary(
                    "आपके नोट वैसे ही हैं; चाहें तो पढ़ें या और लिखें।",
                    "Your notes are untouched; read or add whenever you like."
                ),
                icon = MaaIcons.Learn, tone = PillTone.Sage,
                onClick = { env.navigate(Route.Journal) }
            )
            SectionRow(
                titleHindi = env.primary("मेरी फ़ोटो", "My photos"),
                subtitle = env.primary(
                    "फ़ोटो सिर्फ़ इस फ़ोन में हैं।",
                    "Your photos are only on this phone."
                ),
                icon = MaaIcons.Care, tone = PillTone.Blush,
                onClick = { env.navigate(Route.Bump) }
            )
            MaaSecondaryButton(
                textHindi = env.primary("डायरी की फ़ाइल सहेजें", "Save a journal file"),
                onClick = onExportJournal,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            BloomOutlinedButton(
                text = env.primary("नई गर्भावस्था शुरू करें", "Start a new pregnancy"),
                onClick = onStartNew,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            BloomOutlinedButton(
                text = env.primary("ट्रैकिंग बंद करें और जानकारी मिटाएँ", "Stop tracking and delete data"),
                onClick = onStop,
                modifier = Modifier.fillMaxWidth()
            )
        }
        else -> {
            LaneBHeader(
                env, "आपकी यात्रा", "Your journey",
                "जन्म, विराम या बदलाव — हर कदम आपके नियंत्रण में।",
                "Birth, a pause, or a change — every step is in your control."
            )
            if (isOverdue(profile, today)) {
                OverdueCard(env)
                Spacer(Modifier.height(16.dp))
            }
            BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 28) {
                Text(
                    env.primary("शिशु आ गया है?", "Has your baby arrived?"),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    env.primary(
                        "जन्म की तारीख़ दर्ज करें — बाकी सब वैकल्पिक है। Bloom फिर प्रसव के बाद के दिनों के हिसाब से चलेगा।",
                        "Record the birth date — everything else is optional. Bloom will then follow your days after birth."
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(16.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("जन्म दर्ज करें", "Record the birth"),
                    icon = MaaIcons.Care,
                    onClick = onBirth,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(16.dp))
            SectionRow(
                titleHindi = env.primary("कुछ समय के लिए रोकें", "Pause for a while"),
                subtitle = env.primary(
                    "जानकारी रहेगी, याद-दिलाना बंद हो जाएगा।",
                    "Your data stays; reminders go quiet."
                ),
                icon = MaaIcons.Leaf, tone = PillTone.Sage,
                onClick = {
                    env.scope.launch {
                        cancelAllReminders(env)
                        env.profileStore.update(
                            { pauseTracking(it, Lifecycle.PAUSE_OTHER, today) }, profile
                        )
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            // Quiet, private entry to the loss pathway — never pushed.
            TextButton(
                onClick = onLoss,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            ) {
                Text(
                    env.primary(
                        "अगर आपकी गर्भावस्था समाप्त हो गई है…",
                        "If your pregnancy has ended…"
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            BloomOutlinedButton(
                text = env.primary("ट्रैकिंग बंद करें और जानकारी मिटाएँ", "Stop tracking and delete data"),
                onClick = onStop,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PostpartumCard(env: AppEnv, today: LocalDate) {
    val profile = env.profile
    val days = postpartumDays(profile, today)
    val week = birthWeek(profile)
    BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 28) {
        if (profile.babyName.isNotBlank()) {
            Text(profile.babyName, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
        }
        Text(
            env.fmtDate(profile.babyBirthDate),
            style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        val facts = mutableListOf<String>()
        if (days != null) {
            facts += when {
                days == 0L -> env.primary("आज ही जन्म हुआ", "Born today")
                days == 1L -> env.primary("1 दिन का", "1 day old")
                days < 14 -> env.primary("$days दिन का", "$days days old")
                else -> env.primary(
                    "${days / 7} सप्ताह का", "${days / 7} weeks old"
                )
            }
        }
        if (week != null) {
            facts += env.primary("सप्ताह $week में जन्म", "Born in week $week")
        }
        when (profile.babyGender) {
            Lifecycle.GENDER_GIRL -> facts += env.primary("बेटी", "Girl")
            Lifecycle.GENDER_BOY -> facts += env.primary("बेटा", "Boy")
            else -> Unit // prefer-not-to-say / unrecorded: nothing shown
        }
        profile.babyWeightKg?.let { kg ->
            facts += if (profile.weightUnit == "lb") {
                "%.1f lb".format(kg * 2.20462)
            } else "%.2f kg".format(kg)
        }
        profile.babyHeightCm?.let { cm ->
            facts += if (profile.lengthUnit == "in") {
                "%.1f in".format(cm / 2.54)
            } else "%.0f cm".format(cm)
        }
        if (facts.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                facts.take(3).forEach { fact -> StatusPill(fact, tone = PillTone.Neutral) }
            }
            if (facts.size > 3) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    facts.drop(3).forEach { fact -> StatusPill(fact, tone = PillTone.Neutral) }
                }
            }
        }
    }
}

/** Calm overdue copy — shared with Care. No diagnosis, no prediction. */
@Composable
internal fun OverdueCard(env: AppEnv) {
    val days = daysPastDue(env.profile, LocalDate.now()) ?: 0
    BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
        Text(
            env.primary("तारीख़ निकल गई है — यह सामान्य हो सकता है",
                "Past your due date — this can be normal"),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "संभावित तारीख़ सिर्फ़ एक अनुमान है, और कई शिशु उसके बाद आते हैं। आप $days दिन आगे हैं। " +
                    "अपनी दाई या डॉक्टर के संपर्क में रहें और उनकी सलाह मानें — Bloom आपकी स्थिति का अंदाज़ा नहीं लगा सकता। " +
                    "शिशु की हलचल में बदलाव, पानी निकलना, ख़ून या तेज़ दर्द हो तो तुरंत संपर्क करें।",
                "A due date is only an estimate, and many babies arrive after it. You are $days days past it. " +
                    "Stay in touch with your midwife or doctor and follow their advice — Bloom cannot judge your situation. " +
                    "Contact them at once if movements change, your waters break, or there is bleeding or strong pain."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

// ------------------------------------------------------------------- birth

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BirthRegistration(env: AppEnv, onBack: () -> Unit, onSaved: () -> Unit) {
    val today = LocalDate.now()
    val profile = env.profile
    var dateEpochDay by rememberSaveable {
        mutableStateOf(profile.babyBirthEpochDay ?: today.toEpochDay())
    }
    var babyName by rememberSaveable { mutableStateOf(profile.babyName) }
    var gender by rememberSaveable { mutableStateOf(profile.babyGender) }
    var weightText by rememberSaveable {
        mutableStateOf(
            profile.babyWeightKg?.let {
                if (profile.weightUnit == "lb") "%.1f".format(it * 2.20462)
                else "%.2f".format(it)
            } ?: ""
        )
    }
    var heightText by rememberSaveable {
        mutableStateOf(
            profile.babyHeightCm?.let {
                if (profile.lengthUnit == "in") "%.1f".format(it / 2.54)
                else "%.0f".format(it)
            } ?: ""
        )
    }
    var error by remember { mutableStateOf("") }
    var showDate by rememberSaveable { mutableStateOf(false) }

    LaneBHeader(
        env, "जन्म दर्ज करें", "Record the birth",
        "सिर्फ़ तारीख़ ज़रूरी है। बाकी सब आपकी मर्ज़ी — छोड़ भी सकती हैं।",
        "Only the date is needed. Everything else is your choice — skip any of it."
    )

    BloomOutlinedButton(
        text = env.primary("जन्म की तारीख़: ", "Birth date: ") +
            env.fmtDateShort(LocalDate.ofEpochDay(dateEpochDay)),
        onClick = { showDate = true },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(16.dp))
    OutlinedTextField(
        value = babyName,
        onValueChange = { babyName = it },
        label = { Text(env.primary("शिशु का नाम (वैकल्पिक)", "Baby's name (optional)")) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    )
    Spacer(Modifier.height(16.dp))
    Text(env.primary("शिशु (वैकल्पिक)", "Baby (optional)"),
        style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            Lifecycle.GENDER_GIRL to ("बेटी" to "Girl"),
            Lifecycle.GENDER_BOY to ("बेटा" to "Boy"),
            Lifecycle.GENDER_PREFER_NOT_TO_SAY to ("नहीं बताना चाहती" to "Prefer not to say")
        ).forEach { (value, labels) ->
            FilterChip(
                selected = gender == value,
                onClick = { gender = if (gender == value) "" else value },
                label = { Text(env.primary(labels.first, labels.second)) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = weightText,
            onValueChange = { weightText = it },
            label = {
                Text(env.primary(
                    "वज़न (${profile.weightUnit}, वैकल्पिक)",
                    "Weight (${profile.weightUnit}, optional)"
                ))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
        )
        OutlinedTextField(
            value = heightText,
            onValueChange = { heightText = it },
            label = {
                Text(env.primary(
                    "लंबाई (${profile.lengthUnit}, वैकल्पिक)",
                    "Length (${profile.lengthUnit}, optional)"
                ))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
        )
    }
    if (error.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        Text(error, style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error)
    }
    Spacer(Modifier.height(20.dp))
    MaaPrimaryButton(
        textHindi = env.primary("सहेजें", "Save"),
        icon = MaaIcons.Check,
        onClick = {
            val weightKg = weightText.trim().toDoubleOrNull()?.let {
                if (profile.weightUnit == "lb") it / 2.20462 else it
            }
            val heightCm = heightText.trim().toDoubleOrNull()?.let {
                if (profile.lengthUnit == "in") it * 2.54 else it
            }
            val birthDate = LocalDate.ofEpochDay(dateEpochDay)
            val errors = validateBirth(birthDate, today, gender, weightKg, heightCm) +
                listOfNotNull(
                    if (weightText.isNotBlank() && weightKg == null) "weight_range" else null,
                    if (heightText.isNotBlank() && heightCm == null) "height_range" else null
                )
            if (errors.isNotEmpty()) {
                error = when (errors.first()) {
                    "birth_date_future" -> env.primary(
                        "जन्म की तारीख़ भविष्य में नहीं हो सकती।",
                        "The birth date cannot be in the future."
                    )
                    "weight_range" -> env.primary(
                        "वज़न फिर से देखें — या खाली छोड़ दें।",
                        "Please check the weight — or leave it blank."
                    )
                    "height_range" -> env.primary(
                        "लंबाई फिर से देखें — या खाली छोड़ दें।",
                        "Please check the length — or leave it blank."
                    )
                    else -> env.primary(
                        "कुछ ठीक नहीं है — फिर देखें।",
                        "Something looks off — please check."
                    )
                }
            } else {
                env.scope.launch {
                    cancelAllReminders(env)
                    env.profileStore.update(
                        { registerBirth(it, birthDate, babyName, gender, weightKg, heightCm) },
                        profile
                    )
                }
                onSaved()
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    BloomOutlinedButton(
        text = env.primary("पीछे", "Back"),
        onClick = onBack,
        modifier = Modifier.fillMaxWidth()
    )

    if (showDate) {
        LaneBDatePicker(
            env = env, initial = LocalDate.ofEpochDay(dateEpochDay),
            onDismiss = { showDate = false },
            onPick = { dateEpochDay = it.toEpochDay(); showDate = false }
        )
    }
}

// -------------------------------------------------------------------- loss

@Composable
private fun LossPathway(
    env: AppEnv,
    onBack: () -> Unit,
    onExportJournal: () -> Unit,
    onPaused: () -> Unit,
    onStartNew: () -> Unit,
    onStop: () -> Unit
) {
    val today = LocalDate.now()
    LaneBHeader(
        env, "हमें बहुत खेद है", "We are so sorry",
        "यह पन्ना सिर्फ़ आपके लिए है। कोई जल्दी नहीं, कोई दबाव नहीं।",
        "This page is just for you. No hurry, and no pressure."
    )

    BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
        Text(
            env.primary(
                "गर्भावस्था का समाप्त होना आपकी ग़लती नहीं है। कई बार कारण पता भी नहीं चलता। " +
                    "दुख, खालीपन, गुस्सा या कुछ भी महसूस न होना — सब सामान्य है, और हर किसी का समय अलग होता है।",
                "A pregnancy ending is not your fault. Often there is no known reason. " +
                    "Grief, emptiness, anger, or feeling nothing at all — all of it is normal, and everyone heals at their own pace."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary(
                "अपने शरीर का भी ख़याल रखें: आराम करें, और अपनी दाई या डॉक्टर से जाँच ज़रूर कराएँ। " +
                    "अगर बहुत ज़्यादा ख़ून आए, तेज़ दर्द हो, बुखार हो या चक्कर आएँ, तो तुरंत चिकित्सा सहायता लें।",
                "Care for your body too: rest, and do see your midwife or doctor for a check. " +
                    "Get medical help at once for very heavy bleeding, strong pain, fever or faintness."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary(
                "किसी अपने से बात करना मदद कर सकता है — साथी, परिवार, दोस्त, या कोई सहायता समूह। " +
                    "अगर मन बहुत भारी लगे या खुद को नुक़सान पहुँचाने के विचार आएँ, तो कृपया तुरंत किसी भरोसेमंद व्यक्ति या चिकित्सक से संपर्क करें; आप अकेली नहीं हैं।",
                "Talking with someone you trust can help — a partner, family, a friend, or a support group. " +
                    "If things feel unbearable or thoughts of harming yourself come, please contact a trusted person or a clinician at once; you are not alone."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        StatusPill(
            text = env.primary(
                "मसौदा जानकारी — चिकित्सकीय समीक्षा बाकी है",
                "Draft wording — clinical review pending"
            ),
            tone = PillTone.Neutral
        )
    }
    Spacer(Modifier.height(20.dp))

    Text(
        env.primary("आपकी जानकारी, आपका फ़ैसला", "Your information, your decision"),
        style = MaterialTheme.typography.titleLarge
    )
    Spacer(Modifier.height(6.dp))
    Text(
        env.primary(
            "डायरी और फ़ोटो सिर्फ़ इस फ़ोन में हैं। आप उन्हें रख सकती हैं, सहेज सकती हैं, या मिटा सकती हैं — जब चाहें, तब।",
            "Your journal and photos are only on this phone. Keep them, save them, or delete them — whenever you wish."
        ),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(16.dp))

    MaaPrimaryButton(
        textHindi = env.primary("ट्रैकिंग रोकें — जानकारी रहेगी", "Pause tracking — keep my data"),
        onClick = {
            env.scope.launch {
                cancelAllReminders(env)
                env.profileStore.update(
                    { pauseTracking(it, Lifecycle.PAUSE_LOSS, today) }, env.profile
                )
            }
            onPaused()
        },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    Text(
        env.primary(
            "याद-दिलाना बंद हो जाएगा। डायरी और फ़ोटो वैसे ही रहेंगे।",
            "Reminders will stop. Your journal and photos stay as they are."
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(16.dp))
    MaaSecondaryButton(
        textHindi = env.primary("डायरी की फ़ाइल सहेजें", "Save a journal file"),
        onClick = onExportJournal,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    MaaSecondaryButton(
        textHindi = env.primary("फ़ोटो सहेजें या साझा करें", "Save or share my photos"),
        onClick = {
            val files = BumpFiles.filledSlots(env.context)
                .map { BumpFiles.slotFile(env.context, it) }
            if (files.isEmpty()) {
                // Nothing to share; the gallery explains itself.
                env.navigate(Route.Bump)
            } else {
                shareFiles(env, files, env.primary("फ़ोटो साझा करें", "Share photos"))
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(16.dp))
    BloomOutlinedButton(
        text = env.primary("जब तैयार हों — नई गर्भावस्था शुरू करें", "When you are ready — start a new pregnancy"),
        onClick = onStartNew,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    BloomOutlinedButton(
        text = env.primary("ट्रैकिंग बंद करें और जानकारी मिटाएँ", "Stop tracking and delete data"),
        onClick = onStop,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    TextButton(
        onClick = onBack,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    ) {
        Text(env.primary("पीछे जाएँ", "Go back"))
    }
}

// ------------------------------------------------------------- data helpers

/** Cancel the daily reminder and every appointment reminder. */
internal suspend fun cancelAllReminders(env: AppEnv) {
    ReminderWorker.schedule(env.context, enabled = false, discreet = true, hindi = env.hindi)
    val ids = env.appointmentDao.appointments().first().map { it.id }
    AppointmentReminderWorker.cancelAll(env.context, ids)
}

/**
 * Wipe pregnancy data (stop / start-new-with-delete). Keeps settings,
 * saved topics and contacts. With [keepJournalAndPhotos], the journal
 * and bump photos survive; everything else still goes.
 */
internal suspend fun wipePregnancyData(env: AppEnv, keepJournalAndPhotos: Boolean) {
    cancelAllReminders(env)
    env.dao.clearVisits()
    env.dao.clearChecklist()
    env.dao.clearSupplements()
    env.dao.clearMovement()
    env.dao.clearContractionSessions()
    env.dao.clearContractionEvents()
    env.dao.clearHealth()
    env.dao.clearSymptoms()
    env.dao.clearQuestions()
    env.dao.clearPlan()
    env.listsDao.clearAllItems()
    env.ultrasoundDao.clearAllRecords()
    env.appointmentDao.clearAllAppointments()
    env.birthPlanDao.clearAll()
    env.hospitalBagDao.clearAll()
    if (!keepJournalAndPhotos) {
        env.journalDao.clearAllEntries()
        BumpFiles.clearAll(env.context)
        com.maasaathi.app.data.MaaDatabase.get(env.context).bumpDao().clearAll()
    }
    // Kegel training/statistics survive stop/start-new, as in the original.
}

/** Journal + appointments export (the user's own file, via the picker). */
internal suspend fun buildJournalExportJson(env: AppEnv): String {
    val root = JSONObject()
    root.put("app", "bloom-journal")
    root.put("version", 1)
    root.put("journal", JSONArray().apply {
        env.journalDao.entries().first().forEach { entry ->
            put(JSONObject().apply {
                put("dateEpochDay", entry.dateEpochDay)
                put("timeMinutes", entry.timeMinutes ?: JSONObject.NULL)
                put("name", entry.name)
                put("details", entry.details)
                put("type", entry.type)
                put("subtype", entry.subtype)
            })
        }
    })
    root.put("appointments", JSONArray().apply {
        env.appointmentDao.appointments().first().forEach { appointment ->
            put(JSONObject().apply {
                put("title", appointment.title)
                put("dateEpochDay", appointment.dateEpochDay)
                put("timeMinutes", appointment.timeMinutes ?: JSONObject.NULL)
                put("place", appointment.place)
                put("notes", appointment.notes)
                put("reminderMinutesBefore",
                    appointment.reminderMinutesBefore ?: JSONObject.NULL)
                put("done", appointment.done)
            })
        }
    })
    return root.toString(2)
}
