package com.myname.trianglerotator

import android.util.Log

object CardInventory {
    private val inventory = mutableListOf<CardInstance>()

    /**
     * Инициализирует стартовую колоду:
     * 4 карты атаки (DMAGE) + 4 карты щита (SHIEL) + 10 случайных = 18 карт.
     */
    fun initializeInventory() {
        inventory.clear()

        val availableCards = CardDatabase.getCardsForCurrentAct()

        // === 4 КАРТЫ АТАКИ (DMAGE) ===
        val attackCards = availableCards.filter { it.effect == CardEffect.DMAGE }
        repeat(4) {
            val card = attackCards.random()
            inventory.add(CardInstance(System.nanoTime() + it, card.id))
        }

        // === 4 КАРТЫ ЩИТА (SHIEL) ===
        val shieldCards = availableCards.filter { it.effect == CardEffect.SHIEL }
        repeat(4) {
            val card = shieldCards.random()
            inventory.add(CardInstance(System.nanoTime() + 100 + it, card.id))
        }

        // === 10 СЛУЧАЙНЫХ КАРТ ===
        repeat(10) {
            val card = availableCards.random()
            inventory.add(CardInstance(System.nanoTime() + 200 + it, card.id))
        }

        Log.d("CardInventory", "🎴 Инвентарь инициализирован: ${inventory.size} карт")
    }

    /**
     * Старый метод — для совместимости.
     */
    fun initializeFromHand() {
        inventory.clear()
        CardHand.getAllCards().forEach { instance ->
            inventory.add(instance)
        }
    }

    fun getAllCards(): List<CardInstance> = inventory.toList()

    /**
     * Добавляет карту по ID (с логированием).
     */
    fun addCard(cardId: String) {
        Log.d("CardInventory", "🛒 Попытка добавить карту: $cardId")
        val card = CardDatabase.getCardById(cardId)
        if (card != null) {
            val instance = CardInstance(InstanceIdGenerator.getNextId(), cardId)
            CardInstanceRegistry.register(instance)
            inventory.add(instance)
            Log.d("CardInventory", "✅ Карта добавлена: ${card.titleText}. Всего карт: ${inventory.size}")
        } else {
            Log.e("CardInventory", "❌ Карта с ID '$cardId' не найдена в базе!")
        }
    }

    /**
     * Добавляет готовый CardInstance (используется в магазине).
     */
    fun addCardInstance(instance: CardInstance) {
        if (!inventory.contains(instance)) {
            inventory.add(instance)
            Log.d("CardInventory", "✅ Instance добавлен: ${instance.instanceId}. Всего: ${inventory.size}")
        }
    }

    /**
     * Добавляет карту как CardInstance (используется в ShopBuyActivity).
     */
    fun addCard(instance: CardInstance) {
        inventory.add(instance)
        Log.d("CardInventory", "✅ Карта добавлена в инвентарь. ID: ${instance.instanceId}. Всего: ${inventory.size}")
    }

    /**
     * Удаляет карту из инвентаря.
     */
    fun removeCard(instanceId: Long) {
        inventory.removeAll { it.instanceId == instanceId }
        CardInstanceRegistry.unregister(instanceId)
        Log.d("CardInventory", "🗑️ Карта удалена: $instanceId. Осталось: ${inventory.size}")
    }
}