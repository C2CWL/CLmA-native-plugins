package com.clma.plugin.qrkit
import com.clma.plugin.api.*
import com.google.zxing.*
import com.google.zxing.common.BitMatrix
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.LuminanceSource
import com.google.zxing.qrcode.QRCodeWriter
import org.json.JSONObject
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import java.io.ByteArrayOutputStream
import java.util.Base64
class QrKitPlugin : ClmaPlugin {
    private class BitmapSource(bmp: Bitmap) : LuminanceSource(bmp.width, bmp.height) {
        private val lum = ByteArray(width * height)
        init {
            val px = IntArray(width * height)
            bmp.getPixels(px, 0, width, 0, 0, width, height)
            for (i in px.indices) {
                val r = (px[i] shr 16) and 0xFF
                val g = (px[i] shr 8) and 0xFF
                val b = px[i] and 0xFF
                lum[i] = ((r * 299 + g * 587 + b * 114) / 1000).toByte()
            }
        }
        override fun getRow(y: Int, row: ByteArray?): ByteArray {
            val out = row ?: ByteArray(width)
            System.arraycopy(lum, y * width, out, 0, width)
            return out
        }
        override fun getMatrix(): ByteArray = lum.copyOf()
        override fun isRotateSupported(): Boolean = false
        override fun rotateCounterClockwise(): LuminanceSource = throw UnsupportedOperationException()
        override fun rotateCounterClockwise45(): LuminanceSource = throw UnsupportedOperationException()
    }
    override val descriptor = PluginDescriptor(id="com.clma.plugin.qrkit", name="二维码工具", version="0.3.0", description="二维码生成与识别。")
    private val gen = object : PluginTool {
        override val descriptor = PluginToolDescriptor(name="qr_generate", description="生成二维码 PNG data URL。", inputSchemaJson="""{"type":"object","properties":{"text":{"type":"string"},"size":{"type":"integer"}},"required":["text"]}""")
        override suspend fun execute(inputJson: String): String {
            val i=JSONObject(inputJson); val size=(i.optInt("size",512)).coerceIn(128,1024)
            val m:BitMatrix=QRCodeWriter().encode(i.optString("text"),BarcodeFormat.QR_CODE,size,size)
            val b=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888)
            for(x in 0 until size) for(y in 0 until size) b.setPixel(x,y,if(m[x,y]) Color.BLACK else Color.WHITE)
            val o=ByteArrayOutputStream(); b.compress(Bitmap.CompressFormat.PNG,100,o)
            return "data:image/png;base64,"+Base64.getEncoder().encodeToString(o.toByteArray())
        }
    }
    private val decode = object : PluginTool {
        override val descriptor = PluginToolDescriptor(name="qr_decode", description="从图片 base64 识别二维码。", inputSchemaJson="""{"type":"object","properties":{"imageBase64":{"type":"string"}},"required":["imageBase64"]}""")
        override suspend fun execute(inputJson: String): String {
            val raw=JSONObject(inputJson).optString("imageBase64").substringAfter(",")
            val bytes=Base64.getDecoder().decode(raw)
            val bmp=BitmapFactory.decodeByteArray(bytes,0,bytes.size) ?: return "无法解码图片"
            val w=bmp.width; val h=bmp.height; val p=IntArray(w*h); bmp.getPixels(p,0,w,0,0,w,h)
            val r=MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(BitmapSource(bmp))))
            return r.text
        }
    }
    override fun tools()=listOf(gen,decode)
}
