package com.myname.trianglerotator

import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import androidx.core.content.ContextCompat

/**
 * Список фонов для боёв с поддержкой затемнения.
 */
object BattleBackgrounds {

    // === СПИСОК ФОНОВ (ДОБАВЛЯЙ СЮДА НОВЫЕ) ===
    private val backgrounds = intArrayOf(
        R.drawable.bg1,   // ← Замени на реальные имена твоих файлов
        R.drawable.bg2,   // ← Замени на реальные имена твоих файлов
        R.drawable.bg3,
        R.drawable.bg4,
        R.drawable.bg5,
        R.drawable.bg6,
        R.drawable.bg7,
        R.drawable.bg8,
        R.drawable.bg9,
        R.drawable.bg10,
        R.drawable.bg11,
        R.drawable.bg12,
        R.drawable.bg13,
        R.drawable.bg14,
        R.drawable.bg15,
        R.drawable.bg16,
        R.drawable.bg17,
        R.drawable.bg18,
        R.drawable.bg19,
        R.drawable.bg20,
        R.drawable.bg21,
        R.drawable.bg22,
        R.drawable.bg23,
        R.drawable.bg24,
        R.drawable.bg25,
        R.drawable.bg26,
        R.drawable.bg27,
        R.drawable.bg28,
        R.drawable.bg29,
        R.drawable.bg30,
        R.drawable.bg31,
        R.drawable.bg32,
        R.drawable.bg33,
        R.drawable.bg34,
        R.drawable.bg35


        )


    /**
     * Возвращает случайный фон с наложенным затемнением из настроек.
     */
    /**
     * Возвращает указанный фон с наложенным затемнением из настроек.
     * Используется при возврате в бой, чтобы не выбирать новый случайный фон.
     */
    fun getWithDim(context: Context, bgResId: Int): Drawable {
        val bgDrawable = ContextCompat.getDrawable(context, bgResId)
        val dimAlpha = SettingsManager.getBackgroundDim(context)

        return if (bgDrawable != null && dimAlpha > 0) {
            val dimDrawable = ColorDrawable(0xFF000000.toInt()).apply {
                alpha = dimAlpha
            }
            LayerDrawable(arrayOf(bgDrawable, dimDrawable))
        } else if (bgDrawable != null) {
            bgDrawable
        } else {
            ColorDrawable(0xFF1a1a2e.toInt())
        }
    }

    /**
     * Просто возвращает ID случайного фона (для совместимости).
     */
    fun getRandom(): Int = backgrounds.random()
}