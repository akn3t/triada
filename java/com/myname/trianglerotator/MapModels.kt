package com.myname.trianglerotator

/**
 * Типы узлов на карте.
 */
enum class MapNodeType(val placeholder: String) {
    NORMAL_ENEMY("⚔️"),
    ELITE_ENEMY("💀"),
    SHOP("🏪"),
    EVENT("❓"),
    REST("❤️‍🩹"),
    BOSS("👹")
}

/**
 * Состояние узла на карте.
 */
enum class NodeState {
    LOCKED,     // Недоступен (серый)
    AVAILABLE,  // Доступен для выбора (подсвечен)
    VISITED,    // Уже посещён (затемнён)
    CURRENT     // Текущая позиция игрока
}

/**
 * Узел (точка) на карте.
 */
data class MapNode(
    val floor: Int,
    val column: Int,
    val type: MapNodeType,
    var state: NodeState = NodeState.LOCKED,
    val connections: MutableList<Int> = mutableListOf() // Индексы узлов на следующем этаже
)

/**
 * Данные одного этажа карты.
 */
data class FloorData(
    val floorIndex: Int,
    val nodes: List<MapNode>
)