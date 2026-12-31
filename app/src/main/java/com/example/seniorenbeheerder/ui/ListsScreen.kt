package com.example.seniorenbeheerder.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.seniorenbeheerder.R
import com.example.seniorenbeheerder.SeniorenViewModel
import com.example.seniorenbeheerder.data.Channel
import com.example.seniorenbeheerder.data.SeniorAlarm
import com.example.seniorenbeheerder.data.SeniorContact
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.telegram.NannyTelegram
import com.example.seniorenbeheerder.telegram.TgSenior

@Composable
fun ListsScreen(viewModel: SeniorenViewModel, modifier: Modifier = Modifier) {
    val state = viewModel.state
    val context = LocalContext.current
    val seniors by NannyTelegram.seniors.collectAsState()
    val onTelegram = seniors[remember(state.phoneNumber) { NannyTelegram.digitsOf(context, state.phoneNumber) }] is TgSenior.Found
    var photoFor by rememberSaveable { mutableStateOf<Long?>(null) }
    val pick = rememberPhotoPicker(1024, Photos::toSend) { photo -> photoFor?.let { viewModel.sendContactPhoto(it, photo.file, photo.width, photo.height) } }
    ListsContent(state, viewModel::sendCommand, modifier, onTelegram) { photoFor = it; pick() }
}

/**
 * The contacts, alarms and blocked numbers on the senior's phone. Everything shown here is what that phone answered;
 * a change shows up when it has answered that it is done.
 */
@Composable
fun ListsContent(state: SeniorState, onSendCommand: (String) -> Unit, modifier: Modifier = Modifier, onTelegram: Boolean = false, onChoosePhoto: (Long) -> Unit = {}) {
    var open by remember { mutableStateOf<Long?>(null) }
    var adding by remember { mutableStateOf(false) }
    var removingAlarm by remember { mutableStateOf<SeniorAlarm?>(null) }
    var unblocking by remember { mutableStateOf<String?>(null) }
    val hasPin = state.pin.length == 4 && !state.pinOutdated

    Column(modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), Arrangement.spacedBy(16.dp)) {
        FittedText(stringResource(R.string.lists_title), style = MaterialTheme.typography.headlineMedium)
        if (!hasPin) Text((if (state.pinOutdated) stringResource(R.string.pin_changed_title) + "\n" else "") + stringResource(R.string.lists_need_pin), color = MaterialTheme.colorScheme.error)
        if (state.isSyncing) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.problem?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        val contacts = state.lists.contacts
        ListCard(stringResource(R.string.lists_contacts), Icons.Default.People, contacts != null, hasPin, { onSendCommand("#CONTACTEN") }) {
            if (contacts != null) {
                if (!contacts.isWhole) Text(stringResource(R.string.lists_part, contacts.items.size, contacts.total), style = MaterialTheme.typography.bodyMedium)
                if (contacts.items.isEmpty()) Text(stringResource(R.string.lists_empty))
                for (c in contacts.items) {
                    Row(Modifier.fillMaxWidth().clickable { open = c.id }.heightIn(min = 56.dp).padding(vertical = 4.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            FittedText(c.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            FittedText(c.number, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                            if (c.sos) FittedText("🆘 " + stringResource(R.string.lists_gets_sos), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (c.hasPhoto) Text("📷")
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
                    }
                    HorizontalDivider()
                }
                OutlinedButton(onClick = { adding = true }, Modifier.fillMaxWidth(), enabled = hasPin) { Text(stringResource(R.string.contact_add)) }
            }
        }

        val alarms = state.lists.alarms
        ListCard(stringResource(R.string.alarms), Icons.Default.Alarm, alarms != null, true, { onSendCommand("#WEKKERS_LIJST") }) {
            if (alarms != null) {
                if (alarms.isEmpty()) Text(stringResource(R.string.lists_empty))
                for (a in alarms) Entry(shownTime(a.time) + "  " + a.label, Icons.Default.Delete, stringResource(R.string.remove), hasPin) { removingAlarm = a }
                Text(stringResource(R.string.lists_alarm_hint), style = MaterialTheme.typography.bodySmall)
            }
        }

        val blocked = state.lists.blocked
        ListCard(stringResource(R.string.lists_blocked), Icons.Default.Block, blocked != null, hasPin, { onSendCommand("#GEBLOKKEERD") }) {
            if (blocked != null) {
                if (!blocked.isWhole) Text(stringResource(R.string.lists_part, blocked.items.size, blocked.total), style = MaterialTheme.typography.bodyMedium)
                if (blocked.items.isEmpty()) Text(stringResource(R.string.lists_empty))
                for (n in blocked.items) Entry(n, Icons.Default.Delete, stringResource(R.string.unblock), hasPin) { unblocking = n }
            }
        }
        Text(stringResource(R.string.lists_old_launcher), style = MaterialTheme.typography.bodySmall)
    }

    if (adding) ContactFields(stringResource(R.string.contact_add), "", "", { adding = false }) { name, number -> onSendCommand("#CONTACT $name $number"); adding = false }
    val contacts = state.lists.contacts
    contacts?.items?.firstOrNull { it.id == open }?.let { c ->
        ContactDialog(c, contacts.items.indexOf(c), contacts.items.size.takeIf { contacts.isWhole } ?: 0, hasPin,
            safeWay = state.link.isEncrypted || state.channel == Channel.TELEGRAM, onTelegram = onTelegram, onSendCommand = onSendCommand, onChoosePhoto = { onChoosePhoto(c.id) }) { open = null }
    }
    removingAlarm?.let { a -> ConfirmDialog(stringResource(R.string.remove), stringResource(R.string.alarm_remove_text, shownTime(a.time) + " " + a.label), stringResource(R.string.remove),
        { onSendCommand("#WEKKER_WEG ${a.id}"); removingAlarm = null }) { removingAlarm = null } }
    unblocking?.let { n -> ConfirmDialog(stringResource(R.string.unblock), stringResource(R.string.unblock_text, n), stringResource(R.string.unblock),
        { onSendCommand("#DEBLOKKEER $n"); unblocking = null }) { unblocking = null } }
}

@Composable
private fun ListCard(title: String, icon: ImageVector, known: Boolean, enabled: Boolean, onAsk: () -> Unit, content: @Composable () -> Unit) = SettingsCard(title, icon) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        content()
        if (known) TextButton(onClick = onAsk, enabled = enabled) { Text(stringResource(R.string.lists_again)) }
        else Button(onClick = onAsk, Modifier.fillMaxWidth(), enabled = enabled) { Text(stringResource(R.string.lists_ask)) }
    }
}

@Composable
private fun Entry(text: String, icon: ImageVector, action: String, enabled: Boolean, onClick: () -> Unit) =
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        FittedText(text, Modifier.weight(1f), MaterialTheme.typography.titleMedium)
        IconButton(onClick = onClick, enabled = enabled) { Icon(icon, contentDescription = action) }
    }

/** Everything that can be done with one contact. [count] 0: the list isn't complete, so its place isn't known. */
@Composable
private fun ContactDialog(
    c: SeniorContact, place: Int, count: Int, hasPin: Boolean, safeWay: Boolean, onTelegram: Boolean,
    onSendCommand: (String) -> Unit, onChoosePhoto: () -> Unit, onClose: () -> Unit
) {
    var changing by remember { mutableStateOf(false) }
    var asking by remember { mutableStateOf<String?>(null) }

    if (changing) {
        ContactFields(stringResource(R.string.contact_change), c.name, c.number, { changing = false }) { name, number -> onSendCommand("#CONTACT_WIJZIG ${c.id} $name $number"); onClose() }
        return
    }
    asking?.let { command ->
        val (title, text) = when {
            command.startsWith("#CONTACT_WEG") -> R.string.contact_remove to if (c.sos) R.string.contact_remove_sos_text else R.string.contact_remove_text
            command.endsWith(" ON") -> R.string.sos_on to R.string.sos_on_text
            else -> R.string.sos_off to R.string.sos_off_text
        }
        ConfirmDialog(stringResource(title), stringResource(text, c.name), stringResource(if (command.startsWith("#CONTACT_WEG")) R.string.remove else R.string.yes_change), { onSendCommand(command); onClose() }) { asking = null }
        return
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(c.name) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                ContactActions(c, place, count, hasPin, safeWay, onTelegram, onSendCommand, onChange = { changing = true }, onAsk = { asking = it }, onChoosePhoto = { onChoosePhoto(); onClose() })
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.close)) } }
    )
}

@Composable
fun ContactActions(
    c: SeniorContact, place: Int, count: Int, hasPin: Boolean, safeWay: Boolean, onTelegram: Boolean,
    onSendCommand: (String) -> Unit, onChange: () -> Unit, onAsk: (String) -> Unit, onChoosePhoto: () -> Unit
) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(c.number, style = MaterialTheme.typography.titleMedium)
    OutlinedButton(onClick = onChange, Modifier.fillMaxWidth(), enabled = hasPin) { Text(stringResource(R.string.contact_change)) }
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        FittedText("🆘 " + stringResource(R.string.lists_gets_sos), Modifier.weight(1f), MaterialTheme.typography.titleMedium)
        Switch(c.sos, { onAsk("#CONTACT_SOS ${c.id} ${if (it) "ON" else "OFF"}") }, enabled = hasPin && safeWay)
    }
    // An ordinary SMS can be read and its sender faked; the launcher refuses it too.
    if (!safeWay) Text(stringResource(R.string.sos_safe_way), style = MaterialTheme.typography.bodyMedium)
    if (count > 1) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        FittedText(stringResource(R.string.contact_place, place + 1, count), Modifier.weight(1f), MaterialTheme.typography.titleMedium)
        IconButton(onClick = { onSendCommand("#CONTACT_PLAATS ${c.id} $place") }, enabled = hasPin && place > 0) { Icon(Icons.Default.ArrowUpward, stringResource(R.string.move_up)) }
        IconButton(onClick = { onSendCommand("#CONTACT_PLAATS ${c.id} ${place + 2}") }, enabled = hasPin && place < count - 1) { Icon(Icons.Default.ArrowDownward, stringResource(R.string.move_down)) }
    }
    OutlinedButton(onClick = onChoosePhoto, Modifier.fillMaxWidth(), enabled = hasPin && onTelegram) { Text(stringResource(if (c.hasPhoto) R.string.photo_other else R.string.photo_choose)) }
    if (!onTelegram) Text(stringResource(R.string.photo_needs_telegram), style = MaterialTheme.typography.bodyMedium)
    if (c.hasPhoto) OutlinedButton(onClick = { onSendCommand("#CONTACT_FOTO ${c.id} OFF") }, Modifier.fillMaxWidth(), enabled = hasPin) { Text(stringResource(R.string.photo_remove)) }
    TextButton(onClick = { onAsk("#CONTACT_WEG ${c.id}") }, enabled = hasPin) { Text(stringResource(R.string.contact_remove), color = MaterialTheme.colorScheme.error) }
}

@Composable
private fun ContactFields(title: String, oldName: String, oldNumber: String, onClose: () -> Unit, onSave: (String, String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(oldName) }
    var number by rememberSaveable { mutableStateOf(oldNumber) }
    // Without spaces: the launcher takes the last word for the number.
    val clean = number.filter { it.isDigit() || it == '+' }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it.replace('\n', ' ').take(40) }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.name)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
                OutlinedTextField(number, { number = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.phone_number)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            }
        },
        confirmButton = { Button(onClick = { onSave(name.trim(), clean) }, enabled = name.isNotBlank() && clean.count { it.isDigit() } >= 3 && (name.trim() != oldName || clean != oldNumber)) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } }
    )
}
