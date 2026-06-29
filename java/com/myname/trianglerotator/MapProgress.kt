package com.myname.trianglerotator


import android.util.Log

/**
 * Хранит состояние текущего забега на карте.
 * При смерти/перезапуске вызывается reset().
 */
object MapProgress {

    // === СИСТЕМА ЧИТОВ ===
// Количество побед над финальным боссом (SELF)
// Каждая победа разблокирует новый чит
    var bossDefeats: Int = 0
    /**
     * Увеличивает счётчик побед над финальным боссом.
     * Вызывается после победы над боссом SELF (Акт 3).
     */
    fun addBossDefeat() {
        bossDefeats++
        Log.d("MapProgress", "🏆 Победа над финальным боссом! Всего: $bossDefeats")
    }

    /** Счётчики прокачек характеристик (цена растёт с каждой покупкой) */
    /** Единый счётчик прокачек (цена растёт с каждой покупкой ЛЮБОЙ характеристики) */
    var totalUpgrades: Int = 0
    var playerCharacterId: String = "wizard"
    var floors: List<FloorData> = emptyList()
        private set



    var currentColumn: Int = -1  // -1 = ещё не выбран старт
        private set

    /** Текущий акт (1=PAP, 2=MOM, 3=SELF). Увеличивается после победы над боссом. */
    var currentAct: Int = 1       // ← БЕЗ private
    var currentFloor: Int = 0     // ← БЕЗ private

    /** Сущность игрока, сохраняется между боями внутри акта. */
    var playerEntity: BattleEntity? = null
        private set

    /**
     * Начинает новый забег с указанным персонажем.
     */
    fun startNewRun(character: Character) {
        currentAct = 1
        currentFloor = 0
        playerEntity = BattleEntity(
            name = character.name,
            currentHp = 100,
            maxHp = 100,
            strength = character.strength,
            agility = character.agility,
            magic = character.magic,
            gold = when (difficulty) {
                Difficulty.EASY -> 200
                Difficulty.NORMAL -> 100
                Difficulty.HARD -> 0
            }
        )
        CardInventory.initializeInventory()
        CardHand.initializeHand()
        Log.d("MapProgress", "🎮 Новый забег начат: ${character.name}")
    }

    const val ACT_FLOORS = 12  // Количество этажей в одном акте

    /** Состояние торговца (сбрасывается при переходе на новый этаж). */
    var shopBargainLevel: Int = 0
    var shopAngry: Boolean = false

    /**
     * Начинает новый забег: генерирует карту, создаёт игрока с полным HP.
     */
    fun startNewRun(characterId: String = "wizard", difficulty: Difficulty = Difficulty.NORMAL) {
        playerCharacterId = characterId
        this.difficulty = difficulty  // ← сохраняем сложность

        floors = MapGenerator.generateFullMap()
        currentFloor = 0
        currentColumn = -1
        currentAct = 1
        shopBargainLevel = 0
        shopAngry = false

        val character = CharacterDatabase.getCharacterById(characterId)
            ?: CharacterDatabase.allCharacters.firstOrNull()
            ?: throw IllegalStateException("База персонажей пуста!")

        playerEntity = BattleEntity(
            name = character.name,
            currentHp = 100,
            maxHp = 100,
            strength = character.strength,
            agility = character.agility,
            magic = character.magic,
            gold = difficulty.startGold  // ← ЗОЛОТО ЗАВИСИТ ОТ СЛОЖНОСТИ
        )

        floors[0].nodes.forEach { it.state = NodeState.AVAILABLE }
    }

    /**
     * Игрок выбирает стартовую точку на этаже 0.
     */
    fun selectStartNode(column: Int) {
        require(currentFloor == 0 && currentColumn == -1) { "Старт уже выбран!" }
        currentColumn = column
        updateNodeStates()
    }

    /**
     * Игрок переходит к узлу на следующем этаже.
     */
    fun moveToNode(nextColumn: Int) {
        val currentNode = getCurrentNode()
        require(currentNode != null) { "Нет текущей позиции!" }
        require(nextColumn in currentNode.connections) { "Узел недоступен!" }

        currentNode.state = NodeState.VISITED
        currentFloor++
        currentColumn = nextColumn

        // Сбрасываем состояние торговца при переходе на новый этаж
        shopBargainLevel = 0
        shopAngry = false

        updateNodeStates()
    }

    /**
     * Возвращает текущий узел (или null если старт ещё не выбран).
     */
    fun getCurrentNode(): MapNode? {
        if (currentColumn < 0 || currentFloor >= floors.size) return null
        return floors[currentFloor].nodes.getOrNull(currentColumn)
    }

    /**
     * Обновляет состояния всех узлов на основе текущей позиции.
     */
    private fun updateNodeStates() {
        floors.forEach { floor ->
            floor.nodes.forEach { node ->
                if (node.state != NodeState.VISITED) {
                    node.state = NodeState.LOCKED
                }
            }
        }
        val current = getCurrentNode()
        current?.state = NodeState.CURRENT
        if (current != null && currentFloor + 1 < floors.size) {
            for (nextCol in current.connections) {
                val nextNode = floors[currentFloor + 1].nodes.getOrNull(nextCol)
                nextNode?.state = NodeState.AVAILABLE
            }
        }
    }

    /**
     * Сбрасывает tempHp, shield и баффы/дебаффы после обычного боя.
     * currentHp сохраняется между боями внутри акта.
     */
    fun resetAfterBattle() {
        playerEntity?.let {
            it.tempHp = 0
            it.shield = 0
            it.buffs.clear()
            it.debuffs.clear()
        }
    }

    /**
     * Полное восстановление currentHp после победы над боссом.
     * Также переходит к следующему акту.
     */
    fun healAfterBoss() {
        playerEntity?.let {
            it.currentHp = it.maxHp
            it.tempHp = 0
            it.shield = 0
            it.buffs.clear()
            it.debuffs.clear()
        }
        currentAct++
        totalUpgrades = 0  // ← СБРОС СЧЁТЧИКА ПОСЛЕ БОССА
    }

    /**
     * Восстанавливает указанный процент от максимального HP.
     * Возвращает фактически восстановленное количество HP.
     * Используется, например, в событии отдыха на карте.
     */
    fun healPercentage(percent: Int): Int {
        val entity = playerEntity ?: return 0
        val healAmount = (entity.maxHp * percent) / 100
        val actual = minOf(healAmount, entity.maxHp - entity.currentHp)
        entity.currentHp += actual
        return actual
    }

    /**
     * Полностью сбрасывает прогресс (при смерти).
     */
    fun reset() {
        floors = emptyList()
        currentFloor = 0
        currentColumn = -1
        playerEntity = null
        currentAct = 1
        shopBargainLevel = 0
        shopAngry = false
        difficulty = Difficulty.NORMAL
        totalUpgrades = 0  // ← СБРОС СЧЁТЧИКА
    }

    /**
     * Проверяет, дошёл ли игрок до босса.
     */
    fun isBossFloor(): Boolean {
        return currentFloor == floors.lastIndex
    }

    /**
     * Проверяет, завершён ли забег (босс побеждён).
     */
    fun isRunComplete(): Boolean {
        return currentFloor >= floors.size
    }

    /** Выбранный уровень сложности */
    var difficulty: Difficulty = Difficulty.NORMAL
        private set
}