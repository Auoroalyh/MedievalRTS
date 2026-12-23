package com.example.medievalrts.graphics

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.example.medievalrts.map.*

class TerrainRenderer {

    private val paint = Paint().apply {
        isAntiAlias = false
    }

    private val grassColors = intArrayOf(
        0xFF526B38.toInt(),
        0xFF5C7540.toInt(),
        0xFF647C46.toInt(),
        0xFF485F32.toInt()
    )

    fun draw(
        canvas: Canvas,
        map: MapData,
        camera: Camera,
        chunks: MapChunkManager,
        screenWidth: Int,
        screenHeight: Int
    ) {
        canvas.drawColor(0xFF263B28.toInt())

        val zoom = camera.zoom
        val tileSize = map.tileSize

        val left = camera.visibleLeft()
        val top = camera.visibleTop()

        val right = left + screenWidth / zoom
        val bottom = top + screenHeight / zoom

        canvas.save()

        canvas.scale(zoom, zoom)
        canvas.translate(-left, -top)

        for (chunk in chunks.getVisibleChunks(
            left,
            top,
            right,
            bottom
        )) {
            drawChunk(canvas, map, chunk)
        }

        canvas.restore()
    }

    private fun drawChunk(
        canvas: Canvas,
        map: MapData,
        chunk: MapChunk
    ) {
        val tileSize = map.tileSize

        val endX = chunk.endX.coerceAtMost(map.width)
        val endY = chunk.endY.coerceAtMost(map.height)

        for (y in chunk.startY until endY) {
            for (x in chunk.startX until endX) {
                val type = map.getTile(x, y)

                val px = x * tileSize
                val py = y * tileSize

                drawTile(
                    canvas,
                    type,
                    px,
                    py,
                    tileSize,
                    x,
                    y
                )
            }
        }
    }

    private fun drawTile(
        canvas: Canvas,
        type: Int,
        x: Float,
        y: Float,
        size: Float,
        gridX: Int,
        gridY: Int
    ) {
        val rect = RectF(
            x,
            y,
            x + size + 0.5f,
            y + size + 0.5f
        )

        when (type) {
            TileType.GRASS -> {
                val index = (
                    (gridX * 13 + gridY * 7) ushr 2
                ) % grassColors.size

                paint.color = grassColors[index]
                canvas.drawRect(rect, paint)

                drawGrassDetails(canvas, x, y, size, gridX, gridY)
            }

            TileType.FOREST -> {
                paint.color = 0xFF40552D.toInt()
                canvas.drawRect(rect, paint)

                paint.color = 0xFF263F25.toInt()
                canvas.drawCircle(
                    x + size * 0.5f,
                    y + size * 0.5f,
                    size * 0.42f,
                    paint
                )

                paint.color = 0xFF657D3E.toInt()
                canvas.drawCircle(
                    x + size * 0.4f,
                    y + size * 0.35f,
                    size * 0.23f,
                    paint
                )
            }

            TileType.WATER -> {
                paint.color = 0xFF365D79.toInt()
                canvas.drawRect(rect, paint)

                paint.color = 0xFF477B94.toInt()
                canvas.drawRect(
                    x + size * 0.2f,
                    y + size * 0.4f,
                    x + size * 0.65f,
                    y + size * 0.48f,
                    paint
                )
            }

            TileType.SHALLOW_WATER -> {
                paint.color = 0xFF829D83.toInt()
                canvas.drawRect(rect, paint)
            }

            TileType.ROAD -> {
                paint.color = 0xFF92764F.toInt()
                canvas.drawRect(rect, paint)

                paint.color = 0xFFAA8A5C.toInt()
                canvas.drawRect(
                    x + size * 0.2f,
                    y + size * 0.3f,
                    x + size * 0.7f,
                    y + size * 0.42f,
                    paint
                )
            }

            TileType.STONE -> {
                paint.color = 0xFF77766A.toInt()
                canvas.drawRect(rect, paint)

                paint.color = 0xFFAAA697.toInt()
                canvas.drawRect(
                    x + size * 0.2f,
                    y + size * 0.2f,
                    x + size * 0.65f,
                    y + size * 0.6f,
                    paint
                )
            }
        }
    }

    private fun drawGrassDetails(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gridX: Int,
        gridY: Int
    ) {
        if ((gridX * 17 + gridY * 23) % 7 != 0) {
            return
        }

        paint.color = 0xFF879657.toInt()

        canvas.drawRect(
            x + size * 0.25f,
            y + size * 0.3f,
            x + size * 0.38f,
            y + size * 0.42f,
            paint
        )
    }
}
