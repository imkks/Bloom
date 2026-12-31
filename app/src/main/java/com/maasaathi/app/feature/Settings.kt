package com.maasaathi.app.feature

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.supportedLanguages
import com.maasaathi.app.data.AppointmentReminderWorker
import com.maasaathi.app.data.BumpFiles
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.JournalEntry
import com.maasaathi.app.data.UserAppointment
import com.maasaathi.app.data.Contact
import com.maasaathi.app.data.PlanField
import com.maasaathi.app.data.Question
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.data.SupplementLog
import com.maasaathi.app.data.UltrasoundRecord
import com.maasaathi.app.data.UserListItem
import com.maasaathi.app.data.VisitRecord
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomGroupCard
import com.maasaathi.app.data.BackupJson
import com.maasaathi.app.data.AptTransfer
import com.maasaathi.app.data.BloomNotifications
import com.maasaathi.app.data.TransferException
import com.maasaathi.app.data.TransferStore
import com.maasaathi.app.data.rememberNotificationPermissionRequester
import com.maasaathi.app.ui.components.LanguageRow
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import kotlinx.coroutines.launch

// TODO(hosting): replace with the hosted privacy page URL once
// docs/privacy.html + docs/terms.html are published. Until then the
// row falls back to the in-app About text, which stays in place.
private const val PRIVACY_TERMS_URL = "https://TODO.example.com/bloom/privacy.html"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(env: AppEnv) {
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var showBackup by rememberSaveable { mutableStateOf(false) }
    var showEverydayMore by rememberSaveable { mutableStateOf(false) }
    // Real record counts for the delete-all consent dialog, loaded
    // when it opens (null while counting).
    var deleteCounts by remember { mutableStateOf<List<Pair<String, Int>>?>(null) }
    var showSetPin by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    var bloodSaved by remember { mutableStateOf(false) }
    val snackbarHost = remember { SnackbarHostState() }
    // Results surface as a snackbar over the current scroll position,
    // wherever the action was — not as text at the top of the screen.
    LaunchedEffect(message) {
        if (message.isNotEmpty()) {
            val shown = message
            snackbarHost.showSnackbar(shown)
            if (message == shown) message = ""
        }
    }
    var bloodGroup by rememberSaveable { mutableStateOf(env.profile.bloodGroup) }
    var facility by rememberSaveable { mutableStateOf(env.profile.facilityName) }
    var localDay by rememberSaveable { mutableStateOf(env.profile.localHealthDay) }
    var country by rememberSaveable { mutableStateOf(env.profile.country) }
    var emergencyNumber by rememberSaveable { mutableStateOf(env.profile.emergencyNumber) }

    var notifGranted by remember {
        mutableStateOf(BloomNotifications.hasPermission(env.context))
    }
    val requestNotifications = rememberNotificationPermissionRequester { granted ->
        notifGranted = granted
        if (!granted) {
            message = env.primary(
                "सूचना बंद है, इसलिए याद दिलाने वाले संदेश नहीं दिखेंगे। आप बाद में सिस्टम सेटिंग से चालू कर सकती हैं।",
                "Notifications are off, so reminders will not appear. You can turn them on later in system settings."
            )
        }
    }

    fun importSummary(result: TransferStore.ImportResult): String {
        val added = result.plan.addedRows
        val skipped = result.plan.skippedDuplicates
        val labels = mapOf(
            "visits" to ("जाँच" to "visits"), "checklist" to ("चेकलिस्ट" to "checklist"),
            "supplements" to ("गोली रिकॉर्ड" to "supplement days"),
            "movement" to ("हलचल सत्र" to "movement sessions"),
            "contractionSessions" to ("संकुचन सत्र" to "contraction sessions"),
            "contractionEvents" to ("संकुचन" to "contractions"),
            "health" to ("स्वास्थ्य रिकॉर्ड" to "health records"),
            "symptoms" to ("लक्षण रिकॉर्ड" to "symptom records"),
            "contacts" to ("संपर्क" to "contacts"),
            "savedTopics" to ("सहेजे विषय" to "saved topics"),
            "questions" to ("प्रश्न" to "questions"),
            "planFields" to ("योजना" to "plan fields"),
            "listItems" to ("सूची आइटम" to "list items"),
            "ultrasounds" to ("अल्ट्रासाउंड" to "ultrasounds"),
            "journal" to ("डायरी" to "journal entries"),
            "kegelTrainings" to ("केगल अभ्यास" to "kegel trainings"),
            "kegelStatistics" to ("केगल दिन" to "kegel days"),
            "bumpPhotos" to ("फ़ोटो" to "photos"),
            "appointments" to ("मुलाक़ातें" to "appointments"),
            "birthPlanSelections" to ("जन्म योजना" to "birth plan wishes"),
            "hospitalBagItems" to ("अस्पताल बैग" to "hospital bag items")
        )
        val detail = result.plan.addedCounts().entries.joinToString(", ") { (k, n) ->
            val label = labels[k]?.let { if (env.hindi) it.first else it.second } ?: k
            "$n $label"
        }
        return when {
            added == 0 && result.bumpPhotosWritten == 0 -> env.primary(
                "सब कुछ पहले से मौजूद था — कुछ नया नहीं जोड़ा गया ($skipped दोहराए रिकॉर्ड छोड़े गए)।",
                "Everything was already here — nothing new was added ($skipped duplicates skipped)."
            )
            env.hindi -> "जानकारी वापस आ गई $added रिकॉर्ड जोड़े गए" +
                (if (detail.isNotEmpty()) " ($detail)" else "") +
                (if (result.bumpPhotosWritten > 0)
                    ", ${result.bumpPhotosWritten} फ़ोटो" else "") +
                (if (skipped > 0) "; $skipped दोहराए रिकॉर्ड छोड़े गए" else "") +
                "। आयात से पहले की जानकारी का बैकअप अपने आप सहेज लिया गया है।"
            else -> "Data restored $added records added" +
                (if (detail.isNotEmpty()) " ($detail)" else "") +
                (if (result.bumpPhotosWritten > 0)
                    ", ${result.bumpPhotosWritten} photos" else "") +
                (if (skipped > 0) "; $skipped duplicates skipped" else "") +
                ". A backup of your previous data was saved automatically."
        }
    }

    fun readCapped(uri: android.net.Uri, cap: Int): ByteArray {
        val input = env.context.contentResolver.openInputStream(uri)
            ?: throw TransferException("Could not open this file")
        return input.use { stream ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(64 * 1024)
            var total = 0
            while (true) {
                val n = stream.read(buffer)
                if (n < 0) break
                total += n
                if (total > cap) throw TransferException("This file is too large")
                out.write(buffer, 0, n)
            }
            out.toByteArray()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            env.scope.launch {
                try {
                    val json = TransferStore.exportBackupJson(env.context)
                    env.context.contentResolver.openOutputStream(uri)?.use {
                        it.write(json.toByteArray(Charsets.UTF_8))
                    }
                    message = env.primary("बैकअप सहेज लिया गया", "Backup saved")
                } catch (e: Exception) {
                    message = env.primary("बैकअप नहीं बन पाया। फिर कोशिश करें।",
                        "Backup failed. Please try again.")
                }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            env.scope.launch {
                try {
                    val text = readCapped(uri, BackupJson.MAX_FILE_BYTES)
                        .toString(Charsets.UTF_8)
                    val result = TransferStore.importBackup(env.context, text)
                    message = importSummary(result)
                } catch (e: TransferException) {
                    message = env.primary(
                        "यह फ़ाइल पढ़ नहीं पाए। सही बैकअप फ़ाइल चुनें। आपकी जानकारी नहीं बदली है।",
                        e.message ?: "Could not read this file."
                    )
                } catch (e: Exception) {
                    message = env.primary(
                        "यह फ़ाइल पढ़ नहीं पाए। सही बैकअप फ़ाइल चुनें। आपकी जानकारी नहीं बदली है।",
                        "Could not read this file. Choose a valid backup file. Your data was not changed."
                    )
                }
            }
        }
    }
    val aptImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            env.scope.launch {
                try {
                    val bytes = readCapped(uri, AptTransfer.MAX_ZIP_BYTES)
                    val result = TransferStore.importApt(env.context, bytes)
                    message = importSummary(result)
                } catch (e: TransferException) {
                    message = env.primary(
                        "यह ट्रांसफ़र फ़ाइल पढ़ नहीं पाए। आपकी जानकारी नहीं बदली है।",
                        e.message ?: "Could not read this transfer file."
                    )
                } catch (e: Exception) {
                    message = env.primary(
                        "यह ट्रांसफ़र फ़ाइल पढ़ नहीं पाए। आपकी जानकारी नहीं बदली है।",
                        "Could not read this transfer file. Your data was not changed."
                    )
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("सेटिंग", "Settings"),
            style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))
        BloomGroupCard(env.primary("रोज़ की सेटिंग", "Everyday")) {
        Text(env.primary("भाषा", "Language"), style = MaterialTheme.typography.titleMedium)
        supportedLanguages.filter { it.available }.forEach { option ->
            LanguageRow(
                nativeName = option.nativeName, englishName = option.englishName,
                selected = env.profile.language == option.code,
                onClick = { env.updateProfile { it.copy(language = option.code) } },
                onListen = { env.speaker.speak(option.nativeName, option.code == "hi") }
            )
        }
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = { showEverydayMore = !showEverydayMore },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(
                if (showEverydayMore) env.primary("कम दिखाएँ", "Show less")
                else env.primary(
                    "और विकल्प · अक्षर, दिखावट, इकाइयाँ",
                    "More choices · text size, appearance, units",
                ),
            )
        }
        if (showEverydayMore) {
        Spacer(Modifier.height(8.dp))
        Text(env.primary("अक्षरों का आकार", "Text size"),
            style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            listOf(1.0f to env.primary("सामान्य", "Normal"),
                   1.2f to env.primary("बड़ा", "Large"),
                   1.45f to env.primary("बहुत बड़ा", "Extra large")).forEach { (scale, label) ->
                FilterChip(
                    selected = env.profile.textScale == scale,
                    onClick = { env.updateProfile { it.copy(textScale = scale) } },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).padding(end = 8.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(env.primary("दिखावट", "Appearance"),
            style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                listOf(
                    Triple("system", env.primary("सिस्टम", "System"), MaaIcons.Settings),
                    Triple("light", env.primary("दिन", "Light"), MaaIcons.Sun),
                    Triple("dark", env.primary("रात", "Dark"), MaaIcons.Moon),
                ).forEach { (mode, label, icon) ->
                    FilterChip(
                        selected = env.profile.themeMode == mode,
                        onClick = { env.updateProfile { it.copy(themeMode = mode) } },
                        label = { Text(label) },
                        leadingIcon = {
                            Icon(icon, contentDescription = null,
                                modifier = Modifier.height(20.dp))
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).padding(end = 8.dp),
                    )
                }
            }
        Spacer(Modifier.height(8.dp))
        Text(env.primary("इकाइयाँ", "Units"), style = MaterialTheme.typography.titleMedium)
        Text(env.primary("वज़न", "Weight"), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            listOf("kg", "lb").forEach { unit ->
                FilterChip(
                    selected = env.profile.weightUnit == unit,
                    onClick = { env.updateProfile { it.copy(weightUnit = unit) } },
                    label = { Text(unit) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).padding(end = 8.dp)
                )
            }
        }
        Text(env.primary("लंबाई", "Length"), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            listOf("cm", "in").forEach { unit ->
                FilterChip(
                    selected = env.profile.lengthUnit == unit,
                    onClick = { env.updateProfile { it.copy(lengthUnit = unit) } },
                    label = { Text(unit) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).padding(end = 8.dp)
                )
            }
        }
        }
        SettingSwitch(
            env,
            hi = "कम गति", en = "Reduce motion",
            subHi = "कम एनिमेशन",
            subEn = "Less animation",
            checked = env.profile.reducedMotion,
            onChange = { on -> env.updateProfile { it.copy(reducedMotion = on) } }
        )
        Spacer(Modifier.height(8.dp))
        SettingSwitch(
            env,
            hi = "याद दिलाना", en = "Reminders",
            subHi = "रोज़ एक सूचना",
            subEn = "One a day",
            checked = env.profile.remindersEnabled,
            onChange = { on ->
                env.updateProfile { it.copy(remindersEnabled = on) }
                // Ask for POST_NOTIFICATIONS at the moment reminders are
                // turned on; denial is explained, never punished.
                if (on && !notifGranted) requestNotifications()
            }
        )
        SettingSwitch(
            env,
            hi = "हफ़्ते की सूचना", en = "Weekly update",
            subHi = "नए हफ़्ते के पहले दिन",
            subEn = "First day of each week",
            checked = env.profile.anniversaryEnabled,
            onChange = { on ->
                env.updateProfile { it.copy(anniversaryEnabled = on) }
                if (on && env.profile.remindersEnabled && !notifGranted) {
                    requestNotifications()
                }
            }
        )
        if (env.profile.remindersEnabled && !notifGranted) {
            Text(
                env.primary(
                    "सूचनाएँ सिस्टम में बंद हैं, इसलिए याद दिलाने वाले संदेश नहीं दिखेंगे।",
                    "Notifications are off in system settings, so reminders will not appear."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(8.dp))
            MaaSecondaryButton(
                textHindi = env.primary("सूचना की अनुमति दें", "Allow notifications"),
                textEnglish = env.secondary("सूचना की अनुमति दें", "Allow notifications"),
                onClick = { requestNotifications() },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            MaaSecondaryButton(
                textHindi = env.primary("सिस्टम सेटिंग खोलें", "Open system settings"),
                textEnglish = env.secondary("सिस्टम सेटिंग खोलें", "Open system settings"),
                onClick = { BloomNotifications.openNotificationSettings(env.context) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }
        SettingSwitch(
            env,
            hi = "गोपनीय सूचना", en = "Discreet notifications",
            subHi = "लॉक स्क्रीन पर कोई जानकारी नहीं",
            subEn = "Nothing on the lock screen",
            checked = env.profile.discreetNotifications,
            onChange = { on -> env.updateProfile { it.copy(discreetNotifications = on) } }
        )
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("आपकी जानकारी", "Your information")) {
        Text(
            env.primary("रक्त समूह (अगर पता हो)", "Blood group (if known)"),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            val groups = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
            // A value saved before chips existed stays visible/selectable.
            val shown = if (bloodGroup.isNotBlank() && bloodGroup !in groups)
                groups + bloodGroup else groups
            // Chips save on tap, like every other instant setting —
            // no separate Save needed for the blood group.
            fun saveBloodGroup(value: String) {
                bloodGroup = value
                env.updateProfile { it.copy(bloodGroup = value) }
                bloodSaved = true
            }
            shown.forEach { group ->
                FilterChip(
                    selected = bloodGroup == group,
                    onClick = {
                        saveBloodGroup(if (bloodGroup == group) "" else group)
                    },
                    label = { Text(group) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            FilterChip(
                selected = bloodGroup.isBlank(),
                onClick = { saveBloodGroup("") },
                label = { Text(env.primary("पता नहीं", "Not known")) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
        if (bloodSaved) {
            Text(
                if (bloodGroup.isBlank())
                    env.primary("✓ रक्त समूह खाली सहेजा गया", "✓ Blood group saved as not known")
                else env.primary(
                    "✓ रक्त समूह $bloodGroup सहेजा गया",
                    "✓ Blood group $bloodGroup saved",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp).semantics {
                    liveRegion = LiveRegionMode.Polite
                },
            )
        }
        Spacer(Modifier.height(8.dp))
        FormField(env, "क्लिनिक, अस्पताल या जन्म केंद्र का नाम",
            "Clinic, hospital or birth centre name", facility) { facility = it }
        FormField(env, "स्थानीय क्लिनिक दिवस (वैकल्पिक, जैसे मंगलवार क्लिनिक)",
            "Local clinic day (optional, e.g. Tuesday clinic)", localDay) { localDay = it }
        FormField(env, "देश", "Country", country) { country = it }
        FormField(env, "आपातकालीन नंबर (आपके देश का)",
            "Emergency number (for your country)", emergencyNumber) { emergencyNumber = it }
        Text(
            env.primary(
                "सही नंबर आप भरें — Bloom कोई नंबर खुद नहीं मानता।",
                "Enter the right number — Bloom never assumes one."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        MaaPrimaryButton(
            textHindi = env.primary("जानकारी सहेजें", "Save information"),
            textEnglish = env.secondary("जानकारी सहेजें", "Save information"),
            onClick = {
                env.updateProfile {
                    it.copy(bloodGroup = bloodGroup.trim(), facilityName = facility.trim(),
                        localHealthDay = localDay.trim(), country = country.trim(),
                        emergencyNumber = emergencyNumber.trim())
                }
                message = env.primary("सहेज लिया गया", "Saved")
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        MaaSecondaryButton(
            textHindi = env.primary("तारीख़ बदलें", "Change pregnancy date"),
            textEnglish = env.secondary("तारीख़ बदलें", "Change pregnancy date"),
            onClick = { env.navigate(Route.OnboardingDate) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Text(env.primary("आपकी यात्रा", "Your journey"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("यात्रा के विकल्प खोलें", "Open journey options"),
            textEnglish = env.secondary("यात्रा के विकल्प खोलें", "Open journey options"),
            onClick = { env.navigate(Route.Lifecycle) },
            modifier = Modifier.fillMaxWidth()
        )
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("बैकअप और जानकारी ले जाना", "Backup & move data")) {
        TextButton(
            onClick = { showBackup = !showBackup },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(
                if (showBackup) env.primary("छिपाएँ", "Hide")
                else env.primary(
                    "दिखाएँ · प्रति सहेजें या वापस लाएँ",
                    "Show · save or restore a copy",
                ),
            )
        }
        if (showBackup) {
        Text(
            env.primary(
                "पूरा बैकअप = सब कुछ। फ़ाइल आपके पास रहती है।",
                "Complete backup = everything. The file stays with you."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            env.primary(
                "सादा पाठ, कोई पासवर्ड नहीं। सुरक्षित जगह रखें।",
                "Plain text, no password. Keep it somewhere safe."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("पूरी जानकारी की प्रति सहेजें", "Save a copy of everything"),
            textEnglish = env.secondary("पूरी जानकारी की प्रति सहेजें", "Save a copy of everything"),
            onClick = { exportLauncher.launch("bloom-backup.json") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("बैकअप से जानकारी वापस लाएँ", "Restore from backup"),
            textEnglish = env.secondary("बैकअप से जानकारी वापस लाएँ", "Restore from backup"),
            onClick = {
                importLauncher.launch(arrayOf("application/json", "text/plain"))
            },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            env.primary(
                "नई जानकारी जुड़ती है, दोहराव नहीं।",
                "Merges in — no duplicates."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(env.primary("दूसरे ऐप से / दूसरे ऐप को", "Move between apps"),
            style = MaterialTheme.typography.titleMedium)
        Text(
            env.primary(
                "Pregnancy ऐप के लिए, फ़ोटो सहित। जन्म योजना, बैग, सूचियाँ और मुलाक़ातें इसमें नहीं जातीं — उनके लिए ऊपर वाला पूरा बैकअप।",
                "For the Pregnancy app, photos included. Birth plan, bags, lists and appointments stay out — use the complete backup above for everything."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("Pregnancy ऐप से जानकारी लाएँ", "Bring data from the Pregnancy app"),
            textEnglish = env.secondary("Pregnancy ऐप से जानकारी लाएँ", "Bring data from the Pregnancy app"),
            onClick = { aptImportLauncher.launch(arrayOf("*/*")) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("Pregnancy ऐप के लिए भेजें", "Share for the Pregnancy app"),
            textEnglish = env.secondary("Pregnancy ऐप के लिए भेजें", "Share for the Pregnancy app"),
            onClick = {
                env.scope.launch {
                    try {
                        val intent = TransferStore.aptShareIntent(env.context)
                        env.context.startActivity(
                            Intent.createChooser(intent, env.primary("Pregnancy ऐप के लिए भेजें", "Share for the Pregnancy app"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (e: Exception) {
                        message = env.primary("फ़ाइल नहीं बन पाई। फिर कोशिश करें।",
                            "Could not create the file. Please try again.")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("डॉक्टर/परिवार के लिए फ़ाइलें भेजें", "Share files for doctor / family"),
            textEnglish = env.secondary("डॉक्टर/परिवार के लिए फ़ाइलें भेजें", "Share files for doctor / family"),
            onClick = {
                env.scope.launch {
                    try {
                        val intent = TransferStore.csvShareIntent(env.context)
                        env.context.startActivity(
                            Intent.createChooser(intent, env.primary("डॉक्टर/परिवार के लिए फ़ाइलें", "Files for doctor / family"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (e: Exception) {
                        message = env.primary("फ़ाइलें नहीं बन पाईं। फिर कोशिश करें।",
                            "Could not create the files. Please try again.")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        }
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("गोपनीयता", "Privacy")) {
        SettingSwitch(
            env,
            hi = "ऐप लॉक (4-अंक पिन)", en = "Privacy PIN lock",
            subHi = "साझा फ़ोन के लिए 4-अंक पिन",
            subEn = "4-digit PIN for a shared phone",
            checked = env.profile.appLockEnabled && env.profile.appLockPinHash.isNotBlank(),
            onChange = { on ->
                if (on) {
                    showSetPin = true
                } else {
                    env.updateProfile { it.copy(appLockEnabled = false, appLockPinHash = "") }
                    message = env.primary("ऐप लॉक बंद कर दिया गया।", "Privacy PIN lock turned off.")
                }
            },
        )
        if (env.profile.appLockEnabled && env.profile.appLockPinHash.isNotBlank()) {
            MaaSecondaryButton(
                textHindi = env.primary("पिन बदलें", "Change PIN"),
                onClick = { showSetPin = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("सारी जानकारी मिटाएँ", "Delete all data"),
            textEnglish = env.secondary("सारी जानकारी मिटाएँ", "Delete all data"),
            onClick = { showDelete = true },
            modifier = Modifier.fillMaxWidth()
        )
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("Bloom के बारे में", "About")) {
        // The single legal row. Hosted page once published (TODO above);
        // in-app About text remains until then and as the offline copy.
        MaaSecondaryButton(
            textHindi = env.primary("गोपनीयता और शर्तें", "Privacy & terms"),
            textEnglish = env.secondary("गोपनीयता और शर्तें", "Privacy & terms"),
            onClick = {
                // Placeholder URL: stay in-app until hosting is live.
                if (PRIVACY_TERMS_URL.contains("TODO")) {
                    env.navigate(Route.AboutDisclaimer)
                    return@MaaSecondaryButton
                }
                try {
                    env.context.startActivity(
                        Intent(Intent.ACTION_VIEW, android.net.Uri.parse(PRIVACY_TERMS_URL))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (_: Exception) {
                    env.navigate(Route.AboutDisclaimer)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        // The two hard disclosures, in-app until the hosted pages are
        // live (the consent/About text lives in OnboardingExtras).
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary(
                "चित्र ज़रूरत पर डाउनलोड होते हैं। हर डाउनलोड में चित्र सेवा (CDN) को आपका IP पता, डिवाइस की जानकारी (user-agent), फ़ाइल और समय दिखता है — आपके रिकॉर्ड कभी नहीं।",
                "Illustrations download as needed. Each download shows the picture service (CDN) your IP address, device details (user-agent), file and time — never your records.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "स्वास्थ्य जानकारी अभी प्रारूप है — चिकित्सकीय समीक्षा बाकी है। यह सामान्य जानकारी है, चिकित्सा सलाह नहीं।",
                "Health content is a draft, pending clinical review. General information, not medical advice.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        MaaSecondaryButton(
            textHindi = env.primary("Bloom को रेट करें · सुझाव भेजें", "Rate Bloom · send feedback"),
            textEnglish = env.secondary("Bloom को रेट करें", "Rate Bloom"),
            onClick = {
                // User-initiated store link only.
                val pkg = env.context.packageName
                val market = Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse("market://details?id=$pkg")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    env.context.startActivity(market)
                } catch (_: Exception) {
                    try {
                        env.context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                android.net.Uri.parse(
                                    "https://play.google.com/store/apps/details?id=$pkg"
                                )
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (_: Exception) { }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        }
        Spacer(Modifier.height(24.dp))
    }
    SnackbarHost(
        hostState = snackbarHost,
        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
    )
    }

    if (showSetPin) {
        SetPinDialog(
            hindi = env.hindi,
            onDismiss = { showSetPin = false },
            onConfirmHash = { hash ->
                showSetPin = false
                env.updateProfile { it.copy(appLockEnabled = true, appLockPinHash = hash) }
                message = env.primary("गोपनीयता पिन चालू हो गया", "Privacy PIN lock enabled")
            },
        )
    }

    // Count what delete-all will actually remove, per record type,
    // so consent is informed (export queries have no LIMIT).
    LaunchedEffect(showDelete) {
        if (!showDelete) return@LaunchedEffect
        deleteCounts = null
        fun label(hi: String, en: String) = env.primary(hi, en)
        deleteCounts = listOf(
            label("जाँच रिकॉर्ड", "check-up records") to env.dao.exportVisits().size,
            label("चेकलिस्ट", "checklist items") to env.dao.exportChecklist().size,
            label("गोली रिकॉर्ड", "supplement days") to env.dao.exportSupplements().size,
            label("हलचल सत्र", "movement sessions") to env.dao.exportMovement().size,
            label("संकुचन सत्र", "contraction sessions") to
                env.dao.exportContractionSessions().size,
            label("संकुचन", "contractions") to env.dao.exportContractionEvents().size,
            label("स्वास्थ्य रिकॉर्ड", "health records") to env.dao.exportHealth().size,
            label("लक्षण रिकॉर्ड", "symptom records") to env.dao.exportSymptoms().size,
            label("संपर्क", "contacts") to env.dao.exportContacts().size,
            label("सहेजे विषय", "saved topics") to env.dao.exportSavedTopics().size,
            label("प्रश्न", "questions") to env.dao.exportQuestions().size,
            label("योजना", "plan fields") to env.dao.exportPlanFields().size,
            label("सूची आइटम", "list items") to env.listsDao.exportAll().size,
            label("अल्ट्रासाउंड", "ultrasounds") to env.ultrasoundDao.exportAll().size,
            label("डायरी", "journal entries") to env.journalDao.exportAll().size,
            label("मुलाक़ातें", "appointments") to env.appointmentDao.exportAll().size,
            label("जन्म योजना इच्छाएँ", "birth plan wishes") to
                env.birthPlanDao.exportAll().size,
            label("अस्पताल बैग सामान", "hospital bag items") to
                env.hospitalBagDao.exportAll().size,
        ).filter { it.second > 0 }
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(env.primary("सारी जानकारी मिटाएँ?", "Delete all data?")) },
            text = {
                Column {
                    val counts = deleteCounts
                    Text(
                        when {
                            counts == null -> env.primary(
                                "गिन रहे हैं…",
                                "Counting…",
                            )
                            counts.isEmpty() -> env.primary(
                                "अभी कोई रिकॉर्ड नहीं है।",
                                "No records saved yet.",
                            )
                            else -> env.primary(
                                "यह मिट जाएगा: ",
                                "This will delete: ",
                            ) + counts.joinToString(", ") { "${it.second} ${it.first}" } + "."
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(env.primary(
                        "साथ में पेट की फ़ोटो, केगल रिकॉर्ड, आपकी जानकारी और सेटिंग भी मिटेंगी। मिटी जानकारी वापस नहीं आएगी। क्या आप सच में मिटाना चाहती हैं?",
                        "Bump photos, kegel records, your profile and settings go too. Deleted data cannot be brought back. Are you sure you want to delete it?"
                    ))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    env.scope.launch {
                        cancelAllReminders(env)
                        env.dao.clearAll()
                        env.listsDao.clearAllItems()
                        env.ultrasoundDao.clearAllRecords()
                        TransferStore.clearBumpAndExportFiles(env.context)
                        env.journalDao.clearAllEntries()
                        env.appointmentDao.clearAllAppointments()
                        env.birthPlanDao.clearAll()
                        env.hospitalBagDao.clearAll()
                        BumpFiles.clearAll(env.context)
                        // The whole app cache goes too: cached
                        // illustrations (current bloom_cdn_v2 and the
                        // legacy bloom_cdn), the shared week-card
                        // image, and temporary bump camera/import
                        // files — nothing of the user remains cached.
                        env.context.cacheDir.listFiles()?.forEach {
                            it.deleteRecursively()
                        }
                        env.profileStore.clear()
                        env.resetTo(Route.OnboardingLanguage)
                    }
                }) { Text(env.primary("हाँ, मिटाएँ", "Yes, delete")) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) {
                    Text(env.primary("जानकारी रखें", "Keep my data"))
                }
            }
        )
    }
}

@Composable
private fun SettingSwitch(
    env: AppEnv, hi: String, en: String, subHi: String, subEn: String,
    checked: Boolean, onChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .toggleable(
                value = checked,
                role = androidx.compose.ui.semantics.Role.Switch,
                onValueChange = onChange,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(env.primary(hi, en), style = MaterialTheme.typography.titleMedium)
            Text(env.primary(subHi, subEn), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
