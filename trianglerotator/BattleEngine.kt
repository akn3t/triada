package com.myname.trianglerotator

import android.util.Log
import kotlin.random.Random

object BattleEngine {
    var player: BattleEntity = BattleEntity(name = "Игрок", currentHp = 100, maxHp = 100, gold = 50)
    var enemy: BattleEntity = BattleEntity(name = "Враг", currentHp = 100, maxHp = 100)
    var enemyType: EnemyType = EnemyType.MEDIC
    var enemyDeck: List<Card> = emptyList()
    var currentEnemyCardIndex: Int = 0

    // === НАМЕРЕНИЯ ВРАГА ===
    var currentEnemyIntent: EnemyIntent = EnemyIntent.BALANCED
    var enemyIntentProfile: EnemyIntentProfile = EnemyIntentProfile.BALANCED

    private val fullLog = mutableListOf<BattleLogEntry>()
    private val turnLog = mutableListOf<BattleLogEntry>()

    fun startBattle(character: Character) {
        enemyType = EnemyType.values().random()

        // Берём игрока из MapProgress (сохраняем HP между боями)
        player = MapProgress.playerEntity ?: BattleEntity(
            name = character.name,
            currentHp = 100,
            maxHp = 100,
            strength = character.strength,
            agility = character.agility,
            magic = character.magic,
            gold = 50
        )

        // Сбрасываем tempHp и shield в начале боя
        player.tempHp = 0
        player.shield = 0
        player.buffs.clear()
        player.debuffs.clear()

        enemyDeck = EnemyDeckGenerator.generateDeck(enemyType)
        currentEnemyCardIndex = 0

        val baseHp = when (enemyType) {
            EnemyType.MEDIC -> 24
            EnemyType.MIRROR -> 36
            EnemyType.AGGRESSOR -> 39
            EnemyType.TANK -> 30
            EnemyType.CONTROLLER -> 27
        }

        // === ПРОВЕРЯЕМ ТИП ВРАГА ===
        val currentNode = MapProgress.getCurrentNode()
        val isElite = currentNode?.type == MapNodeType.ELITE_ENEMY
        val isBoss = MapProgress.isBossFloor()

        // === НОВОЕ: МНОЖИТЕЛЬ ПО АКТАМ ===
        // Акт 1 (PAP) → ×1.0, Акт 2 (MOM) → ×1.5, Акт 3 (SELF) → ×2.0
        val actHpMult = when (MapProgress.currentAct) {
            1 -> 1.0f
            2 -> 1.5f
            3 -> 2.0f
            else -> 1.0f
        }

        // Модификаторы элиты
        val eliteHpMult = if (isElite) 2.0f else 1.0f

        // Модификатор сложности
        val hpMult = if (isBoss) {
            MapProgress.difficulty.bossHpMult
        } else {
            MapProgress.difficulty.enemyHpMult
        }

        // === ИТОГОВОЕ HP С УЧЁТОМ ВСЕХ МНОЖИТЕЛЕЙ ===
        val enemyHp = (baseHp * hpMult * eliteHpMult * actHpMult).toInt().coerceAtLeast(1)

        enemy = BattleEntity(
            name = if (isElite) "💀 ${enemyType.displayName}" else enemyType.displayName,
            currentHp = enemyHp,
            maxHp = enemyHp
        )

        log("📊 HP врага: base=$baseHp × сложность=${hpMult}× элита=${eliteHpMult}× акт=${actHpMult}× = $enemyHp", LogType.SYSTEM)

        // === ЭЛИТА ПОЛУЧАЕТ СТАРТОВЫЙ ЩИТ ===
        if (isElite) {
            enemy.addShield(10)
        }

        // === ПРОФИЛЬ НАМЕРЕНИЙ ===
        enemyIntentProfile = when {
            isElite -> EnemyIntentProfile.AGGRESSIVE
            else -> when (enemyType) {
                EnemyType.AGGRESSOR -> EnemyIntentProfile.AGGRESSIVE
                EnemyType.TANK -> EnemyIntentProfile.DEFENSIVE
                else -> EnemyIntentProfile.BALANCED
            }
        }



        // Генерируем первое намерение
        currentEnemyIntent = rollEnemyIntent(enemyIntentProfile)

        fullLog.clear()
        turnLog.clear()
        log("⚔️ Бой начался! Противник: ${enemy.name} (HP: $enemyHp)", LogType.SYSTEM)
        if (isBoss) {
            log("👹 ЭТО БОСС! Его намерения скрыты...", LogType.SYSTEM)
        } else {
            log("🎯 Первое намерение врага: ${currentEnemyIntent.icon} ${currentEnemyIntent.displayName}", LogType.SYSTEM)
        }


    }
    // === КАРТЫ ВРАГА ДЛЯ АНИМАЦИЙ ===
    var lastEnemyCards: List<Card> = emptyList()
        private set

    fun applyPlayerTurn(cardsInSlots: List<Card>): List<EffectApplier.EffectResult> {
        val results = mutableListOf<EffectApplier.EffectResult>()

        // === ПРОВЕРКА: ПРОПУСК ХОДА (от MOM) ===
        val skipTurn = player.debuffs.find { it.type == DebuffType.SKIP_TURN }
        if (skipTurn != null) {
            log("⏸️ Игрок пропускает ход (Материнский запрет)!", LogType.ACTION)
            player.debuffs.remove(skipTurn)

            // Ход врага всё равно происходит
            enemyTurn()
            player.tickBuffs()
            enemy.tickBuffs()
            applyEndOfRoundEffects()
            syncPlayerToProgress()
            return results
        }

        // === ПРОВЕРКА: БЛОКИРОВКА ЦЕНТРАЛЬНОГО СЛОТА ===
        val blockSlot = player.debuffs.find { it.type == DebuffType.BLOCK_CENTER_SLOT }
        if (blockSlot != null) {
            log("🔒 Центральный слот заблокирован боссом!", LogType.ACTION)
            player.debuffs.remove(blockSlot)
        }

        // Сброс щитов игрока в начале его хода
        player.resetShield()
        log("🔄 Щиты игрока сброшены", LogType.ACTION)

        turnLog.clear()
        log("═══ ХОД ИГРОКА ═══", LogType.PLAYER_TURN)
        log("Карт в слотах: ${cardsInSlots.size}", LogType.ACTION)

        val slotNames = listOf("△ Треугольник", "□ Квадрат", "⬠ Пятиугольник")

        for ((index, card) in cardsInSlots.withIndex()) {
            val slotName = if (index < slotNames.size) slotNames[index] else "?"
            log("▶ $slotName: ${card.titleText}", LogType.ACTION)

            val result = EffectApplier.applyEffect(card, player, player, enemy)
            results.add(result)
            log("  → ${result.description}", LogType.ACTION)

            if (!enemy.isAlive()) {
                // === НАЧИСЛЕНИЕ ЗОЛОТА ЗА ПОБЕДУ ===
                val baseReward = enemy.maxHp / 4
                val bonusReward = Random.nextInt(10, 51)
                val totalReward = baseReward + bonusReward
                player.gold += totalReward
                log("💰 Получено золота: $totalReward (база $baseReward + бонус $bonusReward)", LogType.REWARD)

                // === СЧИТАЕМ ПОБЕДЫ НАД ФИНАЛЬНЫМ БОССОМ (для читов) ===
                if (MapProgress.isBossFloor() && MapProgress.currentAct == 3) {
                    MapProgress.addBossDefeat()
                    log("🔓 Разблокирован новый чит! Побед над финальным боссом: ${MapProgress.bossDefeats}", LogType.REWARD)
                }

                log("🏆 Победа! Враг повержен!", LogType.VICTORY)
                syncPlayerToProgress()
                return results
            }
        }

        logHpStatus()

        // Ход врага (3 карты по намерению)
        enemyTurn()

        // Тикаем баффы
        player.tickBuffs()
        enemy.tickBuffs()

        // Конец раунда
        applyEndOfRoundEffects()

        syncPlayerToProgress()
        return results
    }

    /**
     * ХОД ВРАГА: разыгрывает 3 карты.
     * Боссы имеют особые механики.
     */
    private fun enemyTurn() {
        log("═══ ХОД ${enemy.name.uppercase()} ═══", LogType.ENEMY_TURN)

        if (!enemy.isAlive()) {
            log("Враг мёртв, ход пропускается", LogType.ACTION)
            return
        }

        enemy.resetShield()
        log("🔄 Щиты врага сброшены", LogType.ACTION)

        val isBoss = MapProgress.isBossFloor()

        if (isBoss) {
            log("🎯 Намерение босса: ??? (скрыто)", LogType.ACTION)

            // === МЕХАНИКА БОССА: 5% шанс заблокировать центральный слот ===
            if (Random.nextInt(100) < 5) {
                log("🔒 Босс блокирует центральный слот игрока на следующий ход!", LogType.ACTION)
                player.debuffs.add(Debuff(DebuffType.BLOCK_CENTER_SLOT, 1, 1))
            }

            val useBossCard = Random.nextInt(100) < 30
            val enemyCards = mutableListOf<Card>()
            enemyCards.add(rollAttackCard())
            enemyCards.add(if (useBossCard) rollBossUniqueCard() else rollUtilityCard())
            enemyCards.add(rollDefendCard())

            // === НОВОЕ: СОХРАНЯЕМ КАРТЫ ДЛЯ АНИМАЦИЙ ===
            lastEnemyCards = enemyCards.toList()

            val vertexNames = listOf("△ Вершина 1", "□ Вершина 2", "⬠ Вершина 3")
            for ((index, card) in enemyCards.withIndex()) {
                if (!player.isAlive() || !enemy.isAlive()) break
                val vertex = vertexNames.getOrNull(index) ?: "?"
                log("▶ $vertex: ${card.effect.displayName}", LogType.ACTION)
                val result = EffectApplier.applyEffect(card, enemy, enemy, player)
                log("  → ${result.description}", LogType.ACTION)
            }
        } else {
            log("🎯 Намерение: ${currentEnemyIntent.icon} ${currentEnemyIntent.displayName}", LogType.ACTION)
            val enemyCards = generateEnemyCardsForIntent(currentEnemyIntent)

            // === НОВОЕ: СОХРАНЯЕМ КАРТЫ ДЛЯ АНИМАЦИЙ ===
            lastEnemyCards = enemyCards.toList()

            val vertexNames = listOf("△ Вершина 1", "□ Вершина 2", "⬠ Вершина 3")

            for ((index, card) in enemyCards.withIndex()) {
                if (!player.isAlive() || !enemy.isAlive()) break
                val vertex = vertexNames.getOrNull(index) ?: "?"
                log("▶ $vertex: ${card.effect.displayName}", LogType.ACTION)
                val result = EffectApplier.applyEffect(card, enemy, enemy, player)
                log("  → ${result.description}", LogType.ACTION)
            }
        }

        logHpStatus()

        if (!player.isAlive()) {
            log("💀 Поражение! Игрок погиб!", LogType.DEFEAT)
        }
    }

    /**
     * Генерирует уникальную карту босса в зависимости от текущего акта.
     */
    private fun rollBossUniqueCard(): Card {
        val (effect, type) = when (MapProgress.currentAct) {
            1 -> Pair(CardEffect.BOSS_PAP, CardType.POWER)
            2 -> Pair(CardEffect.BOSS_MOM, CardType.MAGIC)
            3 -> Pair(CardEffect.BOSS_SELF, CardType.MAGIC)
            else -> Pair(CardEffect.BOSS_PAP, CardType.POWER)
        }

        return Card(
            id = "boss_unique_${System.currentTimeMillis()}",
            titleText = effect.displayName,
            descriptionText = effect.description,
            type = type,
            value = 0,
            effect = effect
        )
    }

    private fun generateEnemyCardsForIntent(intent: EnemyIntent): List<Card> {
        return when (intent) {
            EnemyIntent.ATTACK -> listOf(rollAttackCard(), rollAttackCard(), rollUtilityCard())
            EnemyIntent.DEFEND -> listOf(rollDefendCard(), rollDefendCard(), rollUtilityCard())
            EnemyIntent.BALANCED -> listOf(rollAttackCard(), rollDefendCard(), rollUtilityCard())
        }
    }

    private fun rollAttackCard(): Card {
        val effects = listOf(
            CardEffect.DMAGE, CardEffect.BLEED, CardEffect.PIERCE,
            CardEffect.STRDB, CardEffect.AGIDB, CardEffect.MAGDB, CardEffect.NOHL
        )
        val effect = effects.random()
        val baseValue = Random.nextInt(4, 8)
        val bonus = when (enemyType) {
            EnemyType.AGGRESSOR -> 2
            EnemyType.CONTROLLER -> if (effect in listOf(CardEffect.STRDB, CardEffect.AGIDB, CardEffect.MAGDB, CardEffect.NOHL)) 2 else 0
            else -> 0
        }

        // === НОВОЕ: Бонус от акта ===
        val actBonus = when (MapProgress.currentAct) {
            1 -> 0
            2 -> 2
            3 -> 4
            else -> 0
        }

        val rawValue = baseValue + bonus + actBonus
        val value = applyEliteMultiplier(rawValue)
        return Card(
            id = "enemy_atk_${System.currentTimeMillis()}",
            titleText = "${effect.displayName} $value",
            descriptionText = "Карта врага",
            type = rollCardType(),
            value = value,
            effect = effect
        )
    }

    private fun rollDefendCard(): Card {
        val effects = listOf(CardEffect.SHIEL, CardEffect.GUARD, CardEffect.HEALI, CardEffect.GOLDS)
        val effect = effects.random()
        val baseValue = Random.nextInt(3, 7)
        val bonus = when (enemyType) {
            EnemyType.TANK -> 2
            EnemyType.MEDIC -> if (effect == CardEffect.HEALI) 3 else 0
            else -> 0
        }

        // === НОВОЕ: Бонус от акта ===
        val actBonus = when (MapProgress.currentAct) {
            1 -> 0
            2 -> 2
            3 -> 4
            else -> 0
        }

        val rawValue = baseValue + bonus + actBonus
        val value = applyEliteMultiplier(rawValue)
        return Card(
            id = "enemy_def_${System.currentTimeMillis()}",
            titleText = "${effect.displayName} $value",
            descriptionText = "Карта врага",
            type = rollCardType(),
            value = value,
            effect = effect
        )
    }

    private fun rollUtilityCard(): Card {
        val effects = listOf(
            CardEffect.ATKBF, CardEffect.HEABF, CardEffect.SHIBF,
            CardEffect.STRBF, CardEffect.AGIBF, CardEffect.MAGBF,
            CardEffect.REGEN, CardEffect.THORN
        )
        val effect = effects.random()
        val rawValue = Random.nextInt(2, 5)

        // === НОВОЕ: Бонус от акта ===
        val actBonus = when (MapProgress.currentAct) {
            1 -> 0
            2 -> 1
            3 -> 2
            else -> 0
        }

        val value = applyEliteMultiplier(rawValue + actBonus)
        return Card(
            id = "enemy_util_${System.currentTimeMillis()}",
            titleText = "${effect.displayName} $value",
            descriptionText = "Карта врага",
            type = rollCardType(),
            value = value,
            effect = effect
        )
    }

    private fun applyEliteMultiplier(baseValue: Int): Int {
        val currentNode = MapProgress.getCurrentNode()
        val isElite = currentNode?.type == MapNodeType.ELITE_ENEMY
        return if (isElite) baseValue + 3 else baseValue
    }

    private fun rollCardType(): CardType = CardType.values().random()

    private fun applyEndOfRoundEffects() {
        log("═══ КОНЕЦ РАУНДА ═══", LogType.ROUND_END)

        val enemyBleed = enemy.debuffs.find { it.type == DebuffType.BLEEDING }
        if (enemyBleed != null) {
            enemy.takeDamage(enemyBleed.value)
            log("🩸 ${enemy.name} теряет ${enemyBleed.value} HP (кровотечение)", LogType.ACTION)
        }

        val playerBleed = player.debuffs.find { it.type == DebuffType.BLEEDING }
        if (playerBleed != null) {
            player.takeDamage(playerBleed.value)
            log("🩸 Игрок теряет ${playerBleed.value} HP (кровотечение)", LogType.ACTION)
        }

        val playerRegens = player.buffs.filter { it.type == BuffType.REGENERATION }
        for (regen in playerRegens) {
            if (player.canHeal()) {
                player.addTempHp(regen.value)
                log("💚 Регенерация: +${regen.value} HP", LogType.ACTION)
            }
        }

        val enemyRegens = enemy.buffs.filter { it.type == BuffType.REGENERATION }
        for (regen in enemyRegens) {
            if (enemy.canHeal()) {
                enemy.addTempHp(regen.value)
                log("💚 ${enemy.name} регенерирует: +${regen.value} HP", LogType.ACTION)
            }
        }

        logHpStatus()

        // Генерируем новое намерение (для боссов не показываем)
        currentEnemyIntent = rollEnemyIntent(enemyIntentProfile)
        if (!MapProgress.isBossFloor()) {
            log("🎯 Следующее намерение врага: ${currentEnemyIntent.icon} ${currentEnemyIntent.displayName}", LogType.ACTION)
        }
    }

    private fun syncPlayerToProgress() {
        MapProgress.playerEntity?.let { saved ->
            saved.currentHp = player.currentHp
            saved.tempHp = player.tempHp
            saved.shield = player.shield
            saved.gold = player.gold
            saved.buffs.clear()
            saved.buffs.addAll(player.buffs)
            saved.debuffs.clear()
            saved.debuffs.addAll(player.debuffs)
        }
    }

    private fun logHpStatus() {
        val pShield = if (player.shield > 0) " 🛡${player.shield}" else ""
        val pTemp = if (player.tempHp > 0) " 💚${player.tempHp}" else ""
        val eShield = if (enemy.shield > 0) " 🛡${enemy.shield}" else ""
        val eTemp = if (enemy.tempHp > 0) " 💚${enemy.tempHp}" else ""
        log("Игрок: ${player.currentHp}/${player.maxHp} HP$pTemp$pShield | Враг: ${enemy.currentHp}/${enemy.maxHp} HP$eTemp$eShield", LogType.ACTION)
    }

    fun isBattleOver(): Boolean = !player.isAlive() || !enemy.isAlive()

    fun getWinner(): String? = when {
        !enemy.isAlive() -> "player"
        !player.isAlive() -> "enemy"
        else -> null
    }

    fun getFullLog(): List<BattleLogEntry> = fullLog.toList()
    fun getTurnLog(): List<BattleLogEntry> = turnLog.toList()

    fun clearLog() {
        fullLog.clear()
        turnLog.clear()
    }

    private fun log(message: String, type: LogType = LogType.ACTION) {
        val entry = BattleLogEntry(message, type)
        fullLog.add(entry)
        turnLog.add(entry)
        Log.d("BattleEngine", "[${type.displayName}] $message")
    }
}