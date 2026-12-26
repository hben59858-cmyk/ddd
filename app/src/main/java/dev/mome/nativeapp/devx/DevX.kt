package dev.mome.nativeapp.devx

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

private fun Context.devx() = getSharedPreferences("devx", Context.MODE_PRIVATE)

class Watermark(context: Context, attrs: AttributeSet?) : TextView(context, attrs) {
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val p = context.devx()
        visibility = if (p.getBoolean("mark", true)) VISIBLE else GONE
        (layoutParams as? FrameLayout.LayoutParams)?.let {
            it.gravity = Gravity.TOP or if (p.getBoolean("markLeft", false)) Gravity.START else Gravity.END
            layoutParams = it
        }
    }
}

/** Light from 06:00 to 18:00 when auto mode is on; otherwise the manual choice. */
@Composable
fun autoLight(manual: Boolean): Boolean {
    val context = LocalContext.current
    fun now() = if (!context.devx().getBoolean("auto", false)) manual
        else Calendar.getInstance().get(Calendar.HOUR_OF_DAY) in 6..17
    val value by produceState(now(), manual) { while (true) { value = now(); delay(1_000) } }
    return value
}

@Composable
private fun Toggle(label: String, key: String, initial: Boolean) {
    val p = LocalContext.current.devx()
    var on by remember { mutableStateOf(p.getBoolean(key, initial)) }
    Row {
        Text(label, Modifier.weight(1f).padding(top = 12.dp))
        Switch(on, { on = it; p.edit().putBoolean(key, it).apply() })
    }
}

@Composable
fun DevXSettings() {
    Toggle("Auto Day/Night", "auto", false)
    Toggle("From Dev Studio watermark", "mark", true)
    Toggle("Watermark ડાબી બાજુ", "markLeft", false)
}

/** Comments and ratings are stored on this device only. */
@Composable
fun Community(title: String) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val p = context.devx()
    val key = "c:$title"
    var list by remember(title) {
        val a = runCatching { JSONArray(p.getString(key, "[]")) }.getOrDefault(JSONArray())
        mutableStateOf(List(a.length()) { a.getJSONObject(it).let { o -> o.getString("t") to o.getInt("l") } })
    }
    fun save(next: List<Pair<String, Int>>) {
        list = next
        val a = JSONArray()
        next.forEach { a.put(JSONObject().put("t", it.first).put("l", it.second)) }
        p.edit().putString(key, a.toString()).apply()
    }
    var text by remember(title) { mutableStateOf("") }
    var top by remember { mutableStateOf(false) }
    var rating by remember(title) { mutableStateOf(p.getString("r:$title", "").orEmpty()) }
    var cta by remember { mutableStateOf(p.getBoolean("cta", true)) }
    Column {
        if (cta) Row {
            TextButton({ uri.openUri("https://youtube.com/@fromdevstudio") }) { Text("YouTube પર Subscribe કરો") }
            TextButton({ cta = false; p.edit().putBoolean("cta", false).apply() }) { Text("✕") }
        }
        Row {
            listOf("ઉપયોગી", "ઠીક નથી").forEach { r ->
                TextButton({ rating = r; p.edit().putString("r:$title", r).apply() }) {
                    Text(if (rating == r) "✓ $r" else r)
                }
            }
        }
        OutlinedTextField(text, { text = it.take(500) }, Modifier.fillMaxWidth(), label = { Text("Comment") })
        Row {
            TextButton({ save(list + (text.trim() to 0)); text = "" }, enabled = text.isNotBlank()) { Text("Post") }
            TextButton({ top = !top }) { Text(if (top) "Sort: likes" else "Sort: newest") }
        }
        val shown = list.withIndex().toList().let { l -> if (top) l.sortedByDescending { it.value.second } else l.reversed() }
        shown.forEach { (i, c) ->
            Text(c.first, color = Color.White)
            TextButton({ save(list.toMutableList().also { it[i] = c.first to c.second + 1 }) }) { Text("👍 ${c.second}") }
        }
    }
}
