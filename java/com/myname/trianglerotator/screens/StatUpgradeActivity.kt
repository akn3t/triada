package com.myname.trianglerotator.screens

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.R

class StatUpgradeActivity : AppCompatActivity() {

    private lateinit var tvUpgradeGold: TextView
    private lateinit var tvStrValue: TextView
    private lateinit var tvAgiValue: TextView
    private lateinit var tvMagValue: TextView
    private lateinit var btnStrUp: Button
    private lateinit var btnAgiUp: Button
    private lateinit var btnMagUp: Button

    private val BASE_COST = 50

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stat_upgrade)
        FullscreenHelper.enable(this)

        tvUpgradeGold = findViewById(R.id.tvUpgradeGold)
        tvStrValue = findViewById(R.id.tvStrValue)
        tvAgiValue = findViewById(R.id.tvAgiValue)
        tvMagValue = findViewById(R.id.tvMagValue)
        btnStrUp = findViewById(R.id.btnStrUp)
        btnAgiUp = findViewById(R.id.btnAgiUp)
        btnMagUp = findViewById(R.id.btnMagUp)

        btnStrUp.setOnClickListener { upgradeStat("strength") }
        btnAgiUp.setOnClickListener { upgradeStat("agility") }
        btnMagUp.setOnClickListener { upgradeStat("magic") }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        refreshUI()
    }

    override fun onResume() {
        super.onResume()
        refreshUI()
    }

    /**
     * Рассчитывает стоимость следующей прокачки.
     * Цена одинакова для ВСЕХ характеристик и зависит от общего счётчика.
     * Формула: (totalUpgrades + 1) × 50
     */
    private fun getCurrentUpgradeCost(): Int {
        return (MapProgress.totalUpgrades + 1) * BASE_COST
    }

    private fun upgradeStat(stat: String) {
        val player = MapProgress.playerEntity ?: return
        val cost = getCurrentUpgradeCost()

        if (player.gold < cost) {
            Toast.makeText(this, "❌ Недостаточно золота! Нужно: $cost 💰", Toast.LENGTH_SHORT).show()
            return
        }

        // Списываем золото
        player.gold -= cost

        // Увеличиваем общий счётчик (цена растёт для ВСЕХ характеристик)
        MapProgress.totalUpgrades++

        // Увеличиваем выбранную характеристику
        when (stat) {
            "strength" -> {
                player.strength += 1
                Toast.makeText(this, "⚔️ Сила +1! Теперь: ${player.strength}", Toast.LENGTH_SHORT).show()
            }
            "agility" -> {
                player.agility += 1
                Toast.makeText(this, "🏃 Ловкость +1! Теперь: ${player.agility}", Toast.LENGTH_SHORT).show()
            }
            "magic" -> {
                player.magic += 1
                Toast.makeText(this, "✨ Магия +1! Теперь: ${player.magic}", Toast.LENGTH_SHORT).show()
            }
        }

        refreshUI()
    }

    private fun refreshUI() {
        val player = MapProgress.playerEntity ?: return

        // Обновляем золото
        tvUpgradeGold.text = "💰 ${player.gold} золота"

        // Обновляем значения характеристик
        tvStrValue.text = "${player.strength}"
        tvAgiValue.text = "${player.agility}"
        tvMagValue.text = "${player.magic}"

        // === ОДИНАКОВАЯ ЦЕНА ДЛЯ ВСЕХ 3 КНОПОК ===
        val cost = getCurrentUpgradeCost()

        btnStrUp.text = "+1 ($cost💰)"
        btnAgiUp.text = "+1 ($cost💰)"
        btnMagUp.text = "+1 ($cost💰)"

        // Все кнопки активны/неактивны одновременно
        val canAfford = player.gold >= cost
        btnStrUp.isEnabled = canAfford
        btnAgiUp.isEnabled = canAfford
        btnMagUp.isEnabled = canAfford
    }
}