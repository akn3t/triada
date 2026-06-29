package com.myname.trianglerotator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.myname.trianglerotator.screens.CardListActivity
import com.myname.trianglerotator.screens.CharacterSelectActivity
import com.myname.trianglerotator.screens.SettingsActivity
import com.myname.trianglerotator.screens.TriadapediaActivity
import android.widget.LinearLayout


class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        FullscreenHelper.enable(this)
        loadGifBackground()

        findViewById<Button>(R.id.btnPlay).setOnClickListener {
            startActivity(Intent(this, CharacterSelectActivity::class.java))
        }

        findViewById<Button>(R.id.btnCardList).setOnClickListener {
            startActivity(Intent(this, TriadapediaActivity::class.java))
        }

        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<Button>(R.id.btnExit).setOnClickListener {
            finishAffinity()
        }
        // === КНОПКА TRIADAПЕДИЯ ===
        val btnTriadapedia = Button(this).apply {
            text = "📖 Triadaпедия"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF1976D2.toInt())
            setPadding(32, 24, 32, 24)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 16) }
            layoutParams = params
            setOnClickListener {
                startActivity(Intent(this@MainActivity, TriadapediaActivity::class.java))
            }
        }

    }



    private fun loadGifBackground() {
        val gifImageView = findViewById<ImageView>(R.id.gifBackground)
        Glide.with(this).asGif().load(R.drawable.gif_main_menu).into(gifImageView)
    }
}