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
import com.maasaathi.app.content.supportedLanguages
import com.maasaathi.app.data.ChecklistState
import com.maasaathi.app.data.Contact
import com.maasaathi.app.data.PlanField
import com.maasaathi.app.data.Question
import com.maasaathi.app.data.SavedTopic
import com.maasaathi.app.data.SupplementLog
import com.maasaathi.app.data.UltrasoundRecord
import com.maasaathi.app.data.UserListItem
import com.maasaathi.app.data.VisitRecord
import com.maasaathi.app.ui.components.LanguageRow
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun SettingsScreen(env: AppEnv) {
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    var bloodGroup by rememberSaveable { mutableStateOf(env.profile.bloodGroup) }
    var facility by rememberSaveable { mutableStateOf(env.profile.facilityName) }
    var localDay by rememberSaveable { mutableStateOf(env.profile.localHealthDay) }
    var country by rememberSaveable { mutableStateOf(env.profile.country) }
    var emergencyNumber by rememberSaveable { mutableStateOf(env.profile.emergencyNumber) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            env.scope.launch {
                try {
                    val json = buildExportJson(env)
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
                    val text = env.context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()?.readText() ?: throw IllegalStateException("empty")
                    importJson(env, text)
                    message = env.primary("जानकारी वापस आ गई ✓", "Data restored ✓")
                } catch (e: Exception) {
                    message = env.primary("यह फ़ाइल पढ़ नहीं पाए। सही बैकअप फ़ाइल चुनें।",
                        "Could not read this file. Choose a valid backup file.")
                }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        TextButton(onClick = { env.goBack() }) {
            Text(env.primary("← पीछे", "← Back"), style = MaterialTheme.typography.titleMedium)
        }
        Text(env.primary("सेटिंग", "Settings"), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(env.primary("भाषा", "Language"), style = MaterialTheme.typography.titleLarge)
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
        Spacer(Modifier.height(16.dp))
        Text(env.primary("इकाइयाँ", "Units"), style = MaterialTheme.typography.titleLarge)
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
            onChange = { on -> env.updateProfile { it.copy(remindersEnabled = on) } }
        )
        SettingSwitch(
            env,
            hi = "गोपनीय सूचना", en = "Discreet notifications",
            subHi = "बंद स्क्रीन पर गर्भावस्था की जानकारी नहीं दिखेगी",
            subEn = "No pregnancy details on the lock screen",
            checked = env.profile.discreetNotifications,
            onChange = { on -> env.updateProfile { it.copy(discreetNotifications = on) } }
        )
        Spacer(Modifier.height(16.dp))
        Text(env.primary("आपकी जानकारी", "Your information"),
            style = MaterialTheme.typography.titleLarge)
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
        Text(env.primary("बैकअप", "Backup"), style = MaterialTheme.typography.titleLarge)
        Text(
            env.primary(
                "बैकअप फ़ाइल आपके पास रहेगी। ऐप खुद कुछ नहीं भेजता।",
                "The backup file stays with you. The app sends nothing by itself."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
            onClick = { importLauncher.launch(arrayOf("application/json")) },
            modifier = Modifier.fillMaxWidth()
        )
        if (message.isNotEmpty()) {
            Text(message, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(env.primary("गोपनीयता", "Privacy"), style = MaterialTheme.typography.titleLarge)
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
        Spacer(Modifier.height(24.dp))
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
                        env.dao.clearAll()
                        env.listsDao.clearAllItems()
                        env.ultrasoundDao.clearAllRecords()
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

suspend fun buildExportJson(env: AppEnv): String {
    val root = JSONObject()
    root.put("app", "bloom")
    root.put("version", 3)
    val p = env.profile
    root.put("profile", JSONObject().apply {
        put("language", p.language); put("name", p.name)
        put("dueDateEpochDay", p.dueDateEpochDay ?: JSONObject.NULL)
        put("dateMethod", p.dateMethod); put("bloodGroup", p.bloodGroup)
        put("facilityName", p.facilityName)
        put("discreetNotifications", p.discreetNotifications)
        put("remindersEnabled", p.remindersEnabled)
        put("textScale", p.textScale.toDouble())
        put("localHealthDay", p.localHealthDay)
        put("weightUnit", p.weightUnit); put("lengthUnit", p.lengthUnit)
        put("country", p.country); put("emergencyNumber", p.emergencyNumber)
        put("reducedMotion", p.reducedMotion)
    })
    root.put("visits", JSONArray().apply {
        env.dao.visits().first().forEach { v ->
            put(JSONObject().apply {
                put("date", v.dateEpochDay); put("place", v.place)
                put("weightKg", v.weightKg ?: JSONObject.NULL)
                put("bpSys", v.bpSystolic ?: JSONObject.NULL)
                put("bpDia", v.bpDiastolic ?: JSONObject.NULL)
                put("hb", v.haemoglobin ?: JSONObject.NULL)
                put("notes", v.notes)
            })
        }
    })
    root.put("checklist", JSONArray().apply {
        env.dao.checklist().first().forEach { c ->
            put(JSONObject().apply { put("id", c.itemId); put("done", c.done) })
        }
    })
    root.put("supplements", JSONArray().apply {
        env.dao.supplements().first().forEach { s ->
            put(JSONObject().apply { put("date", s.dateEpochDay); put("taken", s.taken) })
        }
    })
    root.put("contacts", JSONArray().apply {
        env.dao.contacts().first().forEach { c ->
            put(JSONObject().apply {
                put("role", c.role); put("name", c.name); put("phone", c.phone)
            })
        }
    })
    root.put("plan", JSONArray().apply {
        env.dao.planFields().first().forEach { f ->
            put(JSONObject().apply { put("key", f.key); put("value", f.value) })
        }
    })
    root.put("questions", JSONArray().apply {
        env.dao.questions().first().forEach { q ->
            put(JSONObject().apply { put("text", q.text); put("asked", q.asked) })
        }
    })
    root.put("savedTopics", JSONArray().apply {
        env.dao.savedTopics().first().forEach { t -> put(t.topicId) }
    })
    root.put("listItems", JSONArray().apply {
        (env.listsDao.items("todo").first() + env.listsDao.items("shop").first())
            .forEach { item ->
                put(JSONObject().apply {
                    put("kind", item.kind)
                    put("templateKey", item.templateKey ?: JSONObject.NULL)
                    put("title", item.title); put("done", item.done)
                    put("createdEpochMs", item.createdEpochMs)
                    put("sortOrder", item.sortOrder)
                })
            }
    })
    root.put("ultrasounds", JSONArray().apply {
        env.ultrasoundDao.records().first().forEach { r ->
            put(JSONObject().apply {
                put("date", r.dateEpochDay); put("scanKind", r.scanKind)
                put("place", r.place)
                put("gestationalWeeks", r.gestationalWeeks ?: JSONObject.NULL)
                put("gestationalDays", r.gestationalDays ?: JSONObject.NULL)
                put("measurements", r.measurements); put("notes", r.notes)
                put("nextDate", r.nextDateEpochDay ?: JSONObject.NULL)
                put("createdEpochMs", r.createdEpochMs)
            })
        }
    })
    return root.toString(2)
}

suspend fun importJson(env: AppEnv, text: String) {
    val root = JSONObject(text)
    require(root.optString("app") in setOf("bloom", "maasaathi")) { "not a Bloom backup" }
    val p = root.optJSONObject("profile")
    if (p != null) {
        env.profileStore.update({ cur ->
            cur.copy(
                onboarded = true,
                language = p.optString("language", cur.language),
                name = p.optString("name", cur.name),
                dueDateEpochDay = if (p.isNull("dueDateEpochDay")) cur.dueDateEpochDay
                    else p.optLong("dueDateEpochDay"),
                dateMethod = p.optString("dateMethod", cur.dateMethod),
                bloodGroup = p.optString("bloodGroup", cur.bloodGroup),
                facilityName = p.optString("facilityName", cur.facilityName),
                discreetNotifications = p.optBoolean("discreetNotifications", true),
                remindersEnabled = p.optBoolean("remindersEnabled", true),
                textScale = p.optDouble("textScale", 1.0).toFloat(),
                localHealthDay = p.optString("localHealthDay", cur.localHealthDay),
                weightUnit = p.optString("weightUnit", cur.weightUnit),
                lengthUnit = p.optString("lengthUnit", cur.lengthUnit),
                country = p.optString("country", cur.country),
                emergencyNumber = p.optString("emergencyNumber", cur.emergencyNumber),
                reducedMotion = p.optBoolean("reducedMotion", cur.reducedMotion)
            )
        }, env.profile)
    }
    root.optJSONArray("visits")?.let { arr ->
        for (i in 0 until arr.length()) {
            val v = arr.getJSONObject(i)
            env.dao.insertVisit(VisitRecord(
                dateEpochDay = v.optLong("date"),
                place = v.optString("place"),
                weightKg = if (v.isNull("weightKg")) null else v.optDouble("weightKg"),
                bpSystolic = if (v.isNull("bpSys")) null else v.optInt("bpSys"),
                bpDiastolic = if (v.isNull("bpDia")) null else v.optInt("bpDia"),
                haemoglobin = if (v.isNull("hb")) null else v.optDouble("hb"),
                notes = v.optString("notes")
            ))
        }
    }
    root.optJSONArray("checklist")?.let { arr ->
        for (i in 0 until arr.length()) {
            val c = arr.getJSONObject(i)
            env.dao.upsertChecklist(ChecklistState(
                c.optString("id"), c.optBoolean("done"), System.currentTimeMillis()))
        }
    }
    root.optJSONArray("supplements")?.let { arr ->
        for (i in 0 until arr.length()) {
            val s = arr.getJSONObject(i)
            env.dao.upsertSupplement(SupplementLog(
                s.optLong("date"), s.optBoolean("taken"), System.currentTimeMillis()))
        }
    }
    root.optJSONArray("contacts")?.let { arr ->
        for (i in 0 until arr.length()) {
            val c = arr.getJSONObject(i)
            env.dao.upsertContact(Contact(
                c.optString("role"), c.optString("name"), c.optString("phone")))
        }
    }
    root.optJSONArray("plan")?.let { arr ->
        for (i in 0 until arr.length()) {
            val f = arr.getJSONObject(i)
            env.dao.upsertPlanField(PlanField(f.optString("key"), f.optString("value")))
        }
    }
    root.optJSONArray("questions")?.let { arr ->
        for (i in 0 until arr.length()) {
            val q = arr.getJSONObject(i)
            env.dao.insertQuestion(Question(
                text = q.optString("text"), asked = q.optBoolean("asked"),
                createdEpochMs = System.currentTimeMillis()))
        }
    }
    root.optJSONArray("savedTopics")?.let { arr ->
        for (i in 0 until arr.length()) {
            env.dao.saveTopic(SavedTopic(arr.optString(i), System.currentTimeMillis()))
        }
    }
    root.optJSONArray("listItems")?.let { arr ->
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            env.listsDao.insert(UserListItem(
                kind = item.optString("kind", "todo"),
                templateKey = if (item.isNull("templateKey")) null
                    else item.optString("templateKey"),
                title = item.optString("title"),
                done = item.optBoolean("done"),
                createdEpochMs = item.optLong("createdEpochMs", System.currentTimeMillis()),
                sortOrder = item.optInt("sortOrder")
            ))
        }
    }
    root.optJSONArray("ultrasounds")?.let { arr ->
        for (i in 0 until arr.length()) {
            val r = arr.getJSONObject(i)
            env.ultrasoundDao.insert(UltrasoundRecord(
                dateEpochDay = r.optLong("date"),
                scanKind = r.optString("scanKind", "other"),
                place = r.optString("place"),
                gestationalWeeks = if (r.isNull("gestationalWeeks")) null
                    else r.optInt("gestationalWeeks"),
                gestationalDays = if (r.isNull("gestationalDays")) null
                    else r.optInt("gestationalDays"),
                measurements = r.optString("measurements"),
                notes = r.optString("notes"),
                nextDateEpochDay = if (r.isNull("nextDate")) null else r.optLong("nextDate"),
                createdEpochMs = r.optLong("createdEpochMs", System.currentTimeMillis())
            ))
        }
    }
}
