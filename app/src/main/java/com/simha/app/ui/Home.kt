package com.simha.app.ui

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.Icons
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.simha.app.MainViewModel
import com.simha.app.Perm
import com.simha.app.Perms
import com.simha.app.R
import com.simha.app.TodayItem
import com.simha.app.WakeReady
import com.simha.app.data.CallResult
import com.simha.app.data.Repo
import com.simha.app.data.Snap
import com.simha.app.logic.TimeUtil
import com.simha.app.ui.home.OrbState
import com.simha.app.ui.home.SimhaOrb
import com.simha.app.ui.meds.nextDose
import com.simha.app.ui.meds.showMillis
import com.simha.app.ui.meds.todayDoses
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaRadius
import com.simha.app.update.UpdateBanner
import com.simha.app.voice.WakeWord
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun RoleScreen(onSelf: () -> Unit, onCaregiver: () -> Unit) {
    val title = stringResource(R.string.role_title)
    ScreenFrame(title, title, null) {
        PrimaryButton(stringResource(R.string.role_self), onSelf)
        SecondaryButton(stringResource(R.string.role_caregiver), onCaregiver)
    }
}

private val Gold = Color(0xFFE39A3D)

@Composable
private fun ListRow(icon: Int?, label: String, meta: String?, onClick: () -> Unit) {
    val l = LocalLayout.current
    val c = LocalSimha.current
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = l.primaryH)
            .pressClick(onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (icon != null) Icon(painterResource(icon), null, Modifier.size(24.dp), tint = c.primary) else Spacer(Modifier.size(24.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (meta != null) {
            Text(
                meta,
                style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                color = c.text2,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1.2f),
            )
        }
    }
}

@Composable
private fun Hairline() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LocalSimha.current.border))
}

@Composable
internal fun todayText(i: TodayItem, who: String): String = when (i.kind) {
    "checkin_ok" -> stringResource(R.string.r3_tl_checkin_ok)
    "checkin_missed" -> stringResource(R.string.r3_tl_checkin_missed)
    "help" -> stringResource(R.string.r3_tl_help)
    "call" -> stringResource(R.string.r3_tl_call, who)
    else -> i.arg
}

@Composable
fun HomeScreen(
    vm: MainViewModel,
    s: Snap,
    onTalk: () -> Unit,
    onFamily: () -> Unit,
    onDoctor: () -> Unit,
    onHelp: () -> Unit,
    onMeds: () -> Unit,
    onFixWake: () -> Unit,
    onReminders: () -> Unit = {},
    onProfile: () -> Unit = {},
) {
    val ctx = LocalContext.current
    val c = LocalSimha.current
    val lang = LocalLang.current
    val scope = rememberCoroutineScope()
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(30_000L)
            value = System.currentTimeMillis()
        }
    }
    val contacts by vm.contacts.collectAsState()
    val prof by vm.profile.collectAsState()
    val meds by vm.medicines.collectAsState()
    val doses by vm.doses.collectAsState()
    val ui by vm.ui.collectAsState()
    val tick by vm.resume.collectAsState()
    val level by vm.sl.voice.level.collectAsState()
    var failed by remember { mutableStateOf(false) }
    val zone = ZoneId.systemDefault()

    LaunchedEffect(tick) { vm.refreshToday() }

    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, ui.hey) {
        if (!ui.hey) {
            onDispose { }
        } else {
            val start = { if (Perms.granted(ctx, Perm.Mic)) WakeWord.startWakeWord(ctx) { onTalk() } }
            if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
            val obs = LifecycleEventObserver { _, e ->
                if (e == Lifecycle.Event.ON_RESUME) start()
                if (e == Lifecycle.Event.ON_PAUSE) WakeWord.stopWakeWord()
            }
            owner.lifecycle.addObserver(obs)
            onDispose {
                owner.lifecycle.removeObserver(obs)
                WakeWord.stopWakeWord()
            }
        }
    }

    val word = stringResource(
        when (LocalTime.now().hour) {
            in 5..11 -> R.string.r3_g_morning
            in 12..16 -> R.string.r3_g_afternoon
            in 17..20 -> R.string.r3_g_evening
            else -> R.string.r3_g_night
        }
    )
    val greet = if (s.name.isBlank()) word else word + ", " + s.name
    val date = remember(lang, now / 3_600_000L) {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag(lang)))
    }

    val hasMeds = meds.any { it.active }
    val due = remember(meds, doses, now / 60_000L) { todayDoses(meds, doses, now, zone) }
    val nd = nextDose(due, now)

    val callFamily: () -> Unit = {
        val f = contacts.firstOrNull { it.role == "family" } ?: contacts.firstOrNull { it.role in Repo.FAMILY_ROLES }
        if (f == null) onFamily() else scope.launch {
            failed = vm.sl.repo.placeCall(f.phone, f.approved, "user_button") == CallResult.Failed
        }
    }
    val callDoctor: () -> Unit = {
        val d = contacts.firstOrNull { it.role == "doctor" }
        val phone = d?.phone ?: prof.doctorPhone.takeIf { it.isNotBlank() }
        if (phone == null) onDoctor() else scope.launch {
            failed = vm.sl.repo.placeCall(phone, d?.approved == true, "user_button") == CallResult.Failed
        }
    }
    val ago = agoText(TimeUtil.ago(now, s.lastCheckinOk.takeIf { it > 0 }))
    val signature = if (s.lastCheckinOk > 0) stringResource(R.string.h_with_you_ago, ago) else stringResource(R.string.h_with_you)
    val wakeMissing = remember(tick) { WakeReady.missing(ctx) }
    val still = animMs() == 0
    val dot by rememberInfiniteTransition(label = "dot").animateFloat(
        1f,
        0.45f,
        infiniteRepeatable(tween(30_000, easing = EmphasizedEasing), RepeatMode.Reverse),
        label = "dotA",
    )

    val callingFmt = stringResource(R.string.v2_calling)
    val docLabel = stringResource(R.string.m_call_doctor)
    val later: (String, suspend () -> Unit) -> Unit = { who, act ->
        val job = scope.launch {
            delay(3000L)
            act()
        }
        com.simha.app.phone.Journal.push(com.simha.app.phone.Undoable("call") { job.cancel(); true })
        UndoBar.show(String.format(callingFmt, who))
    }
    val family = contacts.firstOrNull { it.role == "family" } ?: contacts.firstOrNull { it.role in Repo.FAMILY_ROLES }
    val doc = contacts.firstOrNull { it.role == "doctor" }
    val docPhone = doc?.phone ?: prof.doctorPhone.takeIf { it.isNotBlank() }
    val state = if (level > 0.05f) OrbState.Speaking else OrbState.Idle

    TabFrame(
        top = { UpdateBanner() },
        bottom = { EmergencyButton(stringResource(R.string.m_get_help), onHelp) },
    ) {
        AnimatedEntrance(0, Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(date, style = MaterialTheme.typography.bodySmall, color = c.text2)
                    BlurInText(greet, MaterialTheme.typography.headlineLarge)
                }
                if (s.name.isNotBlank()) {
                    Box(Modifier.size(52.dp).pressClick(onProfile).clip(CircleShape).background(c.fill), contentAlignment = Alignment.Center) {
                        Text(s.name.trim().take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = c.onFill)
                    }
                }
            }
        }
        AnimatedEntrance(1, Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SimhaOrb(state, onTalk, Modifier.size(220.dp), level)
                Text(stringResource(R.string.r4c_tap_talk), style = MaterialTheme.typography.bodyLarge, color = c.text2)
                StatusChip(
                    if (s.lastCheckinOk > 0) signature else stringResource(R.string.v2_all_good),
                    Icons.Rounded.CheckCircle, c.okContainer, c.success,
                )
            }
        }
        var i = 2
        Reveal(!s.running) {
            AnimatedEntrance(i++) {
                HeroCard {
                    Text(stringResource(R.string.stopped_banner), style = MaterialTheme.typography.bodyLarge)
                    PillButton(stringResource(R.string.set_start), { vm.startSimha() }, Modifier.fillMaxWidth(), Icons.Rounded.PlayArrow)
                }
            }
        }
        Reveal(wakeMissing) {
            AnimatedEntrance(i++) {
                HeroCard(onClick = onFixWake) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        IconTile(Icons.Rounded.NotificationsActive, c.dangerContainer, c.emergency)
                        Text(stringResource(R.string.wr_home), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        AnimatedEntrance(i++, Modifier.fillMaxWidth()) {
            HeroCard(onClick = onMeds) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconTile(Icons.Rounded.Medication, c.goldContainer, c.onGoldContainer)
                    Column(Modifier.weight(1f)) {
                        if (!hasMeds) {
                            Text(stringResource(R.string.r4c_add_meds), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        } else if (nd == null) {
                            Text(stringResource(R.string.r3_next_med), style = MaterialTheme.typography.bodySmall, color = c.text2)
                            Text(stringResource(R.string.r3_no_med), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        } else {
                            Text(stringResource(R.string.r3_next_med) + " · " + showMillis(nd.at), style = MaterialTheme.typography.bodySmall, color = c.text2)
                            Text((nd.medicine.name + " " + nd.medicine.dose).trim(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        }
                    }
                    if (nd != null) {
                        SmallPill(stringResource(R.string.v2_taken), Icons.Rounded.Check) { vm.logDose(nd.medicine.id, nd.at, "taken") }
                    }
                }
            }
        }
        AnimatedEntrance(i++, Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile(
                        if (family != null) stringResource(R.string.call_btn, family.name) else stringResource(R.string.m_call_family),
                        Icons.Rounded.Call, Modifier.weight(1f),
                    ) {
                        if (family == null) onFamily() else later(family.name) {
                            failed = vm.sl.repo.placeCall(family.phone, family.approved, "user_button") == CallResult.Failed
                        }
                    }
                    QuickTile(stringResource(R.string.v2_reminders), Icons.Rounded.Alarm, Modifier.weight(1f), onReminders)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile(docLabel, Icons.Rounded.LocalHospital, Modifier.weight(1f)) {
                        if (docPhone == null) onDoctor() else later(doc?.name ?: docLabel) {
                            failed = vm.sl.repo.placeCall(docPhone, doc?.approved == true, "user_button") == CallResult.Failed
                        }
                    }
                    QuickTile(stringResource(R.string.v2_meds), Icons.Rounded.MedicalServices, Modifier.weight(1f), onMeds)
                }
            }
        }
        if (failed) Text(stringResource(R.string.call_failed), style = MaterialTheme.typography.bodyLarge, color = c.emergency)
    }
}

@Composable
private fun QuickTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalSimha.current
    Column(
        modifier
            .heightIn(min = 112.dp)
            .pressClick(onClick)
            .clip(RoundedCornerShape(24.dp))
            .background(c.fill)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, null, Modifier.size(30.dp), tint = c.onFill)
        Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = c.onFill, maxLines = 2)
    }
}

@Composable
private fun SmallPill(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val c = LocalSimha.current
    var done by remember { mutableStateOf(false) }
    Row(
        Modifier
            .heightIn(min = 52.dp)
            .pressClick({
                if (!done) {
                    done = true
                    onClick()
                }
            })
            .clip(RoundedCornerShape(999.dp))
            .background(if (done) c.okContainer else c.fill)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (done) TickMark(true, c.success, size = 22.dp) else Icon(icon, null, Modifier.size(22.dp), tint = c.onFill)
        Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = if (done) c.success else c.onFill)
    }
}
