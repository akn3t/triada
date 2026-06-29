package com.myname.trianglerotator

object SlotDisplayRules {
    /**
     * Возвращает ID ресурса иконки стрелки для слота.
     */
    fun getArrowDrawable(slotId: Int, triangleState: Int): Int {
        val visualArrow = SlotVisualRules.getVisualArrow(slotId, triangleState)
        return when (visualArrow) {
            "↑" -> R.drawable.ic_arrow_up
            "↓" -> R.drawable.ic_arrow_down
            "↕" -> R.drawable.ic_arrow_both
            // Для диагональных стрелок (если используешь) можно добавить поворот
            "→", "↗", "↘", "↙", "↖", "←" -> R.drawable.ic_arrow_up // fallback
            else -> R.drawable.ic_arrow_up
        }
    }

    /**
     * Возвращает угол поворота для диагональных стрелок (если нужны).
     */
    fun getArrowRotation(slotId: Int, triangleState: Int): Float {
        val visualArrow = SlotVisualRules.getVisualArrow(slotId, triangleState)
        return when (visualArrow) {
            "↑" -> 0f
            "↓" -> 180f
            "→" -> 90f
            "←" -> 270f
            "↗" -> 45f
            "↘" -> 135f
            "↙" -> 225f
            "↖" -> 315f
            "↕" -> 0f
            else -> 0f
        }
    }
}