package com.myname.trianglerotator.screens

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.CardEffect
import com.myname.trianglerotator.CardHand
import com.myname.trianglerotator.CardInstance
import com.myname.trianglerotator.CardInventory
import com.myname.trianglerotator.CardType
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.R

class ShopSellActivity : AppCompatActivity() {

    private lateinit var tvSellGold: TextView
    private lateinit var gridSellCards: GridLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop_sell)
        FullscreenHelper.enable(this)

        tvSellGold = findViewById(R.id.tvSellGold)
        gridSellCards = findViewById(R.id.gridSellCards)
        val btnBack = findViewById<Button>(R.id.btnSellBack)

        btnBack.setOnClickListener { finish() }

        refreshInventory()
    }

    override fun onResume() {
        super.onResume()
        refreshInventory()
    }

    private fun refreshInventory() {
        gridSellCards.removeAllViews()

        // === КЛЮЧЕВОЕ ИЗМЕНЕНИЕ: объединяем карты из инвентаря И из руки ===
        val inventoryCards = CardInventory.getAllCards()
        val handCards = CardHand.getAllCards()
        val allCards = (inventoryCards + handCards).distinctBy { it.instanceId }

        if (allCards.isEmpty()) {
            gridSellCards.addView(TextView(this).apply {
                text = "У вас нет карт для продажи"
                setTextColor(0x66FFFFFF.toInt())
                textSize = 16f
                gravity = Gravity.CENTER
                layoutParams = GridLayout.LayoutParams().apply {
                    width = GridLayout.LayoutParams.MATCH_PARENT
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(0, 3)
                }
            })
        } else {
            allCards.forEach { instance ->
                instance.getCard()?.let { card ->
                    gridSellCards.addView(createSellCardView(instance, card.value * 5 / 2))
                }
            }
        }

        updateGoldDisplay()
    }

    private fun createSellCardView(instance: CardInstance, sellPrice: Int): View {
        val card = instance.getCard() ?: return View(this)

        val (bgColors, typeSymbol) = when (card.type) {
            CardType.POWER -> Pair(intArrayOf(0xFFD32F2F.toInt(), 0xFFB71C1C.toInt()), "⚔️")
            CardType.AGILITY -> Pair(intArrayOf(0xFF388E3C.toInt(), 0xFF1B5E20.toInt()), "🏃")
            CardType.MAGIC -> Pair(intArrayOf(0xFF1976D2.toInt(), 0xFF0D47A1.toInt()), "✨")
        }

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = (140 * resources.displayMetrics.density).toInt()
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(4, 4, 4, 4)
            }
            val gradientDrawable = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColors(bgColors)
                setStroke(3, 0xFFFFD700.toInt())
                cornerRadius = 10f
                alpha = 200
            }
            background = gradientDrawable
            setPadding(6, 6, 6, 6)

            addView(TextView(context).apply {
                text = "$typeSymbol ${card.value}"
                textSize = 16f
                setTextColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })

            addView(TextView(context).apply {
                text = "${getEffectIcon(card.effect)} ${card.effect.displayName}"
                textSize = 10f
                setTextColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })

            addView(TextView(context).apply {
                text = card.descriptionText
                textSize = 8f
                setTextColor(0xCCFFFFFF.toInt())
                gravity = Gravity.CENTER
                maxLines = 2
            })

            // Кнопка "Продать"
            addView(Button(context).apply {
                text = "💰 +$sellPrice"
                textSize = 12f
                setTextColor(0xFFFFFFFF.toInt())
                setBackgroundColor(0xFFC62828.toInt())
                setOnClickListener { sellCard(instance, sellPrice) }
            })
        }
    }

    private fun sellCard(instance: CardInstance, sellPrice: Int) {
        val player = MapProgress.playerEntity ?: return
        val card = instance.getCard()

        player.gold += sellPrice

        // === КЛЮЧЕВОЕ ИЗМЕНЕНИЕ: удаляем карту оттуда, где она находится ===
        if (CardInventory.getAllCards().any { it.instanceId == instance.instanceId }) {
            CardInventory.removeCard(instance.instanceId)
        } else {
            // Карта в руке — удаляем из руки
            CardHand.removeCard(instance.instanceId)
        }

        Toast.makeText(this, "💰 Продано: ${card?.titleText} за $sellPrice", Toast.LENGTH_SHORT).show()
        refreshInventory()
    }

    private fun updateGoldDisplay() {
        val gold = MapProgress.playerEntity?.gold ?: 0
        tvSellGold.text = "💰 $gold золота"
    }

    private fun getEffectIcon(e: CardEffect) = when (e) {
        CardEffect.DMAGE -> "💥"; CardEffect.GUARD -> "🛡️"; CardEffect.SHIEL -> "🔰"
        CardEffect.BLEED -> "🩸"; CardEffect.HEALI -> "❤️"; CardEffect.ATKBF -> "⚔️+"
        CardEffect.HEABF -> "❤️+"; CardEffect.SHIBF -> "🛡️+"; CardEffect.STRBF -> "💪+"
        CardEffect.AGIBF -> "🏃+"; CardEffect.MAGBF -> "✨+"; CardEffect.STRDB -> "💪-"
        CardEffect.AGIDB -> "🏃-"; CardEffect.MAGDB -> "✨-"; CardEffect.REGEN -> "💚"
        CardEffect.THORN -> "🌵"; CardEffect.GOLDS -> "💰"; CardEffect.NOHL -> "⛔"
        CardEffect.HEALA -> "❤️👥"; CardEffect.DMAGA -> "💥👥"; CardEffect.SWAPH -> "🔄"
        CardEffect.SACRF -> "☠️"; CardEffect.GOLDX -> "💰↔❤️"; CardEffect.PIERCE -> "🗡️"
        else -> "❓"  // ← Добавь эту строку в самый конец
    }
}