package com.myname.trianglerotator

/**
 * Конфигурация визуального отображения стрелки.
 *
 * @param drawableRes ID ресурса иконки (ic_arrow_up/down/both)
 * @param rotation Угол поворота иконки (0=вверх, 90=вправо, 180=вниз, 270=влево)
 * @param compensateRotation Если true — стрелка НЕ вращается вместе с треугольником
 */
data class ArrowVisualConfig(
    val drawableRes: Int,
    val rotation: Float = 0f,
    val compensateRotation: Boolean = false
)