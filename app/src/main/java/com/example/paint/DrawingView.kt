package com.example.paint

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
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
        canvasBitmap = createBitmap(w, h) // Make an empty scratch pad
        canvas = Canvas(canvasBitmap) // Link the canvas to the scratch pad
    }


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawBitmap(canvasBitmap, 0F, 0F, drawPaint) // Draw my stuff of scratch pad
        paths.forEach {
            drawPaint.color = it.strokeColor
            drawPaint.strokeWidth = it.strokeWidth
            canvas.drawPath(it, drawPaint)
        }
//        if (!paths.isEmpty()) {
//            paths.forEach {
//                drawPaint.color = it.strokeColor
//                drawPaint.strokeWidth = it.strokeWidth
//                canvas.drawPath(it, drawPaint)
//            }
//        }
//        if (!drawPath.isEmpty) {
//            drawPaint.color = drawPath.strokeColor
//            drawPaint.strokeWidth = drawPath.strokeWidth
//            canvas.drawPath(drawPath, drawPaint)
//        }
    }

//    override fun performClick(): Boolean {
//        return super.performClick()
//    }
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
                drawPath = FingerPath(strokeColor, strokeWidth)
                paths.add(drawPath)
            }
            else -> return false
        }

        invalidate()
        return true
    }

    private fun setUpDrawing() {
        drawPath = FingerPath(strokeColor, strokeWidth)
        //canvas = Canvas(canvasBitmap)
        drawPaint = Paint()
        //drawPaint.strokeWidth = strokeWidth
        drawPaint.color = strokeColor
        drawPaint.style = Paint.Style.STROKE
        drawPaint.strokeJoin = Paint.Join.ROUND
        drawPaint.strokeCap = Paint.Cap.ROUND
        //canvas.drawBitmap(canvasBitmap, 0F, 0F, drawPaint)

        canvasPaint = Paint(Paint.DITHER_FLAG)
    }

    internal class FingerPath(val strokeColor: Int, val strokeWidth: Float): Path() {}
}