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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.IconBadge
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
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

/**
 * Privacy/terms + medical disclaimer text, shared by consent + About.
 * [shortForm] is the consent gate: privacy in one line, the urgent medical
 * core verbatim in meaning, and a link to the full text in About.
 */
@Composable
fun DisclaimerCard(env: AppEnv, shortForm: Boolean = false) {
    if (shortForm) {
        // Consent gate, visual first: three icon rows, ~45 visible words.
        // The full CDN sentence (IP / user-agent / file / time) lives
        // behind "Privacy and terms" in About; the urgent medical core
        // and draft line stay here verbatim, both languages.
        BloomCard(corner = 28) {
            ConsentIconRow(
                icon = MaaIcons.Lock, tone = PillTone.Sage,
                text = env.primary(
                    "केवल इसी फ़ोन में। कोई खाता नहीं।",
                    "On this phone only. No account.",
                ),
            )
            Spacer(Modifier.height(16.dp))
            ConsentIconRow(
                icon = MaaIcons.Camera, tone = PillTone.Apricot,
                text = env.primary(
                    "चित्र CDN से डाउनलोड होते हैं।",
                    "Pictures download from a CDN.",
                ),
            )
            Spacer(Modifier.height(16.dp))
            ConsentIconRow(
                icon = MaaIcons.Warning, tone = PillTone.Blush,
                text = env.primary(
                    "मसौदा — चिकित्सकीय समीक्षा बाकी है। सामान्य जानकारी, इलाज या निदान नहीं। तकलीफ़, ख़ून, तेज़ दर्द या हलचल कम लगे तो इंतज़ार न करें: दाई, डॉक्टर या स्थानीय आपातकालीन सेवा से तुरंत संपर्क करें।",
                    "Draft pending clinical review. General information, not treatment or diagnosis. For pain, bleeding, severe headache or reduced movements, do not wait: contact your midwife, doctor or local emergency services at once.",
                ),
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = { env.navigate(Route.AboutDisclaimer) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(env.primary("गोपनीयता और शर्तें", "Privacy and terms"))
            }
        }
        return
    }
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
                "मुफ़्त · कोई खाता नहीं · कोई विज्ञापन नहीं। आपके रिकॉर्ड इसी फ़ोन में रहते हैं और कभी अपलोड नहीं होते। चित्र ज़रूरत पर CDN से डाउनलोड होकर फ़ोन में सहेजे जाते हैं; हर डाउनलोड पर CDN आपका IP पता, डिवाइस की user-agent जानकारी, माँगी गई फ़ाइल और समय देख सकता है। रिकॉर्ड तभी बाहर जाते हैं जब आप खुद साझा करें या बैकअप बनाएँ।",
                "Free · no account · no ads. Your records stay on this phone and are never uploaded. Pictures download as needed from a CDN and are cached on the phone; each download lets the CDN see your IP address, device user-agent, the file requested and the time. Records leave only when you share them or make a backup yourself.",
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
                "मसौदा — चिकित्सकीय समीक्षा बाकी है। सामान्य जानकारी, इलाज या निदान नहीं। आकार और तारीख़ें अनुमान हैं। तकलीफ़, ख़ून, तेज़ दर्द या हलचल कम लगे तो इंतज़ार न करें: दाई, डॉक्टर या स्थानीय आपातकालीन सेवा से तुरंत संपर्क करें।",
                "Draft pending clinical review. General information, not treatment or diagnosis. Sizes and dates are estimates. For pain, bleeding, severe headache or reduced movements, do not wait: contact your midwife, doctor or local emergency services at once.",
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
                "ऐप जैसा है वैसा। दवा और आहार दाई/डॉक्टर की सलाह से। जानकारी कभी भी मिटाएँ — सेटिंग में।",
                "Provided as-is. Medicines and diet: with your midwife or doctor. Delete your data anytime, in Settings.",
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}


/** One consent fact: icon + short line, no heading words. */
@Composable
private fun ConsentIconRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tone: PillTone,
    text: String,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        IconBadge(icon, tone = tone)
        Spacer(Modifier.width(14.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(top = 6.dp),
        )
    }
}

/** Consent gate between language choice and the date step. */
@Composable
fun OnboardingConsentScreen(env: AppEnv) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            env.primary("शुरू करने से पहले", "Before we begin"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(20.dp))
        DisclaimerCard(env, shortForm = true)
        Spacer(Modifier.height(16.dp))
        // One decision, once: the agree button is the consent (its
        // timestamp is still stored); no checkbox repeating it.
        MaaPrimaryButton(
            textHindi = env.primary("सहमत हूँ, आगे बढ़ें", "I agree, continue"),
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
            textHindi = env.primary("पहले देख लूँ (डेमो)", "Look first (demo)"),
            onClick = {
                env.updateProfile {
                    it.copy(
                        demoMode = true, onboarded = false,
                        dueDateEpochDay = demoDueDate().toEpochDay(),
                        dateMethod = "demo",
                    )
                }
                env.resetTo(Route.Today)
            },
            modifier = Modifier.fillMaxWidth(),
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
                    "हफ़्ते में एक बार: नया सप्ताह, जाँच। गोपनीय। कभी भी बदलें।",
                    "Once a week: new week, check-ups. Discreet. Change anytime.",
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
                env.resetTo(Route.Today)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        MaaSecondaryButton(
            textHindi = env.primary("अभी नहीं", "Not now"),
            onClick = {
                requestNotificationPermissionStub(env, userWantsReminders = false)
                env.resetTo(Route.Today)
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
        }
        Spacer(Modifier.height(16.dp))
        Text(
            env.primary("Bloom के बारे में", "About Bloom"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "मुफ़्त · कोई खाता नहीं · कोई विज्ञापन नहीं",
                "Free · no account · no ads",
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
                        "गोपनीयता, शर्तें, चिकित्सा जानकारी — शुरुआत में स्वीकृत",
                        "Privacy, terms, medical information — accepted at the start",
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
                        "नमूना जानकारी। तैयार हों तो अपनी तारीख़ डालें।",
                        "Sample information. Add your own date when ready.",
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
                env.resetTo(Route.OnboardingLanguage)
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
