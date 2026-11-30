package io.github.warh3ll.workoutpad

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.github.warh3ll.workoutpad.data.WorkoutViewModel
import io.github.warh3ll.workoutpad.ui.HomeScreen
import io.github.warh3ll.workoutpad.ui.WorkoutPadTheme

class MainActivity : ComponentActivity() {
    private val vm: WorkoutViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // App is always dark, so force light system-bar icons regardless of the phone's theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            WorkoutPadTheme {
                HomeScreen(vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshNow()
    }
}
