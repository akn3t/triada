package com.myname.trianglerotator

import kotlin.random.Random

/**
 * Намерение врага на текущий раунд.
 * Определяет его поведение и визуализируется через треугольник.
 */
enum class EnemyIntent(
    val displayName: String,
    val icon: String,
    val rotation: Float  // Угол поворота треугольника врага
) {
    /** Атака: 2 вершины направлены К игроку */
    ATTACK("Атака", "🗡️", 180f),

    /** Защита: 2 вершины направлены ОТ игрока */
    DEFEND("Защита", "🛡️", 0f),

    /** Баланс: боковое положение */
    BALANCED("Баланс", "⚖️", 90f)
}

/**
 * Типы врагов с разными весами намерений.
 */
enum class EnemyIntentProfile(
    val attackWeight: Int,
    val defendWeight: Int,
    val balancedWeight: Int
) {
    /** Агрессор: предпочитает атаковать (60%) */
    AGGRESSIVE(60, 15, 25),

    /** Танк: предпочитает защищаться (60%) */
    DEFENSIVE(15, 60, 25),

    /** Сбалансированный: равновероятно */
    BALANCED(34, 33, 33)
}

/**
 * Генерирует намерение врага на основе его профиля.
 */
fun rollEnemyIntent(profile: EnemyIntentProfile): EnemyIntent {
    val total = profile.attackWeight + profile.defendWeight + profile.balancedWeight
    val roll = Random.nextInt(total)

    return when {
        roll < profile.attackWeight -> EnemyIntent.ATTACK
        roll < profile.attackWeight + profile.defendWeight -> EnemyIntent.DEFEND
        else -> EnemyIntent.BALANCED
    }
}