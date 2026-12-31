package com.example.seniorenbeheerder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.seniorenbeheerder.R
import com.example.seniorenbeheerder.data.Channel
import com.example.seniorenbeheerder.telegram.NannyTelegram
import com.example.seniorenbeheerder.telegram.TgAuth
import com.example.seniorenbeheerder.telegram.TgSenior

/** Choice between SMS and Telegram for commands, with the caregiver's Telegram sign-in. */
@Composable
fun ChannelCard(channel: Channel, onChannelChange: (Channel) -> Unit, number: String = "") {
    val context = LocalContext.current
    val auth by NannyTelegram.auth.collectAsState()
    val seniors by NannyTelegram.seniors.collectAsState()
    val senior = seniors[remember(number) { NannyTelegram.digitsOf(context, number) }] ?: TgSenior.NotFound
    var showSignIn by remember { mutableStateOf(false) }

    SettingsCard(title = stringResource(R.string.channel_title), icon = Icons.Default.Forum) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = channel == Channel.SMS,
                onClick = { onChannelChange(Channel.SMS) },
                shape = SegmentedButtonDefaults.itemShape(0, 2)
            ) { Text(stringResource(R.string.channel_sms)) }
            SegmentedButton(
                selected = channel == Channel.TELEGRAM,
                onClick = { onChannelChange(Channel.TELEGRAM) },
                enabled = NannyTelegram.isConfigured,
                shape = SegmentedButtonDefaults.itemShape(1, 2)
            ) { Text(stringResource(R.string.channel_telegram)) }
        }
        Spacer(Modifier.size(8.dp))

        if (!NannyTelegram.isConfigured) {
            Text(stringResource(R.string.tg_not_configured), style = MaterialTheme.typography.bodySmall)
            return@SettingsCard
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            when (val a = auth) {
                TgAuth.Ready -> {
                    Text(stringResource(R.string.tg_signed_in), style = MaterialTheme.typography.bodyMedium)
                    when (val s = senior) {
                        TgSenior.Unknown, TgSenior.Searching -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.tg_senior_searching), style = MaterialTheme.typography.bodySmall)
                        }
                        is TgSenior.Found -> Text(
                            stringResource(R.string.tg_senior_found, s.name.ifBlank { "✓" }),
                            style = MaterialTheme.typography.bodySmall
                        )
                        TgSenior.NotFound -> {
                            Text(stringResource(R.string.tg_senior_not_found), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = { NannyTelegram.refreshSenior(context, number) }) { Text(stringResource(R.string.tg_search_again)) }
                        }
                    }
                    TextButton(onClick = { NannyTelegram.logout() }) { Text(stringResource(R.string.tg_sign_out)) }
                }
                TgAuth.Loading, TgAuth.NotConfigured -> Text(stringResource(R.string.tg_connecting), style = MaterialTheme.typography.bodySmall)
                is TgAuth.Failed -> Text(stringResource(R.string.tg_failed, a.message), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                else -> {
                    Text(stringResource(R.string.tg_not_signed_in), style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = { showSignIn = true }) { Text(stringResource(R.string.tg_sign_in)) }
                }
            }
            Text(stringResource(R.string.tg_sos_hint), style = MaterialTheme.typography.bodySmall)
        }
    }

    if (showSignIn) TelegramSignInDialog(auth = auth, onDismiss = { showSignIn = false })
}

/** Sign-in steps: phone number, code, two-step password. Closes itself when signed in. */
@Composable
private fun TelegramSignInDialog(auth: TgAuth, onDismiss: () -> Unit) {
    val error by NannyTelegram.lastError.collectAsState()
    var input by remember(auth) { mutableStateOf("") }
    LaunchedEffect(auth) { if (auth is TgAuth.Ready) onDismiss() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tg_sign_in)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (auth) {
                    TgAuth.WaitPhone -> OutlinedTextField(
                        value = input, onValueChange = { input = it },
                        label = { Text(stringResource(R.string.tg_phone_label)) },
                        placeholder = { Text("+31 6…") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    TgAuth.WaitCode -> {
                        Text(stringResource(R.string.tg_code_text))
                        OutlinedTextField(
                            value = input, onValueChange = { input = it.filter(Char::isDigit) },
                            label = { Text(stringResource(R.string.tg_code_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                    }
                    TgAuth.WaitPassword -> {
                        Text(stringResource(R.string.tg_password_text))
                        OutlinedTextField(
                            value = input, onValueChange = { input = it },
                            label = { Text(stringResource(R.string.tg_password_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                    }
                    TgAuth.NeedsRegistration -> Text(stringResource(R.string.tg_register_text))
                    is TgAuth.Failed -> Text(stringResource(R.string.tg_failed, auth.message), color = MaterialTheme.colorScheme.error)
                    else -> CircularProgressIndicator()
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            when (auth) {
                TgAuth.WaitPhone -> Button(onClick = { NannyTelegram.submitPhone(input) }, enabled = input.count(Char::isDigit) >= 7) {
                    Text(stringResource(R.string.tg_send_code))
                }
                TgAuth.WaitCode -> Button(onClick = { NannyTelegram.submitCode(input) }, enabled = input.length >= 5) {
                    Text(stringResource(R.string.tg_next))
                }
                TgAuth.WaitPassword -> Button(onClick = { NannyTelegram.submitPassword(input) }, enabled = input.isNotEmpty()) {
                    Text(stringResource(R.string.tg_next))
                }
                else -> Unit
            }
        },
        dismissButton = {
            Row {
                // Back to the phone number step (TDLib does that by signing out of the unfinished sign-in).
                if (auth == TgAuth.WaitCode || auth == TgAuth.WaitPassword || auth == TgAuth.NeedsRegistration) {
                    OutlinedButton(onClick = { NannyTelegram.logout() }) { Text(stringResource(R.string.tg_other_number)) }
                    Spacer(Modifier.width(8.dp))
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            }
        }
    )
}
