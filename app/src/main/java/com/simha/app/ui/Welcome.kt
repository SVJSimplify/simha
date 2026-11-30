package com.simha.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.simha.app.R
import com.simha.app.ui.home.OrbState
import com.simha.app.ui.home.SimhaOrb
import com.simha.app.ui.theme.LocalSimha
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(name: String, onName: (String) -> Unit, onFamily: () -> Unit = {}, onCommit: (String, String) -> Unit) {
    val c = LocalSimha.current
    var phone by rememberSaveable { mutableStateOf("") }
    var tried by rememberSaveable { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    val ph = normPhone(phone)
    LaunchedEffect(done) {
        if (done) {
            delay(1500)
            onCommit(name.trim(), ph ?: "")
        }
    }
    Box(Modifier.fillMaxSize().background(c.page)) {
        AnimatedContent(
            done,
            transitionSpec = { (fadeIn(tween(420, 120)) + scaleIn(tween(420, 120), 0.94f)) togetherWith fadeOut(tween(220)) },
            label = "wl",
        ) { ok ->
            if (ok) {
                Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Box(Modifier.size(104.dp).clip(CircleShape).background(c.fill), contentAlignment = Alignment.Center) {
                        TickMark(true, c.primary, size = 56.dp)
                    }
                    Spacer(Modifier.height(24.dp))
                    BlurInText(stringResource(R.string.wl_done, name.trim()), MaterialTheme.typography.titleLarge, color = c.text)
                }
            } else {
                Column(
                    Modifier.fillMaxSize().statusBarsPadding().windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
                        SimhaOrb(OrbState.Idle, {}, Modifier.size(160.dp))
                    }
                    BlurInText(stringResource(R.string.wl_title), MaterialTheme.typography.headlineLarge, color = c.text)
                    Text(stringResource(R.string.wl_sub), style = MaterialTheme.typography.bodyLarge, color = c.text2)
                    Promise(Icons.Rounded.Lock, stringResource(R.string.wl_p1), 0)
                    Promise(Icons.Rounded.Favorite, stringResource(R.string.wl_p2), 1)
                    Promise(Icons.Rounded.WifiOff, stringResource(R.string.wl_p3), 2)
                    LabeledField(
                        stringResource(R.string.o_name_label_self), name, onName, required = true,
                        error = if (tried && name.isBlank()) stringResource(R.string.o_err_name) else null,
                    )
                    LabeledField(
                        stringResource(R.string.wl_phone), phone, { phone = it }, keyboard = KeyboardType.Phone,
                        error = if (tried && phone.isNotBlank() && ph == null) stringResource(R.string.o_err_phone) else null,
                    )
                    SlideToConfirm(stringResource(R.string.wl_slide), R.drawable.ic_heart, {
                        if (name.isBlank() || (phone.isNotBlank() && ph == null)) tried = true else done = true
                    })
                    Text(stringResource(R.string.wl_terms), style = MaterialTheme.typography.bodySmall, color = c.text2, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.border))
                    PillButton(stringResource(R.string.wl_family), onFamily, Modifier.fillMaxWidth(), Icons.Rounded.Favorite, Tone.Outline)
                }
            }
        }
    }
}

@Composable
private fun Promise(icon: ImageVector, text: String, i: Int) {
    val c = LocalSimha.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(250L + i * 140L)
        shown = true
    }
    AnimatedVisibility(shown, enter = fadeIn(tween(460)) + expandVertically(tween(460))) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconTile(icon, c.fill, c.onFill, 44.dp, 14.dp)
            Text(text, style = MaterialTheme.typography.bodyLarge, color = c.text)
        }
    }
}

fun normPhone(raw: String): String? {
    val t = raw.filter { !it.isWhitespace() && it != '-' && it != '(' && it != ')' }
    val b = when {
        t.startsWith("+91") -> t.drop(3)
        t.startsWith("0091") -> t.drop(4)
        t.length == 12 && t.startsWith("91") -> t.drop(2)
        t.length == 11 && t.startsWith("0") -> t.drop(1)
        else -> t
    }
    return if (b.length == 10 && b.all { it.isDigit() }) "+91$b" else null
}
