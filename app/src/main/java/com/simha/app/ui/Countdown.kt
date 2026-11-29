package com.simha.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.simha.app.R
import com.simha.app.ui.theme.LocalSimha
import kotlinx.coroutines.delay

@Composable
fun CountdownCard(label: String, end: Long, total: Int, onCancel: () -> Unit) {
    val c = LocalSimha.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(end) {
        while (System.currentTimeMillis() < end) {
            now = System.currentTimeMillis()
            delay(100)
        }
        now = end
    }
    val leftMs = (end - now).coerceAtLeast(0L)
    val secs = ((leftMs + 999) / 1000).toInt()
    val frac by animateFloatAsState(if (total <= 0) 0f else leftMs / (total * 1000f), tween(120), label = "cdFrac")
    HeroCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(84.dp)) {
                    val w = 8.dp.toPx()
                    drawArc(c.surface2, 0f, 360f, false, style = Stroke(w))
                    drawArc(c.accent, -90f, 360f * frac, false, style = Stroke(w, cap = StrokeCap.Round))
                }
                AnimatedContent(secs, transitionSpec = { (fadeIn(tween(220)) + scaleIn(tween(220), 0.7f)) togetherWith fadeOut(tween(120)) }, label = "cdNum") { n ->
                    Text(n.toString(), style = MaterialTheme.typography.headlineLarge, color = c.text, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
            Text(label, style = MaterialTheme.typography.bodyLarge, color = c.text, modifier = Modifier.weight(1f))
        }
        PillButton(stringResource(R.string.cd_cancel), onCancel, Modifier.fillMaxWidth().heightIn(min = 72.dp), Icons.Rounded.Close, Tone.Primary)
    }
}
