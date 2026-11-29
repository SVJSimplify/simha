package com.simha.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.simha.app.R
import com.simha.app.phone.Journal
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaRadius
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@Composable
fun IconTile(icon: ImageVector, bg: Color, fg: Color, size: Dp = 52.dp, radius: Dp = 18.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(radius)).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(size * 0.5f), tint = fg)
    }
}

@Composable
fun StatusChip(text: String, icon: ImageVector, bg: Color, fg: Color) {
    Row(
        Modifier.clip(RoundedCornerShape(999.dp)).background(bg).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = fg)
        Text(text, style = MaterialTheme.typography.bodySmall, color = fg)
    }
}

@Composable
fun HeroCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalSimha.current
    val shape = RoundedCornerShape(SimhaRadius)
    Column(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.pressClick(onClick) else Modifier)
            .clip(shape)
            .background(c.surface)
            .border(1.dp, c.border, shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun Group(content: @Composable ColumnScope.() -> Unit) {
    val c = LocalSimha.current
    val shape = RoundedCornerShape(SimhaRadius)
    Column(Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.border, shape), content = content)
}

@Composable
fun GroupRow(title: String, hint: String?, icon: ImageVector, bg: Color, fg: Color, onClick: () -> Unit, divider: Boolean = true) {
    val c = LocalSimha.current
    val l = LocalLayout.current
    Column {
        Row(
            Modifier.fillMaxWidth().heightIn(min = maxOf(l.target, 68.dp)).pressClick(onClick).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            IconTile(icon, bg, fg, 44.dp, 14.dp)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Reveal(hint != null) { Caption(hint ?: "") }
            }
            Icon(Icons.Rounded.ChevronRight, null, Modifier.size(26.dp), tint = c.text2)
        }
        if (divider) Box(Modifier.fillMaxWidth().padding(start = 74.dp).height(1.dp).background(c.border))
    }
}

data class UndoMsg(val text: String, val id: Long = System.nanoTime())

object UndoBar {
    val msg = MutableStateFlow<UndoMsg?>(null)
    fun show(text: String) {
        msg.value = UndoMsg(text)
    }
}

@Composable
fun UndoHost(modifier: Modifier = Modifier) {
    val c = LocalSimha.current
    val m by UndoBar.msg.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(m?.id) {
        if (m != null) {
            delay(10_000L)
            UndoBar.msg.value = null
        }
    }
    val still = animMs() == 0
    AnimatedVisibility(
        m != null,
        modifier,
        enter = if (still) fadeIn() else slideInVertically(spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)) { it * 2 } + fadeIn(),
        exit = if (still) fadeOut() else slideOutVertically { it * 2 } + fadeOut(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp).clip(RoundedCornerShape(18.dp)).background(c.snack).padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(m?.text.orEmpty(), style = MaterialTheme.typography.bodyLarge, color = c.onSnack, modifier = Modifier.weight(1f).padding(vertical = 14.dp))
            Box(
                Modifier.heightIn(min = 56.dp).pressClick({
                    UndoBar.msg.value = null
                    scope.launch { Journal.undo() }
                }).padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(R.string.v2_undo), style = MaterialTheme.typography.labelLarge, color = c.accent, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
