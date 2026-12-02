package dev.example.osuautoplay

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {
    private val pickMap = 41
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("autoplay", MODE_PRIVATE)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
        }
        status = TextView(this).apply { textSize = 16f; text = "Карта не выбрана" }
        layout.addView(status)
        layout.addView(Button(this).apply {
            text = "1. Выбрать файл .osu"
            setOnClickListener {
                val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "*/*"; addCategory(Intent.CATEGORY_OPENABLE)
                }
                startActivityForResult(i, pickMap)
            }
        })
        layout.addView(Button(this).apply {
            text = "2. Открыть настройки Accessibility"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        layout.addView(Button(this).apply {
            text = "3. Включить AutoPlay"
            setOnClickListener {
                if (!File(filesDir, "selected.osu").exists()) {
                    Toast.makeText(this@MainActivity, "Сначала выбери .osu файл", Toast.LENGTH_LONG).show()
                } else {
                    prefs.edit().putBoolean("armed", true).apply()
                    Toast.makeText(this@MainActivity, "Готово. Открой osu!lazer и запусти карту.", Toast.LENGTH_LONG).show()
                }
            }
        })
        layout.addView(Button(this).apply {
            text = "Остановить AutoPlay"
            setOnClickListener {
                prefs.edit().putBoolean("armed", false).apply()
                Toast.makeText(this@MainActivity, "AutoPlay выключен", Toast.LENGTH_SHORT).show()
            }
        })
        layout.addView(TextView(this).apply {
            text = "\nПрототип: только обычные hit circles. Перед запуском проверь координаты поля и синхронизацию. Не используй в рейтинговой игре."
            textSize = 13f
        })
        setContentView(layout)
        layout.gravity = Gravity.TOP
        if (File(filesDir, "selected.osu").exists()) status.text = "Карта загружена: ${File(filesDir, "selected.osu").name}"
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickMap && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                contentResolver.openInputStream(uri)?.use { input ->
                    File(filesDir, "selected.osu").outputStream().use { output -> input.copyTo(output) }
                }
                status.text = "Карта загружена: ${uri.lastPathSegment ?: "selected.osu"}"
            } catch (e: Exception) {
                Toast.makeText(this, "Не удалось прочитать файл: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
