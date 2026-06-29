package com.myname.trianglerotator

object LegendaryCards {
    val papCard = Card(
        id = "legendary_pap",
        titleText = "👹 Гнев отца",
        descriptionText = "Урон равен отсутствующему HP врага. Легендарная карта.",
        type = CardType.POWER,
        value = 0,
        effect = CardEffect.BOSS_PAP,
        isLegendary = true
    )

    val momCard = Card(
        id = "legendary_mom",
        titleText = "👺 Материнский запрет",
        descriptionText = "Оппонент пропускает следующий ход. Легендарная карта.",
        type = CardType.MAGIC,
        value = 0,
        effect = CardEffect.BOSS_MOM,
        isLegendary = true
    )

    val selfCard = Card(
        id = "legendary_self",
        titleText = "👻 Зеркало души",
        descriptionText = "Обмен здоровьем (только центральный слот). Легендарная карта.",
        type = CardType.MAGIC,
        value = 0,
        effect = CardEffect.BOSS_SELF,
        isLegendary = true
    )

    fun getCardForAct(act: Int): Card = when (act) {
        1 -> papCard
        2 -> momCard
        3 -> selfCard
        else -> papCard
    }
}