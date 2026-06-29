package com.myname.trianglerotator

object EffectApplier {
    data class EffectResult(
        val cardName: String,
        val description: String,
        val playerHpChange: Int = 0,
        val enemyHpChange: Int = 0
    )

    fun applyEffect(card: Card, caster: BattleEntity, self: BattleEntity, enemy: BattleEntity): EffectResult {
        val characterBonus = if (card.isLegendary) 0 else caster.getEffectiveStat(card.type)
        var finalValue = card.value + characterBonus

        // === МОДИФИКАТОР СЛОЖНОСТИ ДЛЯ КАРТ ВРАГА ===
        if (caster == BattleEngine.enemy) {
            val mult = if (MapProgress.isBossFloor()) {
                MapProgress.difficulty.bossCardMult
            } else {
                MapProgress.difficulty.enemyCardMult
            }
            finalValue = (finalValue * mult).toInt().coerceAtLeast(1)
        }

        return when (card.effect) {

            CardEffect.BOSS_PAP -> applyBossPap(card, enemy)
            CardEffect.BOSS_MOM -> applyBossMom(card, self, enemy)
            CardEffect.BOSS_SELF -> applyBossSelf(card, self, enemy)


            CardEffect.DMAGE -> applyDamage(card, finalValue, caster, self, enemy)
            CardEffect.BLEED -> applyBleed(card, finalValue, enemy)
            CardEffect.STRDB -> applyStatReduction(card, finalValue, enemy, DebuffType.STRENGTH_REDUCTION, "силу")
            CardEffect.AGIDB -> applyStatReduction(card, finalValue, enemy, DebuffType.AGILITY_REDUCTION, "ловкость")
            CardEffect.MAGDB -> applyStatReduction(card, finalValue, enemy, DebuffType.MAGIC_REDUCTION, "магию")
            CardEffect.NOHL -> applyNoHeal(card, finalValue, enemy)
            CardEffect.PIERCE -> applyPierce(card, finalValue, enemy)
            CardEffect.GUARD -> applyGuard(card, finalValue, self)
            CardEffect.SHIEL -> applyShield(card, finalValue, self)
            CardEffect.HEALI -> applyHeal(card, finalValue, self)
            CardEffect.ATKBF -> applyNextBuff(card, finalValue, self, BuffType.NEXT_ATTACK_BOOST, "атаки")
            CardEffect.HEABF -> applyNextBuff(card, finalValue, self, BuffType.NEXT_HEAL_BOOST, "лечения")
            CardEffect.SHIBF -> applyNextBuff(card, finalValue, self, BuffType.NEXT_SHIELD_BOOST, "щита")
            CardEffect.STRBF -> applyStatBoost(card, finalValue, self, BuffType.STRENGTH_BOOST, "силы")
            CardEffect.AGIBF -> applyStatBoost(card, finalValue, self, BuffType.AGILITY_BOOST, "ловкости")
            CardEffect.MAGBF -> applyStatBoost(card, finalValue, self, BuffType.MAGIC_BOOST, "магии")
            CardEffect.REGEN -> applyRegen(card, finalValue, self)
            CardEffect.THORN -> applyThorns(card, finalValue, self)
            CardEffect.GOLDS -> applyGoldShield(card, self)
            CardEffect.HEALA -> applyHealAll(card, self, enemy)
            CardEffect.DMAGA -> applyDamageAll(card, self, enemy)
            CardEffect.SWAPH -> applySwapHp(card, self, enemy)
            CardEffect.SACRF -> applySacrifice(card, finalValue, self, enemy)
            CardEffect.GOLDX -> applyGoldExchange(card, finalValue, self, enemy)
        }
    }

    private fun applyDamage(card: Card, value: Int, caster: BattleEntity, self: BattleEntity, enemy: BattleEntity): EffectResult {
        val atkBuff = self.buffs.find { it.type == BuffType.NEXT_ATTACK_BOOST }
        val buffBonus = atkBuff?.value ?: 0
        val totalDamage = value + buffBonus
        if (atkBuff != null) self.buffs.remove(atkBuff)

        val thorns = enemy.buffs.find { it.type == BuffType.THORNS }
        if (thorns != null) self.takeDamage(thorns.value)

        enemy.takeDamage(totalDamage)
        val desc = if (buffBonus > 0) "💥 $totalDamage урона (база $value + бафф +$buffBonus)" else "💥 $totalDamage урона"
        return EffectResult(card.titleText, desc, enemyHpChange = -totalDamage)
    }

    private fun applyBleed(card: Card, value: Int, enemy: BattleEntity): EffectResult {
        enemy.debuffs.add(Debuff(DebuffType.BLEEDING, value, 3))
        return EffectResult(card.titleText, "🩸 Кровотечение $value/ход (3 хода)")
    }

    private fun applyStatReduction(card: Card, value: Int, enemy: BattleEntity, type: DebuffType, stat: String): EffectResult {
        enemy.debuffs.add(Debuff(type, value, 2))
        return EffectResult(card.titleText, "⬇️ -$value $stat (2 хода)")
    }

    private fun applyNoHeal(card: Card, value: Int, enemy: BattleEntity): EffectResult {
        enemy.debuffs.add(Debuff(DebuffType.NO_HEAL, 0, value))
        return EffectResult(card.titleText, "⛔ Запрет лечения ($value ходов)")
    }

    private fun applyPierce(card: Card, value: Int, enemy: BattleEntity): EffectResult {
        val tempBefore = enemy.tempHp
        val hpBefore = enemy.currentHp
        val shieldBefore = enemy.shield

        enemy.takeDamage(value, pierceShield = value)

        val shieldIgnored = shieldBefore - enemy.shield
        val tempLost = tempBefore - enemy.tempHp
        val hpLost = hpBefore - enemy.currentHp

        val desc = buildString {
            append("🗡️ Пробой! $value урона")
            val parts = mutableListOf<String>()
            if (shieldIgnored > 0) parts.add("🛡️ щит проигнорирован (-$shieldIgnored)")
            if (tempLost > 0) parts.add("💚 -$tempLost tempHP")
            if (hpLost > 0) parts.add("⬛ -$hpLost HP")
            if (parts.isNotEmpty()) {
                append(" (")
                append(parts.joinToString(", "))
                append(")")
            }
        }

        return EffectResult(card.titleText, desc, enemyHpChange = -value)
    }

    private fun applyGuard(card: Card, value: Int, self: BattleEntity): EffectResult {
        val boost = value / 3
        self.buffs.add(Buff(BuffType.STRENGTH_BOOST, boost, 2))
        self.buffs.add(Buff(BuffType.AGILITY_BOOST, boost, 2))
        self.buffs.add(Buff(BuffType.MAGIC_BOOST, boost, 2))
        return EffectResult(card.titleText, "🛡️ Защита! Все статы +$boost (2 хода)")
    }

    private fun applyShield(card: Card, value: Int, self: BattleEntity): EffectResult {
        val buff = self.buffs.find { it.type == BuffType.NEXT_SHIELD_BOOST }
        val bonus = buff?.value ?: 0
        val total = value + bonus
        if (buff != null) self.buffs.remove(buff)
        self.addShield(total)
        val desc = if (bonus > 0) "🔰 +$total щита [база $value + бафф +$bonus]" else "🔰 +$total щита"
        return EffectResult(card.titleText, desc)
    }

    private fun applyHeal(card: Card, value: Int, self: BattleEntity): EffectResult {
        if (!self.canHeal()) return EffectResult(card.titleText, "❌ Лечение заблокировано!")
        val buff = self.buffs.find { it.type == BuffType.NEXT_HEAL_BOOST }
        val bonus = buff?.value ?: 0
        val total = value + bonus
        if (buff != null) self.buffs.remove(buff)
        self.addTempHp(total)
        val desc = if (bonus > 0) "❤️ +$total HP [база $value + бафф +$bonus]" else "❤️ +$total HP"
        return EffectResult(card.titleText, desc)
    }

    private fun applyNextBuff(card: Card, value: Int, self: BattleEntity, bt: BuffType, name: String): EffectResult {
        self.buffs.add(Buff(bt, value, 1))
        return EffectResult(card.titleText, "⬆️ +$value к следующей $name")
    }

    private fun applyStatBoost(card: Card, value: Int, self: BattleEntity, bt: BuffType, stat: String): EffectResult {
        self.buffs.add(Buff(bt, value, 3))
        return EffectResult(card.titleText, "💪 +$value $stat (3 хода)")
    }

    private fun applyRegen(card: Card, value: Int, self: BattleEntity): EffectResult {
        // === ПРОВЕРЯЕМ БАФФ "+К СЛЕДУЮЩЕМУ ЛЕЧЕНИЮ" ===
        val healBuff = self.buffs.find { it.type == BuffType.NEXT_HEAL_BOOST }
        val bonus = healBuff?.value ?: 0
        val totalValue = value + bonus

        // Удаляем бафф после использования (он одноразовый)
        if (healBuff != null) self.buffs.remove(healBuff)

        self.buffs.add(Buff(BuffType.REGENERATION, totalValue, 3, sourceCardType = card.type))
        val desc = if (bonus > 0) "💚 Реген +$totalValue/ход (3 хода) [база $value + бафф +$bonus]" else "💚 Реген +$totalValue/ход (3 хода)"
        return EffectResult(card.titleText, desc)
    }

    private fun applyThorns(card: Card, value: Int, self: BattleEntity): EffectResult {
        self.buffs.add(Buff(BuffType.THORNS, value, 3, sourceCardType = card.type))
        return EffectResult(card.titleText, "🌵 Шипы $value (3 хода)")
    }

    private fun applyGoldShield(card: Card, self: BattleEntity): EffectResult {
        val gs = self.gold * card.value / 10
        self.addShield(gs)
        return EffectResult(card.titleText, "💰🛡️ Щит из золота +$gs")
    }

    private fun applyHealAll(card: Card, self: BattleEntity, enemy: BattleEntity): EffectResult {
        val sb = self.getBuffCount()
        val eb = enemy.getBuffCount()
        val sh = if (self.canHeal()) { self.addTempHp(sb * card.value); sb * card.value } else 0
        val eh = if (enemy.canHeal()) { enemy.addTempHp(eb * card.value); eb * card.value } else 0
        return EffectResult(card.titleText, "❤️👥 Лечение: игрок +$sh ($sb баффов), враг +$eh ($eb баффов)")
    }

    private fun applyDamageAll(card: Card, self: BattleEntity, enemy: BattleEntity): EffectResult {
        val sd = self.getDebuffCount() * card.value
        val ed = enemy.getDebuffCount() * card.value
        if (sd > 0) self.takeDamage(sd)
        if (ed > 0) enemy.takeDamage(ed)
        return EffectResult(card.titleText, "💥👥 Урон: игрок -$sd ($sd дебаффов), враг -$ed ($ed дебаффов)")
    }

    private fun applySwapHp(card: Card, self: BattleEntity, enemy: BattleEntity): EffectResult {
        val t = self.currentHp
        self.currentHp = enemy.currentHp
        enemy.currentHp = t
        return EffectResult(card.titleText, "🔄 Обмен HP!")
    }

    private fun applySacrifice(card: Card, value: Int, self: BattleEntity, enemy: BattleEntity): EffectResult {
        self.takeDamage(value)
        enemy.takeDamage(value * 2)
        return EffectResult(card.titleText, "☠️ Жертва: -$value / -${value * 2}")
    }

    private fun applyGoldExchange(card: Card, value: Int, self: BattleEntity, enemy: BattleEntity): EffectResult {
        val gl = minOf(self.gold, value * 10)
        self.gold -= gl
        enemy.takeDamage(value)
        return EffectResult(card.titleText, "💰↔❤️ -$gl золота, враг -$value HP")
    }


    /**
     * PAP: Урон равен отсутствующему HP врага (maxHp - currentHp).
     */
    private fun applyBossPap(card: Card, enemy: BattleEntity): EffectResult {
        val missingHp = enemy.maxHp - enemy.currentHp
        if (missingHp <= 0) {
            return EffectResult(card.titleText, "👹 Гнев отца: враг уже при полном здоровье!", enemyHpChange = 0)
        }
        enemy.takeDamage(missingHp)
        return EffectResult(card.titleText, "👹 Гнев отца: $missingHp урона (столько, сколько не хватает HP)!", enemyHpChange = -missingHp)
    }

    /**
     * MOM: Оппонент пропускает следующий ход.
     */
    private fun applyBossMom(card: Card, self: BattleEntity, enemy: BattleEntity): EffectResult {
        // Добавляем дебафф "Пропуск хода" на 1 ход
        enemy.debuffs.add(Debuff(DebuffType.SKIP_TURN, 1, 1))
        return EffectResult(card.titleText, "👺 Материнский запрет: оппонент пропустит следующий ход!")
    }

    /**
     * SELF: Обмен здоровьем (работает только из центрального слота).
     */
    private fun applyBossSelf(card: Card, self: BattleEntity, enemy: BattleEntity): EffectResult {
        val tempSelf = self.currentHp
        self.currentHp = enemy.currentHp
        enemy.currentHp = tempSelf
        return EffectResult(card.titleText, "👻 Зеркало души: обмен здоровьем!")
    }


}