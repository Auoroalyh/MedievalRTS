package com.example.medievalrts.map

import kotlin.math.max
import kotlin.math.min

class Camera(
    private val map: MapData
) {
    var x = 0f
        private set

    var y = 0f
        private set

    var zoom = 1f
        private set

    private val minZoom = 0.35f
    private val maxZoom = 3f

    fun move(dx: Float, dy: Float) {
        x -= dx / zoom
        y -= dy / zoom

        clamp()
    }

    fun setZoom(
        factor: Float,
        focusX: Float,
        focusY: Float
    ) {
        val worldX = x + focusX / zoom
        val worldY = y + focusY / zoom

        zoom = (zoom * factor).coerceIn(
            minZoom,
            maxZoom
        )

        x = worldX - focusX / zoom
        y = worldY - focusY / zoom

        clamp()
    }

    fun screenToWorldX(screenX: Float): Float =
        x + screenX / zoom

    fun screenToWorldY(screenY: Float): Float =
        y + screenY / zoom

    fun clamp() {
        val maxX = max(
            0f,
            map.worldWidth() - 1f
        )

        val maxY = max(
            0f,
            map.worldHeight() - 1f
        )

        x = x.coerceIn(0f, maxX)
        y = y.coerceIn(0f, maxY)
    }

    fun visibleLeft(): Float = x
    fun visibleTop(): Float = y
}
