package com.example.seniorenbeheerder.ui

import com.example.seniorenbeheerder.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.seniorenbeheerder.SeniorenViewModel

import androidx.compose.ui.tooling.preview.Preview
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.ui.theme.SeniorenBeheerderTheme

@Composable
fun SafetyScreen(viewModel: SeniorenViewModel, modifier: Modifier = Modifier) {
    SafetyContent(
        state = viewModel.state,
        onSendCommand = viewModel::sendCommand,
        onHandleIncomingSms = viewModel::handleIncomingSms,
        modifier = modifier
    )
}

@Composable
fun SafetyContent(
    state: SeniorState,
    onSendCommand: (String) -> Unit,
    onHandleIncomingSms: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSosDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var blockNumberInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(stringResource(R.string.safety_title), style = MaterialTheme.typography.headlineMedium)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleRow(
                    label = stringResource(R.string.anti_scam),
                    checked = state.antiScamEnabled,
                    onCheckedChange = { onSendCommand("#VEILIG ${if (it) "ON" else "OFF"}") }
                )
                Text(
                    stringResource(R.string.anti_scam_desc),
                    style = MaterialTheme.typography.bodySmall
                )
                
                Button(
                    onClick = { showBlockDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Block, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.block_specific))
                }
            }
        }

        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleRow(
                    label = stringResource(R.string.lock_settings),
                    checked = state.settingsLocked,
                    onCheckedChange = { onSendCommand("#SLOT ${if (it) "ON" else "OFF"}") }
                )
                Text(
                    stringResource(R.string.lock_settings_desc),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.sos_bar), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.sos_bar_desc),
                    style = MaterialTheme.typography.bodySmall
                )
                // Two buttons, not a switch: the Nanny doesn't know whether the bar is shown right now.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onSendCommand("#SOS_BALK ON") },
                        modifier = Modifier.weight(1f)
                    ) { Text(stringResource(R.string.sos_bar_show)) }
                    OutlinedButton(
                        onClick = { onSendCommand("#SOS_BALK OFF") },
                        modifier = Modifier.weight(1f)
                    ) { Text(stringResource(R.string.sos_bar_hide)) }
                }
            }
        }

        Text(stringResource(R.string.remote_help), style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onSendCommand("#PING") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.ask_ok))
            }
            Button(
                onClick = { onSendCommand("#SPEAKER") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.force_speaker))
            }
        }

        Text(stringResource(R.string.diagnostics), style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onSendCommand("#PRIVACY") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.privacy_status))
            }
            Button(
                onClick = { onSendCommand("#INFO_PLUS") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Info, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.info_plus))
            }
        }

        Button(
            onClick = { onSendCommand("#LAATSTE_OPROEP") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Icon(Icons.Default.Call, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.last_call_details))
        }

        // Weergave van resultaten
        state.privacyReport?.let { report ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.privacy_report), style = MaterialTheme.typography.titleSmall)
                    Text(report, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { onHandleIncomingSms("Privacy Status: ") }, modifier = Modifier.align(Alignment.End)) {
                        Text(stringResource(R.string.close))
                    }
                }
            }
        }

        state.systemInfo?.let { info ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.system_info), style = MaterialTheme.typography.titleSmall)
                    Text(info, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { onHandleIncomingSms("Info: ") }, modifier = Modifier.align(Alignment.End)) {
                        Text(stringResource(R.string.close))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { showSosDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            contentPadding = PaddingValues(20.dp)
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.force_sos), style = MaterialTheme.typography.headlineSmall)
        }
    }

    if (showSosDialog) {
        AlertDialog(
            onDismissRequest = { showSosDialog = false },
            title = { Text(stringResource(R.string.sos_confirm_title)) },
            text = { Text(stringResource(R.string.sos_confirm_text)) },
            confirmButton = {
                Button(
                    onClick = {
                        onSendCommand("#SOS_NU")
                        showSosDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.sos_confirm_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSosDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            title = { Text(stringResource(R.string.block_number_title)) },
            text = {
                OutlinedTextField(
                    value = blockNumberInput,
                    onValueChange = { blockNumberInput = it },
                    label = { Text(stringResource(R.string.phone_number)) },
                    placeholder = { Text(stringResource(R.string.block_number_hint)) }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSendCommand("#BLOKKEER $blockNumberInput")
                    showBlockDialog = false
                    blockNumberInput = ""
                }) {
                    Text(stringResource(R.string.block))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SafetyPreview() {
    SeniorenBeheerderTheme {
        SafetyContent(
            state = SeniorState(
                antiScamEnabled = true,
                settingsLocked = false,
                privacyReport = "GPS: OK\nSMS: OK\nBEL: NEE"
            ),
            onSendCommand = {},
            onHandleIncomingSms = {}
        )
    }
}

