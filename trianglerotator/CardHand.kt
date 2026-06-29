package com.myname.trianglerotator

import android.util.Log


/**
 * Рука игрока в бою.
 * Карты берутся из CardInventory (склада), а не генерируются заново.
 */
object CardHand {
    private val hand = mutableListOf<CardInstance>()

    /**
     * Инициализирует руку в начале боя.
     * Берёт 6 случайных карт из инвентаря.
     */
    /**
     * Инициализирует руку в начале боя.
     * Берёт 6 случайных карт из инвентаря.
     */
    fun initializeHand() {
        hand.clear()
        // Берём 6 случайных карт из ВСЕГО инвентаря (без фильтра по акту)
        val inventory = CardInventory.getAllCards()

        if (inventory.isEmpty()) {
            // Fallback на случай пустого инвентаря
            val availableCards = CardDatabase.getCardsForCurrentAct()
            repeat(6) {
                val card = availableCards.random()
                hand.add(CardInstance(System.nanoTime() + it, card.id))
            }
        } else {
            val shuffled = inventory.shuffled()
            val count = minOf(6, shuffled.size)
            for (i in 0 until count) {
                hand.add(shuffled[i])
            }
        }
    }

    /**
     * Полностью перемешивает руку:
     * 1. Очищает текущие карты
     * 2. Берёт 6 новых случайных карт из инвентаря
     *
     * Карты НЕ удаляются из инвентаря — они просто возвращаются в общий пул.
     */
    fun drawCards() {
        hand.clear()
        val inventory = CardInventory.getAllCards()

        Log.d("CardHand", "🎴 drawCards() вызван. Карт в инвентаре: ${inventory.size}")

        if (inventory.isEmpty()) {
            val availableCards = CardDatabase.getCardsForCurrentAct()
            repeat(6) {
                val card = availableCards.random()
                hand.add(CardInstance(System.nanoTime() + it, card.id))
            }
            Log.d("CardHand", "⚠️ Инвентарь пуст, сгенерированы временные карты")
        } else {
            // === ИСПРАВЛЕНИЕ: используем Default вместо ручного seed ===
            val shuffled = inventory.shuffled(kotlin.random.Random.Default)
            val count = minOf(6, shuffled.size)

            for (i in 0 until count) {
                hand.add(shuffled[i])
            }

            Log.d("CardHand", "✅ Набрано $count карт: ${shuffled.take(count).map { it.getCard()?.titleText }}")
        }
    }

    /**
     * Добавляет карту в руку (используется при возврате из слота).
     */
    fun addCard(instance: CardInstance) {
        if (!hand.any { it.instanceId == instance.instanceId }) {
            hand.add(instance)
        }
    }

    /**
     * Удаляет карту из руки (используется при помещении в слот).
     */
    fun removeCard(instanceId: Long) {
        hand.removeAll { it.instanceId == instanceId }
    }

    /**
     * Возвращает все карты в руке.
     */
    fun getAllCards(): List<CardInstance> = hand.toList()

    /**
     * Полностью очищает руку.
     */
    fun clear() {
        hand.clear()
    }
}