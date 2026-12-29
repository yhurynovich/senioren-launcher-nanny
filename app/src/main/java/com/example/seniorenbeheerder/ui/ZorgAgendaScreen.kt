package com.example.seniorenbeheerder.ui

import com.example.seniorenbeheerder.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.seniorenbeheerder.SeniorenViewModel

import androidx.compose.ui.tooling.preview.Preview
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.ui.theme.SeniorenBeheerderTheme

@Composable
fun ZorgAgendaScreen(viewModel: SeniorenViewModel, modifier: Modifier = Modifier) {
    ZorgAgendaContent(
        state = viewModel.state,
        onSendCommand = viewModel::sendCommand,
        onHandleIncomingSms = viewModel::handleIncomingSms,
        modifier = modifier
    )
}

@Composable
fun ZorgAgendaContent(
    state: SeniorState,
    onSendCommand: (String) -> Unit,
    onHandleIncomingSms: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var medicijnNaam by remember { mutableStateOf("") }
    var medicijnTijd by remember { mutableStateOf("08:00") }
    
    var voorraadNaam by remember { mutableStateOf("") }
    var voorraadAantal by remember { mutableStateOf("") }

    var agendaTekst by remember { mutableStateOf("") }
    var agendaDatum by remember { mutableStateOf("24-12") }
    var agendaTijd by remember { mutableStateOf("10:00") }

    var wekkerTijd by remember { mutableStateOf("07:30") }
    val defaultAlarmLabel = stringResource(R.string.alarm_default_label)
    var wekkerLabel by remember { mutableStateOf(defaultAlarmLabel) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        FittedText(stringResource(R.string.care_title), style = MaterialTheme.typography.headlineMedium)

        ButtonGrid {
            Button(
                onClick = { onSendCommand("#AGENDA_VANDAAG") }
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.today))
            }
            Button(
                onClick = { onSendCommand("#WEKKERS_LIJST") }
            ) {
                Icon(Icons.Default.Alarm, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.alarms))
            }
        }

        if (state.agendaToday.isNotEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FittedText(stringResource(R.string.overview), style = MaterialTheme.typography.titleMedium)
                    state.agendaToday.forEach { item ->
                        Text("• $item", style = MaterialTheme.typography.bodyMedium)
                    }
                    TextButton(
                        onClick = { onHandleIncomingSms("Agenda: ") },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.End)
                    ) {
                        Text(stringResource(R.string.clear))
                    }
                }
            }
        }

        // Medicatie
        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.add_medication), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = medicijnNaam, onValueChange = { medicijnNaam = it }, label = { FittedText(stringResource(R.string.medication_name), maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = medicijnTijd, onValueChange = { medicijnTijd = it }, label = { FittedText(stringResource(R.string.time_example), maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                Button(onClick = { onSendCommand("#MEDICIJN $medicijnTijd $medicijnNaam") }, modifier = Modifier.align(androidx.compose.ui.Alignment.End)) {
                    Text(stringResource(R.string.remind))
                }
            }
        }

        // Voorraad
        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.update_stock), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = voorraadNaam, onValueChange = { voorraadNaam = it }, label = { FittedText(stringResource(R.string.stock_item_name), maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = voorraadAantal, onValueChange = { voorraadAantal = it }, label = { FittedText(stringResource(R.string.stock_amount), maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                Button(onClick = { onSendCommand("#VOORRAAD $voorraadNaam $voorraadAantal") }, modifier = Modifier.align(androidx.compose.ui.Alignment.End)) {
                    Text(stringResource(R.string.update))
                }
            }
        }

        // Agenda Afspraak
        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.new_appointment), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = agendaTekst, onValueChange = { agendaTekst = it }, label = { FittedText(stringResource(R.string.appointment_what), maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = agendaDatum, onValueChange = { agendaDatum = it }, label = { FittedText(stringResource(R.string.appointment_when), maxLines = 1) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = agendaTijd, onValueChange = { agendaTijd = it }, label = { FittedText(stringResource(R.string.appointment_time), maxLines = 1) }, modifier = Modifier.weight(1f))
                }
                Button(onClick = { onSendCommand("#AGENDA $agendaDatum $agendaTijd $agendaTekst") }, modifier = Modifier.align(androidx.compose.ui.Alignment.End)) {
                    Text(stringResource(R.string.schedule))
                }
            }
        }

        // Wekker
        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.new_alarm), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = wekkerTijd, onValueChange = { wekkerTijd = it }, label = { FittedText(stringResource(R.string.alarm_time), maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = wekkerLabel, onValueChange = { wekkerLabel = it }, label = { FittedText(stringResource(R.string.alarm_label), maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                Button(onClick = { onSendCommand("#WEKKER $wekkerTijd $wekkerLabel") }, modifier = Modifier.align(androidx.compose.ui.Alignment.End)) {
                    Text(stringResource(R.string.set_alarm))
                }
            }
        }

        // Extra Tools
        Button(
            onClick = { onSendCommand("#RADIO_STOP") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)
        ) {
            Icon(Icons.Default.Radio, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.stop_radio))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ZorgAgendaPreview() {
    SeniorenBeheerderTheme {
        ZorgAgendaContent(
            state = SeniorState(
                agendaToday = listOf("09:00: Wandelen", "12:30: Lunch", "18:00: Medicatie")
            ),
            onSendCommand = {},
            onHandleIncomingSms = {}
        )
    }
}

