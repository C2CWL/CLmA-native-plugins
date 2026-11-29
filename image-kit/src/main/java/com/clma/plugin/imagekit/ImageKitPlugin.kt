package com.clma.plugin.imagekit
import com.clma.plugin.api.*
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.Base64
class ImageKitPlugin : ClmaPlugin {
    override val descriptor = PluginDescriptor(id="com.clma.plugin.imagekit", name="图片工具", version="0.3.0", description="图片信息、缩放与压缩。")
    private fun decode(i:JSONObject):Bitmap? {
        val raw=i.optString("imageBase64")
        val bytes=Base64.getDecoder().decode(raw.substringAfter(","))
        return BitmapFactory.decodeByteArray(bytes,0,bytes.size)
    }
    private val info=object:PluginTool{
        override val descriptor=PluginToolDescriptor(name="image_info",description="读取图片尺寸。",inputSchemaJson="""{"type":"object","properties":{"imageBase64":{"type":"string"}},"required":["imageBase64"]}""")
        override suspend fun execute(inputJson:String):String{
            val b=decode(JSONObject(inputJson)) ?: return "无法解码图片"
            return "width=${b.width} height=${b.height}"
        }
    }
    private val resize=object:PluginTool{
        override val descriptor=PluginToolDescriptor(name="image_resize",description="缩放图片并返回 data URL。",inputSchemaJson="""{"type":"object","properties":{"imageBase64":{"type":"string"},"maxWidth":{"type":"integer"},"maxHeight":{"type":"integer"}},"required":["imageBase64"]}""")
        override suspend fun execute(inputJson:String):String{
            val i=JSONObject(inputJson); val b=decode(i) ?: return "无法解码图片"
            val mw=i.optInt("maxWidth",1024).coerceAtLeast(1); val mh=i.optInt("maxHeight",1024).coerceAtLeast(1)
            val scale=minOf(mw.toFloat()/b.width,mh.toFloat()/b.height,1f)
            val out=Bitmap.createScaledBitmap(b,(b.width*scale).toInt().coerceAtLeast(1),(b.height*scale).toInt().coerceAtLeast(1),true)
            val s=ByteArrayOutputStream(); out.compress(Bitmap.CompressFormat.JPEG,85,s)
            return "data:image/jpeg;base64,"+Base64.getEncoder().encodeToString(s.toByteArray())
        }
    }
    override fun tools()=listOf(info,resize)
}
