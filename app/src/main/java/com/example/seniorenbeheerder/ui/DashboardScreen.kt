package com.example.seniorenbeheerder.ui

import com.example.seniorenbeheerder.R
import androidx.compose.ui.res.stringResource
import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import com.example.seniorenbeheerder.SeniorenViewModel
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.ui.theme.SeniorenBeheerderTheme
import kotlinx.coroutines.delay

import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun DashboardScreen(viewModel: SeniorenViewModel, modifier: Modifier = Modifier) {
    DashboardContent(
        state = viewModel.state,
        onUpdatePhoneNumber = viewModel::updatePhoneNumber,
        onSendCommand = viewModel::sendCommand,
        onHandleIncomingSms = { viewModel.handleIncomingSms(it) },
        onEncrypt = viewModel::connect,
        modifier = modifier
    )
}

@Composable
fun DashboardContent(
    state: SeniorState,
    onUpdatePhoneNumber: (String) -> Unit,
    onSendCommand: (String) -> Unit,
    onHandleIncomingSms: (String) -> Unit,
    modifier: Modifier = Modifier,
    onEncrypt: () -> Unit = {}
) {
    var showPhoneDialog by remember { mutableStateOf(false) }
    var phoneNumberInput by remember { mutableStateOf(state.phoneNumber) }
    var popupMessage by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // High-end Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.dashboard_managing),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FittedText(
                        text = if (state.phoneNumber.isBlank()) stringResource(R.string.not_set) else state.phoneNumber,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
                FilledIconButton(
                    onClick = { showPhoneDialog = true },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
                }
            }
            // Own row: next to the number there is no room for it with a large font
            Button(
                onClick = { onSendCommand("#STATUS") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sync))
            }
        }

        if (state.isSyncing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )
        }

        // Offered until it is on: the PIN and the answers are readable in every SMS without it.
        if (state.link.status != com.example.seniorenbeheerder.secure.Link.Status.ON && state.phoneNumber.isNotBlank() && state.pin.length == 4)
            EncryptionCard(state, onConnect = onEncrypt, onStop = null)

        // Stats Grid
        val statTitles = listOf(stringResource(R.string.battery), stringResource(R.string.network), stringResource(R.string.volume))
        // A dash until the phone has reported it: 0% would look like an empty battery.
        val battery = state.batteryLevel?.let { "$it%" } ?: "—"
        val volume = state.volumeLevel?.let { "$it/10" } ?: "—"
        val batteryLow = state.batteryLevel != null && state.batteryLevel <= 20
        val statValues = listOf(battery, stringResource(R.string.signal), volume)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusCard(
                stringResource(R.string.battery),
                battery,
                if (batteryLow) Icons.Outlined.BatteryAlert else Icons.Outlined.BatteryFull,
                if (batteryLow) Color.Red else MaterialTheme.colorScheme.primary,
                statTitles, statValues, Modifier.weight(1f)
            )
            StatusCard(
                stringResource(R.string.network),
                stringResource(R.string.signal),
                Icons.Outlined.NetworkCheck,
                MaterialTheme.colorScheme.secondary,
                statTitles, statValues, Modifier.weight(1f),
                onClick = { onSendCommand("#NETWERK") }
            )
            StatusCard(
                stringResource(R.string.volume),
                volume,
                if (state.isSilentMode) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                MaterialTheme.colorScheme.tertiary,
                statTitles, statValues, Modifier.weight(1f)
            )
        }

        // Section: Location
        SectionHeader(stringResource(R.string.section_location))
        
        if (state.latitude != null && state.longitude != null) {
            val geoPoint = GeoPoint(state.latitude, state.longitude)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Box(Modifier.fillMaxSize()) {
                    AndroidView(
                        factory = { context ->
                            MapView(context).apply {
                                setTileSource(OSM_TILES)
                                setMultiTouchControls(true)
                                controller.setZoom(16.0)
                                controller.setCenter(geoPoint)
                                
                                val marker = Marker(this)
                                marker.position = geoPoint
                                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                marker.title = context.getString(R.string.senior_location)
                                overlays.add(marker)

                                setOnTouchListener { v, _ ->
                                    v.parent.requestDisallowInterceptTouchEvent(true)
                                    false
                                }
                            }
                        },
                        update = { view ->
                            view.controller.animateTo(geoPoint)
                            val marker = view.overlays.filterIsInstance<Marker>().firstOrNull()
                            marker?.position = geoPoint
                            view.invalidate()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        tonalElevation = 4.dp
                    ) {
                        IconButton(onClick = { onHandleIncomingSms("Locatie: ") }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            state.locationSentAt?.let { LocationAge(it) }
            if (!state.locationConfirmed) Text(
                stringResource(R.string.location_unconfirmed),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth()
            )
        }
        OutlinedActionTile(
            title = stringResource(R.string.request_location),
            subtitle = stringResource(R.string.request_location_desc),
            icon = Icons.Outlined.LocationOn,
            onClick = { onSendCommand("#WAAR") }
        )

        // Quick Actions
        SectionHeader(stringResource(R.string.section_interaction))
        ButtonGrid(spacing = 12.dp) {
            ModernActionButton(
                text = stringResource(R.string.ring),
                icon = Icons.Outlined.NotificationsActive,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = { onSendCommand("#ZOEK") }
            )
            ModernActionButton(
                text = stringResource(R.string.call_me),
                icon = Icons.Outlined.Call,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = { onSendCommand("#BEL_TERUG") }
            )
        }

        // Tools Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.tools), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    FittedText(stringResource(R.string.flashlight), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    
                    Row {
                        FilledTonalIconButton(onClick = { onSendCommand("#LAMP ON") }) {
                            Icon(Icons.Default.FlashlightOn, contentDescription = stringResource(R.string.on))
                        }
                        Spacer(Modifier.width(4.dp))
                        FilledTonalIconButton(onClick = { onSendCommand("#LAMP OFF") }) {
                            Icon(Icons.Default.FlashlightOff, contentDescription = stringResource(R.string.off))
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.screen_message), style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = popupMessage,
                        onValueChange = { popupMessage = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.screen_message_hint)) },
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            IconButton(onClick = { 
                                onSendCommand("#BERICHT $popupMessage")
                                popupMessage = ""
                            }) {
                                Icon(Icons.Default.Send, contentDescription = stringResource(R.string.send), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }

    // Dialogs (unchanged logic, updated visuals)
    if (showPhoneDialog) {
        AlertDialog(
            onDismissRequest = { showPhoneDialog = false },
            title = { Text(stringResource(R.string.phone_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = phoneNumberInput,
                    onValueChange = { phoneNumberInput = it },
                    label = { Text(stringResource(R.string.senior_phone_number)) },
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdatePhoneNumber(phoneNumberInput)
                    showPhoneDialog = false
                }) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPhoneDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

/** How long ago the position on the map was sent; the pin itself looks the same after a minute and after a day. */
@Composable
fun LocationAge(sentAt: Long) {
    val now by produceState(System.currentTimeMillis(), sentAt) {
        while (true) {
            value = System.currentTimeMillis()
            delay(20_000)
        }
    }
    val age = if (now - sentAt < DateUtils.MINUTE_IN_MILLIS) stringResource(R.string.just_now)
        else DateUtils.getRelativeTimeSpanString(sentAt, now, DateUtils.MINUTE_IN_MILLIS).toString()
    Text(stringResource(R.string.location_sent, age), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth())
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        color = MaterialTheme.colorScheme.onBackground
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusCard(title: String, value: String, icon: ImageVector, iconColor: Color, titles: List<String>, values: List<String>, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(12.dp))
            FittedText(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, group = titles)
            FittedText(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, group = values)
        }
    }
}

@Composable
fun ModernActionButton(text: String, icon: ImageVector, containerColor: Color, contentColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        contentPadding = PaddingValues(12.dp)
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(text, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutlinedActionTile(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = CardDefaults.outlinedCardBorder(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                FittedText(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                FittedText(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    SeniorenBeheerderTheme {
        DashboardContent(
            state = SeniorState(
                phoneNumber = "+31612345678",
                batteryLevel = 85,
                volumeLevel = 10
            ),
            onUpdatePhoneNumber = {},
            onSendCommand = {},
            onHandleIncomingSms = {}
        )
    }
}
