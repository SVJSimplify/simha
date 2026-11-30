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
    TabFrame(bottom = { EmergencyButton(stringResource(R.string.m_get_help), onHelp) }) {
        AnimatedEntrance(0) { Text(stringResource(R.string.r4c_tab_health), style = MaterialTheme.typography.headlineLarge) }
        AnimatedEntrance(1, Modifier.fillMaxWidth()) {
            HeroCard(onClick = if (due.isEmpty()) onMeds else null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconTile(Icons.Rounded.Medication, c.goldContainer, c.onGoldContainer)
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.r3_meds_title), style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (due.isEmpty()) stringResource(R.string.r3_meds_none_today) else stringResource(R.string.v2_taken_of, done, due.size),
                            style = MaterialTheme.typography.bodySmall, color = c.text2,
                        )
                    }
                }
                if (due.isNotEmpty()) {
                    val f by androidx.compose.animation.core.animateFloatAsState(done.toFloat() / due.size, label = "medProg")
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)).background(c.surface2)) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(f).clip(RoundedCornerShape(999.dp)).background(c.accent))
                    }
                    due.forEach { d ->
                        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(showMillis(d.at), style = MaterialTheme.typography.titleMedium, color = if (d.status == null) c.text else c.text2, modifier = Modifier.widthIn(min = 84.dp))
                            Text(d.medicine.name + if (d.medicine.dose.isBlank()) "" else " " + d.medicine.dose, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Swap(d.status) { st ->
                                if (st == null) {
                                    PillButton(stringResource(R.string.v2_taken), { vm.logDose(d.medicine.id, d.at, "taken") }, Modifier.widthIn(max = 150.dp), Icons.Rounded.Check, Tone.Tonal)
                                } else {
                                    StatusChip(doseStatusText(st), Icons.Rounded.CheckCircle, c.okContainer, c.success)
                                }
                            }
                        }
                    }
                    PillButton(stringResource(R.string.r3_meds_title), onMeds, Modifier.fillMaxWidth(), Icons.AutoMirrored.Rounded.ArrowForward, Tone.Outline)
                }
            }
        }
        val activeMeds = remember(meds) { meds.filter { it.active } }
        if (activeMeds.isNotEmpty()) {
            SequencedReveal(activeMeds, itemKey = { it.id }) { m ->
                HealthMedicineCard(m) { n -> vm.saveMedicine(m.copy(stock = n, stockAt = System.currentTimeMillis(), refillStage = 0)) }
            }
        }
        AnimatedEntrance(2, Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 72.dp).pressClick(onUnwell).clip(RoundedCornerShape(24.dp)).background(c.dangerContainer).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                IconTile(Icons.Rounded.Favorite, c.surface, c.emergency, 44.dp, 14.dp)
                Text(stringResource(R.string.r3_unwell), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = c.emergency, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.ChevronRight, null, Modifier.size(26.dp), tint = c.emergency)
            }
        }
        AnimatedEntrance(3, Modifier.fillMaxWidth()) {
            Group {
                GroupRow(stringResource(R.string.profile_title), null, Icons.Rounded.Person, c.fill, c.onFill, onProfile)
                GroupRow(stringResource(R.string.r3_mid_title), null, Icons.Rounded.Badge, c.goldContainer, c.onGoldContainer, onMedicalId)
                GroupRow(stringResource(R.string.cf_knows_title), null, Icons.Rounded.Psychology, c.okContainer, c.success, onKnows, divider = false)
            }
        }
        AnimatedEntrance(4, Modifier.fillMaxWidth()) {
            HeroCard {
                Text(stringResource(R.string.r3_timeline), style = MaterialTheme.typography.titleMedium)
                Reveal(tl.isEmpty()) { Caption(stringResource(R.string.r3_tl_empty)) }
                tl.forEachIndexed { i, (at, any) ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(showMillis(at), style = MaterialTheme.typography.bodySmall, color = c.text2, modifier = Modifier.widthIn(min = 76.dp).padding(top = 2.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.padding(top = 8.dp).size(10.dp).clip(CircleShape).background(if (i == 0) c.accent else c.border))
                            if (i < tl.lastIndex) Box(Modifier.width(2.dp).height(36.dp).background(c.border))
                        }
                        Text(
                            when (any) {
                                is TodayItem -> todayText(any, contacts.firstOrNull { it.phone == any.arg }?.name ?: any.arg)
                                is DoseLog -> doseStatusText(any.status) + " " + medName(any.medicineId)
                                else -> ""
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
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
