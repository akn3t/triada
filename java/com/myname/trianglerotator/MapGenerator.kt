package com.myname.trianglerotator

import kotlin.random.Random

/**
 * Генератор карты: создаёт этажи, узлы и связи между ними.
 */
object MapGenerator {

    private const val TOTAL_FLOORS = 15       // 14 обычных + 1 босс
    private const val START_FLOOR_NODES = 3      // На старте всегда 3 точки
    private const val MIN_NODES_PER_FLOOR = 3    // Минимум на обычных этажах
    private const val MAX_NODES_PER_FLOOR = 6    // Максимум на обычных этажах

    /**
     * Генерирует полную карту (все 15 этажей).
     */
    fun generateFullMap(): List<FloorData> {
        val floors = mutableListOf<FloorData>()

        for (floorIndex in 0 until TOTAL_FLOORS) {
            val nodeCount = when {
                floorIndex == TOTAL_FLOORS - 1 -> 1       // Босс
                floorIndex == 0 -> START_FLOOR_NODES      // Старт — 3 точки
                else -> Random.nextInt(MIN_NODES_PER_FLOOR, MAX_NODES_PER_FLOOR + 1) // 3-6
            }

            val nodes = mutableListOf<MapNode>()
            for (col in 0 until nodeCount) {
                val type = when {
                    floorIndex == TOTAL_FLOORS - 1 -> MapNodeType.BOSS
                    floorIndex == 0 && col == 0 -> MapNodeType.SHOP  // === ПЕРВЫЙ УЗЕЛ СТАРТА = МАГАЗИН ===
                    else -> rollNodeType()
                }
                nodes.add(MapNode(floor = floorIndex, column = col, type = type))
            }

            floors.add(FloorData(floorIndex, nodes))
        }

        // Генерируем связи между этажами
        for (floorIndex in 0 until TOTAL_FLOORS - 1) {
            generateConnections(floors[floorIndex], floors[floorIndex + 1])
        }

        return floors
    }

    /**
     * Определяет тип узла по весам вероятностей.
     */
    private fun rollNodeType(): MapNodeType {
        val roll = Random.nextInt(100)
        return when {
            roll < 35 -> MapNodeType.NORMAL_ENEMY   // 0-34  (35%)
            roll < 50 -> MapNodeType.ELITE_ENEMY    // 35-49 (15%)
            roll < 60 -> MapNodeType.SHOP           // 50-59 (10%)
            roll < 90 -> MapNodeType.EVENT          // 60-89 (30%)
            else      -> MapNodeType.REST           // 90-99 (10%)
        }
    }

    /**
     * Генерирует связи между двумя соседними этажами.
     * Гарантирует:
     * 1. Каждый узел текущего этажа имеет хотя бы 1 связь к следующему.
     * 2. Каждый узел следующего этажа достижим хотя бы из 1 узла текущего.
     * 3. Связи ведут только к ближайшим 1-3 узлам.
     */
    private fun generateConnections(currentFloor: FloorData, nextFloor: FloorData) {
        val currentNodes = currentFloor.nodes
        val nextNodes = nextFloor.nodes

        // Очищаем старые связи
        currentNodes.forEach { it.connections.clear() }

        // Шаг 1: Гарантируем, что каждый узел следующего этажа имеет хотя бы 1 вход
        val nextHasInput = BooleanArray(nextNodes.size)

        for ((nextIdx, nextNode) in nextNodes.withIndex()) {
            // Находим ближайший узел на текущем этаже
            val closestCurrentIdx = findClosestNode(nextNode.column, currentNodes)
            currentNodes[closestCurrentIdx].connections.add(nextIdx)
            nextHasInput[nextIdx] = true
        }

        // Шаг 2: Гарантируем, что каждый узел текущего этажа имеет хотя бы 1 выход
        for ((currentIdx, currentNode) in currentNodes.withIndex()) {
            if (currentNode.connections.isEmpty()) {
                val closestNextIdx = findClosestNode(currentNode.column, nextNodes)
                currentNode.connections.add(closestNextIdx)
            }
        }

        // Шаг 3: Добавляем случайные дополнительные связи (1-2 лишних)
        for (currentNode in currentNodes) {
            val extraConnections = Random.nextInt(0, 3) // 0, 1 или 2 дополнительных
            repeat(extraConnections) {
                val candidateCol = currentNode.column + Random.nextInt(-2, 3) // Ближайшие ±2
                val validCandidates = nextNodes.indices.filter { idx ->
                    val colDiff = kotlin.math.abs(nextNodes[idx].column - currentNode.column)
                    colDiff <= 2 && idx !in currentNode.connections
                }
                if (validCandidates.isNotEmpty()) {
                    currentNode.connections.add(validCandidates.random())
                }
            }
        }

        // Шаг 4: Сортируем связи для корректного отображения линий
        currentNodes.forEach { it.connections.sort() }
    }

    /**
     * Находит индекс ближайшего узла по колонке.
     */
    private fun findClosestNode(targetColumn: Int, nodes: List<MapNode>): Int {
        return nodes.indices.minByOrNull { idx ->
            kotlin.math.abs(nodes[idx].column - targetColumn)
        } ?: 0
    }
}