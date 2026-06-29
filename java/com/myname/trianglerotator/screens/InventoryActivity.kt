package com.myname.trianglerotator.screens

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import com.myname.trianglerotator.CardDescriptionGenerator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.CardEffect
import com.myname.trianglerotator.CardInstance
import com.myname.trianglerotator.CardInventory
import com.myname.trianglerotator.CardType
import com.myname.trianglerotator.Character
import com.myname.trianglerotator.CharacterDatabase
import com.myname.trianglerotator.R
import com.myname.trianglerotator.EffectCategory
import com.myname.trianglerotator.FullscreenHelper


class InventoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory)
        FullscreenHelper.enable(this)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Убедись, что ключ совпадает с тем, что передается из BattleActivity
        val characterId = intent.getStringExtra("characterId") ?: "wizard"
        val character = CharacterDatabase.getCharacterById(characterId)
            ?: CharacterDatabase.allCharacters.first()

        val gridLayout = findViewById<GridLayout>(R.id.gridInventory)
        val cards = CardInventory.getAllCards()

        // Очищаем сетку перед добавлением (чтобы не дублировать при возврате)
        gridLayout.removeAllViews()

        cards.forEach { instance ->
            val card = instance.getCard()
            if (card != null) {
                val cardView = createInventoryCardView(instance, character)
                gridLayout.addView(cardView)
            }
        }
    }

    private fun createInventoryCardView(instance: CardInstance, character: Character): LinearLayout {
        val card = instance.getCard()!!
        val ctx = this@InventoryActivity

        val (bgColors, typeSymbol) = when (card.type) {
            CardType.POWER -> Pair(intArrayOf(0xFFD32F2F.toInt(), 0xFFB71C1C.toInt()), "⚔️")
            CardType.AGILITY -> Pair(intArrayOf(0xFF388E3C.toInt(), 0xFF1B5E20.toInt()), "🏃")
            CardType.MAGIC -> Pair(intArrayOf(0xFF1976D2.toInt(), 0xFF0D47A1.toInt()), "✨")
        }

        val characterBonus = when (card.type) {
            CardType.POWER -> character.strength
            CardType.AGILITY -> character.agility
            CardType.MAGIC -> character.magic
        }
        val finalValue = card.value + characterBonus

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = (80 * resources.displayMetrics.density).toInt()
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(6, 6, 6, 6)
            }

            // === СОЗДАЕМ ГРАДИЕНТ ОТДЕЛЬНО ===
            val gradientDrawable = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColors(bgColors)
                setStroke(3, 0xFFFFD700.toInt())
                cornerRadius = 10f
                alpha = 180
            }

            // === ТЕКСТУРА + ГРАДИЕНТ ===
            val textureResId = when (card.type) {
                CardType.POWER -> R.drawable.texture_straight
                CardType.AGILITY -> R.drawable.texture_agility
                CardType.MAGIC -> R.drawable.texture_magic
            }

            val textureDrawable = androidx.core.content.ContextCompat.getDrawable(ctx, textureResId)

            background = if (textureDrawable != null) {
                android.graphics.drawable.LayerDrawable(arrayOf(textureDrawable, gradientDrawable))
            } else {
                gradientDrawable
            }

            setPadding(8, 8, 8, 8)
        }

        val numberBlock = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 4, 0, 4)
            }
        }

        val emojiView = TextView(ctx).apply {
            text = typeSymbol
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(0, 0, 4, 0)
        }

        val numberView = TextView(ctx).apply {
            text = finalValue.toString()
            textSize = 24f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setShadowLayer(6f, 0f, 0f, 0x88000000.toInt())
        }

        val directionView = TextView(ctx).apply {
            text = card.effect.direction.symbol
            textSize = 24f
            setTextColor(0xFFFFD700.toInt())
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(6, 0, 0, 0)
        }

        numberBlock.addView(emojiView)
        numberBlock.addView(numberView)
        numberBlock.addView(directionView)
        container.addView(numberBlock)

        if (characterBonus != 0) {
            val bonusStr = if (characterBonus > 0) "+$characterBonus" else "$characterBonus"
            val formulaView = TextView(ctx).apply {
                text = "${card.value}$bonusStr=$finalValue"
                textSize = 9f
                setTextColor(0xCCFFFFFF.toInt())
                gravity = Gravity.CENTER
            }
            container.addView(formulaView)
        }

        // === БЕЙДЖ КАТЕГОРИИ ===
        if (card.effect.category != EffectCategory.NEUTRAL) {
            val (badgeText, badgeColor) = when (card.effect.category) {
                EffectCategory.BUFF -> "БАФФ" to 0xFF388E3C.toInt()
                EffectCategory.DEBUFF -> "ДЕБАФФ" to 0xFFD32F2F.toInt()
                else -> "" to 0
            }
            val categoryBadge = TextView(ctx).apply {
                text = badgeText
                textSize = 8f
                setTextColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(badgeColor)
                    cornerRadius = 6f
                }
                setPadding(6, 2, 6, 2)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER
                    setMargins(0, 0, 0, 2)
                }
            }
            container.addView(categoryBadge)
        }

        val effectIcon = getEffectIcon(card.effect)

        val effectView = TextView(ctx).apply {
            text = "$effectIcon ${card.effect.displayName}"
            textSize = 11f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        container.addView(effectView)

        val descView = TextView(ctx).apply {
            text = card.descriptionText
            textSize = 9f
            setTextColor(0xCCFFFFFF.toInt())
            gravity = Gravity.CENTER
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        container.addView(descView)

        val idView = TextView(ctx).apply {
            text = card.id
            textSize = 7f
            setTextColor(0x88FFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        container.addView(idView)


        // Обработчик долгого нажатия для показа описания
        container.setOnLongClickListener { view ->
            val description = CardDescriptionGenerator.generateDescription(card, character, null)

            android.app.AlertDialog.Builder(ctx)
                .setTitle(card.titleText)
                .setMessage(description)
                .setPositiveButton("OK", null)
                .show()

            true
        }

        return container
    }

    private fun getEffectIcon(effect: CardEffect): String {
        return when (effect) {
            CardEffect.DMAGE -> "💥"
            CardEffect.GUARD -> "🛡️"
            CardEffect.SHIEL -> "🔰"
            CardEffect.BLEED -> "🩸"
            CardEffect.HEALI -> "❤️"
            CardEffect.ATKBF -> "⚔️+"
            CardEffect.HEABF -> "❤️+"
            CardEffect.SHIBF -> "🛡️+"
            CardEffect.STRBF -> "💪+"
            CardEffect.AGIBF -> "🏃+"
            CardEffect.MAGBF -> "✨+"
            CardEffect.STRDB -> "💪-"
            CardEffect.AGIDB -> "🏃-"
            CardEffect.MAGDB -> "✨-"
            CardEffect.REGEN -> "💚"
            CardEffect.THORN -> "🌵"
            CardEffect.GOLDS -> "💰"
            CardEffect.NOHL -> "⛔"
            CardEffect.HEALA -> "❤️👥"
            CardEffect.DMAGA -> "💥👥"
            CardEffect.SWAPH -> "🔄"
            CardEffect.SACRF -> "☠️"
            CardEffect.GOLDX -> "💰↔❤️"
            CardEffect.PIERCE -> "🗡️"
            else -> "❓"  // ← Добавь эту строку в самый конец
        }

    }
}