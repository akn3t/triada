package com.myname.trianglerotator

import kotlin.random.Random

object EnemyDeckGenerator {

    fun generateDeck(enemyType: EnemyType): List<Card> {
        return when (enemyType) {
            EnemyType.MEDIC -> generateMedicDeck()
            EnemyType.MIRROR -> generateMirrorDeck()
            EnemyType.AGGRESSOR -> generateAggressorDeck()
            EnemyType.TANK -> generateTankDeck()
            EnemyType.CONTROLLER -> generateControllerDeck()
        }
    }

    // === МЕДИК: лечение, регенерация, защита ===
    private fun generateMedicDeck(): List<Card> {
        val cards = mutableListOf<Card>()
        repeat(8) { cards.add(createCard(CardEffect.HEALI, 15, 25, "Лечение")) }
        repeat(5) { cards.add(createCard(CardEffect.REGEN, 5, 8, "Регенерация")) }
        repeat(4) { cards.add(createCard(CardEffect.SHIEL, 10, 15, "Щит")) }
        repeat(3) { cards.add(createCard(CardEffect.HEABF, 5, 10, "Усиление лечения")) }
        return cards.shuffled()
    }

    // === ДВОЙНИК: обмен HP, зеркальные эффекты ===
    private fun generateMirrorDeck(): List<Card> {
        val cards = mutableListOf<Card>()
        repeat(6) { cards.add(createCard(CardEffect.SWAPH, 0, 0, "Обмен HP")) }
        repeat(5) { cards.add(createCard(CardEffect.DMAGE, 8, 15, "Урон")) }
        repeat(5) { cards.add(createCard(CardEffect.SHIEL, 8, 15, "Щит")) }
        repeat(4) { cards.add(createCard(CardEffect.HEALI, 8, 15, "Лечение")) }
        return cards.shuffled()
    }

    // === АГРЕССОР: высокий урон, кровотечение, пробой ===
    private fun generateAggressorDeck(): List<Card> {
        val cards = mutableListOf<Card>()
        repeat(8) { cards.add(createCard(CardEffect.DMAGE, 15, 25, "Урон")) }
        repeat(5) { cards.add(createCard(CardEffect.BLEED, 5, 10, "Кровотечение")) }
        repeat(4) { cards.add(createCard(CardEffect.PIERCE, 10, 20, "Пробой щита")) }
        repeat(3) { cards.add(createCard(CardEffect.ATKBF, 5, 10, "Усиление атаки")) }
        return cards.shuffled()
    }

    // === ТАНК: щиты, защита, шипы ===
    private fun generateTankDeck(): List<Card> {
        val cards = mutableListOf<Card>()
        repeat(10) { cards.add(createCard(CardEffect.SHIEL, 15, 30, "Щит")) }
        repeat(5) { cards.add(createCard(CardEffect.GUARD, 5, 10, "Защита")) }
        repeat(3) { cards.add(createCard(CardEffect.THORN, 5, 10, "Шипы")) }
        repeat(2) { cards.add(createCard(CardEffect.DMAGE, 5, 10, "Урон")) }
        return cards.shuffled()
    }

    // === КОНТРОЛЛЕР: дебаффы, запрет лечения ===
    private fun generateControllerDeck(): List<Card> {
        val cards = mutableListOf<Card>()
        repeat(5) { cards.add(createCard(CardEffect.STRDB, 5, 10, "Ослабление силы")) }
        repeat(5) { cards.add(createCard(CardEffect.AGIDB, 5, 10, "Ослабление ловкости")) }
        repeat(4) { cards.add(createCard(CardEffect.MAGDB, 5, 10, "Ослабление магии")) }
        repeat(4) { cards.add(createCard(CardEffect.NOHL, 2, 3, "Запрет лечения")) }
        repeat(2) { cards.add(createCard(CardEffect.DMAGE, 5, 10, "Урон")) }
        return cards.shuffled()
    }

    private fun createCard(effect: CardEffect, minValue: Int, maxValue: Int, description: String): Card {
        val value = if (minValue == maxValue) minValue else Random.nextInt(minValue, maxValue + 1)
        val type = CardType.values().random()
        val id = "enemy_${effect.code}_${Random.nextInt(1000)}"

        return Card(
            id = id,
            type = type,
            value = value,
            effect = effect,
            titleText = "$description $value",
            descriptionText = description
        )
    }
}