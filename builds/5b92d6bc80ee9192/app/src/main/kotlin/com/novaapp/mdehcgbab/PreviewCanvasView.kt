package com.novaapp.mdehcgbab

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.sin

class PreviewCanvasView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectF = RectF()

    var activeClip: ClipItem? = null
    var currentTimeSec: Float = 0f
    var isPlaying: Boolean = false

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        // Background monitor area
        paint.color = Color.parseColor("#0C0C10")
        canvas.drawRect(0f, 0f, w, h, paint)

        val clip = activeClip
        if (clip == null) {
            paint.color = Color.parseColor("#64748B")
            paint.textSize = 34f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("কোনো ক্লিপ নির্বাচন করা হয়নি", w / 2, h / 2, paint)
            return
        }

        // Clip Render Box
        val boxWidth = w * 0.82f
        val boxHeight = h * 0.70f
        val left = (w - boxWidth) / 2
        val top = (h - boxHeight) / 2
        rectF.set(left, top, left + boxWidth, top + boxHeight)

        // Filter / Background color emulation
        paint.style = Paint.Style.FILL
        when {
            clip.isGreenScreen -> paint.color = Color.parseColor("#059669")
            clip.filterName == "Cinematic" -> paint.color = Color.parseColor("#0F3460")
            clip.filterName == "Vintage" -> paint.color = Color.parseColor("#78350F")
            clip.filterName == "Bright" -> paint.color = Color.parseColor("#F59E0B")
            clip.filterName == "Cyberpunk" -> paint.color = Color.parseColor("#831843")
            clip.filterName == "Black & White" -> paint.color = Color.parseColor("#374151")
            else -> paint.color = Color.parseColor("#1F2937")
        }
        canvas.drawRoundRect(rectF, 24f, 24f, paint)

        // Effect simulation with animated pulse
        val animOffset = if (isPlaying) sin(currentTimeSec.toDouble() * 6.0).toFloat() * 12f else 0f
        if (clip.effectName == "Glitch" || clip.effectName == "Shake") {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 6f
            paint.color = Color.parseColor("#FF0055")
            canvas.drawRoundRect(rectF.left + animOffset, rectF.top, rectF.right + animOffset, rectF.bottom, 24f, 24f, paint)
        } else if (clip.effectName == "Blur") {
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(120, 255, 255, 255)
            canvas.drawRoundRect(rectF, 24f, 24f, paint)
        }

        // Inner Clip Preview Graphics
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        paint.textSize = 42f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(clip.title, w / 2, top + 90f, paint)

        paint.textSize = 28f
        paint.color = Color.parseColor("#00E5FF")
        val speedText = "গতি: ${clip.speed}x | রিভার্স: ${if (clip.isReversed) "চালু" else "বন্ধ"}"
        canvas.drawText(speedText, w / 2, top + 150f, paint)

        val metaText = "ফিল্টার: ${clip.filterName} | ইফেক্ট: ${clip.effectName} | ট্রানজিশন: ${clip.transitionName}"
        paint.color = Color.parseColor("#CBD5E1")
        paint.textSize = 25f
        canvas.drawText(metaText, w / 2, top + 200f, paint)

        // Green Screen / Keyframe badges
        var badgeY = top + 260f
        if (clip.isGreenScreen) {
            paint.color = Color.parseColor("#10B981")
            canvas.drawText("✓ গ্রীন স্ক্রিন ব্যাকগ্রাউন্ড রিমুভড", w / 2, badgeY, paint)
            badgeY += 40f
        }
        if (clip.hasKeyframe) {
            paint.color = Color.parseColor("#FBBF24")
            canvas.drawText("◆ ক্যি-ফ্রেম অ্যানিমেশন সক্রিয়", w / 2, badgeY, paint)
            badgeY += 40f
        }

        // Text / Auto Caption Layer Rendering
        if (clip.textContent.isNotEmpty()) {
            paint.color = Color.YELLOW
            paint.textSize = 38f
            paint.setShadowLayer(8f, 0f, 0f, Color.BLACK)
            canvas.drawText("“${clip.textContent}”", w / 2, top + boxHeight - 50f, paint)
            paint.clearShadowLayer()
        }

        // Time indicator
        paint.color = Color.parseColor("#94A3B8")
        paint.textSize = 26f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(String.format("টাইমলাইন: %.1f সে.", currentTimeSec), 28f, h - 22f, paint)
    }
}