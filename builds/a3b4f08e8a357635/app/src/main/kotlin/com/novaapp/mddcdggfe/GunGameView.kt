package com.novaapp.mddcdggfe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class GunGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Target(
        var x: Float,
        var y: Float,
        var radius: Float,
        var speedX: Float,
        var speedY: Float,
        var type: Int, // 0: standard (red), 1: bonus/fast (gold), 2: bomb/hazard (dark)
        var alive: Boolean = true
    )

    data class Particle(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var alpha: Int,
        var color: Int,
        var size: Float
    )

    data class FloatingText(
        var text: String,
        var x: Float,
        var y: Float,
        var alpha: Int,
        var color: Int
    )

    var onScoreChanged: ((Int) -> Unit)? = null
    var onAmmoChanged: ((Int, Int) -> Unit)? = null
    var onGameOver: ((Int) -> Unit)? = null

    private val maxAmmo = 6
    private var ammo = maxAmmo
    private var score = 0
    private var isReloading = false
    private var reloadStartTime = 0L
    private val reloadDuration = 1000L

    private var isPlaying = false
    private val targets = mutableListOf<Target>()
    private val particles = mutableListOf<Particle>()
    private val floatTexts = mutableListOf<FloatingText>()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    private var lastSpawnTime = 0L
    private var recoilOffset = 0f
    private var muzzleFlashTime = 0L

    fun startGame() {
        score = 0
        ammo = maxAmmo
        isReloading = false
        isPlaying = true
        targets.clear()
        particles.clear()
        floatTexts.clear()
        onScoreChanged?.invoke(score)
        onAmmoChanged?.invoke(ammo, maxAmmo)
        invalidate()
    }

    fun stopGame() {
        isPlaying = false
        onGameOver?.invoke(score)
    }

    fun reload() {
        if (ammo < maxAmmo && !isReloading && isPlaying) {
            isReloading = true
            reloadStartTime = SystemClock.uptimeMillis()
            floatTexts.add(FloatingText("RELOADING...", width / 2f, height * 0.7f, 255, Color.YELLOW))
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (!isPlaying) return true

            if (isReloading) {
                return true
            }

            if (ammo <= 0) {
                floatTexts.add(FloatingText("EMPTY!", event.x, event.y, 255, Color.RED))
                invalidate()
                return true
            }

            // Fire gun
            ammo--
            onAmmoChanged?.invoke(ammo, maxAmmo)
            recoilOffset = 25f
            muzzleFlashTime = SystemClock.uptimeMillis()

            var hitSomething = false
            for (t in targets.reversed()) {
                if (!t.alive) continue
                val dx = event.x - t.x
                val dy = event.y - t.y
                if (dx * dx + dy * dy <= t.radius * t.radius) {
                    t.alive = false
                    hitSomething = true
                    handleTargetHit(t, event.x, event.y)
                    break
                }
            }

            if (!hitSomething) {
                // Bullet hole smoke
                spawnParticles(event.x, event.y, 6, Color.LTGRAY)
            }

            invalidate()
            return true
        }
        return super.onTouchEvent(event)
    }

    private fun handleTargetHit(target: Target, hitX: Float, hitY: Float) {
        when (target.type) {
            0 -> {
                score += 100
                floatTexts.add(FloatingText("+100", hitX, hitY, 255, Color.GREEN))
                spawnParticles(target.x, target.y, 18, Color.RED)
            }
            1 -> {
                score += 300
                floatTexts.add(FloatingText("+300!", hitX, hitY, 255, Color.YELLOW))
                spawnParticles(target.x, target.y, 24, Color.YELLOW)
            }
            2 -> {
                score = (score - 200).coerceAtLeast(0)
                floatTexts.add(FloatingText("HAZARD! -200", hitX, hitY, 255, Color.RED))
                spawnParticles(target.x, target.y, 20, Color.DKGRAY)
            }
        }
        onScoreChanged?.invoke(score)
    }

    private fun spawnParticles(x: Float, y: Float, count: Int, color: Int) {
        for (i in 0 until count) {
            val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
            val speed = Random.nextFloat() * 12f + 2f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    alpha = 255,
                    color = color,
                    size = Random.nextFloat() * 8f + 4f
                )
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val now = SystemClock.uptimeMillis()

        // Handle Reload state
        if (isReloading) {
            val elapsed = now - reloadStartTime
            if (elapsed >= reloadDuration) {
                ammo = maxAmmo
                isReloading = false
                onAmmoChanged?.invoke(ammo, maxAmmo)
            }
        }

        // Spawn targets
        if (isPlaying && now - lastSpawnTime > 750) {
            lastSpawnTime = now
            if (targets.size < 6 && width > 0 && height > 0) {
                val r = Random.nextFloat() * 20f + 45f
                val typeRoll = Random.nextInt(100)
                val type = when {
                    typeRoll < 20 -> 1 // 20% bonus
                    typeRoll < 35 -> 2 // 15% hazard
                    else -> 0          // 65% standard
                }
                val speedMult = if (type == 1) 2.2f else 1.2f
                val sx = (Random.nextFloat() * 6f + 2f) * if (Random.nextBoolean()) 1 else -1
                val sy = (Random.nextFloat() * 4f + 2f) * if (Random.nextBoolean()) 1 else -1

                targets.add(
                    Target(
                        x = Random.nextFloat() * (width - r * 2) + r,
                        y = Random.nextFloat() * (height * 0.5f) + r + 50f,
                        radius = r,
                        speedX = sx * speedMult,
                        speedY = sy * speedMult,
                        type = type
                    )
                )
            }
        }

        // Draw crosshair background grid
        paint.color = Color.parseColor("#1AFFFFFF")
        paint.strokeWidth = 1f
        val step = 100f
        var gx = 0f
        while (gx < width) {
            canvas.drawLine(gx, 0f, gx, height.toFloat(), paint)
            gx += step
        }
        var gy = 0f
        while (gy < height) {
            canvas.drawLine(0f, gy, width.toFloat(), gy, paint)
            gy += step
        }

        // Update & Draw Targets
        val targetIter = targets.iterator()
        while (targetIter.hasNext()) {
            val t = targetIter.next()
            if (!t.alive) {
                targetIter.remove()
                continue
            }

            t.x += t.speedX
            t.y += t.speedY

            if (t.x - t.radius < 0 || t.x + t.radius > width) {
                t.speedX = -t.speedX
                t.x = t.x.coerceIn(t.radius, width - t.radius)
            }
            if (t.y - t.radius < 40f || t.y + t.radius > height * 0.75f) {
                t.speedY = -t.speedY
                t.y = t.y.coerceIn(t.radius + 40f, height * 0.75f - t.radius)
            }

            drawTarget(canvas, t)
        }

        // Draw Particles
        val partIter = particles.iterator()
        while (partIter.hasNext()) {
            val p = partIter.next()
            p.x += p.vx
            p.y += p.vy
            p.alpha -= 10
            if (p.alpha <= 0) {
                partIter.remove()
                continue
            }
            paint.color = p.color
            paint.alpha = p.alpha
            paint.style = Paint.Style.FILL
            canvas.drawCircle(p.x, p.y, p.size, paint)
        }

        // Draw Floating Texts
        val txtIter = floatTexts.iterator()
        while (txtIter.hasNext()) {
            val ft = txtIter.next()
            ft.y -= 2.5f
            ft.alpha -= 7
            if (ft.alpha <= 0) {
                txtIter.remove()
                continue
            }
            paint.color = ft.color
            paint.alpha = ft.alpha
            paint.textSize = 36f
            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.CENTER
            paint.isFakeBoldText = true
            canvas.drawText(ft.text, ft.x, ft.y, paint)
        }

        // Gun Render at the bottom center
        drawGun(canvas, now)

        if (isPlaying) {
            postInvalidateOnAnimation()
        }
    }

    private fun drawTarget(canvas: Canvas, t: Target) {
        val outerColor = when (t.type) {
            1 -> Color.parseColor("#FFD700")
            2 -> Color.parseColor("#212121")
            else -> Color.parseColor("#E53935")
        }
        val innerColor = when (t.type) {
            1 -> Color.WHITE
            2 -> Color.parseColor("#D32F2F")
            else -> Color.WHITE
        }

        paint.style = Paint.Style.FILL
        paint.color = outerColor
        paint.alpha = 255
        canvas.drawCircle(t.x, t.y, t.radius, paint)

        paint.color = innerColor
        canvas.drawCircle(t.x, t.y, t.radius * 0.65f, paint)

        paint.color = outerColor
        canvas.drawCircle(t.x, t.y, t.radius * 0.35f, paint)

        // Bullseye cross
        ringPaint.color = innerColor
        ringPaint.strokeWidth = 3f
        canvas.drawLine(t.x - t.radius, t.y, t.x + t.radius, t.y, ringPaint)
        canvas.drawLine(t.x, t.y - t.radius, t.x, t.y + t.radius, ringPaint)
    }

    private fun drawGun(canvas: Canvas, now: Long) {
        val centerX = width / 2f
        val baseY = height.toFloat()

        if (recoilOffset > 0) {
            recoilOffset -= 2.5f
            if (recoilOffset < 0) recoilOffset = 0f
        }

        val gunTop = baseY - 220f + recoilOffset

        // Muzzle Flash
        if (now - muzzleFlashTime < 60) {
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#FFFF00")
            canvas.drawCircle(centerX, gunTop - 30f, 60f, paint)
            paint.color = Color.parseColor("#FF5722")
            canvas.drawCircle(centerX, gunTop - 30f, 35f, paint)
        }

        // Gun Barrel
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#37474F")
        val barrelRect = RectF(centerX - 24f, gunTop, centerX + 24f, baseY)
        canvas.drawRoundRect(barrelRect, 10f, 10f, paint)

        // Inner Slide
        paint.color = Color.parseColor("#263238")
        val innerRect = RectF(centerX - 14f, gunTop + 10f, centerX + 14f, baseY)
        canvas.drawRoundRect(innerRect, 6f, 6f, paint)

        // Gun Sight
        paint.color = Color.parseColor("#00E676")
        canvas.drawCircle(centerX, gunTop + 8f, 5f, paint)
    }
}