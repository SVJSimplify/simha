package com.simha.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.simha.app.ui.theme.LocalSimha
import com.simha.app.ui.theme.SimhaPill
import com.simha.app.ui.theme.SimhaRadius
import com.simha.app.ui.theme.SquircleShape

const val MaxChoices = 4

fun <T> List<T>.choices(): List<T> = take(MaxChoices)

enum class ChipTone { Neutral, Warm, Ok }

@Composable
fun InfoChip(text: String, modifier: Modifier = Modifier, tone: ChipTone = ChipTone.Neutral, check: Boolean = false) {
    val c = LocalSimha.current
    val bg = when (tone) {
        ChipTone.Neutral -> c.surface2
        ChipTone.Warm -> c.goldContainer
        ChipTone.Ok -> c.okContainer
    }
    val fg = when (tone) {
        ChipTone.Neutral -> c.text
        ChipTone.Warm -> c.onGoldContainer
        ChipTone.Ok -> c.text
    }
    Row(
        modifier
            .clip(SimhaPill)
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (check) Icon(Icons.Rounded.Check, null, Modifier.size(20.dp), tint = c.success)
        Text(text, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = fg)
    }
}

@Composable
private fun CardSurface(modifier: Modifier, highlight: Boolean, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalSimha.current
    Surface(
        color = c.surface,
        contentColor = c.text,
        shape = SquircleShape(SimhaRadius),
        border = BorderStroke(if (highlight) 2.dp else 1.dp, if (highlight) c.accent else c.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun MedicineCard(
    name: String,
    dose: String,
    chip: String,
    low: Boolean,
    modifier: Modifier = Modifier,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
) {
    CardSurface(modifier, low) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = LocalSimha.current.text)
            if (dose.isNotBlank()) Caption(dose)
        }
        if (chip.isNotBlank()) InfoChip(chip, tone = if (low) ChipTone.Warm else ChipTone.Neutral)
        if (actions != null) Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = actions)
    }
}

@Composable
fun DoctorCard(
    name: String,
    specialty: String,
    verified: String?,
    timings: String,
    source: String,
    callText: String,
    onCall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalSimha.current
    CardSurface(modifier, false) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = c.text)
            if (specialty.isNotBlank()) Caption(specialty)
        }
        if (verified != null) InfoChip(verified, tone = ChipTone.Ok, check = true)
        if (timings.isNotBlank()) Body(timings)
        if (source.isNotBlank()) Caption(source)
        PillButton(callText, onCall, vector = Icons.Rounded.Call)
    }
}

@Composable
fun SlotsRow(
    day: String,
    morningLabel: String,
    morning: String?,
    afternoonLabel: String,
    afternoon: String?,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
) {
    val c = LocalSimha.current
    val l = LocalLayout.current
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = l.target).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(day, style = MaterialTheme.typography.labelLarge, color = c.text, modifier = Modifier.weight(0.8f))
            Column(Modifier.weight(1.5f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf(morningLabel to morning, afternoonLabel to afternoon).filter { it.second != null }.forEach { (label, time) ->
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = c.text2)) { append(label) }
                            append("  ")
                            withStyle(SpanStyle(color = c.text, fontWeight = FontWeight.SemiBold)) { append(time.orEmpty()) }
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                if (morning == null && afternoon == null) Text("-", style = MaterialTheme.typography.bodyLarge, color = c.text2)
            }
        }
        if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(c.border))
    }
}

@Composable
fun ConsentCard(
    title: String,
    body: String,
    yes: String,
    no: String,
    onYes: () -> Unit,
    onNo: () -> Unit,
    modifier: Modifier = Modifier,
    points: List<String> = emptyList(),
) {
    val c = LocalSimha.current
    CardSurface(modifier, false) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = c.text)
        Body(body)
        points.take(3).forEach { Body("• $it", color = c.text2) }
        PillButton(yes, onYes, tone = Tone.Tonal)
        PillButton(no, onNo, tone = Tone.Tonal)
    }
}
