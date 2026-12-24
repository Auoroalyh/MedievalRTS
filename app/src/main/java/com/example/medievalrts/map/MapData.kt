
package com.example.medievalrts.map

object TileType {
    const val GRASS = 0
    const val FOREST = 1
    const val WATER = 2
    const val ROAD = 3
    const val STONE = 4
    const val SHALLOW_WATER = 5

    const val PLATEAU = 6
    const val CLIFF = 7
    const val SAND = 8
    const val DUNE = 9
    const val CACTUS = 10
    const val SNOW = 11
    const val SNOW_FOREST = 12
    const val ICE = 13
    const val MUD = 14
}

class MapData(
    val width: Int = 256,
    val height: Int = 256,
    val tileSize: Float = 32f
) {
    private val tiles = IntArray(width * height) {
        TileType.GRASS
    }

    fun getTile(x: Int, y: Int): Int {
        if (x !in 0 until width ||
            y !in 0 until height
        ) {
            return TileType.WATER
        }

        return tiles[y * width + x]
    }

    fun setTile(x: Int, y: Int, type: Int) {
        if (x !in 0 until width ||
            y !in 0 until height
        ) {
            return
        }

        tiles[y * width + x] = type
    }

    fun worldWidth(): Float {
        return width * tileSize
    }

    fun worldHeight(): Float {
        return height * tileSize
    }
}
