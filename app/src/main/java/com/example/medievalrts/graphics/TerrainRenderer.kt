
package com.example.medievalrts.graphics

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.example.medievalrts.map.*
import kotlin.math.abs

class TerrainRenderer {

    private val paint = Paint().apply {
        isAntiAlias = false
        style = Paint.Style.FILL
    }

    private val tileRect = RectF()

    private val grassColors = intArrayOf(
        0xFF526B38.toInt(),
        0xFF5C7540.toInt(),
        0xFF647C46.toInt(),
        0xFF485F32.toInt(),
        0xFF71834A.toInt()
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
                    map,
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
        map: MapData,
        type: Int,
        x: Float,
        y: Float,
        size: Float,
        gridX: Int,
        gridY: Int
    ) {
        tileRect.set(
            x,
            y,
            x + size + 0.5f,
            y + size + 0.5f
        )

        when (type) {
            TileType.GRASS -> drawGrass(
                canvas, x, y, size, gridX, gridY
            )

            TileType.FOREST -> drawForest(
                canvas, x, y, size, gridX, gridY
            )

            TileType.WATER -> drawWater(
                canvas, x, y, size, gridX, gridY
            )

            TileType.SHALLOW_WATER -> drawShallowWater(
                canvas, x, y, size, gridX, gridY
            )

            TileType.ROAD -> drawRoad(
                canvas, x, y, size, gridX, gridY
            )

            TileType.STONE -> drawStone(
                canvas, x, y, size, gridX, gridY
            )
        }
    }

    // 草地
    private fun drawGrass(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        val variation = hash(gx, gy, 1) % grassColors.size

        paint.color = grassColors[variation]
        canvas.drawRect(x, y, x + size + 0.5f, y + size + 0.5f, paint)

        // 小片深色草地
        if (hash(gx, gy, 2) % 3 == 0) {
            paint.color = 0xFF405A32.toInt()
            canvas.drawRect(
                x + size * 0.12f,
                y + size * 0.68f,
                x + size * 0.38f,
                y + size * 0.78f,
                paint
            )
        }

        // 草丛
        if (hash(gx, gy, 3) % 4 == 0) {
            paint.color = 0xFF879957.toInt()

            canvas.drawRect(
                x + size * 0.25f,
                y + size * 0.25f,
                x + size * 0.34f,
                y + size * 0.43f,
                paint
            )

            canvas.drawRect(
                x + size * 0.38f,
                y + size * 0.30f,
                x + size * 0.47f,
                y + size * 0.45f,
                paint
            )
        }

        // 零星碎石
        if (hash(gx, gy, 4) % 13 == 0) {
            paint.color = 0xFFAAA58A.toInt()
            canvas.drawRect(
                x + size * 0.70f,
                y + size * 0.72f,
                x + size * 0.79f,
                y + size * 0.81f,
                paint
            )
        }
    }

    // 森林：树影、树干、树冠和高光
    private fun drawForest(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        paint.color = 0xFF3D542F.toInt()
        canvas.drawRect(x, y, x + size + 0.5f, y + size + 0.5f, paint)

        val variation = hash(gx, gy, 5) % 3

        val centerX = x + size * (0.46f + variation * 0.025f)
        val centerY = y + size * 0.43f
        val radius = size * (0.34f + variation * 0.025f)

        // 地面阴影
        paint.color = 0xFF263D25.toInt()
        canvas.drawOval(
            x + size * 0.18f,
            y + size * 0.48f,
            x + size * 0.88f,
            y + size * 0.91f,
            paint
        )

        // 树干
        paint.color = 0xFF68472C.toInt()
        canvas.drawRect(
            centerX - size * 0.07f,
            centerY + size * 0.05f,
            centerX + size * 0.08f,
            y + size * 0.86f,
            paint
        )

        // 树冠底层
        paint.color = 0xFF244326.toInt()
        canvas.drawCircle(
            centerX + size * 0.04f,
            centerY + size * 0.04f,
            radius,
            paint
        )

        // 树冠主体
        paint.color = when (variation) {
            0 -> 0xFF426B36.toInt()
            1 -> 0xFF4D7439.toInt()
            else -> 0xFF385F32.toInt()
        }

        canvas.drawCircle(
            centerX,
            centerY,
            radius * 0.88f,
            paint
        )

        // 树冠高光
        paint.color = 0xFF73914A.toInt()
        canvas.drawCircle(
            centerX - size * 0.12f,
            centerY - size * 0.12f,
            radius * 0.42f,
            paint
        )

        // 树冠暗部
        paint.color = 0xFF2D512C.toInt()
        canvas.drawCircle(
            centerX + size * 0.17f,
            centerY + size * 0.13f,
            radius * 0.35f,
            paint
        )

        // 少量亮叶
        if (hash(gx, gy, 6) % 2 == 0) {
            paint.color = 0xFF91A85A.toInt()
            canvas.drawRect(
                centerX - size * 0.20f,
                centerY - size * 0.20f,
                centerX - size * 0.10f,
                centerY - size * 0.10f,
                paint
            )
        }
    }

    // 深水
    private fun drawWater(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        paint.color = 0xFF315B78.toInt()
        canvas.drawRect(x, y, x + size + 0.5f, y + size + 0.5f, paint)

        // 水底深色区域
        if (hash(gx, gy, 7) % 3 == 0) {
            paint.color = 0xFF294D6A.toInt()
            canvas.drawRect(
                x + size * 0.10f,
                y + size * 0.65f,
                x + size * 0.90f,
                y + size * 0.78f,
                paint
            )
        }

        // 水面波纹
        paint.color = 0xFF56839A.toInt()
        val offset = hash(gx, gy, 8) % 12

        canvas.drawRect(
            x + size * 0.18f,
            y + size * (0.28f + offset / 100f),
            x + size * 0.57f,
            y + size * (0.34f + offset / 100f),
            paint
        )

        if (hash(gx, gy, 9) % 2 == 0) {
            paint.color = 0xFF79A1A8.toInt()
            canvas.drawRect(
                x + size * 0.62f,
                y + size * 0.70f,
                x + size * 0.82f,
                y + size * 0.75f,
                paint
            )
        }
    }

    // 浅水和河岸
    private fun drawShallowWater(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        paint.color = 0xFF829B79.toInt()
        canvas.drawRect(x, y, x + size + 0.5f, y + size + 0.5f, paint)

        paint.color = 0xFF9BA887.toInt()
        canvas.drawRect(
            x + size * 0.12f,
            y + size * 0.18f,
            x + size * 0.72f,
            y + size * 0.30f,
            paint
        )

        // 河岸小石子
        if (hash(gx, gy, 10) % 3 == 0) {
            paint.color = 0xFFC0B89A.toInt()
            canvas.drawRect(
                x + size * 0.68f,
                y + size * 0.63f,
                x + size * 0.83f,
                y + size * 0.75f,
                paint
            )
        }
    }

    // 泥土道路
    private fun drawRoad(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        paint.color = 0xFF806443.toInt()
        canvas.drawRect(x, y, x + size + 0.5f, y + size + 0.5f, paint)

        // 道路中央较浅的泥土
        paint.color = 0xFFA0845A.toInt()
        canvas.drawRect(
            x,
            y + size * 0.20f,
            x + size,
            y + size * 0.80f,
            paint
        )

        // 车辙
        paint.color = 0xFF70563C.toInt()
        canvas.drawRect(
            x + size * 0.20f,
            y + size * 0.28f,
            x + size * 0.29f,
            y + size * 0.72f,
            paint
        )

        canvas.drawRect(
            x + size * 0.70f,
            y + size * 0.28f,
            x + size * 0.79f,
            y + size * 0.72f,
            paint
        )

        // 小碎石
        if (hash(gx, gy, 11) % 3 == 0) {
            paint.color = 0xFFC1A77A.toInt()
            canvas.drawRect(
                x + size * 0.43f,
                y + size * 0.43f,
                x + size * 0.53f,
                y + size * 0.53f,
                paint
            )
        }
    }

    // 石矿和岩块
    private fun drawStone(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        paint.color = 0xFF62665C.toInt()
        canvas.drawRect(x, y, x + size + 0.5f, y + size + 0.5f, paint)

        // 岩石阴影
        paint.color = 0xFF414940.toInt()
        canvas.drawRect(
            x + size * 0.16f,
            y + size * 0.50f,
            x + size * 0.82f,
            y + size * 0.86f,
            paint
        )

        // 主岩块
        paint.color = 0xFF92958A.toInt()
        canvas.drawRect(
            x + size * 0.18f,
            y + size * 0.20f,
            x + size * 0.76f,
            y + size * 0.64f,
            paint
        )

        // 岩石高光
        paint.color = 0xFFC0BDA9.toInt()
        canvas.drawRect(
            x + size * 0.27f,
            y + size * 0.23f,
            x + size * 0.55f,
            y + size * 0.33f,
            paint
        )

        // 岩石裂纹
        paint.color = 0xFF555A52.toInt()
        canvas.drawRect(
            x + size * 0.48f,
            y + size * 0.36f,
            x + size * 0.54f,
            y + size * 0.57f,
            paint
        )

        // 少量矿石色斑
        if (hash(gx, gy, 12) % 3 == 0) {
            paint.color = 0xFFB2A77B.toInt()
            canvas.drawRect(
                x + size * 0.65f,
                y + size * 0.70f,
                x + size * 0.76f,
                y + size * 0.79f,
                paint
            )
        }
    }

    // 稳定的格子哈希：同一格每次绘制都得到相同细节
    private fun hash(x: Int, y: Int, salt: Int): Int {
        var value = x * 374761393 +
            y * 668265263 +
            salt * 1442695041

        value = (value xor (value ushr 13)) * 1274126177
        value = value xor (value ushr 16)

        return abs(value)
    }
}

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
