package io.github.warh3ll.workoutpad.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.warh3ll.workoutpad.data.Palette
import io.github.warh3ll.workoutpad.data.Workout
import io.github.warh3ll.workoutpad.data.WorkoutViewModel

/** What the add/edit dialog is currently editing. [id] is null for a new workout. */
private data class Draft(val id: String?, val name: String, val icon: String, val color: String)

@Composable
fun EditScreen(vm: WorkoutViewModel, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    var draft by remember { mutableStateOf<Draft?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { draft = Draft(null, "", "barbell", Palette.DEFAULT) },
                containerColor = AppColors.Blue,
                contentColor = Color.White,
            ) {
                Icon(AppIcons.Plus.vector, contentDescription = "Add workout", modifier = Modifier.size(24.dp))
            }
        },
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {
            ScreenHeader(
                title = "Edit workouts",
                leading = {
                    IconButton(onClick = onBack) {
                        Icon(AppIcons.ArrowLeft.vector, contentDescription = "Back")
                    }
                },
            )
            if (vm.workouts.isEmpty()) {
                Text(
                    "Tap + to add your first workout.",
                    color = AppColors.TextDim,
                    modifier = Modifier.padding(24.dp),
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(vm.workouts, key = { it.id }) { w ->
                    WorkoutRow(
                        workout = w,
                        canMoveUp = w.id != vm.workouts.first().id,
                        canMoveDown = w.id != vm.workouts.last().id,
                        onMove = { delta -> vm.move(w.id, delta) },
                        onClick = { draft = Draft(w.id, w.name, w.icon, w.color) },
                    )
                }
            }
        }
    }

    draft?.let { d ->
        WorkoutDialog(
            initial = d,
            onDismiss = { draft = null },
            onSave = { name, icon, color ->
                if (d.id == null) vm.add(name, icon, color) else vm.update(d.id, name, icon, color)
                draft = null
            },
            onDelete = {
                d.id?.let { vm.delete(it) }
                draft = null
            },
        )
    }
}

@Composable
private fun WorkoutRow(
    workout: Workout,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMove: (Int) -> Unit,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Outline, shape)
            .clickable(onClick = onClick)
            .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = AppIcons.workoutIcon(workout.icon).vector,
            contentDescription = null,
            tint = Color(Palette.swatch(workout.color).argb),
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = workout.name,
            color = AppColors.Text,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
        )
        IconButton(onClick = { onMove(-1) }, enabled = canMoveUp) {
            Icon(
                AppIcons.ArrowUp.vector,
                contentDescription = "Move up",
                tint = if (canMoveUp) AppColors.TextDim else AppColors.Outline,
                modifier = Modifier.size(20.dp),
            )
        }
        IconButton(onClick = { onMove(1) }, enabled = canMoveDown) {
            Icon(
                AppIcons.ArrowDown.vector,
                contentDescription = "Move down",
                tint = if (canMoveDown) AppColors.TextDim else AppColors.Outline,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** Icons that fit a workout name, best first. */
private fun suggestIcons(name: String): List<AppIcon> =
    IconSearch.suggest(AppIcons.workout, name, AppIcon::labelWords, AppIcon::searchWords)

@Composable
private fun WorkoutDialog(
    initial: Draft,
    onDismiss: () -> Unit,
    onSave: (name: String, icon: String, color: String) -> Unit,
    onDelete: () -> Unit,
) {
    val isNew = initial.id == null
    var name by remember { mutableStateOf(initial.name) }
    var icon by remember { mutableStateOf(initial.icon) }
    var color by remember { mutableStateOf(initial.color) }
    // For a new workout the icon follows the best suggestion for the name until one is tapped.
    var iconChosen by remember { mutableStateOf(!isNew) }
    var confirmDelete by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val suggestions = remember(name) { suggestIcons(name) }
    val matches = remember(query) {
        IconSearch.filter(AppIcons.workout, query, AppIcon::labelWords, AppIcon::searchWords)
    }
    val gridState = rememberLazyGridState()
    // New results start at the top instead of wherever the previous list was scrolled to.
    LaunchedEffect(query) { gridState.scrollToItem(0) }
    val focusManager = LocalFocusManager.current
    val canSave = name.isNotBlank()
    val swatch = Palette.swatch(color)
    val pickIcon = { key: String ->
        icon = key
        iconChosen = true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Surface,
        title = { Text(if (isNew) "New workout" else "Edit workout", color = AppColors.Text) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (!iconChosen) icon = suggestIcons(it).firstOrNull()?.key ?: initial.icon
                    },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (canSave) onSave(name, icon, color) }),
                )
                if (suggestions.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    SectionLabel("Suggested")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        suggestions.forEach { option ->
                            IconChoice(option, option.key == icon, swatch.argb) { pickIcon(option.key) }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                SectionLabel("Colour: ${swatch.name}")
                ColorPicker(selected = color, onPick = { color = it })
                Spacer(Modifier.height(16.dp))
                SectionLabel("Icon: ${AppIcons.workoutIcon(icon).label}")
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search icons") },
                    leadingIcon = {
                        Icon(AppIcons.MagnifyingGlass.vector, contentDescription = null, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(AppIcons.XCircle.vector, contentDescription = "Clear search", modifier = Modifier.size(20.dp))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                )
                Spacer(Modifier.height(8.dp))
                if (matches.isEmpty()) {
                    Text(
                        "No icons match \"${query.trim()}\"",
                        color = AppColors.TextDim,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(48.dp),
                    state = gridState,
                    modifier = Modifier.heightIn(max = 200.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(matches, key = { it.key }) { option ->
                        IconChoice(option, option.key == icon, swatch.argb) { pickIcon(option.key) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, icon, color) }, enabled = canSave) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (!isNew) {
                    TextButton(onClick = { confirmDelete = true }) {
                        Text("Delete", color = AppColors.Danger)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = AppColors.Surface,
            title = { Text("Delete \"${initial.name}\"?", color = AppColors.Text) },
            text = { Text("This also forgets when you last did it.", color = AppColors.TextDim) },
            confirmButton = {
                TextButton(onClick = onDelete) { Text("Delete", color = AppColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = AppColors.TextDim, fontSize = 13.sp)
    Spacer(Modifier.height(8.dp))
}

/** One tappable icon. The selected one shows in the workout's colour, as on its tile. */
@Composable
private fun IconChoice(option: AppIcon, selected: Boolean, colorArgb: Int, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(if (selected) Color(colorArgb) else AppColors.SurfaceHigh)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = option.vector,
            contentDescription = option.label,
            tint = if (selected) contentColorOn(colorArgb) else AppColors.TextDim,
            modifier = Modifier.size(28.dp),
        )
    }
}

/** The 16 [Palette] colours as two rows of circles that share the dialog's width. */
@Composable
private fun ColorPicker(selected: String, onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Palette.all.chunked(8).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { swatch ->
                    val isSelected = swatch.key == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(Color(swatch.argb))
                            .clickable { onPick(swatch.key) }
                            .semantics {
                                contentDescription = swatch.name
                                this.selected = isSelected
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(contentColorOn(swatch.argb)),
                            )
                        }
                    }
                }
            }
        }
    }
}
