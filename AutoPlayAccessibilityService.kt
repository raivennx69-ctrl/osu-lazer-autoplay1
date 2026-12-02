package dev.example.osuautoplay

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import java.io.File

class AutoPlayAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var runToken = 0

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val prefs = getSharedPreferences("autoplay", MODE_PRIVATE)
        if (!prefs.getBoolean("armed", false) || running) return
        if (event.packageName?.toString() != "sh.ppy.osulazer") return

        val map = File(filesDir, "selected.osu")
        if (!map.exists()) return
        val hits = try { BeatmapParser.circles(map) } catch (e: Exception) {
            Toast.makeText(this, "Beatmap error: ${e.message}", Toast.LENGTH_LONG).show()
            return
        }
        if (hits.isEmpty()) return

        running = true
        val token = ++runToken
        // The game window event is only an approximate start signal.
        // Adjust this delay manually if the map audio starts earlier/later.
        val startDelayMs = 3000L
        val display = resources.displayMetrics
        val width = display.widthPixels.toFloat()
        val height = display.heightPixels.toFloat()

        // Approximate 4:3 playfield centered on screen. This is a starter
        // mapping, not a universal osu!lazer layout calibration.
        val fieldW = minOf(width, height * 4f / 3f)
        val fieldH = fieldW * 3f / 4f
        val left = (width - fieldW) / 2f
        val top = (height - fieldH) / 2f

        val firstTime = hits.first().timeMs.toLong()
        hits.forEach { hit ->
            val due = startDelayMs + (hit.timeMs - firstTime)
            handler.postDelayed({
                if (token != runToken ||
                    !getSharedPreferences("autoplay", MODE_PRIVATE).getBoolean("armed", false)) return@postDelayed
                val x = left + (hit.x / 512f) * fieldW
                val y = top + (hit.y / 384f) * fieldH
                tap(x, y)
            }, due)
        }
        handler.postDelayed({
            if (token == runToken) {
                running = false
                prefs.edit().putBoolean("armed", false).apply()
            }
        }, startDelayMs + (hits.last().timeMs - firstTime) + 1000L)
    }

    private fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 45)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    override fun onInterrupt() {
        runToken++
        running = false
        handler.removeCallbacksAndMessages(null)
    }
}
