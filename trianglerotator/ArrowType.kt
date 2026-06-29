package com.myname.trianglerotator

/**
 * Типы стрелок, которые может иметь слот.
 * Карта должна иметь эффект для соответствующей стрелки,
 * иначе её нельзя положить в этот слот.
 */
enum class ArrowType {
    UP,       // ⬆️
    DOWN,     // ⬇️
    UP_DOWN   // ↕️
}