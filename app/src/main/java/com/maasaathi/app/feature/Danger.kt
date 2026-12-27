package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.CallRow
import com.maasaathi.app.ui.components.DangerSignGrid
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.SectionRow
import com.maasaathi.app.ui.theme.SurfaceContainerLow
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
    val notSaved = env.primary(
        "नंबर सेव नहीं है — तैयारी में जोड़ें", "Number not saved — add it in Prepare",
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
            numberText = contact("ambulance")?.phone?.ifBlank { null }
                ?: env.primary(
                    "अपना स्थानीय नंबर तैयारी में जोड़ें",
                    "Add your local number in Prepare",
                ),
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
                ?: env.profile.facilityName.ifBlank { notSaved },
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
                        "खतरे के लक्षण। खून आना, पानी जैसा स्राव, तेज़ सिरदर्द या धुंधला दिखना, दौरे, तेज़ दर्द, तेज़ बुख़ार, साँस लेने में तकलीफ़, अचानक सूजन, बच्चे की हलचल कम।",
                        "Warning signs. Bleeding, leaking fluid, severe headache or vision changes, fits, severe pain, fever, trouble breathing, sudden swelling, baby moving much less.",
                    )
                },
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary("दबाएँ = सुनें", "Tap = hear it"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        DangerSignGrid(
            onSignClick = { sign -> env.speak(sign.labelHindi, sign.labelEnglish) },
            onListen = { sign -> env.speak(sign.labelHindi, sign.labelEnglish) },
            hindi = env.hindi,
        )
        Spacer(Modifier.height(12.dp))
        SectionRow(
            titleHindi = env.primary(
                "तेज़ उल्टी और पानी भी न टिकना",
                "Severe vomiting, cannot keep water down",
            ),
            onClick = {
                env.speak(
                    "तेज़ उल्टी और पानी भी न टिकना",
                    "Severe vomiting, cannot keep water down",
                )
            },
        )
        SectionRow(
            titleHindi = env.primary(
                "नियत समय से पहले प्रसव जैसा दर्द",
                "Labour-like pain before the expected time",
            ),
            onClick = {
                env.speak(
                    "नियत समय से पहले प्रसव जैसा दर्द",
                    "Labour-like pain before the expected time",
                )
            },
        )
        SectionRow(
            titleHindi = env.primary(
                "कोई और लक्षण जो आपको गंभीर लगे",
                "Any other symptom that feels serious",
            ),
            onClick = {
                env.speak(
                    "कोई और लक्षण जो आपको गंभीर लगे",
                    "Any other symptom that feels serious",
                )
            },
        )
        Spacer(Modifier.height(10.dp))

        // Emergency summary last.
        BloomCard(color = SurfaceContainerLow, corner = 28) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    env.primary("आपातकालीन जानकारी", "Emergency summary"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                OfflineLine(
                    text = env.primary("इस फ़ोन में सुरक्षित", "Saved on this phone"),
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
}
