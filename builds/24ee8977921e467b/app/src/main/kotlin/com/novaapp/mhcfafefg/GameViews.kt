package com.novaapp.mhcfafefg

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

// 1. SNAKE GAME
@SuppressLint("ViewEventAttached")
class SnakeGameView(context: Context, private val onOver: (Int) -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridSize = 20
    private var numX = 1
    private var numY = 1
    private val snake = ArrayList<Point>()
    private var food = Point(5, 5)
    private var dirX = 1
    private var dirY = 0
    private var isPlaying = true
    private var score = 0
    private var startTouchX = 0f
    private var startTouchY = 0f
    private val handlerTimer = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            if (isPlaying) {
                updateGame()
                invalidate()
                handlerTimer.postDelayed(this, 140)
            }
        }
    }

    init {
        snake.add(Point(4, 5))
        snake.add(Point(3, 5))
        snake.add(Point(2, 5))
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        numX = (w / gridSize).coerceAtLeast(10)
        numY = (h / gridSize).coerceAtLeast(10)
        spawnFood()
        handlerTimer.post(updateRunnable)
    }

    private fun spawnFood() {
        food = Point(Random.nextInt(1, numX - 1), Random.nextInt(1, numY - 1))
    }

    private fun updateGame() {
        val head = snake[0]
        val newHead = Point(head.x + dirX, head.y + dirY)

        if (newHead.x < 0 || newHead.x >= numX || newHead.y < 0 || newHead.y >= numY) {
            endGame()
            return
        }
        for (part in snake) {
            if (part == newHead) {
                endGame()
                return
            }
        }

        snake.add(0, newHead)
        if (newHead == food) {
            score += 10
            GameManager.playBeep()
            spawnFood()
        } else {
            snake.removeAt(snake.size - 1)
        }
    }

    private fun endGame() {
        isPlaying = false
        GameManager.playBeep(android.media.ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE)
        onOver(score)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFF0D1117.toInt())

        val cellW = width.toFloat() / numX
        val cellH = height.toFloat() / numY

        // Food
        paint.color = 0xFFFF1744.toInt()
        canvas.drawCircle(food.x * cellW + cellW / 2, food.y * cellH + cellH / 2, cellW / 2.3f, paint)

        // Snake
        for (i in snake.indices) {
            paint.color = if (i == 0) 0xFF00E676.toInt() else 0xFF69F0AE.toInt()
            val pt = snake[i]
            canvas.drawRoundRect(
                pt.x * cellW + 2, pt.y * cellH + 2,
                (pt.x + 1) * cellW - 2, (pt.y + 1) * cellH - 2,
                8f, 8f, paint
            )
        }

        // Score
        paint.color = Color.WHITE
        paint.textSize = 40f
        canvas.drawText("Score: $score", 30f, 60f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startTouchX = event.x
                startTouchY = event.y
            }
            MotionEvent.ACTION_UP -> {
                val dx = event.x - startTouchX
                val dy = event.y - startTouchY
                if (abs(dx) > abs(dy)) {
                    if (dx > 40 && dirX == 0) { dirX = 1; dirY = 0 }
                    else if (dx < -40 && dirX == 0) { dirX = -1; dirY = 0 }
                } else {
                    if (dy > 40 && dirY == 0) { dirX = 0; dirY = 1 }
                    else if (dy < -40 && dirY == 0) { dirX = 0; dirY = -1 }
                }
            }
        }
        return true
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isPlaying = false
        handlerTimer.removeCallbacks(updateRunnable)
    }
}

// 4. FLAPPY BIRD
@SuppressLint("ViewEventAttached")
class FlappyBirdView(context: Context, private val onOver: (Int) -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var birdY = 500f
    private var velocity = 0f
    private val gravity = 1.1f
    private val pipes = ArrayList<RectF>()
    private var score = 0
    private var isPlaying = true
    private val handlerLoop = Handler(Looper.getMainLooper())
    private val loop = object : Runnable {
        override fun run() {
            if (isPlaying) {
                update()
                invalidate()
                handlerLoop.postDelayed(this, 20)
            }
        }
    }

    init {
        handlerLoop.post(loop)
    }

    private fun addPipe() {
        val gap = 380f
        val pipeW = 120f
        val topH = Random.nextFloat() * (height - gap - 300) + 150
        pipes.add(RectF(width.toFloat(), 0f, width + pipeW, topH))
        pipes.add(RectF(width.toFloat(), topH + gap, width + pipeW, height.toFloat()))
    }

    private fun update() {
        velocity += gravity
        birdY += velocity

        if (pipes.isEmpty() || pipes.last().right < width - 360) {
            addPipe()
        }

        val birdRadius = 30f
        val birdX = 160f

        val it = pipes.iterator()
        while (it.hasNext()) {
            val pipe = it.next()
            pipe.left -= 7f
            pipe.right -= 7f

            if (RectF(birdX - birdRadius, birdY - birdRadius, birdX + birdRadius, birdY + birdRadius).intersect(pipe)) {
                endGame()
                return
            }
            if (pipe.right < 0) {
                it.remove()
                score += 5
                GameManager.playBeep()
            }
        }

        if (birdY > height || birdY < 0) {
            endGame()
        }
    }

    private fun endGame() {
        isPlaying = false
        onOver(score)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFF101B2B.toInt())

        // Pipes
        paint.color = 0xFF00E676.toInt()
        for (p in pipes) {
            canvas.drawRoundRect(p, 16f, 16f, paint)
        }

        // Bird
        paint.color = 0xFFFFD700.toInt()
        canvas.drawCircle(160f, birdY, 32f, paint)

        // Wing / eye
        paint.color = Color.BLACK
        canvas.drawCircle(175f, birdY - 8f, 6f, paint)

        paint.color = Color.WHITE
        paint.textSize = 50f
        canvas.drawText("Score: $score", 50f, 90f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            velocity = -18f
            GameManager.playBeep()
        }
        return true
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isPlaying = false
        handlerLoop.removeCallbacks(loop)
    }
}

// 5. CAR RACING
@SuppressLint("ViewEventAttached")
class CarRacingView(context: Context, private val onOver: (Int) -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var playerX = 2
    private var lanes = 5
    private val enemies = ArrayList<PointF>()
    private var score = 0
    private var isPlaying = true
    private val loopHandler = Handler(Looper.getMainLooper())
    private val loop = object : Runnable {
        override fun run() {
            if (isPlaying) {
                update()
                invalidate()
                loopHandler.postDelayed(this, 30)
            }
        }
    }

    init {
        loopHandler.post(loop)
    }

    private fun update() {
        if (Random.nextInt(100) < 6) {
            val lane = Random.nextInt(lanes)
            enemies.add(PointF(lane.toFloat(), -120f))
        }

        val laneW = width.toFloat() / lanes
        val it = enemies.iterator()
        while (it.hasNext()) {
            val e = it.next()
            e.y += 18f
            if (e.y > height + 100) {
                it.remove()
                score += 10
            } else if (e.y in (height - 250f)..(height - 50f) && e.x.toInt() == playerX) {
                isPlaying = false
                onOver(score)
                return
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFF161B22.toInt())
        val laneW = width.toFloat() / lanes

        // Lane lines
        paint.color = 0xFF30363D.toInt()
        paint.strokeWidth = 4f
        for (i in 1 until lanes) {
            canvas.drawLine(i * laneW, 0f, i * laneW, height.toFloat(), paint)
        }

        // Enemy cars
        paint.color = 0xFFFF1744.toInt()
        for (e in enemies) {
            canvas.drawRoundRect(e.x * laneW + 15, e.y, (e.x + 1) * laneW - 15, e.y + 120, 16f, 16f, paint)
        }

        // Player car
        paint.color = 0xFF00E5FF.toInt()
        canvas.drawRoundRect(playerX * laneW + 15, height - 220f, (playerX + 1) * laneW - 15, height - 100f, 16f, 16f, paint)

        paint.color = Color.WHITE
        paint.textSize = 45f
        canvas.drawText("Score: $score", 30f, 70f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val laneW = width.toFloat() / lanes
            val touchedLane = (event.x / laneW).toInt().coerceIn(0, lanes - 1)
            playerX = touchedLane
            GameManager.playBeep()
        }
        return true
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isPlaying = false
        loopHandler.removeCallbacks(loop)
    }
}

// 7. BRICK BREAKER
@SuppressLint("ViewEventAttached")
class BrickBreakerView(context: Context, private val onOver: (Int) -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var paddleX = 300f
    private val paddleW = 200f
    private var ballX = 400f
    private var ballY = 800f
    private var vx = 10f
    private var vy = -12f
    private val bricks = ArrayList<RectF>()
    private var score = 0
    private var isPlaying = true
    private val timer = Handler(Looper.getMainLooper())
    private val runn = object : Runnable {
        override fun run() {
            if (isPlaying) {
                update()
                invalidate()
                timer.postDelayed(this, 16)
            }
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        paddleX = (w - paddleW) / 2
        ballX = w / 2f
        ballY = h - 300f
        val cols = 6
        val rows = 5
        val bW = (w - 60f) / cols
        val bH = 60f
        bricks.clear()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                bricks.add(RectF(30f + c * bW + 4, 120f + r * bH + 4, 30f + (c + 1) * bW - 4, 120f + (r + 1) * bH - 4))
            }
        }
        timer.post(runn)
    }

    private fun update() {
        ballX += vx
        ballY += vy

        if (ballX < 20 || ballX > width - 20) vx = -vx
        if (ballY < 20) vy = -vy

        // Paddle hit
        if (ballY in (height - 180f)..(height - 150f) && ballX in paddleX..(paddleX + paddleW)) {
            vy = -abs(vy)
            GameManager.playBeep()
        }

        // Brick collision
        val it = bricks.iterator()
        while (it.hasNext()) {
            val b = it.next()
            if (b.contains(ballX, ballY)) {
                it.remove()
                vy = -vy
                score += 15
                GameManager.playBeep()
                break
            }
        }

        if (bricks.isEmpty()) {
            isPlaying = false
            onOver(score + 100)
        } else if (ballY > height) {
            isPlaying = false
            onOver(score)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFF0D1117.toInt())

        // Bricks
        paint.color = 0xFFFF9100.toInt()
        for (b in bricks) {
            canvas.drawRoundRect(b, 8f, 8f, paint)
        }

        // Paddle
        paint.color = 0xFF00E5FF.toInt()
        canvas.drawRoundRect(paddleX, height - 180f, paddleX + paddleW, height - 150f, 15f, 15f, paint)

        // Ball
        paint.color = 0xFFFFD700.toInt()
        canvas.drawCircle(ballX, ballY, 16f, paint)

        paint.color = Color.WHITE
        paint.textSize = 42f
        canvas.drawText("Score: $score", 30f, 60f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_MOVE || event.action == MotionEvent.ACTION_DOWN) {
            paddleX = (event.x - paddleW / 2).coerceIn(0f, width - paddleW)
        }
        return true
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isPlaying = false
        timer.removeCallbacks(runn)
    }
}

// 8. FRUIT NINJA
@SuppressLint("ViewEventAttached")
class FruitNinjaView(context: Context, private val onOver: (Int) -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    data class Fruit(var x: Float, var y: Float, var vy: Float, val isBomb: Boolean, var sliced: Boolean = false)
    private val items = ArrayList<Fruit>()
    private var score = 0
    private var isPlaying = true
    private val loop = Handler(Looper.getMainLooper())
    private val step = object : Runnable {
        override fun run() {
            if (isPlaying) {
                update()
                invalidate()
                loop.postDelayed(this, 25)
            }
        }
    }

    init {
        loop.post(step)
    }

    private fun update() {
        if (Random.nextInt(100) < 7 && items.size < 6) {
            val isBomb = Random.nextInt(10) == 0
            items.add(Fruit(Random.nextFloat() * (width - 150) + 75, height + 50f, -Random.nextFloat() * 12 - 24f, isBomb))
        }

        val it = items.iterator()
        while (it.hasNext()) {
            val f = it.next()
            f.y += f.vy
            f.vy += 0.85f
            if (f.y > height + 80) {
                it.remove()
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFF111726.toInt())

        for (f in items) {
            if (f.sliced) continue
            if (f.isBomb) {
                paint.color = 0xFFFF1744.toInt()
                canvas.drawCircle(f.x, f.y, 35f, paint)
                paint.color = Color.BLACK
                canvas.drawCircle(f.x, f.y, 20f, paint)
            } else {
                paint.color = 0xFFFF4081.toInt()
                canvas.drawCircle(f.x, f.y, 45f, paint)
                paint.color = 0xFF00E676.toInt()
                canvas.drawCircle(f.x, f.y, 25f, paint)
            }
        }

        paint.color = Color.WHITE
        paint.textSize = 45f
        canvas.drawText("Score: $score", 40f, 80f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_MOVE || event.action == MotionEvent.ACTION_DOWN) {
            val tx = event.x
            val ty = event.y

            for (f in items) {
                if (!f.sliced && hypot((tx - f.x).toDouble(), (ty - f.y).toDouble()) < 75) {
                    f.sliced = true
                    if (f.isBomb) {
                        isPlaying = false
                        onOver(score)
                        return true
                    } else {
                        score += 10
                        GameManager.playBeep()
                    }
                }
            }
        }
        return true
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isPlaying = false
        loop.removeCallbacks(step)
    }
}