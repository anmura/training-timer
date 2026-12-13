package com.trainingtimer.app.ui

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.foundation.layout.size
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import com.trainingtimer.app.data.AppData
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trainingtimer.app.data.Exercise
import com.trainingtimer.app.data.MAX_EXERCISE_NAME
import com.trainingtimer.app.data.ExerciseIcons
import com.trainingtimer.app.data.Repo
import com.trainingtimer.app.data.UiIcons
import com.trainingtimer.app.data.newId

/** On for dumbbells, kettlebells etc.: complexes then get a weight field for this exercise. */
@Composable
private fun UsesWeightRow(on: Boolean, onChange: (Boolean) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(C.Surface)
            .border(1.5.dp, if (on) C.VioletBorder else Color.Transparent, RoundedCornerShape(20.dp)),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = on, role = Role.Switch, onValueChange = onChange)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(C.VioletDim),
                contentAlignment = Alignment.Center,
            ) {
                PathIcon(UiIcons.WEIGHT, C.Violet, size = 22.dp, strokeWidth = 2f)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Uses weight", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = C.Text)
                Text("Show a weight field for this exercise in complexes", fontSize = 13.sp, color = C.Muted, lineHeight = 17.sp)
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = on,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = C.OnLime,
                    checkedTrackColor = C.Violet,
                    uncheckedThumbColor = C.Muted,
                    uncheckedTrackColor = C.Surface2,
                    uncheckedBorderColor = C.Faint,
                ),
            )
        }
        if (on) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(C.Surface2),
            )
            Text(
                "You set how heavy in each complex. The unit (kg or lb) is in Settings.",
                fontSize = 13.sp,
                color = Color(0xFFD8CCE8),
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseEditorScreen(
    existing: Exercise?,
    data: AppData,
    onClose: () -> Unit,
    onEditEquipment: (String) -> Unit,
    initialName: String = "",
    onSaved: (String) -> Unit = {},
) {
    val categories = data.categories
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf(existing?.name ?: initialName) }
    var icon by rememberSaveable { mutableStateOf(existing?.icon ?: "plank") }
    var selectedCats by rememberIdList(existing?.categories ?: emptyList())
    var selectedEquipment by rememberIdList(existing?.equipment ?: emptyList())
    var usesWeight by rememberSaveable { mutableStateOf(existing?.usesWeight ?: false) }
    var pickCategories by remember { mutableStateOf(false) }
    var pickEquipment by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val saved = Repo.saveIconFromUri(uri)
            if (saved != null) {
                icon = saved
            } else {
                Toast.makeText(context, "Couldn't use this picture", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun save() {
        val n = name.trim()
        when {
            n.isEmpty() -> error = "Enter a name"
            Repo.nameExists(n, existing?.id) -> error = "An exercise with this name already exists"
            else -> {
                val id = existing?.id ?: newId()
                Repo.saveExercise(
                    Exercise(
                        id,
                        n,
                        icon,
                        selectedCats.filter { id -> categories.any { it.id == id } },
                        usesWeight,
                        selectedEquipment.filter { id -> data.equipment.any { it.id == id } },
                    ),
                )
                onSaved(id)
                onClose()
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Bg),
    ) {
        TopBar(
            title = if (existing == null) "New exercise" else "Edit exercise",
            onBack = onClose,
            backIcon = UiIcons.CLOSE,
            backLabel = "Close",
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
                ExerciseIcon(
                    icon,
                    modifier = Modifier.border(2.dp, C.Lime, RoundedCornerShape(30.dp)),
                    tileSize = 104.dp,
                    iconSize = 56.dp,
                    tile = C.Surface,
                    corner = 30.dp,
                    strokeWidth = 1.5f,
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it.take(MAX_EXERCISE_NAME)
                    error = null
                },
                label = { Text("Name") },
                singleLine = true,
                isError = error != null,
                supportingText = {
                    val e = error
                    if (e != null) Text(e) else Text("${name.length} / $MAX_EXERCISE_NAME", color = if (name.length >= MAX_EXERCISE_NAME) C.Orange else C.Muted)
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = C.Lime,
                    focusedLabelColor = C.Lime,
                    cursorColor = C.Lime,
                    unfocusedBorderColor = C.Line,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            // Only what is chosen is listed; "Add" opens the full list (with search and "New…").
            val cats = selectedCats.mapNotNull { id -> categories.find { it.id == id } }
            ChosenSection("Categories", cats.size, "Choose categories", { pickCategories = true }, "No category") {
                for (c in cats) {
                    ChosenRow(c.name, onClick = { pickCategories = true }, clickLabel = "Choose categories") { CategoryDotTile(c.color) }
                }
            }
            val eq = selectedEquipment.mapNotNull { id -> data.equipment.find { it.id == id } }
            ChosenSection("Equipment", eq.size, "Choose equipment", { pickEquipment = true }, "No equipment needed") {
                for (q in eq) {
                    ChosenRow(q.name, onClick = { onEditEquipment(q.id) }, clickLabel = "Edit equipment") {
                        EquipmentIcon(q.icon, tileSize = 34.dp, iconSize = 20.dp)
                    }
                }
            }
            UsesWeightRow(usesWeight) { usesWeight = it }
            Text("Icon", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = C.Muted)
            // A plain (non-lazy) grid so the whole page scrolls together.
            val tiles = buildList<@Composable () -> Unit> {
                if (icon.startsWith("img:")) {
                    add {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .border(2.dp, C.Lime, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            ExerciseIcon(icon, tileSize = 56.dp, corner = 16.dp)
                        }
                    }
                }
                for (def in ExerciseIcons.all.filter { it.key != ExerciseIcons.UNKNOWN }) {
                    add {
                        val selected = icon == def.key
                        Box(
                            Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) C.Lime else C.Surface)
                                .selectable(selected = selected, role = Role.RadioButton, onClick = { icon = def.key })
                                .semantics { contentDescription = def.label },
                            contentAlignment = Alignment.Center,
                        ) {
                            PathIcon(def.path, if (selected) C.OnLime else C.Lime, size = 28.dp, strokeWidth = 1.7f)
                        }
                    }
                }
                add {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, C.Faint, RoundedCornerShape(16.dp))
                            .background(Color.Transparent)
                            .selectable(selected = false, role = Role.Button, onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            })
                            .semantics { contentDescription = "Choose a picture from the gallery" },
                        contentAlignment = Alignment.Center,
                    ) {
                        PathIcon(UiIcons.IMAGE, C.Muted, size = 26.dp, strokeWidth = 1.8f)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (row in tiles.chunked(5)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (tile in row) {
                            Box(Modifier.weight(1f).aspectRatio(1f)) { tile() }
                        }
                        repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp)) {
            BigButton(
                text = if (existing == null) "Save exercise" else "Save changes",
                onClick = { save() },
                icon = UiIcons.CHECK,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (pickCategories) {
        CategoryPickerSheet(data, selectedCats, onDismiss = { pickCategories = false }) {
            selectedCats = it
            pickCategories = false
        }
    }
    if (pickEquipment) {
        EquipmentPickerSheet(data, selectedEquipment, onDismiss = { pickEquipment = false }) {
            selectedEquipment = it
            pickEquipment = false
        }
    }
}
