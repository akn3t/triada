package com.myname.trianglerotator

/**
 * Вид карты (определяет её стихию/характеристику).
 */
enum class CardType(val code: String, val displayName: String) {
    POWER("pow", "Сила"),
    AGILITY("agi", "Ловкость"),
    MAGIC("mag", "Магия");

    companion object {
        fun fromCode(code: String): CardType? = values().find { it.code == code }
    }
}