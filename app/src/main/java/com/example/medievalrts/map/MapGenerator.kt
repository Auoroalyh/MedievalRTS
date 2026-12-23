
package com.example.medievalrts.map

import kotlin.math.abs
import kotlin.random.Random

class MapGenerator {

    fun generate(seed: Int = Random.nextInt()): MapData {
        val map = MapData()
        val random = Random(seed)

        // 1. 基础草地
        for (y in 0 until map.height) {
            for (x in 0 until map.width) {
                map.setTile(x, y, TileType.GRASS)
            }
        }

        // 2. 森林群落
        repeat(58) {
            val centerX = random.nextInt(5, map.width - 5)
            val centerY = random.nextInt(5, map.height - 5)
            val radiusX = random.nextInt(4, 10)
            val radiusY = random.nextInt(4, 9)

            for (y in centerY - radiusY..centerY + radiusY) {
                for (x in centerX - radiusX..centerX + radiusX) {
                    if (x !in 0 until map.width ||
                        y !in 0 until map.height
                    ) continue

                    val dx = (x - centerX).toFloat() / radiusX
                    val dy = (y - centerY).toFloat() / radiusY
                    val distance = dx * dx + dy * dy

                    if (distance <= 1f && random.nextFloat() > 0.18f) {
                        map.setTile(x, y, TileType.FOREST)
                    }
                }
            }
        }

        // 3. 石矿群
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

        // 4. 蜿蜒河流：从地图上方流向下方
        var riverX = map.width / 2
        var drift = 0

        for (y in 0 until map.height) {
            // 避免河流每一格都剧烈转弯
            if (random.nextFloat() < 0.35f) {
                drift = random.nextInt(-1, 2)
            }

            riverX = (riverX + drift).coerceIn(12, map.width - 13)

            val riverWidth = if (random.nextFloat() < 0.12f) 3 else 2

            for (offset in -6..6) {
                val x = riverX + offset
                if (x !in 0 until map.width) continue

                val distance = abs(offset)

                when {
                    distance <= riverWidth -> {
                        map.setTile(x, y, TileType.WATER)
                    }

                    distance <= riverWidth + 2 -> {
                        map.setTile(x, y, TileType.SHALLOW_WATER)
                    }
                }
            }
        }

        // 5. 略微弯曲的道路
        var roadY = map.height / 2
        var roadDrift = 0

        for (x in 0 until map.width) {
            if (random.nextFloat() < 0.12f) {
                roadDrift = random.nextInt(-1, 2)
            }

            roadY = (roadY + roadDrift).coerceIn(8, map.height - 9)

            for (offset in -1..1) {
                val y = roadY + offset

                if (map.getTile(x, y) == TileType.GRASS) {
                    map.setTile(x, y, TileType.ROAD)
                }
            }
        }

        return map
    }
}
