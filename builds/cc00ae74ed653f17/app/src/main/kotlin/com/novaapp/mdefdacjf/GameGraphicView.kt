package com.novaapp.mdefdacjf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import java.util.Random

class GameGraphicView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val random = Random(42)
    private var animProgress = 0f

    init {
        // Continuous animation loop for motion blur and rain effect
        post(object : Runnable {
            override fun run() {
                animProgress += 0.05f
                if (animProgress > 100f) animProgress = 0f
                invalidate()
                postDelayed(this, 16)
            }
        })
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        // 1. Dark moody forest background & wet misty atmosphere
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#050B14")
        canvas.drawRect(0f, 0f, w, h, paint)

        // Wet asphalt road perspective (vanishing point in upper center)
        val cx = w / 2f
        val horizonY = h * 0.35f

        paint.color = Color.parseColor("#0D131A")
        path.reset()
        path.moveTo(cx, horizonY)
        path.lineTo(w, h)
        path.lineTo(0f, h)
        path.close()
        canvas.drawPath(path, paint)

        // Road wet glowing reflection streaks
        paint.color = Color.parseColor("#152238")
        paint.strokeWidth = 3f
        for (i in -5..5) {
            val startX = cx + i * (w / 10f)
            val endX = cx + i * (w / 3f) + (animProgress * 10f % 50f)
            canvas.drawLine(cx, horizonY, endX, h, paint)
        }

        // 2. Dense glowing pine forest on sides with mist
        paint.color = Color.parseColor("#08120E")
        path.reset()
        path.moveTo(0f, horizonY)
        var currentX = 0f
        while (currentX < w * 0.35f) {
            path.lineTo(currentX, horizonY - 40f - (currentX % 30f))
            currentX += 40f
        }
        path.lineTo(0f, h)
        path.close()
        canvas.drawPath(path, paint)

        path.reset()
        path.moveTo(w, horizonY)
        currentX = w
        while (currentX > w * 0.65f) {
            path.lineTo(currentX, horizonY - 40f - ((w - currentX) % 30f))
            currentX -= 40f
        }
        path.lineTo(w, h)
        path.close()
        canvas.drawPath(path, paint)

        // 3. Cinematic Silver Nissan GT-R Racing Car (Rear View, Driving Away)
        val carCenterY = h * 0.68f
        val carWidth = w * 0.55f
        val carHeight = h * 0.45f
        val left = cx - carWidth / 2f
        val right = cx + carWidth / 2f
        val top = carCenterY - carHeight / 2f
        val bottom = carCenterY + carHeight / 2f

        // Car Body Shadow / Glow on wet road
        paint.shader = RadialGradient(cx, bottom, carWidth * 0.6f, Color.parseColor("#00E5FF"), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, bottom, carWidth * 0.5f, paint)
        paint.shader = null

        // Main Silver Metallic Body
        paint.color = Color.parseColor("#CFD8DC")
        path.reset()
        path.moveTo(cx, top - carHeight * 0.2f) // Roof peak
        path.lineTo(left + carWidth * 0.15f, top + carHeight * 0.2f)
        path.lineTo(left, bottom)
        path.lineTo(right, bottom)
        path.lineTo(right - carWidth * 0.15f, top + carHeight * 0.2f)
        path.close()
        canvas.drawPath(path, paint)

        // Blue Racing Stripes over body
        paint.color = Color.parseColor("#00E5FF")
        canvas.drawRect(cx - carWidth * 0.08f, top, cx - carWidth * 0.02f, bottom, paint)
        canvas.drawRect(cx + carWidth * 0.02f, top, cx + carWidth * 0.08f, bottom, paint)

        // Rear window with reflection
        paint.color = Color.parseColor("#111822")
        path.reset()
        path.moveTo(cx, top + carHeight * 0.05f)
        path.lineTo(left + carWidth * 0.25f, top + carHeight * 0.25f)
        path.lineTo(right - carWidth * 0.25f, top + carHeight * 0.25f)
        path.close()
        canvas.drawPath(path, paint)

        // Glowing Iconic Quad Taillights (Red LED rings)
        paint.color = Color.parseColor("#FF1744")
        paint.style = Paint.Style.FILL
        // Left outer & inner
        canvas.drawCircle(left + carWidth * 0.22f, bottom - carHeight * 0.15f, 18f, paint)
        canvas.drawCircle(left + carWidth * 0.38f, bottom - carHeight * 0.15f, 18f, paint)
        // Right outer & inner
        canvas.drawCircle(right - carWidth * 0.38f, bottom - carHeight * 0.15f, 18f, paint)
        canvas.drawCircle(right - carWidth * 0.22f, bottom - carHeight * 0.15f, 18f, paint)

        // Taillight Glow Bloom Effect
        paint.color = Color.parseColor("#66FF1744")
        canvas.drawCircle(left + carWidth * 0.22f, bottom - carHeight * 0.15f, 45f, paint)
        canvas.drawCircle(left + carWidth * 0.38f, bottom - carHeight * 0.15f, 45f, paint)
        canvas.drawCircle(right - carWidth * 0.38f, bottom - carHeight * 0.15f, 45f, paint)
        canvas.drawCircle(right - carWidth * 0.22f, bottom - carHeight * 0.15f, 45f, paint)

        // Rear Bumper & Exhaust
        paint.color = Color.parseColor("#263238")
        canvas.drawRect(left + carWidth * 0.2f, bottom - carHeight * 0.05f, right - carWidth * 0.2f, bottom, paint)
        paint.color = Color.parseColor("#37474F")
        canvas.drawCircle(left + carWidth * 0.3f, bottom, 12f, paint)
        canvas.drawCircle(right - carWidth * 0.3f, bottom, 12f, paint)

        // 4. Speed Motion Blur Rain Streaks
        paint.color = Color.parseColor("#33FFFFFF")
        paint.strokeWidth = 2f
        for (i in 0..30) {
            val rx = (i * 73f) % w
            val ry = ((i * 123f) + (animProgress * 80f)) % h
            canvas.drawLine(rx, ry, rx - 5f, ry + 40f, paint)
        }
    }
}