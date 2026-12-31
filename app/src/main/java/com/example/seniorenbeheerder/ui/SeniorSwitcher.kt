package com.example.seniorenbeheerder.ui

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.seniorenbeheerder.R
import com.example.seniorenbeheerder.SeniorenViewModel
import com.example.seniorenbeheerder.data.Senior
import kotlinx.coroutines.delay

/** On top of every screen: whose phone the buttons below work on. A tap shows all seniors. */
@Composable
fun SeniorBar(viewModel: SeniorenViewModel, modifier: Modifier = Modifier, editShown: Boolean = false, onEditClosed: () -> Unit = {}) {
    var showList by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Senior?>(null) }
    var adding by remember { mutableStateOf(false) }
    val seniors = viewModel.seniors
    val shown = seniors.firstOrNull { it.id == viewModel.shownId } ?: return
    if (editShown) editing = shown

    if (shown.number.isNotBlank() || seniors.size > 1) ShownSenior(shown, seniors.size, modifier) { showList = true }

    if (showList) AlertDialog(
        onDismissRequest = { showList = false },
        title = { Text(stringResource(R.string.seniors_title)) },
        text = {
            SeniorList(seniors, viewModel.shownId, Modifier.verticalScroll(rememberScrollState()),
                onShow = { viewModel.show(it); showList = false }, onEdit = { editing = it }, onAdd = { adding = true }, onAskAll = viewModel::askAll)
        },
        confirmButton = { TextButton(onClick = { showList = false }) { Text(stringResource(R.string.close)) } }
    )
    if (adding || editing != null) SeniorDialog(
        editing, canRemove = seniors.size > 1, isTaken = { viewModel.isTaken(it, editing?.id) },
        onSave = { name, number, photo -> viewModel.saveSenior(editing?.id, name, number, photo); if (adding) showList = false; adding = false; editing = null; onEditClosed() },
        onRemove = { editing?.let { viewModel.removeSenior(it.id) }; editing = null; onEditClosed() },
        onClose = { adding = false; editing = null; onEditClosed() }
    )
}

@Composable
fun ShownSenior(senior: Senior, count: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 6.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            PersonPhoto(senior.name, senior.photo, 40.dp)
            FittedText(senior.title, Modifier.weight(1f), MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), maxLines = 2)
            if (count > 1) Text("$count", style = MaterialTheme.typography.titleMedium)
            Icon(Icons.Default.ArrowDropDown, contentDescription = stringResource(R.string.seniors_title))
        }
    }
}

/** Every senior with what was last heard from their phone. */
@Composable
fun SeniorList(seniors: List<Senior>, shown: Int, modifier: Modifier = Modifier, onShow: (Int) -> Unit, onEdit: (Senior) -> Unit, onAdd: () -> Unit, onAskAll: () -> Unit) {
    Column(modifier, Arrangement.spacedBy(8.dp)) {
        for (s in seniors) {
            Surface(
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
                color = if (s.id == shown) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (s.id == shown) 2.dp else 1.dp, if (s.id == shown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.clickable { onShow(s.id) }.heightIn(min = 64.dp).padding(start = 12.dp, top = 8.dp, bottom = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    PersonPhoto(s.name, s.photo, 44.dp)
                    Column(Modifier.weight(1f)) {
                        FittedText(s.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        if (s.name.isNotBlank()) FittedText(s.number, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                        FittedText(lastHeard(s), style = MaterialTheme.typography.bodyMedium)
                        if (s.pinOutdated) FittedText(stringResource(R.string.pin_changed_title), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                    IconButton(onClick = { onEdit(s) }) { Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit)) }
                }
            }
        }
        if (seniors.size > 1) OutlinedButton(onClick = onAskAll, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.seniors_ask_all)) }
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.senior_add)) }
    }
}

/** "🔋 85% · 5 minutes ago", or that the phone has not answered yet. */
@Composable
fun lastHeard(senior: Senior): String {
    val at = senior.lastReplyAt ?: return stringResource(R.string.no_answer_yet)
    return listOfNotNull(senior.battery?.let { (if (it <= 20) "⚠️ 🔋" else "🔋") + " $it%" }, ago(at)).joinToString(" · ")
}

/** "just now", "5 minutes ago": keeps counting while it is on the screen. */
@Composable
fun ago(at: Long): String {
    val now by produceState(System.currentTimeMillis(), at) { while (true) { value = System.currentTimeMillis(); delay(20_000) } }
    return if (now - at < DateUtils.MINUTE_IN_MILLIS) stringResource(R.string.just_now) else DateUtils.getRelativeTimeSpanString(at, now, DateUtils.MINUTE_IN_MILLIS).toString()
}

/** Name, number and photo of a senior; [senior] null: a new one. */
@Composable
fun SeniorDialog(senior: Senior?, canRemove: Boolean, isTaken: (String) -> Boolean, onSave: (String, String, String?) -> Unit, onRemove: () -> Unit, onClose: () -> Unit, isFirst: Boolean = false) {
    var name by rememberSaveable { mutableStateOf(senior?.name ?: "") }
    var number by rememberSaveable { mutableStateOf(senior?.number ?: "") }
    var photo by rememberSaveable { mutableStateOf(senior?.photo) }
    var removing by remember { mutableStateOf(false) }
    val pick = rememberPhotoPicker(400, Photos::newSeniorPhoto) { photo = it.file.path }
    // A photo that was chosen but not saved isn't kept.
    val cancel = { photo?.takeIf { it != senior?.photo }?.let { java.io.File(it).delete() }; onClose() }
    val taken = number.isNotBlank() && isTaken(number)

    if (removing) {
        ConfirmDialog(stringResource(R.string.senior_remove), stringResource(R.string.senior_remove_text, senior?.title.orEmpty()), stringResource(R.string.remove), onRemove) { removing = false }
        return
    }
    AlertDialog(
        onDismissRequest = { if (!isFirst) cancel() },
        title = { Text(stringResource(if (senior == null) R.string.senior_add else R.string.senior_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(12.dp)) {
                if (isFirst) Text(stringResource(R.string.phone_setup_text))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PersonPhoto(name, photo, 56.dp)
                    Column(Modifier.weight(1f)) {
                        TextButton(onClick = pick) { Text(stringResource(R.string.photo_choose)) }
                        if (photo != null) TextButton(onClick = { photo = null }) { Text(stringResource(R.string.photo_remove)) }
                    }
                }
                OutlinedTextField(name, { name = it.take(40) }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.name)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
                OutlinedTextField(number, { number = it }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.phone_number)) }, singleLine = true, isError = taken,
                    supportingText = if (taken) { { Text(stringResource(R.string.senior_taken)) } } else null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                if (senior != null && canRemove) TextButton(onClick = { removing = true }) { Text(stringResource(R.string.senior_remove), color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { Button(onClick = { onSave(name, number, photo) }, enabled = number.count { it.isDigit() } >= 6 && !taken) { Text(stringResource(R.string.save)) } },
        dismissButton = if (isFirst) null else { { TextButton(onClick = cancel) { Text(stringResource(R.string.cancel)) } } }
    )
}

/** Asks before something is taken away from the senior's phone or this one. */
@Composable
fun ConfirmDialog(title: String, text: String, yes: String, onYes: () -> Unit, onNo: () -> Unit) = AlertDialog(
    onDismissRequest = onNo,
    title = { Text(title) },
    text = { Text(text, Modifier.verticalScroll(rememberScrollState())) },
    confirmButton = { Button(onClick = onYes) { Text(yes) } },
    dismissButton = { TextButton(onClick = onNo) { Text(stringResource(R.string.cancel)) } }
)
