
package com.example.medievalrts.graphics

import android.graphics.Canvas
import android.graphics.Paint
import com.example.medievalrts.map.*
import kotlin.math.abs

class TerrainRenderer {

    private val paint = Paint().apply {
        isAntiAlias = false
        style = Paint.Style.FILL
    }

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
        val left = camera.visibleLeft()
        val top = camera.visibleTop()
        val right = left + screenWidth / zoom
        val bottom = top + screenHeight / zoom

        canvas.save()
        canvas.scale(zoom, zoom)
        canvas.translate(-left, -top)

        for (chunk in chunks.getVisibleChunks(left, top, right, bottom)) {
            drawChunk(canvas, map, chunk)
        }

        canvas.restore()
    }

    private fun drawChunk(
        canvas: Canvas,
        map: MapData,
        chunk: MapChunk
    ) {
        val size = map.tileSize
        val endX = chunk.endX.coerceAtMost(map.width)
        val endY = chunk.endY.coerceAtMost(map.height)

        for (y in chunk.startY until endY) {
            for (x in chunk.startX until endX) {
                drawTile(
                    canvas,
                    map,
                    map.getTile(x, y),
                    x * size,
                    y * size,
                    size,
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
        gx: Int,
        gy: Int
    ) {
        when (type) {
            TileType.GRASS -> drawGrass(canvas, x, y, size, gx, gy)

            TileType.FOREST -> drawForest(
                canvas, x, y, size, gx, gy, false
            )

            TileType.SNOW_FOREST -> drawForest(
                canvas, x, y, size, gx, gy, true
            )

            TileType.WATER -> drawWater(
                canvas, x, y, size, gx, gy
            )

            TileType.SHALLOW_WATER -> drawShallowWater(
                canvas, x, y, size, gx, gy
            )

            TileType.STONE -> drawStone(
                canvas, x, y, size, gx, gy
            )

            TileType.PLATEAU -> drawPlateau(
                canvas, x, y, size, gx, gy
            )

            TileType.CLIFF -> drawCliff(
                canvas, x, y, size, gx, gy
            )

            TileType.SAND -> drawSand(
                canvas, x, y, size, gx, gy
            )

            TileType.DUNE -> drawDune(
                canvas, x, y, size, gx, gy
            )

            TileType.CACTUS -> drawCactus(
                canvas, x, y, size, gx, gy
            )

            TileType.SNOW -> drawSnow(
                canvas, x, y, size, gx, gy
            )

            TileType.ICE -> drawIce(
                canvas, x, y, size, gx, gy
            )

            TileType.MUD -> drawMud(
                canvas, x, y, size, gx, gy
            )

            TileType.ROAD -> drawRoad(
                canvas, x, y, size, gx, gy
            )

            else -> drawGrass(canvas, x, y, size, gx, gy)
        }

        // 水岸过渡细节
        if (type == TileType.GRASS || type == TileType.SAND) {
            drawShoreDetails(canvas, map, x, y, size, gx, gy)
        }
    }

    private fun base(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        color: Int
    ) {
        paint.color = color
        canvas.drawRect(
            x, y, x + size + 0.5f, y + size + 0.5f, paint
        )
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
        base(canvas, x, y, size, grassColors[hash(gx, gy, 1) % grassColors.size])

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

    // 普通森林与雪松林
    private fun drawForest(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int,
        snowy: Boolean
    ) {
        base(
            canvas, x, y, size,
            if (snowy) 0xFFDCE4DF.toInt() else 0xFF3D542F.toInt()
        )

        val variation = hash(gx, gy, 5) % 3
        val cx = x + size * (0.46f + variation * 0.025f)
        val cy = y + size * 0.43f
        val radius = size * (0.34f + variation * 0.025f)

        // 树木投影
        paint.color = if (snowy) {
            0xFFADBDBD.toInt()
        } else {
            0xFF263D25.toInt()
        }

        canvas.drawOval(
            x + size * 0.18f,
            y + size * 0.48f,
            x + size * 0.88f,
            y + size * 0.91f,
            paint
        )

        if (snowy) {
            drawPineTree(canvas, cx, cy, size, radius)
        } else {
            drawBroadTree(canvas, cx, cy, size, radius, variation)
        }
    }

    private fun drawBroadTree(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        radius: Float,
        variation: Int
    ) {
        paint.color = 0xFF68472C.toInt()
        canvas.drawRect(
            cx - size * 0.07f,
            cy + size * 0.05f,
            cx + size * 0.08f,
            cy + size * 0.86f,
            paint
        )

        paint.color = 0xFF244326.toInt()
        canvas.drawCircle(cx + size * 0.04f, cy + size * 0.04f, radius, paint)

        paint.color = when (variation) {
            0 -> 0xFF426B36.toInt()
            1 -> 0xFF4D7439.toInt()
            else -> 0xFF385F32.toInt()
        }
        canvas.drawCircle(cx, cy, radius * 0.88f, paint)

        paint.color = 0xFF73914A.toInt()
        canvas.drawCircle(
            cx - size * 0.12f,
            cy - size * 0.12f,
            radius * 0.42f,
            paint
        )

        paint.color = 0xFF2D512C.toInt()
        canvas.drawCircle(
            cx + size * 0.17f,
            cy + size * 0.13f,
            radius * 0.35f,
            paint
        )
    }

    private fun drawPineTree(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        radius: Float
    ) {
        // 树干
        paint.color = 0xFF69523B.toInt()
        canvas.drawRect(
            cx - size * 0.055f,
            cy,
            cx + size * 0.055f,
            cy + size * 0.42f,
            paint
        )

        // 松树深色底层
        paint.color = 0xFF24483E.toInt()
        canvas.drawCircle(cx, cy, radius, paint)

        // 三层松枝
        paint.color = 0xFF356B58.toInt()
        canvas.drawRect(
            cx - size * 0.28f, cy - size * 0.12f,
            cx + size * 0.28f, cy + size * 0.05f, paint
        )
        canvas.drawRect(
            cx - size * 0.23f, cy + size * 0.02f,
            cx + size * 0.23f, cy + size * 0.19f, paint
        )
        canvas.drawRect(
            cx - size * 0.17f, cy + size * 0.15f,
            cx + size * 0.17f, cy + size * 0.30f, paint
        )

        // 积雪
        paint.color = 0xFFEAF1EC.toInt()
        canvas.drawRect(
            cx - size * 0.20f, cy - size * 0.10f,
            cx - size * 0.02f, cy - size * 0.04f, paint
        )
        canvas.drawRect(
            cx + size * 0.04f, cy + size * 0.04f,
            cx + size * 0.18f, cy + size * 0.10f, paint
        )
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
        base(canvas, x, y, size, 0xFF315B78.toInt())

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

    // 浅水
    private fun drawShallowWater(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFF829B79.toInt())

        paint.color = 0xFF9BA887.toInt()
        canvas.drawRect(
            x + size * 0.12f,
            y + size * 0.18f,
            x + size * 0.72f,
            y + size * 0.30f,
            paint
        )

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

    // 湖岸和河岸过渡
    private fun drawShoreDetails(
        canvas: Canvas,
        map: MapData,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        val waterNearby =
            map.getTile(gx - 1, gy) == TileType.WATER ||
            map.getTile(gx + 1, gy) == TileType.WATER ||
            map.getTile(gx, gy - 1) == TileType.WATER ||
            map.getTile(gx, gy + 1) == TileType.WATER ||
            map.getTile(gx - 1, gy) == TileType.SHALLOW_WATER ||
            map.getTile(gx + 1, gy) == TileType.SHALLOW_WATER ||
            map.getTile(gx, gy - 1) == TileType.SHALLOW_WATER ||
            map.getTile(gx, gy + 1) == TileType.SHALLOW_WATER

        if (waterNearby && hash(gx, gy, 20) % 2 == 0) {
            paint.color = 0xFFB2A47C.toInt()
            canvas.drawRect(
                x + size * 0.12f,
                y + size * 0.78f,
                x + size * 0.45f,
                y + size * 0.86f,
                paint
            )
        }
    }

    // 石矿
    private fun drawStone(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFF62665C.toInt())

        paint.color = 0xFF414940.toInt()
        canvas.drawRect(
            x + size * 0.16f, y + size * 0.50f,
            x + size * 0.82f, y + size * 0.86f, paint
        )

        paint.color = 0xFF92958A.toInt()
        canvas.drawRect(
            x + size * 0.18f, y + size * 0.20f,
            x + size * 0.76f, y + size * 0.64f, paint
        )

        paint.color = 0xFFC0BDA9.toInt()
        canvas.drawRect(
            x + size * 0.27f, y + size * 0.23f,
            x + size * 0.55f, y + size * 0.33f, paint
        )

        if (hash(gx, gy, 12) % 3 == 0) {
            paint.color = 0xFFB2A77B.toInt()
            canvas.drawRect(
                x + size * 0.65f, y + size * 0.70f,
                x + size * 0.76f, y + size * 0.79f, paint
            )
        }
    }

    // 高原顶部
    private fun drawPlateau(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFF827D65.toInt())

        paint.color = 0xFF9D9879.toInt()
        canvas.drawRect(
            x + size * 0.08f,
            y + size * 0.08f,
            x + size * 0.90f,
            y + size * 0.88f,
            paint
        )

        paint.color = 0xFFB2A77F.toInt()
        canvas.drawRect(
            x + size * 0.18f,
            y + size * 0.18f,
            x + size * 0.60f,
            y + size * 0.28f,
            paint
        )

        if (hash(gx, gy, 31) % 4 == 0) {
            paint.color = 0xFF686B5A.toInt()
            canvas.drawRect(
                x + size * 0.65f,
                y + size * 0.55f,
                x + size * 0.82f,
                y + size * 0.72f,
                paint
            )
        }
    }

    // 高原悬崖边缘
    private fun drawCliff(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFF514D43.toInt())

        paint.color = 0xFF827B68.toInt()
        canvas.drawRect(
            x, y,
            x + size, y + size * 0.30f, paint
        )

        paint.color = 0xFF383B36.toInt()
        canvas.drawRect(
            x + size * 0.08f,
            y + size * 0.40f,
            x + size * 0.92f,
            y + size * 0.95f,
            paint
        )

        paint.color = 0xFFAAA087.toInt()
        canvas.drawRect(
            x + size * 0.12f,
            y + size * 0.25f,
            x + size * 0.35f,
            y + size * 0.40f,
            paint
        )
    }

    // 沙地
    private fun drawSand(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        val colors = intArrayOf(
            0xFFC5A36A.toInt(),
            0xFFD0B176.toInt(),
            0xFFB9955D.toInt(),
            0xFFC9AA73.toInt()
        )

        base(canvas, x, y, size, colors[hash(gx, gy, 40) % colors.size])

        paint.color = 0xFFAE8956.toInt()
        if (hash(gx, gy, 41) % 3 == 0) {
            canvas.drawRect(
                x + size * 0.15f,
                y + size * 0.35f,
                x + size * 0.70f,
                y + size * 0.40f,
                paint
            )
        }

        paint.color = 0xFFE2C58C.toInt()
        canvas.drawRect(
            x + size * 0.55f,
            y + size * 0.72f,
            x + size * 0.72f,
            y + size * 0.78f,
            paint
        )
    }

    // 沙丘
    private fun drawDune(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFFC6A36B.toInt())

        val shift = hash(gx, gy, 42) % 20

        paint.color = 0xFFDDBD82.toInt()
        canvas.drawOval(
            x + size * 0.05f,
            y + size * (0.18f + shift / 100f),
            x + size * 0.95f,
            y + size * 0.72f,
            paint
        )

        paint.color = 0xFFAA895A.toInt()
        canvas.drawRect(
            x + size * 0.12f,
            y + size * 0.68f,
            x + size * 0.86f,
            y + size * 0.76f,
            paint
        )
    }

    // 仙人掌
    private fun drawCactus(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFFC7A56D.toInt())

        paint.color = 0xFF805E3E.toInt()
        canvas.drawRect(
            x + size * 0.30f,
            y + size * 0.72f,
            x + size * 0.78f,
            y + size * 0.82f,
            paint
        )

        val shift = hash(gx, gy, 43) % 10

        paint.color = 0xFF39764B.toInt()
        canvas.drawRect(
            x + size * 0.43f,
            y + size * (0.22f + shift / 100f),
            x + size * 0.59f,
            y + size * 0.78f,
            paint
        )

        canvas.drawRect(
            x + size * 0.27f,
            y + size * 0.43f,
            x + size * 0.44f,
            y + size * 0.53f,
            paint
        )

        canvas.drawRect(
            x + size * 0.27f,
            y + size * 0.33f,
            x + size * 0.36f,
            y + size * 0.48f,
            paint
        )

        canvas.drawRect(
            x + size * 0.57f,
            y + size * 0.35f,
            x + size * 0.73f,
            y + size * 0.45f,
            paint
        )

        canvas.drawRect(
            x + size * 0.65f,
            y + size * 0.25f,
            x + size * 0.73f,
            y + size * 0.42f,
            paint
        )

        paint.color = 0xFF8EAC6B.toInt()
        canvas.drawRect(
            x + size * 0.47f,
            y + size * 0.28f,
            x + size * 0.51f,
            y + size * 0.65f,
            paint
        )
    }

    // 雪地
    private fun drawSnow(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFFDCE8E8.toInt())

        if (hash(gx, gy, 50) % 3 == 0) {
            paint.color = 0xFFC3D5D9.toInt()
            canvas.drawRect(
                x + size * 0.10f,
                y + size * 0.22f,
                x + size * 0.72f,
                y + size * 0.32f,
                paint
            )
        }

        if (hash(gx, gy, 51) % 4 == 0) {
            paint.color = 0xFFF7FBF8.toInt()
            canvas.drawRect(
                x + size * 0.55f,
                y + size * 0.65f,
                x + size * 0.82f,
                y + size * 0.75f,
                paint
            )
        }
    }

    // 冰冻湖面
    private fun drawIce(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFF9BC7D1.toInt())

        paint.color = 0xFFD7F0F0.toInt()
        canvas.drawRect(
            x + size * 0.12f,
            y + size * 0.18f,
            x + size * 0.78f,
            y + size * 0.26f,
            paint
        )

        paint.color = 0xFF76AAB9.toInt()
        canvas.drawRect(
            x + size * 0.48f,
            y + size * 0.52f,
            x + size * 0.82f,
            y + size * 0.57f,
            paint
        )

        if (hash(gx, gy, 52) % 4 == 0) {
            paint.color = 0xFFEAF7F5.toInt()
            canvas.drawRect(
                x + size * 0.25f,
                y + size * 0.68f,
                x + size * 0.50f,
                y + size * 0.73f,
                paint
            )
        }
    }

    // 泥地
    private fun drawMud(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFF766448.toInt())

        paint.color = 0xFF947B57.toInt()
        canvas.drawOval(
            x + size * 0.12f,
            y + size * 0.20f,
            x + size * 0.76f,
            y + size * 0.68f,
            paint
        )

        paint.color = 0xFF4E4939.toInt()
        if (hash(gx, gy, 60) % 2 == 0) {
            canvas.drawRect(
                x + size * 0.25f,
                y + size * 0.72f,
                x + size * 0.70f,
                y + size * 0.80f,
                paint
            )
        }
    }

    // 保留道路兼容
    private fun drawRoad(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        gx: Int,
        gy: Int
    ) {
        base(canvas, x, y, size, 0xFF806443.toInt())

        paint.color = 0xFFA0845A.toInt()
        canvas.drawRect(
            x,
            y + size * 0.20f,
            x + size,
            y + size * 0.80f,
            paint
        )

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
    }

    // 稳定哈希，避免每帧随机变化
    private fun hash(x: Int, y: Int, salt: Int): Int {
        var value = x * 374761393 +
            y * 668265263 +
            salt * 1442695041

        value = (value xor (value ushr 13)) * 1274126177
        value = value xor (value ushr 16)

        return value and Int.MAX_VALUE
    }
}
