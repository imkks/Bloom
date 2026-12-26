package com.maasaathi.app.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import java.time.LocalDate

/**
 * Lane D onboarding depth:
 *  - Consent gate: privacy/terms summary + medical disclaimer, accepted
 *    explicitly and stored (profile.consentAcceptedEpochMs).
 *  - Skip/demo: browse with a sample week (week 24), clearly labelled;
 *    exiting demo returns to real onboarding.
 *  - Notification-permission step: UI only. Lane C owns the actual
 *    POST_NOTIFICATIONS request + reminder flow; this step records the
 *    user's choice in profile.remindersEnabled via
 *    [requestNotificationPermissionStub] and moves on.
 *  - Disclaimer surface reused in Settings/About.
 *
 * DRAFT copy — legal/clinical review required before release.
 */

/** Sample due date for demo mode: today + 16 weeks (shows week 24). */
fun demoDueDate(today: LocalDate = LocalDate.now()): LocalDate = today.plusWeeks(16)

/**
 * Stub for the notification-permission request. Lane C: replace the
 * body with the real runtime-permission flow; the contract is "record
 * the choice, never block onboarding on it".
 */
fun requestNotificationPermissionStub(env: AppEnv, userWantsReminders: Boolean) {
    // Records the choice; the runtime POST_NOTIFICATIONS request itself is
    // launched from OnboardingNotifyScreen via lane C's requester.
    env.updateProfile { it.copy(remindersEnabled = userWantsReminders) }
}

/** Privacy/terms + medical disclaimer text, shared by consent + About. */
@Composable
fun DisclaimerCard(env: AppEnv) {
    BloomCard(corner = 28) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(MaaIcons.Lock, tone = PillTone.Sage)
            Spacer(Modifier.width(14.dp))
            Text(
                env.primary("गोपनीयता", "Privacy"),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            env.primary(
                "Bloom मुफ़्त है — कोई खाता नहीं, कोई विज्ञापन नहीं, इंटरनेट की अनुमति भी नहीं। आपकी सारी जानकारी इसी फ़ोन में रहती है। कुछ भी तभी बाहर जाता है जब आप खुद साझा करें या बैकअप बनाएँ।",
                "Bloom is free — no account, no ads, not even internet permission. All your information stays on this phone. Nothing leaves unless you share it or make a backup yourself.",
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(MaaIcons.Care, tone = PillTone.Blush)
            Spacer(Modifier.width(14.dp))
            Text(
                env.primary("चिकित्सा जानकारी", "Medical information"),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            env.primary(
                "Bloom सामान्य जानकारी देता है, इलाज या निदान नहीं। शिशु का आकार और तारीख़ें अनुमान हैं — हर गर्भावस्था अलग होती है। तकलीफ़, ख़ून, तेज़ दर्द या हलचल कम लगे तो इंतज़ार न करें: अपनी दाई, डॉक्टर या स्थानीय आपातकालीन सेवा से तुरंत संपर्क करें।",
                "Bloom gives general information, not treatment or diagnosis. Baby sizes and dates are estimates — every pregnancy differs. For pain, bleeding, severe headache or reduced movements, do not wait: contact your midwife, doctor or local emergency services at once.",
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(MaaIcons.Leaf, tone = PillTone.Apricot)
            Spacer(Modifier.width(14.dp))
            Text(
                env.primary("शर्तें", "Terms"),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            env.primary(
                "ऐप जैसा है वैसा दिया जाता है। दवा, गोली या आहार का फ़ैसला हमेशा अपनी दाई या डॉक्टर की सलाह से लें। आप अपनी जानकारी कभी भी मिटा सकती हैं (सेटिंग में)।",
                "The app is provided as-is. Always decide medicines, tablets and diet with your midwife or doctor. You can delete all your data anytime in Settings.",
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/** Consent gate between language choice and the date step. */
@Composable
fun OnboardingConsentScreen(env: AppEnv) {
    var accepted by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(
            env.primary("शुरू करने से पहले", "Before we begin"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "दो मिनट में पढ़ें — आपकी जानकारी और सुरक्षा के बारे में।",
                "A two-minute read — about your information and your safety.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        DisclaimerCard(env)
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp)
                .clickable(role = Role.Checkbox) { accepted = !accepted }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = accepted, onCheckedChange = { accepted = it })
            Spacer(Modifier.width(8.dp))
            Text(
                env.primary(
                    "मैंने पढ़ लिया और मैं सहमत हूँ।",
                    "I have read this and I agree.",
                ),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(Modifier.height(12.dp))
        MaaPrimaryButton(
            textHindi = env.primary("सहमत हूँ, आगे बढ़ें", "I agree, continue"),
            enabled = accepted,
            onClick = {
                env.updateProfile {
                    it.copy(consentAcceptedEpochMs = System.currentTimeMillis())
                }
                env.navigate(Route.OnboardingDate)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        MaaSecondaryButton(
            textHindi = env.primary("अभी नहीं — पहले देख लूँ (डेमो)", "Not now — let me look first (demo)"),
            onClick = {
                env.updateProfile {
                    it.copy(
                        demoMode = true, onboarded = false,
                        dueDateEpochDay = demoDueDate().toEpochDay(),
                        dateMethod = "demo",
                    )
                }
                env.navigate(Route.Today)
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
}

/**
 * Notification step after the date step (first run only). UI + stub;
 * lane C owns the real permission request (see stub above).
 */
@Composable
fun OnboardingNotifyScreen(env: AppEnv) {
    val requestNotifications = com.maasaathi.app.data.rememberNotificationPermissionRequester { }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(28.dp))
        BloomWordmark()
        Spacer(Modifier.height(24.dp))
        BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 32) {
            IconBadge(MaaIcons.Calendar, tone = PillTone.Sage)
            Spacer(Modifier.height(14.dp))
            Text(
                env.primary("हल्की याद दिलाएँ?", "Gentle reminders?"),
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                env.primary(
                    "Bloom सप्ताह में एक बार नया सप्ताह और जाँच की तारीख़ याद दिला सकता है। सूचना गोपनीय रहती है — बाहर से गर्भावस्था का पता नहीं चलता। आप इसे सेटिंग में कभी भी बदल सकती हैं।",
                    "Bloom can remind you once a week about your new week and check-up dates. Notifications stay discreet — nothing on the outside reveals a pregnancy. You can change this anytime in Settings.",
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Spacer(Modifier.height(20.dp))
        MaaPrimaryButton(
            textHindi = env.primary("हाँ, याद दिलाएँ", "Yes, remind me"),
            onClick = {
                requestNotificationPermissionStub(env, userWantsReminders = true)
                if (!com.maasaathi.app.data.BloomNotifications.hasPermission(env.context)) {
                    requestNotifications()
                }
                env.navigate(Route.Today)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        MaaSecondaryButton(
            textHindi = env.primary("अभी नहीं", "Not now"),
            onClick = {
                requestNotificationPermissionStub(env, userWantsReminders = false)
                env.navigate(Route.Today)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(28.dp))
    }
}

/** About/disclaimer surface (Settings entry). */
@Composable
fun AboutDisclaimerScreen(env: AppEnv) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            env.primary("Bloom के बारे में", "About Bloom"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "मुफ़्त, ऑफ़लाइन गर्भावस्था साथी — बिना खाते, बिना विज्ञापन के।",
                "A free, offline pregnancy companion — no account, no ads.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        DisclaimerCard(env)
        if (env.profile.consentAcceptedEpochMs > 0) {
            Spacer(Modifier.height(16.dp))
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 24) {
                Text(
                    env.primary(
                        "आपने शुरू में गोपनीयता, शर्तें और चिकित्सा जानकारी स्वीकार की थी।",
                        "You accepted the privacy, terms and medical information at the start.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

/** Demo banner shown on Today while browsing the sample week. */
@Composable
fun DemoBanner(env: AppEnv) {
    BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 24) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(MaaIcons.Leaf, tone = PillTone.Blush)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    env.primary("डेमो — नमूना सप्ताह 24", "Demo — sample week 24"),
                    style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    env.primary(
                        "यह आपकी असली जानकारी नहीं है। तैयार हों तो अपनी तारीख़ डालकर शुरू करें।",
                        "This is not your real information. When ready, start with your own date.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        MaaPrimaryButton(
            textHindi = env.primary("डेमो छोड़कर शुरू करें", "Leave demo and start"),
            onClick = {
                env.updateProfile {
                    it.copy(demoMode = false, dueDateEpochDay = null, dateMethod = "")
                }
                env.navigate(Route.OnboardingLanguage)
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
