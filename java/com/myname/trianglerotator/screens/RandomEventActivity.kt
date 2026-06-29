package com.myname.trianglerotator.screens

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.PlayerStatsDisplay
import com.myname.trianglerotator.R

class RandomEventActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Убедись, что здесь указано правильное имя XML файла!
        // Если твой файл называется activity_event.xml, измени на R.layout.activity_event
        setContentView(R.layout.activity_random_event)
        FullscreenHelper.enable(this)

        val tvEventTitle = findViewById<TextView>(R.id.tvEventTitle)
        val tvEventDescription = findViewById<TextView>(R.id.tvEventDescription)
        val btn1 = findViewById<Button>(R.id.btnEventChoice1)
        val btn2 = findViewById<Button>(R.id.btnEventChoice2)
        val btn3 = findViewById<Button>(R.id.btnEventChoice3)

        // Генерируем случайное событие
        val event = generateRandomEvent()

        tvEventTitle.text = event.title
        tvEventDescription.text = event.description

        // === Отображаем характеристики игрока ===
        val statsContainer = findViewById<LinearLayout>(R.id.eventStatsContainer)
        statsContainer.removeAllViews()
        statsContainer.addView(PlayerStatsDisplay.createStatsBlock(this))

        // Настраиваем кнопки выбора
        btn1.text = event.choices.getOrNull(0) ?: "Уйти"
        btn2.text = event.choices.getOrNull(1) ?: "Уйти"
        btn3.text = event.choices.getOrNull(2) ?: "Уйти"

        btn1.setOnClickListener { handleChoice(event, 0) }
        btn2.setOnClickListener { handleChoice(event, 1) }
        btn3.setOnClickListener { handleChoice(event, 2) }
    }

    private fun generateRandomEvent(): RandomEvent {
        val events = listOf(
            RandomEvent(
                "🎰 Казино",
                "Вы нашли загадочное казино. Хотите испытать удачу?",
                listOf("Испытать удачу (-50💰)", "Блефовать (Ловкость)", "Уйти")
            ),
            RandomEvent(
                "🏥 Больница",
                "Местный лекарь предлагает свои услуги.",
                listOf("Лечение 30 HP (-40💰)", "Полное лечение (-100💰)", "Уйти")
            ),
            RandomEvent(
                "💎 Сундук",
                "Вы нашли загадочный сундук. Открыть?",
                listOf("Открыть (риск)", "Осторожно (Ловкость)", "Оставить")
            ),
            RandomEvent(
                "🎭 Странник",
                "Таинственный странник предлагает обмен.",
                listOf("Обменять 50💰 на карту", "Обменять карту на 50💰", "Отказаться")
            )
        )
        return events.random()
    }

    private fun handleChoice(event: RandomEvent, choiceIndex: Int) {
        val choiceText = event.choices.getOrNull(choiceIndex) ?: return

        // Здесь будет логика применения эффекта события
        // Пока просто показываем Toast и закрываем экран
        Toast.makeText(this, "Выбрано: $choiceText", Toast.LENGTH_SHORT).show()

        // Возвращаемся на карту
        finish()
    }

    data class RandomEvent(
        val title: String,
        val description: String,
        val choices: List<String>
    )
}