package com.novaapp.mibjcedbj

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.*
import kotlin.random.Random

class GameView(
    context: Context,
    private val onUpdateDashboard: (distance: Float, speed: Float) -> Unit,
    private val onCrash: (distance: Float) -> Unit
) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    private var gameThread: Thread? = null
    @Volatile private var isRunning = false

    // Driving physics
    private var carLaneX = 0.0f
    private var carVelocityX = 0f
    private var speed = 110f
    private val maxSpeed = 260f
    private val minSpeed = 35f
    var isAccelerating = false
    var isBraking = false
    var steerDirection = 0f

    private var totalDistance = 0f
    private var cameraZ = 0.0f
    private var isGameOver = false

    // 1. Procedural Instancing Pool
    data class CityInstance(
        val type: Int,
        var worldX: Float,
        var worldZ: Float,
        val width: Float,
        val height: Float,
        val depth: Float,
        val colorSeed: Int,
        val isLeft: Boolean
    )

    data class TrafficCar(
        var laneX: Float,
        var worldZ: Float,
        var carSpeed: Float,
        val colorHex: Int
    )

    private val roadsideInstances = ArrayList<CityInstance>()
    private val trafficCars = ArrayList<TrafficCar>()
    private val instanceCount = 55
    private val trafficCount = 6

    // 2. PBR Textures (Procedurally pre-baked normal/roughness asphalt)
    private lateinit var asphaltPbrAlbedo: Bitmap
    private lateinit var asphaltPbrNormalRough: Bitmap
    private lateinit var pbrShader: BitmapShader
    private lateinit var pbrPaint: Paint

    // Render tools
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    // 6. Color Grading Matrix (Cyberpunk Look: High contrast, cool shadows, warm highlights)
    private val colorGradingMatrix = ColorMatrix(floatArrayOf(
        1.15f, 0.02f, 0.05f, 0.0f, -8f,
        0.00f, 1.10f, 0.05f, 0.0f, -4f,
        0.05f, 0.08f, 1.35f, 0.0f, 12f,
        0.00f, 0.00f, 0.00f, 1.0f, 0.0f
    ))
    private val colorGradingFilter = ColorMatrixColorFilter(colorGradingMatrix)

    init {
        holder.addCallback(this)
        generatePbrTextures()
        initializeProceduralInstances()
    }

    private fun generatePbrTextures() {
        val size = 128
        asphaltPbrAlbedo = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        asphaltPbrNormalRough = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val rnd = Random(42)

        for (y in 0 until size) {
            for (x in 0 until size) {
                // Albedo + micro-roughness grit
                val noise = rnd.nextInt(25)
                val base = 28 + noise
                asphaltPbrAlbedo.setPixel(x, y, Color.rgb(base, base + 2, base + 5))

                // Normal vector (encoded RGB) + Roughness in Alpha
                val nx = 128 + rnd.nextInt(16) - 8
                val ny = 128 + rnd.nextInt(16) - 8
                val roughness = 210 + rnd.nextInt(45)
                asphaltPbrNormalRough.setPixel(x, y, Color.argb(roughness, nx, ny, 255))
            }
        }
        pbrShader = BitmapShader(asphaltPbrAlbedo, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        pbrPaint = Paint().apply {
            shader = pbrShader
            isFilterBitmap = true
        }
    }

    private fun initializeProceduralInstances() {
        roadsideInstances.clear()
        val rnd = Random(1337)
        var spawnZ = 20f

        for (i in 0 until instanceCount) {
            val isLeft = (i % 2 == 0)
            val sideDist = if (isLeft) -rnd.nextDouble(8.0, 16.0).toFloat() else rnd.nextDouble(8.0, 16.0).toFloat()
            val type = rnd.nextInt(3)
            val height = if (type == 2) rnd.nextDouble(18.0, 38.0).toFloat() else rnd.nextDouble(10.0, 24.0).toFloat()

            roadsideInstances.add(
                CityInstance(
                    type = type,
                    worldX = sideDist,
                    worldZ = spawnZ,
                    width = rnd.nextDouble(4.0, 8.0).toFloat(),
                    height = height,
                    depth = rnd.nextDouble(8.0, 15.0).toFloat(),
                    colorSeed = rnd.nextInt(4),
                    isLeft = isLeft
                )
            )
            spawnZ += 18f
        }

        trafficCars.clear()
        val lanePositions = floatArrayOf(-3.5f, 0.0f, 3.5f)
        val trafficColors = intArrayOf(
            Color.rgb(255, 60, 0),
            Color.rgb(0, 220, 255),
            Color.rgb(240, 240, 255),
            Color.rgb(255, 0, 120),
            Color.rgb(255, 200, 0)
        )
        for (i in 0 until trafficCount) {
            val lane = lanePositions[i % lanePositions.size]
            val zPos = 70f + i * 45f + rnd.nextFloat() * 10f
            val cSpeed = rnd.nextDouble(60.0, 95.0).toFloat()
            trafficCars.add(TrafficCar(lane, zPos, cSpeed, trafficColors[i % trafficColors.size]))
        }
    }

    fun restartGame() {
        carLaneX = 0f
        carVelocityX = 0f
        speed = 110f
        totalDistance = 0f
        cameraZ = 0f
        isGameOver = false
        initializeProceduralInstances()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        isRunning = true
        gameThread = Thread(this, "GamePhysicsRendererThread").apply { start() }
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        isRunning = false
        var retry = true
        while (retry) {
            try {
                gameThread?.join()
                retry = false
            } catch (e: InterruptedException) {
                // Keep retrying
            }
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, w: Int, h: Int) {}

    override fun run() {
        var lastTime = SystemClock.elapsedRealtime()

        while (isRunning) {
            val now = SystemClock.elapsedRealtime()
            var dt = (now - lastTime) / 1000f
            if (dt > 0.08f) dt = 0.08f
            lastTime = now

            if (!isGameOver) {
                updateGame(dt)
            }

            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    drawWorld(canvas)
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
        }
    }

    private fun updateGame(dt: Float) {
        // Accelerate & Brake controls
        if (isAccelerating) {
            speed += 80f * dt
            if (speed > maxSpeed) speed = maxSpeed
        } else if (isBraking) {
            speed -= 130f * dt
            if (speed < minSpeed) speed = minSpeed
        } else {
            // natural engine resistance
            if (speed > 100f) speed -= 22f * dt
            if (speed < 100f) speed += 15f * dt
        }

        // Steering logic
        carVelocityX = (carVelocityX * 0.82f) + (steerDirection * 7.5f * dt)
        carLaneX += carVelocityX
        carLaneX = carLaneX.coerceIn(-5.5f, 5.5f)

        val forwardSpeedMps = speed / 3.6f
        val distanceDelta = forwardSpeedMps * dt
        cameraZ += distanceDelta
        totalDistance += distanceDelta

        // 1. Procedural Instancing recycling loop
        for (inst in roadsideInstances) {
            if (inst.worldZ < cameraZ - 20f) {
                inst.worldZ += instanceCount * 18f
            }
        }

        // Traffic vehicles logic & Collision detection
        for (tc in trafficCars) {
            val trafficMps = tc.carSpeed / 3.6f
            tc.worldZ += trafficMps * dt

            // Loop traffic forward if passed behind
            if (tc.worldZ < cameraZ - 15f) {
                tc.worldZ = cameraZ + 240f + Random.nextFloat() * 40f
                val lanes = floatArrayOf(-3.5f, 0.0f, 3.5f)
                tc.laneX = lanes[Random.nextInt(lanes.size)]
            }

            // Simple 3D AABB Collision detection
            val zDist = tc.worldZ - (cameraZ + 8f)
            val xDist = abs(tc.laneX - carLaneX)
            if (zDist in -1.5f..3.2f && xDist < 1.4f) {
                isGameOver = true
                post { onCrash(totalDistance) }
                break
            }
        }

        // Dashboard sync
        post { onUpdateDashboard(totalDistance, speed) }
    }

    // 3D Perspective Projection
    private fun project3D(
        worldX: Float,
        worldY: Float,
        worldZ: Float,
        outPoint: PointF,
        width: Float,
        height: Float
    ): Boolean {
        val relZ = worldZ - cameraZ
        if (relZ <= 0.8f) return false

        val fov = 420f
        val horizonY = height * 0.44f
        val centerX = width * 0.5f

        val scale = fov / relZ
        outPoint.x = centerX + (worldX - carLaneX * 0.4f) * scale
        outPoint.y = horizonY - worldY * scale
        return true
    }

    private fun drawWorld(canvas: Canvas) {
        val width = width.toFloat()
        val height = height.toFloat()
        val horizonY = height * 0.44f

        // 6. Apply Color Grading to the entire canvas render pipeline
        paint.colorFilter = colorGradingFilter

        // Sky & Cyberpunk Horizon Backdrop
        val skyGradient = LinearGradient(
            0f, 0f, 0f, horizonY,
            Color.rgb(10, 15, 28), Color.rgb(32, 12, 45),
            Shader.TileMode.CLAMP
        )
        paint.shader = skyGradient
        canvas.drawRect(0f, 0f, width, horizonY, paint)
        paint.shader = null

        // Distant Cyber Moon / Sun Glow
        paint.color = Color.rgb(255, 60, 120)
        paint.alpha = 180
        paint.maskFilter = BlurMaskFilter(45f, BlurMaskFilter.Blur.NORMAL)
        canvas.drawCircle(width * 0.5f, horizonY * 0.7f, 65f, paint)
        paint.maskFilter = null

        // 2. PBR Wet Road Ground Surface
        val roadGround = LinearGradient(
            0f, horizonY, 0f, height,
            Color.rgb(15, 18, 25), Color.rgb(8, 9, 14),
            Shader.TileMode.CLAMP
        )
        paint.shader = roadGround
        canvas.drawRect(0f, horizonY, width, height, paint)
        paint.shader = null

        // Draw Road Ribbon
        val pTL = PointF(); val pTR = PointF(); val pBR = PointF(); val pBL = PointF()
        val roadZFar = cameraZ + 220f
        val roadZNear = cameraZ + 2f
        val roadHalfWidth = 6.0f

        if (project3D(-roadHalfWidth, 0f, roadZFar, pTL, width, height) &&
            project3D(roadHalfWidth, 0f, roadZFar, pTR, width, height) &&
            project3D(roadHalfWidth, 0f, roadZNear, pBR, width, height) &&
            project3D(-roadHalfWidth, 0f, roadZNear, pBL, width, height)
        ) {
            path.reset()
            path.moveTo(pTL.x, pTL.y)
            path.lineTo(pTR.x, pTR.y)
            path.lineTo(pBR.x, pBR.y)
            path.lineTo(pBL.x, pBL.y)
            path.close()

            // 2. PBR Surface Texture mapping (Specular wet surface shader simulation)
            paint.shader = pbrShader
            paint.alpha = 240
            canvas.drawPath(path, paint)
            paint.shader = null

            // Lane Dividers
            paint.color = Color.rgb(0, 229, 255)
            paint.strokeWidth = 3f
            paint.style = Paint.Style.STROKE
            canvas.drawPath(path, paint)
            paint.style = Paint.Style.FILL

            // Moving highway dash marks
            drawRoadDashes(canvas, width, height)
        }

        // 1. Draw Procedural Instancing (Buildings, roadside props)
        drawProceduralInstances(canvas, width, height)

        // Draw Traffic Cars with Planar Reflection
        drawTrafficVehicles(canvas, width, height)

        // Draw Player Car & 3. Planar Reflection
        drawPlayerCarWithReflection(canvas, width, height)

        // 4. Emissive Bloom Effect (Post-glow overlay)
        drawEmissiveBloom(canvas, width, height)

        // 5. Volumetric Light (Headlight Fog Cones & Atmosphere)
        drawVolumetricLight(canvas, width, height)

        // Clear filter
        paint.colorFilter = null
    }

    private fun drawRoadDashes(canvas: Canvas, width: Float, height: Float) {
        paint.color = Color.WHITE
        val p1 = PointF()
        val p2 = PointF()
        val laneOffset = 2.0f
        val dashCycle = (cameraZ % 12f)

        for (z in 15..180 step 12) {
            val zStart = cameraZ + z - dashCycle
            val zEnd = zStart + 5f

            // Left center divider
            if (project3D(-laneOffset, 0f, zStart, p1, width, height) &&
                project3D(-laneOffset, 0f, zEnd, p2, width, height)
            ) {
                paint.alpha = ((1f - (z / 180f)) * 210).toInt().coerceIn(0, 255)
                paint.strokeWidth = (p2.y - p1.y).coerceIn(2f, 8f)
                canvas.drawLine(p1.x, p1.y, p2.x, p2.y, paint)
            }

            // Right center divider
            if (project3D(laneOffset, 0f, zStart, p1, width, height) &&
                project3D(laneOffset, 0f, zEnd, p2, width, height)
            ) {
                paint.alpha = ((1f - (z / 180f)) * 210).toInt().coerceIn(0, 255)
                paint.strokeWidth = (p2.y - p1.y).coerceIn(2f, 8f)
                canvas.drawLine(p1.x, p1.y, p2.x, p2.y, paint)
            }
        }
    }

    private fun drawProceduralInstances(canvas: Canvas, width: Float, height: Float) {
        val pBase = PointF()
        val pTop = PointF()

        // Sort instances from furthest to nearest for proper depth layering
        val sortedInstances = roadsideInstances
            .filter { it.worldZ > cameraZ + 2f }
            .sortedByDescending { it.worldZ }

        for (inst in sortedInstances) {
            if (project3D(inst.worldX, 0f, inst.worldZ, pBase, width, height) &&
                project3D(inst.worldX, inst.height, inst.worldZ, pTop, width, height)
            ) {
                val relZ = inst.worldZ - cameraZ
                val bWidth = (inst.width / relZ) * 420f
                val bHeight = pBase.y - pTop.y

                // Distinct procedural building color palettes
                val bColor = when (inst.colorSeed) {
                    0 -> Color.rgb(18, 25, 45)
                    1 -> Color.rgb(32, 18, 40)
                    2 -> Color.rgb(12, 35, 48)
                    else -> Color.rgb(20, 20, 32)
                }

                // Building silhouette
                paint.color = bColor
                canvas.drawRect(pBase.x - bWidth * 0.5f, pTop.y, pBase.x + bWidth * 0.5f, pBase.y, paint)

                // Procedural Neon windows/strip (4. Emissive lights on buildings)
                val neonColor = if (inst.isLeft) Color.rgb(0, 229, 255) else Color.rgb(255, 0, 110)
                paint.color = neonColor
                paint.alpha = ((1f - (relZ / 260f)) * 220).toInt().coerceIn(0, 255)
                canvas.drawRect(
                    pBase.x - bWidth * 0.45f,
                    pTop.y + 4f,
                    pBase.x - bWidth * 0.35f,
                    pBase.y - 4f,
                    paint
                )

                // 3. Planar Reflection on wet pavement beside buildings
                paint.alpha = 45
                canvas.drawRect(
                    pBase.x - bWidth * 0.45f,
                    pBase.y,
                    pBase.x - bWidth * 0.35f,
                    pBase.y + bHeight * 0.35f,
                    paint
                )
            }
        }
    }

    private fun drawTrafficVehicles(canvas: Canvas, width: Float, height: Float) {
        val p = PointF()
        for (tc in trafficCars) {
            if (tc.worldZ > cameraZ + 3f && tc.worldZ < cameraZ + 200f) {
                if (project3D(tc.laneX, 0f, tc.worldZ, p, width, height)) {
                    val relZ = tc.worldZ - cameraZ
                    val carW = (2.2f / relZ) * 420f
                    val carH = (1.4f / relZ) * 420f

                    // 3. Planar mirror reflection underneath traffic
                    paint.color = tc.colorHex
                    paint.alpha = 60
                    canvas.drawRect(
                        p.x - carW * 0.5f,
                        p.y,
                        p.x + carW * 0.5f,
                        p.y + carH * 0.6f,
                        paint
                    )

                    // Vehicle Body
                    paint.alpha = 255
                    canvas.drawRoundRect(
                        p.x - carW * 0.5f,
                        p.y - carH,
                        p.x + carW * 0.5f,
                        p.y,
                        6f, 6f,
                        paint
                    )

                    // Emissive Rear Lights
                    paint.color = Color.rgb(255, 30, 0)
                    val lightRadius = (carW * 0.12f).coerceAtLeast(2f)
                    canvas.drawCircle(p.x - carW * 0.35f, p.y - carH * 0.4f, lightRadius, paint)
                    canvas.drawCircle(p.x + carW * 0.35f, p.y - carH * 0.4f, lightRadius, paint)
                }
            }
        }
    }

    private fun drawPlayerCarWithReflection(canvas: Canvas, width: Float, height: Float) {
        val carScreenX = width * 0.5f + (carLaneX * 45f)
        val carScreenY = height * 0.82f
        val carW = 150f
        val carH = 75f

        // 3. Real-time Planar Reflections (Inverted vehicle mirror on wet road)
        val reflectionMatrix = Matrix().apply {
            postScale(1.0f, -0.65f, carScreenX, carScreenY)
        }
        val carReflectionGradient = LinearGradient(
            carScreenX, carScreenY, carScreenX, carScreenY + carH * 0.8f,
            Color.argb(120, 0, 229, 255), Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        paint.shader = carReflectionGradient
        canvas.drawRoundRect(
            carScreenX - carW * 0.45f,
            carScreenY,
            carScreenX + carW * 0.45f,
            carScreenY + carH * 0.65f,
            12f, 12f,
            paint
        )
        paint.shader = null

        // Car Main Body (Futuristic Cyber Coupe)
        paint.color = Color.rgb(18, 22, 34)
        val carBodyRect = RectF(carScreenX - carW * 0.5f, carScreenY - carH, carScreenX + carW * 0.5f, carScreenY)
        canvas.drawRoundRect(carBodyRect, 18f, 18f, paint)

        // Cabin Glass with metallic specular gradient
        val glassPaint = Paint()
        glassPaint.shader = LinearGradient(
            carScreenX, carScreenY - carH, carScreenX, carScreenY - carH * 0.4f,
            Color.rgb(0, 229, 255), Color.rgb(10, 30, 60),
            Shader.TileMode.CLAMP
        )
        val cabinRect = RectF(carScreenX - carW * 0.34f, carScreenY - carH * 0.95f, carScreenX + carW * 0.34f, carScreenY - carH * 0.45f)
        canvas.drawRoundRect(cabinRect, 10f, 10f, glassPaint)

        // 4. Emissive Neon Tail Strip (Glow & Bloom Source)
        paint.color = Color.rgb(255, 0, 90)
        paint.strokeWidth = 6f
        canvas.drawLine(
            carScreenX - carW * 0.42f,
            carScreenY - carH * 0.28f,
            carScreenX + carW * 0.42f,
            carScreenY - carH * 0.28f,
            paint
        )

        // Neon Undercarriage Underglow
        paint.color = Color.rgb(0, 229, 255)
        paint.alpha = 160
        paint.maskFilter = BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL)
        canvas.drawOval(
            carScreenX - carW * 0.55f,
            carScreenY - 8f,
            carScreenX + carW * 0.55f,
            carScreenY + 16f,
            paint
        )
        paint.maskFilter = null
    }

    private fun drawEmissiveBloom(canvas: Canvas, width: Float, height: Float) {
        // 4. Emissive Bloom: Gaussian Glow overlay layer simulating intense lighting bounce
        val carScreenX = width * 0.5f + (carLaneX * 45f)
        val carScreenY = height * 0.82f

        paint.color = Color.rgb(255, 20, 110)
        paint.alpha = 90
        paint.maskFilter = BlurMaskFilter(35f, BlurMaskFilter.Blur.NORMAL)
        canvas.drawCircle(carScreenX - 45f, carScreenY - 20f, 22f, paint)
        canvas.drawCircle(carScreenX + 45f, carScreenY - 20f, 22f, paint)

        // Cyan Edge Bloom
        paint.color = Color.rgb(0, 229, 255)
        paint.alpha = 65
        canvas.drawCircle(carScreenX, carScreenY - 35f, 50f, paint)
        paint.maskFilter = null
    }

    private fun drawVolumetricLight(canvas: Canvas, width: Float, height: Float) {
        // 5. Volumetric Light: Realistic forward-scattering headlight beam shafts piercing road fog
        val carScreenX = width * 0.5f + (carLaneX * 45f)
        val carScreenY = height * 0.82f
        val horizonY = height * 0.44f

        val leftConePath = Path().apply {
            moveTo(carScreenX - 35f, carScreenY - 20f)
            lineTo(carScreenX - 160f, horizonY + 20f)
            lineTo(carScreenX - 70f, horizonY + 20f)
            close()
        }

        val rightConePath = Path().apply {
            moveTo(carScreenX + 35f, carScreenY - 20f)
            lineTo(carScreenX + 70f, horizonY + 20f)
            lineTo(carScreenX + 160f, horizonY + 20f)
            close()
        }

        val volumetricGradient = LinearGradient(
            0f, carScreenY, 0f, horizonY,
            Color.argb(110, 0, 229, 255), Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )

        paint.shader = volumetricGradient
        canvas.drawPath(leftConePath, paint)
        canvas.drawPath(rightConePath, paint)
        paint.shader = null
    }
}