package com.myname.trianglerotator.screens

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.OutlineTextView
import com.myname.trianglerotator.R

class TriadapediaSectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_triadapedia_section)
        FullscreenHelper.enable(this)

        val sectionTitle = intent.getStringExtra("section_title") ?: "Раздел"

        val tvTitle = findViewById<OutlineTextView>(R.id.tvSectionTitle)
        val tvContent = findViewById<TextView>(R.id.tvSectionContent)

        tvTitle.text = sectionTitle
        tvContent.text = "📝 Раздел \"$sectionTitle\" в разработке...\n\nСкоро здесь появится подробная информация!"

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}