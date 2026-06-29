package com.myname.trianglerotator.screens

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.Difficulty
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.R

class DifficultySelectActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_difficulty_select)
        FullscreenHelper.enable(this)

        val characterId = intent.getStringExtra("characterId") ?: "wizard"

        findViewById<Button>(R.id.btnEasy).setOnClickListener {
            MapProgress.startNewRun(characterId, Difficulty.EASY)
            startActivity(Intent(this, MapActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnNormal).setOnClickListener {
            MapProgress.startNewRun(characterId, Difficulty.NORMAL)
            startActivity(Intent(this, MapActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnHard).setOnClickListener {
            MapProgress.startNewRun(characterId, Difficulty.HARD)
            startActivity(Intent(this, MapActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}