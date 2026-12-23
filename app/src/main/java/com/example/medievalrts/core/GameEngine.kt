
package com.example.medievalrts.core

import com.example.medievalrts.map.*

class GameEngine {

    // 当前地图
    var map: MapData = MapGenerator().generate()
        private set

    // 当前摄像机
    var camera: Camera = Camera(map)
        private set

    // 当前地图区块管理器
    var chunks: MapChunkManager = MapChunkManager(map)
        private set

    // 开始新游戏：重新生成随机地图
    fun newGame() {
        map = MapGenerator().generate()

        // 新地图需要重新创建摄像机
        camera = Camera(map)

        // 新地图需要重新创建区块管理器
        chunks = MapChunkManager(map)
    }

    fun update(deltaTime: Float) {
        // 后续加入单位、建筑、资源和战斗逻辑。
    }
}

