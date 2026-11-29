package com.simha.app.ui.talk

import com.simha.app.ui.pressClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Close
import android.Manifest
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simha.app.Actions
import com.simha.app.R
import com.simha.app.SimhaApp
import com.simha.app.ui.BigButton
import com.simha.app.ui.Body
import com.simha.app.ui.Caption
import com.simha.app.ui.Card
import com.simha.app.ui.Kind
import com.simha.app.ui.animMs
import com.simha.app.ui.LabeledField
import com.simha.app.ui.home.OrbState
import com.simha.app.ui.home.SimhaOrb
import com.simha.app.voice.VoiceIssue
import com.simha.app.voice.WakeWord
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.wake.WakeReason
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
private fun FadeWords(text: String, color: Color, modifier: Modifier = Modifier) {
    val words = remember(text) { text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() } }
    val still = animMs() == 0
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(words.size, still) {
        val n = words.size.toFloat()
        if (still || n < reveal.value) reveal.snapTo(n) else reveal.animateTo(n, tween(((n - reveal.value) * 110).toInt().coerceAtLeast(1), easing = LinearEasing))
    }
    val r = reveal.value
    val a: AnnotatedString = buildAnnotatedString {
        words.forEachIndexed { i, w ->
            withStyle(SpanStyle(color = color.copy(alpha = (r - i).coerceIn(0f, 1f)))) { append(w) }
            if (i < words.lastIndex) append(" ")
        }
    }
    Text(a, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, modifier = modifier.fillMaxWidth())
}

@Composable
fun ConversationPanel(
    reason: WakeReason?,
    extra: String?,
    onDone: () -> Unit,
    onEmergency: (() -> Unit)? = null,
    unwell: Boolean = false,
    vm: TalkViewModel = viewModel(),
) {
    val ctx = LocalContext.current
    val sl = (ctx.applicationContext as SimhaApp).sl
    val scope = rememberCoroutineScope()
    val issue by sl.voice.issue.collectAsState()
    val sarvamErr by sl.voice.sarvamError.collectAsState()
    val level by sl.voice.level.collectAsState()
    var typed by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        WakeWord.stopWakeWord()
        onDispose {
            if (generateSequence(ctx) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull()?.isChangingConfigurations != true) vm.reset()
        }
    }
    val initLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.begin(reason, extra, unwell) }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) vm.tapMic() else vm.error = UiMsg(R.string.talk_mic_needed)
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) vm.camera() else vm.error = UiMsg(R.string.talk_cam_needed)
    }
    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        vm.cameraRequest.value?.complete(bmp)
        vm.cameraRequest.value = null
    }
    LaunchedEffect(Unit) {
        vm.events.collect { e ->
            when (e) {
                TalkEvent.OpenEmergency -> if (onEmergency != null) onEmergency() else scope.launch { sl.repo.dialEmergency("conversation") }
                TalkEvent.Done -> onDone()
            }
        }
    }
    var showUndo by remember { mutableStateOf(false) }
    LaunchedEffect(vm.undoVisibleUntil) {
        val d = vm.undoVisibleUntil - System.currentTimeMillis()
        if (d > 0) {
            showUndo = true
            delay(d)
        }
        showUndo = false
    }
    LaunchedEffect(Unit) { vm.cameraRequest.collect { if (it != null) photoLauncher.launch(null) } }
    LaunchedEffect(Unit) {
        if (Actions.has(ctx, Manifest.permission.RECORD_AUDIO)) vm.begin(reason, extra, unwell) else initLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val canTalk = true
    val orb = when (vm.mode) {
        TalkMode.Idle -> OrbState.Idle
        TalkMode.Listening -> OrbState.Listening
        TalkMode.Thinking -> OrbState.Thinking
        TalkMode.Speaking -> OrbState.Speaking
    }
    fun mic() {
        if (Actions.has(ctx, Manifest.permission.RECORD_AUDIO)) vm.micButton() else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val sc = LocalSimha.current
    var typing by remember { mutableStateOf(false) }
    val lastSimha = vm.lines.lastOrNull { !it.fromUser }?.text
    val lastUser = vm.lines.lastOrNull { it.fromUser }?.text
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (vm.configured) {
                RoundIcon(androidx.compose.material.icons.Icons.Rounded.PhotoCamera, stringResource(R.string.talk_camera)) {
                    if (Actions.has(ctx, Manifest.permission.CAMERA)) vm.camera() else camPermLauncher.launch(Manifest.permission.CAMERA)
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            RoundIcon(androidx.compose.material.icons.Icons.Rounded.Close, stringResource(R.string.v2_close)) {
                vm.stop()
                onDone()
            }
        }
        val problem = when {
            issue == VoiceIssue.Unavailable -> stringResource(R.string.voice_unavailable)
            issue == VoiceIssue.LangMissing -> stringResource(R.string.voice_lang_missing)
            vm.error != null -> vm.error!!.let { e -> if (e.arg != null) stringResource(e.res, e.arg!!) else stringResource(e.res) }
            sarvamErr != null -> stringResource(R.string.sarvam_fallback, sarvamErr!!)
            else -> null
        }
        androidx.compose.animation.AnimatedVisibility(problem != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(sc.dangerContainer).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Rounded.ErrorOutline, null, Modifier.size(24.dp), tint = sc.emergency)
                Text(problem.orEmpty(), style = MaterialTheme.typography.bodySmall, color = sc.text)
            }
        }
        val bubble = if (vm.live.isNotEmpty()) null else lastSimha
        androidx.compose.animation.AnimatedContent(bubble, label = "bubble") { b ->
            if (b != null) {
                Text(
                    b,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 8.dp))
                        .background(sc.surface)
                        .border(1.dp, sc.border, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 8.dp))
                        .padding(16.dp),
                )
            } else Box(Modifier.height(1.dp))
        }
        val orbSize = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.24f).coerceIn(140f, 240f).dp
        SimhaOrb(orb, { if (!vm.recording) mic() }, Modifier.padding(top = 4.dp).size(orbSize), level)
        com.simha.app.ui.Waveform(level, vm.mode == TalkMode.Listening || vm.mode == TalkMode.Speaking)
        if (vm.mode == TalkMode.Thinking) com.simha.app.ui.ThinkingText(stringResource(R.string.talk_thinking))
        when {
            vm.partial.isNotEmpty() -> key("u") { FadeWords(vm.partial, sc.text2) }
            vm.live.isNotEmpty() -> key("s") { FadeWords(vm.live, sc.text) }
            lastUser != null -> Text(lastUser, style = MaterialTheme.typography.bodySmall, color = sc.text2, textAlign = TextAlign.Center)
        }
        if (vm.recording) {
            com.simha.app.ui.HeroCard {
                Text(stringResource(R.string.talk_recording), style = MaterialTheme.typography.bodyLarge)
                com.simha.app.ui.PillButton(stringResource(R.string.em_record_stop), { vm.stopRecording() }, Modifier.fillMaxWidth(), androidx.compose.material.icons.Icons.Rounded.Stop, com.simha.app.ui.Tone.Danger)
            }
        }
        if (showUndo) com.simha.app.ui.PillButton(stringResource(R.string.ix_undo), { vm.undo() }, Modifier.fillMaxWidth(), androidx.compose.material.icons.Icons.AutoMirrored.Rounded.Undo, com.simha.app.ui.Tone.Tonal)
        androidx.compose.animation.AnimatedVisibility(typing) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledField(stringResource(R.string.talk_type), typed, { typed = it })
                com.simha.app.ui.PillButton(
                    stringResource(R.string.talk_send),
                    {
                        vm.submitText(typed)
                        typed = ""
                        typing = false
                    },
                    Modifier.fillMaxWidth(),
                    androidx.compose.material.icons.Icons.AutoMirrored.Rounded.Send,
                    com.simha.app.ui.Tone.Tonal,
                    enabled = typed.isNotBlank(),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(androidx.compose.material.icons.Icons.Rounded.Keyboard, stringResource(R.string.talk_type)) { typing = !typing }
            com.simha.app.ui.PillButton(
                stringResource(
                    when (vm.mode) {
                        TalkMode.Listening -> R.string.talk_tap_mute
                        TalkMode.Speaking -> R.string.talk_tap_interrupt
                        TalkMode.Thinking -> R.string.talk_tap_interrupt
                        TalkMode.Idle -> R.string.talk_mic
                    }
                ),
                { mic() },
                Modifier.weight(1f),
                when (vm.mode) { TalkMode.Listening -> androidx.compose.material.icons.Icons.Rounded.MicOff; TalkMode.Idle -> androidx.compose.material.icons.Icons.Rounded.Mic; else -> androidx.compose.material.icons.Icons.Rounded.Stop },
                if (vm.mode == TalkMode.Listening) com.simha.app.ui.Tone.Tonal else com.simha.app.ui.Tone.Primary,
                enabled = !vm.recording,
            )
        }
    }
}

@Composable
private fun RoundIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, onClick: () -> Unit) {
    val sc = LocalSimha.current
    Box(
        Modifier
            .size(60.dp)
            .pressClick(onClick)
            .clip(CircleShape)
            .background(sc.surface)
            .border(1.5.dp, sc.border, CircleShape)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(icon, null, Modifier.size(26.dp), tint = sc.text)
    }
}
