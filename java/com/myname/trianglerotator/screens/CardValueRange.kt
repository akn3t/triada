package com.myname.trianglerotator

/**
 * Управляет диапазоном значений карт в зависимости от текущего акта.
 *
 * Акт 1 (PAP):  4–8
 * Акт 2 (MOM):  5–10
 * Акт 3 (SELF): 8–15
 */
object CardValueRange {

    fun getCurrentRange(): Pair<Int, Int> {
        return when (MapProgress.currentAct) {
            1 -> Pair(4, 8)
            2 -> Pair(5, 10)
            3 -> Pair(8, 15)
            else -> Pair(4, 8)
        }
    }

    fun getAllValues(): List<Int> {
        val (min, max) = getCurrentRange()
        return (min..max).toList()
    }

    fun getRandomValue(): Int {
        val (min, max) = getCurrentRange()
        return (min..max).random()
    }

    fun formatForId(value: Int): String = value.toString().padStart(3, '0')

    fun reset() {
        // Диапазон зависит от MapProgress.currentAct автоматически
    }
}