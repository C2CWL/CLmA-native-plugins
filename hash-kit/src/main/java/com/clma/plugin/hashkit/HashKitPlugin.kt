package com.clma.plugin.hashkit

import com.clma.plugin.api.ClmaPlugin
import com.clma.plugin.api.PluginDescriptor
import com.clma.plugin.api.PluginTool
import com.clma.plugin.api.PluginToolDescriptor
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Base64

class HashKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(
        id = "com.clma.plugin.hashkit",
        name = "Hash Kit",
        version = "0.1.0",
        description = "SHA-256, MD5 and Base64 helpers.",
    )

    private val digest = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "hash",
            description = "Hash text with SHA-256 or MD5.",
            inputSchemaJson = """{"type":"object","properties":{"text":{"type":"string"},"algorithm":{"type":"string","enum":["SHA-256","MD5"]}},"required":["text","algorithm"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            val text = input.optString("text")
            val algorithm = when (input.optString("algorithm")) {
                "MD5" -> "MD5"
                else -> "SHA-256"
            }
            val bytes = MessageDigest.getInstance(algorithm).digest(text.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }

    private val base64 = object : PluginTool {
        override val descriptor = PluginToolDescriptor(
            name = "base64",
            description = "Encode or decode Base64 text.",
            inputSchemaJson = """{"type":"object","properties":{"text":{"type":"string"},"mode":{"type":"string","enum":["encode","decode"]}},"required":["text","mode"]}""",
        )
        override suspend fun execute(inputJson: String): String {
            val input = JSONObject(inputJson)
            val text = input.optString("text")
            return when (input.optString("mode")) {
                "decode" -> String(Base64.getDecoder().decode(text), Charsets.UTF_8)
                else -> Base64.getEncoder().encodeToString(text.toByteArray(Charsets.UTF_8))
            }
        }
    }

    override fun tools(): List<PluginTool> = listOf(digest, base64)
}
