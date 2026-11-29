package com.clma.plugin.jsonkit

import com.clma.plugin.api.ClmaPlugin
import com.clma.plugin.api.PluginDescriptor
import com.clma.plugin.api.PluginTool
import com.clma.plugin.api.PluginToolDescriptor
import org.json.JSONObject

class JsonKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(
        id = "com.clma.plugin.jsonkit",
        name = "JSON Kit",
        version = "0.2.0",
        description = "JSON pretty-print and key read.",
    )

    private val pretty = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "json_pretty",
            description = "Pretty-print a JSON string.",
            inputSchemaJson = """{"type":"object","properties":{"json":{"type":"string"}},"required":["json"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val value = JSONObject(inputJson).optString("json")
            return JSONObject(value).toString(2)
        }
    }

    private val read = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "json_read",
            description = "Read a top-level key from a JSON object.",
            inputSchemaJson = """{"type":"object","properties":{"json":{"type":"string"},"key":{"type":"string"}},"required":["json","key"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            val value = JSONObject(input.optString("json"))
            val key = input.optString("key")
            return if (value.has(key)) value.get(key).toString() else "Missing key: $key"
        }
    }

    override fun tools(): List<PluginTool> = listOf(pretty, read)
}
