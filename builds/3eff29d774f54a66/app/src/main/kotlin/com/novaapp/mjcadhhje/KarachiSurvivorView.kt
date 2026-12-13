package com.novaapp.mjcadhhje

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class KarachiSurvivorView(
    context: Context,
    private val onGameEndListener: (score: Int, daySurvived: Int) -> Unit,
    private val onStatsUpdateListener: (hp: Int, day: Int, biryaniKits: Int, score: Int) -> Unit
) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    private var gameThread: Thread? = null
    @Volatile
    private var isPlaying = false

    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFD54F.toInt() }
    private val playerGunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
        strokeWidth = 14f
        strokeCap = Paint.Cap.ROUND
    }
    private val zombiePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val zombieEyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.RED }
    private val bulletPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFEB3B.toInt() }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 38f
        isFakeBoldText = true
    }
    private val landmarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x33FFFFFF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val rickshawPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF2E7D32.toInt()
        style = Paint.Style.FILL
    }
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Joystick styling paints
    private val joystickBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x55000000.toInt()
        style = Paint.Style.FILL
    }
    private val joystickStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x99FFB300.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val joystickAimStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x99E53935.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val joystickKnobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCCFFB300.toInt()
        style = Paint.Style.FILL
    }
    private val joystickAimKnobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCCE53935.toInt()
        style = Paint.Style.FILL
    }
    private val joystickLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCCFFFFFF.toInt()
        textSize = 28f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    // Player state
    var playerX = 500f
    var playerY = 900f
    val playerRadius = 36f
    var playerAngle = 0f
    var playerHp = 100
    val maxHp = 100
    var biryaniPacks = 2
    var score = 0
    var wave = 1

    private var currentSectorIndex = 0
    val sectors = KarachiSector.values()

    private val zombies = CopyOnWriteArrayList<Zombie>()
    private val bullets = CopyOnWriteArrayList<Bullet>()
    private val particles = CopyOnWriteArrayList<Particle>()

    private var lastSpawnTime = 0L
    private var lastShotTime = 0L
    private var zombieIdCounter = 0L

    // Permanent Two Joysticks Setup
    private val joystickRadius = 110f
    private val knobMaxDistance = 90f

    // Left Joystick: Movement
    private var moveBaseX = 180f
    private var moveBaseY = 0f
    private var moveKnobX = 180f
    private var moveKnobY = 0f
    private var moveTouchPointerId = -1

    // Right Joystick: Aim & Shoot (only shoots when engaged)
    private var aimBaseX = 0f
    private var aimBaseY = 0f
    private var aimKnobX = 0f
    private var aimKnobY = 0f
    private var aimTouchPointerId = -1
    private var isAiming = false
    private var aimAngle = 0f

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        initPositions()
        resumeGame()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        initPositions()
    }

    private fun initPositions() {
        if (width > 0 && height > 0) {
            if (playerX == 500f && playerY == 900f) {
                playerX = (width / 2).toFloat()
                playerY = (height / 2).toFloat()
            }
            val bottomMargin = 220f
            moveBaseX = 170f
            moveBaseY = height - bottomMargin
            moveKnobX = moveBaseX
            moveKnobY = moveBaseY

            aimBaseX = width - 170f
            aimBaseY = height - bottomMargin
            aimKnobX = aimBaseX
            aimKnobY = aimBaseY
        }
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        pauseGame()
    }

    fun resumeGame() {
        if (!isPlaying) {
            isPlaying = true
            gameThread = Thread(this)
            gameThread?.start()
        }
    }

    fun pauseGame() {
        isPlaying = false
        try {
            gameThread?.join(500)
        } catch (_: InterruptedException) {}
        gameThread = null
    }

    override fun run() {
        var lastTime = System.currentTimeMillis()
        while (isPlaying) {
            val now = System.currentTimeMillis()
            val dt = (now - lastTime).coerceAtMost(50)
            lastTime = now

            update(dt)
            drawFrame()

            try {
                Thread.sleep(16)
            } catch (_: InterruptedException) {}
        }
    }

    private fun update(dt: Long) {
        if (playerHp <= 0) {
            isPlaying = false
            post { onGameEndListener(score, wave) }
            return
        }

        // Left Joystick: Move Survivor
        if (moveTouchPointerId != -1) {
            val dx = moveKnobX - moveBaseX
            val dy = moveKnobY - moveBaseY
            val dist = hypot(dx, dy)
            if (dist > 10f) {
                val speed = 8.0f * (dist / knobMaxDistance).coerceIn(0.1f, 1f)
                val nx = dx / dist
                val ny = dy / dist
                playerX = (playerX + nx * speed).coerceIn(playerRadius + 10f, width - playerRadius - 10f)
                playerY = (playerY + ny * speed).coerceIn(playerRadius + 10f, height - playerRadius - 10f)
                if (!isAiming) {
                    playerAngle = atan2(ny, nx)
                }
            }
        }

        // Right Joystick: Aim and continuous firing (unlimited ammo)
        if (isAiming) {
            playerAngle = aimAngle
            val now = System.currentTimeMillis()
            if (now - lastShotTime >= 150L) {
                lastShotTime = now
                val speed = 25f
                val vx = cos(aimAngle) * speed
                val vy = sin(aimAngle) * speed
                bullets.add(Bullet(playerX, playerY, vx, vy, 45f))
            }
        }

        // Sector advancement every 120 points
        val targetSector = (score / 120).coerceAtMost(sectors.size - 1)
        if (targetSector != currentSectorIndex) {
            currentSectorIndex = targetSector
            wave = currentSectorIndex + 1
        }

        // Spawn Karachi Infected
        val now = System.currentTimeMillis()
        val spawnInterval = (2200 - (wave * 350)).coerceAtLeast(650)
        if (now - lastSpawnTime > spawnInterval && zombies.size < (8 + wave * 3)) {
            lastSpawnTime = now
            spawnZombie()
        }

        // Update bullets
        val bulletsIterator = bullets.iterator()
        while (bulletsIterator.hasNext()) {
            val b = bulletsIterator.next()
            b.x += b.vx
            b.y += b.vy
            if (b.x < -20 || b.x > width + 20 || b.y < -20 || b.y > height + 20) {
                b.active = false
            }

            // Hit detection
            if (b.active) {
                for (z in zombies) {
                    if (hypot(z.x - b.x, z.y - b.y) <= z.radius + 10f) {
                        b.active = false
                        spawnParticles(b.x, b.y, Color.RED, 5)
                        if (z.takeDamage(b.damage)) {
                            zombies.remove(z)
                            score += when (z.type) {
                                ZombieType.RUNNER -> 15
                                ZombieType.SHAMBLER -> 10
                                ZombieType.DROWNED -> 25
                                ZombieType.MUTANT -> 50
                            }
                        }
                        break
                    }
                }
            }
        }
        bullets.removeAll { !it.active }

        // Update Zombies
        for (z in zombies) {
            val toPlayerX = playerX - z.x
            val toPlayerY = playerY - z.y
            val d = hypot(toPlayerX, toPlayerY)
            if (d > 2f) {
                z.x += (toPlayerX / d) * z.speed
                z.y += (toPlayerY / d) * z.speed
            }

            // Zombie bites player
            if (d < (z.radius + playerRadius)) {
                playerHp -= 1
                spawnParticles(playerX, playerY, Color.RED, 2)
            }
        }

        // Update particles
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.x += p.vx
            p.y += p.vy
            p.alpha -= 12
            if (p.alpha <= 0) {
                particles.remove(p)
            }
        }

        post {
            onStatsUpdateListener(playerHp, wave, biryaniPacks, score)
        }
    }

    private fun spawnZombie() {
        val side = Random.nextInt(4)
        var sx = 0f
        var sy = 0f
        when (side) {
            0 -> { sx = Random.nextFloat() * width; sy = -40f }
            1 -> { sx = width + 40f; sy = Random.nextFloat() * height }
            2 -> { sx = Random.nextFloat() * width; sy = height + 40f }
            3 -> { sx = -40f; sy = Random.nextFloat() * height }
        }

        val type = when {
            wave >= 4 && Random.nextFloat() < 0.2f -> ZombieType.MUTANT
            wave >= 3 && Random.nextFloat() < 0.35f -> ZombieType.DROWNED
            wave >= 2 && Random.nextFloat() < 0.45f -> ZombieType.RUNNER
            else -> ZombieType.SHAMBLER
        }

        zombies.add(Zombie(zombieIdCounter++, sx, sy, type, type.maxHp, type.maxHp, type.speed, type.radius))
    }

    private fun spawnParticles(x: Float, y: Float, color: Int, count: Int) {
        for (i in 0 until count) {
            val angle = Random.nextFloat() * 6.28f
            val speed = Random.nextFloat() * 6f + 2f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    alpha = 255,
                    color = color,
                    radius = Random.nextFloat() * 5f + 3f
                )
            )
        }
    }

    private fun drawFrame() {
        if (!holder.surface.isValid) return
        val canvas: Canvas = holder.lockCanvas() ?: return

        try {
            val sector = sectors[currentSectorIndex]
            canvas.drawColor(sector.bgTint)

            // Scenery & roads
            drawCityScenery(canvas)

            // Bullets
            for (b in bullets) {
                canvas.drawCircle(b.x, b.y, 6f, bulletPaint)
            }

            // Zombies
            for (z in zombies) {
                zombiePaint.color = z.type.color
                canvas.drawCircle(z.x, z.y, z.radius, zombiePaint)

                // Face / Eyes
                val zAngle = atan2(playerY - z.y, playerX - z.x)
                val ex = z.x + cos(zAngle) * (z.radius * 0.6f)
                val ey = z.y + sin(zAngle) * (z.radius * 0.6f)
                canvas.drawCircle(ex, ey, 6f, zombieEyePaint)

                // Zombie Health bar
                val barW = z.radius * 2f
                val barH = 7f
                val bx = z.x - z.radius
                val by = z.y - z.radius - 14f
                val hpRatio = (z.hp / z.maxHp).coerceIn(0f, 1f)
                bulletPaint.color = Color.DKGRAY
                canvas.drawRect(bx, by, bx + barW, by + barH, bulletPaint)
                bulletPaint.color = 0xFF64DD17.toInt()
                canvas.drawRect(bx, by, bx + (barW * hpRatio), by + barH, bulletPaint)
            }

            // Particles
            for (p in particles) {
                particlePaint.color = p.color
                particlePaint.alpha = p.alpha
                canvas.drawCircle(p.x, p.y, p.radius, particlePaint)
            }

            // Draw Player Survivor
            val gx = playerX + cos(playerAngle) * 44f
            val gy = playerY + sin(playerAngle) * 44f
            canvas.drawLine(playerX, playerY, gx, gy, playerGunPaint)
            canvas.drawCircle(playerX, playerY, playerRadius, playerPaint)

            // Player detail
            playerGunPaint.color = 0xFF1565C0.toInt()
            canvas.drawCircle(playerX, playerY, playerRadius * 0.5f, playerGunPaint)

            // Draw Both Permanent Joysticks
            drawPermanentJoysticks(canvas)

            // District HUD watermark
            textPaint.color = 0x88FFFFFF.toInt()
            textPaint.textSize = 34f
            canvas.drawText("Karachi District: " + sector.sectorName, 30f, 180f, textPaint)

        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    private fun drawPermanentJoysticks(canvas: Canvas) {
        // Move Joystick (Left)
        canvas.drawCircle(moveBaseX, moveBaseY, joystickRadius, joystickBasePaint)
        canvas.drawCircle(moveBaseX, moveBaseY, joystickRadius, joystickStrokePaint)
        canvas.drawCircle(moveKnobX, moveKnobY, 44f, joystickKnobPaint)
        canvas.drawText("MOVE", moveBaseX, moveBaseY + joystickRadius + 38f, joystickLabelPaint)

        // Aim & Shoot Joystick (Right)
        canvas.drawCircle(aimBaseX, aimBaseY, joystickRadius, joystickBasePaint)
        canvas.drawCircle(aimBaseX, aimBaseY, joystickRadius, joystickAimStrokePaint)
        canvas.drawCircle(aimKnobX, aimKnobY, 44f, joystickAimKnobPaint)
        canvas.drawText("AIM / FIRE", aimBaseX, aimBaseY + joystickRadius + 38f, joystickLabelPaint)
    }

    private fun drawCityScenery(canvas: Canvas) {
        landmarkPaint.color = 0x22FFFFFF.toInt()
        val midX = width / 2f
        for (y in 0..height step 100) {
            canvas.drawLine(midX, y.toFloat(), midX, y + 45f, landmarkPaint)
        }

        rickshawPaint.color = 0x442E7D32.toInt()
        val rickshawRect = RectF(90f, 260f, 210f, 390f)
        canvas.drawRoundRect(rickshawRect, 12f, 12f, rickshawPaint)
        textPaint.color = 0x55FFFFFF.toInt()
        textPaint.textSize = 22f
        canvas.drawText("RICKSHAW", 100f, 330f, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val actionMasked = event.actionMasked
        val actionIndex = event.actionIndex

        when (actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val pointerId = event.getPointerId(actionIndex)
                val x = event.getX(actionIndex)
                val y = event.getY(actionIndex)

                val distToMove = hypot(x - moveBaseX, y - moveBaseY)
                val distToAim = hypot(x - aimBaseX, y - aimBaseY)

                if (distToMove < (joystickRadius + 50f) && moveTouchPointerId == -1) {
                    moveTouchPointerId = pointerId
                    updateMoveKnob(x, y)
                } else if (distToAim < (joystickRadius + 50f) && aimTouchPointerId == -1) {
                    aimTouchPointerId = pointerId
                    updateAimKnob(x, y)
                } else {
                    // Half-screen heuristic for comfortable touches
                    if (x < width / 2f && moveTouchPointerId == -1) {
                        moveTouchPointerId = pointerId
                        updateMoveKnob(x, y)
                    } else if (x >= width / 2f && aimTouchPointerId == -1) {
                        aimTouchPointerId = pointerId
                        updateAimKnob(x, y)
                    }
                }
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val pid = event.getPointerId(i)
                    val px = event.getX(i)
                    val py = event.getY(i)
                    if (pid == moveTouchPointerId) {
                        updateMoveKnob(px, py)
                    } else if (pid == aimTouchPointerId) {
                        updateAimKnob(px, py)
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val pointerId = event.getPointerId(actionIndex)
                if (pointerId == moveTouchPointerId) {
                    moveTouchPointerId = -1
                    moveKnobX = moveBaseX
                    moveKnobY = moveBaseY
                }
                if (pointerId == aimTouchPointerId) {
                    aimTouchPointerId = -1
                    isAiming = false
                    aimKnobX = aimBaseX
                    aimKnobY = aimBaseY
                }
            }
            MotionEvent.ACTION_CANCEL -> {
                moveTouchPointerId = -1
                aimTouchPointerId = -1
                isAiming = false
                moveKnobX = moveBaseX
                moveKnobY = moveBaseY
                aimKnobX = aimBaseX
                aimKnobY = aimBaseY
            }
        }
        return true
    }

    private fun updateMoveKnob(touchX: Float, touchY: Float) {
        val dx = touchX - moveBaseX
        val dy = touchY - moveBaseY
        val dist = hypot(dx, dy)
        if (dist <= knobMaxDistance) {
            moveKnobX = touchX
            moveKnobY = touchY
        } else {
            val angle = atan2(dy, dx)
            moveKnobX = moveBaseX + cos(angle) * knobMaxDistance
            moveKnobY = moveBaseY + sin(angle) * knobMaxDistance
        }
    }

    private fun updateAimKnob(touchX: Float, touchY: Float) {
        val dx = touchX - aimBaseX
        val dy = touchY - aimBaseY
        val dist = hypot(dx, dy)
        if (dist > 8f) {
            isAiming = true
            aimAngle = atan2(dy, dx)
        }
        if (dist <= knobMaxDistance) {
            aimKnobX = touchX
            aimKnobY = touchY
        } else {
            val angle = atan2(dy, dx)
            aimKnobX = aimBaseX + cos(angle) * knobMaxDistance
            aimKnobY = aimBaseY + sin(angle) * knobMaxDistance
        }
    }

    fun consumeBiryani() {
        if (biryaniPacks > 0 && playerHp < maxHp) {
            biryaniPacks--
            playerHp = (playerHp + 45).coerceAtMost(maxHp)
            spawnParticles(playerX, playerY, 0xFFFFB300.toInt(), 16)
        }
    }

    fun restart() {
        playerHp = maxHp
        biryaniPacks = 2
        score = 0
        wave = 1
        currentSectorIndex = 0
        zombies.clear()
        bullets.clear()
        particles.clear()
        isAiming = false
        moveTouchPointerId = -1
        aimTouchPointerId = -1
        playerX = (width / 2).toFloat()
        playerY = (height / 2).toFloat()
        moveKnobX = moveBaseX
        moveKnobY = moveBaseY
        aimKnobX = aimBaseX
        aimKnobY = aimBaseY
        resumeGame()
    }
}