package com.maasaathi.app.feature

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.SizeLens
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

@Composable
fun SettingsScreen(env: AppEnv) {
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var showSetPin by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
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
            env.hindi -> "जानकारी वापस आ गई ✓ $added रिकॉर्ड जोड़े गए" +
                (if (detail.isNotEmpty()) " ($detail)" else "") +
                (if (result.bumpPhotosWritten > 0)
                    ", ${result.bumpPhotosWritten} फ़ोटो" else "") +
                (if (skipped > 0) "; $skipped दोहराए रिकॉर्ड छोड़े गए" else "") +
                "। आयात से पहले की जानकारी का बैकअप अपने आप सहेज लिया गया है।"
            else -> "Data restored ✓ $added records added" +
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
                    message = env.primary("बैकअप सहेज लिया गया ✓", "Backup saved ✓")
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

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Text(env.primary("सेटिंग", "Settings"),
            style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(20.dp))
        BloomGroupCard(env.primary("भाषा और अक्षर", "Language & text")) {
        Text(env.primary("भाषा", "Language"), style = MaterialTheme.typography.titleMedium)
        Text(
            env.primary(
                "Bloom अंग्रेज़ी और हिन्दी में उपलब्ध है। अन्य भाषाएँ जल्द आ रही हैं।",
                "Bloom is available in English and Hindi. More languages are coming soon."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        supportedLanguages.forEach { option ->
            if (option.available) {
                LanguageRow(
                    nativeName = option.nativeName, englishName = option.englishName,
                    selected = env.profile.language == option.code,
                    onClick = { env.updateProfile { it.copy(language = option.code) } },
                    onListen = { env.speaker.speak(option.nativeName, option.code == "hi") }
                )
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(option.nativeName, style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(option.englishName, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        env.primary("जल्द आ रही है", "Coming soon"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(env.primary("अक्षरों का आकार", "Text size"),
            style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            listOf(1.0f to env.primary("सामान्य", "Normal"),
                   1.2f to env.primary("बड़ा", "Large"),
                   1.45f to env.primary("बहुत बड़ा", "Extra large")).forEach { (scale, label) ->
                FilterChip(
                    selected = env.profile.textScale == scale,
                    onClick = { env.updateProfile { it.copy(textScale = scale) } },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f).height(56.dp).padding(end = 8.dp)
                )
            }
        }
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("दिखावट", "Appearance")) {
            Text(
                env.primary(
                    "रात में आँखों के लिए नरम गहरा रंग। सिस्टम चुनने पर फ़ोन की सेटिंग चलेगी।",
                    "A soft plum-night for night use. System follows your phone.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
                        modifier = Modifier.weight(1f).height(56.dp).padding(end = 8.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                env.primary("शिशु आकार तुलना", "Baby size comparison lens"),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                SizeLens.entries.forEach { option ->
                    FilterChip(
                        selected = env.profile.sizeGuideLens == option.key,
                        onClick = { env.updateProfile { it.copy(sizeGuideLens = option.key) } },
                        label = { Text(env.primary(option.labelHi, option.labelEn)) },
                        modifier = Modifier.weight(1f).height(52.dp).padding(end = 8.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("इकाइयाँ और याद", "Units & reminders")) {
        Text(env.primary("इकाइयाँ", "Units"), style = MaterialTheme.typography.titleMedium)
        Text(env.primary("वज़न", "Weight"), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            listOf("kg", "lb").forEach { unit ->
                FilterChip(
                    selected = env.profile.weightUnit == unit,
                    onClick = { env.updateProfile { it.copy(weightUnit = unit) } },
                    label = { Text(unit) },
                    modifier = Modifier.weight(1f).height(56.dp).padding(end = 8.dp)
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
                    modifier = Modifier.weight(1f).height(56.dp).padding(end = 8.dp)
                )
            }
        }
        SettingSwitch(
            env,
            hi = "कम गति (मोशन)", en = "Reduce motion",
            subHi = "ऐप में एनिमेशन कम करें",
            subEn = "Calmer animations across Bloom",
            checked = env.profile.reducedMotion,
            onChange = { on -> env.updateProfile { it.copy(reducedMotion = on) } }
        )
        Spacer(Modifier.height(8.dp))
        SettingSwitch(
            env,
            hi = "याद दिलाना", en = "Reminders",
            subHi = "रोज़ एक छोटा याद दिलाने वाला संदेश",
            subEn = "One gentle reminder each day",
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
            subHi = "हर नए हफ़्ते के पहले दिन एक सूचना",
            subEn = "One notification on the first day of each new week",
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
            subHi = "बंद स्क्रीन पर गर्भावस्था की जानकारी नहीं दिखेगी",
            subEn = "No pregnancy details on the lock screen",
            checked = env.profile.discreetNotifications,
            onChange = { on -> env.updateProfile { it.copy(discreetNotifications = on) } }
        )
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("आपकी जानकारी", "Your information")) {
        FormField(env, "रक्त समूह (अगर पता हो)", "Blood group (if known)", bloodGroup) { bloodGroup = it }
        FormField(env, "क्लिनिक, अस्पताल या जन्म केंद्र का नाम",
            "Clinic, hospital or birth centre name", facility) { facility = it }
        FormField(env, "स्थानीय क्लिनिक दिवस (वैकल्पिक, जैसे मंगलवार क्लिनिक)",
            "Local clinic day (optional, e.g. Tuesday clinic)", localDay) { localDay = it }
        FormField(env, "देश", "Country", country) { country = it }
        FormField(env, "आपातकालीन नंबर (आपके देश का)",
            "Emergency number (for your country)", emergencyNumber) { emergencyNumber = it }
        Text(
            env.primary(
                "आपात स्थिति में अपने देश की आपातकालीन सेवा, दाई या डॉक्टर को फ़ोन करें। Bloom कोई नंबर खुद नहीं मानता — सही नंबर आप यहाँ भरें।",
                "In an emergency, call your local emergency services, midwife or doctor. Bloom never assumes a number — enter the right one for where you live."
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
                message = env.primary("सहेज लिया गया ✓", "Saved ✓")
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
        Text(env.primary("आपकी यात्रा", "Your journey"), style = MaterialTheme.typography.titleLarge)
        Text(
            env.primary(
                "शिशु आ गया हो, विराम चाहिए हो, या ट्रैकिंग बंद करनी हो — हर कदम आपके नियंत्रण में।",
                "If your baby has arrived, you need a pause, or you want to stop tracking — every step is in your control."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("यात्रा के विकल्प खोलें", "Open journey options"),
            textEnglish = env.secondary("यात्रा के विकल्प खोलें", "Open journey options"),
            onClick = { env.navigate(Route.Lifecycle) },
            modifier = Modifier.fillMaxWidth()
        )
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("बैकअप और ट्रांसफ़र", "Backup & transfer")) {
        Text(
            env.primary(
                "बैकअप में आपकी सारी जानकारी होती है — जाँच, हलचल, संकुचन, स्वास्थ्य, लक्षण, डायरी, केगल, सूचियाँ और अल्ट्रासाउंड। फ़ाइल आपके पास रहेगी; ऐप खुद कुछ नहीं भेजता।",
                "A backup contains everything — visits, movement, contractions, health, symptoms, journal, kegel, lists and ultrasounds. The file stays with you; the app sends nothing by itself."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            env.primary(
                "⚠ बैकअप फ़ाइल में स्वास्थ्य जानकारी सादे पाठ में होती है (कोई पासवर्ड नहीं)। इसे सुरक्षित जगह रखें और केवल भरोसेमंद लोगों को भेजें।",
                "⚠ The backup file contains your health information as plain text (no password). Keep it somewhere safe and only share it with people you trust."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("बैकअप फ़ाइल बनाएँ", "Create backup file"),
            textEnglish = env.secondary("बैकअप फ़ाइल बनाएँ", "Create backup file"),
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
                "वापस लाने पर नई जानकारी जुड़ती है, दोहराए रिकॉर्ड नहीं बनते, और आयात से पहले आपकी मौजूदा जानकारी का बैकअप अपने आप बन जाता है।",
                "Restoring merges new records without duplicates, and a backup of your current data is saved automatically before anything changes."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(env.primary("दूसरे ऐप से / दूसरे ऐप को", "Move between apps"),
            style = MaterialTheme.typography.titleMedium)
        Text(
            env.primary(
                "Pregnancy ऐप की .apt ट्रांसफ़र फ़ाइल यहाँ लाएँ, या Bloom की जानकारी .apt फ़ाइल के रूप में भेजें (फ़ोटो सहित)। CSV फ़ाइलें डॉक्टर या परिवार के साथ साझा करने के लिए हैं।",
                "Bring in a .apt transfer file from the Pregnancy app, or send your Bloom data as a .apt file (photos included). CSV files are for sharing with your doctor or family."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary(".apt फ़ाइल लाएँ", "Import .apt file"),
            textEnglish = env.secondary(".apt फ़ाइल लाएँ", "Import .apt file"),
            onClick = { aptImportLauncher.launch(arrayOf("*/*")) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary(".apt फ़ाइल भेजें", "Share .apt file"),
            textEnglish = env.secondary(".apt फ़ाइल भेजें", "Share .apt file"),
            onClick = {
                env.scope.launch {
                    try {
                        val intent = TransferStore.aptShareIntent(env.context)
                        env.context.startActivity(
                            Intent.createChooser(intent, "pregnancy_data.apt")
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
            textHindi = env.primary("CSV फ़ाइलें भेजें", "Share CSV files"),
            textEnglish = env.secondary("CSV फ़ाइलें भेजें", "Share CSV files"),
            onClick = {
                env.scope.launch {
                    try {
                        val intent = TransferStore.csvShareIntent(env.context)
                        env.context.startActivity(
                            Intent.createChooser(intent, "CSV")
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
        if (message.isNotEmpty()) {
            Text(message, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(Modifier.height(20.dp))
        // Lane D: partner page, doctor summary, about/disclaimer.
        Text(env.primary("साझा करें", "Share"), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("साथी के लिए पन्ना", "Partner page"),
            textEnglish = env.secondary("साथी के लिए पन्ना", "Partner page"),
            onClick = { env.navigate(Route.Partner) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("डॉक्टर / परिवार के लिए सारांश", "Summary for doctor / family"),
            textEnglish = env.secondary("डॉक्टर / परिवार के लिए सारांश", "Summary for doctor / family"),
            onClick = { env.navigate(Route.DoctorSummary) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("Bloom के बारे में · गोपनीयता और चिकित्सा जानकारी", "About Bloom · privacy & medical information"),
            textEnglish = env.secondary("Bloom के बारे में", "About Bloom"),
            onClick = { env.navigate(Route.AboutDisclaimer) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("Bloom को रेट करें · सुझाव भेजें", "Rate Bloom · send feedback"),
            textEnglish = env.secondary("Bloom को रेट करें", "Rate Bloom"),
            onClick = {
                // User-initiated store link only; Bloom itself stays offline.
                val pkg = env.context.packageName
                val market = android.content.Intent(
                    android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse("market://details?id=$pkg")
                ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    env.context.startActivity(market)
                } catch (_: Exception) {
                    try {
                        env.context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(
                                    "https://play.google.com/store/apps/details?id=$pkg"
                                )
                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (_: Exception) { }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        }
        Spacer(Modifier.height(16.dp))
        BloomGroupCard(env.primary("गोपनीयता", "Privacy")) {
        SettingSwitch(
            env,
            hi = "ऐप लॉक (4-अंक पिन)", en = "Privacy PIN lock",
            subHi = "साझा फ़ोन पर Bloom खोलने के लिए 4-अंकों का पिन माँगेगा",
            subEn = "Ask for a 4-digit PIN when opening Bloom on a shared phone",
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
        Text(
            env.primary(
                "Bloom मुफ़्त है — कोई खाता नहीं, कोई विज्ञापन नहीं, कोई पेवॉल नहीं, इंटरनेट की अनुमति भी नहीं। आप कहीं भी रहती हों, सारी जानकारी इसी फ़ोन में रहती है और ऐप ऑफ़लाइन चलता है। फ़ोन साझा हो तो गोपनीय सूचना चालू रखें।",
                "Bloom is free for everyone — no account, no ads, no paywall, not even internet permission. Wherever you live, all information stays on this phone and the app works fully offline. Keep discreet notifications on if the phone is shared."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(16.dp))
        MaaSecondaryButton(
            textHindi = env.primary("सारी जानकारी मिटाएँ", "Delete all data"),
            textEnglish = env.secondary("सारी जानकारी मिटाएँ", "Delete all data"),
            onClick = { showDelete = true },
            modifier = Modifier.fillMaxWidth()
        )
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showSetPin) {
        SetPinDialog(
            hindi = env.hindi,
            onDismiss = { showSetPin = false },
            onConfirmHash = { hash ->
                showSetPin = false
                env.updateProfile { it.copy(appLockEnabled = true, appLockPinHash = hash) }
                message = env.primary("गोपनीयता पिन चालू हो गया ✓", "Privacy PIN lock enabled ✓")
            },
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(env.primary("सारी जानकारी मिटाएँ?", "Delete all data?")) },
            text = {
                Text(env.primary(
                    "मिटी हुई जानकारी वापस नहीं आएगी। क्या आप सच में मिटाना चाहती हैं?",
                    "Deleted data cannot be brought back. Are you sure you want to delete it?"
                ))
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
                        env.profileStore.clear()
                        env.navigate(Route.OnboardingLanguage)
                    }
                }) { Text(env.primary("हाँ, मिटाएँ", "Yes, delete")) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) {
                    Text(env.primary("नहीं", "No"))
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
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(env.primary(hi, en), style = MaterialTheme.typography.titleMedium)
            Text(env.primary(subHi, subEn), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                if (checked) env.primary("चालू", "On") else env.primary("बंद", "Off"),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
