package com.example

import android.content.Context
import android.content.SharedPreferences

data class WidgetConfig(
    val theme: String = "neon", // neon, minimal, led, glass, analog
    val backgroundColor: String = "#33000000",
    val borderColor: String = "#8800FFFF",
    val borderWidth: Float = 1.0f,
    val cornerRadius: Float = 16.0f,
    val textColor: String = "#00FFFF", // Cyan neon
    val glowColor: String = "#00FFFF",
    val glowRadius: Float = 12.0f,
    val use24Hour: Boolean = true,
    val showDate: Boolean = true,
    val dateFormat: String = "EEE, d MMM", // Pattern formatting
    val dateColor: String = "#CCFFFFFF",
    val showBattery: Boolean = true,
    val showAlarm: Boolean = false,
    val customLabel: String = "",
    val clickAction: String = "OPEN_APP" // OPEN_APP, OPEN_ALARM, OPEN_CALENDAR
) {
    companion object {
        private const val PREFS_NAME = "chrono_widget_prefs"

        fun getPreset(presetName: String): WidgetConfig {
            return when (presetName.lowercase()) {
                "minimal" -> WidgetConfig(
                    theme = "minimal",
                    backgroundColor = "#1E1E1E",
                    borderColor = "#00000000",
                    borderWidth = 0.0f,
                    cornerRadius = 24.0f,
                    textColor = "#FFFFFF",
                    glowColor = "#FFFFFF",
                    glowRadius = 0.0f,
                    use24Hour = true,
                    showDate = true,
                    dateFormat = "EEEE, d 'de' MMMM",
                    dateColor = "#88FFFFFF",
                    showBattery = true,
                    showAlarm = true,
                    customLabel = "",
                    clickAction = "OPEN_APP"
                )
                "led" -> WidgetConfig(
                    theme = "led",
                    backgroundColor = "#000000",
                    borderColor = "#333333",
                    borderWidth = 2.0f,
                    cornerRadius = 8.0f,
                    textColor = "#FF3B30", // Retro Red
                    glowColor = "#FF3B30",
                    glowRadius = 8.0f,
                    use24Hour = true,
                    showDate = true,
                    dateFormat = "yyyy-MM-dd EEE",
                    dateColor = "#A0FF3B30",
                    showBattery = false,
                    showAlarm = true,
                    customLabel = "VINTAGE CO.",
                    clickAction = "OPEN_ALARM"
                )
                "glass" -> WidgetConfig(
                    theme = "glass",
                    backgroundColor = "#22FFFFFF", // Translucent frosted white
                    borderColor = "#88FFFFFF",
                    borderWidth = 1.5f,
                    cornerRadius = 20.0f,
                    textColor = "#FFFFFF",
                    glowColor = "#FFFFFF",
                    glowRadius = 4.0f,
                    use24Hour = false,
                    showDate = true,
                    dateFormat = "EEE, MMM d",
                    dateColor = "#DDFFFFFF",
                    showBattery = true,
                    showAlarm = false,
                    customLabel = "Chrono Glass",
                    clickAction = "OPEN_CALENDAR"
                )
                "analog" -> WidgetConfig(
                    theme = "analog",
                    backgroundColor = "#121214",
                    borderColor = "#FF9500", // Metallic gold border
                    borderWidth = 1.5f,
                    cornerRadius = 30.0f,
                    textColor = "#FFFFFF",
                    glowColor = "#FF9500",
                    glowRadius = 1.0f,
                    use24Hour = true,
                    showDate = true,
                    dateFormat = "d 'de' MMMM",
                    dateColor = "#8E8E93",
                    showBattery = true,
                    showAlarm = false,
                    customLabel = "ANALOGIQUE",
                    clickAction = "OPEN_APP"
                )
                else -> WidgetConfig() // "neon" is default
            }
        }

        fun loadFromPrefs(context: Context, widgetId: Int? = null): WidgetConfig {
            val keySuffix = if (widgetId != null) "_$widgetId" else ""
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            
            // We read default config values, fallback if not set based on suffix
            val defaultTheme = prefs.getString("theme", "neon") ?: "neon"
            
            // Load values, using the widgetId key suffix if provided, or the global keys
            return WidgetConfig(
                theme = prefs.getString("theme$keySuffix", defaultTheme) ?: defaultTheme,
                backgroundColor = prefs.getString("backgroundColor$keySuffix", prefs.getString("backgroundColor", "#33000000") ?: "#33000000") ?: "#33000000",
                borderColor = prefs.getString("borderColor$keySuffix", prefs.getString("borderColor", "#8800FFFF") ?: "#8800FFFF") ?: "#8800FFFF",
                borderWidth = prefs.getFloat("borderWidth$keySuffix", prefs.getFloat("borderWidth", 1.0f)),
                cornerRadius = prefs.getFloat("cornerRadius$keySuffix", prefs.getFloat("cornerRadius", 16.0f)),
                textColor = prefs.getString("textColor$keySuffix", prefs.getString("textColor", "#00FFFF") ?: "#00FFFF") ?: "#00FFFF",
                glowColor = prefs.getString("glowColor$keySuffix", prefs.getString("glowColor", "#00FFFF") ?: "#00FFFF") ?: "#00FFFF",
                glowRadius = prefs.getFloat("glowRadius$keySuffix", prefs.getFloat("glowRadius", 12.0f)),
                use24Hour = prefs.getBoolean("use24Hour$keySuffix", prefs.getBoolean("use24Hour", true)),
                showDate = prefs.getBoolean("showDate$keySuffix", prefs.getBoolean("showDate", true)),
                dateFormat = prefs.getString("dateFormat$keySuffix", prefs.getString("dateFormat", "EEE, d MMM") ?: "EEE, d MMM") ?: "EEE, d MMM",
                dateColor = prefs.getString("dateColor$keySuffix", prefs.getString("dateColor", "#CCFFFFFF") ?: "#CCFFFFFF") ?: "#CCFFFFFF",
                showBattery = prefs.getBoolean("showBattery$keySuffix", prefs.getBoolean("showBattery", true)),
                showAlarm = prefs.getBoolean("showAlarm$keySuffix", prefs.getBoolean("showAlarm", false)),
                customLabel = prefs.getString("customLabel$keySuffix", prefs.getString("customLabel", "") ?: "") ?: "",
                clickAction = prefs.getString("clickAction$keySuffix", prefs.getString("clickAction", "OPEN_APP") ?: "OPEN_APP") ?: "OPEN_APP"
            )
        }
    }

    fun saveToPrefs(context: Context, widgetId: Int? = null) {
        val keySuffix = if (widgetId != null) "_$widgetId" else ""
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("theme$keySuffix", theme)
            putString("backgroundColor$keySuffix", backgroundColor)
            putString("borderColor$keySuffix", borderColor)
            putFloat("borderWidth$keySuffix", borderWidth)
            putFloat("cornerRadius$keySuffix", cornerRadius)
            putString("textColor$keySuffix", textColor)
            putString("glowColor$keySuffix", glowColor)
            putFloat("glowRadius$keySuffix", glowRadius)
            putBoolean("use24Hour$keySuffix", use24Hour)
            putBoolean("showDate$keySuffix", showDate)
            putString("dateFormat$keySuffix", dateFormat)
            putString("dateColor$keySuffix", dateColor)
            putBoolean("showBattery$keySuffix", showBattery)
            putBoolean("showAlarm$keySuffix", showAlarm)
            putString("customLabel$keySuffix", customLabel)
            putString("clickAction$keySuffix", clickAction)
            
            // If it is the global save (widgetId == null), write to global keys as well
            if (widgetId == null) {
                putString("theme", theme)
                putString("backgroundColor", backgroundColor)
                putString("borderColor", borderColor)
                putFloat("borderWidth", borderWidth)
                putFloat("cornerRadius", cornerRadius)
                putString("textColor", textColor)
                putString("glowColor", glowColor)
                putFloat("glowRadius", glowRadius)
                putBoolean("use24Hour", use24Hour)
                putBoolean("showDate", showDate)
                putString("dateFormat", dateFormat)
                putString("dateColor", dateColor)
                putBoolean("showBattery", showBattery)
                putBoolean("showAlarm", showAlarm)
                putString("customLabel", customLabel)
                putString("clickAction", clickAction)
            }
            apply()
        }
    }
}
