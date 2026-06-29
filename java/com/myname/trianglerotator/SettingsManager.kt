package com.myname.trianglerotator

import android.content.Context

object SettingsManager {
    private const val PREFS_NAME = "triangle_rotator_prefs"
    private const val PREF_ROTATION_SPEED = "rotation_speed"
    private const val PREF_SLOT_VISIBLE = "slot_visible"
    private const val PREF_BACKGROUND_DIM = "background_dim"

    fun getRotationSpeed(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(PREF_ROTATION_SPEED, 500)
    }

    fun setRotationSpeed(context: Context, value: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(PREF_ROTATION_SPEED, value).apply()
    }

    fun isSlotVisible(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(PREF_SLOT_VISIBLE, true)
    }

    fun setSlotVisible(context: Context, value: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_SLOT_VISIBLE, value).apply()
    }

    /**
     * Возвращает уровень затемнения фона (0-255).
     * 0 = без затемнения, 255 = полностью чёрный.
     * По умолчанию 128 (50% затемнения).
     */
    fun getBackgroundDim(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(PREF_BACKGROUND_DIM, 128)
    }

    /**
     * Устанавливает уровень затемнения фона (0-255).
     */
    fun setBackgroundDim(context: Context, value: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(PREF_BACKGROUND_DIM, value.coerceIn(0, 255)).apply()
    }
}