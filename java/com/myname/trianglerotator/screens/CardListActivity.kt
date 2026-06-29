package com.myname.trianglerotator.screens

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.CardDatabase
import com.myname.trianglerotator.R
import com.myname.trianglerotator.FullscreenHelper

class CardListActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card_list)
        FullscreenHelper.enable(this)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val container = findViewById<LinearLayout>(R.id.cardsContainer)

        // Выводим только первые 50 карт, чтобы не перегружать UI
        val cardsToShow = CardDatabase.allCards.take(50)

        val infoText = TextView(this).apply {
            text = "Всего карт в базе: ${CardDatabase.allCards.size}\nПоказаны первые 50:\n\n"
            textSize = 14f
            setTextColor(0xFFAAAAAA.toInt())
        }
        container.addView(infoText)

        cardsToShow.forEach { card ->
            val cardRow = TextView(this).apply {
                text = "${card.id} | ${card.type.displayName} | ${card.effect.displayName} | Значение: ${card.value}"
                textSize = 14f
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(8, 8, 8, 8)
                setBackgroundColor(0x22FFFFFF.toInt())
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 4)
                }
            }
            container.addView(cardRow)
        }
    }
}