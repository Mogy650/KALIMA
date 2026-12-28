package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.model.DesignerAlign
import com.example.ui.model.DesignerBackground
import com.example.ui.model.DesignerFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object QuoteActions {

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("KALIMA", text))
    }

    fun shareText(context: Context, quoteText: String, chooserTitle: String, footer: String) {
        val body = "“$quoteText”\n\n$footer"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            if (context.findActivity() == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(chooser)
    }

    private fun Context.findActivity(): Context? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is android.app.Activity) return current
            current = current.baseContext
        }
        return null
    }

    suspend fun renderQuoteBitmap(
        context: Context,
        text: String,
        background: DesignerBackground,
        font: DesignerFont,
        textColor: Color,
        fontSizeSp: Float,
        lineHeightMultiplier: Float,
        alignment: DesignerAlign,
        showWatermark: Boolean
    ): Bitmap = withContext(Dispatchers.Default) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Background gradient
        val gradientColors = background.colors.map { it.toArgb() }.toIntArray()
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                gradientColors, null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Optional raster background image with center-crop
        val imageRes = background.imageRes
        if (imageRes != null) {
            val decoded = BitmapFactory.decodeResource(context.resources, imageRes)
            if (decoded != null) {
                drawCenterCrop(canvas, decoded, width, height)
                decoded.recycle()
                val overlayPaint = Paint().apply {
                    color = android.graphics.Color.argb(
                        (background.overlayAlpha * 255).toInt(), 8, 6, 14
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)
            }
        }

        // 3. Subtle luxury inner border
        val borderColor = if (background == DesignerBackground.IVORY_DUSK) {
            android.graphics.Color.argb(55, 88, 28, 135)
        } else {
            android.graphics.Color.argb(46, 233, 213, 255)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = borderColor
        }
        canvas.drawRoundRect(
            RectF(56f, 56f, width - 56f, height - 56f),
            44f, 44f, borderPaint
        )

        // 4. Decorative quote mark above text
        val typeface = ResourcesCompat.getFont(context, font.fontRes)
        val decorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor.copy(alpha = 0.45f).toArgb()
            textSize = 140f
            textAlign = Paint.Align.CENTER
            this.typeface = ResourcesCompat.getFont(context, R.font.amiri)
        }
        canvas.drawText("“", width / 2f, 290f, decorPaint)

        // 5. Quote body text with RTL-aware StaticLayout
        val horizontalPadding = 120
        val textWidth = width - horizontalPadding * 2
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor.toArgb()
            textSize = fontSizeSp * 2.85f
            this.typeface = typeface
        }

        val androidAlign = when (alignment) {
            DesignerAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
            DesignerAlign.RIGHT -> Layout.Alignment.ALIGN_NORMAL
            DesignerAlign.LEFT -> Layout.Alignment.ALIGN_OPPOSITE
        }

        val staticLayout = StaticLayout.Builder.obtain(
            text, 0, text.length, textPaint, textWidth
        )
            .setAlignment(androidAlign)
            .setLineSpacing(0f, lineHeightMultiplier)
            .setIncludePad(true)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .build()

        val textTop = max(320f, (height - staticLayout.height) / 2f - 10f)
        canvas.save()
        canvas.translate(horizontalPadding.toFloat(), textTop)
        staticLayout.draw(canvas)
        canvas.restore()

        // 6. Decorative divider dot line + optional KALIMA watermark
        val lineY = height - 185f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor.copy(alpha = 0.30f).toArgb()
            strokeWidth = 2f
        }
        canvas.drawLine(width / 2f - 70f, lineY, width / 2f + 70f, lineY, linePaint)

        if (showWatermark) {
            val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor.copy(alpha = 0.72f).toArgb()
                textSize = 34f
                letterSpacing = 0.22f
                textAlign = Paint.Align.CENTER
                this.typeface = ResourcesCompat.getFont(context, R.font.reem_kufi)
            }
            canvas.drawText("كلمة  •  KALIMA", width / 2f, height - 118f, watermarkPaint)
        }

        bitmap
    }

    private fun drawCenterCrop(canvas: Canvas, src: Bitmap, targetW: Int, targetH: Int) {
        val srcRatio = src.width.toFloat() / src.height.toFloat()
        val dstRatio = targetW.toFloat() / targetH.toFloat()
        val srcRect = if (srcRatio > dstRatio) {
            val newW = (src.height * dstRatio).toInt()
            val left = (src.width - newW) / 2
            Rect(left, 0, left + newW, src.height)
        } else {
            val newH = (src.width / dstRatio).toInt()
            val top = (src.height - newH) / 2
            Rect(0, top, src.width, top + newH)
        }
        val dstRect = Rect(0, 0, targetW, targetH)
        canvas.drawBitmap(src, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val fileName = "KALIMA_${System.currentTimeMillis()}.png"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/KALIMA"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Failed to create MediaStore entry")
                    resolver.openOutputStream(uri)?.use { stream ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    } ?: error("Failed to open output stream")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    uri.toString()
                } else {
                    val dir = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                        "KALIMA"
                    ).apply { mkdirs() }
                    val file = File(dir, fileName)
                    FileOutputStream(file).use { stream ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    }
                    file.absolutePath
                }
            }
        }

    suspend fun shareBitmap(
        context: Context,
        bitmap: Bitmap,
        chooserTitle: String
    ): Result<Unit> = runCatching {
        val uri = withContext(Dispatchers.IO) {
            val cacheDir = File(context.cacheDir, "quotes").apply { mkdirs() }
            val file = File(cacheDir, "kalima_share_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            if (context.findActivity() == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(chooser)
    }
}
