package com.clma.plugin.regexkit

import com.clma.plugin.api.ClmaPlugin
import com.clma.plugin.api.PluginDescriptor
import com.clma.plugin.api.PluginTool
import com.clma.plugin.api.PluginToolDescriptor
import org.json.JSONArray
import org.json.JSONObject

class RegexKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(
        id = "com.clma.plugin.regexkit", name = "Regex Kit", version = "0.2.0",
        description = "Regex match and replace.",
    )
    private fun regexOf(input: JSONObject): Regex {
        val flags = input.optString("flags")
        val options = buildList {
            if ('i' in flags) add(RegexOption.IGNORE_CASE)
            if ('m' in flags) add(RegexOption.MULTILINE)
            if ('s' in flags) add(RegexOption.DOT_MATCHES_ALL)
        }
        return Regex(input.optString("pattern"), options.toSet())
    }
    private val match = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "regex_match", description = "Find all regex matches with offsets.",
            inputSchemaJson = """{"type":"object","properties":{"pattern":{"type":"string"},"input":{"type":"string"},"flags":{"type":"string"}},"required":["pattern","input"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            return runCatching {
                val results = regexOf(input).findAll(input.optString("input")).map { m ->
                    JSONObject().put("match", m.value).put("start", m.range.first).put("end", m.range.last)
                }.toList()
                JSONArray(results).toString()
            }.getOrElse { "Invalid regex: ${it.message ?: "unknown error"}" }
        }
    }
    private val replace = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "regex_replace", description = "Replace regex matches in text.",
            inputSchemaJson = """{"type":"object","properties":{"pattern":{"type":"string"},"input":{"type":"string"},"replacement":{"type":"string"},"flags":{"type":"string"}},"required":["pattern","input","replacement"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            return runCatching {
                regexOf(input).replace(input.optString("input"), input.optString("replacement"))
            }.getOrElse { "Invalid regex: ${it.message ?: "unknown error"}" }
        }
    }
    override fun tools(): List<PluginTool> = listOf(match, replace)
}
