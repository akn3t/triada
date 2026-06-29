package com.myname.trianglerotator

object CardDatabase {

    /**
     * Все обычные карты игры (НЕ включает легендарные карты боссов).
     */
    val allCards: List<Card> = listOf(
        // === УРОН ===
        Card("atk_001", "Удар мечом", "Базовая атака", CardType.POWER, 4, CardEffect.DMAGE),
        Card("atk_002", "Быстрый выпад", "Ловкая атака", CardType.AGILITY, 5, CardEffect.DMAGE),
        Card("atk_003", "Огненный шар", "Магическая атака", CardType.MAGIC, 5, CardEffect.DMAGE),
        Card("atk_004", "Мощный удар", "Сильная атака", CardType.POWER, 6, CardEffect.DMAGE),
        Card("atk_005", "Точный выстрел", "Меткая атака", CardType.AGILITY, 7, CardEffect.DMAGE),
        Card("atk_006", "Молния", "Сильная магия", CardType.MAGIC, 7, CardEffect.DMAGE),
        Card("atk_007", "Сокрушение", "Мощнейший удар", CardType.POWER, 8, CardEffect.DMAGE),
        Card("atk_008", "Шквал стрел", "Множественная атака", CardType.AGILITY, 9, CardEffect.DMAGE),
        Card("atk_009", "Огненный шторм", "Высшая магия", CardType.MAGIC, 10, CardEffect.DMAGE),

        // === КРОВЬ И ПРОБОЙ ===
        Card("bleed_001", "Порез", "Кровотечение", CardType.AGILITY, 4, CardEffect.BLEED),
        Card("bleed_002", "Глубокая рана", "Сильное кровотечение", CardType.POWER, 6, CardEffect.BLEED),
        Card("pierce_001", "Пронзающий удар", "Игнорирует щит", CardType.POWER, 6, CardEffect.PIERCE),
        Card("pierce_002", "Магический пробой", "Игнорирует щит", CardType.MAGIC, 7, CardEffect.PIERCE),

        // === ДЕБАФФЫ ===
        Card("debuf_001", "Ослабление", "Снижает силу", CardType.MAGIC, 4, CardEffect.STRDB),
        Card("debuf_002", "Замедление", "Снижает ловкость", CardType.MAGIC, 4, CardEffect.AGIDB),
        Card("debuf_003", "Антимагия", "Снижает магию", CardType.MAGIC, 4, CardEffect.MAGDB),
        Card("debuf_004", "Проклятие", "Запрет лечения", CardType.MAGIC, 5, CardEffect.NOHL),

        // === ЗАЩИТА ===
        Card("def_001", "Щит", "Базовая защита", CardType.POWER, 4, CardEffect.SHIEL),
        Card("def_002", "Магический барьер", "Магическая защита", CardType.MAGIC, 5, CardEffect.SHIEL),
        Card("def_003", "Уклонение", "Ловкая защита", CardType.AGILITY, 5, CardEffect.SHIEL),
        Card("def_004", "Стальная стена", "Мощный щит", CardType.POWER, 6, CardEffect.SHIEL),
        Card("def_005", "Полная защита", "Все статы +", CardType.POWER, 7, CardEffect.GUARD),
        Card("def_006", "Зеркальный щит", "Сильный щит", CardType.MAGIC, 8, CardEffect.SHIEL),
        Card("def_007", "Ловкий уход", "Высокая защита", CardType.AGILITY, 9, CardEffect.SHIEL),

        // === ЛЕЧЕНИЕ ===
        Card("heal_001", "Лёгкое лечение", "Немного HP", CardType.MAGIC, 5, CardEffect.HEALI),
        Card("heal_002", "Зелье здоровья", "Среднее лечение", CardType.MAGIC, 7, CardEffect.HEALI),
        Card("heal_003", "Большое зелье", "Много HP", CardType.MAGIC, 9, CardEffect.HEALI),

        // === БАФФЫ ===
        Card("buff_001", "Ярость", "+к следующей атаке", CardType.POWER, 4, CardEffect.ATKBF),
        Card("buff_002", "Вдохновение", "+к следующему лечению", CardType.MAGIC, 4, CardEffect.HEABF),
        Card("buff_003", "Укрепление", "+к следующему щиту", CardType.POWER, 4, CardEffect.SHIBF),
        Card("buff_004", "Сила героя", "+сила на 3 хода", CardType.POWER, 3, CardEffect.STRBF),
        Card("buff_005", "Ловкость героя", "+ловкость на 3 хода", CardType.AGILITY, 3, CardEffect.AGIBF),
        Card("buff_006", "Магия героя", "+магия на 3 хода", CardType.MAGIC, 3, CardEffect.MAGBF),
        Card("buff_007", "Регенерация", "HP каждый ход", CardType.MAGIC, 4, CardEffect.REGEN),
        Card("buff_008", "Шипы", "Урон атакующему", CardType.POWER, 4, CardEffect.THORN),

        // === СПЕЦИАЛЬНЫЕ ===
        Card("spec_001", "Золотой щит", "Щит из золота", CardType.POWER, 3, CardEffect.GOLDS),
        Card("spec_003", "Жертва", "Теряешь HP, враг больше", CardType.POWER, 5, CardEffect.SACRF),
        Card("spec_004", "Золото за кровь", "Тратишь золото", CardType.MAGIC, 4, CardEffect.GOLDX)
    )

    /**
     * Возвращает карты, подходящие для текущего акта.
     * Фильтрует по значению карты (должно быть в диапазоне CardValueRange).
     * Исключает легендарные карты.
     */
    fun getCardsForCurrentAct(): List<Card> {
        val (min, max) = CardValueRange.getCurrentRange()
        return allCards.filter {
            !it.isLegendary && (it.value in min..max || it.value == 0)
        }
    }

    fun getCardById(id: String): Card? = allCards.find { it.id == id }
}