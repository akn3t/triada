package com.myname.trianglerotator

data class BattleEntity(
    val name: String,
    var currentHp: Int,
    var maxHp: Int,
    var gold: Int = 0,
    var strength: Int = 0,
    var agility: Int = 0,
    var magic: Int = 0,
    var tempHp: Int = 0,   // Временное HP от карт (держится до конца боя)
    var shield: Int = 0,   // Щит (сбрасывается в начале следующего хода)
    val buffs: MutableList<Buff> = mutableListOf(),
    val debuffs: MutableList<Debuff> = mutableListOf()
) {
    /**
     * Эффективное значение характеристики с учётом баффов и дебаффов.
     */
    fun getEffectiveStat(type: CardType): Int {
        val base = when (type) {
            CardType.POWER -> strength
            CardType.AGILITY -> agility
            CardType.MAGIC -> magic
        }
        val bonus = when (type) {
            CardType.POWER -> buffs.filter { it.type == BuffType.STRENGTH_BOOST }.sumOf { it.value }
            CardType.AGILITY -> buffs.filter { it.type == BuffType.AGILITY_BOOST }.sumOf { it.value }
            CardType.MAGIC -> buffs.filter { it.type == BuffType.MAGIC_BOOST }.sumOf { it.value }
        }
        val debuff = when (type) {
            CardType.POWER -> debuffs.filter { it.type == DebuffType.STRENGTH_REDUCTION }.sumOf { it.value }
            CardType.AGILITY -> debuffs.filter { it.type == DebuffType.AGILITY_REDUCTION }.sumOf { it.value }
            CardType.MAGIC -> debuffs.filter { it.type == DebuffType.MAGIC_REDUCTION }.sumOf { it.value }
        }
        return (base + bonus - debuff).coerceAtLeast(0)
    }

    /**
     * Получение урона. Приоритет: щит → tempHp → currentHp.
     * @param pierceShield количество урона, игнорирующего щит.
     */
    /**
     * Получение урона с приоритетом поглощения.
     *
     * Порядок поглощения урона:
     * 1. 🛡️ Щит (shield) — поглощает обычный урон, игнорируется пробоем
     * 2. 💚 Временное HP (tempHp) — поглощает и обычный, и пробивающий урон
     * 3. ⬛ Основное HP (currentHp) — получает всё, что не поглотилось выше
     *
     * @param damage общий урон
     * @param pierceShield часть урона, которая ИГНОРИРУЕТ щит (но проходит через tempHp)
     * @return общий нанесённый урон
     */
    fun takeDamage(damage: Int, pierceShield: Int = 0): Int {
        if (damage <= 0) return 0
        var remaining = damage

        // Разделяем урон на пробивающий и обычный
        val piercing = minOf(pierceShield, remaining)
        val blocked = remaining - piercing  // Эта часть может быть поглощена щитом

        // 1. Щит поглощает только НЕпробивающий урон
        if (blocked > 0 && shield > 0) {
            val shieldAbsorbed = minOf(shield, blocked)
            shield -= shieldAbsorbed
            remaining -= shieldAbsorbed
        }

        // 2. Временное HP поглощает ЛЮБОЙ оставшийся урон (включая пробивающий)
        if (remaining > 0 && tempHp > 0) {
            val tempAbsorbed = minOf(tempHp, remaining)
            tempHp -= tempAbsorbed
            remaining -= tempAbsorbed
        }

        // 3. Остаток идёт в основное HP
        if (remaining > 0) {
            currentHp = (currentHp - remaining).coerceAtLeast(0)
        }

        return damage
    }

    /** Лечение только основного HP (не выше maxHp) */
    fun heal(amount: Int): Int {
        if (amount <= 0) return 0
        val actual = minOf(amount, maxHp - currentHp)
        currentHp += actual
        return actual
    }

    /** Добавить временное HP (от карт лечения, держится до конца боя) */
    fun addTempHp(amount: Int) {
        if (amount > 0) tempHp += amount
    }

    /** Добавить щит (держится до конца следующего хода) */
    fun addShield(amount: Int) {
        if (amount > 0) shield += amount
    }

    /** Сбросить щит (вызывается в начале следующего хода) */
    fun resetShield() {
        shield = 0
    }

    fun canHeal(): Boolean = debuffs.none { it.type == DebuffType.NO_HEAL }

    fun getBuffCount(): Int = buffs.size + (if (shield > 0) 1 else 0)
    fun getDebuffCount(): Int = debuffs.size

    fun isAlive(): Boolean = currentHp > 0

    fun tickBuffs() {
        buffs.forEach { it.remainingTurns-- }
        buffs.removeAll { it.remainingTurns <= 0 }
        debuffs.forEach { it.remainingTurns-- }
        debuffs.removeAll { it.remainingTurns <= 0 }
    }
}

enum class BuffType {
    NEXT_ATTACK_BOOST, NEXT_HEAL_BOOST, NEXT_SHIELD_BOOST,
    STRENGTH_BOOST, AGILITY_BOOST, MAGIC_BOOST,
    REGENERATION, THORNS
}

enum class DebuffType {
    BLEEDING, NO_HEAL,
    STRENGTH_REDUCTION, AGILITY_REDUCTION, MAGIC_REDUCTION,
    SKIP_TURN,           // ← должно быть
    BLOCK_CENTER_SLOT    // ← должно быть
}

data class Buff(
    val type: BuffType,
    val value: Int,
    var remainingTurns: Int,
    val sourceCardType: CardType? = null
)

data class Debuff(
    val type: DebuffType,
    val value: Int,
    var remainingTurns: Int
)