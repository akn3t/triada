package com.myname.trianglerotator

import android.util.Log

/**
 * Калькулятор урона.
 * Формула: Урон = Значение карты + Бонус от характеристики персонажа + Баффы
 */
object DamageCalculator {

    data class DamageResult(
        val cardName: String,
        val baseDamage: Int,
        val characterBonus: Int,
        val buffBonus: Int,
        val totalDamage: Int
    )

    fun calculateDamage(
        card: Card,
        character: Character,
        previousCards: List<Card> = emptyList()
    ): DamageResult {
        // 1. Базовый урон = значение карты (от 1 до 10)
        val baseDamage = card.value

        // 2. Бонус от персонажа (зависит от типа карты)
        val characterBonus = getCharacterBonus(card, character)

        // 3. Бафф от предыдущих карт
        val buffBonus = calculateBuffs(previousCards, card)

        val totalDamage = baseDamage + characterBonus + buffBonus

        return DamageResult(
            cardName = card.titleText,
            baseDamage = baseDamage,
            characterBonus = characterBonus,
            buffBonus = buffBonus,
            totalDamage = totalDamage
        )
    }

    private fun getCharacterBonus(card: Card, character: Character): Int {
        return when (card.type) {
            CardType.POWER -> character.strength
            CardType.AGILITY -> character.agility
            CardType.MAGIC -> character.magic
        }
    }

    private fun calculateBuffs(previousCards: List<Card>, currentCard: Card): Int {
        // Пока базовая логика: +1 за каждую предыдущую карту
        return previousCards.size
    }

    fun calculateTotalDamage(
        cards: List<Card>,
        character: Character
    ): List<DamageResult> {
        val results = mutableListOf<DamageResult>()
        val appliedCards = mutableListOf<Card>()

        for (card in cards) {
            val result = calculateDamage(card, character, appliedCards)
            results.add(result)
            appliedCards.add(card)
            Log.d("DamageCalc", "${card.titleText}: base=${result.baseDamage}, char=${result.characterBonus}, buff=${result.buffBonus}, total=${result.totalDamage}")
        }

        val total = results.sumOf { it.totalDamage }
        Log.d("DamageCalc", "=== ОБЩИЙ УРОН: $total ===")
        return results
    }
}