package texteditor.data.registry

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Color
import android.util.Log
import io.github.rosemoe.sora.langs.textmate.registry.model.ThemeModel
import org.eclipse.tm4e.core.registry.IThemeSource
import org.json.JSONArray
import org.json.JSONObject
import texteditor.data.EditorAssets
import io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry as TextMateThemeRegistry

object ThemeRegistry {
    private const val TAG = "ThemeManager"
    private const val THEMES_DIR = "themes"
    private const val THEME_EXTENSION = ".json"
    const val DARK_THEME_ID = "default"
    const val LIGHT_THEME_ID = "light"
    const val OLED_THEME_ID = "oled"

    data class ThemeInfo(
        val id: String,
        val displayName: String,
        val isDark: Boolean,
        val colors: Map<String, Int>,
    )

    var availableThemes: List<ThemeInfo> = emptyList()
        private set

    @Volatile
    private var initialized = false

    val isInitialized: Boolean
        get() = initialized

    fun initialize(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            EditorAssets.ensure(context)

            val assets = context.assets
            val ids =
                assets.list(THEMES_DIR)
                    ?.filter { it.endsWith(THEME_EXTENSION) }
                    ?.map { it.removeSuffix(THEME_EXTENSION) }
                    ?.sortedWith(compareBy({ it != DARK_THEME_ID }, { it }))
                    .orEmpty()

            val loaded = mutableListOf<ThemeInfo>()
            ids.forEach { id ->
                try {
                    val info = load(assets, id, isCurrent = loaded.isEmpty())
                    loaded += info
                    Log.d(TAG, "Loaded ${info.id}: ${info.displayName} dark=${info.isDark}")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to load $THEMES_DIR/$id$THEME_EXTENSION", e)
                }
            }
            availableThemes = loaded
            initialized = true
        }
    }

    fun find(id: String): ThemeInfo? = availableThemes.firstOrNull { it.id == id }
    fun setTheme(id: String): Boolean = TextMateThemeRegistry.getInstance().setTheme(id)
    fun isDark(id: String): Boolean = find(id)?.isDark ?: (id != LIGHT_THEME_ID)
    fun displayName(id: String): String = find(id)?.displayName ?: id
    private fun load(assets: AssetManager, id: String, isCurrent: Boolean): ThemeInfo {
        val theme = readTheme(assets, id)
        val colors = readColors(theme)
        val dark = isDarkTheme(theme, colors)
        val model =
            ThemeModel(
                IThemeSource.fromString(IThemeSource.ContentType.JSON, theme.toString()),
                id,
            ).apply {
                isDark = dark
            }
        TextMateThemeRegistry.getInstance().loadTheme(model, isCurrent)
        return ThemeInfo(
            id = id,
            displayName = theme.optString("name").ifBlank { id },
            isDark = dark,
            colors = colors,
        )
    }

    private fun readTheme(
        assets: AssetManager,
        id: String,
        seen: MutableSet<String> = mutableSetOf(),
    ): JSONObject {
        require(seen.add(id)) { "Circular theme include at $id" }
        val path = "$THEMES_DIR/$id$THEME_EXTENSION"
        val text = assets.open(path).bufferedReader().use { it.readText() }
        val theme = JSONObject(stripCommentsAndTrailingCommas(text))
        val include = theme.optString("include").takeIf { it.isNotBlank() } ?: return theme
        val includedId = include.substringAfterLast('/').removeSuffix(THEME_EXTENSION)
        return mergeThemes(readTheme(assets, includedId, seen), theme)
    }

    private fun mergeThemes(base: JSONObject, overlay: JSONObject): JSONObject {
        val merged = JSONObject(base.toString())
        overlay.keys().forEach { key ->
            val value = overlay.opt(key)
            when {
                value is JSONObject -> {
                    val target = JSONObject(merged.optJSONObject(key)?.toString() ?: "{}")
                    value.keys().forEach { name -> target.put(name, value.opt(name)) }
                    merged.put(key, target)
                }

                value is JSONArray && merged.optJSONArray(key) != null -> {
                    val target = JSONArray(merged.optJSONArray(key)!!.toString())
                    for (index in 0 until value.length()) target.put(value.opt(index))
                    merged.put(key, target)
                }

                else -> merged.put(key, value)
            }
        }
        return merged
    }

    private fun stripCommentsAndTrailingCommas(text: String): String {
        val out = StringBuilder(text.length)
        var i = 0
        var inString = false
        while (i < text.length) {
            val c = text[i]
            when {
                inString -> {
                    out.append(c)
                    if (c == '\\' && i + 1 < text.length) {
                        out.append(text[i + 1])
                        i += 2
                    } else {
                        if (c == '"') inString = false
                        i++
                    }
                }

                c == '"' -> {
                    out.append(c)
                    inString = true
                    i++
                }

                c == '/' && text.getOrNull(i + 1) == '/' ->
                    i = text.indexOf('\n', i).takeIf { it >= 0 } ?: text.length

                c == '/' && text.getOrNull(i + 1) == '*' ->
                    i = (text.indexOf("*/", i + 2).takeIf { it >= 0 } ?: text.length - 2) + 2

                c == ',' -> {
                    val following = text.getOrNull(skipTrivia(text, i + 1))
                    if (following != '}' && following != ']') out.append(c)
                    i++
                }

                else -> {
                    out.append(c)
                    i++
                }
            }
        }
        return out.toString()
    }

    private fun skipTrivia(text: String, from: Int): Int {
        var i = from
        while (i < text.length) {
            i =
                when {
                    text[i].isWhitespace() -> i + 1
                    text[i] == '/' && text.getOrNull(i + 1) == '/' ->
                        (text.indexOf('\n', i).takeIf { it >= 0 } ?: text.length) + 1

                    text[i] == '/' && text.getOrNull(i + 1) == '*' ->
                        (text.indexOf("*/", i + 2).takeIf { it >= 0 } ?: text.length - 2) + 2

                    else -> return i
                }
        }
        return i
    }

    private fun readColors(theme: JSONObject): Map<String, Int> {
        val colors = mutableMapOf<String, Int>()
        theme.optJSONObject("colors")?.let { table ->
            table.keys().forEach { key ->
                parseColor(table.optString(key))?.let { colors[key] = it }
            }
        }
        theme.optJSONArray("settings")?.optJSONObject(0)?.optJSONObject("settings")?.let { base ->
            listOf(
                "editor.background" to "background",
                "editor.foreground" to "foreground",
                "editor.lineHighlightBackground" to "lineHighlight",
                "editor.selectionBackground" to "selection",
            ).forEach { (key, source) ->
                if (key !in colors) parseColor(base.optString(source))?.let { colors[key] = it }
            }
        }
        return colors
    }

    private fun isDarkTheme(theme: JSONObject, colors: Map<String, Int>): Boolean {
        when (theme.optString("type").lowercase()) {
            "light" -> return false
            "dark" -> return true
        }
        val background = colors["editor.background"] ?: return true
        val luminance =
            (0.299 * Color.red(background) + 0.587 * Color.green(background) +
                0.114 * Color.blue(background)) / 255
        return luminance < 0.5
    }

    private fun parseColor(value: String): Int? {
        val hex = value.removePrefix("#").trim()
        return when (hex.length) {
            6 -> runCatching { hex.toLong(16).toInt() or 0xFF000000.toInt() }.getOrNull()
            8 -> runCatching {
                val rgb = hex.take(6).toLong(16).toInt()
                val alpha = hex.takeLast(2).toInt(16)
                rgb or (alpha shl 24)
            }.getOrNull()

            3, 4 -> parseColor(hex.map { "$it$it" }.joinToString(""))
            else -> null
        }
    }
}
