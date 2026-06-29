package com.myname.trianglerotator

/**
 * Тип эффекта, который может оказывать карта.
 */
enum class CardEffectType {
    DAMAGE,      // Наносит урон
    HEAL,        // Лечит
    SHIELD,      // Даёт щит
    STAT_BOOST,  // Усиливает характеристики
    STAT_DEBUFF  // Ослабляет характеристики

}