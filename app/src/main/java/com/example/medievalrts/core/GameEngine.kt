package com.example.medievalrts.core

import com.example.medievalrts.map.*

class GameEngine {

    val map: MapData =
        MapGenerator(seed = 20261223).generate()

    val camera = Camera(map)

    val chunks = MapChunkManager(map)

    fun update(deltaTime: Float) {
        // 第一阶段暂时没有单位和战斗逻辑。
        // 后续在这里统一更新游戏系统。
    }
}
