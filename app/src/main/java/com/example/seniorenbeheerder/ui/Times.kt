package com.example.seniorenbeheerder.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Times and dates are shown and asked for the way this phone writes them; the commands to the senior's phone
 * always have "HH:MM" and "DD-MM".
 */
object Times {
    private val START = Regex("^(\\d{1,2}):(\\d{2})")

    /** "14:05" as "2:05 PM" on a 12-hour phone; what follows the time ("14:05: Doctor") stays. */
    fun show(text: String, is24Hour: Boolean, locale: Locale): String {
        val m = START.find(text) ?: return text
        val (hour, minute) = m.destructured.let { (h, min) -> h.toInt() to min.toInt() }
        if (hour > 23 || minute > 59) return text
        val time = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute) }.time
        return SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm a", locale).format(time) + text.substring(m.range.last + 1)
    }

    fun showDate(date: Long, locale: Locale): String =
        SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "EEEdMMMM").replace('c', 'E'), locale).format(Date(date))

    fun timeForCommand(hour: Int, minute: Int): String = String.format(Locale.ROOT, "%02d:%02d", hour, minute)
    fun dateForCommand(date: Long): String = SimpleDateFormat("dd-MM", Locale.ROOT).format(Date(date))

    fun tomorrow(): Long = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
}

/** [Times.show] for this phone. */
@Composable
fun shownTime(text: String): String = Times.show(text, DateFormat.is24HourFormat(LocalContext.current), LocalConfiguration.current.locales[0])

/** A time ("HH:MM") that is chosen in Android's own dialog, with AM/PM where the phone uses it. */
@Composable
fun TimeField(label: String, time: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    val context = LocalContext.current
    PickField(label, shownTime(time), modifier) {
        val (hour, minute) = time.split(":").map { it.toInt() }
        TimePickerDialog(context, { _, h, m -> onChange(Times.timeForCommand(h, m)) }, hour, minute, DateFormat.is24HourFormat(context)).show()
    }
}

/** A day within the coming year: the command has no year, the senior's phone takes the next such day. */
@Composable
fun DateField(label: String, date: Long, modifier: Modifier = Modifier, onChange: (Long) -> Unit) {
    val context = LocalContext.current
    PickField(label, Times.showDate(date, LocalConfiguration.current.locales[0]), modifier) {
        val c = Calendar.getInstance().apply { timeInMillis = date }
        DatePickerDialog(context, { _, y, m, d -> onChange(Calendar.getInstance().apply { set(y, m, d) }.timeInMillis) },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.minDate = System.currentTimeMillis()
            datePicker.maxDate = Calendar.getInstance().apply { add(Calendar.YEAR, 1); add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis
        }.show()
    }
}

@Composable
private fun PickField(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = modifier) {
        Column(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp)) {
            FittedText(label, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
