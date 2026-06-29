package com.myname.trianglerotator

/**
 * Цель эффекта карты (в какой тип слота можно поместить).
 */
enum class EffectTarget(val displayName: String) {
    SELF("на себя"),      // защита, щиты, лечение, баффы
    ENEMY("на врага"),    // урон, кровотечение, дебаффы
    BOTH("на обоих")      // обмен здоровьем, комбо-эффекты
}