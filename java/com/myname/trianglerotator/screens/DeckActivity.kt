package com.myname.trianglerotator.screens

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.R

/**
 * Экран колоды игрока.
 * Пока заглушка — здесь будут отображаться все карты игрока.
 */
class DeckActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deck)

        // Кнопка "Назад"
        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}