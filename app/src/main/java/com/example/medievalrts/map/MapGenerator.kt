package com.example.medievalrts.map

import kotlin.random.Random
import kotlin.math.abs

class MapGenerator(
    private val seed: Int = 20261223
) {
    fun generate(): MapData {
        val map = MapData()
        val random = Random(seed)

        // 基础草地
        for (y in 0 until map.height) {
            for (x in 0 until map.width) {
                map.setTile(x, y, TileType.GRASS)
            }
        }

        // 生成森林
        repeat(75) {
            val centerX = random.nextInt(map.width)
            val centerY = random.nextInt(map.height)
            val radius = random.nextInt(3, 9)

            for (y in centerY - radius..centerY + radius) {
                for (x in centerX - radius..centerX + radius) {
                    if (x !in 0 until map.width ||
                        y !in 0 until map.height
                    ) continue

                    val dx = x - centerX
                    val dy = y - centerY

                    if (dx * dx + dy * dy <= radius * radius &&
                        random.nextFloat() > 0.12f
                    ) {
                        map.setTile(x, y, TileType.FOREST)
                    }
                }
            }
        }

        // 生成蜿蜒河流
        var riverX = map.width / 2

        for (y in 0 until map.height) {
            riverX += random.nextInt(-1, 2)
            riverX = riverX.coerceIn(30, map.width - 30)

            for (offset in -2..2) {
                val x = riverX + offset

                val type = if (abs(offset) <= 1) {
                    TileType.WATER
                } else {
                    TileType.SHALLOW_WATER
                }

                map.setTile(x, y, type)
            }
        }

        // 生成石矿
        repeat(30) {
            val cx = random.nextInt(8, map.width - 8)
            val cy = random.nextInt(8, map.height - 8)

            repeat(8) {
                val x = cx + random.nextInt(-2, 3)
                val y = cy + random.nextInt(-2, 3)

                if (map.getTile(x, y) == TileType.GRASS) {
                    map.setTile(x, y, TileType.STONE)
                }
            }
        }

        // 生成道路
        val roadY = map.height / 2

        for (x in 0 until map.width) {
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
