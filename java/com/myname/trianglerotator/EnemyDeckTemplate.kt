package com.myname.trianglerotator

/**
 * Шаблон карты врага (фиксированный эффект, случайные значение и тип)
 */
data class EnemyCardTemplate(
    val effect: CardEffect,
    val minValue: Int,
    val maxValue: Int,
    val description: String
)

/**
 * Шаблоны колод для каждого типа врага
 */
object EnemyDeckTemplates {

    /**
     * Возвращает шаблон колоды для указанного типа врага
     */
    fun getDeckTemplate(enemyType: EnemyType): List<EnemyCardTemplate> {
        return when (enemyType) {
            EnemyType.MEDIC -> getMedicDeck()
            EnemyType.MIRROR -> getMirrorDeck()
            EnemyType.AGGRESSOR -> getAggressorDeck()
            EnemyType.TANK -> getTankDeck()
            EnemyType.CONTROLLER -> getControllerDeck()
        }
    }

    /**
     * МЕДИК: лечение, защита, регенерация
     */
    private fun getMedicDeck(): List<EnemyCardTemplate> = listOf(
        // Лечение (6 карт)
        EnemyCardTemplate(CardEffect.HEALI, 8, 15, "Лечит себя"),
        EnemyCardTemplate(CardEffect.HEALI, 10, 18, "Лечит себя"),
        EnemyCardTemplate(CardEffect.HEALI, 12, 20, "Сильное лечение"),
        EnemyCardTemplate(CardEffect.HEALI, 6, 12, "Лечит себя"),
        EnemyCardTemplate(CardEffect.HEALI, 8, 14, "Лечит себя"),
        EnemyCardTemplate(CardEffect.HEALI, 10, 16, "Лечит себя"),

        // Регенерация (4 карты)
        EnemyCardTemplate(CardEffect.REGEN, 3, 6, "Регенерация"),
        EnemyCardTemplate(CardEffect.REGEN, 4, 7, "Регенерация"),
        EnemyCardTemplate(CardEffect.REGEN, 5, 8, "Сильная регенерация"),
        EnemyCardTemplate(CardEffect.REGEN, 3, 5, "Регенерация"),

        // Щиты (4 карты)
        EnemyCardTemplate(CardEffect.SHIEL, 10, 20, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 12, 22, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 8, 16, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 10, 18, "Щит"),

        // Баффы лечения (3 карты)
        EnemyCardTemplate(CardEffect.HEABF, 5, 10, "Усиление лечения"),
        EnemyCardTemplate(CardEffect.HEABF, 6, 12, "Усиление лечения"),
        EnemyCardTemplate(CardEffect.HEABF, 8, 15, "Сильное усиление"),

        // Урон (3 карты)
        EnemyCardTemplate(CardEffect.DMAGE, 5, 10, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 6, 12, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 8, 15, "Урон")
    )

    /**
     * ДВОЙНИК: обмен HP, зеркальные эффекты
     */
    private fun getMirrorDeck(): List<EnemyCardTemplate> = listOf(
        // Обмен HP (4 карты)
        EnemyCardTemplate(CardEffect.SWAPH, 1, 1, "Обмен здоровьем"),
        EnemyCardTemplate(CardEffect.SWAPH, 1, 1, "Обмен здоровьем"),
        EnemyCardTemplate(CardEffect.SWAPH, 1, 1, "Обмен здоровьем"),
        EnemyCardTemplate(CardEffect.SWAPH, 1, 1, "Обмен здоровьем"),

        // Жертва (3 карты)
        EnemyCardTemplate(CardEffect.SACRF, 10, 20, "Жертва"),
        EnemyCardTemplate(CardEffect.SACRF, 12, 25, "Жертва"),
        EnemyCardTemplate(CardEffect.SACRF, 15, 30, "Большая жертва"),

        // Урон всем (3 карты)
        EnemyCardTemplate(CardEffect.DMAGA, 5, 10, "Урон всем"),
        EnemyCardTemplate(CardEffect.DMAGA, 6, 12, "Урон всем"),
        EnemyCardTemplate(CardEffect.DMAGA, 8, 15, "Урон всем"),

        // Лечение всем (3 карты)
        EnemyCardTemplate(CardEffect.HEALA, 5, 10, "Лечение всем"),
        EnemyCardTemplate(CardEffect.HEALA, 6, 12, "Лечение всем"),
        EnemyCardTemplate(CardEffect.HEALA, 8, 15, "Лечение всем"),

        // Обмен золота (3 карты)
        EnemyCardTemplate(CardEffect.GOLDX, 5, 10, "Обмен золота"),
        EnemyCardTemplate(CardEffect.GOLDX, 6, 12, "Обмен золота"),
        EnemyCardTemplate(CardEffect.GOLDX, 8, 15, "Обмен золота"),

        // Обычный урон (4 карты)
        EnemyCardTemplate(CardEffect.DMAGE, 8, 15, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 10, 18, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 12, 20, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 6, 12, "Урон")
    )

    /**
     * АГРЕССОР: высокий урон, кровотечение, пробой
     */
    private fun getAggressorDeck(): List<EnemyCardTemplate> = listOf(
        // Урон (8 карт)
        EnemyCardTemplate(CardEffect.DMAGE, 12, 25, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 15, 30, "Сильный урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 10, 20, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 12, 22, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 14, 28, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 8, 16, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 10, 18, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 12, 24, "Урон"),

        // Кровотечение (4 карты)
        EnemyCardTemplate(CardEffect.BLEED, 5, 10, "Кровотечение"),
        EnemyCardTemplate(CardEffect.BLEED, 6, 12, "Кровотечение"),
        EnemyCardTemplate(CardEffect.BLEED, 8, 15, "Сильное кровотечение"),
        EnemyCardTemplate(CardEffect.BLEED, 7, 14, "Кровотечение"),

        // Пробой щита (3 карты)
        EnemyCardTemplate(CardEffect.PIERCE, 10, 20, "Пробой"),
        EnemyCardTemplate(CardEffect.PIERCE, 12, 25, "Пробой"),
        EnemyCardTemplate(CardEffect.PIERCE, 15, 30, "Сильный пробой"),

        // Дебаффы защиты (3 карты)
        EnemyCardTemplate(CardEffect.STRDB, 5, 10, "Ослабление силы"),
        EnemyCardTemplate(CardEffect.AGIDB, 5, 10, "Ослабление ловкости"),
        EnemyCardTemplate(CardEffect.MAGDB, 5, 10, "Ослабление магии"),

        // Запрет лечения (2 карты)
        EnemyCardTemplate(CardEffect.NOHL, 2, 3, "Запрет лечения"),
        EnemyCardTemplate(CardEffect.NOHL, 2, 4, "Запрет лечения")
    )

    /**
     * ТАНК: щиты, защита, шипы, регенерация
     */
    private fun getTankDeck(): List<EnemyCardTemplate> = listOf(
        // Щиты (8 карт)
        EnemyCardTemplate(CardEffect.SHIEL, 15, 30, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 20, 40, "Большой щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 12, 25, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 18, 35, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 10, 20, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 15, 28, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 20, 38, "Большой щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 12, 22, "Щит"),

        // Защита (4 карты)
        EnemyCardTemplate(CardEffect.GUARD, 10, 20, "Защита"),
        EnemyCardTemplate(CardEffect.GUARD, 12, 25, "Защита"),
        EnemyCardTemplate(CardEffect.GUARD, 15, 30, "Сильная защита"),
        EnemyCardTemplate(CardEffect.GUARD, 8, 16, "Защита"),

        // Шипы (3 карты)
        EnemyCardTemplate(CardEffect.THORN, 8, 15, "Шипы"),
        EnemyCardTemplate(CardEffect.THORN, 10, 20, "Шипы"),
        EnemyCardTemplate(CardEffect.THORN, 12, 25, "Сильные шипы"),

        // Регенерация (3 карты)
        EnemyCardTemplate(CardEffect.REGEN, 5, 10, "Регенерация"),
        EnemyCardTemplate(CardEffect.REGEN, 6, 12, "Регенерация"),
        EnemyCardTemplate(CardEffect.REGEN, 8, 15, "Сильная регенерация"),

        // Щит из золота (2 карты)
        EnemyCardTemplate(CardEffect.GOLDS, 10, 20, "Золотой щит"),
        EnemyCardTemplate(CardEffect.GOLDS, 12, 25, "Золотой щит")
    )

    /**
     * КОНТРОЛЛЕР: дебаффы, запрет лечения, ослабления
     */
    private fun getControllerDeck(): List<EnemyCardTemplate> = listOf(
        // Дебаффы характеристик (6 карт)
        EnemyCardTemplate(CardEffect.STRDB, 8, 15, "Ослабление силы"),
        EnemyCardTemplate(CardEffect.STRDB, 10, 18, "Ослабление силы"),
        EnemyCardTemplate(CardEffect.AGIDB, 8, 15, "Ослабление ловкости"),
        EnemyCardTemplate(CardEffect.AGIDB, 10, 18, "Ослабление ловкости"),
        EnemyCardTemplate(CardEffect.MAGDB, 8, 15, "Ослабление магии"),
        EnemyCardTemplate(CardEffect.MAGDB, 10, 18, "Ослабление магии"),

        // Запрет лечения (4 карты)
        EnemyCardTemplate(CardEffect.NOHL, 3, 5, "Запрет лечения"),
        EnemyCardTemplate(CardEffect.NOHL, 4, 6, "Запрет лечения"),
        EnemyCardTemplate(CardEffect.NOHL, 3, 5, "Запрет лечения"),
        EnemyCardTemplate(CardEffect.NOHL, 5, 7, "Долгий запрет"),

        // Кровотечение (3 карты)
        EnemyCardTemplate(CardEffect.BLEED, 6, 12, "Кровотечение"),
        EnemyCardTemplate(CardEffect.BLEED, 8, 15, "Кровотечение"),
        EnemyCardTemplate(CardEffect.BLEED, 10, 18, "Сильное кровотечение"),

        // Урон (4 карты)
        EnemyCardTemplate(CardEffect.DMAGE, 8, 15, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 10, 18, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 12, 20, "Урон"),
        EnemyCardTemplate(CardEffect.DMAGE, 6, 12, "Урон"),

        // Щиты (3 карты)
        EnemyCardTemplate(CardEffect.SHIEL, 10, 20, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 12, 22, "Щит"),
        EnemyCardTemplate(CardEffect.SHIEL, 8, 16, "Щит")
    )
}