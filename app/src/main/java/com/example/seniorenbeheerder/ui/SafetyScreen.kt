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
import com.example.seniorenbeheerder.data.FallDetection
import com.example.seniorenbeheerder.data.SeniorState
import kotlin.math.roundToInt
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
    var showStopDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var blockNumberInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        FittedText(stringResource(R.string.safety_title), style = MaterialTheme.typography.headlineMedium)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OnOffRow(stringResource(R.string.anti_scam)) { onSendCommand("#VEILIG ${if (it) "ON" else "OFF"}") }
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
                OnOffRow(stringResource(R.string.lock_settings)) { onSendCommand("#SLOT ${if (it) "ON" else "OFF"}") }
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
                ButtonGrid {
                    OutlinedButton(
                        onClick = { onSendCommand("#SOS_BALK ON") }
                    ) { Text(stringResource(R.string.sos_bar_show)) }
                    OutlinedButton(
                        onClick = { onSendCommand("#SOS_BALK OFF") }
                    ) { Text(stringResource(R.string.sos_bar_hide)) }
                }
            }
        }

        FallDetectionCard(state, onSendCommand)

        SettingCard(R.string.battery_sms, R.string.battery_sms_desc, state.batterySms) { onSendCommand("#ACCU ${if (it) "ON" else "OFF"}") }

        SettingCard(R.string.home_lock, R.string.home_lock_desc, state.homeLocked) { onSendCommand("#HOME_SLOT ${if (it) "ON" else "OFF"}") }

        Text(stringResource(R.string.remote_help), style = MaterialTheme.typography.titleMedium)

        ButtonGrid {
            Button(
                onClick = { onSendCommand("#PING") }
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.ask_ok))
            }
            Button(
                onClick = { onSendCommand("#SPEAKER") }
            ) {
                Icon(Icons.Default.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.force_speaker))
            }
        }

        Text(stringResource(R.string.diagnostics), style = MaterialTheme.typography.titleMedium)

        ButtonGrid {
            Button(
                onClick = { onSendCommand("#PRIVACY") }
            ) {
                Icon(Icons.Default.Shield, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                FittedText(stringResource(R.string.privacy_status))
            }
            Button(
                onClick = { onSendCommand("#INFO_PLUS") }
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
        OutlinedButton(
            onClick = { showStopDialog = true },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.sos_stop), style = MaterialTheme.typography.titleLarge)
        }
        // A refusal (wrong PIN) belongs here too: an SOS that goes on must not look stopped.
        (state.sosReply ?: state.problem)?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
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

    if (showStopDialog) {
        AlertDialog(
            onDismissRequest = { showStopDialog = false },
            title = { Text(stringResource(R.string.sos_stop)) },
            text = { Text(stringResource(R.string.sos_stop_text)) },
            confirmButton = {
                Button(onClick = { onSendCommand("#SOS_STOP"); showStopDialog = false }) { Text(stringResource(R.string.sos_stop_yes)) }
            },
            dismissButton = { TextButton(onClick = { showStopDialog = false }) { Text(stringResource(R.string.cancel)) } }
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

/** A setting that the senior's phone reports, with On and Off. */
@Composable
private fun SettingCard(title: Int, description: Int, on: Boolean?, onSet: (Boolean) -> Unit) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OnOffRow(stringResource(title), onOffText(on), onSet)
            Text(stringResource(description), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun FallDetectionCard(state: SeniorState, onSendCommand: (String) -> Unit) {
    var seconds by remember(state.fallSeconds) { mutableStateOf(state.fallSeconds?.toFloat()) }
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OnOffRow(stringResource(R.string.fall_detection), onOffText(state.fallDetection?.let { it != FallDetection.OFF })) {
                onSendCommand("#VAL ${if (it) "ON" else "OFF"}")
            }
            if (state.fallDetection == FallDetection.NOT_WORKING) {
                Text(stringResource(R.string.fall_not_working), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Text(stringResource(R.string.fall_detection_desc), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.fall_seconds), style = MaterialTheme.typography.bodyLarge)
            Slider(
                value = seconds ?: 10f,
                onValueChange = { seconds = it },
                onValueChangeFinished = { seconds?.let { onSendCommand("#VAL ${it.roundToInt()}") } },
                // What the launcher takes, in steps of 5
                valueRange = 10f..120f,
                steps = 21
            )
            Text(seconds?.let { stringResource(R.string.seconds_short, it.roundToInt()) } ?: "—", modifier = Modifier.align(Alignment.End))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SafetyPreview() {
    SeniorenBeheerderTheme {
        SafetyContent(
            state = SeniorState(
                privacyReport = "GPS: OK\nSMS: OK\nBEL: NEE"
            ),
            onSendCommand = {},
            onHandleIncomingSms = {}
        )
    }
}

