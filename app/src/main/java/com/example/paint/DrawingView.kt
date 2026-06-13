package com.example.paint

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.Path
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.graphics.createBitmap

class DrawingView(context: Context, attrs: AttributeSet): View(context, attrs) {
    private val paths = mutableListOf<FingerPath>()
    private lateinit var drawPath: FingerPath // Follows the finger when screen touched
    private lateinit var canvasPaint: Paint // What is to be drawn. ex- a line, circle, etc.
    private lateinit var drawPaint: Paint // How it is to be drawn. ex- blue, 14-width line
    private lateinit var canvas: Canvas // Objects will be drawn upon this. But canvas keeps refreshing so we need something permanent
    private lateinit var canvasBitmap: Bitmap // Custom permanent scratch pad

    private var strokeColor = Color.WHITE

    private var strokeWidth = 20F

    init {
        setUpDrawing()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        if (!::canvasBitmap.isInitialized) {
            canvasBitmap = createBitmap(w, h)
            canvas = Canvas(canvasBitmap)
        } else {
            // Fix: Only expand the canvas, never shrink it.
            // This prevents cutoff from below
            val newWidth = maxOf(w, canvasBitmap.width)
            val newHeight = maxOf(h, canvasBitmap.height)

            if (newWidth > canvasBitmap.width || newHeight > canvasBitmap.height) {
                val newBitmap = createBitmap(newWidth, newHeight)
                val newCanvas = Canvas(newBitmap)
                // Draw canvasBitmap (the existing content) onto the new one
                newCanvas.drawBitmap(canvasBitmap, 0f, 0f, null)
                canvasBitmap = newBitmap
                canvas = Canvas(canvasBitmap)
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawBitmap(canvasBitmap, 0F, 0F, drawPaint) // Draw my stuff of scratch pad

        drawPaint.color = strokeColor
        drawPaint.strokeWidth = strokeWidth
        canvas.drawPath(drawPath, drawPaint)
        paths.forEach {
            drawPaint.color = it.strokeColor
            drawPaint.strokeWidth = it.strokeWidth
            canvas.drawPath(it, drawPaint)
        }
    }
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        val touchX = event?.x
        val touchY = event?.y

        when (event?.action) {
            MotionEvent.ACTION_DOWN -> {
                drawPaint.color = strokeColor
                drawPaint.strokeWidth = strokeWidth
                drawPath.reset()
                drawPath.moveTo(touchX!!, touchY!!)
            }

            MotionEvent.ACTION_MOVE -> {
                drawPath.lineTo(touchX!!, touchY!!)
            }

            MotionEvent.ACTION_UP -> {
                paths.add(drawPath)
                drawPath = FingerPath(strokeColor, strokeWidth)
            }
            else -> return false
        }

        invalidate()
        return true
    }

    private fun setUpDrawing() {
        drawPath = FingerPath(strokeColor, strokeWidth)
        drawPaint = Paint()
        drawPaint.color = strokeColor
        drawPaint.style = Paint.Style.STROKE
        drawPaint.strokeJoin = Paint.Join.ROUND
        drawPaint.strokeCap = Paint.Cap.ROUND

        canvasPaint = Paint(Paint.DITHER_FLAG)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    internal fun loadImage(uri: Uri) {
        try {
            val src = ImageDecoder.createSource(context.contentResolver, uri)
            val loadedBitmap = ImageDecoder.decodeBitmap(src)
            /*
            Earlier we only put the canvasBitmap = newBitmap
            Now we also put the bitmap onto the canvas to make it persist
             */
            canvasBitmap = loadedBitmap.copy(Bitmap.Config.ARGB_8888, true)
            canvas = Canvas(canvasBitmap)
            invalidate()
        } catch (e: Exception) {
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    internal fun saveDrawing(fileName: String): Boolean {
        val resolver = context.contentResolver

        val imageCollection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$fileName.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val imageUri = resolver.insert(imageCollection, contentValues) ?: return false

        try {
            val combinedBitmap = createBitmap(canvasBitmap.width, canvasBitmap.height)
            val tempCanvas = Canvas(combinedBitmap)
            tempCanvas.drawBitmap(canvasBitmap, 0f, 0f, null)
            val savePaint = Paint(drawPaint)
            paths.forEach {
                savePaint.color = it.strokeColor
                savePaint.strokeWidth = it.strokeWidth
                tempCanvas.drawPath(it, savePaint)
            }

            resolver.openOutputStream(imageUri)?.use { stream -> combinedBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream) }
            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(imageUri, contentValues, null, null)
            return true
        } catch (e: Exception) {
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
            resolver.delete(imageUri, null, null)
            return false
        }
    }

    internal fun setStrokeWidth(newStrokeWidth: Float) {
        strokeWidth = newStrokeWidth
        drawPaint.strokeWidth = strokeWidth
    }

    internal fun getStrokeWidth(): Float {
        return strokeWidth
    }

    internal fun setStrokeColor(newStrokeColor: Int) {
        strokeColor = newStrokeColor
        drawPaint.color = strokeColor
    }

    internal fun getStrokeColor(): Int {
        return strokeColor
    }

    internal fun undoLastPath() {
        if (!paths.isEmpty()) {
            paths.removeAt(paths.size - 1)
            invalidate()
        }
    }

    internal inner class FingerPath(var strokeColor: Int, var strokeWidth: Float): Path() {
        override fun reset() {
            super.reset()
            this.strokeColor = getStrokeColor()
            this.strokeWidth = getStrokeWidth()

        }
    }
}