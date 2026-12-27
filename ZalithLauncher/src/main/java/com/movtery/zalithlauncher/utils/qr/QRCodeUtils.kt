/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.utils.qr

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Base64
import android.util.Log
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.movtery.layer_controller.layout.ControlLayout
import com.movtery.layer_controller.layout.loadLayoutFromString
import com.movtery.layer_controller.layout.saveLayoutToString
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

private const val TAG = "QRCodeUtils"

object QRCodeUtils {
    const val QR_LAYOUT_PREFIX = "zlctrl:v1:"
    const val QR_URL_PREFIX = "zlctrl:v1:url:"

    /**
     * 生成 QR 码 Bitmap
     */
    fun generateQRCodeBitmap(
        content: String,
        width: Int = 600,
        height: Int = 600
    ): Bitmap {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 1,
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L
        )
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hints)
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }

    /**
     * 将 ControlLayout 压缩并编码为 QR 码文本字符串。
     * 如果数据量超出 QR 码单图容量（~2.2KB），自动上传至匿名 Paste 服务生成短链接 QR 码。
     */
    fun encodeLayoutToQRCodeString(layout: ControlLayout): String {
        val jsonString = saveLayoutToString(layout)
        val bos = ByteArrayOutputStream()
        GZIPOutputStream(bos).use { gzip ->
            gzip.write(jsonString.toByteArray(Charsets.UTF_8))
        }
        val compressedBytes = bos.toByteArray()
        val base64Str = Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
        val localQrContent = "$QR_LAYOUT_PREFIX$base64Str"

        // 如果 Base64 本身较小（<= 2200 字符），可直接放进单个 QR 码
        if (base64Str.length <= 2200) {
            return localQrContent
        }

        // 超出 QR 容量（如 78KB 布局），自动上传至 pastebin 服务生成短 link
        val pastedUrl = uploadLayoutToPasteService(jsonString)
        if (!pastedUrl.isNullOrBlank()) {
            return "$QR_URL_PREFIX$pastedUrl"
        }

        // 若网络失败，则回退 localQrContent（若仍超长将在 UI 层提示“ sharing file”）
        return localQrContent
    }

    private fun uploadLayoutToPasteService(jsonString: String): String? {
        return try {
            val url = URL("https://dpaste.com/api/")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            val postData = "content=" + URLEncoder.encode(jsonString, "UTF-8") + "&expiry_days=365"
            conn.outputStream.use { it.write(postData.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode in 200..299) {
                val rawResp = conn.inputStream.bufferedReader(Charsets.UTF_8).readText().trim()
                if (rawResp.startsWith("http")) {
                    if (rawResp.endsWith(".txt")) rawResp else "$rawResp.txt"
                } else null
            } else null
        } catch (e: Exception) {
            Log.w(TAG, "Failed to upload layout to dpaste", e)
            null
        }
    }

    /**
     * 从 QR 码字符串解码 ControlLayout
     */
    fun decodeLayoutFromQRCodeString(qrContent: String): ControlLayout {
        val trimmed = qrContent.trim()
        val jsonString = when {
            trimmed.startsWith(QR_URL_PREFIX) -> {
                val pasteUrl = trimmed.removePrefix(QR_URL_PREFIX).trim()
                val conn = URL(pasteUrl).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.setRequestProperty("User-Agent", "GSGLauncher/26.1.0")
                val rawContent = conn.inputStream.bufferedReader(Charsets.UTF_8).readText().trim()
                if (rawContent.startsWith(QR_LAYOUT_PREFIX)) {
                    val base64Str = rawContent.removePrefix(QR_LAYOUT_PREFIX)
                    val compressedBytes = Base64.decode(base64Str, Base64.NO_WRAP)
                    GZIPInputStream(ByteArrayInputStream(compressedBytes)).bufferedReader(Charsets.UTF_8).use { it.readText() }
                } else {
                    rawContent
                }
            }
            trimmed.startsWith(QR_LAYOUT_PREFIX) -> {
                val base64Str = trimmed.removePrefix(QR_LAYOUT_PREFIX)
                val compressedBytes = Base64.decode(base64Str, Base64.NO_WRAP)
                GZIPInputStream(ByteArrayInputStream(compressedBytes)).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
            else -> trimmed
        }
        return loadLayoutFromString(jsonString)
    }

    /**
     * 从 Bitmap 中解析 QR 码文本
     */
    fun decodeQRCodeFromBitmap(bitmap: Bitmap): String? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

            val source = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val result = QRCodeReader().decode(binaryBitmap)
            result.text
        } catch (_: Exception) {
            null
        }
    }
}
