package com.simha.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.simha.app.R
import com.simha.app.care.NoteEntity
import com.simha.app.data.Medicine
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaPill
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

fun showHm(hhmm: String, lang: String): String =
    runCatching { LocalTime.parse(hhmm.trim()).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.forLanguageTag(lang))) }.getOrDefault(hhmm)

@Composable
fun dayLabel(date: String, lang: String): String {
    val d = runCatching { LocalDate.parse(date) }.getOrNull() ?: return date
    val today = LocalDate.now()
    return when (d) {
        today -> stringResource(R.string.h_today)
        today.plusDays(1) -> stringResource(R.string.h_tomorrow)
        else -> d.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.forLanguageTag(lang)))
    }
}

@Composable
private fun Chip(label: String, on: Boolean, onClick: () -> Unit) {
    val c = LocalSimha.current
    Text(
        label,
        style = MaterialTheme.typography.bodySmall,
        color = if (on) c.onPrimary else c.text,
        modifier = Modifier.heightIn(min = 48.dp).clip(SimhaPill).background(if (on) c.primary else c.surface2).pressClick(onClick).padding(horizontal = 14.dp, vertical = 12.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentForm(lang: String, onSave: (String, LocalDate, String, Int, Boolean) -> Unit, onCancel: () -> Unit) {
    val c = LocalSimha.current
    var what by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().plusDays(1)) }
    var time by remember { mutableStateOf("10:00") }
    var lead by remember { mutableStateOf(60) }
    var cal by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    HeroCard {
        Text(stringResource(R.string.h_new_appt), style = MaterialTheme.typography.titleMedium)
        LabeledField(stringResource(R.string.h_appt_what), what, { what = it.take(120) })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(stringResource(R.string.h_today), date == LocalDate.now()) { date = LocalDate.now() }
            Chip(stringResource(R.string.h_tomorrow), date == LocalDate.now().plusDays(1)) { date = LocalDate.now().plusDays(1) }
        }
        PillButton(dayLabel(date.toString(), lang), { pickDate = true }, Modifier.fillMaxWidth(), Icons.Rounded.CalendarMonth, Tone.Outline)
        PillButton(showHm(time, lang), { pickTime = true }, Modifier.fillMaxWidth(), Icons.Rounded.Schedule, Tone.Outline)
        Text(stringResource(R.string.h_remind_before), style = MaterialTheme.typography.bodySmall, color = c.text2)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(stringResource(R.string.h_lead_30), lead == 30) { lead = 30 }
            Chip(stringResource(R.string.h_lead_60), lead == 60) { lead = 60 }
            Chip(stringResource(R.string.h_lead_day), lead == 1440) { lead = 1440 }
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.h_add_calendar), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(
                checked = cal,
                onCheckedChange = { cal = it },
                colors = SwitchDefaults.colors(checkedThumbColor = c.onPrimary, checkedTrackColor = c.primary, uncheckedThumbColor = c.text2, uncheckedTrackColor = c.surface2, uncheckedBorderColor = c.border),
            )
        }
        val future = runCatching { date.atTime(LocalTime.parse(time)).isAfter(java.time.LocalDateTime.now()) }.getOrDefault(false)
        if (!future) Text(stringResource(R.string.h_time_passed), style = MaterialTheme.typography.bodySmall, color = c.text2)
        PillButton(stringResource(R.string.save), { onSave(what.trim(), date, time, lead, cal) }, Modifier.fillMaxWidth(), Icons.Rounded.Check, Tone.Primary, enabled = what.isNotBlank() && future)
        PillButton(stringResource(R.string.rf_cancel), onCancel, Modifier.fillMaxWidth(), Icons.Rounded.Close, Tone.Outline)
    }
    if (pickTime) com.simha.app.ui.meds.TimeDialog(time, { time = it; pickTime = false }, { pickTime = false })
    if (pickDate) {
        val st = rememberDatePickerState(initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    st.selectedDateMillis?.let { ms -> date = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate() }
                    pickDate = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(stringResource(R.string.rf_cancel)) } },
        ) { DatePicker(state = st) }
    }
}

@Composable
fun MedicineRows(meds: List<Medicine>, lang: String, onOpen: () -> Unit, onToggle: (Medicine, Boolean) -> Unit) {
    val c = LocalSimha.current
    if (meds.isEmpty()) return
    SectionTitle(stringResource(R.string.h_medicines))
    Group {
        meds.forEachIndexed { i, m ->
            Column {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 68.dp).pressClick(onOpen).padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    IconTile(Icons.Rounded.Medication, c.goldContainer, c.onGoldContainer, 44.dp, 14.dp)
                    Column(Modifier.weight(1f)) {
                        Text((m.name + " " + m.dose).trim(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Caption(m.times.joinToString(", ") { showHm(it, lang) })
                    }
                    Switch(
                        checked = m.active,
                        onCheckedChange = { onToggle(m, it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = c.onPrimary, checkedTrackColor = c.primary, uncheckedThumbColor = c.text2, uncheckedTrackColor = c.surface2, uncheckedBorderColor = c.border),
                    )
                }
                if (i < meds.lastIndex) Box(Modifier.fillMaxWidth().padding(start = 74.dp).height(1.dp).background(c.border))
            }
        }
    }
}

@Composable
fun NotesSection(notes: List<NoteEntity>, onAdd: (String) -> Unit, onEdit: (NoteEntity, String) -> Unit, onDelete: (NoteEntity) -> Unit) {
    val c = LocalSimha.current
    var draft by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<String?>(null) }
    var edit by remember { mutableStateOf("") }
    SectionTitle(stringResource(R.string.h_notes))
    LabeledField(stringResource(R.string.h_note_hint), draft, { draft = it.take(300) })
    PillButton(stringResource(R.string.h_add_note), {
        if (draft.isNotBlank()) {
            onAdd(draft.trim())
            draft = ""
        }
    }, Modifier.fillMaxWidth(), Icons.Rounded.Check, Tone.Tonal, enabled = draft.isNotBlank())
    if (notes.isEmpty()) {
        Caption(stringResource(R.string.h_notes_empty))
        return
    }
    Group {
        notes.forEachIndexed { i, n ->
            Column {
                if (editing == n.id) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LabeledField(stringResource(R.string.h_notes), edit, { edit = it.take(300) })
                        PillButton(stringResource(R.string.save), {
                            if (edit.isNotBlank()) onEdit(n, edit.trim())
                            editing = null
                        }, Modifier.fillMaxWidth(), Icons.Rounded.Check, Tone.Primary, enabled = edit.isNotBlank())
                    }
                } else {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 64.dp).pressClick({ editing = n.id; edit = n.text }).padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(n.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Box(Modifier.size(56.dp).pressClick({ onDelete(n) }), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, stringResource(R.string.h_delete), Modifier.size(22.dp), tint = c.text2)
                        }
                    }
                }
                if (i < notes.lastIndex) Box(Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(c.border))
            }
        }
    }
}
