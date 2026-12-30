package com.example.seniorenbeheerder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.seniorenbeheerder.R
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.secure.Link.Status

/** Encrypted commands: connecting with the senior's launcher, the code to compare, and turning it off. */
@Composable
fun EncryptionCard(state: SeniorState, onConnect: () -> Unit, onStop: (() -> Unit)?) {
    val link = state.link
    val ready = state.phoneNumber.isNotBlank() && state.pin.length == 4
    SettingsCard(title = stringResource(R.string.encrypt_title), icon = Icons.Default.Lock) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (link.status) {
                Status.OFF -> Text(stringResource(R.string.encrypt_off), style = MaterialTheme.typography.bodyMedium)
                Status.CONNECTING -> {
                    Text(stringResource(R.string.encrypt_connecting), style = MaterialTheme.typography.bodyMedium)
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                Status.ON -> {
                    Text("🔒 " + stringResource(R.string.encrypt_on), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.encrypt_code, link.code), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.encrypt_code_hint), style = MaterialTheme.typography.bodySmall)
                }
                Status.LOST -> Text(stringResource(R.string.encrypt_lost), color = MaterialTheme.colorScheme.error)
                Status.FAILED -> Text(stringResource(R.string.encrypt_failed), color = MaterialTheme.colorScheme.error)
            }
            if (link.status != Status.ON && link.status != Status.CONNECTING) {
                if (!ready) Text(stringResource(R.string.encrypt_needs_pin), style = MaterialTheme.typography.bodySmall)
                Button(onClick = onConnect, enabled = ready, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(if (link.status == Status.OFF) R.string.encrypt_connect else R.string.encrypt_again))
                }
            }
            if (link.isEncrypted && onStop != null) OutlinedButton(onClick = onStop, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.encrypt_stop)) }
        }
    }
}
