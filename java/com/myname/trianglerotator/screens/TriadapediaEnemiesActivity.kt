package com.myname.trianglerotator.screens

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.R

class TriadapediaEnemiesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_triadapedia_enemies)
        FullscreenHelper.enable(this)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}