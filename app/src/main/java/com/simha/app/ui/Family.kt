package com.simha.app.ui

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simha.app.MainViewModel
import com.simha.app.R
import com.simha.app.data.FamilyStatus
import com.simha.app.data.Snap
import com.simha.app.logic.TimeUtil
import com.simha.app.ui.theme.LocalSimha
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant

@Composable
private fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = LocalSimha.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)).background(c.surface2).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEachIndexed { i, t ->
            val on = i == selected
            val bg by animateColorAsState(if (on) c.surface else c.surface2, tween(320), label = "segBg")
            val fg by animateColorAsState(if (on) c.text else c.text2, tween(320), label = "segFg")
            Box(
                Modifier.weight(1f).heightIn(min = 56.dp).clip(RoundedCornerShape(999.dp)).background(bg).pressClick({ onSelect(i) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(t, style = MaterialTheme.typography.bodyLarge, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, color = fg)
            }
        }
    }
}

@Composable
fun FamilyAuthScreen(vm: MainViewModel, onBack: (() -> Unit)?, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    val c = LocalSimha.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var pw by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (vm.sl.family.signedIn()) step = 1 }
    val title = stringResource(if (step == 0) R.string.fa_title else R.string.fa_code_title)
    val emailOk = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(email.trim())
    val canGo = !busy && if (step == 0) emailOk && pw.length >= 6 && (mode == 0 || name.isNotBlank()) else code.trim().length >= 6
    val msgConfirm = stringResource(R.string.fa_confirm_email)
    val go: () -> Unit = {
        scope.launch {
            busy = true
            err = null
            if (step == 0) {
                if (mode == 1) {
                    vm.sl.family.signUp(email, pw).fold(
                        { signed -> if (signed) step = 1 else err = msgConfirm },
                        { err = it.message ?: it.javaClass.simpleName },
                    )
                } else {
                    vm.sl.family.signIn(email, pw).fold({ step = 1 }, { err = it.message ?: it.javaClass.simpleName })
                }
            } else {
                vm.sl.family.accept(code, name).fold(
                    { id ->
                        val n = vm.sl.family.status(id).getOrNull()?.name.orEmpty()
                        vm.bindPerson(id, n)
                        onDone()
                    },
                    { err = it.message ?: it.javaClass.simpleName },
                )
            }
            busy = false
        }
    }
    ScreenFrame(
        title, title, onBack,
        bottom = {
            PillButton(
                stringResource(if (step == 1) R.string.fa_connect else if (mode == 1) R.string.fa_create else R.string.fa_signin),
                go, Modifier.fillMaxWidth().heightIn(min = 72.dp), null, Tone.Primary, enabled = canGo,
            )
        },
    ) {
        AnimatedContent(step, transitionSpec = { (fadeIn(tween(380, 80)) + scaleIn(tween(380, 80), 0.97f)) togetherWith fadeOut(tween(180)) }, label = "faStep") { st ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (st == 0) {
                    Text(stringResource(R.string.fa_sub), style = MaterialTheme.typography.bodyLarge, color = c.text2)
                    Segmented(listOf(stringResource(R.string.fa_signin), stringResource(R.string.fa_create)), mode) {
                        mode = it
                        err = null
                    }
                    Reveal(mode == 1) { LabeledField(stringResource(R.string.fa_name), name, { name = it }) }
                    LabeledField(stringResource(R.string.fa_email), email, { email = it }, keyboard = KeyboardType.Email)
                    LabeledField(stringResource(R.string.fa_password), pw, { pw = it }, keyboard = KeyboardType.Password)
                    Caption(stringResource(R.string.fa_pw_hint))
                } else {
                    Text(stringResource(R.string.fa_code_sub), style = MaterialTheme.typography.bodyLarge, color = c.text2)
                    LabeledField(stringResource(R.string.fa_code), code, { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(6) })
                    Reveal(name.isBlank()) { LabeledField(stringResource(R.string.fa_name), name, { name = it }) }
                }
            }
        }
        Reveal(err != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.dangerContainer).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Icon(Icons.Rounded.WarningAmber, null, tint = c.emergency)
                Text(err.orEmpty(), style = MaterialTheme.typography.bodySmall, color = c.text)
            }
        }
    }
}

private fun agoMs(iso: String?): Long? = iso?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }

@Composable
private fun agoLabel(iso: String?): String = agoText(TimeUtil.ago(System.currentTimeMillis(), agoMs(iso)))

object FamilyRefill {
    fun names(line: String, key: String): List<String> =
        line.split(";").map { it.trim() }.firstOrNull { it.startsWith("$key:") }
            ?.substringAfter(":")?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
}

private data class Look(val bg: Color, val fg: Color, val icon: ImageVector, val text: String)

@Composable
fun FamilyHomeScreen(vm: MainViewModel, s: Snap, onSignedOut: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val c = LocalSimha.current
    var st by remember { mutableStateOf<FamilyStatus?>(null) }
    var loaded by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf(false) }
    val load: () -> Unit = {
        val id = s.personId
        if (id != null) {
            scope.launch {
                vm.sl.family.status(id).fold({ st = it; err = false }, { err = true })
                loaded = true
            }
        }
    }
    LaunchedEffect(s.personId) {
        while (true) {
            load()
            delay(60_000)
        }
    }
    val v = st
    val name = (v?.name ?: "").ifBlank { s.personName }
    val now = System.currentTimeMillis()
    val lastOk = agoMs(v?.lastCheckinOk)
    val stale = lastOk == null || now - lastOk > 24 * 3600_000L
    val needs = v?.alert?.isNotBlank() == true
    val lookLoading = Look(c.surface2, c.text2, Icons.Rounded.Schedule, stringResource(R.string.fh_loading))
    val lookHelp = Look(c.dangerContainer, c.emergency, Icons.Rounded.Favorite, stringResource(R.string.fh_needs_help))
    val lookStale = Look(c.goldContainer, c.onGoldContainer, Icons.Rounded.WarningAmber, stringResource(R.string.fh_no_checkin))
    val lookOk = Look(c.okContainer, c.success, Icons.Rounded.CheckCircle, stringResource(R.string.fh_all_well))
    val look = when {
        !loaded -> lookLoading
        needs -> lookHelp
        stale -> lookStale
        else -> lookOk
    }
    TabFrame(
        bottom = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton(stringResource(R.string.fh_refresh), load, Modifier.weight(1.6f).heightIn(min = 72.dp), Icons.Rounded.Refresh, Tone.Primary)
                PillButton(stringResource(R.string.fh_signout), {
                    scope.launch {
                        vm.sl.family.signOut()
                        com.simha.app.monitor.FamilyWatch.cancel(ctx)
                        vm.clearPerson()
                        onSignedOut()
                    }
                }, Modifier.weight(1f).heightIn(min = 72.dp), Icons.AutoMirrored.Rounded.Logout, Tone.Outline)
            }
        },
    ) {
        AnimatedEntrance(0) {
            Column {
                Caption(stringResource(R.string.fh_watching))
                BlurInText(name.ifBlank { stringResource(R.string.fh_loved_one) }, MaterialTheme.typography.headlineLarge)
            }
        }
        AnimatedEntrance(1, Modifier.fillMaxWidth()) {
            Swap(look) { l ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(l.bg).padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    androidx.compose.material3.Icon(l.icon, null, Modifier.padding(4.dp), tint = l.fg)
                    Text(l.text, style = MaterialTheme.typography.titleMedium, color = c.text, modifier = Modifier.weight(1f))
                }
            }
        }
        val refillRaw = v?.refill.orEmpty()
        val refillDone = FamilyRefill.names(refillRaw, "done")
        val refillSoon = FamilyRefill.names(refillRaw, "soon")
        val refillLine = listOfNotNull(
            refillDone.takeIf { it.isNotEmpty() }?.let { stringResource(R.string.rf_fam_done, it.joinToString(", ")) },
            refillSoon.takeIf { it.isNotEmpty() }?.let { stringResource(R.string.rf_fam_soon, it.joinToString(", ")) },
        ).joinToString(" ")
        if (refillLine.isNotBlank()) {
            AnimatedEntrance(2, Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(c.surface2).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    androidx.compose.material3.Icon(Icons.Rounded.Medication, null, tint = c.onGoldContainer)
                    Text(refillLine, style = MaterialTheme.typography.bodyLarge, color = c.text, modifier = Modifier.weight(1f))
                }
            }
        }
        AnimatedEntrance(2, Modifier.fillMaxWidth()) {
            Group {
                GroupRow(stringResource(R.string.fh_last_ok), agoLabel(v?.lastCheckinOk), Icons.Rounded.CheckCircle, c.okContainer, c.success, {})
                GroupRow(stringResource(R.string.fh_last_active), agoLabel(v?.lastActive), Icons.Rounded.Schedule, c.fill, c.onFill, {})
                GroupRow(
                    stringResource(R.string.fh_meds),
                    if ((v?.dosesDue ?: 0) == 0) stringResource(R.string.fh_meds_none) else stringResource(R.string.v2_taken_of, v?.dosesTaken ?: 0, v?.dosesDue ?: 0),
                    Icons.Rounded.Medication, c.goldContainer, c.onGoldContainer, {}, divider = false,
                )
            }
        }
        Reveal(err) { Caption(stringResource(R.string.fh_offline)) }
        Caption(stringResource(R.string.fh_privacy))
    }
}

@Composable
fun ShareWithFamilyCard(vm: MainViewModel) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val c = LocalSimha.current
    var code by remember { mutableStateOf<String?>(null) }
    var linked by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { linked = vm.sl.family.linkedCount() }
    val shareText = stringResource(R.string.sf_share_text, code.orEmpty())
    HeroCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconTile(Icons.Rounded.Favorite, c.okContainer, c.success)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.sf_title), style = MaterialTheme.typography.titleMedium)
                Caption(if (linked > 0) stringResource(R.string.sf_linked, linked) else stringResource(R.string.sf_sub))
            }
        }
        Swap(code) { cd ->
            if (cd == null) {
                PillButton(stringResource(R.string.sf_make_code), {
                    scope.launch {
                        busy = true
                        vm.sl.family.createInvite().fold({ code = it; err = false }, { err = true })
                        busy = false
                    }
                }, Modifier.fillMaxWidth(), Icons.Rounded.Share, Tone.Tonal, enabled = !busy)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        cd.chunked(3).joinToString(" "),
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 44.sp, letterSpacing = 4.sp),
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                    Caption(stringResource(R.string.sf_code_hint))
                    PillButton(stringResource(R.string.sf_send), {
                        runCatching {
                            ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText), null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }, Modifier.fillMaxWidth(), Icons.Rounded.Share, Tone.Primary)
                }
            }
        }
        Reveal(err) { Caption(stringResource(R.string.sf_error)) }
        Reveal(linked > 0) {
            TextLink(stringResource(R.string.sf_stop)) {
                scope.launch {
                    vm.sl.family.stopSharing()
                    linked = 0
                    code = null
                }
            }
        }
    }
}
