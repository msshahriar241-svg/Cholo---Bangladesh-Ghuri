package com.example.cholo___bangladesh_ghuri.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore

/*
 * Renders a 1080x1440 (3:4) Trip Photo Poster collage with dynamic 1/2/3/4 photo layouts
 * and exports it to Pictures/Cholo via MediaStore.
 */
object PosterExporter {
    private const val WIDTH = 1080
    private const val HEIGHT = 1440
    private const val SAGE_GREEN = 0xFF1B5E3A.toInt()
    private const val SURFACE_BG = 0xFFF7F9F7.toInt()
    private const val MINT_TINT = 0xFFEEF4F0.toInt()
    private const val TEXT_DARK = 0xFF161D19.toInt()
    private const val TEXT_MUTED = 0xFF4A574F.toInt()

    fun exportPoster(
        context: Context,
        tripTitle: String,
        destination: String,
        days: Int,
        budgetLabel: String,
        photoUris: List<Uri>,
    ): Result<Uri> = runCatching {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Warm off-white background
        canvas.drawColor(SURFACE_BG)

        // Top Deep Forest Sage Brand Banner
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SAGE_GREEN }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), 184f, bannerPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("CHOLO • BANGLADESH GHURI", 64f, 108f, brandPaint)

        // Dynamic Photo Collage Frame
        val gridTop = 224f
        val gridBottom = 1084f
        val gridLeft = 64f
        val gridRight = WIDTH - 64f
        val gap = 20f

        val slots = buildCollageSlots(
            count = photoUris.size.coerceIn(0, 4),
            left = gridLeft,
            top = gridTop,
            right = gridRight,
            bottom = gridBottom,
            gap = gap,
        )

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = MINT_TINT }
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        slots.forEachIndexed { index, rect ->
            canvas.drawRoundRect(rect, 28f, 28f, cardPaint)
            val uri = photoUris.getOrNull(index)
            if (uri != null) {
                decodeBitmap(context, uri)?.let { photo ->
                    drawCenterCroppedBitmap(canvas, photo, rect, 28f, bitmapPaint)
                    photo.recycle()
                }
            }
        }

        // Bottom Trip Summary
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(tripTitle.take(28), 64f, 1180f, titlePaint)

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 36f
        }
        canvas.drawText("$destination • $days Days • $budgetLabel", 64f, 1246f, metaPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SAGE_GREEN
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Planned with Cholo AI", 64f, 1344f, footerPaint)

        saveToMediaStore(context, bitmap).also { bitmap.recycle() }
    }

    private fun buildCollageSlots(
        count: Int,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        gap: Float,
    ): List<RectF> {
        val midX = (left + right) / 2f
        val midY = (top + bottom) / 2f
        val halfGap = gap / 2f

        return when (count) {
            0, 1 -> listOf(RectF(left, top, right, bottom))
            2 -> listOf(
                RectF(left, top, midX - halfGap, bottom),
                RectF(midX + halfGap, top, right, bottom),
            )
            3 -> {
                val heroBottom = top + (bottom - top) * 0.56f
                listOf(
                    RectF(left, top, right, heroBottom - halfGap),
                    RectF(left, heroBottom + halfGap, midX - halfGap, bottom),
                    RectF(midX + halfGap, heroBottom + halfGap, right, bottom),
                )
            }
            else -> listOf(
                RectF(left, top, midX - halfGap, midY - halfGap),
                RectF(midX + halfGap, top, right, midY - halfGap),
                RectF(left, midY + halfGap, midX - halfGap, bottom),
                RectF(midX + halfGap, midY + halfGap, right, bottom),
            )
        }
    }

    private fun drawCenterCroppedBitmap(
        canvas: Canvas,
        bitmap: Bitmap,
        dest: RectF,
        cornerRadius: Float,
        paint: Paint,
    ) {
        val destAspect = dest.width() / dest.height()
        val srcAspect = bitmap.width.toFloat() / bitmap.height.toFloat()

        val srcRect = if (srcAspect > destAspect) {
            val cropWidth = (bitmap.height * destAspect).toInt()
            val xOffset = (bitmap.width - cropWidth) / 2
            Rect(xOffset, 0, xOffset + cropWidth, bitmap.height)
        } else {
            val cropHeight = (bitmap.width / destAspect).toInt()
            val yOffset = (bitmap.height - cropHeight) / 2
            Rect(0, yOffset, bitmap.width, yOffset + cropHeight)
        }

        val clipPath = Path().apply {
            addRoundRect(dest, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)
        canvas.drawBitmap(bitmap, srcRect, dest, paint)
        canvas.restore()
    }

    private fun decodeBitmap(context: Context, uri: Uri): Bitmap? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }.getOrNull()

    private fun saveToMediaStore(context: Context, bitmap: Bitmap): Uri {
        val filename = "Cholo_Poster_${System.currentTimeMillis()}.jpg"
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Cholo")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Unable to create MediaStore entry")

        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        } ?: error("Unable to open MediaStore output stream")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        return uri
    }
}