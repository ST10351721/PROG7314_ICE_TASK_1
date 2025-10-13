// GameView.kt
package com.example.snake2025

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paintSnake = Paint().apply { isAntiAlias = true }
    private val paintFood = Paint().apply { isAntiAlias = true }
    private val paintGrid = Paint().apply { isAntiAlias = true }

    private val cols = 20
    private val rows = 20
    private var cellSize = 0f

    private val snake = ArrayDeque<Pair<Int, Int>>() // head at last
    private var direction = Direction.RIGHT
    private var nextDirection = direction

    private var food: Pair<Int, Int> = randomFood()
    private var running = false
    private var score = 0

    private val gameTickMs = 150L
    private val gestureDetector = GestureDetector(context, GestureListener())

    init {
        paintSnake.color = 0xFF1B5E20.toInt() // deep green
        paintFood.color = 0xFFD32F2F.toInt()  // red
        paintGrid.color = 0xFFBBBBBB.toInt()
        resetGame()
    }

    private fun resetGame() {
        snake.clear()
        val startX = cols / 2
        val startY = rows / 2
        snake.add(Pair(startX - 1, startY))
        snake.add(Pair(startX, startY))
        snake.add(Pair(startX + 1, startY))
        direction = Direction.RIGHT
        nextDirection = direction
        food = randomFood()
        score = 0
        running = true
        postInvalidate()
        removeCallbacks(gameRunnable)
        postDelayed(gameRunnable, gameTickMs)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        cellSize = (w.coerceAtMost(h) / cols.toFloat())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawGrid(canvas)
        drawFood(canvas)
        drawSnake(canvas)
    }

    private fun drawGrid(canvas: Canvas) {
        // optional: draw subtle grid if you want
    }

    private fun drawSnake(canvas: Canvas) {
        for ((x, y) in snake) {
            val rect = RectF(x * cellSize, y * cellSize, (x + 1) * cellSize, (y + 1) * cellSize)
            canvas.drawRoundRect(rect, 6f, 6f, paintSnake)
        }
    }

    private fun drawFood(canvas: Canvas) {
        val (fx, fy) = food
        val rect = RectF(fx * cellSize, fy * cellSize, (fx + 1) * cellSize, (fy + 1) * cellSize)
        canvas.drawOval(rect, paintFood)
    }

    private val gameRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            step()
            invalidate()
            postDelayed(this, gameTickMs)
        }
    }

    private fun step() {
        // update direction
        if (isOpposite(nextDirection, direction).not()) {
            direction = nextDirection
        }
        val head = snake.last()
        val newHead = when (direction) {
            Direction.UP -> Pair(head.first, head.second - 1)
            Direction.DOWN -> Pair(head.first, head.second + 1)
            Direction.LEFT -> Pair(head.first - 1, head.second)
            Direction.RIGHT -> Pair(head.first + 1, head.second)
        }

        // wall collision -> game over
        if (newHead.first < 0 || newHead.first >= cols || newHead.second < 0 || newHead.second >= rows) {
            onGameOver()
            return
        }

        // self collision
        if (snake.contains(newHead)) {
            onGameOver()
            return
        }

        snake.addLast(newHead)

        // eating
        if (newHead == food) {
            score += 10
            food = randomFood()
        } else {
            snake.removeFirst()
        }
    }

    private fun randomFood(): Pair<Int, Int> {
        while (true) {
            val x = Random.nextInt(cols)
            val y = Random.nextInt(rows)
            if (!snake.contains(Pair(x, y))) return Pair(x, y)
        }
    }

    private fun isOpposite(a: Direction, b: Direction): Boolean {
        return (a == Direction.UP && b == Direction.DOWN) ||
                (a == Direction.DOWN && b == Direction.UP) ||
                (a == Direction.LEFT && b == Direction.RIGHT) ||
                (a == Direction.RIGHT && b == Direction.LEFT)
    }

    fun changeDirection(d: Direction) {
        if (!isOpposite(d, direction)) nextDirection = d
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(event)
        return true
    }

    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        private val SWIPE_MIN_DIST = 80
        private val SWIPE_MAX_OFF_PATH = 200
        private val SWIPE_THRESHOLD_VEL = 50

        override fun onFling(e1: MotionEvent?, e2: MotionEvent?, velocityX: Float, velocityY: Float): Boolean {
            if (e1 == null || e2 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y
            if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                if (kotlin.math.abs(dx) > SWIPE_MIN_DIST) {
                    if (dx > 0) changeDirection(Direction.RIGHT) else changeDirection(Direction.LEFT)
                    return true
                }
            } else {
                if (kotlin.math.abs(dy) > SWIPE_MIN_DIST) {
                    if (dy > 0) changeDirection(Direction.DOWN) else changeDirection(Direction.UP)
                    return true
                }
            }
            return false
        }
    }

    private fun onGameOver() {
        running = false
        removeCallbacks(gameRunnable)

        // show simple dialog (requires context to be Activity)
        val ctx = context
        post {
            AlertDialog.Builder(ctx)
                .setTitle("Game Over")
                .setMessage("Score: $score")
                .setPositiveButton("Save & OK") { _, _ ->
                    saveScoreToFirestore()
                    resetGame()
                }
                .setNegativeButton("Play Again") { _, _ ->
                    resetGame()
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun saveScoreToFirestore() {
        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()

        val uid = auth.currentUser?.uid ?: "anonymous"
        val username = auth.currentUser?.displayName ?: auth.currentUser?.email ?: "Anonymous"

        val payload = hashMapOf(
            "uid" to uid,
            "username" to username,
            "score" to score,
            "timestamp" to com.google.firebase.Timestamp.now()
        )
        db.collection("scores").add(payload)
    }

    enum class Direction { UP, DOWN, LEFT, RIGHT }
}
