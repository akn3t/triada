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
import com.myname.trianglerotator.Card
import com.myname.trianglerotator.CardDatabase
import com.myname.trianglerotator.CardEffect
import com.myname.trianglerotator.CardInstance
import com.myname.trianglerotator.CardInventory
import com.myname.trianglerotator.CardType
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.R

class ShopBuyActivity : AppCompatActivity() {

    private lateinit var tvBuyGold: TextView
    private lateinit var gridBuyCards: GridLayout

    // === ИЗМЕНЕНО: mutableList для возможности удаления купленных карт ===
    private val availableCards = mutableListOf<Card>()
    private var discountPercent: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop_buy)
        FullscreenHelper.enable(this)

        discountPercent = intent.getIntExtra("discount_percent", 0)

        tvBuyGold = findViewById(R.id.tvBuyGold)
        gridBuyCards = findViewById(R.id.gridBuyCards)
        val btnBack = findViewById<Button>(R.id.btnBuyBack)

        btnBack.setOnClickListener { finish() }

        generateShopCards()
        updateGoldDisplay()
    }

    private fun generateShopCards() {
        val allCards = CardDatabase.getCardsForCurrentAct()
        availableCards.clear()
        availableCards.addAll(allCards.shuffled().take(9))
        refreshGrid()
    }

    /**
     * Перерисовывает сетку карт (используется после покупки).
     */
    private fun refreshGrid() {
        gridBuyCards.removeAllViews()
        if (availableCards.isEmpty()) {
            gridBuyCards.addView(TextView(this).apply {
                text = "Ассортимент закончился!"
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
            availableCards.forEach { card ->
                gridBuyCards.addView(createShopCardView(card))
            }
        }
    }

    private fun createShopCardView(card: Card): View {
        val baseCost = card.value * 5
        val cost = (baseCost * (100 - discountPercent) / 100).coerceAtLeast(1)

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

            // Отображаем скидку
            if (discountPercent > 0) {
                addView(TextView(context).apply {
                    text = "~~$baseCost~~"
                    textSize = 9f
                    setTextColor(0x88FFFFFF.toInt())
                    gravity = Gravity.CENTER
                    paintFlags = paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                })
            }

            // Кнопка "Купить"
            addView(Button(context).apply {
                text = "💰 $cost"
                textSize = 12f
                setTextColor(0xFFFFFFFF.toInt())
                setBackgroundColor(0xFF2E7D32.toInt())
                setOnClickListener { buyCard(card) }
            })
        }
    }

    private fun buyCard(card: Card) {
        val baseCost = card.value * 5
        val cost = (baseCost * (100 - discountPercent) / 100).coerceAtLeast(1)
        val player = MapProgress.playerEntity ?: return

        if (player.gold >= cost) {
            player.gold -= cost
            val instance = CardInstance(System.nanoTime(), card.id)
            CardInventory.addCard(instance)

            // === КЛЮЧЕВОЕ ИЗМЕНЕНИЕ: удаляем карту из ассортимента ===
            availableCards.remove(card)

            Toast.makeText(this, "✅ Куплено: ${card.titleText}", Toast.LENGTH_SHORT).show()

            // Перерисовываем сетку (карта исчезнет)
            refreshGrid()
            updateGoldDisplay()
        } else {
            Toast.makeText(this, "❌ Недостаточно золота!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateGoldDisplay() {
        val gold = MapProgress.playerEntity?.gold ?: 0
        tvBuyGold.text = "💰 $gold золота"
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