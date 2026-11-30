package io.github.warh3ll.workoutpad.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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

@Composable
fun HomeScreen(vm: WorkoutViewModel, onEdit: () -> Unit) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    // Keep colours current if the app stays open across midnight / for hours.
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            vm.refreshNow()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {
            ScreenHeader(
                title = "Workouts",
                trailing = {
                    IconButton(onClick = onEdit) {
                        Icon(AppIcons.PencilSimple.vector, contentDescription = "Edit workouts")
                    }
                },
            )

            if (vm.workouts.isEmpty()) {
                EmptyState(onEdit)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(vm.workouts, key = { it.id }) { w ->
                        WorkoutTile(w, vm.now) {
                            val previous = w.lastDone
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            vm.log(w.id)
                            scope.launch {
                                snackbar.currentSnackbarData?.dismiss()
                                val result = snackbar.showSnackbar(
                                    message = "Logged ${w.name}",
                                    actionLabel = "Undo",
                                )
                                if (result == SnackbarResult.ActionPerformed) vm.restore(w.id, previous)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutTile(workout: Workout, now: Long, onClick: () -> Unit) {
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
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(shape)
            .background(background)
            .border(1.dp, AppColors.Outline, shape)
            .clickable(onClick = onClick)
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

@Composable
private fun EmptyState(onEdit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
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
        Text("Add a few and tap them when you've trained.", color = AppColors.TextDim, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onEdit) { Text("Add workouts") }
    }
}

/** Simple top row used by both screens (avoids the experimental TopAppBar API). */
@Composable
fun ScreenHeader(
    title: String,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) leading() else Spacer(Modifier.size(8.dp))
        Text(
            text = title,
            color = AppColors.Text,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}
