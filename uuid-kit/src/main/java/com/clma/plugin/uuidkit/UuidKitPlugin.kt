package com.clma.plugin.uuidkit

import com.clma.plugin.api.ClmaPlugin
import com.clma.plugin.api.PluginDescriptor
import com.clma.plugin.api.PluginTool
import com.clma.plugin.api.PluginToolDescriptor
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

class UuidKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(
        id = "com.clma.plugin.uuidkit", name = "UUID Kit", version = "0.2.0",
        description = "UUID generation and timestamp conversion.",
    )
    private val uuid = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "uuid", description = "Generate a random UUID v4.",
            inputSchemaJson = """{"type":"object","properties":{}}""",
        )
        override suspend fun execute(inputJson: String): String = UUID.randomUUID().toString()
    }
    private val timestamp = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "timestamp", description = "Convert unix milliseconds to ISO-8601 UTC or back.",
            inputSchemaJson = """{"type":"object","properties":{"value":{"type":"string"},"mode":{"type":"string","enum":["to_iso","to_unix"]}},"required":["value","mode"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            val value = input.optString("value")
            return when (input.optString("mode")) {
                "to_iso" -> runCatching { Instant.ofEpochMilli(value.toLong()).atOffset(ZoneOffset.UTC).toString() }
                    .getOrElse { "Invalid unix milliseconds: $value" }
                "to_unix" -> runCatching { Instant.parse(value).toEpochMilli().toString() }
                    .getOrElse { "Invalid ISO-8601 timestamp: $value" }
                else -> "Unknown mode. Use to_iso or to_unix."
            }
        }
    }
    override fun tools(): List<PluginTool> = listOf(uuid, timestamp)
}
