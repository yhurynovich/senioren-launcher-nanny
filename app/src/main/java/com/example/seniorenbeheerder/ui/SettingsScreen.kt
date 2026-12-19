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
import androidx.compose.ui.unit.dp
import com.example.seniorenbeheerder.SeniorenViewModel
import kotlin.math.roundToInt

import androidx.compose.ui.tooling.preview.Preview
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.update.UpdateStatus
import com.example.seniorenbeheerder.ui.theme.SeniorenBeheerderTheme

@Composable
fun SettingsScreen(viewModel: SeniorenViewModel, modifier: Modifier = Modifier) {
    SettingsContent(
        state = viewModel.state,
        onSendCommand = viewModel::sendCommand,
        onSavePin = viewModel::updatePin,
        onChannelChange = viewModel::updateChannel,
        update = viewModel.updateStatus,
        onCheckUpdate = viewModel::checkForUpdate,
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    state: SeniorState,
    onSendCommand: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSavePin: (String) -> Unit = {},
    onChannelChange: (com.example.seniorenbeheerder.data.Channel) -> Unit = {},
    update: UpdateStatus = UpdateStatus.Idle,
    onCheckUpdate: () -> Unit = {}
) {
    var helperPin by remember(state.pin) { mutableStateOf(state.pin) }
    var localVolume by remember(state.volumeLevel) { mutableStateOf(state.volumeLevel.toFloat()) }
    var localMediaVolume by remember(state.mediaVolumeLevel) { mutableStateOf(state.mediaVolumeLevel.toFloat()) }
    var localBrightness by remember(state.brightnessLevel) { mutableStateOf(state.brightnessLevel.toFloat()) }
    var localTextSize by remember(state.brightnessLevel) { mutableStateOf(3f) } // Placeholder

    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    
    var showOpenAppDialog by remember { mutableStateOf(false) }
    var appNameInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(stringResource(R.string.device_settings), style = MaterialTheme.typography.headlineMedium)

        // SMS or Telegram: how all commands on every screen reach the senior's phone.
        ChannelCard(channel = state.channel, onChannelChange = onChannelChange)

        // Volume Sliders
        SettingsCard(title = stringResource(R.string.ringtone_volume), icon = Icons.Default.VolumeUp) {
            Slider(
                value = localVolume,
                onValueChange = { localVolume = it },
                onValueChangeFinished = { onSendCommand("#VOLUME ${localVolume.roundToInt()}") },
                // The launcher's #VOLUME takes 0-10 (whatever scale the phone itself has)
                valueRange = 0f..10f,
                steps = 9
            )
            Text("${localVolume.roundToInt()}/10", modifier = Modifier.align(Alignment.End))
            Spacer(Modifier.height(8.dp))
            // The launcher's #VOLUME_VAST: turning the ring volume down on the senior's phone is undone.
            Text(stringResource(R.string.volume_keep_desc), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            // Two buttons, not a switch: the Nanny doesn't know whether it is on right now.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onSendCommand("#VOLUME_VAST ON") },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.volume_keep_on)) }
                OutlinedButton(
                    onClick = { onSendCommand("#VOLUME_VAST OFF") },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.volume_keep_off)) }
            }
        }

        SettingsCard(title = stringResource(R.string.media_volume), icon = Icons.Default.MusicNote) {
            Slider(
                value = localMediaVolume,
                onValueChange = { localMediaVolume = it },
                onValueChangeFinished = { onSendCommand("#VOLUME_MEDIA ${localMediaVolume.roundToInt()}") },
                valueRange = 0f..10f,
                steps = 9
            )
            Text("${localMediaVolume.roundToInt()}/10", modifier = Modifier.align(Alignment.End))
        }

        SettingsCard(title = stringResource(R.string.brightness), icon = Icons.Default.BrightnessMedium) {
            Slider(
                value = localBrightness,
                onValueChange = { localBrightness = it },
                onValueChangeFinished = { onSendCommand("#HELDER ${localBrightness.roundToInt()}") },
                valueRange = 1f..10f,
                steps = 8
            )
            Text("${localBrightness.roundToInt()}/10", modifier = Modifier.align(Alignment.End))
        }

        // Toggles
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                ToggleRow(
                    label = "Wi-Fi",
                    checked = state.isWifiEnabled,
                    onCheckedChange = { onSendCommand("#WIFI ${if (it) "ON" else "OFF"}") }
                )
                HorizontalDivider()
                ToggleRow(
                    label = "Bluetooth",
                    checked = state.isBluetoothEnabled,
                    onCheckedChange = { onSendCommand("#BT ${if (it) "ON" else "OFF"}") }
                )
                HorizontalDivider()
                ToggleRow(
                    label = stringResource(R.string.silent_mode),
                    checked = state.isSilentMode,
                    onCheckedChange = { onSendCommand("#STIL ${if (it) "ON" else "OFF"}") }
                )
            }
        }

        Text(stringResource(R.string.ui_display), style = MaterialTheme.typography.titleMedium)
        
        SettingsCard(title = stringResource(R.string.text_size), icon = Icons.Default.TextFormat) {
            Slider(
                value = localTextSize,
                onValueChange = { localTextSize = it },
                onValueChangeFinished = { onSendCommand("#LETTER ${localTextSize.roundToInt()}") },
                valueRange = 1f..5f,
                steps = 3
            )
            val labels = listOf(stringResource(R.string.text_size_small), stringResource(R.string.text_size_normal), stringResource(R.string.text_size_large), stringResource(R.string.text_size_extra_large), stringResource(R.string.text_size_huge))
            Text(labels[localTextSize.roundToInt() - 1], modifier = Modifier.align(Alignment.End))
        }

        SettingsCard(title = stringResource(R.string.screen_timeout), icon = Icons.Default.Timer) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("1", "2", "5", "MAX").forEach { min ->
                    OutlinedButton(
                        onClick = { onSendCommand("#SCHERM_TIJD $min") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (min == "MAX") stringResource(R.string.timeout_max) else stringResource(R.string.minutes_short, min))
                    }
                }
            }
        }

        Text(stringResource(R.string.app_management), style = MaterialTheme.typography.titleMedium)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showOpenAppDialog = true }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.open_app))
                }
                Button(onClick = { onSendCommand("#APP_LIJST") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.List, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.app_list))
                }
            }
            Button(
                onClick = { onSendCommand("#NOTIFICATIES_WEG") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.NotificationsOff, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.clear_notifications))
            }
        }

        Text(stringResource(R.string.system_security), style = MaterialTheme.typography.titleMedium)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // The PIN chosen on the senior's phone: sent in front of every command (changes need it).
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = helperPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) helperPin = it },
                    label = { Text(stringResource(R.string.helper_pin)) },
                    supportingText = {
                        if (state.pinOutdated) Text(stringResource(R.string.pin_outdated), color = MaterialTheme.colorScheme.error)
                        else Text(stringResource(R.string.helper_pin_hint))
                    },
                    isError = state.pinOutdated,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { onSavePin(helperPin) }, enabled = helperPin.length == 4 && helperPin != state.pin) {
                    Text(stringResource(R.string.save))
                }
            }

            Button(onClick = { showPinDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Lock, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.change_pin))
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onSendCommand("#UPGRADE") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.upgrade_launcher))
                }
                Button(
                    onClick = { onSendCommand("#RESTART") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.restart_app))
                }
            }

            state.remoteStatus?.let { status ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.last_reply), style = MaterialTheme.typography.titleSmall)
                        Text(status, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        AppUpdateCard(update, onCheckUpdate)
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(stringResource(R.string.pin_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    // The launcher takes exactly 4 digits for #PIN
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text(stringResource(R.string.new_pin)) },
                    placeholder = { Text(stringResource(R.string.pin_hint)) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(enabled = pinInput.length == 4, onClick = {
                    onSendCommand("#PIN $pinInput")
                    showPinDialog = false
                    pinInput = ""
                }) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showOpenAppDialog) {
        AlertDialog(
            onDismissRequest = { showOpenAppDialog = false },
            title = { Text(stringResource(R.string.open_app_title)) },
            text = {
                OutlinedTextField(
                    value = appNameInput,
                    onValueChange = { appNameInput = it },
                    label = { Text(stringResource(R.string.app_name_label)) },
                    placeholder = { Text(stringResource(R.string.app_name_hint)) }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSendCommand("#OPEN $appNameInput")
                    showOpenAppDialog = false
                    appNameInput = ""
                }) {
                    Text(stringResource(R.string.open))
                }
            },
            dismissButton = {
                TextButton(onClick = { showOpenAppDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsPreview() {
    SeniorenBeheerderTheme {
        SettingsContent(
            state = SeniorState(
                volumeLevel = 10,
                isWifiEnabled = true,
                isSilentMode = false
            ),
            onSendCommand = {}
        )
    }
}


@Composable
fun SettingsCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** This app's own version, and whether GitHub has a newer one (with a link to its release page). */
@Composable
fun AppUpdateCard(update: UpdateStatus, onCheck: () -> Unit) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    SettingsCard(title = stringResource(R.string.update_card_title), icon = Icons.Default.Info) {
        Text(stringResource(R.string.update_installed, com.example.seniorenbeheerder.BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodyLarge)
        when (update) {
            UpdateStatus.Checking -> Text(stringResource(R.string.update_checking))
            UpdateStatus.UpToDate -> Text(stringResource(R.string.update_up_to_date))
            UpdateStatus.Failed -> Text(stringResource(R.string.update_failed), color = MaterialTheme.colorScheme.error)
            is UpdateStatus.Available -> Text(
                stringResource(R.string.update_available, update.release.version),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall
            )
            UpdateStatus.Idle -> Unit
        }
        Spacer(Modifier.height(8.dp))
        if (update is UpdateStatus.Available) {
            Button(onClick = { uriHandler.openUri(update.release.pageUrl) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.update_download))
            }
        } else {
            OutlinedButton(onClick = onCheck, enabled = update != UpdateStatus.Checking, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.update_check))
            }
        }
    }
}
