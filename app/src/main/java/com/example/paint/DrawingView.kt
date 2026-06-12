package com.example.paint

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt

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
        canvasBitmap = createBitmap(w, h) // Make an empty scratch pad
        canvas = Canvas(canvasBitmap) // Link the canvas to the scratch pad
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
        if (!paths.isEmpty()) paths.removeAt(paths.size - 1)
        invalidate()
    }

    internal inner class FingerPath(var strokeColor: Int, var strokeWidth: Float): Path() {
        override fun reset() {
            super.reset()
            this.strokeColor = getStrokeColor()
            this.strokeWidth = getStrokeWidth()

        }
    }
}