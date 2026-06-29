package com.myname.trianglerotator

/**
 * Экземпляр карты в руке/колоде игрока.
 * Один Card может иметь несколько CardInstance (с разными instanceId).
 */
data class CardInstance(
    val instanceId: Long,     // Уникальный ID экземпляра (id_koloda)
    val cardId: String        // ID карты из CardDatabase (pow_DMAGE_005)
) {
    /**
     * Получает Card из базы данных.
     */
    fun getCard(): Card? = CardDatabase.getCardById(cardId)
}