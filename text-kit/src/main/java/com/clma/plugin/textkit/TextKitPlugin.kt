package com.clma.plugin.textkit

import com.clma.plugin.api.ClmaPlugin
import com.clma.plugin.api.PluginDescriptor
import com.clma.plugin.api.PluginTool
import com.clma.plugin.api.PluginToolDescriptor
import org.json.JSONObject

class TextKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(
        id = "com.clma.plugin.textkit",
        name = "Text Kit",
        version = "0.1.0",
        description = "Text transform and statistics.",
    )

    private val transform = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "text_transform",
            description = "Transform text: upper, lower, reverse, or trim.",
            inputSchemaJson = """{"type":"object","properties":{"text":{"type":"string"},"mode":{"type":"string","enum":["upper","lower","reverse","trim"]}},"required":["text","mode"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            val text = input.optString("text")
            return when (input.optString("mode")) {
                "upper" -> text.uppercase()
                "lower" -> text.lowercase()
                "reverse" -> text.reversed()
                "trim" -> text.trim()
                else -> "Unknown mode. Use upper, lower, reverse, or trim."
            }
        }
    }

    private val stats = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "text_stats",
            description = "Count characters, words, and lines in text.",
            inputSchemaJson = """{"type":"object","properties":{"text":{"type":"string"}},"required":["text"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val text = JSONObject(inputJson).optString("text")
            val chars = text.length
            val words = text.split(Regex("\\s+")).count { it.isNotBlank() }
            val lines = text.lineSequence().count()
            return "chars=$chars words=$words lines=$lines"
        }
    }

    override fun tools(): List<PluginTool> = listOf(transform, stats)
}
