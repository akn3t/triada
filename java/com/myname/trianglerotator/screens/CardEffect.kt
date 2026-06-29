package com.myname.trianglerotator

enum class EffectDirection(val symbol: String, val displayName: String) {
    DOWN("↓", "На себя"),
    UP("↑", "На врага"),
    BOTH("↕", "На обоих")
}

enum class CardEffect(
    val code: String,
    val displayName: String,
    val target: EffectTarget,
    val direction: EffectDirection,
    val description: String,
    val category: EffectCategory = EffectCategory.NEUTRAL
) {
    // === НА ВРАГА (7 эффектов) ===
    DMAGE("dmg_", "Урон", EffectTarget.ENEMY, EffectDirection.UP,
        "Наносит урон врагу", EffectCategory.NEUTRAL),
    BLEED("bleed", "Кровотечение", EffectTarget.ENEMY, EffectDirection.UP,
        "Вызывает кровотечение", EffectCategory.DEBUFF),
    STRDB("strdb", "Сила-", EffectTarget.ENEMY, EffectDirection.UP,
        "Уменьшает силу врага", EffectCategory.DEBUFF),
    AGIDB("agidb", "Ловкость-", EffectTarget.ENEMY, EffectDirection.UP,
        "Уменьшает ловкость врага", EffectCategory.DEBUFF),
    MAGDB("magdb", "Магия-", EffectTarget.ENEMY, EffectDirection.UP,
        "Уменьшает магию врага", EffectCategory.DEBUFF),
    NOHL("noheal", "Запрет лечения", EffectTarget.ENEMY, EffectDirection.UP,
        "Враг не может лечиться X ходов", EffectCategory.DEBUFF),
    PIERCE("pierce", "Пробой щита", EffectTarget.ENEMY, EffectDirection.UP,
        "Урон + игнорирование щитов", EffectCategory.NEUTRAL),

    // === НА СЕБЯ (12 эффектов) ===
    GUARD("guard", "Защита", EffectTarget.SELF, EffectDirection.DOWN,
        "Даёт защиту", EffectCategory.BUFF),
    SHIEL("shiel", "Щит", EffectTarget.SELF, EffectDirection.DOWN,
        "Даёт щит", EffectCategory.BUFF),
    HEALI("heali", "Лечение", EffectTarget.SELF, EffectDirection.DOWN,
        "Восстанавливает HP", EffectCategory.NEUTRAL),
    ATKBF("atkbf", "Атака+", EffectTarget.SELF, EffectDirection.DOWN,
        "+к следующей атаке", EffectCategory.BUFF),
    HEABF("heabf", "Лечение+", EffectTarget.SELF, EffectDirection.DOWN,
        "+к следующему лечению", EffectCategory.BUFF),
    SHIBF("shibf", "Щит+", EffectTarget.SELF, EffectDirection.DOWN,
        "+к следующему щиту", EffectCategory.BUFF),
    STRBF("strbf", "Сила+", EffectTarget.SELF, EffectDirection.DOWN,
        "Увеличивает силу", EffectCategory.BUFF),
    AGIBF("agibf", "Ловкость+", EffectTarget.SELF, EffectDirection.DOWN,
        "Увеличивает ловкость", EffectCategory.BUFF),
    MAGBF("magbf", "Магия+", EffectTarget.SELF, EffectDirection.DOWN,
        "Увеличивает магию", EffectCategory.BUFF),
    REGEN("regen", "Регенерация", EffectTarget.SELF, EffectDirection.DOWN,
        "Лечит каждый ход", EffectCategory.BUFF),
    THORN("thorn", "Шипы", EffectTarget.SELF, EffectDirection.DOWN,
        "Враг получает урон при атаке", EffectCategory.BUFF),
    GOLDS("golds", "Золотой щит", EffectTarget.SELF, EffectDirection.DOWN,
        "Щит пропорционально золоту", EffectCategory.BUFF),

    // === НА ОБОИХ (5 эффектов) ===
    HEALA("heala", "Лечит всех", EffectTarget.BOTH, EffectDirection.BOTH,
        "Лечит на количество их баффов", EffectCategory.NEUTRAL),
    DMAGA("dmaga", "Урон всем", EffectTarget.BOTH, EffectDirection.BOTH,
        "Урон на количество их дебаффов", EffectCategory.NEUTRAL),
    SWAPH("swaph", "Обмен HP", EffectTarget.ENEMY, EffectDirection.BOTH,
        "Меняется здоровьем с врагом", EffectCategory.NEUTRAL),
    SACRF("sacrf", "Жертва", EffectTarget.BOTH, EffectDirection.BOTH,
        "Игрок -X HP, враг -2X HP", EffectCategory.NEUTRAL),
    GOLDX("goldx", "Золото↔HP", EffectTarget.BOTH, EffectDirection.BOTH,
        "Игрок -X золота, враг -X HP", EffectCategory.NEUTRAL),

    // === ЭФФЕКТЫ БОССОВ (3 эффекта) ===
    BOSS_PAP("boss_pap", "Гнев отца", EffectTarget.ENEMY, EffectDirection.UP,
        "Урон равен отсутствующему HP врага", EffectCategory.NEUTRAL),
    BOSS_MOM("boss_mom", "Материнский запрет", EffectTarget.ENEMY, EffectDirection.UP,
        "Оппонент пропускает ход", EffectCategory.DEBUFF),
    BOSS_SELF("boss_self", "Зеркало души", EffectTarget.BOTH, EffectDirection.BOTH,
        "Обмен здоровьем", EffectCategory.NEUTRAL);

    companion object {
        fun fromCode(code: String): CardEffect? = values().find { it.code == code }
    }
}