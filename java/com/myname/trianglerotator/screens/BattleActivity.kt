package com.myname.trianglerotator.screens

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.util.Log
import android.view.DragEvent
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.myname.trianglerotator.BattleAnimations
import com.myname.trianglerotator.BattleBackgrounds
import com.myname.trianglerotator.BattleEngine
import com.myname.trianglerotator.BattleEntity
import com.myname.trianglerotator.Buff
import com.myname.trianglerotator.BuffType
import com.myname.trianglerotator.Card
import com.myname.trianglerotator.CardEffect
import com.myname.trianglerotator.CardHand
import com.myname.trianglerotator.CardInstance
import com.myname.trianglerotator.CardInventory
import com.myname.trianglerotator.CardType
import com.myname.trianglerotator.Character
import com.myname.trianglerotator.CharacterDatabase
import com.myname.trianglerotator.Debuff
import com.myname.trianglerotator.DebuffType
import com.myname.trianglerotator.Difficulty
import com.myname.trianglerotator.EnemyIntent
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MainActivity
import com.myname.trianglerotator.MapNodeType
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.R
import com.myname.trianglerotator.RewardGenerator
import com.myname.trianglerotator.SettingsManager
import com.myname.trianglerotator.SlotLogicRules
import com.myname.trianglerotator.SlotVisualRules
import com.myname.trianglerotator.EnemyImages
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.graphics.ImageDecoder
import android.os.Build
import androidx.annotation.RequiresApi
import coil.load







class BattleActivity : AppCompatActivity() {
    private val CARD_HEIGHT_DP = 100
    private val thumbnailCache = mutableMapOf<Long, Bitmap>()
    private var currentBgResId: Int = 0
    private lateinit var character: Character
    private lateinit var arrowTop: ImageView
    private lateinit var arrowRight: ImageView
    private lateinit var arrowLeft: ImageView

    private var currentState = 1
    private val slotIds = intArrayOf(R.id.slotTop, R.id.slotRight, R.id.slotLeft)
    private lateinit var handContainer: GridLayout
    private lateinit var triangleContainer: FrameLayout

    private var isRotating = false
    private var rotationBuffer = 0

    private lateinit var btnRotate: ImageView
    private lateinit var slotTop: TextView
    private lateinit var slotRight: TextView
    private lateinit var slotLeft: TextView
    private lateinit var btnInventory: Button

    private lateinit var playerHealthContainer: LinearLayout
    private lateinit var enemyHealthContainer: LinearLayout
    private lateinit var playerBuffsContainer: LinearLayout
    private lateinit var enemyBuffsContainer: LinearLayout
    private lateinit var playerStatsContainer: LinearLayout
    private lateinit var enemyStatsContainer: LinearLayout

    private lateinit var enemyTriangleContainer: FrameLayout
    private lateinit var imageEnemyTriangle: ImageView
    private lateinit var tvEnemyIntent: TextView
    private lateinit var tvPlayerGold: TextView

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_battle)

        currentBgResId = savedInstanceState?.getInt("bg_res_id") ?: BattleBackgrounds.getRandom()
        val rootLayout = findViewById<LinearLayout>(R.id.rootLayout)
        rootLayout.background = BattleBackgrounds.getWithDim(this, currentBgResId)
        FullscreenHelper.enable(this)

        triangleContainer = findViewById(R.id.triangleContainer)
        btnRotate = findViewById(R.id.btnRotate)
        handContainer = findViewById(R.id.handContainer)
        slotTop = findViewById(R.id.slotTop)
        slotRight = findViewById(R.id.slotRight)
        slotLeft = findViewById(R.id.slotLeft)
        btnInventory = findViewById(R.id.btnInventory)
        tvPlayerGold = findViewById(R.id.tvPlayerGold)

        arrowTop = findViewById(R.id.arrowTop)
        arrowRight = findViewById(R.id.arrowRight)
        arrowLeft = findViewById(R.id.arrowLeft)

        playerHealthContainer = findViewById(R.id.playerHealthContainer)
        enemyHealthContainer = findViewById(R.id.enemyHealthContainer)
        playerBuffsContainer = findViewById(R.id.playerBuffsContainer)
        enemyBuffsContainer = findViewById(R.id.enemyBuffsContainer)
        playerStatsContainer = findViewById(R.id.playerStatsContainer)
        enemyStatsContainer = findViewById(R.id.enemyStatsContainer)

        enemyTriangleContainer = findViewById(R.id.enemyTriangleContainer)
        imageEnemyTriangle = findViewById(R.id.imageEnemyTriangle)
        tvEnemyIntent = findViewById(R.id.tvEnemyIntent)

        val tvEnemyName = findViewById<TextView?>(R.id.tvEnemyName)
        val btnEndTurn = findViewById<Button?>(R.id.btnEndTurn)
        val btnBattleLog = findViewById<Button?>(R.id.btnBattleLog)
        val btnSettings = findViewById<Button?>(R.id.btnSettings)

        val characterId = intent.getStringExtra("characterId") ?: "wizard"
        character = CharacterDatabase.getCharacterById(characterId)
            ?: CharacterDatabase.allCharacters.firstOrNull()
                    ?: throw IllegalStateException("База персонажей пуста!")

        val avatarResId = when (character.id) {
            "warrior" -> R.drawable.ava_warrior
            "thief" -> R.drawable.ava_thief
            "wizard" -> R.drawable.ava_wizard
            else -> R.drawable.ava_wizard
        }
        btnRotate.setImageResource(avatarResId)

        currentState = 1
        triangleContainer.rotation = getStateAngle(currentState)

        btnRotate.setOnClickListener { rotateTriangle() }
        btnInventory.setOnClickListener {
            startActivity(Intent(this, InventoryActivity::class.java).putExtra("characterId", character.id))
        }
        btnBattleLog?.setOnClickListener { startActivity(Intent(this, BattleLogActivity::class.java)) }
        btnSettings?.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        val btnMapPreview = findViewById<Button>(R.id.btnMapPreview)
        btnMapPreview.setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java).putExtra("read_only", true))
        }

        BattleEngine.startBattle(character)
        tvEnemyName?.text = BattleEngine.enemy.name

// === НОВОЕ: Устанавливаем анимированное изображение врага ===
        val ivEnemy = findViewById<ImageView>(R.id.ivEnemy)
        val isBoss = MapProgress.isBossFloor()

        val imageRes = if (isBoss) {
            EnemyImages.getBossImage(MapProgress.currentAct) ?: 0
        } else {
            EnemyImages.random()
        }

        if (imageRes != 0) {
            try {
                // Android 9+ (API 28+) — нативная поддержка анимированных WebP
                val source = ImageDecoder.createSource(resources, imageRes)
                val drawable = ImageDecoder.decodeDrawable(source)

                ivEnemy.setImageDrawable(drawable)

                // Запускаем анимацию, если это AnimatedImageDrawable
                if (drawable is AnimatedImageDrawable) {
                    drawable.start()
                }

                ivEnemy.visibility = View.VISIBLE
            } catch (e: Exception) {
                Log.e("BattleActivity", "Ошибка загрузки анимации: ${e.message}")
                ivEnemy.setImageResource(imageRes) // Фолбэк на статичное изображение
            }
        } else {
            ivEnemy.visibility = View.GONE
        }

        val isElite = MapProgress.getCurrentNode()?.type == MapNodeType.ELITE_ENEMY

        if (isElite) {
            // Красная рамка для элитных врагов
            val border = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setStroke(4, 0xFFFF4444.toInt())
                cornerRadius = 12f
            }
            ivEnemy.background = border
            ivEnemy.setPadding(8, 8, 8, 8)
        }



        btnEndTurn?.setOnClickListener { endPlayerTurn() }

        // Инициализируем инвентарь ТОЛЬКО если он пуст (первый бой в забеге)
        if (CardInventory.getAllCards().isEmpty()) {
            CardInventory.initializeInventory()
            Log.d("BattleActivity", "🎴 Инвентарь пуст — создана стартовая колода")
        } else {
            Log.d("BattleActivity", "🎴 Инвентарь содержит ${CardInventory.getAllCards().size} карт (сохранены купленные)")
        }

        // Руку всегда пересоздаём из инвентаря
        CardHand.initializeHand()
        CardHand.getAllCards().forEach { handContainer.addView(createCardView(it)) }

        setupDropTargets()
        setupHandAsDropTarget()
        updateArrowsFromRules()
        updateBattleUI()

        // === ПЕРЕХВАТ КНОПКИ "НАЗАД" ===
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showSurrenderDialog()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        updateArrowsFromRules()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("bg_res_id", currentBgResId)
    }

    override fun onRestart() {
        super.onRestart()
        val rootLayout = findViewById<LinearLayout>(R.id.rootLayout)
        rootLayout.background = BattleBackgrounds.getWithDim(this, currentBgResId)
    }

    private fun applySlotBackground(slot: TextView, isEmpty: Boolean) {
        if (SettingsManager.isSlotVisible(this)) {
            slot.setBackgroundColor(0x440000FF.toInt())
            slot.alpha = if (isEmpty) 0.7f else 1.0f
        } else {
            slot.setBackgroundColor(0x00000000.toInt())
            slot.alpha = 1.0f
        }
    }

    private fun rotateTriangle() {
        if (isRotating) { rotationBuffer++; return }
        isRotating = true
        currentState = when (currentState) { 1 -> 2; 2 -> 3; 3 -> 4; else -> 1 }
        val targetAngle = when (currentState) { 1 -> 360f; 2 -> 90f; 3 -> 180f; 4 -> 270f; else -> 0f }
        val speed = SettingsManager.getRotationSpeed(this).toLong()

        triangleContainer.animate().rotation(targetAngle).setDuration(speed)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .withEndAction {
                if (targetAngle == 360f) triangleContainer.rotation = 0f
                updateContentRotation()
                updateArrowsFromRules()
                returnInvalidCardsToHand()
                if (rotationBuffer > 0) {
                    rotationBuffer--
                    triangleContainer.postDelayed({ isRotating = false; rotateTriangle() }, 30)
                } else isRotating = false
            }.start()

        btnRotate.animate().rotation(-targetAngle).setDuration(speed)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .withEndAction { if (targetAngle == 360f) btnRotate.rotation = 0f }.start()
    }

    private fun getStateAngle(state: Int) = when (state) { 1 -> 0f; 2 -> 90f; 3 -> 180f; 4 -> 270f; else -> 0f }

    private fun updateArrowsFromRules() {
        updateSlotText(slotTop, R.id.slotTop)
        updateSlotText(slotRight, R.id.slotRight)
        updateSlotText(slotLeft, R.id.slotLeft)
        updateArrowVisual(arrowTop, R.id.slotTop)
        updateArrowVisual(arrowRight, R.id.slotRight)
        updateArrowVisual(arrowLeft, R.id.slotLeft)
    }

    private fun updateArrowVisual(arrow: ImageView, slotId: Int) {
        val cfg = SlotVisualRules.getVisualConfig(slotId, currentState)
        arrow.setImageResource(cfg.drawableRes)
        var finalRotation = cfg.rotation
        if (cfg.compensateRotation) finalRotation -= triangleContainer.rotation
        arrow.rotation = finalRotation
    }

    private fun findCardInstance(instanceId: Long): CardInstance? {
        return CardInventory.getAllCards().find { it.instanceId == instanceId }
            ?: CardHand.getAllCards().find { it.instanceId == instanceId }
    }

    private fun updateSlotText(slot: TextView, slotId: Int) {
        val instanceId = slot.tag as? Long
        slot.text = ""
        slot.setCompoundDrawables(null, null, null, null)

        if (instanceId == null) {
            applySlotBackground(slot, true)
        } else {
            val instance = findCardInstance(instanceId)
            if (instance != null) {
                var bmp = thumbnailCache[instanceId]
                if (bmp == null || bmp.isRecycled) {
                    bmp = renderCardToBitmap(instance)
                    if (bmp != null) thumbnailCache[instanceId] = bmp
                }
                if (bmp != null && !bmp.isRecycled) {
                    val d = BitmapDrawable(resources, bmp)
                    d.setBounds(0, 0, slot.width.coerceAtLeast(1), slot.height.coerceAtLeast(1))
                    slot.setCompoundDrawables(d, null, null, null)
                    slot.setBackgroundColor(0x00000000.toInt())
                    slot.alpha = 1.0f
                } else {
                    slot.text = instance.getCard()?.titleText ?: "?"
                    slot.textSize = 10f
                    applySlotBackground(slot, false)
                }
            } else applySlotBackground(slot, true)
        }
        slot.gravity = Gravity.CENTER
        makeSlotDraggable(slot)
    }

    private fun renderCardToBitmap(instance: CardInstance): Bitmap? {
        return try {
            val v = createCardView(instance)
            val w = (60 * resources.displayMetrics.density).toInt()
            val h = (55 * resources.displayMetrics.density).toInt()
            v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
            v.layout(0, 0, v.measuredWidth, v.measuredHeight)
            val b = Bitmap.createBitmap(v.measuredWidth, v.measuredHeight, Bitmap.Config.RGB_565)
            v.draw(Canvas(b))
            b
        } catch (e: Exception) {
            Log.e("Battle", "Render err: ${e.message}")
            null
        }
    }

    /**
     * Анимирует карты ВРАГА (зеркально игроку):
     * - Урон/дебаффы летят ОТ врага К игроку
     * - Лечение/щиты/баффы летят ОТ врага К врагу
     */
    private fun playEnemyCardAnimations(enemyCards: List<Card>) {
        val container = findViewById<ViewGroup>(android.R.id.content)
        val enemyLocation = IntArray(2)
        val playerLocation = IntArray(2)
        val containerLocation = IntArray(2)

        enemyTriangleContainer.getLocationOnScreen(enemyLocation)
        playerHealthContainer.getLocationOnScreen(playerLocation)
        container.getLocationOnScreen(containerLocation)

        val enemyCenterX = enemyLocation[0] - containerLocation[0] + enemyTriangleContainer.width / 2f
        val enemyCenterY = enemyLocation[1] - containerLocation[1] + enemyTriangleContainer.height / 2f

        val playerCenterX = playerLocation[0] - containerLocation[0] + playerHealthContainer.width / 2f
        val playerCenterY = playerLocation[1] - containerLocation[1] + playerHealthContainer.height / 2f

        enemyCards.forEachIndexed { index, card ->
            container.postDelayed({
                val value = card.value  // Значение карты врага (уже посчитано в BattleEngine)

                // === ЦВЕТ И ИКОНКА ===
                val (numberColor, numberIcon) = when (card.effect) {
                    CardEffect.DMAGE, CardEffect.PIERCE, CardEffect.BLEED,
                    CardEffect.BOSS_PAP, CardEffect.BOSS_MOM, CardEffect.BOSS_SELF,
                    CardEffect.DMAGA, CardEffect.SACRF ->
                        Pair(0xFFFF4444.toInt(), "💥")
                    CardEffect.HEALI, CardEffect.HEALA, CardEffect.REGEN ->
                        Pair(0xFF44FF44.toInt(), "💚")
                    CardEffect.SHIEL, CardEffect.GUARD, CardEffect.GOLDS ->
                        Pair(0xFF4488FF.toInt(), "🛡️")
                    CardEffect.ATKBF, CardEffect.HEABF, CardEffect.SHIBF,
                    CardEffect.STRBF, CardEffect.AGIBF, CardEffect.MAGBF,
                    CardEffect.THORN ->
                        Pair(0xFFFFD700.toInt(), "✨")
                    CardEffect.STRDB, CardEffect.AGIDB, CardEffect.MAGDB, CardEffect.NOHL ->
                        Pair(0xFFDD88FF.toInt(), "⬇️")
                    else -> Pair(0xFFCCCCCC.toInt(), "")
                }

                when (card.effect) {
                    // === УРОН ИГРОКУ ===
                    CardEffect.DMAGE, CardEffect.PIERCE, CardEffect.BLEED,
                    CardEffect.BOSS_PAP, CardEffect.BOSS_MOM, CardEffect.BOSS_SELF -> {
                        BattleAnimations.playDamageAnimation(
                            this, container,
                            enemyCenterX, enemyCenterY,
                            playerCenterX, playerCenterY,
                            card.type
                        )
                        // ЧИСЛО летит от врага к игроку
                        playFloatingNumber(container, enemyCenterX, enemyCenterY, value, numberColor, numberIcon)
                    }
                    // === ДЕБАФФЫ НА ИГРОКА ===
                    CardEffect.STRDB, CardEffect.AGIDB, CardEffect.MAGDB, CardEffect.NOHL -> {
                        BattleAnimations.playDebuffAnimation(
                            this, container,
                            playerCenterX, playerCenterY
                        )
                        playFloatingNumber(container, playerCenterX, playerCenterY, value, numberColor, numberIcon)
                    }
                    // === ЛЕЧЕНИЕ ВРАГА ===
                    CardEffect.HEALI, CardEffect.HEALA -> {
                        BattleAnimations.playHealAnimation(
                            this, container,
                            enemyCenterX, enemyCenterY
                        )
                        playFloatingNumber(container, enemyCenterX, enemyCenterY, value, numberColor, numberIcon)
                    }
                    // === ЩИТЫ ВРАГА ===
                    CardEffect.SHIEL, CardEffect.GUARD, CardEffect.GOLDS -> {
                        BattleAnimations.playShieldAnimation(
                            this, container,
                            enemyCenterX, enemyCenterY
                        )
                        playFloatingNumber(container, enemyCenterX, enemyCenterY, value, numberColor, numberIcon)
                    }
                    // === БАФФЫ ВРАГА ===
                    CardEffect.ATKBF, CardEffect.HEABF, CardEffect.SHIBF,
                    CardEffect.STRBF, CardEffect.AGIBF, CardEffect.MAGBF,
                    CardEffect.REGEN, CardEffect.THORN -> {
                        BattleAnimations.playBuffAnimation(
                            this, container,
                            enemyCenterX, enemyCenterY
                        )
                        playFloatingNumber(container, enemyCenterX, enemyCenterY, value, numberColor, numberIcon)
                    }
                    // === СПЕЦИАЛЬНЫЕ ===
                    CardEffect.SWAPH, CardEffect.SACRF, CardEffect.GOLDX, CardEffect.DMAGA -> {
                        BattleAnimations.playDamageAnimation(
                            this, container,
                            enemyCenterX, enemyCenterY,
                            playerCenterX, playerCenterY,
                            card.type
                        )
                        playFloatingNumber(container, enemyCenterX, enemyCenterY, value, numberColor, numberIcon)
                    }
                    else -> {}
                }
            }, (index * 600).toLong())
        }
    }

    /**
     * Показывает летающее число (урон/лечение/щит) в указанной точке.
     * Число "плывёт" вверх и исчезает.
     */
    private fun playFloatingNumber(
        container: ViewGroup,
        startX: Float,
        startY: Float,
        value: Int,
        color: Int,
        icon: String = ""
    ) {
        if (value <= 0) return

        val textView = TextView(this).apply {
            text = "$icon$value"
            setTextColor(color)
            textSize = 28f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setShadowLayer(8f, 2f, 2f, 0xAA000000.toInt())

            // Позиционируем в точке старта
            x = startX - 40  // чуть левее центра анимации
            y = startY - 40

            // Делаем невидимым до начала анимации
            alpha = 0f
        }

        container.addView(textView)

        // Анимируем: появление + подъём вверх + исчезновение
        textView.animate()
            .alpha(1f)
            .setDuration(200)
            .withEndAction {
                textView.animate()
                    .translationYBy(-120f)  // плывёт вверх на 120dp
                    .alpha(0f)
                    .setDuration(800)
                    .withEndAction {
                        container.removeView(textView)
                    }
                    .start()
            }
            .start()
    }

    private fun playCardAnimations(cardsWithSlots: List<Pair<Card, Int>>) {
        val container = findViewById<ViewGroup>(android.R.id.content)
        val enemyLocation = IntArray(2)
        val containerLocation = IntArray(2)

        enemyHealthContainer.getLocationOnScreen(enemyLocation)
        container.getLocationOnScreen(containerLocation)

        val enemyCenterX = enemyLocation[0] - containerLocation[0] + enemyHealthContainer.width / 2f
        val enemyCenterY = enemyLocation[1] - containerLocation[1] + enemyHealthContainer.height / 2f

        cardsWithSlots.forEachIndexed { index, (card, slotId) ->
            container.postDelayed({
                val slotView = findViewById<TextView>(slotId)
                val slotLocation = IntArray(2)
                slotView.getLocationOnScreen(slotLocation)
                val startX = slotLocation[0] - containerLocation[0] + slotView.width / 2f
                val startY = slotLocation[1] - containerLocation[1] + slotView.height / 2f

                // === ВЫЧИСЛЯЕМ ЗНАЧЕНИЕ КАРТЫ (с учётом характеристик) ===
                val bonus = if (card.isLegendary) 0 else when (card.type) {
                    CardType.POWER -> character.strength
                    CardType.AGILITY -> character.agility
                    CardType.MAGIC -> character.magic
                }
                val value = card.value + bonus

                // === ОПРЕДЕЛЯЕМ ЦВЕТ И ИКОНКУ ЧИСЛА ===
                val (numberColor, numberIcon) = when (card.effect) {
                    // Красный — урон
                    CardEffect.DMAGE, CardEffect.PIERCE, CardEffect.BLEED,
                    CardEffect.DMAGA, CardEffect.SACRF ->
                        Pair(0xFFFF4444.toInt(), "💥")
                    // Зелёный — лечение/регенерация
                    CardEffect.HEALI, CardEffect.HEALA, CardEffect.REGEN ->
                        Pair(0xFF44FF44.toInt(), "💚")
                    // Синий — щит/защита
                    CardEffect.SHIEL, CardEffect.GUARD, CardEffect.GOLDS ->
                        Pair(0xFF4488FF.toInt(), "🛡️")
                    // Жёлтый — баффы
                    CardEffect.ATKBF, CardEffect.HEABF, CardEffect.SHIBF,
                    CardEffect.STRBF, CardEffect.AGIBF, CardEffect.MAGBF,
                    CardEffect.THORN ->
                        Pair(0xFFFFD700.toInt(), "✨")
                    // Фиолетовый — дебаффы
                    CardEffect.STRDB, CardEffect.AGIDB, CardEffect.MAGDB, CardEffect.NOHL ->
                        Pair(0xFFDD88FF.toInt(), "⬇️")
                    // Серый — остальное
                    else -> Pair(0xFFCCCCCC.toInt(), "")
                }

                // === ЗАПУСКАЕМ АНИМАЦИЮ КАРТЫ ===
                when (card.effect) {
                    CardEffect.DMAGE, CardEffect.PIERCE,
                    CardEffect.BOSS_PAP, CardEffect.BOSS_MOM, CardEffect.BOSS_SELF -> {
                        BattleAnimations.playDamageAnimation(this, container, startX, startY, enemyCenterX, enemyCenterY, card.type)
                        // ЧИСЛО: летит от слота к врагу
                        playFloatingNumber(container, startX, startY, value, numberColor, numberIcon)
                    }
                    CardEffect.HEALI, CardEffect.HEALA -> {
                        BattleAnimations.playHealAnimation(this, container, startX, startY)
                        playFloatingNumber(container, startX, startY, value, numberColor, numberIcon)
                    }
                    CardEffect.SHIEL, CardEffect.GUARD, CardEffect.GOLDS -> {
                        BattleAnimations.playShieldAnimation(this, container, startX, startY)
                        playFloatingNumber(container, startX, startY, value, numberColor, numberIcon)
                    }
                    CardEffect.BLEED -> {
                        BattleAnimations.playBleedAnimation(this, container, enemyCenterX, enemyCenterY)
                        playFloatingNumber(container, enemyCenterX, enemyCenterY, value, numberColor, numberIcon)
                    }
                    CardEffect.ATKBF, CardEffect.HEABF, CardEffect.SHIBF,
                    CardEffect.STRBF, CardEffect.AGIBF, CardEffect.MAGBF,
                    CardEffect.REGEN, CardEffect.THORN -> {
                        BattleAnimations.playBuffAnimation(this, container, startX, startY)
                        playFloatingNumber(container, startX, startY, value, numberColor, numberIcon)
                    }
                    CardEffect.STRDB, CardEffect.AGIDB, CardEffect.MAGDB, CardEffect.NOHL -> {
                        BattleAnimations.playDebuffAnimation(this, container, enemyCenterX, enemyCenterY)
                        playFloatingNumber(container, enemyCenterX, enemyCenterY, value, numberColor, numberIcon)
                    }
                    else -> {}
                }
            }, (index * 600).toLong())
        }
    }

    private fun updateContentRotation() {
        val r = -triangleContainer.rotation
        slotTop.rotation = r
        slotRight.rotation = r
        slotLeft.rotation = r
        btnRotate.rotation = r
        updateArrowVisual(arrowTop, R.id.slotTop)
        updateArrowVisual(arrowRight, R.id.slotRight)
        updateArrowVisual(arrowLeft, R.id.slotLeft)
    }

    private fun createCardView(instance: CardInstance): View {
        val card = instance.getCard() ?: return TextView(this).apply { text = "?" }

        val (bgColors, typeSymbol) = if (card.isLegendary) {
            Pair(intArrayOf(0xFFFFD700.toInt(), 0xFFFFA000.toInt()), "⭐")
        } else {
            when (card.type) {
                CardType.POWER -> Pair(intArrayOf(0xFFD32F2F.toInt(), 0xFFB71C1C.toInt()), "⚔️")
                CardType.AGILITY -> Pair(intArrayOf(0xFF388E3C.toInt(), 0xFF1B5E20.toInt()), "🏃")
                CardType.MAGIC -> Pair(intArrayOf(0xFF1976D2.toInt(), 0xFF0D47A1.toInt()), "✨")
            }
        }

        val bonus = if (card.isLegendary) 0 else when (card.type) {
            CardType.POWER -> character.strength
            CardType.AGILITY -> character.agility
            CardType.MAGIC -> character.magic
        }
        val fv = card.value + bonus

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = (CARD_HEIGHT_DP * resources.displayMetrics.density).toInt()
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(6, 6, 6, 6)
            }
            val gradientDrawable = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColors(bgColors)
                setStroke(3, 0xFFFFD700.toInt())
                cornerRadius = 10f
                alpha = 180
            }
            val textureResId = when (card.type) {
                CardType.POWER -> R.drawable.texture_straight
                CardType.AGILITY -> R.drawable.texture_agility
                CardType.MAGIC -> R.drawable.texture_magic
            }
            val textureDrawable = ContextCompat.getDrawable(this@BattleActivity, textureResId)
            background = if (textureDrawable != null) {
                android.graphics.drawable.LayerDrawable(arrayOf(textureDrawable, gradientDrawable))
            } else gradientDrawable
            setPadding(8, 8, 8, 8)
            tag = instance.instanceId
            alpha = 0.98f

            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 4, 0, 4) }
                addView(TextView(context).apply { text = typeSymbol; textSize = 24f; gravity = Gravity.CENTER; setPadding(0, 0, 4, 0) })
                addView(TextView(context).apply { text = fv.toString(); textSize = 28f; setTextColor(0xFFFFFFFF.toInt()); gravity = Gravity.CENTER; setTypeface(typeface, android.graphics.Typeface.BOLD); setShadowLayer(6f, 0f, 0f, 0x88000000.toInt()) })
                addView(TextView(context).apply { text = card.effect.direction.symbol; textSize = 28f; setTextColor(0xFFFFD700.toInt()); gravity = Gravity.CENTER; setTypeface(typeface, android.graphics.Typeface.BOLD); setPadding(6, 0, 0, 0) })
            })
            if (bonus != 0) addView(TextView(context).apply { text = "${card.value}${if (bonus > 0) "+$bonus" else "$bonus"}=$fv"; textSize = 9f; setTextColor(0xCCFFFFFF.toInt()); gravity = Gravity.CENTER })
            addView(TextView(context).apply { text = "${getEffectIcon(card.effect)} ${card.effect.displayName}"; textSize = 12f; setTextColor(0xFFFFFFFF.toInt()); gravity = Gravity.CENTER; setTypeface(typeface, android.graphics.Typeface.BOLD) })
            addView(TextView(context).apply { text = card.descriptionText; textSize = 9f; setTextColor(0xCCFFFFFF.toInt()); gravity = Gravity.CENTER; maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END })
            addView(TextView(context).apply { text = card.id; textSize = 7f; setTextColor(0x88FFFFFF.toInt()); gravity = Gravity.CENTER })

            setOnTouchListener { view, event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    view.startDragAndDrop(ClipData.newPlainText("id", instance.instanceId.toString()), object : View.DragShadowBuilder(view) {
                        override fun onProvideShadowMetrics(outSize: android.graphics.Point, outTouch: android.graphics.Point) {
                            val w = if (view.width > 0) view.width else 180
                            val h = if (view.height > 0) view.height else 240
                            outSize.set((w * 1.5).toInt(), (h * 1.5).toInt())
                            outTouch.set((w * 0.75).toInt(), (h * 0.75).toInt())
                        }
                    }, view, 0)
                    view.alpha = 0.5f
                    true
                } else false
            }
        }
    }

    private fun getEffectIcon(e: CardEffect) = when (e) {
        CardEffect.DMAGE -> "💥"; CardEffect.GUARD -> "🛡️"; CardEffect.SHIEL -> "🔰"; CardEffect.BLEED -> "🩸"; CardEffect.HEALI -> "❤️"
        CardEffect.ATKBF -> "⚔️+"; CardEffect.HEABF -> "❤️+"; CardEffect.SHIBF -> "🛡️+"; CardEffect.STRBF -> "💪+"; CardEffect.AGIBF -> "🏃+"; CardEffect.MAGBF -> "✨+"
        CardEffect.STRDB -> "💪-"; CardEffect.AGIDB -> "🏃-"; CardEffect.MAGDB -> "✨-"; CardEffect.REGEN -> "💚"; CardEffect.THORN -> "🌵"; CardEffect.GOLDS -> "💰"
        CardEffect.NOHL -> "⛔"; CardEffect.HEALA -> "❤️👥"; CardEffect.DMAGA -> "💥👥"; CardEffect.SWAPH -> "🔄"; CardEffect.SACRF -> "☠️"; CardEffect.GOLDX -> "💰↔❤️"; CardEffect.PIERCE -> "🗡️"
        CardEffect.BOSS_PAP -> "👹"; CardEffect.BOSS_MOM -> "👺"; CardEffect.BOSS_SELF -> "👻"
        else -> "❓"
    }

    private fun setupDropTargets() {
        for (sid in slotIds) {
            val slot = findViewById<TextView>(sid)
            makeSlotDraggable(slot)
            slot.setOnDragListener { _, ev ->
                when (ev.action) {
                    DragEvent.ACTION_DRAG_STARTED -> true
                    DragEvent.ACTION_DRAG_ENTERED -> { slot.alpha = 0.5f; slot.setBackgroundColor(0x8800FF00.toInt()); true }
                    DragEvent.ACTION_DRAG_EXITED -> { applySlotBackground(slot, slot.tag == null); true }
                    DragEvent.ACTION_DROP -> {
                        val cd = ev.clipData
                        if (cd != null && cd.itemCount > 0) {
                            val nid = cd.getItemAt(0).text.toString().toLongOrNull()
                            val eid = slot.tag as? Long
                            val dv = ev.localState as? View
                            if (nid != null) {
                                val dc = findCardInstance(nid)?.getCard()
                                if (dc != null && !SlotLogicRules.canPlaceCardInSlot(dc, sid, currentState)) {
                                    dv?.alpha = 0.9f
                                    applySlotBackground(slot, slot.tag == null)
                                    return@setOnDragListener true
                                }
                            }
                            val fh = dv != null && dv.parent == handContainer
                            val fs = dv != null && dv is TextView && slotIds.contains(dv.id)
                            if (eid != null) {
                                if (fs) { (dv as TextView).tag = eid; updateSlotText(dv, dv.id) }
                                else if (fh) {
                                    findCardInstance(eid)?.let { handContainer.addView(createCardView(it)) }
                                    if (nid != null) { (dv?.parent as? ViewGroup)?.removeView(dv) }
                                }
                            } else {
                                if (fs) { (dv as TextView).tag = null; updateSlotText(dv, dv.id) }
                                else if (fh && nid != null) {
                                    (dv?.parent as? ViewGroup)?.removeView(dv)
                                }
                            }
                            if (nid != null) { slot.tag = nid; updateSlotText(slot, slot.id); updateArrowsFromRules() }
                        }
                        true
                    }
                    DragEvent.ACTION_DRAG_ENDED -> { (ev.localState as? View)?.let { if (!ev.result) it.alpha = 0.9f }; true }
                    else -> true
                }
            }
        }
    }

    private fun makeSlotDraggable(slot: TextView) {
        slot.setOnTouchListener { v, e ->
            val id = slot.tag as? Long
            if (e.action == MotionEvent.ACTION_DOWN && id != null) {
                v.startDragAndDrop(ClipData.newPlainText("id", id.toString()), View.DragShadowBuilder(v), v, 0)
                slot.alpha = 0.5f
                true
            } else false
        }
    }

    private fun setupHandAsDropTarget() {
        handContainer.setOnDragListener { _, ev ->
            when (ev.action) {
                DragEvent.ACTION_DRAG_STARTED -> true
                DragEvent.ACTION_DRAG_ENTERED -> { handContainer.setBackgroundColor(0x4400FF00.toInt()); true }
                DragEvent.ACTION_DRAG_EXITED -> { handContainer.setBackgroundColor(0x00000000.toInt()); true }
                DragEvent.ACTION_DROP -> {
                    val cd = ev.clipData
                    if (cd != null && cd.itemCount > 0) {
                        val id = cd.getItemAt(0).text.toString().toLongOrNull()
                        val dv = ev.localState as? View
                        val fs = dv != null && dv is TextView && slotIds.contains(dv.id)
                        if (fs && id != null) {
                            findCardInstance(id)?.let { handContainer.addView(createCardView(it)) }
                            (dv as TextView).tag = null
                            updateSlotText(dv, dv.id)
                        } else dv?.alpha = 0.9f
                    }
                    handContainer.setBackgroundColor(0x00000000.toInt())
                    true
                }
                DragEvent.ACTION_DRAG_ENDED -> { handContainer.setBackgroundColor(0x00000000.toInt()); true }
                else -> true
            }
        }
    }

    private fun endPlayerTurn() {
        val cardsWithSlots = mutableListOf<Pair<Card, Int>>()
        val order = listOf(R.id.slotLeft, R.id.slotTop, R.id.slotRight)
        for (sid in order) {
            val s = findViewById<TextView>(sid)
            val id = s.tag as? Long ?: continue
            findCardInstance(id)?.getCard()?.let { card ->
                cardsWithSlots.add(Pair(card, sid))
                s.tag = null
                updateSlotText(s, sid)
            }
        }
        if (cardsWithSlots.isEmpty()) {
            Toast.makeText(this, "Положите хотя бы одну карту!", Toast.LENGTH_SHORT).show()
            return
        }

        playCardAnimations(cardsWithSlots)
        val cards = cardsWithSlots.map { it.first }
        BattleEngine.applyPlayerTurn(cards)
        updateBattleUI()

        val log = BattleEngine.getTurnLog().joinToString("\n") { "${it.type.icon} ${it.text}" }
        val rootLayout = findViewById<ViewGroup>(android.R.id.content)

        // Запускаем анимации врага через 1800мс
        // === ПОТОМ запускаем анимации врага ===
        val enemyCardCount = BattleEngine.lastEnemyCards.size
        if (enemyCardCount > 0) {
            rootLayout.postDelayed({
                playEnemyCardAnimations(BattleEngine.lastEnemyCards)
            }, 1800)
        }

// === И только потом показываем диалог (ПОСЛЕ анимаций врага) ===
        rootLayout.postDelayed({
            MaterialAlertDialogBuilder(this)
                .setTitle("🎬 Результат хода")
                .setMessage(if (log.isEmpty()) "Ничего" else log)
                .setPositiveButton("OK") { d, _ ->
                    d.dismiss()
                    if (BattleEngine.isBattleOver()) {
                        thumbnailCache.clear()
                        if (BattleEngine.getWinner() == "player") {
                            Toast.makeText(this, "🏆 Победа!", Toast.LENGTH_LONG).show()
                            val currentNode = MapProgress.getCurrentNode()
                            val enemyType = currentNode?.type ?: MapNodeType.NORMAL_ENEMY
                            val reward = RewardGenerator.generateReward(enemyType, MapProgress.currentFloor + 1)

                            if (MapProgress.isBossFloor()) {
                                MapProgress.healAfterBoss()
                            } else {
                                MapProgress.resetAfterBattle()
                            }

                            val intent = Intent(this, RewardSelectActivity::class.java)
                            intent.putExtra("reward_gold", reward.gold)
                            intent.putExtra("reward_heal", reward.healToFull)
                            intent.putExtra("reward_can_choose", reward.canChoose)
                            intent.putStringArrayListExtra("reward_card_ids", ArrayList(reward.cards.map { it.id }))
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this, "💀 Поражение!", Toast.LENGTH_LONG).show()
                            MapProgress.reset()
                            val intent = Intent(this, MainActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                            finish()
                        }
                    } else {
                        refreshHand()
                    }
                    updateBattleUI()
                }
                .setNeutralButton("📜 Лог") { d, _ ->
                    d.dismiss()
                    startActivity(Intent(this, BattleLogActivity::class.java))
                    if (!BattleEngine.isBattleOver()) refreshHand()
                    updateBattleUI()
                }
                .show()
            updateBattleUI()
        }, 3800)  // ← 1800 (игрок) + 1800 (враг) + 200 (запас) = 3800мс
    }

    private fun refreshHand() {
        handContainer.removeAllViews()
        thumbnailCache.clear()
        CardHand.drawCards()
        CardHand.getAllCards().forEach { handContainer.addView(createCardView(it)) }
    }

    private fun rebuildHealthContainer(container: LinearLayout, entity: BattleEntity) {
        container.removeAllViews()

        val width = (70 * resources.displayMetrics.density).toInt()
        val blockHeight = (55 * resources.displayMetrics.density).toInt()

        if (entity.shield > 0) {
            container.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(width, blockHeight).apply { setMargins(0, 2, 0, 2) }
                text = "🛡️\n${entity.shield}"
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 14f
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(0xFF1976D2.toInt())
                    cornerRadius = 8f
                    setStroke(2, 0xFFFFFFFF.toInt())
                }
                setPadding(4, 4, 4, 4)
            })
        }

        if (entity.tempHp > 0) {
            container.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(width, blockHeight).apply { setMargins(0, 2, 0, 2) }
                text = "💚\n${entity.tempHp}"
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 14f
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(0xFF4CAF50.toInt())
                    cornerRadius = 8f
                    setStroke(2, 0xFFFFFFFF.toInt())
                }
                setPadding(4, 4, 4, 4)
            })
        }

        container.addView(TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(width, blockHeight).apply { setMargins(0, 2, 0, 2) }
            text = "❤️\n${entity.currentHp}/${entity.maxHp}"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xFFD32F2F.toInt())
                cornerRadius = 8f
                setStroke(2, 0xFFFFFFFF.toInt())
            }
            setPadding(4, 4, 4, 4)
        })
    }

    private fun rebuildEnemyHealthContainer(container: LinearLayout, entity: BattleEntity) {
        container.removeAllViews()

        val width = (70 * resources.displayMetrics.density).toInt()
        val blockHeight = (55 * resources.displayMetrics.density).toInt()

        container.addView(TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(width, blockHeight).apply { setMargins(0, 2, 0, 2) }
            text = "❤️\n${entity.currentHp}/${entity.maxHp}"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xFFD32F2F.toInt())
                cornerRadius = 8f
                setStroke(2, 0xFFFFFFFF.toInt())
            }
            setPadding(4, 4, 4, 4)
        })

        if (entity.tempHp > 0) {
            container.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(width, blockHeight).apply { setMargins(0, 2, 0, 2) }
                text = "💚\n${entity.tempHp}"
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 14f
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(0xFF4CAF50.toInt())
                    cornerRadius = 8f
                    setStroke(2, 0xFFFFFFFF.toInt())
                }
                setPadding(4, 4, 4, 4)
            })
        }

        if (entity.shield > 0) {
            container.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(width, blockHeight).apply { setMargins(0, 2, 0, 2) }
                text = "🛡️\n${entity.shield}"
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 14f
                gravity = Gravity.CENTER
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(0xFF1976D2.toInt())
                    cornerRadius = 8f
                    setStroke(2, 0xFFFFFFFF.toInt())
                }
                setPadding(4, 4, 4, 4)
            })
        }
    }

    private fun updateBattleUI() {
        findViewById<TextView?>(R.id.tvEnemyName)?.text = BattleEngine.enemy.name
        rebuildHealthContainer(playerHealthContainer, BattleEngine.player)
        rebuildEnemyHealthContainer(enemyHealthContainer, BattleEngine.enemy)
        rebuildStatsContainer(playerStatsContainer, BattleEngine.player)
        rebuildBuffsContainer(playerBuffsContainer, BattleEngine.player)
        rebuildBuffsContainer(enemyBuffsContainer, BattleEngine.enemy)

        updateEnemyIntentDisplay()
        tvPlayerGold.text = "💰 ${BattleEngine.player.gold}"
    }

    private fun rebuildStatsContainer(container: LinearLayout, entity: BattleEntity) {
        container.removeAllViews()
        container.addView(createStatBadge("💪", entity.strength, 0xFFD32F2F.toInt()))
        container.addView(createStatBadge("🏃", entity.agility, 0xFF388E3C.toInt()))
        container.addView(createStatBadge("✨", entity.magic, 0xFF1976D2.toInt()))
    }

    private fun updateEnemyIntentDisplay() {
        val intent = BattleEngine.currentEnemyIntent
        val isBoss = MapProgress.isBossFloor()

        enemyTriangleContainer.visibility = if (isBoss) View.GONE else View.VISIBLE
        tvEnemyIntent.visibility = if (isBoss) View.GONE else View.VISIBLE

        if (isBoss) return

        tvEnemyIntent.text = "${intent.icon} ${intent.displayName}"

        imageEnemyTriangle.animate().cancel()
        imageEnemyTriangle.animate()
            .rotation(intent.rotation)
            .setDuration(800)
            .setInterpolator(android.view.animation.OvershootInterpolator(1.5f))
            .start()

        val tintColor = when (intent) {
            EnemyIntent.ATTACK -> 0xFFFF4444.toInt()
            EnemyIntent.DEFEND -> 0xFF4488FF.toInt()
            EnemyIntent.BALANCED -> 0xFFFFD700.toInt()
        }
        imageEnemyTriangle.setColorFilter(tintColor)

        tvEnemyIntent.animate().cancel()
        tvEnemyIntent.animate()
            .scaleX(1.3f).scaleY(1.3f)
            .setDuration(200)
            .withEndAction {
                tvEnemyIntent.animate().scaleX(1f).scaleY(1f).setDuration(200).start()
            }
            .start()
    }

    private fun rebuildBuffsContainer(container: LinearLayout, entity: BattleEntity) {
        container.removeAllViews()

        for (debuff in entity.debuffs) {
            container.addView(createDebuffBadge(debuff))
        }
        for (buff in entity.buffs) {
            container.addView(createBuffBadge(buff))
        }
        if (entity.buffs.isEmpty() && entity.debuffs.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "—"
                setTextColor(0x66FFFFFF.toInt())
                textSize = 11f
                setPadding(8, 4, 8, 4)
            })
        }

        container.requestLayout()
        container.invalidate()
    }

    private fun createBuffBadge(buff: Buff): View {
        val icon = getBuffIcon(buff.type)
        val isOneShot = buff.type == BuffType.NEXT_ATTACK_BOOST || buff.type == BuffType.NEXT_HEAL_BOOST || buff.type == BuffType.NEXT_SHIELD_BOOST
        val text = if (isOneShot) "$icon${buff.value}" else "$icon${buff.value}(${buff.remainingTurns}х)"
        return TextView(this).apply {
            this.text = text
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 11f
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(10, 4, 10, 4)
            background = android.graphics.drawable.GradientDrawable().apply { setColor(0xCC388E3C.toInt()); cornerRadius = 8f }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 4, 0) }
            setOnLongClickListener {
                val description = buildString {
                    appendLine("═══ ${getBuffIcon(buff.type)} ${getBuffName(buff.type)} ═══")
                    appendLine()
                    appendLine("Значение: ${buff.value}")
                    appendLine("Осталось ходов: ${buff.remainingTurns}")
                }
                AlertDialog.Builder(this@BattleActivity).setTitle(getBuffName(buff.type)).setMessage(description).setPositiveButton("OK", null).show()
                true
            }
        }
    }

    private fun createDebuffBadge(debuff: Debuff): View {
        val icon = getDebuffIcon(debuff.type)
        val valueStr = if (debuff.value > 0) debuff.value.toString() else ""
        val text = "$icon$valueStr(${debuff.remainingTurns}х)"
        return TextView(this).apply {
            this.text = text
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 11f
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(10, 4, 10, 4)
            background = android.graphics.drawable.GradientDrawable().apply { setColor(0xCCD32F2F.toInt()); cornerRadius = 8f }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 4, 0) }
            setOnLongClickListener {
                val description = buildString {
                    appendLine("═══ ${getDebuffIcon(debuff.type)} ${getDebuffName(debuff.type)} ═══")
                    appendLine()
                    if (debuff.value > 0) appendLine("Значение: ${debuff.value}")
                    appendLine("Осталось ходов: ${debuff.remainingTurns}")
                }
                AlertDialog.Builder(this@BattleActivity).setTitle(getDebuffName(debuff.type)).setMessage(description).setPositiveButton("OK", null).show()
                true
            }
        }
    }

    private fun getBuffIcon(type: BuffType): String = when (type) {
        BuffType.NEXT_ATTACK_BOOST -> "⚔️+"; BuffType.NEXT_HEAL_BOOST -> "❤️+"; BuffType.NEXT_SHIELD_BOOST -> "🛡️+"
        BuffType.STRENGTH_BOOST -> "💪"; BuffType.AGILITY_BOOST -> "🏃"; BuffType.MAGIC_BOOST -> "✨"
        BuffType.REGENERATION -> "💚"; BuffType.THORNS -> "🌵"
    }

    private fun getDebuffIcon(type: DebuffType): String = when (type) {
        DebuffType.BLEEDING -> "🩸"; DebuffType.NO_HEAL -> "⛔"
        DebuffType.STRENGTH_REDUCTION -> "💪-"; DebuffType.AGILITY_REDUCTION -> "🏃-"; DebuffType.MAGIC_REDUCTION -> "✨-"
        DebuffType.SKIP_TURN -> "⏸️"; DebuffType.BLOCK_CENTER_SLOT -> "🔒"
    }

    private fun getBuffName(type: BuffType): String = when (type) {
        BuffType.NEXT_ATTACK_BOOST -> "Усиление атаки"; BuffType.NEXT_HEAL_BOOST -> "Усиление лечения"; BuffType.NEXT_SHIELD_BOOST -> "Усиление щита"
        BuffType.STRENGTH_BOOST -> "Усиление силы"; BuffType.AGILITY_BOOST -> "Усиление ловкости"; BuffType.MAGIC_BOOST -> "Усиление магии"
        BuffType.REGENERATION -> "Регенерация"; BuffType.THORNS -> "Шипы"
    }

    private fun getDebuffName(type: DebuffType): String = when (type) {
        DebuffType.BLEEDING -> "Кровотечение"; DebuffType.NO_HEAL -> "Запрет лечения"
        DebuffType.STRENGTH_REDUCTION -> "Ослабление силы"; DebuffType.AGILITY_REDUCTION -> "Ослабление ловкости"; DebuffType.MAGIC_REDUCTION -> "Ослабление магии"
        DebuffType.SKIP_TURN -> "Пропуск хода"; DebuffType.BLOCK_CENTER_SLOT -> "Блокировка слота"
    }

    private fun createStatBadge(icon: String, value: Int, color: Int): View {
        val width = (45 * resources.displayMetrics.density).toInt()
        val height = (40 * resources.displayMetrics.density).toInt()

        return TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(width, height).apply { setMargins(0, 1, 0, 1) }
            text = "$icon$value"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 11f
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(color)
                cornerRadius = 6f
                setStroke(1, 0xFFFFFFFF.toInt())
            }
            setPadding(2, 2, 2, 2)
        }
    }

    private fun returnInvalidCardsToHand() {
        for (sid in slotIds) {
            val s = findViewById<TextView>(sid)
            val id = s.tag as? Long ?: continue
            val inst = findCardInstance(id)
            val card = inst?.getCard()
            if (card != null && !SlotLogicRules.canPlaceCardInSlot(card, sid, currentState)) {
                CardHand.addCard(inst)
                val rv = createCardView(inst)
                rv.alpha = 0f
                rv.animate().alpha(0.95f).setDuration(300).start()
                handContainer.addView(rv)
                s.tag = null
                updateSlotText(s, s.id)
                Toast.makeText(this, "${card.titleText} не подходит!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showSurrenderDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("⚠️ Сдаться?")
            .setMessage("Вы покинете бой. Это будет считаться поражением, и весь прогресс забега будет сброшен.")
            .setPositiveButton("💀 Сдаться") { _, _ ->
                MapProgress.reset()
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }
            .setNegativeButton("⚔️ Продолжить бой", null)
            .setCancelable(false)
            .show()
    }
}