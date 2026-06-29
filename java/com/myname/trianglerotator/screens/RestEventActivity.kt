package com.myname.trianglerotator.screens

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.R
import kotlin.random.Random

class RestEventActivity : AppCompatActivity() {

    // Массив возможных иллюстраций
    private val restImages = intArrayOf(
        R.drawable.heal1,
        R.drawable.heal2,
        R.drawable.heal3,
        R.drawable.heal4,
        R.drawable.heal5,
        R.drawable.heal6,
        R.drawable.heal7



    )

    // Массив возможных текстов
    private val restTexts = listOf(
        "Вы находите укромный уголок и залечиваете раны. Тишина и покой возвращают вам силы.",
        "Целебный источник бьёт из-под камней. Его вода восстанавливает ваше здоровье.",
        "Странствующий лекарь предлагает вам свою помощь. Его зелья творят чудеса.",
        "Вы разжигаете костёр и отдыхаете после тяжёлого пути. Тёплое пламя исцеляет тело и душу.",
        "Древний алтарь излучает целительную энергию. Вы чувствуете, как силы возвращаются.",
        "Мудрый отшельник делится с вами секретами восстановления. Его мудрость бесценна.",
        "Вы находите заброшенную хижину с целебными травами. Приготовленный отвар возвращает бодрость."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rest_event)
        FullscreenHelper.enable(this)

        val ivIllustration = findViewById<ImageView>(R.id.ivRestIllustration)
        val tvDescription = findViewById<TextView>(R.id.tvRestDescription)
        val btnHeal = findViewById<Button>(R.id.btnHeal)
        val btnSkip = findViewById<Button>(R.id.btnSkip)

        // Случайная иллюстрация
        ivIllustration.setImageResource(restImages.random())

        // Случайный текст
        tvDescription.text = restTexts.random()

        // Кнопка лечения
        btnHeal.setOnClickListener {
            val healed = MapProgress.healPercentage(20)
            Toast.makeText(
                this,
                "❤️‍🩹 Восстановлено $healed HP",
                Toast.LENGTH_SHORT
            ).show()
            finish() // Возврат на карту
        }

        // Кнопка пропуска
        btnSkip.setOnClickListener {
            finish() // Возврат на карту без лечения
        }
    }
}