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
import androidx.core.content.ContextCompat
import com.myname.trianglerotator.Card
import com.myname.trianglerotator.CardEffect
import com.myname.trianglerotator.CardInstance
import com.myname.trianglerotator.CardInventory
import com.myname.trianglerotator.CardType
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.R

class RewardSelectActivity : AppCompatActivity() {

    private lateinit var tvRewardGold: TextView
    private lateinit var tvRewardHeal: TextView
    private lateinit var tvRewardInstruction: TextView
    private lateinit var gridRewardCards: GridLayout
    private lateinit var btnSkipReward: Button

    private var rewardCards: List<Card> = emptyList()
    private var canChoose: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reward_select)
        FullscreenHelper.enable(this)

        tvRewardGold = findViewById(R.id.tvRewardGold)
        tvRewardHeal = findViewById(R.id.tvRewardHeal)
        tvRewardInstruction = findViewById(R.id.tvRewardInstruction)
        gridRewardCards = findViewById(R.id.gridRewardCards)
        btnSkipReward = findViewById(R.id.btnSkipReward)

        // Получаем данные из Intent
        val gold = intent.getIntExtra("reward_gold", 0)
        val healToFull = intent.getBooleanExtra("reward_heal", false)
        canChoose = intent.getBooleanExtra("reward_can_choose", false)
        val cardIds = intent.getStringArrayListExtra("reward_card_ids") ?: arrayListOf()

        // Загружаем карты из базы
        rewardCards = cardIds.mapNotNull { id ->
            com.myname.trianglerotator.CardDatabase.allCards.find { it.id == id }
        }

        // Начисляем золото
        MapProgress.playerEntity?.let { it.gold += gold }
        tvRewardGold.text = "💰 +$gold золота"

        // Восстановление HP
        if (healToFull) {
            MapProgress.playerEntity?.let { it.currentHp = it.maxHp }
            tvRewardHeal.visibility = View.VISIBLE
        }

        // Отображаем карты
        if (rewardCards.isEmpty()) {
            tvRewardInstruction.text = "Награда получена!"
            gridRewardCards.visibility = View.GONE

            // Показываем кнопку "OK" для закрытия
            btnSkipReward.visibility = View.VISIBLE
            btnSkipReward.text = "OK"
            btnSkipReward.setOnClickListener { finish() }

        } else if (canChoose) {
            tvRewardInstruction.text = "Выбери 1 карту:"
            btnSkipReward.visibility = View.VISIBLE
            btnSkipReward.text = "Пропустить"
            btnSkipReward.setOnClickListener { finish() }

            rewardCards.forEach { card ->
                gridRewardCards.addView(createRewardCardView(card, enabled = true))
            }
        } else {
            tvRewardInstruction.text = "Получена карта:"

            // Автоматически добавляем единственную карту
            if (rewardCards.size == 1) {
                addCardToInventory(rewardCards[0])
                gridRewardCards.addView(createRewardCardView(rewardCards[0], enabled = false))

                // Показываем кнопку "OK" для закрытия
                btnSkipReward.visibility = View.VISIBLE
                btnSkipReward.text = "OK"
                btnSkipReward.setOnClickListener { finish() }
            }
        }
    }

    private fun createRewardCardView(card: Card, enabled: Boolean): View {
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
                height = (180 * resources.displayMetrics.density).toInt()
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(8, 8, 8, 8)
            }
            val gradientDrawable = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColors(bgColors)
                setStroke(3, 0xFFFFD700.toInt())
                cornerRadius = 12f
                alpha = if (enabled) 220 else 150
            }
            val textureResId = when (card.type) {
                CardType.POWER -> R.drawable.texture_straight
                CardType.AGILITY -> R.drawable.texture_agility
                CardType.MAGIC -> R.drawable.texture_magic
            }
            val textureDrawable = ContextCompat.getDrawable(this@RewardSelectActivity, textureResId)
            background = if (textureDrawable != null) {
                android.graphics.drawable.LayerDrawable(arrayOf(textureDrawable, gradientDrawable))
            } else gradientDrawable
            setPadding(12, 12, 12, 12)

            addView(TextView(context).apply {
                text = "$typeSymbol ${card.value}"
                textSize = 24f
                setTextColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setShadowLayer(6f, 0f, 0f, 0x88000000.toInt())
            })

            addView(TextView(context).apply {
                text = "${getEffectIcon(card.effect)} ${card.effect.displayName}"
                textSize = 14f
                setTextColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })

            addView(TextView(context).apply {
                text = card.descriptionText
                textSize = 11f
                setTextColor(0xCCFFFFFF.toInt())
                gravity = Gravity.CENTER
                maxLines = 3
                ellipsize = android.text.TextUtils.TruncateAt.END
            })

            if (enabled) {
                setOnClickListener {
                    addCardToInventory(card)
                    Toast.makeText(context, "✅ Получено: ${card.titleText}", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    private fun addCardToInventory(card: Card) {
        val instance = CardInstance(System.nanoTime(), card.id)
        CardInventory.addCard(instance)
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