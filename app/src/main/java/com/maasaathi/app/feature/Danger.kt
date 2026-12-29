package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.CallRow
import com.maasaathi.app.ui.components.DangerSign
import com.maasaathi.app.ui.components.DangerSignCell
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.SectionRow
import java.time.LocalDate

/**
 * Get help now (Stitch 07): trust-yourself copy, call actions first
 * (emergency services red card, then midwife/doctor, hospital, birth
 * partner), warning-sign pictograms, emergency summary last.
 * Contact role keys are unchanged for saved-data compatibility.
 */
@Composable
fun DangerScreen(env: AppEnv) {
    val contacts by env.dao.contacts().collectAsState(initial = emptyList())
    fun contact(role: String) = contacts.firstOrNull { it.role == role }
    val due = env.profile.dueDate
    val week = due?.let { PregnancyMath.weekForDisplay(it, LocalDate.now()) }
    val callWord = env.primary("फ़ोन करें", "Call")
    // Tapped warning sign (Hindi, English): surfaces the call path below,
    // never TTS alone. The speaker icon still only speaks.
    var tappedSign by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }
    val notSaved = env.primary(
        "कोई नंबर सेव नहीं — जोड़ने के लिए दबाएँ",
        "No number saved — tap to add",
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            ListenButton(
                labelHindi = env.primary("सुनें", "Listen"),
                onClick = {
                    env.speak(
                        "अभी मदद लें। खुद पर भरोसा करें। कुछ भी गलत लगे, तो अभी फ़ोन करें — अगली जाँच का इंतज़ार न करें।",
                        "Get help now. Trust yourself. If something feels wrong, call now — do not wait for your next appointment.",
                    )
                },
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            env.primary("अभी मदद लें", "Get help now"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            env.primary(
                "खुद पर भरोसा करें। कुछ भी गलत लगे, तो अभी फ़ोन करें — अगली जाँच का इंतज़ार न करें। समझ न आए कि लक्षण गंभीर है या नहीं, तब भी मदद लें।",
                "Trust yourself. If something feels wrong, call now — do not wait for your next appointment. Even if you are unsure whether a symptom is serious, get help.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(22.dp))

        // Calls first: emergency services, then saved contacts.
        CallRow(
            labelHindi = env.primary("आपातकालीन सेवा", "Emergency services"),
            numberText = contact("ambulance")?.phone?.ifBlank { null } ?: notSaved,
            urgent = true, callWord = callWord,
            onClick = { contact("ambulance")?.phone?.let { env.call(it) }
                ?: env.navigatePush(Route.Prepare) },
        )
        CallRow(
            labelHindi = env.primary("दाई या डॉक्टर", "Midwife or doctor"),
            numberText = contact("asha")?.phone?.ifBlank { null } ?: notSaved,
            callWord = callWord,
            onClick = { contact("asha")?.phone?.let { env.call(it) }
                ?: env.navigatePush(Route.Prepare) },
        )
        CallRow(
            labelHindi = env.primary("अस्पताल", "Hospital"),
            numberText = contact("facility")?.phone?.ifBlank { null }
                ?: env.profile.facilityName.takeIf { it.isNotBlank() }?.let {
                    it + env.primary(
                        " · कोई नंबर सेव नहीं — जोड़ने के लिए दबाएँ",
                        " · no number saved — tap to add",
                    )
                } ?: notSaved,
            callWord = callWord,
            onClick = { contact("facility")?.phone?.let { env.call(it) }
                ?: env.navigatePush(Route.Prepare) },
        )
        CallRow(
            labelHindi = env.primary("जन्म साथी", "Birth partner"),
            numberText = contact("family")?.phone?.ifBlank { null } ?: notSaved,
            callWord = callWord, sagePill = true,
            onClick = { contact("family")?.phone?.let { env.call(it) }
                ?: env.navigatePush(Route.Prepare) },
        )
        Spacer(Modifier.height(14.dp))
        SectionRow(
            titleHindi = env.primary("आपातकालीन कार्ड", "Emergency card"),
            subtitle = env.primary(
                "अस्पताल और रक्त समूह दिखाएँ",
                "Show your hospital and blood group",
            ),
            onClick = { env.navigate(Route.EmergencyCard) },
        )
        Spacer(Modifier.height(14.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                env.primary("खतरे के लक्षण", "Warning signs"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            ListenButton(
                labelHindi = env.primary("सुनें", "Listen"),
                onClick = {
                    env.speak(
                        "खतरे के लक्षण। बच्चे की हलचल कम, खून आना, पानी जैसा स्राव, तेज़ सिरदर्द या धुंधला दिखना, दौरे, तेज़ दर्द, तेज़ बुख़ार, साँस लेने में तकलीफ़, अचानक सूजन।",
                        "Warning signs. Baby moving much less, bleeding, leaking fluid, severe headache or vision changes, fits, severe pain, fever, trouble breathing, sudden swelling.",
                    )
                },
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary("लक्षण दबाएँ — फ़ोन करने का रास्ता खुलेगा", "Tap a sign to call for help"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        // Reduced movement first, full width: it is the sign a mother
        // notices at home, and it must not sit last below the fold.
        // The remaining eight keep their two-column pictogram grid.
        DangerSignCell(
            sign = DangerSign.ReducedMovement,
            onClick = {
                tappedSign = DangerSign.ReducedMovement.labelHindi to
                    DangerSign.ReducedMovement.labelEnglish
            },
            onListen = {
                env.speak(
                    DangerSign.ReducedMovement.labelHindi,
                    DangerSign.ReducedMovement.labelEnglish,
                )
            },
            modifier = Modifier.fillMaxWidth(), hindi = env.hindi,
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DangerSign.entries
                .filter { it != DangerSign.ReducedMovement }
                .chunked(2)
                .forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { sign ->
                            DangerSignCell(
                                sign = sign,
                                onClick = {
                                    tappedSign = sign.labelHindi to sign.labelEnglish
                                },
                                onListen = { env.speak(sign.labelHindi, sign.labelEnglish) },
                                modifier = Modifier.weight(1f), hindi = env.hindi,
                            )
                        }
                    }
                }
        }
        Spacer(Modifier.height(12.dp))
        SectionRow(
            titleHindi = env.primary(
                "तेज़ उल्टी और पानी भी न टिकना",
                "Severe vomiting, cannot keep water down",
            ),
            onClick = { tappedSign = "तेज़ उल्टी और पानी भी न टिकना" to "Severe vomiting, cannot keep water down" },
        )
        SectionRow(
            titleHindi = env.primary(
                "नियत समय से पहले प्रसव जैसा दर्द",
                "Labour-like pain before the expected time",
            ),
            onClick = { tappedSign = "नियत समय से पहले प्रसव जैसा दर्द" to "Labour-like pain before the expected time" },
        )
        SectionRow(
            titleHindi = env.primary(
                "कोई और लक्षण जो आपको गंभीर लगे",
                "Any other symptom that feels serious",
            ),
            onClick = { tappedSign = "कोई और लक्षण जो आपको गंभीर लगे" to "Any other symptom that feels serious" },
        )
        Spacer(Modifier.height(10.dp))

        // Emergency summary last.
        BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    env.primary("आपातकालीन जानकारी", "Emergency summary"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            val lines = listOfNotNull(
                env.profile.name.takeIf { it.isNotBlank() },
                week?.let {
                    env.primary("सप्ताह $it", "Week $it") +
                        (due?.let { d ->
                            " · " + env.primary(
                                "संभावित तारीख़ ${env.fmtDateShort(d)}",
                                "Due ${env.fmtDateShort(d)}",
                            )
                        } ?: "")
                },
                env.profile.facilityName.takeIf { it.isNotBlank() }?.let {
                    env.primary("अस्पताल: $it", "Hospital: $it")
                } ?: env.primary(
                    "अस्पताल: तैयारी में अपना अस्पताल जोड़ें",
                    "Hospital: add yours in Prepare",
                ),
                env.primary(
                    "रक्त समूह: ${env.profile.bloodGroup.ifBlank { "पता हो तो जोड़ें" }}",
                    "Blood group: ${env.profile.bloodGroup.ifBlank { "add if known" }}",
                ),
            )
            lines.forEach { line ->
                Text(
                    "•  $line", style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 3.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            env.primary(
                "Bloom बीमारी नहीं पहचान सकता। शक हो तो तुरंत मदद लें — रिपोर्टों के लिए देर न करें।",
                "Bloom cannot diagnose. If in doubt, seek care now — do not delay for reports.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
    }

    tappedSign?.let { (signHi, signEn) ->
        // First saved number in urgency order; none saved -> Prepare setup.
        val callTarget = listOf("ambulance", "asha", "facility", "family")
            .firstNotNullOfOrNull { role -> contact(role)?.phone?.ifBlank { null } }
        AlertDialog(
            onDismissRequest = { tappedSign = null },
            title = { Text(env.primary(signHi, signEn)) },
            text = {
                Text(
                    if (callTarget != null) env.primary(
                        "इंतज़ार न करें — अभी फ़ोन करें।",
                        "Do not wait — call now.",
                    ) else env.primary(
                        "Bloom में फ़ोन करने के लिए कोई नंबर सेव नहीं है। तैयारी में अपना आपातकालीन नंबर जोड़ें। अभी मदद चाहिए, तो आस-पास किसी से कहें कि आपको देखभाल के लिए ले जाए।",
                        "Bloom has no saved number to call. Add your emergency number in Prepare. If you need help now, ask someone nearby to take you for care.",
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        tappedSign = null
                        if (callTarget != null) env.call(callTarget)
                        else env.navigatePush(Route.Prepare)
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        if (callTarget != null) env.primary("फ़ोन करें", "Call now")
                        else env.primary("तैयारी में नंबर जोड़ें", "Add a number in Prepare")
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tappedSign = null
                        env.navigate(Route.EmergencyCard)
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(env.primary("आपातकालीन कार्ड", "Emergency card")) }
                TextButton(
                    onClick = { env.speak(signHi, signEn) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(env.primary("सुनें", "Listen")) }
            },
        )
    }
}
