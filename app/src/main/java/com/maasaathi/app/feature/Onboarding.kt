package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.BloomNotifications
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.rememberNotificationPermissionRequester
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomHeroVisual
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.CareThreadStep
import com.maasaathi.app.ui.components.HorizontalCareThread
import com.maasaathi.app.ui.components.KnotState
import com.maasaathi.app.ui.components.LanguageRow
import com.maasaathi.app.ui.components.ListenCircleButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.OfflineLine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Welcome (Stitch 01): editorial hero, English first, language choice as
 * calm cards. Only English and Hindi are selectable today; other locales
 * are named as coming soon rather than shown as dead rows.
 */
@Composable
fun OnboardingLanguageScreen(env: AppEnv) {
    var selected by rememberSaveable {
        mutableStateOf(if (env.profile.language == "hi") "hi" else "en")
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        // Asymmetric hero: words left, portrait arch right.
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1.15f).padding(top = 6.dp)) {
                BloomWordmark()
                Spacer(Modifier.height(18.dp))
                Text(
                    "Your pregnancy, beautifully in your pocket.",
                    style = MaterialTheme.typography.displaySmall,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Free · Works offline · No account",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.width(12.dp))
            BloomHeroVisual(
                modifier = Modifier.weight(0.85f), variant = 1,
            )
        }
        Spacer(Modifier.height(28.dp))
        Text("Choose your language", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(14.dp))
        LanguageRow(
            nativeName = "English", englishName = "English",
            selected = selected == "en",
            onClick = { selected = "en" },
            onListen = { env.speaker.speak("English", false) },
        )
        LanguageRow(
            nativeName = "हिन्दी", englishName = "Hindi",
            selected = selected == "hi",
            onClick = { selected = "hi" },
            onListen = { env.speaker.speak("हिन्दी", true) },
        )
        Text(
            "Español · Français · Português · العربية · Kiswahili — coming soon",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 10.dp),
        )
        Spacer(Modifier.height(8.dp))
        MaaPrimaryButton(
            textHindi = if (selected == "hi") "आगे बढ़ें" else "Continue",
            onClick = {
                env.updateProfile { it.copy(language = selected) }
                // Lane D: consent gate before the date step.
                env.navigate(Route.OnboardingConsent)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        // Lane D: skip/demo — browse a labelled sample week first.
        TextButton(
            onClick = {
                env.updateProfile {
                    it.copy(
                        language = selected, demoMode = true, onboarded = false,
                        dueDateEpochDay = demoDueDate().toEpochDay(),
                        dateMethod = "demo",
                    )
                }
                env.navigate(Route.Today)
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(
                if (selected == "hi") "पहले देख लूँ — डेमो (नमूना सप्ताह)"
                else "Just looking — try the demo (sample week)",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(8.dp))
        OfflineLine(Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(28.dp))
    }
}

/** Due date (Stitch 02): one question, choice cards, "I don't know" path. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingDateScreen(env: AppEnv) {
    // Reminders default on: ask for notification permission as onboarding
    // finishes (denial is graceful; Settings can re-ask / deep-link).
    val requestNotifications = rememberNotificationPermissionRequester { }
    var method by rememberSaveable { mutableStateOf("lmp") } // lmp | conception | due | estimate
    var pickedDate by rememberSaveable { mutableStateOf("") } // ISO
    var cycleLength by rememberSaveable { mutableIntStateOf(env.profile.cycleLengthDays.coerceIn(21, 35)) }
    var months by rememberSaveable { mutableIntStateOf(5) }
    var name by rememberSaveable { mutableStateOf(env.profile.name) }
    var showPicker by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf("") }
    val today = LocalDate.now()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(
                label = env.primary("पीछे", "Back"),
                onClick = { env.goBack() },
            )
            Spacer(Modifier.weight(1f))
            ListenCircleButton(
                onClick = {
                    env.speak(
                        "आपका शिशु कब आने वाला है? जो तरीका आसान लगे, वह चुनें। आप इसे कभी भी बदल सकती हैं।",
                        "When is your baby due? Choose what you know. You can change this anytime.",
                    )
                },
                contentDescription = env.primary("सुनें", "Listen"),
            )
        }
        HorizontalCareThread(
            steps = listOf(
                CareThreadStep(env.primary("भाषा", "Language"), "", KnotState.Done),
                CareThreadStep(env.primary("तारीख़", "Date"), "", KnotState.Current),
                CareThreadStep(env.primary("शुरू करें", "Start"), "", KnotState.Upcoming),
            ),
            modifier = Modifier.fillMaxWidth(),
            doneWord = env.primary("हो गई", "Done"),
            nextWord = env.primary("अगली", "Next"),
            upcomingWord = env.primary("आने वाली", "Upcoming"),
        )
        Spacer(Modifier.height(24.dp))
        Text(
            env.primary("आपका शिशु कब आने वाला है?", "When is your baby due?"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            env.primary(
                "जो पता हो, वही चुनें। आप इसे कभी भी बदल सकती हैं।",
                "Choose what you know. You can change this anytime.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(22.dp))

        ChoiceRow(
            title = env.primary("आख़िरी माहवारी का पहला दिन", "First day of my last period"),
            subtitle = env.primary("चक्र की लंबाई के अनुसार समायोजित", "Adjusted for your cycle length"),
            selected = method == "lmp", onClick = { method = "lmp"; error = "" },
        ) {
            if (method == "lmp") {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(14.dp))
                DateField(
                    env = env, pickedDate = pickedDate,
                    onClick = { showPicker = true },
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        env.primary("चक्र लंबाई: $cycleLength दिन", "Cycle length: $cycleLength days"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = { if (cycleLength > 21) cycleLength -= 1 },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) { Text("−") }
                        TextButton(
                            onClick = { if (cycleLength < 35) cycleLength += 1 },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) { Text("+") }
                    }
                }
            }
        }
        ChoiceRow(
            title = env.primary("गर्भधारण (कन्सेप्शन) की तारीख़", "Date of conception"),
            subtitle = env.primary("यदि आपको गर्भधारण या ओव्यूलेशन का दिन पता हो", "If you know your conception or ovulation date"),
            selected = method == "conception", onClick = { method = "conception"; error = "" },
        ) {
            if (method == "conception") {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(14.dp))
                DateField(
                    env = env, pickedDate = pickedDate,
                    onClick = { showPicker = true },
                )
            }
        }
        ChoiceRow(
            title = env.primary("मेरी दाई या डॉक्टर की दी तारीख़", "Due date from my clinician"),
            subtitle = "",
            selected = method == "due", onClick = { method = "due"; error = "" },
        ) {
            if (method == "due") {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(14.dp))
                DateField(
                    env = env, pickedDate = pickedDate,
                    onClick = { showPicker = true },
                )
            }
        }
        ChoiceRow(
            title = env.primary("मुझे अभी नहीं पता", "I don't know yet"),
            subtitle = env.primary(
                "हम धीरे से अंदाज़ा लगाएँगे और पहली जाँच में इसे ठीक कर लेंगे।",
                "We'll estimate gently and refine it at your first appointment.",
            ),
            selected = method == "estimate",
            onClick = { method = "estimate"; error = "" },
        ) {
            if (method == "estimate") {
                Spacer(Modifier.height(14.dp))
                Text(
                    env.primary(
                        "लगभग कितने महीने की गर्भावस्था है?",
                        "About how many months pregnant are you?",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(10.dp))
                (1..9).chunked(3).forEach { row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { m ->
                            FilterChip(
                                selected = months == m,
                                onClick = { months = m },
                                label = {
                                    Text("$m", style = MaterialTheme.typography.titleLarge)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                ),
                                modifier = Modifier.weight(1f).height(56.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        ChoiceRow(
            title = env.primary("अभी गर्भवती नहीं / तैयारी कर रही हूँ", "Planning / not pregnant yet"),
            subtitle = env.primary(
                "सप्ताह 4 से शुरू करके Bloom को आराम से देखें — बाद में कभी भी तारीख़ बदलें।",
                "Start gently at Week 4 to explore Bloom — update your date whenever ready.",
            ),
            selected = method == "planning",
            onClick = { method = "planning"; error = "" },
        )

        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge)
        }

        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text(env.primary("आपका नाम (चाहें तो)", "Your name (optional)")) },
            supportingText = {
                Text(env.primary(
                    "असली नाम देना ज़रूरी नहीं है।",
                    "You do not have to give your real name.",
                ))
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            env.primary(
                "यह तारीख़ बाद में बदल सकती हैं। अगली जाँच में अपनी दाई या डॉक्टर से इसकी पुष्टि कर लें।",
                "You can change this date later. Confirm it with your midwife or doctor at the next appointment.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(22.dp))
        MaaPrimaryButton(
            textHindi = env.primary("आगे बढ़ें", "Continue"),
            onClick = {
                val due: LocalDate? = when (method) {
                    "estimate" -> PregnancyMath.dueDateFromMonthsPregnant(months, today)
                    "planning" -> PregnancyMath.dueDateFromLmp(today.minusWeeks(3))
                    "conception" -> pickedDate.takeIf { it.isNotEmpty() }?.let {
                        val c = LocalDate.parse(it)
                        if (PregnancyMath.isPlausibleConception(c, today))
                            PregnancyMath.dueDateFromConception(c) else null
                    }
                    "lmp" -> pickedDate.takeIf { it.isNotEmpty() }?.let {
                        val lmp = LocalDate.parse(it)
                        if (PregnancyMath.isPlausibleLmp(lmp, today))
                            PregnancyMath.dueDateFromLmp(lmp, cycleLength) else null
                    }
                    else -> pickedDate.takeIf { it.isNotEmpty() }?.let {
                        val d = LocalDate.parse(it)
                        if (PregnancyMath.isPlausibleDueDate(d, today)) d else null
                    }
                }
                if (due == null) {
                    error = env.primary(
                        "कृपया सही तारीख़ चुनें। अगर पता न हो, तो ‘मुझे अभी नहीं पता’ चुनें।",
                        "Please choose a correct date. If you do not know, choose “I don't know yet.”",
                    )
                } else {
                    val firstRun = !env.profile.onboarded
                    env.updateProfile {
                        it.copy(
                            onboarded = true, name = name.trim(), demoMode = false,
                            dueDateEpochDay = due.toEpochDay(), dateMethod = method,
                            cycleLengthDays = cycleLength,
                        )
                    }
                    // Lane D: notification step on first run only;
                    // changing the date later goes straight back to Today.
                    env.navigate(if (firstRun) Route.OnboardingNotify else Route.Today)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        OfflineLine(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            text = env.primary(
                "इस फ़ोन में सुरक्षित · बिना इंटरनेट चलता है",
                "Saved on this phone · Works without internet",
            ),
        )
        Spacer(Modifier.height(28.dp))
    }

    if (showPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        pickedDate = Instant.ofEpochMilli(ms)
                            .atZone(ZoneId.of("UTC")).toLocalDate().toString()
                    }
                    showPicker = false
                }) { Text(env.primary("ठीक है", "OK")) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(env.primary("रद्द करें", "Cancel"))
                }
            },
        ) { DatePicker(state = state) }
    }
}

@Composable
private fun DateField(env: AppEnv, pickedDate: String, onClick: () -> Unit) {
    Text(
        env.primary("चुनी हुई तारीख़", "Selected date"),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(8.dp))
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = env.primary("तारीख़ चुनें", "Choose date")
            },
        shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (pickedDate.isEmpty()) env.primary("तारीख़ चुनें", "Choose date")
                else env.fmtDateShort(LocalDate.parse(pickedDate)),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            Icon(MaaIcons.Calendar, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun ChoiceRow(
    title: String, subtitle: String, selected: Boolean, onClick: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    Surface(
        modifier = Modifier.fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = title },
        shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    if (subtitle.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            subtitle, style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                if (selected) {
                    Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxSize()) {}
                        Icon(MaaIcons.Check, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Surface(
                        shape = CircleShape, color = Color.Transparent,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(30.dp),
                    ) {}
                }
            }
            content()
        }
    }
    Spacer(Modifier.height(14.dp))
}
