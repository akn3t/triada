package com.myname.trianglerotator

import android.animation.ObjectAnimator
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import android.view.Gravity

object BattleAnimations {

    // === УВЕЛИЧЕННЫЕ РАЗМЕРЫ ЭЛЕМЕНТОВ ===
    private const val PROJECTILE_SIZE = 50
    private const val HEAL_CROSS_SIZE = 56f
    private const val SHIELD_SIZE = 200
    private const val SHIELD_TEXT_SIZE = 96f
    private const val BLOOD_DROP_SIZE = 44f
    private const val SPARKLE_SIZE = 36f
    private const val PARTICLE_SIZE = 35

    // === УВЕЛИЧЕННЫЕ ДАЛЬНОСТИ ===
    private const val HEAL_RISE_DISTANCE = 250f
    private const val HEAL_SPREAD = 200f
    private const val BLOOD_FALL_DISTANCE = 350f
    private const val BLOOD_SPREAD = 120f
    private const val SPARKLE_RADIUS = 120.0
    private const val DEBUFF_SPREAD = 180f

    fun playDamageAnimation(
        context: Context, container: ViewGroup,
        startX: Float, startY: Float, endX: Float, endY: Float,
        cardType: CardType
    ) {
        val projectile = createProjectile(context, cardType)
        container.addView(projectile)
        projectile.x = startX - PROJECTILE_SIZE / 2
        projectile.y = startY - PROJECTILE_SIZE / 2

        val ax = ObjectAnimator.ofFloat(projectile, "x", startX - PROJECTILE_SIZE / 2, endX - PROJECTILE_SIZE / 2).apply {
            duration = 1200  // было 600
            interpolator = AccelerateDecelerateInterpolator()
        }
        val ay = ObjectAnimator.ofFloat(projectile, "y", startY - PROJECTILE_SIZE / 2, endY - PROJECTILE_SIZE / 2).apply {
            duration = 1200  // было 600
            interpolator = AccelerateInterpolator()
        }
        ax.start(); ay.start()

        projectile.postDelayed({
            ObjectAnimator.ofFloat(projectile, "alpha", 1f, 0f).apply {
                duration = 500  // было 250
                start()
            }
            projectile.postDelayed({ container.removeView(projectile) }, 500)
        }, 1200)
    }

    fun playHealAnimation(context: Context, container: ViewGroup, centerX: Float, centerY: Float) {
        for (i in 0 until 7) {
            val cross = createHealCross(context)
            container.addView(cross)
            val ox = (Math.random() * HEAL_SPREAD - HEAL_SPREAD / 2).toFloat()
            val oy = (Math.random() * HEAL_SPREAD - HEAL_SPREAD / 2).toFloat()
            cross.x = centerX + ox - 20
            cross.y = centerY + oy - 20
            cross.alpha = 0f

            ObjectAnimator.ofFloat(cross, "alpha", 0f, 1f).apply { duration = 500; start() }  // было 250
            ObjectAnimator.ofFloat(cross, "alpha", 1f, 0f).apply { duration = 800; startDelay = 1200; start() }  // было 400/600
            ObjectAnimator.ofFloat(cross, "y", cross.y, cross.y - HEAL_RISE_DISTANCE).apply {
                duration = 2000  // было 1000
                interpolator = DecelerateInterpolator()
                start()
            }
            cross.postDelayed({ container.removeView(cross) }, 2000)
        }
    }

    fun playShieldAnimation(context: Context, container: ViewGroup, centerX: Float, centerY: Float) {
        val shieldContainer = createShieldEffect(context)
        container.addView(shieldContainer)

        // Позиционируем большой контейнер так, чтобы его центр совпал с centerX/centerY
        val containerSize = SHIELD_SIZE * 2
        shieldContainer.x = centerX - containerSize / 2
        shieldContainer.y = centerY - containerSize / 2

        // Анимируем ВНУТРЕННИЙ TextView, а не сам контейнер
        val shieldView = shieldContainer.getChildAt(0)
        shieldView.alpha = 0f

        // Устанавливаем точку масштабирования в центр внутреннего View
        shieldView.pivotX = SHIELD_SIZE / 2f
        shieldView.pivotY = SHIELD_SIZE / 2f

        ObjectAnimator.ofFloat(shieldView, "alpha", 0f, 0.9f).apply { duration = 700; start() }
        ObjectAnimator.ofFloat(shieldView, "scaleX", 0.3f, 1.4f).apply { duration = 800; start() }
        ObjectAnimator.ofFloat(shieldView, "scaleY", 0.3f, 1.4f).apply { duration = 800; start() }
        ObjectAnimator.ofFloat(shieldView, "alpha", 0.9f, 0f).apply { duration = 1000; startDelay = 800; start() }

        shieldContainer.postDelayed({ container.removeView(shieldContainer) }, 1800)
    }

    fun playBleedAnimation(context: Context, container: ViewGroup, centerX: Float, centerY: Float) {
        for (i in 0 until 5) {
            val drop = createBloodDrop(context)
            container.addView(drop)
            drop.x = centerX + (Math.random() * BLOOD_SPREAD - BLOOD_SPREAD / 2).toFloat() - 15
            drop.y = centerY - 15
            drop.alpha = 0f

            ObjectAnimator.ofFloat(drop, "alpha", 0f, 1f).apply { duration = 300; start() }  // было 150
            ObjectAnimator.ofFloat(drop, "y", drop.y, drop.y + BLOOD_FALL_DISTANCE).apply {
                duration = 1600  // было 800
                interpolator = AccelerateInterpolator()
                start()
            }
            ObjectAnimator.ofFloat(drop, "alpha", 1f, 0f).apply { duration = 600; startDelay = 1200; start() }  // было 300/600
            drop.postDelayed({ container.removeView(drop) }, 1800)
        }
    }

    fun playBuffAnimation(context: Context, container: ViewGroup, centerX: Float, centerY: Float) {
        for (i in 0 until 12) {
            val sparkle = createSparkle(context)
            container.addView(sparkle)
            val angle = Math.toRadians((i * 30).toDouble())
            val ox = (Math.cos(angle) * SPARKLE_RADIUS).toFloat()
            val oy = (Math.sin(angle) * SPARKLE_RADIUS).toFloat()
            sparkle.x = centerX - 10
            sparkle.y = centerY - 10
            sparkle.alpha = 0f

            ObjectAnimator.ofFloat(sparkle, "x", centerX - 10, centerX + ox - 10).apply { duration = 1000; start() }  // было 500
            ObjectAnimator.ofFloat(sparkle, "y", centerY - 10, centerY + oy - 10).apply { duration = 1000; start() }  // было 500
            ObjectAnimator.ofFloat(sparkle, "alpha", 0f, 1f).apply { duration = 500; start() }  // было 250
            ObjectAnimator.ofFloat(sparkle, "alpha", 1f, 0f).apply { duration = 600; startDelay = 800; start() }  // было 300/400
            sparkle.postDelayed({ container.removeView(sparkle) }, 1400)
        }
    }

    fun playDebuffAnimation(context: Context, container: ViewGroup, centerX: Float, centerY: Float) {
        for (i in 0 until 10) {
            val particle = createDarkParticle(context)
            container.addView(particle)
            particle.x = centerX + (Math.random() * DEBUFF_SPREAD - DEBUFF_SPREAD / 2).toFloat() - PARTICLE_SIZE / 2
            particle.y = centerY + (Math.random() * DEBUFF_SPREAD - DEBUFF_SPREAD / 2).toFloat() - PARTICLE_SIZE / 2
            particle.alpha = 0f

            ObjectAnimator.ofFloat(particle, "alpha", 0f, 0.8f).apply { duration = 500; start() }  // было 250
            ObjectAnimator.ofFloat(particle, "alpha", 0.8f, 0f).apply { duration = 800; startDelay = 800; start() }  // было 400/400
            ObjectAnimator.ofFloat(particle, "scaleX", 0.5f, 2.0f).apply { duration = 1300; start() }  // было 650
            ObjectAnimator.ofFloat(particle, "scaleY", 0.5f, 2.0f).apply { duration = 1300; start() }  // было 650
            particle.postDelayed({ container.removeView(particle) }, 1600)
        }
    }

    // === Вспомогательные функции ===
    private fun createProjectile(context: Context, cardType: CardType): View {
        val color = when (cardType) {
            CardType.POWER -> 0xFFFF0000.toInt()
            CardType.AGILITY -> 0xFF00FF00.toInt()
            CardType.MAGIC -> 0xFF0000FF.toInt()
        }
        return View(context).apply {
            layoutParams = FrameLayout.LayoutParams(PROJECTILE_SIZE, PROJECTILE_SIZE)
            setBackgroundColor(color); rotation = 45f
        }
    }
    private fun createHealCross(context: Context) = TextView(context).apply {
        text = "✚"; textSize = HEAL_CROSS_SIZE; setTextColor(0xFF00FF00.toInt())
        layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT)
    }
    private fun createShieldEffect(context: Context): FrameLayout {
        val containerSize = SHIELD_SIZE * 2 // 400x400 для запаса при масштабировании

        val container = FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(containerSize, containerSize)
            clipChildren = false
            clipToPadding = false
        }

        val textView = TextView(context).apply {
            text = "🛡️"
            textSize = SHIELD_TEXT_SIZE
            layoutParams = FrameLayout.LayoutParams(SHIELD_SIZE, SHIELD_SIZE).apply {
                gravity = Gravity.CENTER
            }
            gravity = Gravity.CENTER
        }

        container.addView(textView)
        return container
    }
    private fun createBloodDrop(context: Context) = TextView(context).apply {
        text = "💧"; textSize = BLOOD_DROP_SIZE; setTextColor(0xFFFF0000.toInt())
        layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT)
    }
    private fun createSparkle(context: Context) = TextView(context).apply {
        text = "✨"; textSize = SPARKLE_SIZE
        layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT)
    }
    private fun createDarkParticle(context: Context) = View(context).apply {
        layoutParams = FrameLayout.LayoutParams(PARTICLE_SIZE, PARTICLE_SIZE)
        setBackgroundColor(0xAA000000.toInt())
    }
}