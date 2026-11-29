package com.clma.plugin.unitkit

import com.clma.plugin.api.ClmaPlugin
import com.clma.plugin.api.PluginDescriptor
import com.clma.plugin.api.PluginTool
import com.clma.plugin.api.PluginToolDescriptor
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

class UnitKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(
        id = "com.clma.plugin.unitkit", name = "Unit Kit", version = "0.2.0",
        description = "Length, mass and temperature conversion.",
    )
    private val lengths = mapOf("mm" to 0.001, "cm" to 0.01, "m" to 1.0, "km" to 1000.0,
        "in" to 0.0254, "ft" to 0.3048, "yd" to 0.9144, "mi" to 1609.344)
    private val masses = mapOf("mg" to 0.000001, "g" to 0.001, "kg" to 1.0, "t" to 1000.0,
        "oz" to 0.028349523125, "lb" to 0.45359237)
    private fun fmt(value: Double): String = String.format(Locale.US, "%.6f", value)
        .trimEnd('0').trimEnd('.').ifBlank { "0" }
    private val convert = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "convert_unit", description = "Convert length, mass or temperature units.",
            inputSchemaJson = """{"type":"object","properties":{"value":{"type":"number"},"from":{"type":"string"},"to":{"type":"string"}},"required":["value","from","to"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            val value = input.optDouble("value", Double.NaN)
            val from = input.optString("from").lowercase(Locale.US)
            val to = input.optString("to").lowercase(Locale.US)
            if (value.isNaN()) return "Invalid value"
            val result = when {
                from in lengths && to in lengths -> value * lengths[from]!! / lengths[to]!!
                from in masses && to in masses -> value * masses[from]!! / masses[to]!!
                from in setOf("c","f","k") && to in setOf("c","f","k") -> {
                    val c = when (from) { "f" -> (value - 32) * 5.0 / 9.0; "k" -> value - 273.15; else -> value }
                    when (to) { "f" -> c * 9.0 / 5.0 + 32; "k" -> c + 273.15; else -> c }
                }
                else -> return "Unsupported conversion: $from -> $to"
            }
            if (abs(result) > 1e15) return "Result out of range"
            return fmt(result)
        }
    }
    override fun tools(): List<PluginTool> = listOf(convert)
}
