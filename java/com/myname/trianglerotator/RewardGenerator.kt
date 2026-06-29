package com.myname.trianglerotator

import kotlin.random.Random

/**
 * Генерирует награды за победу над врагами.
 */
object RewardGenerator {

    data class Reward(
        val gold: Int,
        val cards: List<Card>,
        val canChoose: Boolean,  // true = игрок выбирает 1 из нескольких, false = все карты автоматически
        val healToFull: Boolean = false,
        val bossCard: Boolean = false
    )

    /**
     * Генерирует награду в зависимости от типа врага.
     */
    fun generateReward(enemyType: MapNodeType, currentFloor: Int): Reward {
        return when (enemyType) {
            MapNodeType.NORMAL_ENEMY -> {
                val gold = (currentFloor * 1.5).toInt().coerceAtLeast(5)
                val card = generateRandomCard(CardValueRange.getCurrentRange())
                Reward(
                    gold = gold,
                    cards = listOf(card),
                    canChoose = false,
                    healToFull = false
                )
            }
            MapNodeType.ELITE_ENEMY -> {
                val gold = currentFloor * 2
                // Карты из диапазона следующего этапа (сложнее)
                val nextRange = getNextRange()
                val cards = (1..3).map { generateRandomCard(nextRange) }
                Reward(
                    gold = gold,
                    cards = cards,
                    canChoose = true,  // Игрок выбирает 1 из 3
                    healToFull = false
                )
            }
            MapNodeType.BOSS -> {
                val gold = currentFloor * 3
                val legendaryCard = LegendaryCards.getCardForAct(MapProgress.currentAct)

                Reward(
                    gold = gold,
                    cards = listOf(legendaryCard),
                    canChoose = false,
                    healToFull = true,
                    bossCard = true
                )
            }
            else -> {
                // Для других типов (магазин, отдых, событие) награды не генерируем
                Reward(gold = 0, cards = emptyList(), canChoose = false)
            }
        }
    }

    /**
     * Генерирует случайную карту с указанным диапазоном значений.
     */
    private fun generateRandomCard(range: Pair<Int, Int>): Card {
        val (min, max) = range
        val value = Random.nextInt(min, max + 1)

        // Берём случайную карту из базы с таким значением (или ближайшим)
        val allCards = CardDatabase.allCards
        val matchingCards = allCards.filter { it.value == value }

        return if (matchingCards.isNotEmpty()) {
            matchingCards.random()
        } else {
            // Если точного совпадения нет, берём любую случайную и меняем value
            val baseCard = allCards.random()
            baseCard.copy(value = value)
        }
    }

    /**
     * Возвращает диапазон значений для следующего этапа.
     */
    private fun getNextRange(): Pair<Int, Int> {
        val currentAct = MapProgress.currentAct
        return when (currentAct) {
            1 -> Pair(5, 10)   // Акт 2: MOM
            2 -> Pair(8, 15)   // Акт 3: SELF
            3 -> Pair(10, 20)  // После SELF (если будет 4 акт)
            else -> Pair(8, 15)
        }
    }
}