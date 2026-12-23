

package com.example.medievalrts

import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View
import com.example.medievalrts.core.GameEngine
import com.example.medievalrts.core.GameLoop
import com.example.medievalrts.graphics.TerrainRenderer
import kotlin.math.hypot

class GameView(context: Context) : View(context) {

    private val engine = GameEngine()
    private val renderer = TerrainRenderer()

    private val gameLoop = GameLoop { delta ->
        engine.update(delta)
    }

    private var running = false
    private var lastFrameTime = 0L

    private var previousX = 0f
    private var previousY = 0f
    private var previousDistance = 0f

    init {
        isFocusable = true
    }

    // 重新开始游戏，生成一张随机地图
    fun newGame() {
        engine.newGame()

        previousX = 0f
        previousY = 0f
        previousDistance = 0f

        invalidate()
    }

    fun resumeGame() {
        if (running) return

        running = true
        lastFrameTime = System.nanoTime()
        gameLoop.reset()

        postInvalidateOnAnimation()
    }

    fun pauseGame() {
        running = false
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val now = System.nanoTime()

        if (lastFrameTime == 0L) {
            lastFrameTime = now
        }

        val delta = (now - lastFrameTime) / 1_000_000_000f
        lastFrameTime = now

        if (running) {
            gameLoop.tick(delta)
        }

        renderer.draw(
            canvas = canvas,
            map = engine.map,
            camera = engine.camera,
            chunks = engine.chunks,
            screenWidth = width,
            screenHeight = height
        )

        if (running) {
            postInvalidateOnAnimation()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {
                previousX = event.x
                previousY = event.y
                return true
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 2) {
                    previousDistance = pointerDistance(event)
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val distance = pointerDistance(event)

                    if (previousDistance > 0f && distance > 0f) {
                        val factor = distance / previousDistance

                        val focusX =
                            (event.getX(0) + event.getX(1)) / 2f

                        val focusY =
                            (event.getY(0) + event.getY(1)) / 2f

                        engine.camera.setZoom(
                            factor,
                            focusX,
                            focusY
                        )
                    }

                    previousDistance = distance
                } else {
                    val dx = event.x - previousX
                    val dy = event.y - previousY

                    engine.camera.move(dx, dy)
                }

                previousX = event.x
                previousY = event.y

                invalidate()
                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                previousDistance = 0f

                val remainingIndex =
                    if (event.actionIndex == 0) 1 else 0

                if (remainingIndex < event.pointerCount) {
                    previousX = event.getX(remainingIndex)
                    previousY = event.getY(remainingIndex)
                }

                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                previousDistance = 0f
                return true
            }
        }

        return true
    }

    private fun pointerDistance(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)

        return hypot(dx, dy)
    }
}

