package com.clma.plugin.colorkit

import com.clma.plugin.api.ClmaPlugin
import com.clma.plugin.api.PluginDescriptor
import com.clma.plugin.api.PluginTool
import com.clma.plugin.api.PluginToolDescriptor
import org.json.JSONObject
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class ColorKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(
        id = "com.clma.plugin.colorkit", name = "Color Kit", version = "0.2.0",
        description = "Hex/RGB/HSL color conversion.",
    )
    private data class RGB(val r: Int, val g: Int, val b: Int)
    private fun parse(text: String): RGB? {
        val t = text.trim().removePrefix("#")
        if (t.length == 6 && t.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) {
            return RGB(t.substring(0,2).toInt(16), t.substring(2,4).toInt(16), t.substring(4,6).toInt(16))
        }
        val parts = t.split(Regex("[,;\\s]+")).filter { it.isNotBlank() }
        if (parts.size == 3) {
            val rgb = parts.map { it.toIntOrNull() ?: return null }
            if (rgb.all { it in 0..255 }) return RGB(rgb[0], rgb[1], rgb[2])
        }
        return null
    }
    private fun hsl(rgb: RGB): String {
        val r = rgb.r / 255.0; val g = rgb.g / 255.0; val b = rgb.b / 255.0
        val mx = max(r, max(g, b)); val mn = min(r, min(g, b)); val d = mx - mn
        val l = (mx + mn) / 2.0
        if (d == 0.0) return String.format(Locale.US, "hsl(0, 0%%, %.1f%%)", l * 100)
        val s = if (l > 0.5) d / (2 - mx - mn) else d / (mx + mn)
        val h = when (mx) {
            r -> ((g - b) / d + if (g < b) 6 else 0) / 6.0
            g -> ((b - r) / d + 2) / 6.0
            else -> ((r - g) / d + 4) / 6.0
        } * 360
        return String.format(Locale.US, "hsl(%.1f, %.1f%%, %.1f%%)", h, s * 100, l * 100)
    }
    private val convert = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "convert_color", description = "Convert hex or RGB colors to hex, rgb or hsl.",
            inputSchemaJson = """{"type":"object","properties":{"color":{"type":"string"},"to":{"type":"string","enum":["hex","rgb","hsl"]}},"required":["color","to"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            val rgb = parse(input.optString("color")) ?: return "Invalid color"
            return when (input.optString("to")) {
                "rgb" -> "rgb(${rgb.r}, ${rgb.g}, ${rgb.b})"
                "hsl" -> hsl(rgb)
                else -> "#%02X%02X%02X".format(rgb.r, rgb.g, rgb.b)
            }
        }
    }
    override fun tools(): List<PluginTool> = listOf(convert)
}
