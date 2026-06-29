package com.myname.trianglerotator

object CardDescriptionGenerator {

    fun generateDescription(card: Card, character: Character, entity: BattleEntity?): String {
        val sb = StringBuilder()

        sb.appendLine("═══ ${card.titleText} ═══")
        sb.appendLine()
        sb.appendLine("📊 ТИП: ${getTypeName(card.type)}")
        sb.appendLine(getTypeDescription(card.type))
        sb.appendLine()
        sb.appendLine("✨ ЭФФЕКТ: ${card.effect.displayName}")
        sb.appendLine(getEffectDescription(card.effect))
        sb.appendLine()

        val characterBonus = getCharacterBonus(card.type, character)
        val finalValue = card.value + characterBonus
        sb.appendLine("🔢 ЗНАЧЕНИЕ: ${card.value}")
        if (characterBonus != 0) {
            val bonusStr = if (characterBonus > 0) "+$characterBonus" else "$characterBonus"
            sb.appendLine("   База ${card.value} $bonusStr = $finalValue")
        } else {
            sb.appendLine("   Итоговое значение: $finalValue")
        }
        sb.appendLine()

        sb.appendLine("💪 ВЛИЯЕТ НА КАРТУ:")
        sb.appendLine("• ${getTypeName(card.type)} персонажа: ${getCharacterBonus(card.type, character)}")

        if (entity != null) {
            val relevantBuffs = getRelevantBuffs(card.effect, entity)
            if (relevantBuffs.isNotEmpty()) {
                sb.appendLine("• Активные баффы:")
                relevantBuffs.forEach { buff ->
                    sb.appendLine("   - ${getBuffName(buff.type)}: +${buff.value}")
                }
            }
        }
        sb.appendLine()

        sb.appendLine("🔗 СИНЕРГИИ:")
        val synergies = getSynergies(card.effect)
        if (synergies.isNotEmpty()) {
            synergies.forEach { synergy ->
                sb.appendLine("• $synergy")
            }
        } else {
            sb.appendLine("• Нет особых синергий")
        }

        return sb.toString()
    }

    private fun getTypeName(type: CardType): String = when (type) {
        CardType.POWER -> "Сила"
        CardType.AGILITY -> "Ловкость"
        CardType.MAGIC -> "Магия"
    }

    private fun getTypeDescription(type: CardType): String = when (type) {
        CardType.POWER -> "Карты силы эффективны против ловкости, но уязвимы к магии"
        CardType.AGILITY -> "Карты ловкости эффективны против магии, но уязвимы к силе"
        CardType.MAGIC -> "Карты магии эффективны против силы, но уязвимы к ловкости"
    }

    private fun getEffectDescription(effect: CardEffect): String = when (effect) {
        CardEffect.DMAGE -> "Наносит урон врагу"
        CardEffect.GUARD -> "Даёт временную защиту всем характеристикам"
        CardEffect.SHIEL -> "Создаёт щит, поглощающий урон"
        CardEffect.BLEED -> "Вызывает кровотечение (урон каждый ход)"
        CardEffect.HEALI -> "Восстанавливает здоровье"
        CardEffect.ATKBF -> "Усиливает следующую атаку"
        CardEffect.HEABF -> "Усиливает следующее лечение"
        CardEffect.SHIBF -> "Усиливает следующий щит"
        CardEffect.STRBF -> "Временно увеличивает силу"
        CardEffect.AGIBF -> "Временно увеличивает ловкость"
        CardEffect.MAGBF -> "Временно увеличивает магию"
        CardEffect.STRDB -> "Временно уменьшает силу врага"
        CardEffect.AGIDB -> "Временно уменьшает ловкость врага"
        CardEffect.MAGDB -> "Временно уменьшает магию врага"
        CardEffect.REGEN -> "Восстанавливает HP каждый ход"
        CardEffect.THORN -> "Наносит урон атакующему врагу"
        CardEffect.GOLDS -> "Создаёт щит пропорционально золоту"
        CardEffect.NOHL -> "Запрещает врагу лечиться"
        CardEffect.HEALA -> "Лечит всех (зависит от количества баффов)"
        CardEffect.DMAGA -> "Наносит урон всем (зависит от дебаффов)"
        CardEffect.SWAPH -> "Меняется HP с врагом"
        CardEffect.SACRF -> "Теряешь HP, враг теряет двойной урон"
        CardEffect.GOLDX -> "Тратишь золото, враг получает урон"
        CardEffect.PIERCE -> "Урон, игнорирующий щиты"

        // === ЭФФЕКТЫ БОССОВ ===
        CardEffect.BOSS_PAP -> "Легендарная: урон равен отсутствующему HP врага"
        CardEffect.BOSS_MOM -> "Легендарная: враг пропускает следующий ход"
        CardEffect.BOSS_SELF -> "Легендарная: обмен здоровьем с врагом"
    }

    private fun getCharacterBonus(type: CardType, character: Character): Int = when (type) {
        CardType.POWER -> character.strength
        CardType.AGILITY -> character.agility
        CardType.MAGIC -> character.magic
    }

    private fun getRelevantBuffs(effect: CardEffect, entity: BattleEntity): List<Buff> {
        return when (effect) {
            CardEffect.DMAGE -> entity.buffs.filter { it.type == BuffType.NEXT_ATTACK_BOOST }
            CardEffect.HEALI -> entity.buffs.filter { it.type == BuffType.NEXT_HEAL_BOOST }
            CardEffect.SHIEL -> entity.buffs.filter { it.type == BuffType.NEXT_SHIELD_BOOST }
            else -> emptyList()  // ← ЭТА СТРОКА ОБЯЗАТЕЛЬНА!
        }
    }

    private fun getBuffName(type: BuffType): String = when (type) {
        BuffType.NEXT_ATTACK_BOOST -> "Усиление атаки"
        BuffType.NEXT_HEAL_BOOST -> "Усиление лечения"
        BuffType.NEXT_SHIELD_BOOST -> "Усиление щита"
        BuffType.STRENGTH_BOOST -> "Усиление силы"
        BuffType.AGILITY_BOOST -> "Усиление ловкости"
        BuffType.MAGIC_BOOST -> "Усиление магии"
        BuffType.REGENERATION -> "Регенерация"
        BuffType.THORNS -> "Шипы"
    }

    private fun getSynergies(effect: CardEffect): List<String> {
        return when (effect) {
            CardEffect.DMAGE -> listOf(
                "Синергия с 'Усилением атаки' (ATKBF)",
                "Комбинируется с 'Кровотечением' для дополнительного урона",
                "Эффективна после 'Запрета лечения' врага"
            )
            CardEffect.HEALI -> listOf(
                "Синергия с 'Усилением лечения' (HEABF)",
                "Комбинируется с 'Регенерацией' для постоянного восстановления",
                "Полезна после получения урона"
            )
            CardEffect.SHIEL -> listOf(
                "Синергия с 'Усилением щита' (SHIBF)",
                "Комбинируется с 'Шипами' для контратаки",
                "Защищает от урона врага"
            )
            CardEffect.BLEED -> listOf(
                "Длительный урон (3 хода)",
                "Суммируется с прямым уроном",
                "Обходит щиты"
            )
            CardEffect.ATKBF -> listOf(
                "Усиливает следующую карту урона",
                "Исчезает после использования",
                "Комбинируется с картами высокого урона"
            )
            CardEffect.HEABF -> listOf(
                "Усиливает следующее лечение",
                "Исчезает после использования",
                "Комбинируется с картами большого лечения"
            )
            CardEffect.SHIBF -> listOf(
                "Усиливает следующий щит",
                "Исчезает после использования",
                "Комбинируется с картами большого щита"
            )
            CardEffect.REGEN -> listOf(
                "Восстанавливает HP каждый ход (3 хода)",
                "Не требует дополнительных действий",
                "Суммируется с прямым лечением"
            )
            CardEffect.THORN -> listOf(
                "Наносит урон при каждой атаке врага",
                "Эффективен с щитами",
                "Контратакует автоматически"
            )
            CardEffect.STRBF -> listOf(
                "Увеличивает урон карт силы",
                "Действует 3 хода",
                "Усиливает все карты силы"
            )
            CardEffect.AGIBF -> listOf(
                "Увеличивает эффективность карт ловкости",
                "Действует 3 хода",
                "Усиливает все карты ловкости"
            )
            CardEffect.MAGBF -> listOf(
                "Увеличивает эффективность карт магии",
                "Действует 3 хода",
                "Усиливает все карты магии"
            )
            CardEffect.STRDB -> listOf(
                "Ослабляет урон врага",
                "Действует 2 хода",
                "Снижает эффективность карт силы врага"
            )
            CardEffect.AGIDB -> listOf(
                "Ослабляет ловкость врага",
                "Действует 2 хода",
                "Снижает эффективность карт ловкости врага"
            )
            CardEffect.MAGDB -> listOf(
                "Ослабляет магию врага",
                "Действует 2 хода",
                "Снижает эффективность карт магии врага"
            )
            CardEffect.NOHL -> listOf(
                "Запрещает врагу лечиться",
                "Эффективен против регенерации",
                "Комбинируется с кровотечением"
            )
            CardEffect.HEALA -> listOf(
                "Лечит всех на количество баффов",
                "Эффективен при большом количестве баффов",
                "Может помочь врагу, если у него много баффов"
            )
            CardEffect.DMAGA -> listOf(
                "Наносит урон всем на количество дебаффов",
                "Эффективен при большом количестве дебаффов",
                "Может навредить себе"
            )
            CardEffect.SWAPH -> listOf(
                "Меняется HP с врагом",
                "Эффективен при низком HP врага",
                "Рискованная карта"
            )
            CardEffect.SACRF -> listOf(
                "Теряешь HP, враг теряет двойной урон",
                "Высокий риск, высокая награда",
                "Эффективен при низком HP"
            )
            CardEffect.GOLDX -> listOf(
                "Тратишь золото, враг получает урон",
                "Экономически невыгоден",
                "Использовать только в крайнем случае"
            )
            CardEffect.PIERCE -> listOf(
                "Игнорирует щиты врага",
                "Эффективен против защищённых врагов",
                "Прямой урон"
            )
            // === ЭФФЕКТЫ БОССОВ ===
            CardEffect.BOSS_PAP -> listOf(
                "Легендарная карта Отца",
                "Удар на количество потраченного здоровья",

            )
            CardEffect.BOSS_MOM -> listOf(
                "Легендарная карта Матери",
                "Полностью нейтрализует врага на 1 ход",

            )
            CardEffect.BOSS_SELF -> listOf(
                "Легендарная карта Чумного Доктора",
                "Обмен здоровьем с врагом",

            )
            else -> emptyList()  // ← ЭТА СТРОКА ОБЯЗАТЕЛЬНА!
        }


    }
}