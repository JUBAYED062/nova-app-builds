package com.novaapp.mjcadhhje

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class KarachiSurvivorView(
    context: Context,
    private val onGameEndListener: (score: Int, wave: Int) -> Unit,
    private val onStatsUpdateListener: (hp: Int, wave: Int, biryaniKits: Int, score: Int) -> Unit
) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    private var gameThread: Thread? = null
    @Volatile
    private var isPlaying = false

    // 3D Human rendering paints
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x88000000.toInt()
        style = Paint.Style.FILL
    }
    private val fleshPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val clothPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val clothDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val hairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1C130D.toInt()
        style = Paint.Style.FILL
    }
    private val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF1744.toInt()
        style = Paint.Style.FILL
    }
    private val axeHandlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF8D5832.toInt()
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
    }
    private val axeBladePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFCCCCCC.toInt()
        style = Paint.Style.FILL
    }
    private val axeEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val bloodPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Flashlight & Night Darkness
    private val groundTilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }

    // Two Joysticks Paint
    private val joystickBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x44000000.toInt()
        style = Paint.Style.FILL
    }
    private val joystickStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xAAFFB300.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val joystickAimStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xAAE53935.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val joystickKnobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDDFFB300.toInt()
        style = Paint.Style.FILL
    }
    private val joystickAimKnobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDDE53935.toInt()
        style = Paint.Style.FILL
    }
    private val joystickLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xEEFFFFFF.toInt()
        textSize = 28f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    // Player (Human survivor with axe)
    var playerX = 400f
    var playerY = 800f
    var playerAngle = 0f
    var playerHp = 100
    val maxHp = 100
    var biryaniPacks = 2
    var score = 0
    var wave = 1
    private var playerRunPhase = 0f
    private var isPlayerMoving = false

    val sectors = KarachiSector.values()
    private var currentSectorIndex = 0

    // Entities
    private val zombies = CopyOnWriteArrayList<Zombie3D>()
    private val axes = CopyOnWriteArrayList<ThrownAxe>()
    private val bloodParticles = CopyOnWriteArrayList<BloodParticle>()

    private var lastSpawnTime = 0L
    private var lastThrowTime = 0L
    private var zombieIdCounter = 0L

    // Dual Joystick State
    private val joystickRadius = 110f
    private val knobMaxDistance = 90f

    // Left Joystick: Move & Run
    private var moveBaseX = 170f
    private var moveBaseY = 0f
    private var moveKnobX = 170f
    private var moveKnobY = 0f
    private var moveTouchPointerId = -1

    // Right Joystick: Aim & Throw Axe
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
        initControls()
        resumeGame()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        initControls()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        pauseGame()
    }

    private fun initControls() {
        if (width > 0 && height > 0) {
            if (playerX == 400f && playerY == 800f) {
                playerX = width / 2f
                playerY = height / 2f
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

    fun useBiryaniHeal(): Boolean {
        if (biryaniPacks > 0 && playerHp < maxHp) {
            biryaniPacks--
            playerHp = (playerHp + 45).coerceAtMost(maxHp)
            return true
        }
        return false
    }

    fun restartGame() {
        playerHp = maxHp
        score = 0
        wave = 1
        currentSectorIndex = 0
        biryaniPacks = 2
        zombies.clear()
        axes.clear()
        bloodParticles.clear()
        if (width > 0 && height > 0) {
            playerX = width / 2f
            playerY = height / 2f
        }
        resumeGame()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val actionIndex = event.actionIndex
        val pointerId = event.getPointerId(actionIndex)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val touchX = event.getX(actionIndex)
                val touchY = event.getY(actionIndex)

                if (touchX < width / 2f) {
                    if (moveTouchPointerId == -1) {
                        moveTouchPointerId = pointerId
                        updateMoveKnob(touchX, touchY)
                    }
                } else {
                    if (aimTouchPointerId == -1) {
                        aimTouchPointerId = pointerId
                        isAiming = true
                        updateAimKnob(touchX, touchY)
                    }
                }
            }

            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val pId = event.getPointerId(i)
                    val px = event.getX(i)
                    val py = event.getY(i)
                    if (pId == moveTouchPointerId) {
                        updateMoveKnob(px, py)
                    } else if (pId == aimTouchPointerId) {
                        updateAimKnob(px, py)
                    }
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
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

    private fun updateMoveKnob(tx: Float, ty: Float) {
        val dx = tx - moveBaseX
        val dy = ty - moveBaseY
        val dist = hypot(dx, dy)
        if (dist <= knobMaxDistance) {
            moveKnobX = tx
            moveKnobY = ty
        } else {
            val ratio = knobMaxDistance / dist
            moveKnobX = moveBaseX + dx * ratio
            moveKnobY = moveBaseY + dy * ratio
        }
    }

    private fun updateAimKnob(tx: Float, ty: Float) {
        val dx = tx - aimBaseX
        val dy = ty - aimBaseY
        val dist = hypot(dx, dy)
        if (dist > 15f) {
            aimAngle = atan2(dy, dx)
        }
        if (dist <= knobMaxDistance) {
            aimKnobX = tx
            aimKnobY = ty
        } else {
            val ratio = knobMaxDistance / dist
            aimKnobX = aimBaseX + dx * ratio
            aimKnobY = aimBaseY + dy * ratio
        }
    }

    override fun run() {
        var lastTime = System.currentTimeMillis()
        while (isPlaying) {
            val now = System.currentTimeMillis()
            val dt = (now - lastTime).coerceIn(10L, 50L)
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

        // Left joystick running & moving
        isPlayerMoving = false
        if (moveTouchPointerId != -1) {
            val dx = moveKnobX - moveBaseX
            val dy = moveKnobY - moveBaseY
            val dist = hypot(dx, dy)
            if (dist > 12f) {
                isPlayerMoving = true
                val speed = 9.2f * (dist / knobMaxDistance).coerceIn(0.2f, 1f)
                val nx = dx / dist
                val ny = dy / dist
                playerX = (playerX + nx * speed).coerceIn(40f, width - 40f)
                playerY = (playerY + ny * speed).coerceIn(40f, height - 40f)
                playerRunPhase += speed * 0.16f

                if (!isAiming) {
                    playerAngle = atan2(ny, nx)
                }
            }
        }

        // Right joystick: Aiming and Continuous Axe throwing
        if (isAiming) {
            playerAngle = aimAngle
            val now = System.currentTimeMillis()
            if (now - lastThrowTime >= 240L) {
                lastThrowTime = now
                val throwSpeed = 26f
                val vx = cos(aimAngle) * throwSpeed
                val vy = sin(aimAngle) * throwSpeed
                val startX = playerX + cos(aimAngle) * 35f
                val startY = playerY + sin(aimAngle) * 35f
                axes.add(ThrownAxe(startX, startY, vx, vy))
            }
        }

        // Waves & Sectors
        val targetSector = (score / 150).coerceAtMost(sectors.size - 1)
        if (targetSector != currentSectorIndex) {
            currentSectorIndex = targetSector
            wave = currentSectorIndex + 1
        }

        // Spawn Karachi 3D Zombies
        val now = System.currentTimeMillis()
        val spawnInterval = (2000 - (wave * 300)).coerceAtLeast(600)
        if (now - lastSpawnTime > spawnInterval && zombies.size < (8 + wave * 3)) {
            lastSpawnTime = now
            spawnZombie()
        }

        // Update Thrown Axes
        val axeIter = axes.iterator()
        while (axeIter.hasNext()) {
            val axe = axeIter.next()
            axe.x += axe.vx
            axe.y += axe.vy
            axe.rotation += 28f
            axe.distanceTraveled += hypot(axe.vx, axe.vy)

            if (axe.x < -40 || axe.x > width + 40 || axe.y < -40 || axe.y > height + 40 || axe.distanceTraveled > 1200f) {
                axe.active = false
            }

            if (axe.active) {
                for (z in zombies) {
                    val hitDist = hypot(z.x - axe.x, z.y - axe.y)
                    val bodyRadius = 32f * z.type.heightScale
                    if (hitDist <= bodyRadius) {
                        axe.active = false
                        spawnBlood(axe.x, axe.y, 10)
                        if (z.takeDamage(axe.damage)) {
                            zombies.remove(z)
                            spawnBlood(z.x, z.y, 22)
                            score += z.type.scoreValue
                        }
                        break
                    }
                }
            }
        }
        axes.removeAll { !it.active }

        // Update 3D Human-like Zombies
        for (z in zombies) {
            val toPlayerX = playerX - z.x
            val toPlayerY = playerY - z.y
            val d = hypot(toPlayerX, toPlayerY)
            z.angle = atan2(toPlayerY, toPlayerX)
            z.animPhase += z.speed * 0.12f

            if (z.hitShake > 0f) {
                z.hitShake -= 1.2f
            }

            if (d > 5f) {
                z.x += (toPlayerX / d) * z.speed
                z.y += (toPlayerY / d) * z.speed
            }

            val contactDist = (28f * z.type.heightScale) + 26f
            if (d < contactDist) {
                playerHp -= 1
                spawnBlood(playerX, playerY, 3)
            }
        }

        // Blood particles
        val bIter = bloodParticles.iterator()
        while (bIter.hasNext()) {
            val p = bIter.next()
            p.x += p.vx
            p.y += p.vy
            p.alpha -= 10
            if (p.alpha <= 0) {
                bloodParticles.remove(p)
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
            0 -> { sx = Random.nextFloat() * width; sy = -50f }
            1 -> { sx = width + 50f; sy = Random.nextFloat() * height }
            2 -> { sx = Random.nextFloat() * width; sy = height + 50f }
            3 -> { sx = -50f; sy = Random.nextFloat() * height }
        }

        val type = when {
            wave >= 3 && Random.nextFloat() < 0.25f -> ZombieType.BERSERKER
            wave >= 2 && Random.nextFloat() < 0.45f -> ZombieType.SPRINTER
            else -> ZombieType.WALKER
        }

        zombies.add(Zombie3D(zombieIdCounter++, sx, sy, type, type.maxHp, type.maxHp, type.speed))
    }

    private fun spawnBlood(x: Float, y: Float, count: Int) {
        for (i in 0 until count) {
            val ang = Random.nextFloat() * (2 * PI.toFloat())
            val spd = Random.nextFloat() * 7f + 2f
            val redTint = if (Random.nextBoolean()) 0xFFB71C1C.toInt() else 0xFF880E4F.toInt()
            bloodParticles.add(
                BloodParticle(
                    x = x,
                    y = y,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd,
                    alpha = 255,
                    color = redTint,
                    radius = Random.nextFloat() * 4f + 2.5f
                )
            )
        }
    }

    private fun drawFrame() {
        if (!holder.surface.isValid) return
        val canvas: Canvas = holder.lockCanvas() ?: return

        try {
            val sector = sectors[currentSectorIndex]

            // 1. Karachi Night Ambient Floor
            canvas.drawColor(sector.bgTint)
            drawNightCityFloor(canvas)

            // 2. Blood splatters on ground
            for (p in bloodParticles) {
                bloodPaint.color = p.color
                bloodPaint.alpha = p.alpha
                canvas.drawCircle(p.x, p.y, p.radius, bloodPaint)
            }

            // 3. Draw 3D Zombies
            for (z in zombies) {
                drawHumanZombie3D(canvas, z)
            }

            // 4. Draw Thrown Flying Axes
            for (axe in axes) {
                drawFlyingAxe(canvas, axe)
            }

            // 5. Draw Player
            drawPlayerHuman3D(canvas)

            // 6. Night Darkness with Realistic Flashlight Cone around player
            drawNightLighting(canvas)

            // 7. Dual Joysticks
            drawPermanentJoysticks(canvas)

        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    private fun drawNightCityFloor(canvas: Canvas) {
        groundTilePaint.color = 0x14FFFFFF.toInt()
        val step = 90f
        var x = 0f
        while (x < width) {
            canvas.drawLine(x, 0f, x, height.toFloat(), groundTilePaint)
            x += step
        }
        var y = 0f
        while (y < height) {
            canvas.drawLine(0f, y, width.toFloat(), y, groundTilePaint)
            y += step
        }
    }

    private fun drawPlayerHuman3D(canvas: Canvas) {
        canvas.save()
        canvas.translate(playerX, playerY)

        val shadowRect = RectF(-30f, 15f, 30f, 35f)
        canvas.drawOval(shadowRect, shadowPaint)

        canvas.rotate(Math.toDegrees(playerAngle.toDouble()).toFloat())

        val legSwing = if (isPlayerMoving) sin(playerRunPhase) * 14f else 0f
        val armSwing = if (isPlayerMoving) sin(playerRunPhase + PI.toFloat()) * 12f else 0f

        // Legs
        clothPaint.color = 0xFF1B263B.toInt()
        canvas.drawRoundRect(RectF(-18f, legSwing - 6f, -6f, legSwing + 22f), 6f, 6f, clothPaint)
        canvas.drawRoundRect(RectF(6f, -legSwing - 6f, 18f, -legSwing + 22f), 6f, 6f, clothPaint)

        // Shoes
        clothDarkPaint.color = 0xFF0D131A.toInt()
        canvas.drawCircle(-12f, legSwing + 22f, 5f, clothDarkPaint)
        canvas.drawCircle(12f, -legSwing + 22f, 5f, clothDarkPaint)

        // Torso
        clothPaint.color = 0xFF5D4037.toInt()
        val torsoRect = RectF(-20f, -14f, 20f, 14f)
        canvas.drawRoundRect(torsoRect, 8f, 8f, clothPaint)

        // Belt
        clothDarkPaint.color = 0xFF212121.toInt()
        canvas.drawLine(-18f, 8f, 18f, 8f, clothDarkPaint)

        // Arms
        fleshPaint.color = 0xFFECC0A0.toInt()
        canvas.drawRoundRect(RectF(-26f, armSwing - 8f, -18f, armSwing + 16f), 5f, 5f, fleshPaint)
        canvas.drawRoundRect(RectF(18f, -armSwing - 8f, 26f, -armSwing + 16f), 5f, 5f, fleshPaint)

        // Handheld Axe
        canvas.save()
        canvas.translate(22f, -armSwing + 12f)
        canvas.rotate(25f)
        drawHandAxe(canvas)
        canvas.restore()

        // Head & Hair
        fleshPaint.color = 0xFFF5D6BD.toInt()
        canvas.drawCircle(0f, -4f, 16f, fleshPaint)
        hairPaint.color = 0xFF2B1D14.toInt()
        canvas.drawArc(RectF(-16f, -20f, 16f, 8f), 180f, 180f, true, hairPaint)
        canvas.drawCircle(0f, 11f, 3.5f, fleshPaint)

        canvas.restore()
    }

    private fun drawHumanZombie3D(canvas: Canvas, z: Zombie3D) {
        canvas.save()
        val shakeX = if (z.hitShake > 0) (Random.nextFloat() - 0.5f) * z.hitShake else 0f
        val shakeY = if (z.hitShake > 0) (Random.nextFloat() - 0.5f) * z.hitShake else 0f
        canvas.translate(z.x + shakeX, z.y + shakeY)

        val scale = z.type.heightScale
        canvas.scale(scale, scale)

        canvas.drawOval(RectF(-28f, 18f, 28f, 38f), shadowPaint)
        canvas.rotate(Math.toDegrees(z.angle.toDouble()).toFloat())

        val legWalk = sin(z.animPhase) * 12f

        clothPaint.color = z.type.pantsColor
        canvas.drawRoundRect(RectF(-16f, legWalk - 4f, -6f, legWalk + 20f), 5f, 5f, clothPaint)
        canvas.drawRoundRect(RectF(6f, -legWalk - 4f, 16f, -legWalk + 20f), 5f, 5f, clothPaint)

        clothPaint.color = z.type.shirtColor
        canvas.drawRoundRect(RectF(-20f, -12f, 20f, 14f), 7f, 7f, clothPaint)

        bloodPaint.color = 0xAA680000.toInt()
        canvas.drawCircle(-5f, 2f, 6f, bloodPaint)

        fleshPaint.color = z.type.skinColor
        val armL = sin(z.animPhase) * 8f
        val armR = cos(z.animPhase) * 8f
        canvas.drawRoundRect(RectF(-26f, 10f + armL, -18f, 32f + armL), 4f, 4f, fleshPaint)
        canvas.drawRoundRect(RectF(18f, 10f + armR, 26f, 32f + armR), 4f, 4f, fleshPaint)

        canvas.drawCircle(0f, -2f, 15f, fleshPaint)
        hairPaint.color = 0xFF1F1A17.toInt()
        canvas.drawArc(RectF(-15f, -18f, 15f, 6f), 170f, 200f, true, hairPaint)
        canvas.drawCircle(-6f, 7f, 3.2f, eyePaint)
        canvas.drawCircle(6f, 7f, 3.2f, eyePaint)

        val barW = 40f
        val barH = 5f
        val hpRatio = (z.hp / z.maxHp).coerceIn(0f, 1f)
        clothDarkPaint.color = 0xCC222222.toInt()
        canvas.drawRect(-barW / 2, -32f, barW / 2, -32f + barH, clothDarkPaint)
        bloodPaint.color = if (hpRatio > 0.4f) 0xFF43A047.toInt() else 0xFFE53935.toInt()
        bloodPaint.alpha = 255
        canvas.drawRect(-barW / 2, -32f, (-barW / 2) + (barW * hpRatio), -32f + barH, bloodPaint)

        canvas.restore()
    }

    private fun drawHandAxe(canvas: Canvas) {
        canvas.drawLine(0f, -18f, 0f, 16f, axeHandlePaint)
        val bladePath = Path().apply {
            moveTo(0f, -14f)
            lineTo(14f, -22f)
            lineTo(18f, -14f)
            lineTo(14f, -6f)
            close()
        }
        canvas.drawPath(bladePath, axeBladePaint)
        canvas.drawPath(bladePath, axeEdgePaint)
    }

    private fun drawFlyingAxe(canvas: Canvas, axe: ThrownAxe) {
        canvas.save()
        canvas.translate(axe.x, axe.y)
        canvas.rotate(axe.rotation)

        canvas.drawLine(0f, -26f, 0f, 26f, axeHandlePaint)
        val bladePath = Path().apply {
            moveTo(0f, -22f)
            lineTo(22f, -32f)
            lineTo(26f, -18f)
            lineTo(18f, -8f)
            close()
        }
        canvas.drawPath(bladePath, axeBladePaint)
        canvas.drawPath(bladePath, axeEdgePaint)

        canvas.restore()
    }

    private fun drawNightLighting(canvas: Canvas) {
        val lightRadius = 380f
        val gradient = RadialGradient(
            playerX,
            playerY,
            lightRadius,
            intArrayOf(0x00000000, 0x44000000.toInt(), 0xEE000000.toInt()),
            floatArrayOf(0.0f, 0.55f, 1.0f),
            Shader.TileMode.CLAMP
        )
        val lightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = gradient
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), lightPaint)
    }

    private fun drawPermanentJoysticks(canvas: Canvas) {
        // Left Joystick (Movement)
        canvas.drawCircle(moveBaseX, moveBaseY, joystickRadius, joystickBasePaint)
        canvas.drawCircle(moveBaseX, moveBaseY, joystickRadius, joystickStrokePaint)
        canvas.drawCircle(moveKnobX, moveKnobY, 46f, joystickKnobPaint)
        canvas.drawText("চলাচল", moveBaseX, moveBaseY - joystickRadius - 16f, joystickLabelPaint)

        // Right Joystick (Aim & Fire Axe)
        canvas.drawCircle(aimBaseX, aimBaseY, joystickRadius, joystickBasePaint)
        canvas.drawCircle(aimBaseX, aimBaseY, joystickRadius, joystickAimStrokePaint)
        canvas.drawCircle(aimKnobX, aimKnobY, 46f, joystickAimKnobPaint)
        canvas.drawText("কুঠার লক্ষ্য", aimBaseX, aimBaseY - joystickRadius - 16f, joystickLabelPaint)
    }
}