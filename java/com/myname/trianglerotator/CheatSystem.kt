package com.myname.trianglerotator

import android.util.Log

/**
 * Система читов БЕЗ ОГРАНИЧЕНИЙ.
 * Все коды доступны с самого начала игры.
 */
object CheatSystem {

    data class CheatResult(
        val success: Boolean,
        val message: String,
        val teleportToBoss: Boolean = false,
        val bossAct: Int = 0,
        val requiresRun: Boolean = false
    )

    /**
     * Проверяет, находится ли игрок в активном забеге.
     */
    private fun isInRun(): Boolean {
        return MapProgress.playerEntity != null
    }

    /**
     * Обрабатывает введённый чит-код.
     * ВСЕ ЧИТЫ ДОСТУПНЫ БЕЗ ОГРАНИЧЕНИЙ.
     */
    fun processCheat(input: String): CheatResult {
        val code = input.trim().lowercase()

        if (code.isEmpty()) {
            return CheatResult(false, "❌ Введите код")
        }

        Log.d("CheatSystem", "Применение чита: $code (в забеге: ${isInRun()})")

        // === ТЕЛЕПОРТЫ К БОССАМ (работают и ВНЕ забега!) ===
        if (code == "tp_pap") return teleportResult(1)
        if (code == "tp_mom") return teleportResult(2)
        if (code == "tp_self") return teleportResult(3)

        // === ВСЕ ОСТАЛЬНЫЕ ЧИТЫ ТРЕБУЮТ АКТИВНОГО ЗАБЕГА ===
        if (!isInRun()) {
            return CheatResult(
                false,
                "⚠️ Этот чит можно использовать только во время забега!\n\nНачните игру и попробуйте снова.",
                requiresRun = true
            )
        }

        // === ЗОЛОТО: gogold_X ===
        if (code.startsWith("gogold_")) {
            val amount = code.removePrefix("gogold_").toIntOrNull()
            return if (amount != null) {
                MapProgress.playerEntity?.let { it.gold += amount }
                CheatResult(true, "✅ +$amount золота (всего: ${MapProgress.playerEntity?.gold})")
            } else {
                CheatResult(false, "❌ Неверный формат. Пример: gogold_500")
            }
        }

        // === ХАРАКТЕРИСТИКИ: power_X_Y_Z ===
        if (code.startsWith("power_")) {
            val parts = code.removePrefix("power_").split("_")
            if (parts.size == 3) {
                val str = parts[0].toIntOrNull()
                val agi = parts[1].toIntOrNull()
                val mag = parts[2].toIntOrNull()
                if (str != null && agi != null && mag != null) {
                    MapProgress.playerEntity?.let {
                        it.strength = str
                        it.agility = agi
                        it.magic = mag
                    }
                    return CheatResult(true, "✅ Характеристики: 💪$str 🏃$agi ✨$mag")
                }
            }
            return CheatResult(false, "❌ Неверный формат. Пример: power_10_5_8")
        }

        // === ВСЕ КАРТЫ: allcards ===
        if (code == "allcards") {
            CardDatabase.allCards.forEach { card ->
                CardInventory.addCard(CardInstance(System.nanoTime() + card.id.hashCode(), card.id))
            }
            return CheatResult(true, "✅ Получены все ${CardDatabase.allCards.size} карт!")
        }

        // === ЛЕГЕНДАРКИ: get_super_power ===
        if (code == "get_super_power") {
            listOf(LegendaryCards.papCard, LegendaryCards.momCard, LegendaryCards.selfCard).forEach { card ->
                CardInventory.addCard(CardInstance(System.nanoTime() + card.id.hashCode(), card.id))
            }
            return CheatResult(true, "✅ Получены 3 легендарные карты боссов!")
        }

        // === КАРТА ПО ID: get_id_X ===
        if (code.startsWith("get_id_")) {
            val cardId = code.removePrefix("get_id_")
            val card = CardDatabase.allCards.find { it.id == cardId }
                ?: LegendaryCards.papCard.takeIf { it.id == cardId }
                ?: LegendaryCards.momCard.takeIf { it.id == cardId }
                ?: LegendaryCards.selfCard.takeIf { it.id == cardId }

            return if (card != null) {
                CardInventory.addCard(CardInstance(System.nanoTime(), card.id))
                CheatResult(true, "✅ Получена: ${card.titleText}")
            } else {
                CheatResult(false, "❌ Карта с ID '$cardId' не найдена")
            }
        }

        // === УСТАНОВИТЬ HP: hospis_X ===
        if (code.startsWith("hospis_")) {
            val hp = code.removePrefix("hospis_").toIntOrNull()
            return if (hp != null && hp > 0) {
                MapProgress.playerEntity?.let {
                    it.currentHp = hp.coerceAtMost(it.maxHp)
                }
                CheatResult(true, "✅ HP установлено: $hp")
            } else {
                CheatResult(false, "❌ Неверный формат. Пример: hospis_100")
            }
        }

        return CheatResult(false, "❌ Неизвестный чит: $code")
    }

    /**
     * Создаёт результат телепорта (работает и вне забега).
     */
    private fun teleportResult(act: Int): CheatResult {
        // Если игрок не в забеге — начинаем новый забег сразу с босса
        if (!isInRun()) {
            MapProgress.currentAct = act
            MapProgress.currentFloor = MapProgress.ACT_FLOORS - 1
            val defaultChar = CharacterDatabase.allCharacters.firstOrNull()
            if (defaultChar != null) {
                MapProgress.startNewRun(defaultChar)
            }
        } else {
            // Если в забеге — просто телепортируем
            MapProgress.currentAct = act
            MapProgress.currentFloor = MapProgress.ACT_FLOORS - 1
        }

        val bossName = when (act) {
            1 -> "Тихое распространение \uD83D\uDC7B"
            2 -> "\"Милосердие \uD83D\uDC7A\""
            3 -> "Свой враг \uD83D\uDC79"
            else -> "?"
        }
        return CheatResult(
            true,
            "✅ Телепорт к боссу $bossName!",
            teleportToBoss = true,
            bossAct = act
        )
    }
}