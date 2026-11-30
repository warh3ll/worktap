package io.github.warh3ll.workoutpad.data

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Holds the workout list, persists it to SharedPreferences as JSON after every change. */
class WorkoutViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("workoutpad", Context.MODE_PRIVATE)

    var workouts by mutableStateOf(load())
        private set

    /** "Current time" used for colouring; refreshed on resume and once a minute. */
    var now by mutableLongStateOf(System.currentTimeMillis())
        private set

    fun refreshNow() {
        now = System.currentTimeMillis()
    }

    /** Mark a workout as done right now. */
    fun log(id: String) {
        val t = System.currentTimeMillis()
        now = t
        change { list -> list.map { if (it.id == id) it.copy(lastDone = t) else it } }
    }

    /** Set a workout's last-done time back to [lastDone] (used by Undo). */
    fun restore(id: String, lastDone: Long?) {
        change { list -> list.map { if (it.id == id) it.copy(lastDone = lastDone) else it } }
    }

    fun add(name: String, icon: String, color: String) {
        val w = Workout(id = UUID.randomUUID().toString(), name = name.trim(), icon = icon, color = color)
        change { it + w }
    }

    fun update(id: String, name: String, icon: String, color: String) {
        change { list ->
            list.map { if (it.id == id) it.copy(name = name.trim(), icon = icon, color = color) else it }
        }
    }

    fun delete(id: String) {
        change { list -> list.filterNot { it.id == id } }
    }

    /** Move the workout at grid position [from] to position [to], shifting the ones between. */
    fun moveTo(from: Int, to: Int) {
        change { it.moved(from, to) }
    }

    private fun change(block: (List<Workout>) -> List<Workout>) {
        workouts = block(workouts)
        save()
    }

    private fun save() {
        val arr = JSONArray()
        workouts.forEach { w ->
            arr.put(
                JSONObject()
                    .put("id", w.id)
                    .put("name", w.name)
                    .put("icon", w.icon)
                    .put("color", w.color)
                    .put("lastDone", w.lastDone ?: JSONObject.NULL),
            )
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private fun load(): List<Workout> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Workout(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    icon = o.optString("icon", "barbell"),
                    color = o.optString("color", Palette.DEFAULT),
                    lastDone = if (o.isNull("lastDone")) null else o.getLong("lastDone"),
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private companion object {
        const val KEY = "workouts"
    }
}

/** This list with the item at [from] moved to [to]; unchanged if either is out of range. */
internal fun <T> List<T>.moved(from: Int, to: Int): List<T> {
    if (from !in indices || to !in indices || from == to) return this
    val m = toMutableList()
    m.add(to, m.removeAt(from))
    return m
}
