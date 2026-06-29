package com.myname.trianglerotator

/**
 * Уровни сложности игры.
 *
 * @param displayName Отображаемое название
 * @param description Краткое описание
 * @param startGold Стартовое золото
 * @param enemyHpMult Множитель HP для обычных врагов
 * @param bossHpMult Множитель HP для боссов
 * @param enemyCardMult Множитель силы карт врагов
 * @param bossCardMult Множитель силы карт боссов
 */
enum class Difficulty(
    val displayName: String,
    val description: String,
    val startGold: Int,
    val enemyHpMult: Float,
    val bossHpMult: Float,
    val enemyCardMult: Float,
    val bossCardMult: Float
) {
    EASY(
        "папочка можно мне поиграть?",
        "Много золота. Слабые враги. Для самых маленьких.",
        200, 0.5f, 0.5f, 0.5f, 0.5f
    ),
    NORMAL(
        "нармална",
        "Стандартный баланс. Как задумано.",
        100, 1.0f, 1.0f, 1.0f, 1.0f
    ),
    HARD(
        "шмэрть",
        "Без золота. Сильные враги. Боссы беспощадны.",
        0, 1.5f, 1.5f, 1.0f, 2.0f
    )
}