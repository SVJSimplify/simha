package com.simha.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import com.simha.app.wake.Wake
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.ZonedDateTime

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

    ScreenFrame(title, title, onBack, bottom = {
        PillButton(stringResource(R.string.v2_new_reminder), onNew, vector = Icons.Rounded.Add)
    }) {
        Caption(stringResource(R.string.v2_reminders_sub))
        Reveal(shown.isEmpty()) { Body(stringResource(R.string.v2_no_reminders), color = c.text2) }
        shown.forEach { a ->
            HeroCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(runner.showTime(a.time, lang), style = MaterialTheme.typography.titleMedium, modifier = Modifier.widthIn(min = 86.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.what.ifBlank { alarm }, style = MaterialTheme.typography.bodyLarge)
                        Caption(runner.rulePhrase(a.rule, a.date, ctx, lang).trim().trimStart(',').trim())
                    }
                    Switch(
                        checked = a.active,
                        onCheckedChange = { set(a, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = c.onPrimary,
                            checkedTrackColor = c.primary,
                            uncheckedThumbColor = c.text2,
                            uncheckedTrackColor = c.surface2,
                            uncheckedBorderColor = c.border,
                        ),
                    )
                }
            }
        }
    }
}
