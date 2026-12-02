package com.simha.app.ui

import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import android.provider.Settings
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simha.app.R
import com.simha.app.SimhaApp
import com.simha.app.logic.Ago
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaPill
import com.simha.app.ui.theme.SimhaRadius
import com.simha.app.ui.theme.SquircleShape
import kotlinx.coroutines.launch

data class Layout(val columns: Int, val pad: Dp, val target: Dp, val primaryH: Dp)

val LocalLayout = staticCompositionLocalOf { Layout(1, 16.dp, 56.dp, 64.dp) }
val LocalLang = compositionLocalOf { "en" }

@Composable
fun rememberLayout(wsc: WindowWidthSizeClass): Layout {
    val big = LocalDensity.current.fontScale > 1.3f
    val cols = when (wsc) {
        WindowWidthSizeClass.Compact -> 1
        WindowWidthSizeClass.Medium -> 2
        else -> 3
    }
    val pad = when (wsc) {
        WindowWidthSizeClass.Compact -> 16.dp
        WindowWidthSizeClass.Medium -> 24.dp
        else -> 32.dp
    }
    return Layout(cols, pad, if (big) 64.dp else 56.dp, if (big) 72.dp else 64.dp)
}

@Composable
fun animMs(): Int {
    val ctx = LocalContext.current
    return remember(ctx) {
        if (Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f) 0 else 200
    }
}

val EmphasizedEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

const val NavMs = 420

fun Modifier.pressScale(src: InteractionSource, enabled: Boolean = true): Modifier = composed {
    val pressed by src.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val spec: AnimationSpec<Float> = if (animMs() == 0) snap() else spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
    val sc by animateFloatAsState(if (pressed && enabled) 0.96f else 1f, spec, label = "press")
    LaunchedEffect(pressed) { if (pressed && enabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    graphicsLayer {
        scaleX = sc
        scaleY = sc
    }
}

fun Modifier.pressClick(
    onClick: () -> Unit,
    enabled: Boolean = true,
    role: Role? = Role.Button,
): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    this
        .pressScale(src, enabled)
        .clickable(interactionSource = src, indication = null, enabled = enabled, role = role, onClick = onClick)
}

@Composable
fun AnimatedEntrance(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val still = animMs() == 0
    var shown by remember { mutableStateOf(still) }
    LaunchedEffect(Unit) { shown = true }
    val spec: AnimationSpec<Float> = if (still) snap() else tween(350, delayMillis = index * 40, easing = EmphasizedEasing)
    val a by animateFloatAsState(if (shown) 1f else 0f, spec, label = "entrance")
    val dy = with(LocalDensity.current) { 16.dp.toPx() }
    Box(
        modifier.graphicsLayer {
            alpha = a
            translationY = (1f - a) * dy
        },
    ) { content() }
}

enum class Kind { Primary, Emergency, Secondary, Success }

@Composable
fun ScreenFrame(
    title: String,
    read: String,
    onBack: (() -> Unit)?,
    bottom: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val l = LocalLayout.current
    val lang = LocalLang.current
    val voice = (LocalContext.current.applicationContext as SimhaApp).sl.voice
    val scope = rememberCoroutineScope()
    val c = LocalSimha.current
    CompositionLocalProvider(LocalContentColor provides c.text) {
        Box(
            Modifier
                .fillMaxSize()
                .background(c.page)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(l.pad),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onBack != null) {
                            Box(
                                Modifier.size(maxOf(l.target, 56.dp)).pressClick(onBack, role = Role.Button).clip(CircleShape).background(c.surface2),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(androidx.compose.material.icons.Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), Modifier.size(28.dp), tint = c.text)
                            }
                            Spacer(Modifier.width(12.dp))
                        }
                        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        Box(
                            Modifier.size(maxOf(l.target, 56.dp)).pressClick({ scope.launch { voice.say(read, lang) } }, role = Role.Button).clip(CircleShape).background(c.fill),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(androidx.compose.material.icons.Icons.AutoMirrored.Rounded.VolumeUp, stringResource(R.string.read_aloud), Modifier.size(26.dp), tint = c.onFill)
                        }
                    }
                    AnimatedEntrance(0, Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
                    }
                }
                if (bottom != null) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = l.pad, vertical = 12.dp)) { bottom() }
                }
            }
        }
    }
}

@Composable
private fun ButtonCore(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    icon: Int?,
    enabled: Boolean,
    bg: Color,
    fg: Color,
    stroke: Color?,
    vector: ImageVector? = null,
) {
    val l = LocalLayout.current
    val h = maxOf(l.primaryH, 60.dp)
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val r by animateDpAsState(
        if (pressed && enabled) 22.dp else h / 2,
        if (animMs() == 0) snap() else spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "morph",
    )
    val shape = SquircleShape(r)
    val saveWord = androidx.compose.ui.res.stringResource(com.simha.app.R.string.save)
    val isSave = text == saveWord || text.startsWith(saveWord + " ")
    var flash by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(flash) {
        if (flash) {
            kotlinx.coroutines.delay(1200)
            flash = false
        }
    }
    val pop by androidx.compose.animation.core.animateFloatAsState(
        if (flash) 1f else 0.4f,
        if (animMs() == 0) snap() else spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow),
        label = "savePop",
    )
    val tap: () -> Unit = {
        if (isSave) flash = true
        onClick()
    }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = h)
            .pressScale(src, enabled)
            .clickable(interactionSource = src, indication = null, enabled = enabled, role = Role.Button, onClick = tap)
            .alpha(if (enabled || flash) 1f else 0.45f)
            .clip(shape)
            .background(bg)
            .then(if (stroke != null) Modifier.border(1.5.dp, stroke, shape) else Modifier)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (flash) {
            Icon(androidx.compose.material.icons.Icons.Rounded.Check, null, Modifier.size(26.dp).graphicsLayer { scaleX = pop; scaleY = pop }, tint = fg)
            Spacer(Modifier.width(10.dp))
            Text(androidx.compose.ui.res.stringResource(com.simha.app.R.string.saved), style = MaterialTheme.typography.labelLarge, color = fg, textAlign = TextAlign.Center)
            return@Row
        }
        if (vector != null) {
            Icon(vector, null, Modifier.size(26.dp), tint = fg)
            Spacer(Modifier.width(10.dp))
        } else if (icon != null) {
            Icon(painterResource(icon), null, Modifier.size(26.dp), tint = fg)
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = fg, textAlign = TextAlign.Center)
    }
}

@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, vector: ImageVector? = null, tone: Tone = Tone.Primary, enabled: Boolean = true) {
    val c = LocalSimha.current
    when (tone) {
        Tone.Primary -> ButtonCore(text, onClick, modifier, null, enabled, c.primary, c.onPrimary, null, vector)
        Tone.Tonal -> ButtonCore(text, onClick, modifier, null, enabled, c.fill, c.onFill, null, vector)
        Tone.Gold -> ButtonCore(text, onClick, modifier, null, enabled, c.accent, c.onGold, null, vector)
        Tone.Outline -> ButtonCore(text, onClick, modifier, null, enabled, Color.Transparent, c.text, c.border, vector)
        Tone.Danger -> ButtonCore(text, onClick, modifier, null, enabled, c.emergency, c.onEmergency, null, vector)
    }
}

enum class Tone { Primary, Tonal, Gold, Outline, Danger }

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Int? = null, enabled: Boolean = true) {
    val c = LocalSimha.current
    ButtonCore(text, onClick, modifier, icon, enabled, c.primary, c.onPrimary, null)
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Int? = null, enabled: Boolean = true) {
    val c = LocalSimha.current
    ButtonCore(text, onClick, modifier, icon, enabled, c.fill, c.onFill, null)
}

@Composable
fun EmergencyButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LocalSimha.current
    ButtonCore(text, onClick, modifier, null, true, c.emergency, c.onEmergency, null)
}

@Composable
fun TextLink(text: String, onClick: () -> Unit) {
    val l = LocalLayout.current
    Box(
        Modifier
            .heightIn(min = l.target)
            .pressClick(onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp, textDecoration = TextDecoration.Underline),
            color = LocalSimha.current.text2,
        )
    }
}

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: Kind = Kind.Primary,
    enabled: Boolean = true,
    icon: Int? = null,
) {
    val c = LocalSimha.current
    when (kind) {
        Kind.Primary -> PrimaryButton(text, onClick, modifier, icon, enabled)
        Kind.Secondary -> SecondaryButton(text, onClick, modifier, icon, enabled)
        Kind.Emergency -> ButtonCore(text, onClick, modifier, icon, enabled, c.emergency, c.onEmergency, null)
        Kind.Success -> ButtonCore(text, onClick, modifier, icon, enabled, c.success, c.onSuccess, null)
    }
}

@Composable
fun Body(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Text(text, style = MaterialTheme.typography.bodyLarge, modifier = modifier, color = color)
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = LocalSimha.current.text2, modifier = modifier)
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = LocalSimha.current.text,
        modifier = Modifier.padding(top = 12.dp),
    )
}

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalSimha.current
    Surface(
        color = c.surface,
        contentColor = c.text,
        shape = SquircleShape(SimhaRadius),
        border = BorderStroke(1.dp, c.border),
        modifier = modifier.fillMaxWidth().animateContentSize(),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun LabeledField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    error: String? = null,
    keyboard: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    singleLine: Boolean = true,
) {
    val c = LocalSimha.current
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (required) "$label *" else label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = c.text2,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            textStyle = MaterialTheme.typography.bodyLarge,
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            shape = SquircleShape(20.dp),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = c.text,
                unfocusedTextColor = c.text,
                errorTextColor = c.text,
                focusedContainerColor = c.surface,
                unfocusedContainerColor = c.surface,
                errorContainerColor = c.surface,
                focusedBorderColor = c.primary,
                unfocusedBorderColor = c.border,
                errorBorderColor = c.emergency,
                cursorColor = c.primary,
                errorCursorColor = c.emergency,
            ),
        )
        if (error != null) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = c.emergency)
        }
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, hint: String? = null) {
    val l = LocalLayout.current
    val c = LocalSimha.current
    val src = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = l.target)
            .pressScale(src)
            .toggleable(value = checked, interactionSource = src, indication = null, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Body(label)
            if (hint != null) Caption(hint)
        }
        SimhaSwitch(checked)
    }
}

@Composable
fun SimhaSwitch(on: Boolean) {
    val c = LocalSimha.current
    val still = animMs() == 0
    val x by animateDpAsState(if (on) 28.dp else 4.dp, if (still) snap() else spring(dampingRatio = 0.75f, stiffness = 700f), label = "thumb")
    val track by androidx.compose.animation.animateColorAsState(if (on) c.primary else c.border, tween(if (still) 0 else 320), label = "track")
    val thumb by androidx.compose.animation.animateColorAsState(if (on) c.onPrimary else c.surface, tween(if (still) 0 else 320), label = "thumbC")
    Box(Modifier.size(58.dp, 34.dp).clip(SimhaPill).background(track)) {
        Box(Modifier.offset(x = x, y = 4.dp).size(26.dp).clip(CircleShape).background(thumb))
    }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val l = LocalLayout.current
    val c = LocalSimha.current
    val shape = SimhaPill
    val still = animMs() == 0
    val bg by androidx.compose.animation.animateColorAsState(if (selected) c.fill else c.surface, tween(if (still) 0 else 320), label = "chipBg")
    Row(
        modifier
            .heightIn(min = l.target)
            .pressClick(onClick, role = Role.RadioButton)
            .semantics { this.selected = selected }
            .clip(shape)
            .background(bg)
            .border(1.dp, if (selected) Color.Transparent else c.border, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.animation.AnimatedVisibility(selected) {
            Icon(androidx.compose.material.icons.Icons.Rounded.Check, null, Modifier.size(20.dp), tint = c.onFill)
        }
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
            color = if (selected) c.onFill else c.text,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun ChipGroup(items: List<String>, selected: Int, onSelect: (Int) -> Unit, perRow: Int = 3) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.indices.chunked(perRow).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i -> Chip(items[i], i == selected, { onSelect(i) }, Modifier.weight(1f)) }
                repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun OptionRow(text: String, selected: Boolean, onClick: () -> Unit, hint: String? = null) {
    val l = LocalLayout.current
    val c = LocalSimha.current
    val shape = SquircleShape(22.dp)
    val still = animMs() == 0
    val bg by androidx.compose.animation.animateColorAsState(if (selected) c.fill else c.surface, tween(if (still) 0 else 320), label = "optBg")
    val edge by androidx.compose.animation.animateColorAsState(if (selected) c.primary else c.border, tween(if (still) 0 else 320), label = "optEdge")
    val pop = remember { androidx.compose.animation.core.Animatable(1f) }
    LaunchedEffect(selected) {
        if (selected && !still) {
            pop.animateTo(1.03f, tween(120))
            pop.animateTo(1f, androidx.compose.animation.core.spring(0.45f, 380f))
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .heightIn(min = l.primaryH)
            .pressClick(onClick, role = Role.RadioButton)
            .semantics { this.selected = selected }
            .clip(shape)
            .background(bg)
            .border(if (selected) 2.dp else 1.dp, edge, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(text, style = MaterialTheme.typography.bodyLarge, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = if (selected) c.onFill else c.text)
            if (hint != null) Caption(hint)
        }
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(if (selected) c.primary else Color.Transparent).border(2.dp, if (selected) c.primary else c.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.animation.AnimatedVisibility(selected, enter = androidx.compose.animation.scaleIn(androidx.compose.animation.core.spring(0.5f, 400f)) + androidx.compose.animation.fadeIn(tween(200)), exit = androidx.compose.animation.scaleOut(tween(160)) + androidx.compose.animation.fadeOut(tween(160))) {
                Icon(androidx.compose.material.icons.Icons.Rounded.Check, null, Modifier.size(18.dp), tint = c.onPrimary)
            }
        }
    }
}

@Composable
fun Grid(cols: Int, items: List<@Composable (Modifier) -> Unit>) {
    items.chunked(cols).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { it(Modifier.weight(1f)) }
            repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
fun TabFrame(
    top: (@Composable () -> Unit)? = null,
    bottom: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val l = LocalLayout.current
    val c = LocalSimha.current
    CompositionLocalProvider(LocalContentColor provides c.text) {
        Box(
            Modifier
                .fillMaxSize()
                .background(c.page)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                top?.invoke()
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = l.pad, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    content = content,
                )
                if (bottom != null) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = l.pad, vertical = 12.dp)) { bottom() }
                }
            }
        }
    }
}

@Composable
fun NavRow(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, hint: String? = null, icon: Int? = null, tint: Color = Color.Unspecified) {
    val l = LocalLayout.current
    val c = LocalSimha.current
    val shape = SquircleShape(SimhaRadius)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = l.primaryH)
            .pressClick(onClick)
            .clip(shape)
            .background(c.surface)
            .border(1.dp, c.border, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            Box(Modifier.size(44.dp).clip(SquircleShape(14.dp)).background(c.fill), contentAlignment = Alignment.Center) {
                Icon(painterResource(icon), null, Modifier.size(24.dp), tint = if (tint == Color.Unspecified) c.onFill else tint)
            }
        }
        Column(Modifier.weight(1f)) {
            Body(text)
            if (hint != null) Caption(hint)
        }
        Icon(Icons.Rounded.ChevronRight, null, Modifier.size(26.dp), tint = c.text2)
    }
}

@Composable
fun agoText(a: Ago): String = when (a) {
    Ago.Never -> stringResource(R.string.ago_never)
    Ago.Now -> stringResource(R.string.ago_now)
    is Ago.Minutes -> stringResource(R.string.ago_min, a.n)
    is Ago.Hours -> stringResource(R.string.ago_hour, a.n)
    is Ago.Days -> stringResource(R.string.ago_day, a.n)
}

@Composable
fun roleLabel(role: String): String = stringResource(
    when (role) {
        "family" -> R.string.role_family
        "neighbor" -> R.string.role_neighbor
        "doctor" -> R.string.role_doctor
        "chemist" -> R.string.role_chemist
        else -> R.string.role_hospital
    }
)

fun normalizeContactPhone(raw: String): String? {
    if (raw.any { !(it.isDigit() || it in "+ -()") }) return null
    val d = raw.filter { it.isDigit() }
    val n = when {
        d.length == 12 && d.startsWith("91") -> d.substring(2)
        d.length == 11 && d.startsWith("0") -> d.substring(1)
        else -> d
    }
    return if (n.length == 10) n else null
}

@Composable
fun ProvideLayout(wsc: WindowWidthSizeClass, lang: String, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayout provides rememberLayout(wsc), LocalLang provides lang, content = content)
}
