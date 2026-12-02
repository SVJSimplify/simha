package com.simha.app.ui

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import android.Manifest
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.simha.app.BuildConfig
import com.simha.app.MainViewModel
import com.simha.app.Perm
import com.simha.app.Perms
import com.simha.app.R
import com.simha.app.WakeReady
import com.simha.app.WakeReq
import com.simha.app.data.CaregiverRow
import com.simha.app.data.Repo
import com.simha.app.data.Snap
import com.simha.app.data.setVibrate
import kotlinx.coroutines.flow.map
import com.simha.app.data.simhaStore
import androidx.datastore.preferences.core.edit
import com.simha.app.ui.home.Oem
import com.simha.app.ui.meds.TimeDialog
import com.simha.app.ui.meds.showTime
import com.simha.app.ui.talk.AiSettingsSection
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaShape
import com.simha.app.update.UpdateBanner
import com.simha.app.update.UpdateState
import com.simha.app.wake.Wake
import com.simha.app.wake.WakeReason
import kotlinx.coroutines.launch

private val INACTIVITY_HOURS = listOf(1, 2, 3, 4, 6, 8)
private val WAIT_MINUTES = listOf(5, 10, 15)

private fun permRes(p: Perm): Pair<Int, Int> = when (p) {
    Perm.Notifications -> R.string.perm_notif to R.string.perm_notif_short
    Perm.Mic -> R.string.perm_mic to R.string.perm_mic_short
    Perm.Camera -> R.string.perm_cam to R.string.perm_cam_short
    Perm.Location -> R.string.perm_loc to R.string.perm_loc_short
    Perm.Usage -> R.string.perm_usage to R.string.perm_usage_short
    Perm.FullScreen -> R.string.perm_full to R.string.perm_full_short
    Perm.Battery -> R.string.perm_batt to R.string.perm_batt_short
    Perm.CallPhone -> R.string.perm_call to R.string.perm_call_short
    Perm.Overlay -> R.string.perm_overlay to R.string.perm_overlay_short
}

@Composable
private fun hoursText(h: Int): String = LocalContext.current.resources.getQuantityString(R.plurals.m_hours, h, h)

@Composable
private fun minutesText(m: Int): String = LocalContext.current.resources.getQuantityString(R.plurals.m_minutes, m, m)

@Composable
fun SettingsScreen(onPage: (String) -> Unit) {
    val c = LocalSimha.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val missing = remember { com.simha.app.WakeReady.missing(ctx) }
    data class Item(val page: String, val label: Int, val hint: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector, val bg: androidx.compose.ui.graphics.Color, val fg: androidx.compose.ui.graphics.Color)
    val groups = listOf(
        listOf(
            Item("me", R.string.r4c_s_me, R.string.v2_h_me, androidx.compose.material.icons.Icons.Rounded.Person, c.fill, c.onFill),
            Item("people", R.string.r4c_s_people, R.string.v2_h_people, androidx.compose.material.icons.Icons.Rounded.Group, c.okContainer, c.success),
            Item("checkins", R.string.r4c_s_checkins, R.string.v2_h_checkins, androidx.compose.material.icons.Icons.Rounded.Schedule, c.goldContainer, c.onGoldContainer),
        ),
        listOf(
            Item("voice", R.string.h_voice, 0, androidx.compose.material.icons.Icons.Rounded.GraphicEq, c.goldContainer, c.onGoldContainer),
            Item("ai", R.string.m_set_ai, R.string.v2_h_ai, androidx.compose.material.icons.Icons.Rounded.RecordVoiceOver, c.fill, c.onFill),
            Item("permissions", R.string.hub_title, R.string.v2_h_perm, androidx.compose.material.icons.Icons.Rounded.Shield, c.dangerContainer, c.emergency),
            Item("privacy", R.string.r4c_s_privacy, R.string.v2_h_privacy, androidx.compose.material.icons.Icons.Rounded.Lock, c.surface2, c.text),
            Item("about", R.string.r4c_s_about, R.string.v2_h_about, androidx.compose.material.icons.Icons.Rounded.Info, c.surface2, c.text),
        ),
    )
    val lang = LocalLang.current
    val voiceHint = com.simha.app.voice.Sarvam.chosen(lang).name + " · " + java.util.Locale.forLanguageTag(lang).getDisplayLanguage(java.util.Locale.forLanguageTag(lang))
    TabFrame {
        AnimatedEntrance(0) { Text(stringResource(R.string.set_title), style = MaterialTheme.typography.headlineLarge) }
        Reveal(missing) {
            AnimatedEntrance(1, Modifier.fillMaxWidth()) {
                PermissionCard { onPage("permissions") }
            }
        }
        groups.forEachIndexed { gi, g ->
            AnimatedEntrance(gi + 2, Modifier.fillMaxWidth()) {
                Group {
                    g.forEachIndexed { i, it ->
                        val hint = if (it.page == "voice") voiceHint else stringResource(it.hint)
                        GroupRow(stringResource(it.label), hint, it.icon, it.bg, it.fg, { onPage(it.page) }, divider = i < g.lastIndex)
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionCard(onFix: () -> Unit) {
    val c = LocalSimha.current
    val shape = SimhaShape()
    Column(
        Modifier.fillMaxWidth().clip(shape).background(c.goldContainer).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Rounded.VerifiedUser, null, Modifier.size(28.dp), tint = c.onGoldContainer)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.v2_ready_title), style = MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, color = c.onGoldContainer)
                Text(stringResource(R.string.v2_ready_sub), style = MaterialTheme.typography.bodySmall, color = c.onGoldContainer)
            }
        }
        PillButton(stringResource(R.string.hub_all), onFix, Modifier.fillMaxWidth(), androidx.compose.material.icons.Icons.Rounded.Fingerprint, Tone.Gold)
    }
}

@Composable
fun VoicePage() {
    val ctx = LocalContext.current
    val c = LocalSimha.current
    val lang = LocalLang.current
    val sl = (ctx.applicationContext as com.simha.app.SimhaApp).sl
    val scope = rememberCoroutineScope()
    val tag = when (lang) { "hi" -> "hi-IN"; "te" -> "te-IN"; "kn" -> "kn-IN"; "ta" -> "ta-IN"; else -> "en-IN" }
    val client = remember { com.simha.app.voice.SarvamClient() }
    var picked by remember { mutableStateOf(com.simha.app.voice.Sarvam.chosen(tag).id) }
    var playing by remember { mutableStateOf<String?>(null) }
    var msg by remember { mutableStateOf<String?>(null) }
    val sample = stringResource(R.string.h_voice_sample)
    val noKey = stringResource(R.string.aiset_sarvam_missing)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Caption(stringResource(R.string.h_voice_hint))
        Group {
            val all = com.simha.app.voice.Sarvam.choices(tag)
            all.forEachIndexed { i, v ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 68.dp).pressClick({
                        picked = v.id
                        com.simha.app.voice.VoicePrefs.set(ctx, tag, v.id)
                    }).padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TickMark(picked == v.id, c.success, size = 26.dp)
                    Text(v.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    PillButton(
                        stringResource(if (playing == v.id) R.string.aiset_testing else R.string.h_voice_play),
                        {
                            val key = sl.llmStore.sarvam().apiKey.trim()
                            if (key.isBlank()) msg = noKey else scope.launch {
                                playing = v.id
                                msg = null
                                val r = runCatching { client.ttsWith(key, sample, tag, v.voice) }.getOrElse { Result.failure(it) }
                                r.onSuccess { sl.voice.playAudio(it, ".wav") }.onFailure { msg = it.message }
                                playing = null
                            }
                        },
                        Modifier.widthIn(max = 160.dp), androidx.compose.material.icons.Icons.Rounded.PlayArrow, Tone.Tonal, enabled = playing == null,
                    )
                }
                if (i < all.lastIndex) Box(Modifier.fillMaxWidth().padding(start = 54.dp).height(1.dp).background(c.border))
            }
        }
        msg?.let { Body(it) }
        var status by remember { mutableStateOf<String?>(null) }
        var checking by remember { mutableStateOf(false) }
        val okFmt = stringResource(R.string.h_voice_status_ok)
        val fbFmt = stringResource(R.string.h_voice_status_fb)
        PillButton(
            stringResource(if (checking) R.string.aiset_testing else R.string.h_voice_check),
            {
                val key = sl.llmStore.sarvam().apiKey.trim()
                if (key.isBlank()) status = noKey else scope.launch {
                    checking = true
                    val r = client.tts(key, sample, tag)
                    val all = com.simha.app.voice.Sarvam.choices(tag)
                    val used = all.firstOrNull { it.voice == client.lastVoice }?.name ?: client.lastVoice?.speaker.orEmpty()
                    val want = com.simha.app.voice.Sarvam.chosen(tag).name
                    status = r.fold(
                        { bytes ->
                            sl.voice.playAudio(bytes, ".wav")
                            if (client.lastFellBack) String.format(fbFmt, want, used) else String.format(okFmt, used)
                        },
                        { it.message },
                    )
                    checking = false
                }
            },
            Modifier.fillMaxWidth(), androidx.compose.material.icons.Icons.Rounded.GraphicEq, Tone.Outline, enabled = !checking,
        )
        status?.let { Body(it) }
    }
}

@Composable
fun SettingsPage(
    vm: MainViewModel,
    s: Snap,
    page: String,
    onBack: () -> Unit,
    onAudit: () -> Unit,
    onContacts: (String) -> Unit,
) {
    val title = stringResource(
        when (page) {
            "me" -> R.string.r4c_s_me
            "people" -> R.string.r4c_s_people
            "checkins" -> R.string.r4c_s_checkins
            "ai" -> R.string.m_set_ai
            "voice" -> R.string.h_voice
            "privacy" -> R.string.r4c_s_privacy
            "permissions" -> R.string.hub_title
            else -> R.string.r4c_s_about
        }
    )
    ScreenFrame(title, title, onBack) {
        when (page) {
            "me" -> MePage(vm, s)
            "people" -> PeoplePage(vm, onContacts)
            "checkins" -> CheckinsPage(vm, s)
            "ai" -> AiSettingsSection()
            "voice" -> VoicePage()
            "privacy" -> PrivacyPage(vm, s, onAudit)
            "permissions" -> PermissionsHub()
            else -> AboutPage(vm, s)
        }
    }
}

@Composable
private fun MePage(vm: MainViewModel, s: Snap) {
    var name by remember(s.name) { mutableStateOf(s.name) }
    var saved by remember { mutableStateOf(false) }
    LabeledField(stringResource(R.string.o_name_label_self), name, { name = it; saved = false })
    PrimaryButton(stringResource(R.string.save), { vm.saveName(name.trim()); saved = true }, enabled = name.isNotBlank())
    Reveal(saved) { Body(stringResource(R.string.saved), color = LocalSimha.current.success) }
    val vctx = LocalContext.current
    val vscope = rememberCoroutineScope()
    SwitchRow(
        stringResource(R.string.d6_vibration),
        s.vibrate,
        { on -> vscope.launch { vctx.applicationContext.setVibrate(on) } },
        stringResource(R.string.d6_vibration_hint),
    )
    SectionTitle(stringResource(R.string.set_language))
    listOf("en" to R.string.lang_en, "hi" to R.string.lang_hi, "te" to R.string.lang_te, "kn" to R.string.lang_kn, "ta" to R.string.lang_ta)
        .forEach { (code, res) ->
            OptionRow(stringResource(res), s.lang == code, { if (s.lang != code) vm.setLanguage(code) })
        }
}

@Composable
private fun PeoplePage(vm: MainViewModel, onContacts: (String) -> Unit) {
    ShareWithFamilyCard(vm)
    val sl = vm.sl
    val scope = rememberCoroutineScope()
    val contacts by vm.contacts.collectAsState()
    var cgs by remember { mutableStateOf<List<CaregiverRow>>(emptyList()) }
    var cgErr by remember { mutableStateOf<String?>(null) }
    val reload: () -> Unit = {
        scope.launch {
            sl.repo.caregivers().fold({ cgs = it.filter { c -> c.status != "removed" }; cgErr = null }, { cgErr = it.message ?: it.javaClass.simpleName })
        }
    }
    LaunchedEffect(Unit) { if (Repo.CAREGIVER_ENABLED) reload() }
    val noFamily = contacts.none { it.role in Repo.FAMILY_ROLES }
    val pc = LocalSimha.current
    Reveal(noFamily) {
        Row(
            Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp)).background(pc.dangerContainer).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Rounded.PersonAdd, null, Modifier.size(28.dp), tint = pc.emergency)
            Text(stringResource(R.string.m_contacts_missing), style = MaterialTheme.typography.bodyLarge, color = pc.text, modifier = Modifier.weight(1f))
        }
    }
    if (contacts.isNotEmpty()) {
        Group {
            contacts.forEachIndexed { i, k ->
                val doctor = k.role == "doctor"
                Column {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 72.dp).pressClick({ onContacts(if (doctor) "doctor" else "family") }).padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape).background(if (doctor) pc.dangerContainer else pc.fill),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(k.name.trim().take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = if (doctor) pc.emergency else pc.onFill)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(k.name, style = MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
                            Text(roleLabel(k.role), style = MaterialTheme.typography.bodySmall, color = pc.text2)
                        }
                        Reveal(k.approved) { StatusChip(stringResource(R.string.v2_calls_ok), androidx.compose.material.icons.Icons.Rounded.Call, pc.okContainer, pc.success) }
                    }
                    if (i < contacts.lastIndex) Box(Modifier.fillMaxWidth().padding(start = 78.dp).height(1.dp).background(pc.border))
                }
            }
        }
    }
    Group {
        GroupRow(stringResource(R.string.fam_title), null, androidx.compose.material.icons.Icons.Rounded.Group, pc.okContainer, pc.success, { onContacts("family") })
        GroupRow(stringResource(R.string.doc_title), null, androidx.compose.material.icons.Icons.Rounded.LocalHospital, pc.dangerContainer, pc.emergency, { onContacts("doctor") }, divider = false)
    }
    if (!Repo.CAREGIVER_ENABLED) return
    SectionTitle(stringResource(R.string.set_caregivers))
    cgErr?.let { Body(stringResource(R.string.sync_error, it), color = LocalSimha.current.emergency) }
    Reveal(cgs.isEmpty()) { Body(stringResource(R.string.cg_none)) }
    cgs.forEach { c ->
        Card {
            Body(stringResource(R.string.cg_code, c.inviteCode))
            Caption(
                stringResource(
                    R.string.cg_status,
                    stringResource(if (c.status == "active") R.string.cg_active else R.string.cg_pending),
                )
            )
            SwitchRow(stringResource(R.string.cg_view_rec), c.canViewRecordings, { on ->
                scope.launch {
                    sl.repo.setCaregiverRecordings(c.id, on).onFailure { cgErr = it.message ?: it.javaClass.simpleName }
                    reload()
                }
            })
            SecondaryButton(stringResource(R.string.cg_remove), {
                scope.launch {
                    sl.repo.removeCaregiver(c.id).onFailure { cgErr = it.message ?: it.javaClass.simpleName }
                    reload()
                }
            })
        }
    }
    PrimaryButton(stringResource(R.string.cg_invite), {
        scope.launch {
            sl.repo.createInvite().fold({ reload() }, { cgErr = it.message ?: it.javaClass.simpleName })
        }
    })
}

@Composable
private fun CheckinsPage(vm: MainViewModel, s: Snap) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val tick by vm.resume.collectAsState()
    val gs by vm.ui.collectAsState()
    var pickMorning by remember { mutableStateOf(false) }
    var pickEvening by remember { mutableStateOf(false) }
    var homeMsg by remember { mutableStateOf<Int?>(null) }
    var testMsg by remember { mutableStateOf(false) }
    val inactivityLabels = INACTIVITY_HOURS.map { hoursText(it) }
    val waitLabels = WAIT_MINUTES.map { minutesText(it) }
    val inactivityText = if (s.inactivity % 60 == 0) hoursText(s.inactivity / 60) else minutesText(s.inactivity)

    SectionTitle(stringResource(R.string.set_rules))
    Body(stringResource(R.string.m_ask_if))
    ChipGroup(
        inactivityLabels,
        INACTIVITY_HOURS.indexOfFirst { it * 60 == s.inactivity },
        { vm.saveRules(INACTIVITY_HOURS[it] * 60, s.wait) },
    )
    Body(stringResource(R.string.m_wait_before))
    ChipGroup(
        waitLabels,
        WAIT_MINUTES.indexOf(s.wait),
        { vm.saveRules(s.inactivity, WAIT_MINUTES[it]) },
    )
    Caption(stringResource(R.string.m_timing_note, inactivityText, minutesText(s.wait)))

    SectionTitle(stringResource(R.string.wr_title))
    Card {
        WakeReq.entries.filter { WakeReady.applies(it) }.forEach { r ->
            val ok = remember(tick, r) { WakeReady.ok(ctx, r) }
            Body((if (ok == true) "✓ " else if (ok == false) "✗ " else "• ") + stringResource(r.label))
            Reveal(ok != true) { SecondaryButton(stringResource(R.string.wr_fix), { WakeReady.fix(ctx, r) }) }
        }
        SecondaryButton(stringResource(R.string.wr_test), {
            Handler(Looper.getMainLooper()).postDelayed({ Wake.wakeNow(ctx, WakeReason.Checkin) }, 10_000L)
            testMsg = true
        })
        Reveal(testMsg) { Caption(stringResource(R.string.wr_test_note)) }
    }
    SwitchRow(stringResource(R.string.r3_hey), gs.hey, { vm.setHey(it) }, stringResource(R.string.r3_hey_hint))

    SectionTitle(stringResource(R.string.r3_set_guardian))
    SwitchRow(stringResource(R.string.r3_nightwatch), gs.nightWatch, { vm.setNightWatch(it) }, stringResource(R.string.r3_nightwatch_hint))
    SwitchRow(stringResource(R.string.r3_fall), gs.fall, { vm.setFall(it) }, stringResource(R.string.r3_fall_hint))
    SwitchRow(stringResource(R.string.r3_safe), gs.safe, { vm.setSafe(it) }, stringResource(R.string.r3_safe_hint))
    SecondaryButton(stringResource(R.string.r3_safe_set), {
        scope.launch { homeMsg = if (vm.setHomeHere()) R.string.r3_safe_done else R.string.r3_safe_fail }
    })
    homeMsg?.let { Caption(stringResource(it)) }

    SectionTitle(stringResource(R.string.r3_greet_times))
    SecondaryButton(stringResource(R.string.r3_morning) + "  " + showTime(gs.morning), { pickMorning = true })
    SecondaryButton(stringResource(R.string.r3_evening) + "  " + showTime(gs.evening), { pickEvening = true })
    val exactOk = remember(tick) { Oem.exactAllowed(ctx) }
    SwitchRow(
        stringResource(R.string.r3_exact), exactOk, { Oem.openExact(ctx) },
        stringResource(if (exactOk) R.string.r3_exact_on else R.string.r3_exact_off),
    )
    SecondaryButton(stringResource(R.string.r3_oem), { Oem.open(ctx) })
    Caption(stringResource(R.string.r3_oem_hint))
    if (pickMorning) TimeDialog(gs.morning, { vm.setMorning(it); pickMorning = false }, { pickMorning = false })
    if (pickEvening) TimeDialog(gs.evening, { vm.setEvening(it); pickEvening = false }, { pickEvening = false })
}

@Composable
private fun PrivacyPage(vm: MainViewModel, s: Snap, onAudit: () -> Unit) {
    val ctx = LocalContext.current
    val tick by vm.resume.collectAsState()
    val callLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { vm.resume.value += 1 }

    SectionTitle(stringResource(R.string.set_approvals))
    SwitchRow(stringResource(R.string.ap_family_label), s.callFamily, {
        vm.setApproval("call_family", it)
        if (it && !Perms.granted(ctx, Perm.CallPhone)) callLauncher.launch(arrayOf(Manifest.permission.CALL_PHONE))
    })
    SwitchRow(stringResource(R.string.ap_hospital_label), s.callHospital, {
        vm.setApproval("call_hospital", it)
        if (it && !Perms.granted(ctx, Perm.CallPhone)) callLauncher.launch(arrayOf(Manifest.permission.CALL_PHONE))
    })
    SwitchRow(stringResource(R.string.ap_record_label), s.record, { vm.setApproval("record", it) })

    SectionTitle(stringResource(R.string.set_perms))
    Caption(stringResource(R.string.set_perm_hint))
    Perm.entries.filter { Perms.available(it) }.forEach { p ->
        val on = remember(tick, p) { Perms.granted(ctx, p) }
        val (name, short) = permRes(p)
        SwitchRow(stringResource(name), on, { Perms.open(ctx, p, false) }, stringResource(short))
    }
    Reveal(!remember(tick) { Perms.granted(ctx, Perm.Usage) }) {
        Card { Body(stringResource(R.string.set_usage_denied, s.inactivity)) }
    }

    NavRow(stringResource(R.string.set_audit), onAudit)
    Swap(s.running) { run ->
        if (run) {
            SecondaryButton(stringResource(R.string.set_stop), { vm.stopSimha() })
        } else {
            androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Body(stringResource(R.string.stopped_banner))
                PrimaryButton(stringResource(R.string.set_start), { vm.startSimha() })
            }
        }
    }
}

@Composable
private fun AboutPage(vm: MainViewModel, s: Snap) {
    Body(stringResource(R.string.wr_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE))
    SectionTitle(stringResource(R.string.r3_updates))
    UpdateBanner()
    SecondaryButton(stringResource(R.string.r3_check_updates), { UpdateState.checkNow() })
    SectionTitle(stringResource(R.string.v2_theme))
    HuePicker(s.hue) { vm.setHue(it) }
    SwitchRow(stringResource(R.string.night), s.night ?: androidx.compose.foundation.isSystemInDarkTheme(), { vm.setNight(it) })
    BetaRow()
}

@Composable
private fun BetaRow() {
    val appCtx = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val on by remember(appCtx) {
        appCtx.simhaStore.data.map { it[com.simha.app.data.K.BETA] ?: false }
    }.collectAsState(false)
    SwitchRow(stringResource(R.string.infra_beta), on, { v ->
        scope.launch {
            appCtx.simhaStore.edit { it[com.simha.app.data.K.BETA] = v }
            UpdateState.checkNow()
        }
    }, stringResource(R.string.infra_beta_hint))
}

@Composable
fun HuePicker(cur: String, onPick: (String) -> Unit) {
    val names = mapOf("dusk" to R.string.v2_hue_dusk, "ocean" to R.string.v2_hue_ocean, "lotus" to R.string.v2_hue_lotus, "sand" to R.string.v2_hue_sand)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        com.simha.app.ui.theme.Hues.forEach { h ->
            val on = h.id == cur
            val sc by androidx.compose.animation.core.animateFloatAsState(if (on) 1f else 0.86f, androidx.compose.animation.core.spring(dampingRatio = 0.55f, stiffness = 300f), label = "hueS")
            val ring by androidx.compose.animation.animateColorAsState(if (on) LocalSimha.current.text else androidx.compose.ui.graphics.Color.Transparent, androidx.compose.animation.core.tween(320), label = "hueR")
            Column(Modifier.pressClick({ onPick(h.id) }).padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    Modifier.size(64.dp).graphicsLayer { scaleX = sc; scaleY = sc }.clip(androidx.compose.foundation.shape.CircleShape)
                        .border(3.dp, ring, androidx.compose.foundation.shape.CircleShape).padding(6.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape).background(androidx.compose.ui.graphics.Color(h.primary)),
                    contentAlignment = Alignment.BottomEnd,
                ) { Box(Modifier.size(20.dp).clip(androidx.compose.foundation.shape.CircleShape).background(androidx.compose.ui.graphics.Color(h.accent))) }
                Text(stringResource(names.getValue(h.id)), style = MaterialTheme.typography.bodySmall, fontWeight = if (on) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Normal)
            }
        }
    }
}
