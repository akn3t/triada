package com.myname.trianglerotator

import com.myname.trianglerotator.R

/**
 * Хранилище изображений врагов.
 * Случайно выбирает изображение из 23 доступных.
 */
object EnemyImages {

    /**
     * Массив ID всех изображений врагов.
     * Добавляй новые сюда по мере появления файлов.
     */
    val all = intArrayOf(
        R.drawable.enemy_1, R.drawable.enemy_2, R.drawable.enemy_3,
        R.drawable.enemy_4, R.drawable.enemy_5, R.drawable.enemy_6,
        R.drawable.enemy_7, R.drawable.enemy_8, R.drawable.enemy_9,
        R.drawable.enemy_10, R.drawable.enemy_11, R.drawable.enemy_12,
        R.drawable.enemy_13, R.drawable.enemy_14, R.drawable.enemy_15,
         R.drawable.enemy_17, R.drawable.enemy_18,
        R.drawable.enemy_19,  R.drawable.enemy_21,
        R.drawable.enemy_22, R.drawable.enemy_23
    )

    /**
     * Возвращает случайное изображение обычного/элитного врага.
     */
    fun random(): Int = all.random()

    /**
     * Возвращает изображение босса по номеру акта (если есть).
     * Если босс-картинки нет — возвращает null (скрывать ImageView).
     */
    fun getBossImage(act: Int): Int? = when (act) {
        1 -> R.drawable.pap  // ← Замени на реальный ID босса PAP
        2 -> R.drawable.mom // ← Замени на реальный ID босса MOM
        3 -> R.drawable.self  // ← Замени на реальный ID босса SELF
        else -> null
    }
}