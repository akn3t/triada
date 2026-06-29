package com.myname.trianglerotator

/**
 * Карта новой структуры.
 *
 * Формат ID: XXX_YYYYY_ZZZ
 * - XXX: вид карты (pow/agi/mag)
 * - YYYYY: 5-буквенный код эффекта
 * - ZZZ: номер значения (с ведущими нулями)
 *
 * Пример: pow_DMAGE_005 — силовая карта урона со значением 5
 */
data class Card(
    val id: String,
    val titleText: String,
    val descriptionText: String,
    val type: CardType,
    val value: Int,
    val effect: CardEffect, // ← ЗДЕСЬ ОБЯЗАТЕЛЬНО ДОЛЖНА БЫТЬ ЗАПЯТАЯ!
    val isLegendary: Boolean = false
){
    /**
     * Цель эффекта — определяет в какие слоты можно класть карту.
     */
    val target: EffectTarget get() = effect.target

    /**
     * Проверяет, можно ли положить карту в слот с заданной целью.
     */
    fun canBePlacedIn(slotTarget: EffectTarget): Boolean {
        return target == slotTarget || target == EffectTarget.BOTH || slotTarget == EffectTarget.BOTH
    }

    /**
     * Генерирует ID по формуле: XXX_YYYYY_ZZZ
     */
    companion object {
        fun generateId(type: CardType, effect: CardEffect, value: Int): String {
            val typeCode = type.code                          // 3 буквы
            val effectCode = effect.code.take(5).uppercase()  // 5 букв (обрезаем до 5)
            val valueCode = CardValueRange.formatForId(value) // 3 цифры
            return "${typeCode}_${effectCode}_$valueCode"
        }
    }

    /**
     * Стоимость карты = её эффективность × 5 золотых.
     */
    fun Card.getCost(): Int = this.value * 5
}