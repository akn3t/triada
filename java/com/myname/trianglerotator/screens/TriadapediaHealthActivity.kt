package com.myname.trianglerotator.screens

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.R

class TriadapediaHealthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_triadapedia_health)
        FullscreenHelper.enable(this)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}