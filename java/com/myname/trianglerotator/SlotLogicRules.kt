package com.myname.trianglerotator

/**
 * ЛОГИЧЕСКИЕ ПРАВИЛА: какое направление эффекта принимает каждый слот.
 *
 * Формат: getLogicDirection(slotId, triangleState)
 *
 * slotId и triangleState — такие же как в SlotVisualRules.
 *
 * Возвращаемое значение (EffectDirection):
 *   - EffectDirection.UP    = принимает карты "На врага" (урон, дебаффы)
 *   - EffectDirection.DOWN  = принимает карты "На себя" (лечение, щиты, баффы)
 *   - EffectDirection.BOTH  = принимает карты "На обоих" (обмен HP, жертва)
 */
object SlotLogicRules {

    /**
     * ⚙️ НАСТРОЙ ЭТУ МАТРИЦУ ПОД СЕБЯ!
     *
     * Заполни таблицу: для каждого слота и каждого состояния укажи
     * какое направление эффекта он принимает.
     *
     * Пример заполнения:
     * R.id.slotTop -> when (triangleState) {
     *     1 -> EffectDirection.UP     // В состоянии 1 верхний слот = "На врага"
     *     2 -> EffectDirection.DOWN   // В состоянии 2 верхний слот = "На себя"
     *     3 -> EffectDirection.BOTH   // В состоянии 3 верхний слот = "На обоих"
     *     4 -> EffectDirection.UP     // В состоянии 4 верхний слот = "На врага"
     *     else -> EffectDirection.DOWN
     * }
     */
    fun getLogicDirection(slotId: Int, triangleState: Int): EffectDirection {
        return when (slotId) {
            R.id.slotTop -> when (triangleState) {
                1 -> EffectDirection.UP      // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                2 -> EffectDirection.BOTH    // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                3 -> EffectDirection.DOWN    // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                4 -> EffectDirection.BOTH      // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                else -> EffectDirection.DOWN
            }
            R.id.slotRight -> when (triangleState) {
                1 -> EffectDirection.DOWN    // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                2 -> EffectDirection.DOWN      // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                3 -> EffectDirection.UP    // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                4 -> EffectDirection.UP    // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                else -> EffectDirection.DOWN
            }
            R.id.slotLeft -> when (triangleState) {
                1 -> EffectDirection.DOWN    // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                2 -> EffectDirection.UP    // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                3 -> EffectDirection.UP      // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                4 -> EffectDirection.DOWN    // ← ЗАМЕНИ НА НУЖНОЕ НАПРАВЛЕНИЕ
                else -> EffectDirection.DOWN
            }
            else -> EffectDirection.DOWN
        }
    }

    /**
     * Проверяет, можно ли положить карту в слот в текущем состоянии треугольника.
     */
    /**
     * Проверяет, можно ли положить карту в слот в текущем состоянии треугольника.
     *
     * Логика: СТРОГОЕ СООТВЕТСТВИЕ
     * - Карта UP идёт только в слот UP
     * - Карта DOWN идёт только в слот DOWN
     * - Карта BOTH идёт только в слот BOTH
     */
    fun canPlaceCardInSlot(card: Card, slotId: Int, triangleState: Int): Boolean {
        val slotDirection = getLogicDirection(slotId, triangleState)
        val cardDirection = card.effect.direction

        // Строгое соответствие: направления должны полностью совпадать
        return cardDirection == slotDirection
    }
}