package com.clma.plugin.fetchkit
import com.clma.plugin.api.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
class FetchKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(id="com.clma.plugin.fetchkit", name="联网抓取", version="0.3.0", description="网页与 API 抓取。")
    private fun request(input: JSONObject, method: String): String {
        val url = URL(input.optString("url"))
        if (url.protocol !in setOf("http","https")) return "仅支持 http/https"
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = method; conn.connectTimeout = 10000; conn.readTimeout = 15000
        conn.instanceFollowRedirects = true
        val headers = input.optJSONObject("headers")
        headers?.keys()?.forEach { conn.setRequestProperty(it, headers.optString(it)) }
        if (method == "POST") {
            conn.doOutput = true
            conn.outputStream.use { it.write(input.optString("body").toByteArray(Charsets.UTF_8)) }
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val bytes = stream?.use { it.readBytes().take(524288).toByteArray() } ?: byteArrayOf()
        return "status=$code\ncontent-type=${conn.contentType ?: "unknown"}\n" + String(bytes, Charsets.UTF_8)
    }
    private val get = object : PluginTool {
        override val descriptor = PluginToolDescriptor(name="http_get", description="抓取网页或 API。", inputSchemaJson="""{"type":"object","properties":{"url":{"type":"string"},"headers":{"type":"object"}},"required":["url"]}""")
        override suspend fun execute(inputJson: String): String = runCatching { request(JSONObject(inputJson),"GET") }.getOrElse { "抓取失败: ${it.message}" }
    }
    private val post = object : PluginTool {
        override val descriptor = PluginToolDescriptor(name="http_post", description="向 API 发送 POST 请求。", inputSchemaJson="""{"type":"object","properties":{"url":{"type":"string"},"headers":{"type":"object"},"body":{"type":"string"}},"required":["url"]}""")
        override suspend fun execute(inputJson: String): String = runCatching { request(JSONObject(inputJson),"POST") }.getOrElse { "请求失败: ${it.message}" }
    }
    override fun tools() = listOf(get, post)
}
