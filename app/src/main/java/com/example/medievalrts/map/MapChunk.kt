package com.example.medievalrts.map

data class MapChunk(
    val chunkX: Int,
    val chunkY: Int,
    val chunkSize: Int = 16
) {
    val startX: Int
        get() = chunkX * chunkSize

    val startY: Int
        get() = chunkY * chunkSize

    val endX: Int
        get() = startX + chunkSize

    val endY: Int
        get() = startY + chunkSize
}

class MapChunkManager(
    private val map: MapData,
    private val chunkSize: Int = 16
) {
    val columns =
        (map.width + chunkSize - 1) / chunkSize

    val rows =
        (map.height + chunkSize - 1) / chunkSize

    fun getVisibleChunks(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ): List<MapChunk> {
        val tileSize = map.tileSize

        val minX = (left / tileSize)
            .toInt()
            .coerceIn(0, map.width - 1) / chunkSize

        val minY = (top / tileSize)
            .toInt()
            .coerceIn(0, map.height - 1) / chunkSize

        val maxX = (right / tileSize)
            .toInt()
            .coerceIn(0, map.width - 1) / chunkSize

        val maxY = (bottom / tileSize)
            .toInt()
            .coerceIn(0, map.height - 1) / chunkSize

        val result = mutableListOf<MapChunk>()

        for (y in minY..maxY) {
            for (x in minX..maxX) {
                result.add(MapChunk(x, y, chunkSize))
            }
        }

        return result
    }
}
