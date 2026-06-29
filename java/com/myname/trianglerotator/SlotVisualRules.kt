package com.myname.trianglerotator

object SlotVisualRules {

    /**
     * ⚙️ НАСТРОЙ ЭТУ МАТРИЦУ ПОД СЕБЯ!
     * 
     * Для каждого слота и состояния треугольника укажи:
     * - drawableRes: R.drawable.ic_arrow_up / ic_arrow_down / ic_arrow_both
     * - rotation: угол 0-360
     * - compensateRotation: должна ли стрелка компенсировать поворот треугольника
     */
    fun getVisualConfig(slotId: Int, triangleState: Int): ArrowVisualConfig {
        return when (slotId) {
            R.id.slotTop -> when (triangleState) {
                1 -> ArrowVisualConfig(R.drawable.ic_arrow_up, 0f, false)
                2 -> ArrowVisualConfig(R.drawable.ic_arrow_both, 90f, false)
                3 -> ArrowVisualConfig(R.drawable.ic_arrow_up, 0f, false)
                4 -> ArrowVisualConfig(R.drawable.ic_arrow_both, 90f, false)
                else -> ArrowVisualConfig(R.drawable.ic_arrow_up, 0f, false)
            }
            R.id.slotRight -> when (triangleState) {
                1 -> ArrowVisualConfig(R.drawable.ic_arrow_down, 0f, false)
                2 -> ArrowVisualConfig(R.drawable.ic_arrow_up, 90f, false)
                3 -> ArrowVisualConfig(R.drawable.ic_arrow_down, 0f, false)
                4 -> ArrowVisualConfig(R.drawable.ic_arrow_up, 90f, false)
                else -> ArrowVisualConfig(R.drawable.ic_arrow_up, 0f, false)
            }
            R.id.slotLeft -> when (triangleState) {
                1 -> ArrowVisualConfig(R.drawable.ic_arrow_down, 0f, false)
                2 -> ArrowVisualConfig(R.drawable.ic_arrow_down, 90f, false)
                3 -> ArrowVisualConfig(R.drawable.ic_arrow_down, 0f, false)
                4 -> ArrowVisualConfig(R.drawable.ic_arrow_down, 90f, false)
                else -> ArrowVisualConfig(R.drawable.ic_arrow_up, 90f, false)
            }
            else -> ArrowVisualConfig(R.drawable.ic_arrow_up, 0f, false)
        }
    }

    /**
     * Для обратной совместимости (возвращает строку-символ)
     */
    fun getVisualArrow(slotId: Int, triangleState: Int): String {
        return when (getVisualConfig(slotId, triangleState).drawableRes) {
            R.drawable.ic_arrow_up -> "↑"
            R.drawable.ic_arrow_down -> "↓"
            R.drawable.ic_arrow_both -> "↕"
            else -> "?"
        }
    }
}