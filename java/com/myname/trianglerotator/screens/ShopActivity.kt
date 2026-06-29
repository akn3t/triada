package com.myname.trianglerotator.screens

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.PlayerStatsDisplay
import com.myname.trianglerotator.R
import kotlin.random.Random

class ShopActivity : AppCompatActivity() {
    private val shopImages = intArrayOf(
        R.drawable.trade1,
        R.drawable.trade2,
        R.drawable.trade3,
        R.drawable.trade4,
        R.drawable.trade5,
        R.drawable.trade6,
        R.drawable.trade7,
        R.drawable.trade8,
        R.drawable.trade9
    )

    private val greetings = listOf(
        "Добро пожаловать, путник! У меня есть всё, что нужно герою.",
        "А, новый покупатель! Загляни в мой ассортимент.",
        "Лучшие карты во всех землях! Только сегодня!",
        "Проходи, не пожалеешь. У меня особый товар.",
        "Золото звенит в кармане? Отлично, я знаю, на что его потратить."
    )

    private val angryMessages = listOf(
        "💢 Хватит торговаться! Убирайся!",
        "💢 Ты меня достал! Никаких сделок!",
        "💢 Моя цена окончательна! Проваливай!",
        "💢 Ты оскорбляешь меня своими торгами!"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop)
        FullscreenHelper.enable(this)

        val ivIllustration = findViewById<ImageView>(R.id.ivShopIllustration)
        val tvGreeting = findViewById<TextView>(R.id.tvShopGreeting)
        val tvGold = findViewById<TextView>(R.id.tvShopGold)
        val btnBuy = findViewById<Button>(R.id.btnBuy)
        val btnSell = findViewById<Button>(R.id.btnSell)
        val btnLeave = findViewById<Button>(R.id.btnLeave)
        val progressBargain = findViewById<ProgressBar>(R.id.progressBargain)
        val tvBargainStatus = findViewById<TextView>(R.id.tvBargainStatus)
        val btnBargain = findViewById<Button>(R.id.btnBargain)

        val btnUpgrade = findViewById<Button>(R.id.btnUpgrade)
        btnUpgrade.setOnClickListener {
            if (MapProgress.shopAngry) {
                Toast.makeText(this, "💢 Торговец не хочет тебя видеть!", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(this, StatUpgradeActivity::class.java))
            }
        }

        // Случайная иллюстрация и приветствие
        ivIllustration.setImageResource(shopImages.random())
        tvGreeting.text = greetings.random()

        // Обновляем золото и шкалу торга
        updateGoldDisplay(tvGold)
        updateBargainUI(progressBargain, tvBargainStatus, btnBargain, btnBuy, btnSell)

        // === НОВОЕ: Отображаем характеристики игрока ===
        val statsContainer = findViewById<LinearLayout>(R.id.shopStatsContainer)
        if (statsContainer != null) {
            statsContainer.removeAllViews()
            statsContainer.addView(PlayerStatsDisplay.createStatsBlock(this))
        }

        // === КНОПКА ТОРГОВАТЬСЯ ===
        btnBargain.setOnClickListener {
            attemptBargain(progressBargain, tvBargainStatus, btnBargain, btnBuy, btnSell, tvGreeting)
        }

        btnBuy.setOnClickListener {
            val discount = calculateDiscount()
            val intent = Intent(this, ShopBuyActivity::class.java)
            intent.putExtra("discount_percent", discount)
            startActivity(intent)
        }

        btnSell.setOnClickListener {
            val discount = calculateDiscount()
            val intent = Intent(this, ShopSellActivity::class.java)
            intent.putExtra("discount_percent", discount)
            startActivity(intent)
        }

        btnLeave.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        val tvGold = findViewById<TextView>(R.id.tvShopGold)
        val progressBargain = findViewById<ProgressBar>(R.id.progressBargain)
        val tvBargainStatus = findViewById<TextView>(R.id.tvBargainStatus)
        val btnBargain = findViewById<Button>(R.id.btnBargain)
        val btnBuy = findViewById<Button>(R.id.btnBuy)
        val btnSell = findViewById<Button>(R.id.btnSell)

        updateGoldDisplay(tvGold)
        updateBargainUI(progressBargain, tvBargainStatus, btnBargain, btnBuy, btnSell)
    }

    private fun attemptBargain(
        progress: ProgressBar,
        tvStatus: TextView,
        btnBargain: Button,
        btnBuy: Button,
        btnSell: Button,
        tvGreeting: TextView
    ) {
        if (MapProgress.shopAngry) {
            Toast.makeText(this, "💢 Торговец уже разозлился!", Toast.LENGTH_SHORT).show()
            return
        }

        val increase = Random.nextInt(10, 31)
        val newLevel = MapProgress.shopBargainLevel + increase

        if (newLevel > 100) {
            MapProgress.shopAngry = true
            MapProgress.shopBargainLevel = 100
            Toast.makeText(this, angryMessages.random(), Toast.LENGTH_LONG).show()
            tvGreeting.text = angryMessages.random()
            tvGreeting.setTextColor(0xFFFF4444.toInt())
        } else {
            MapProgress.shopBargainLevel = newLevel
            Toast.makeText(this, "🗣️ +$increase к сговорчивости!", Toast.LENGTH_SHORT).show()
        }

        progress.progress = MapProgress.shopBargainLevel
        updateBargainUI(progress, tvStatus, btnBargain, btnBuy, btnSell)
    }

    private fun calculateDiscount(): Int {
        if (MapProgress.shopAngry) return 0
        return (MapProgress.shopBargainLevel / 2).coerceAtMost(50)
    }

    private fun updateBargainUI(
        progress: ProgressBar,
        tvStatus: TextView,
        btnBargain: Button,
        btnBuy: Button,
        btnSell: Button
    ) {
        progress.progress = MapProgress.shopBargainLevel
        val discount = calculateDiscount()

        if (MapProgress.shopAngry) {
            tvStatus.text = "💢 ТОРГОВЕЦ РАЗОЗЛИЛСЯ! Скидка 0%"
            tvStatus.setTextColor(0xFFFF4444.toInt())
            btnBargain.isEnabled = false
            btnBargain.setBackgroundColor(0xFF444444.toInt())
            btnBuy.isEnabled = false
            btnBuy.setBackgroundColor(0xFF444444.toInt())
            btnSell.isEnabled = false
            btnSell.setBackgroundColor(0xFF444444.toInt())
        } else {
            tvStatus.text = "Уровень: ${MapProgress.shopBargainLevel} | Скидка: $discount%"
            tvStatus.setTextColor(0xFFFFD700.toInt())
            btnBargain.isEnabled = true
            btnBargain.setBackgroundColor(0xFF6A1B9A.toInt())
            btnBuy.isEnabled = true
            btnBuy.setBackgroundColor(0xFF2E7D32.toInt())
            btnSell.isEnabled = true
            btnSell.setBackgroundColor(0xFFC62828.toInt())
        }
    }

    private fun updateGoldDisplay(tvGold: TextView) {
        val gold = MapProgress.playerEntity?.gold ?: 0
        tvGold.text = "💰 $gold золота"
    }
}