package dev.example.osuautoplay

import java.io.File

data class CircleHit(val x: Int, val y: Int, val timeMs: Int)

object BeatmapParser {
    // Deliberately limited first prototype: parses standard-mode circles only.
    fun circles(file: File): List<CircleHit> {
        val lines = file.readLines()
        val mode = lines.firstOrNull { it.trim().startsWith("Mode:") }
            ?.substringAfter(":")?.trim()?.toIntOrNull() ?: 0
        require(mode == 0) { "Файл не является osu!standard (Mode:0)." }
        val start = lines.indexOf("[HitObjects]")
        require(start >= 0) { "В файле нет секции [HitObjects]." }
        return lines.drop(start + 1).mapNotNull { line ->
            val p = line.split(',')
            if (p.size < 5) return@mapNotNull null
            val type = p[3].toIntOrNull() ?: return@mapNotNull null
            // Bit 1 = circle. Sliders/spinners are skipped in this prototype.
            if ((type and 1) == 0) return@mapNotNull null
            val x = p[0].toIntOrNull() ?: return@mapNotNull null
            val y = p[1].toIntOrNull() ?: return@mapNotNull null
            val t = p[2].toIntOrNull() ?: return@mapNotNull null
            CircleHit(x, y, t)
        }.sortedBy { it.timeMs }
    }
}
