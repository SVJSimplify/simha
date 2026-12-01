package com.simha.app.ui

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.simha.app.MainViewModel
import com.simha.app.R
import com.simha.app.TodayItem
import com.simha.app.data.DoseLog
import com.simha.app.ui.meds.doseStatusText
import com.simha.app.ui.meds.showMillis
import com.simha.app.ui.meds.todayDoses
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaShape
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun HealthScreen(
    vm: MainViewModel,
    onMeds: () -> Unit,
    onProfile: () -> Unit,
    onMedicalId: () -> Unit,
    onKnows: () -> Unit,
    onUnwell: () -> Unit,
    onHelp: () -> Unit,
    onTalk: () -> Unit = {},
) {
    val c = LocalSimha.current
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(30_000L)
            value = System.currentTimeMillis()
        }
    }
    val contacts by vm.contacts.collectAsState()
    val meds by vm.medicines.collectAsState()
    val doses by vm.doses.collectAsState()
    val zone = ZoneId.systemDefault()
    val due = remember(meds, doses, now / 60_000L) { todayDoses(meds, doses, now, zone) }
    val dayStart = LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli()
    val medName = { id: String? -> meds.firstOrNull { it.id == id }?.name ?: "" }
    val todayState = vm.today
    val tl = remember(todayState, doses) {
        val items = mutableListOf<Pair<Long, Any>>()
        todayState.items.forEach { items += it.at to it }
        doses.filter { it.scheduledAt >= dayStart }.forEach { items += (if (it.createdAt > 0) it.createdAt else it.scheduledAt) to it }
        items.sortedByDescending { it.first }.take(8)
    }

    val done = due.count { it.status != null }
    var sig by remember { mutableStateOf<com.simha.app.logic.Sig?>(null) }
    androidx.compose.runtime.LaunchedEffect(now / 300_000L, doses) {
        sig = runCatching { vm.sl.guardian.diaryFor(LocalDate.now())?.sig }.getOrNull()
    }
    val waterText = when (sig?.water) {
        "lo" -> stringResource(R.string.h_water_lo)
        "ok" -> stringResource(R.string.h_water_ok)
        else -> null
    }
    val moodText = sig?.mood?.takeIf { it in 1..5 }?.let { stringResource(R.string.h_mood, it) }
    val rows = due.map { d ->
        TodayRow(
            showMillis(d.at),
            d.medicine.name + if (d.medicine.dose.isBlank()) "" else " " + d.medicine.dose,
            d.status?.let { doseStatusText(it) },
            if (d.status == null) ({ vm.logDose(d.medicine.id, d.at, "taken"); Unit }) else null,
        )
    }
    val events = tl.map { (at, any) ->
        showMillis(at) to when (any) {
            is TodayItem -> todayText(any, contacts.firstOrNull { it.phone == any.arg }?.name ?: any.arg)
            is DoseLog -> doseStatusText(any.status) + " " + medName(any.medicineId)
            else -> ""
        }
    }.filter { it.second.isNotBlank() }
    val taken = due.count { it.status == "taken" }
    var prevDone by remember { mutableStateOf(taken) }
    var party by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(taken, due.size) {
        if (due.isNotEmpty() && taken == due.size && prevDone < due.size) party = true
        prevDone = taken
    }
    TabFrame {
        AnimatedEntrance(0) { Text(stringResource(R.string.r4c_tab_health), style = MaterialTheme.typography.headlineLarge) }
        Reveal(party) { Completion(stringResource(R.string.h_all_taken), Moment.Medium) { party = false } }
        AnimatedEntrance(1, Modifier.fillMaxWidth()) {
            TodayCard(done, due.size, waterText, moodText, rows, events, onMeds, onTalk)
        }
        val activeMeds = remember(meds) { meds.filter { it.active } }
        if (activeMeds.isNotEmpty()) {
            SequencedReveal(activeMeds, itemKey = { it.id }) { m ->
                HealthMedicineCard(m) { n -> vm.saveMedicine(m.copy(stock = n, stockAt = System.currentTimeMillis(), refillStage = 0)) }
            }
        }
        AnimatedEntrance(2, Modifier.fillMaxWidth()) {
            val shape = SimhaShape()
            Row(
                Modifier.fillMaxWidth().heightIn(min = 72.dp).pressClick(onUnwell).clip(shape).background(c.surface)
                    .border(1.5.dp, c.accent, shape).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                IconTile(Icons.Rounded.Favorite, c.fill, c.onFill, 44.dp, 14.dp)
                Text(stringResource(R.string.r3_unwell), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.ChevronRight, null, Modifier.size(26.dp), tint = c.text2)
            }
        }
        AnimatedEntrance(3, Modifier.fillMaxWidth()) {
            Group {
                GroupRow(stringResource(R.string.profile_title), null, Icons.Rounded.Person, c.fill, c.onFill, onProfile)
                GroupRow(stringResource(R.string.r3_mid_title), null, Icons.Rounded.Badge, c.goldContainer, c.onGoldContainer, onMedicalId)
                GroupRow(stringResource(R.string.cf_knows_title), null, Icons.Rounded.Psychology, c.okContainer, c.success, onKnows, divider = false)
            }
        }
    }
}

data class TodayRow(val time: String, val text: String, val status: String?, val onTaken: (() -> Unit)?)

@Composable
fun TodayCard(
    done: Int,
    total: Int,
    water: String?,
    mood: String?,
    rows: List<TodayRow>,
    events: List<Pair<String, String>>,
    onMeds: () -> Unit,
    onTalk: () -> Unit,
) {
    val c = LocalSimha.current
    val empty = total == 0 && events.isEmpty() && water == null && mood == null
    HeroCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            val f by androidx.compose.animation.core.animateFloatAsState(if (total == 0) 0f else done.toFloat() / total, label = "todayRing")
            Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                val track = c.surface2
                val fill = c.accent
                androidx.compose.foundation.Canvas(Modifier.size(64.dp)) {
                    val w = 7.dp.toPx()
                    val st = androidx.compose.ui.graphics.drawscope.Stroke(w, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    val inset = w / 2
                    val sz = androidx.compose.ui.geometry.Size(size.width - w, size.height - w)
                    val tl = androidx.compose.ui.geometry.Offset(inset, inset)
                    drawArc(track, 0f, 360f, false, tl, sz, style = st)
                    if (f > 0f) drawArc(fill, -90f, 360f * f, false, tl, sz, style = st)
                }
                if (total > 0) Text("$done/$total", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.SemiBold)
                else Icon(Icons.Rounded.Medication, null, Modifier.size(26.dp), tint = c.text2)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.h_today), style = MaterialTheme.typography.titleMedium)
                Text(
                    if (total == 0) stringResource(R.string.r3_meds_none_today) else stringResource(R.string.v2_taken_of, done, total),
                    style = MaterialTheme.typography.bodySmall, color = c.text2,
                )
            }
        }
        if (water != null || mood != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (water != null) StatusChip(water, Icons.Rounded.CheckCircle, c.fill, c.onFill)
                if (mood != null) StatusChip(mood, Icons.Rounded.Favorite, c.fill, c.onFill)
            }
        }
        rows.forEach { d ->
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(d.time, style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), color = if (d.status == null) c.text else c.text2, modifier = Modifier.widthIn(min = 84.dp))
                Text(d.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Swap(d.status) { st ->
                    if (st == null) {
                        d.onTaken?.let { PillButton(stringResource(R.string.v2_taken), it, Modifier.widthIn(max = 150.dp), Icons.Rounded.Check, Tone.Tonal) }
                    } else {
                        StatusChip(st, Icons.Rounded.CheckCircle, c.okContainer, c.success)
                    }
                }
            }
        }
        if (events.isNotEmpty()) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.border))
            events.forEachIndexed { i, (at, text) ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(at, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = c.text2, modifier = Modifier.widthIn(min = 76.dp).padding(top = 2.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.padding(top = 8.dp).size(10.dp).clip(CircleShape).background(if (i == 0) c.accent else c.border))
                        if (i < events.lastIndex) Box(Modifier.width(2.dp).height(28.dp).background(c.border))
                    }
                    Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
            }
        }
        if (empty) {
            Caption(stringResource(R.string.h_today_empty))
            PillButton(stringResource(R.string.h_tell_day), onTalk, Modifier.fillMaxWidth(), Icons.Rounded.Favorite, Tone.Tonal)
        } else if (total > 0) {
            PillButton(stringResource(R.string.r3_meds_title), onMeds, Modifier.fillMaxWidth(), Icons.AutoMirrored.Rounded.ArrowForward, Tone.Outline)
        } else {
            PillButton(stringResource(R.string.r4c_add_meds), onMeds, Modifier.fillMaxWidth(), Icons.AutoMirrored.Rounded.ArrowForward, Tone.Outline)
        }
    }
}

@Composable
private fun HealthMedicineCard(m: com.simha.app.data.Medicine, onBought: (Int) -> Unit) {
    val st = remember(m) { com.simha.app.care.Refill.stateOf(m) }
    val days = st.daysLeft
    val chip = when {
        st.stock == null -> ""
        st.finished -> stringResource(R.string.rf_finished)
        days == null -> stringResource(R.string.rf_count_left, st.stock)
        days <= 0 -> stringResource(R.string.rf_days_left_0)
        days == 1 -> stringResource(R.string.rf_days_left_1)
        else -> stringResource(R.string.rf_days_left, days)
    }
    val low = st.stock != null && (st.low || (days != null && days < 3))
    var asking by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf<Int?>(null) }
    MedicineCard(m.name, m.dose, chip, low) {
        val s = saved
        if (s != null) {
            Completion(stringResource(R.string.rf_saved, m.name, s)) { saved = null }
        } else if (asking) {
            LabeledField(stringResource(R.string.rf_ask_count, m.name), text, { v -> text = v.filter { it.isDigit() }.take(4) }, keyboard = KeyboardType.Number)
            val n = text.toIntOrNull()
            PillButton(stringResource(R.string.save), {
                if (n != null) {
                    onBought(n)
                    saved = n
                    asking = false
                    text = ""
                }
            }, Modifier.fillMaxWidth().heightIn(min = 56.dp), Icons.Rounded.Check, Tone.Primary, enabled = n != null)
            PillButton(stringResource(R.string.rf_cancel), { asking = false; text = "" }, Modifier.fillMaxWidth().heightIn(min = 56.dp), tone = Tone.Outline)
        } else {
            PillButton(stringResource(R.string.rf_bought_more), { asking = true }, Modifier.fillMaxWidth().heightIn(min = 56.dp), tone = Tone.Tonal)
        }
    }
}
