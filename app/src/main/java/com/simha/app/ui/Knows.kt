package com.simha.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.simha.app.MainViewModel
import com.simha.app.R
import com.simha.app.care.GNode
import com.simha.app.care.NodeType
import com.simha.app.ui.theme.LocalSimha
import kotlinx.coroutines.launch

private val order = listOf(
    NodeType.Allergy, NodeType.Condition, NodeType.Medicine, NodeType.Person, NodeType.Routine,
    NodeType.Place, NodeType.Concern, NodeType.Event, NodeType.Fact,
)

private fun iconOf(t: NodeType): ImageVector = when (t) {
    NodeType.Allergy -> Icons.Rounded.Warning
    NodeType.Condition -> Icons.Rounded.LocalHospital
    NodeType.Medicine -> Icons.Rounded.Medication
    NodeType.Person -> Icons.Rounded.Person
    NodeType.Routine -> Icons.Rounded.Schedule
    NodeType.Place -> Icons.Rounded.Place
    NodeType.Concern -> Icons.Rounded.Favorite
    NodeType.Event -> Icons.Rounded.Event
    NodeType.Fact -> Icons.Rounded.Info
}

private fun titleOf(t: NodeType): Int = when (t) {
    NodeType.Allergy -> R.string.kn_allergy
    NodeType.Condition -> R.string.kn_condition
    NodeType.Medicine -> R.string.kn_medicine
    NodeType.Person -> R.string.kn_person
    NodeType.Routine -> R.string.kn_routine
    NodeType.Place -> R.string.kn_place
    NodeType.Concern -> R.string.kn_concern
    NodeType.Event -> R.string.kn_event
    NodeType.Fact -> R.string.kn_fact
}

fun readable(label: String): String? {
    val t = label.trim()
    if (t.isEmpty() || Regex("^[a-z_]+:").containsMatchIn(t)) return null
    val c = com.simha.app.llm.HealthMemory.clean(t)
    if (c.length < 2) return null
    return c.replaceFirstChar { it.uppercase() }
}

@Composable
fun KnowsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val c = LocalSimha.current
    var items by remember { mutableStateOf<List<GNode>>(emptyList()) }
    var open by remember { mutableStateOf<Long?>(null) }
    var draft by remember { mutableStateOf("") }
    var links by remember { mutableStateOf<List<String>>(emptyList()) }
    val reload: () -> Unit = { scope.launch { items = vm.sl.graph.all() } }
    LaunchedEffect(Unit) { reload() }
    val title = stringResource(R.string.cf_knows_title)
    val shown = items.mapNotNull { n -> readable(n.label)?.let { n to it } }.distinctBy { it.first.type to it.second.lowercase() }
    val groups = order.mapNotNull { t -> shown.filter { NodeType.of(it.first.type) == t }.takeIf { it.isNotEmpty() }?.let { t to it } }
    val notesFlow = remember { vm.sl.notes.all() }
    val notes by notesFlow.collectAsState(emptyList())
    val deletedNote = stringResource(R.string.h_note_deleted)
    ScreenFrame(title, title, onBack) {
        Caption(stringResource(R.string.cf_knows_hint))
        NotesSection(
            notes,
            onAdd = { t -> scope.launch { vm.sl.notes.put(com.simha.app.care.NoteEntity(java.util.UUID.randomUUID().toString(), t, System.currentTimeMillis())) } },
            onEdit = { n, t -> scope.launch { vm.sl.notes.put(n.copy(text = t)) } },
            onDelete = { n ->
                scope.launch {
                    vm.sl.notes.delete(n.id)
                    com.simha.app.phone.Journal.push(com.simha.app.phone.Undoable("note_delete") { vm.sl.notes.put(n); true })
                    UndoBar.show(deletedNote)
                }
            },
        )
        Reveal(groups.isEmpty()) { Body(stringResource(R.string.cf_knows_empty)) }
        groups.forEach { (t, list) ->
            key(t) {
                SectionTitle(stringResource(titleOf(t)))
                Group {
                    list.forEachIndexed { i, (n, text) ->
                        key(n.id) {
                            Column {
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = 64.dp).pressClick({
                                        if (open == n.id) open = null else {
                                            open = n.id
                                            draft = n.label
                                            scope.launch { links = vm.sl.graph.related(n.id) }
                                        }
                                    }).padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    IconTile(iconOf(t), if (t.pinned) c.goldContainer else c.fill, if (t.pinned) c.onGoldContainer else c.onFill, 40.dp, 12.dp)
                                    Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                    Box(
                                        Modifier.size(48.dp).pressClick({
                                            scope.launch {
                                                vm.sl.graph.delete(n.id)
                                                reload()
                                            }
                                        }),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Close, stringResource(R.string.cf_knows_forget), Modifier.size(22.dp), tint = c.text2)
                                    }
                                }
                                Reveal(open == n.id) {
                                    Column(Modifier.padding(start = 70.dp, end = 16.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        links.forEach { Caption(it) }
                                        LabeledField(stringResource(titleOf(t)), draft, { draft = it.take(60) })
                                        PillButton(stringResource(R.string.save), {
                                            scope.launch {
                                                if (draft.isNotBlank() && draft.trim() != n.label) vm.sl.graph.rename(n, draft)
                                                open = null
                                                reload()
                                            }
                                        }, Modifier.fillMaxWidth(), Icons.Rounded.Check, Tone.Primary, enabled = draft.isNotBlank())
                                    }
                                }
                                if (i < list.lastIndex) Box(Modifier.fillMaxWidth().padding(start = 70.dp).height(1.dp).background(c.border))
                            }
                        }
                    }
                }
            }
        }
    }
}
