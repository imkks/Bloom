package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.maasaathi.app.data.AppLockUtil
import com.maasaathi.app.ui.components.BloomMark

/**
 * Optional on-device 4-digit privacy lock for shared family phones.
 * Discreet lock screen shows only Bloom's mark and a calm keypad — no
 * pregnancy text or week details before unlocking.
 */
@Composable
fun AppLockScreen(
    storedHash: String,
    hindi: Boolean,
    onUnlocked: () -> Unit,
    onGetHelp: () -> Unit = {},
) {
    var entered by rememberSaveable { mutableStateOf("") }
    var wrong by rememberSaveable { mutableStateOf(false) }

    fun pushDigit(d: String) {
        if (entered.length >= 4) return
        wrong = false
        val next = entered + d
        entered = next
        if (next.length == 4) {
            if (AppLockUtil.verifyPin(next, storedHash)) {
                onUnlocked()
            } else {
                wrong = true
                entered = ""
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BloomMark(Modifier.size(40.dp))
            Spacer(Modifier.height(14.dp))
            Text(
                if (hindi) "Bloom खोलें" else "Unlock Bloom",
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (hindi) "अपना 4-अंकों का पिन डालें" else "Enter your 4-digit PIN",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { idx ->
                    val filled = idx < entered.length
                    Surface(
                        shape = CircleShape,
                        color = if (filled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.5.dp,
                            if (wrong) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier.size(18.dp),
                    ) {}
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                if (wrong) {
                    if (hindi) "पिन मेल नहीं खाया — फिर कोशिश करें"
                    else "PIN did not match — please try again"
                } else " ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.height(20.dp))
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "⌫"),
            )
            rows.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    row.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(Modifier.size(72.dp))
                        } else {
                            Surface(
                                onClick = {
                                    if (key == "⌫") {
                                        if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                    } else {
                                        pushDigit(key)
                                    }
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size(72.dp).semantics {
                                    contentDescription = when {
                                        key == "⌫" && hindi -> "मिटाएँ"
                                        key == "⌫" -> "Delete"
                                        else -> key
                                    }
                                },
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(key, style = MaterialTheme.typography.headlineSmall)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            // Help never waits for a PIN: warning signs and calls only,
            // no personal records behind this door.
            Surface(
                onClick = onGetHelp,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                modifier = Modifier.heightIn(min = 56.dp),
            ) {
                Row(
                    Modifier.padding(horizontal = 28.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (hindi) "अभी मदद लें" else "Get help now",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

/** Dialog used in Settings to set or change a 4-digit privacy PIN. */
@Composable
fun SetPinDialog(
    hindi: Boolean,
    onDismiss: () -> Unit,
    onConfirmHash: (String) -> Unit,
) {
    var pin1 by rememberSaveable { mutableStateOf("") }
    var pin2 by rememberSaveable { mutableStateOf("") }
    var err by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (hindi) "4-अंकों का गोपनीयता पिन चुनें" else "Set a 4-digit privacy PIN") },
        text = {
            Column {
                Text(
                    if (hindi) "पिन इसी फ़ोन में, बैकअप में नहीं। याद रहने वाला चुनें।"
                    else "Stays on this phone, not in backups. Choose one you'll remember.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = pin1,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { pin1 = it; err = "" } },
                    label = { Text(if (hindi) "नया 4-अंकों का पिन" else "New 4-digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = pin2,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { pin2 = it; err = "" } },
                    label = { Text(if (hindi) "पिन दोबारा लिखें" else "Confirm 4-digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (err.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(err, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    !AppLockUtil.isValidPin(pin1) ->
                        err = if (hindi) "ठीक 4 अंक लिखें।" else "Enter exactly 4 digits."
                    pin1 != pin2 ->
                        err = if (hindi) "दोनों पिन मेल नहीं खाते।" else "The two PINs do not match."
                    else -> onConfirmHash(AppLockUtil.hashPin(pin1))
                }
            }) { Text(if (hindi) "पिन चालू करें" else "Turn lock on") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (hindi) "रद्द करें" else "Cancel") }
        },
    )
}
