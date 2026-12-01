package com.simha.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.simha.app.MainViewModel
import com.simha.app.R
import com.simha.app.agenda.AgendaItem
import com.simha.app.agenda.Recur
import com.simha.app.agenda.Rule
import com.simha.app.intent.Runner
import com.simha.app.phone.Journal
import com.simha.app.phone.Undoable
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaPill
import com.simha.app.ui.theme.SimhaShape
import com.simha.app.wake.Wake
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.ZonedDateTime

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(vm: MainViewModel, onNew: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val app = ctx.applicationContext
    val lang = LocalLang.current
    val c = LocalSimha.current
    val items by vm.sl.agenda.all().collectAsState(emptyList())
    val runner = remember { Runner(app, vm.sl) }
    val scope = rememberCoroutineScope()
    val offText = stringResource(R.string.v2_rem_off)
    val onText = stringResource(R.string.v2_rem_on)
    val alarm = stringResource(R.string.v2_alarm)
    val title = stringResource(R.string.v2_reminders)
    val shown = items.filter { it.kind != "followup" && (it.active || it.rule != Rule.ONCE) }

    fun set(a: AgendaItem, on: Boolean) {
        scope.launch {
            val next = if (on) {
                val now = ZonedDateTime.now()
                val d = if (a.rule == Rule.ONCE) {
                    val t = runCatching { LocalTime.parse(a.time) }.getOrNull() ?: return@launch
                    (if (t.isAfter(now.toLocalTime())) now.toLocalDate() else now.toLocalDate().plusDays(1)).toString()
                } else a.date
                val n = Recur.next(a.rule, a.time, d, a.createdAt, now) ?: return@launch
                a.copy(active = true, date = d, nextAt = n.toInstant().toEpochMilli())
            } else a.copy(active = false)
            vm.sl.agenda.put(next)
            Wake.scheduleAll(app)
            Journal.push(Undoable("agenda_toggle") {
                vm.sl.agenda.put(a)
                Wake.scheduleAll(app)
                true
            })
            UndoBar.show(if (on) onText else offText)
        }
    }

    var editing by remember { mutableStateOf<String?>(null) }
    val deleteText = stringResource(R.string.h_delete)
    val deletedText = stringResource(R.string.h_deleted)
    val savedText = stringResource(R.string.h_rem_saved)
    val tasks = remember { com.simha.app.care.Tasks(com.simha.app.care.DaoTaskStore(vm.sl.agenda)) }

    fun remove(a: AgendaItem) {
        editing = null
        scope.launch {
            vm.sl.agenda.delete(a.id)
            Wake.scheduleAll(app)
            Journal.push(Undoable("agenda_delete") {
                vm.sl.agenda.put(a)
                Wake.scheduleAll(app)
                true
            })
            UndoBar.show(deletedText)
        }
    }

    fun save(a: AgendaItem, what: String, time: String, rule: String?) {
        editing = null
        scope.launch {
            val n = tasks.update(a, what.trim().ifBlank { null }, time, rule?.let { it to "" }) ?: return@launch
            Wake.scheduleAll(app)
            Journal.push(Undoable("agenda_edit") {
                vm.sl.agenda.put(a)
                Wake.scheduleAll(app)
                true
            })
            UndoBar.show(savedText + " " + runner.showTime(n.time, lang))
        }
    }

    ScreenFrame(title, title, onBack, bottom = {
        PillButton(stringResource(R.string.v2_new_reminder), onNew, vector = Icons.Rounded.Add)
    }) {
        Caption(stringResource(R.string.v2_reminders_sub))
        Reveal(shown.isEmpty()) { Body(stringResource(R.string.v2_no_reminders), color = c.text2) }
        shown.forEach { a ->
            androidx.compose.runtime.key(a.id) {
            val swipe = androidx.compose.material3.rememberSwipeToDismissBoxState(confirmValueChange = { v ->
                if (v == androidx.compose.material3.SwipeToDismissBoxValue.EndToStart) {
                    remove(a)
                    true
                } else false
            })
            androidx.compose.material3.SwipeToDismissBox(
                swipe,
                backgroundContent = {
                    Row(
                        Modifier.fillMaxSize().clip(SimhaShape()).background(c.surface2).padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Text(deleteText, style = MaterialTheme.typography.bodyLarge, color = c.text)
                        androidx.compose.material3.Icon(Icons.Rounded.Delete, null, Modifier.padding(start = 8.dp).size(26.dp), tint = c.text)
                    }
                },
                enableDismissFromStartToEnd = false,
            ) {
            HeroCard(onClick = { editing = if (editing == a.id) null else a.id }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    val ev = com.simha.app.care.Triggers.parse(a.rule)
                    Text(if (ev != null) stringResource(R.string.h_after) else runner.showTime(a.time, lang), style = MaterialTheme.typography.titleMedium, modifier = Modifier.widthIn(min = 86.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.what.ifBlank { alarm }, style = MaterialTheme.typography.bodyLarge)
                        val evWhat = when {
                            ev == null -> null
                            ev.type == "med" -> ev.key
                            ev.key == "breakfast" -> stringResource(R.string.h_meal_breakfast)
                            ev.key == "lunch" -> stringResource(R.string.h_meal_lunch)
                            ev.key == "dinner" -> stringResource(R.string.h_meal_dinner)
                            else -> stringResource(R.string.h_meal_any)
                        }
                        Caption(
                            if (evWhat != null) stringResource(R.string.h_after_x, evWhat)
                            else if (a.kind == "appointment") a.date + " · " + runner.showTime(a.time, lang)
                            else runner.rulePhrase(a.rule, a.date, ctx, lang).trim().trimStart(',').trim()
                        )
                    }
                    Switch(
                        checked = a.active,
                        onCheckedChange = { on -> if (ev != null) scope.launch { vm.sl.agenda.put(a.copy(active = on)) } else set(a, on) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = c.onPrimary,
                            checkedTrackColor = c.primary,
                            uncheckedThumbColor = c.text2,
                            uncheckedTrackColor = c.surface2,
                            uncheckedBorderColor = c.border,
                        ),
                    )
                }
                Reveal(editing == a.id) { ReminderEditor(a, lang, runner, { n, t, r -> save(a, n, t, r) }, { remove(a) }) }
            }
            }
            }
        }
    }
}

@Composable
private fun ReminderEditor(a: AgendaItem, lang: String, runner: Runner, onSave: (String, String, String?) -> Unit, onDelete: () -> Unit) {
    var what by remember(a.id) { mutableStateOf(a.what) }
    var time by remember(a.id) { mutableStateOf(a.time) }
    var rule by remember(a.id) { mutableStateOf<String?>(null) }
    var picking by remember { mutableStateOf(false) }
    val c = LocalSimha.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val ev = a.rule.startsWith(com.simha.app.care.Triggers.PREFIX)
        if (a.kind != "alarm") LabeledField(stringResource(R.string.h_rem_what), what, { what = it.take(120) })
        if (!ev) PillButton(runner.showTime(time, lang), { picking = true }, Modifier.fillMaxWidth(), Icons.Rounded.Schedule, Tone.Outline)
        if (!ev && a.kind != "appointment") Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(Rule.ONCE to R.string.h_rep_once, Rule.DAILY to R.string.h_rep_daily, Rule.WEEKDAYS to R.string.h_rep_weekdays).forEach { (r, label) ->
                val on = (rule ?: a.rule) == r
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (on) c.onPrimary else c.text,
                    modifier = Modifier.heightIn(min = 48.dp).clip(SimhaPill).background(if (on) c.primary else c.surface2).pressClick({ rule = r }).padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }
        PillButton(stringResource(R.string.save), { onSave(what, if (ev) a.time else time, rule) }, Modifier.fillMaxWidth(), Icons.Rounded.Check, Tone.Primary)
        PillButton(stringResource(R.string.h_delete), onDelete, Modifier.fillMaxWidth(), Icons.Rounded.Delete, Tone.Outline)
    }
    if (picking) com.simha.app.ui.meds.TimeDialog(time, { time = it; picking = false }, { picking = false })
}
