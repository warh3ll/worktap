package io.github.warh3ll.workoutpad.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.warh3ll.workoutpad.data.Heat
import io.github.warh3ll.workoutpad.data.Palette
import io.github.warh3ll.workoutpad.data.Workout
import io.github.warh3ll.workoutpad.data.WorkoutViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

/** How long the "Logged ... Undo" bar stays on screen. */
private const val UNDO_VISIBLE_MS = 2500L

private val GRID_SIDE_PADDING = 16.dp
private val GRID_GAP = 12.dp

/**
 * The workout grid, with no chrome. Tap a tile to log it. Long-press the background to add a
 * workout. Long-press a tile to start reordering: the tiles wiggle, a drag moves one, a tap opens
 * its edit dialog, and back / a tap on the background finishes.
 */
@Composable
fun HomeScreen(vm: WorkoutViewModel) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var reordering by rememberSaveable { mutableStateOf(false) }
    var draft by remember { mutableStateOf<WorkoutDraft?>(null) }
    val gridState = rememberLazyGridState()
    val reorderState = rememberReorderableLazyGridState(gridState) { from, to ->
        vm.moveTo(from.index, to.index)
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    BackHandler(enabled = reordering) { reordering = false }
    // Nothing left to reorder after deleting the last workout.
    LaunchedEffect(vm.workouts.isEmpty()) {
        if (vm.workouts.isEmpty()) reordering = false
    }

    // Keep colours current if the app stays open across midnight / for hours.
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            vm.refreshNow()
        }
    }

    fun log(w: Workout) {
        val previous = w.lastDone
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        vm.log(w.id)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            // Snackbars with an action stay up until dismissed, so close this one ourselves.
            val autoDismiss = launch {
                delay(UNDO_VISIBLE_MS)
                snackbar.currentSnackbarData?.dismiss()
            }
            val result = snackbar.showSnackbar(message = "Logged ${w.name}", actionLabel = "Undo")
            autoDismiss.cancel()
            if (result == SnackbarResult.ActionPerformed) vm.restore(w.id, previous)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {
            if (reordering) {
                Text(
                    "Drag to move, tap to edit. Tap the background when you're done.",
                    color = AppColors.TextDim,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                )
            }

            if (vm.workouts.isEmpty()) {
                EmptyState(Modifier.addOnLongPress(haptic) { draft = WorkoutDraft.new() })
            } else {
                // Room to scroll one extra, empty row below the last tile, so there is always
                // background to long-press on, however many workouts there are.
                val tileSize = (LocalConfiguration.current.screenWidthDp.dp - GRID_SIDE_PADDING * 2 - GRID_GAP * 2) / 3
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    state = gridState,
                    // Only presses that miss every tile reach here: a tap ends reordering,
                    // a long-press on the background opens the add dialog.
                    modifier = Modifier.fillMaxSize().pointerInput(reordering) {
                        detectTapGestures(
                            onTap = { if (reordering) reordering = false },
                            onLongPress = {
                                if (!reordering) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    draft = WorkoutDraft.new()
                                }
                            },
                        )
                    },
                    contentPadding = PaddingValues(
                        start = GRID_SIDE_PADDING,
                        end = GRID_SIDE_PADDING,
                        top = 12.dp,
                        bottom = tileSize + GRID_GAP + 24.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(GRID_GAP),
                    verticalArrangement = Arrangement.spacedBy(GRID_GAP),
                ) {
                    items(vm.workouts, key = { it.id }) { w ->
                        ReorderableItem(reorderState, key = w.id) { isDragging ->
                            WorkoutTile(
                                workout = w,
                                now = vm.now,
                                reordering = reordering,
                                dragging = isDragging,
                                dragHandle = if (reordering) {
                                    Modifier.draggableHandle(
                                        onDragStarted = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                                    )
                                } else {
                                    Modifier
                                },
                                onClick = { if (reordering) draft = WorkoutDraft.of(w) else log(w) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    reordering = true
                                },
                            )
                        }
                    }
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WorkoutTile(
    workout: Workout,
    now: Long,
    reordering: Boolean,
    dragging: Boolean,
    dragHandle: Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val fraction = Heat.fraction(workout.lastDone, now)
    val tileArgb = Heat.colorArgb(Palette.swatch(workout.color).argb, fraction)
    val background by animateColorAsState(
        targetValue = Color(tileArgb),
        animationSpec = tween(400),
        label = "tileColor",
    )
    val content by animateColorAsState(
        targetValue = contentColorOn(tileArgb).copy(alpha = 1f - 0.35f * fraction),
        animationSpec = tween(400),
        label = "tileContent",
    )
    val rotation = if (reordering && !dragging) wiggle(workout.id) else 0f
    val scale by animateFloatAsState(if (dragging) 1.08f else 1f, label = "lift")
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = dragHandle
            .graphicsLayer {
                rotationZ = rotation
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(shape)
            .background(background)
            .border(1.dp, AppColors.Outline, shape)
            .combinedClickable(
                onClick = onClick,
                // While reordering a held finger is a drag, so a long-press means nothing then.
                onLongClick = if (reordering) null else onLongClick,
            )
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(
                imageVector = AppIcons.workoutIcon(workout.icon).vector,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = workout.name,
                color = content,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = Heat.label(workout.lastDone, now),
                color = content.copy(alpha = content.alpha * 0.7f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * A small back-and-forth rotation in degrees. Each tile gets a slightly different speed and
 * starting point from its id, so the grid wiggles loosely rather than in lockstep.
 */
@Composable
private fun wiggle(id: String): Float {
    val seed = id.hashCode()
    val periodMs = 120 + seed.mod(5) * 12
    val transition = rememberInfiniteTransition(label = "wiggle")
    val angle by transition.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(seed.mod(periodMs), StartOffsetType.FastForward),
        ),
        label = "wiggleAngle",
    )
    return angle
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = AppIcons.workoutIcon("barbell").vector,
            contentDescription = null,
            tint = AppColors.TextDim,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text("No workouts yet", color = AppColors.Text, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            "Long-press anywhere to add one. Tap a tile when you've trained; long-press a tile to move or edit it.",
            color = AppColors.TextDim,
            textAlign = TextAlign.Center,
        )
    }
}

/** Long-press (anywhere on this element) runs [onLongPress] with a haptic tick. */
private fun Modifier.addOnLongPress(haptic: HapticFeedback, onLongPress: () -> Unit): Modifier =
    pointerInput(Unit) {
        detectTapGestures(onLongPress = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongPress()
        })
    }
