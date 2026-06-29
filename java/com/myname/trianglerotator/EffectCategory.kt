package com.myname.trianglerotator

/**
 * Категория эффекта карты.
 */
enum class EffectCategory(val symbol: String, val displayName: String) {
    BUFF("⬆", "Бафф"),
    DEBUFF("⬇", "Дебафф"),
    NEUTRAL("", "Нейтральный")
}