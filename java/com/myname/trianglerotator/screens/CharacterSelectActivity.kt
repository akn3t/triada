package com.myname.trianglerotator.screens

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.myname.trianglerotator.Character
import com.myname.trianglerotator.CharacterDatabase
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.R

class CharacterSelectActivity : AppCompatActivity() {

    private var selectedCharacter: Character? = null
    private lateinit var cardWizard: LinearLayout
    private lateinit var cardWarrior: LinearLayout
    private lateinit var cardThief: LinearLayout
    private lateinit var btnStart: Button
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_character_select)

        loadGifBackground()

        cardWizard = findViewById(R.id.cardWizard)
        cardWarrior = findViewById(R.id.cardWarrior)
        cardThief = findViewById(R.id.cardThief)
        btnStart = findViewById(R.id.btnStart)
        btnBack = findViewById(R.id.btnBack)

        updateStatsDisplay()

        resetCardBackground(cardWizard)
        resetCardBackground(cardWarrior)
        resetCardBackground(cardThief)

        btnStart.isEnabled = false

        cardWizard.setOnClickListener { selectCharacter("wizard", cardWizard) }
        cardWarrior.setOnClickListener { selectCharacter("warrior", cardWarrior) }
        cardThief.setOnClickListener { selectCharacter("thief", cardThief) }

        btnBack.setOnClickListener { finish() }

        btnStart.setOnClickListener {
            val charId = selectedCharacter?.id ?: "wizard"
            val intent = Intent(this, DifficultySelectActivity::class.java)
            intent.putExtra("characterId", charId)
            startActivity(intent)
        }
    }

    private fun loadGifBackground() {
        val gifImageView = findViewById<ImageView>(R.id.gifBackground)
        Glide.with(this).asGif().load(R.drawable.zagruzhennoe).into(gifImageView)
    }

    private fun updateStatsDisplay() {
        CharacterDatabase.getCharacterById("wizard")?.let { updateStatsTextView(findViewById(R.id.wizardStats), it) }
        CharacterDatabase.getCharacterById("warrior")?.let { updateStatsTextView(findViewById(R.id.warriorStats), it) }
        CharacterDatabase.getCharacterById("thief")?.let { updateStatsTextView(findViewById(R.id.thiefStats), it) }
    }

    private fun updateStatsTextView(textView: TextView, character: Character) {
        textView.text = buildColoredStatsText(character)
    }

    private fun buildColoredStatsText(character: Character): CharSequence {
        val spannable = android.text.SpannableStringBuilder()
        val strText = formatStatValue(character.strength)
        spannable.append("⚔️ ").append(strText)
        spannable.setSpan(android.text.style.ForegroundColorSpan(0xFFFF4444.toInt()), spannable.length - strText.length, spannable.length, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannable.append("    ")
        val agiText = formatStatValue(character.agility)
        spannable.append("🏃 ").append(agiText)
        spannable.setSpan(android.text.style.ForegroundColorSpan(0xFF44FF44.toInt()), spannable.length - agiText.length, spannable.length, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannable.append("    ")
        val magText = formatStatValue(character.magic)
        spannable.append("✨ ").append(magText)
        spannable.setSpan(android.text.style.ForegroundColorSpan(0xFF4444FF.toInt()), spannable.length - magText.length, spannable.length, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        return spannable
    }

    private fun formatStatValue(value: Int): String = when {
        value > 0 -> "+$value"
        value < 0 -> "$value"
        else -> "0"
    }

    private fun selectCharacter(characterId: String, card: LinearLayout) {
        resetCardBackground(cardWizard)
        resetCardBackground(cardWarrior)
        resetCardBackground(cardThief)

        when (characterId) {
            "wizard" -> setCardHighlight(card, 0xFF4488FF.toInt())
            "warrior" -> setCardHighlight(card, 0xFFFF4444.toInt())
            "thief" -> setCardHighlight(card, 0xFF44FF44.toInt())
        }

        selectedCharacter = CharacterDatabase.getCharacterById(characterId)
        btnStart.isEnabled = true
    }

    private fun setCardHighlight(card: LinearLayout, highlightColor: Int) {
        val drawable = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(0x22000000 or (highlightColor and 0x00FFFFFF))
            setStroke(6, highlightColor)
            cornerRadius = 24f
        }
        card.background = drawable
    }

    private fun resetCardBackground(card: LinearLayout) {
        val drawable = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(0x22FFFFFF.toInt())
            setStroke(2, 0x44FFFFFF.toInt())
            cornerRadius = 24f
        }
        card.background = drawable
    }
}