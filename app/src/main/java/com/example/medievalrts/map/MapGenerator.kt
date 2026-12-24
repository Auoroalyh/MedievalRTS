


package com.example.medievalrts.map

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class MapGenerator(
    private val seed: Int = Random.nextInt()
) {

    private data class Point(
        val x: Float,
        val y: Float
    )

    fun generate(): MapData {
        val map = MapData()
        val random = Random(seed)

        // 1. 基础草地
        for (y in 0 until map.height) {
            for (x in 0 until map.width) {
                map.setTile(x, y, TileType.GRASS)
            }
        }

        // 2. 随机湖泊
        generateLakes(map, random)

        // 3. 随机方向的弯曲河流
        if (random.nextFloat() < 0.90f) {
            val riverCount = if (random.nextFloat() < 0.25f) 2 else 1

            repeat(riverCount) {
                generateRiver(map, random)
            }
        }

        // 4. 森林群落
        generateForests(map, random)

        // 5. 石矿群落
        generateStone(map, random)

        return map
    }

    // 随机湖泊
    private fun generateLakes(
        map: MapData,
        random: Random
    ) {
        repeat(random.nextInt(3, 8)) {
            val centerX = random.nextInt(12, map.width - 12)
            val centerY = random.nextInt(12, map.height - 12)

            val radiusX = random.nextInt(5, 16)
            val radiusY = random.nextInt(5, 13)

            for (y in centerY - radiusY - 2..centerY + radiusY + 2) {
                for (x in centerX - radiusX - 2..centerX + radiusX + 2) {

                    if (x !in 0 until map.width ||
                        y !in 0 until map.height
                    ) continue

                    val dx = (x - centerX).toFloat() / radiusX
                    val dy = (y - centerY).toFloat() / radiusY

                    val distance = dx * dx + dy * dy

                    // 不规则湖岸
                    val edgeNoise = random.nextFloat() * 0.16f - 0.08f
                    val adjustedDistance = distance + edgeNoise

                    when {
                        adjustedDistance < 0.62f -> {
                            map.setTile(x, y, TileType.WATER)
                        }

                        adjustedDistance < 1.12f -> {
                            map.setTile(x, y, TileType.SHALLOW_WATER)
                        }
                    }
                }
            }
        }
    }

    // 生成随机方向的河流
    private fun generateRiver(
        map: MapData,
        random: Random
    ) {
        val startSide = random.nextInt(4)

        var endSide = random.nextInt(4)

        while (endSide == startSide) {
            endSide = random.nextInt(4)
        }

        val start = createBorderPoint(startSide, map, random)
        val end = createBorderPoint(endSide, map, random)

        // 两个随机控制点决定河流的弯曲方向
        val control1 = Point(
            random.nextInt(20, map.width - 20).toFloat(),
            random.nextInt(20, map.height - 20).toFloat()
        )

        val control2 = Point(
            random.nextInt(20, map.width - 20).toFloat(),
            random.nextInt(20, map.height - 20).toFloat()
        )

        val distanceX = abs(end.x - start.x)
        val distanceY = abs(end.y - start.y)

        val steps = max(distanceX, distanceY).toInt() * 4

        val deepRadius = random.nextInt(1, 4)
        val bankRadius = random.nextInt(2, 5)

        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val oneMinusT = 1f - t

            // 三次贝塞尔曲线
            val px =
                oneMinusT * oneMinusT * oneMinusT * start.x +
                3f * oneMinusT * oneMinusT * t * control1.x +
                3f * oneMinusT * t * t * control2.x +
                t * t * t * end.x

            val py =
                oneMinusT * oneMinusT * oneMinusT * start.y +
                3f * oneMinusT * oneMinusT * t * control1.y +
                3f * oneMinusT * t * t * control2.y +
                t * t * t * end.y

            val centerX = px.toInt()
            val centerY = py.toInt()

            // 河道宽度轻微变化
            val widthVariation =
                if (random.nextFloat() < 0.12f) 1 else 0

            val currentDeep = deepRadius + widthVariation
            val currentOuter = currentDeep + bankRadius

            for (y in centerY - currentOuter..centerY + currentOuter) {
                for (x in centerX - currentOuter..centerX + currentOuter) {

                    if (x !in 0 until map.width ||
                        y !in 0 until map.height
                    ) continue

                    val dx = x - centerX
                    val dy = y - centerY
                    val distanceSquared = dx * dx + dy * dy

                    when {
                        distanceSquared <= currentDeep * currentDeep -> {
                            map.setTile(x, y, TileType.WATER)
                        }

                        distanceSquared <= currentOuter * currentOuter -> {
                            if (map.getTile(x, y) != TileType.WATER) {
                                map.setTile(
                                    x,
                                    y,
                                    TileType.SHALLOW_WATER
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 从地图四条边随机选择河流起点和终点
    private fun createBorderPoint(
        side: Int,
        map: MapData,
        random: Random
    ): Point {
        return when (side) {
            0 -> Point(
                0f,
                random.nextInt(map.height).toFloat()
            )

            1 -> Point(
                (map.width - 1).toFloat(),
                random.nextInt(map.height).toFloat()
            )

            2 -> Point(
                random.nextInt(map.width).toFloat(),
                0f
            )

            else -> Point(
                random.nextInt(map.width).toFloat(),
                (map.height - 1).toFloat()
            )
        }
    }

    // 森林群落
    private fun generateForests(
        map: MapData,
        random: Random
    ) {
        repeat(58) {
            val centerX = random.nextInt(5, map.width - 5)
            val centerY = random.nextInt(5, map.height - 5)

            val radiusX = random.nextInt(4, 11)
            val radiusY = random.nextInt(4, 10)

            for (y in centerY - radiusY..centerY + radiusY) {
                for (x in centerX - radiusX..centerX + radiusX) {

                    if (x !in 0 until map.width ||
                        y !in 0 until map.height
                    ) continue

                    val dx = (x - centerX).toFloat() / radiusX
                    val dy = (y - centerY).toFloat() / radiusY

                    val distance = dx * dx + dy * dy

                    if (distance <= 1f &&
                        random.nextFloat() > 0.20f &&
                        map.getTile(x, y) == TileType.GRASS
                    ) {
                        map.setTile(x, y, TileType.FOREST)
                    }
                }
            }
        }
    }

    // 石矿群落
    private fun generateStone(
        map: MapData,
        random: Random
    ) {
        repeat(24) {
            val centerX = random.nextInt(6, map.width - 6)
            val centerY = random.nextInt(6, map.height - 6)

            val radius = random.nextInt(2, 5)

            for (y in centerY - radius..centerY + radius) {
                for (x in centerX - radius..centerX + radius) {

                    if (x !in 0 until map.width ||
                        y !in 0 until map.height
                    ) continue

                    val dx = x - centerX
                    val dy = y - centerY

                    if (dx * dx + dy * dy <= radius * radius &&
                        random.nextFloat() > 0.25f &&
                        map.getTile(x, y) == TileType.GRASS
                    ) {
                        map.setTile(x, y, TileType.STONE)
                    }
                }
            }
        }
    }
}


