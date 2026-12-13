package com.novaapp.mjcadhhje

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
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
    private val onStatsUpdateListener: (hp: Int, ammo: Int, day: Int, biryaniKits: Int, score: Int) -> Unit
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

    // Player state
    var playerX = 500f
    var playerY = 900f
    val playerRadius = 36f
    var playerAngle = 0f
    var playerHp = 100
    val maxHp = 100
    var ammo = 30
    val maxAmmo = 30
    var biryaniPacks = 2 // Heal packs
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

    private var moveTouchId = -1
    private var moveStartX = 0f
    private var moveStartY = 0f
    private var moveCurrentX = 0f
    private var moveCurrentY = 0f

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        playerX = (width / 2).toFloat()
        playerY = (height / 2).toFloat()
        resumeGame()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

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

        // Joystick Movement
        if (moveTouchId != -1) {
            val dx = moveCurrentX - moveStartX
            val dy = moveCurrentY - moveStartY
            val dist = hypot(dx, dy)
            if (dist > 15f) {
                val speed = 7.5f
                val nx = dx / dist
                val ny = dy / dist
                playerX = (playerX + nx * speed).coerceIn(playerRadius + 10f, width - playerRadius - 10f)
                playerY = (playerY + ny * speed).coerceIn(playerRadius + 10f, height - playerRadius - 10f)
                playerAngle = atan2(ny, nx)
            }
        }

        // Auto target nearest zombie for firing
        var nearestZ: Zombie? = null
        var minDist = Float.MAX_VALUE
        for (z in zombies) {
            val d = hypot(z.x - playerX, z.y - playerY)
            if (d < minDist) {
                minDist = d
                nearestZ = z
            }
        }

        if (nearestZ != null) {
            playerAngle = atan2(nearestZ.y - playerY, nearestZ.x - playerX)
            val now = System.currentTimeMillis()
            if (now - lastShotTime >= 240L && ammo > 0) {
                lastShotTime = now
                ammo--
                val speed = 22f
                val vx = cos(playerAngle) * speed
                val vy = sin(playerAngle) * speed
                bullets.add(Bullet(playerX, playerY, vx, vy, 45f))
            }
        }

        // Sector advancement every 12 kills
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
                    if (hypot(z.x - b.x, z.y - b.y) <= z.radius + 8f) {
                        b.active = false
                        spawnParticles(b.x, b.y, Color.RED, 6)
                        if (z.takeDamage(b.damage)) {
                            zombies.remove(z)
                            score += when (z.type) {
                                ZombieType.RUNNER -> 15
                                ZombieType.SHAMBLER -> 10
                                ZombieType.DROWNED -> 25
                                ZombieType.MUTANT -> 50
                            }
                            // Random ammo or chai/biryani supply drop
                            if (Random.nextFloat() < 0.25f) {
                                ammo = (ammo + 12).coerceAtMost(maxAmmo)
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
            onStatsUpdateListener(playerHp, ammo, wave, biryaniPacks, score)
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

            // Draw Karachi environment markings (Streets & Rickshaw wrecks)
            drawCityScenery(canvas)

            // Bullets
            for (b in bullets) {
                canvas.drawCircle(b.x, b.y, 6f, bulletPaint)
            }

            // Zombies
            for (z in zombies) {
                zombiePaint.color = z.type.color
                canvas.drawCircle(z.x, z.y, z.radius, zombiePaint)

                // Face / Eyes pointing towards player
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

            // Player vest detail
            playerGunPaint.color = 0xFF1565C0.toInt()
            canvas.drawCircle(playerX, playerY, playerRadius * 0.5f, playerGunPaint)

            // Virtual Stick hint
            if (moveTouchId != -1) {
                landmarkPaint.color = 0x55FFFFFF.toInt()
                canvas.drawCircle(moveStartX, moveStartY, 65f, landmarkPaint)
                canvas.drawCircle(moveCurrentX, moveCurrentY, 30f, landmarkPaint)
            }

            // District HUD watermark
            textPaint.color = 0x88FFFFFF.toInt()
            textPaint.textSize = 34f
            canvas.drawText("Karachi District: " + sector.sectorName, 30f, height - 40f, textPaint)

        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    private fun drawCityScenery(canvas: Canvas) {
        // Road divider lines
        landmarkPaint.color = 0x22FFFFFF.toInt()
        val midX = width / 2f
        for (y in 0..height step 100) {
            canvas.drawLine(midX, y.toFloat(), midX, y + 45f, landmarkPaint)
        }

        // Abandoned Karachi Rickshaw on map
        rickshawPaint.color = 0x442E7D32.toInt()
        val rickshawRect = RectF(90f, 240f, 210f, 370f)
        canvas.drawRoundRect(rickshawRect, 12f, 12f, rickshawPaint)
        textPaint.color = 0x55FFFFFF.toInt()
        textPaint.textSize = 22f
        canvas.drawText("RICKSHAW", 100f, 310f, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val index = event.actionIndex
                val x = event.getX(index)
                val y = event.getY(index)
                if (moveTouchId == -1) {
                    moveTouchId = event.getPointerId(index)
                    moveStartX = x
                    moveStartY = y
                    moveCurrentX = x
                    moveCurrentY = y
                }
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    if (event.getPointerId(i) == moveTouchId) {
                        moveCurrentX = event.getX(i)
                        moveCurrentY = event.getY(i)
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val index = event.actionIndex
                if (event.getPointerId(index) == moveTouchId) {
                    moveTouchId = -1
                }
            }
        }
        return true
    }

    fun reloadWeapon() {
        ammo = maxAmmo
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
        ammo = maxAmmo
        biryaniPacks = 2
        score = 0
        wave = 1
        currentSectorIndex = 0
        zombies.clear()
        bullets.clear()
        particles.clear()
        playerX = (width / 2).toFloat()
        playerY = (height / 2).toFloat()
        resumeGame()
    }
}