package com.simha.app.ui.talk

import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.Icons
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.simha.app.R
import com.simha.app.ui.BigButton
import com.simha.app.ui.Body
import com.simha.app.ui.Card
import com.simha.app.ui.Kind
import com.simha.app.ui.ScreenFrame
import com.simha.app.wake.WakeReason

@Composable
fun TalkScreen(
    mode: String,
    onBack: () -> Unit,
    onEmergency: () -> Unit,
    onSettings: () -> Unit,
    vm: TalkViewModel = viewModel(),
) {
    val checkin = mode == "checkin"
    val title = stringResource(if (checkin) R.string.ci_q else R.string.talk_title)
    LaunchedEffect(Unit) { vm.refreshConfig() }
    LaunchedEffect(vm.checkedIn) {
        if (checkin && vm.checkedIn) {
            kotlinx.coroutines.delay(1800)
            vm.stop()
            onBack()
        }
    }

    ScreenFrame(title, title, { vm.stop(); onBack() }) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!vm.configured) {
                Card {
                    Body(stringResource(R.string.talk_not_set))
                    BigButton(stringResource(R.string.talk_open_settings), onSettings, kind = Kind.Secondary)
                }
            }
            ConversationPanel(
                reason = if (checkin) WakeReason.Checkin else null,
                extra = null,
                onDone = { if (checkin) onBack() },
                onEmergency = onEmergency,
                unwell = mode == "unwell",
                vm = vm,
            )
            if (checkin || !vm.configured) {
                androidx.compose.animation.AnimatedContent(vm.checkedIn, transitionSpec = { (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(400, 100)) + androidx.compose.animation.scaleIn(androidx.compose.animation.core.tween(400, 100), 0.95f)) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200)) }, label = "ci") { ok ->
                    if (ok) {
                        com.simha.app.ui.HeroCard {
                            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                com.simha.app.ui.TickMark(true, com.simha.app.ui.theme.LocalSimha.current.success, size = 36.dp)
                                Body(stringResource(R.string.ci_thanks))
                            }
                        }
                    } else {
                        androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            com.simha.app.ui.PillButton(stringResource(R.string.ci_fine), { vm.fine() }, Modifier.weight(1f), androidx.compose.material.icons.Icons.Rounded.Check, com.simha.app.ui.Tone.Primary)
                            com.simha.app.ui.PillButton(stringResource(R.string.ci_help), { vm.help() }, Modifier.weight(1f), androidx.compose.material.icons.Icons.Rounded.Favorite, com.simha.app.ui.Tone.Danger)
                        }
                    }
                }
            }
            if (!checkin) {
                com.simha.app.ui.PillButton(stringResource(R.string.help), { vm.stop(); onEmergency() }, Modifier.fillMaxWidth(), androidx.compose.material.icons.Icons.Rounded.Favorite, com.simha.app.ui.Tone.Danger)
            }
        }
    }
}
