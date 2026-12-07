package texteditor.data.registry

import android.content.Context
import android.graphics.Color
import android.util.Log
import io.github.rosemoe.sora.langs.textmate.registry.model.ThemeModel
import org.eclipse.tm4e.core.registry.IThemeSource
import org.json.JSONObject
import texteditor.data.EditorAssets
import io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry as TextMateThemeRegistry

object ThemeRegistry {
    private const val TAG = "ThemeManager"
    const val DARK_THEME_ID = "default"
    const val LIGHT_THEME_ID = "light"

    private val THEME_FILES = listOf(
        DARK_THEME_ID to "themes/default.json",
        LIGHT_THEME_ID to "themes/light.json",
    )

    data class ThemeInfo(
        val id: String,
        val displayName: String,
        val isDark: Boolean,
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

            val loaded = mutableListOf<ThemeInfo>()
            THEME_FILES.forEach { (id, path) ->
                try {
                    val json = JSONObject(
                        context.assets.open(path).bufferedReader().use { it.readText() }
                    )
                    val dark = isDarkTheme(json)
                    val model =
                        ThemeModel(
                            IThemeSource.fromInputStream(context.assets.open(path), path, null),
                            id,
                        ).apply {
                            isDark = dark
                        }
                    TextMateThemeRegistry.getInstance().loadTheme(model, loaded.isEmpty())
                    loaded += ThemeInfo(
                        id = id,
                        displayName = json.optString("name").ifBlank { id },
                        isDark = dark,
                    )
                    Log.d(TAG, "Loaded $id name=${json.optString("name")} dark=$dark")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to load theme $path", e)
                }
            }
            availableThemes = loaded
            initialized = true
        }
    }

    fun setTheme(id: String): Boolean = TextMateThemeRegistry.getInstance().setTheme(id)

    /** The editor theme that goes with [darkTheme]; light and dark each ship their own. */
    fun idFor(darkTheme: Boolean): String = if (darkTheme) DARK_THEME_ID else LIGHT_THEME_ID

    private fun isDarkTheme(theme: JSONObject): Boolean {
        when (theme.optString("type").lowercase()) {
            "light" -> return false
            "dark" -> return true
        }
        val background =
            theme.optJSONObject("colors")?.optString("editor.background")
                ?: theme.optJSONArray("settings")
                    ?.optJSONObject(0)
                    ?.optJSONObject("settings")
                    ?.optString("background")
        val color = background?.let(::parseColor) ?: return true
        val luminance =
            (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255
        return luminance < 0.5
    }

    private fun parseColor(value: String): Int? {
        val hex = value.removePrefix("#")
        val rgb =
            when (hex.length) {
                6, 8 -> hex.takeLast(6)
                3 -> hex.map { "$it$it" }.joinToString("")
                else -> return null
            }
        return runCatching { rgb.toLong(16).toInt() or 0xFF000000.toInt() }.getOrNull()
    }
}
