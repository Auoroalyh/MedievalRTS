package com.example.medievalrts

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager

class MainActivity : Activity() {

    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        gameView = GameView(this)

        setContentView(gameView)
    }

    override fun onResume() {
        super.onResume()

        if (::gameView.isInitialized) {
            gameView.resumeGame()
        }
    }

    override fun onPause() {
        if (::gameView.isInitialized) {
            gameView.pauseGame()
        }

        super.onPause()
    }
}
