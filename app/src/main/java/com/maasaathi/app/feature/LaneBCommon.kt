package com.maasaathi.app.feature

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.highlightRanges
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.MaaSecondaryButton
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Shared chrome for Lane B screens (journal / bump / lifecycle / appointments). */

@Composable
internal fun LaneBHeader(env: AppEnv, titleHi: String, titleEn: String, subHi: String, subEn: String) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
        Spacer(Modifier.weight(1f))
        BloomWordmark()
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.width(72.dp))
    }
    Spacer(Modifier.height(8.dp))
    Text(env.primary(titleHi, titleEn), style = MaterialTheme.typography.displaySmall)
    if (subEn.isNotEmpty()) {
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(subHi, subEn),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Spacer(Modifier.height(16.dp))
}

/** "9:30 AM" style label for minutes-from-midnight, locale aware. */
internal fun fmtTimeMinutes(env: AppEnv, timeMinutes: Int?): String {
    if (timeMinutes == null) return ""
    val time = java.time.LocalTime.of(timeMinutes / 60, timeMinutes % 60)
    return time.format(
        DateTimeFormatter.ofLocalizedTime(java.time.format.FormatStyle.SHORT)
            .withLocale(env.locale)
    )
}

/** Month-day label like "December 25" for journal search matching. */
internal fun fmtMonthDay(env: AppEnv, date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("MMMM d", Locale.ENGLISH)) + " " +
        date.format(DateTimeFormatter.ofPattern("MMMM d", env.locale))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LaneBDatePicker(
    env: AppEnv,
    initial: LocalDate,
    onDismiss: () -> Unit,
    onPick: (LocalDate) -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC)
            .toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        onPick(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    } else onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(env.primary("ठीक है", "OK")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(env.primary("रद्द करें", "Cancel"))
            }
        }
    ) { DatePicker(state = state) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LaneBTimePicker(
    env: AppEnv,
    initialMinutes: Int?,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = (initialMinutes ?: 9 * 60) / 60,
        initialMinute = (initialMinutes ?: 9 * 60) % 60,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(env.primary("समय चुनें", "Choose a time")) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onPick(state.hour * 60 + state.minute) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(env.primary("ठीक है", "OK")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(env.primary("रद्द करें", "Cancel"))
            }
        }
    )
}

/** Date + optional time chooser rows used by the editors. */
@Composable
internal fun DateTimeChooser(
    env: AppEnv,
    date: LocalDate,
    timeMinutes: Int?,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
    onClearTime: () -> Unit
) {
    BloomOutlinedButton(
        text = env.primary("तारीख़: ", "Date: ") + env.fmtDateShort(date),
        onClick = onDateClick,
        modifier = Modifier.fillMaxWidth()
            .semantics { contentDescription = env.primary("तारीख़ बदलें", "Change date") }
    )
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth()) {
        BloomOutlinedButton(
            text = if (timeMinutes == null) env.primary("समय जोड़ें (वैकल्पिक)", "Add a time (optional)")
                else env.primary("समय: ", "Time: ") + fmtTimeMinutes(env, timeMinutes),
            onClick = onTimeClick,
            modifier = Modifier.weight(1f)
        )
        if (timeMinutes != null) {
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = onClearTime, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(env.primary("समय हटाएँ", "Clear time"))
            }
        }
    }
}

/** Text with every case-insensitive occurrence of [query] highlighted. */
@Composable
internal fun HighlightedText(
    text: String,
    query: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyLarge
) {
    val ranges = highlightRanges(text, query)
    if (ranges.isEmpty()) {
        Text(text, style = style, modifier = modifier)
        return
    }
    val annotated = buildAnnotatedString {
        var cursor = 0
        ranges.forEach { range ->
            if (range.first > cursor) append(text.substring(cursor, range.first))
            withStyle(SpanStyle(background = MaterialTheme.colorScheme.tertiaryContainer, fontWeight = FontWeight.Bold)) {
                append(text.substring(range.first, range.last + 1))
            }
            cursor = range.last + 1
        }
        if (cursor < text.length) append(text.substring(cursor))
    }
    Text(annotated, style = style, modifier = modifier)
}

/** Gentle confirmation dialog; destructive action is never the default focus. */
@Composable
internal fun ConfirmDialog(
    env: AppEnv,
    titleHi: String, titleEn: String,
    bodyHi: String, bodyEn: String,
    confirmHi: String, confirmEn: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(env.primary(titleHi, titleEn)) },
        text = { Text(env.primary(bodyHi, bodyEn)) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(env.primary(confirmHi, confirmEn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(env.primary("नहीं, रहने दें", "No, keep it"))
            }
        }
    )
}

/**
 * Gentle support route at low-mood selection — the one shared copy for
 * Journal and SymptomLog, so safety wording cannot drift between them.
 * No helpline number is shown — none is verified/approved for this
 * build; the route is a trusted person / clinician, plus the existing
 * Help (Danger) screen.
 *
 * [dismissiblePerDay] is for the Journal-home card, which otherwise sits
 * on screen all day after a low-mood tap (nagging, and visible on a
 * shared phone). Hiding stores only the epoch day — never the mood —
 * and the card returns tomorrow. The at-selection cards (editor,
 * SymptomLog) stay non-dismissible: that is the moment of disclosure.
 */
@Composable
internal fun GentleSupportCard(env: AppEnv, dismissiblePerDay: Boolean = false) {
    val todayEpochDay = LocalDate.now().toEpochDay()
    val prefs = remember {
        env.context.getSharedPreferences("bloom_support", Context.MODE_PRIVATE)
    }
    var hiddenToday by remember {
        mutableStateOf(
            dismissiblePerDay &&
                prefs.getLong("support_hidden_epoch_day", -1L) == todayEpochDay
        )
    }
    if (hiddenToday) return
    BloomCard(color = MaterialTheme.colorScheme.secondaryContainer, corner = 24) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(env.primary("आप अकेली नहीं हैं", "You are not alone"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f))
            if (dismissiblePerDay) {
                TextButton(
                    onClick = {
                        prefs.edit()
                            .putLong("support_hidden_epoch_day", todayEpochDay)
                            .apply()
                        hiddenToday = true
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(env.primary("आज के लिए छिपाएँ", "Hide for today")) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "यह बोझ अकेले उठाना ज़रूरी नहीं। किसी भरोसेमंद व्यक्ति से बात करें, या अपनी दाई या डॉक्टर को बताएँ कि कैसा लग रहा है। कभी असुरक्षित लगें या तुरंत मदद चाहिए, तो मदद का बटन दबाएँ।",
                "You do not have to carry this alone. Talk to someone you trust, or tell your midwife or doctor how you feel. If you ever feel unsafe or need help right away, tap the help button."
            ),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        MaaSecondaryButton(
            textHindi = env.primary("अभी मदद लें", "Get help now"),
            textEnglish = env.secondary("अभी मदद लें", "Get help now"),
            onClick = { env.navigate(Route.Danger) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
