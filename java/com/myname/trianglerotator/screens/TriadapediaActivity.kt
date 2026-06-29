package com.myname.trianglerotator.screens

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.R

class TriadapediaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_triadapedia)
        FullscreenHelper.enable(this)

        findViewById<Button>(R.id.btnRules).setOnClickListener {
            startActivity(Intent(this, TriadapediaRulesActivity::class.java))
        }
        findViewById<Button>(R.id.btnHealthShields).setOnClickListener {
            startActivity(Intent(this, TriadapediaHealthActivity::class.java))
        }
        findViewById<Button>(R.id.btnStats).setOnClickListener {
            startActivity(Intent(this, TriadapediaStatsActivity::class.java))
        }
        findViewById<Button>(R.id.btnMap).setOnClickListener {
            startActivity(Intent(this, TriadapediaMapActivity::class.java))
        }
        findViewById<Button>(R.id.btnCards).setOnClickListener {
            startActivity(Intent(this, TriadapediaCardsActivity::class.java))
        }
        findViewById<Button>(R.id.btnEffects).setOnClickListener {
            startActivity(Intent(this, TriadapediaEffectsActivity::class.java))
        }
        findViewById<Button>(R.id.btnDifficulty).setOnClickListener {
            startActivity(Intent(this, TriadapediaDifficultyActivity::class.java))
        }
        findViewById<Button>(R.id.btnEnemies).setOnClickListener {
            startActivity(Intent(this, TriadapediaEnemiesActivity::class.java))
        }
        findViewById<Button>(R.id.btnCheats).setOnClickListener {
            openSection("Читы")
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun openSection(title: String) {
        val intent = Intent(this, TriadapediaSectionActivity::class.java)
        intent.putExtra("section_title", title)
        startActivity(intent)
    }
}