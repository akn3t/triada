package com.myname.trianglerotator

/**
 * Состояние боя (HP, щиты, баффы и т.д.).
 */
data class BattleState(
    val playerHp: Int,
    val enemyHp: Int,
    val playerShield: Int,
    val enemyShield: Int,
    val playerStatModifiers: StatModifiers,
    val enemyStatModifiers: StatModifiers,
    val currentBuffs: List<CardBuff>
)

/**
 * Модификаторы характеристик.
 */
data class StatModifiers(
    val strength: Int = 0,
    val agility: Int = 0,
    val magic: Int = 0
)

/**
 * Бафф от карты.
 */
data class CardBuff(
    val sourceCardId: Int,
    val effectType: CardEffectType,
    val value: Int,
    val duration: Int,
    val target: BuffTarget
)

/**
 * Цель баффа.
 */
enum class BuffTarget {
    PLAYER,
    ENEMY
}