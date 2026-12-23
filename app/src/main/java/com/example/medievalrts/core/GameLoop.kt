package com.example.medievalrts.core

class GameLoop(
    private val update: (Float) -> Unit
) {
    private val step = 1f / 60f

    private var accumulator = 0f

    fun tick(deltaTime: Float) {
        accumulator += deltaTime.coerceAtMost(0.25f)

        while (accumulator >= step) {
            update(step)
            accumulator -= step
        }
    }

    fun reset() {
        accumulator = 0f
    }
}
