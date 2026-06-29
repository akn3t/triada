package com.myname.trianglerotator

/**
 * Система случайных событий на карте.
 * Чтобы добавить новое событие — просто добавь элемент в allEvents.
 */

/**
 * Тип события (определяет UI).
 */
enum class EventType {
    SIMPLE,          // Одна кнопка "OK" (эффект уже применён)
    CHOICE_STAT,     // Выбор характеристики (+/- к силе/ловкости/магии)
    CHOICE_OPTION,   // Две опции на выбор (например: "+1 сила" ИЛИ "золото")
    CHOICE_CARD,     // Выбор карты из нескольких
    AUTO_NEGATIVE,   // Автоматический негатив (карманники, потеря карты)
    SKIP_AVAILABLE   // Можно пропустить (лотерея, скачки)
}

/**
 * Описание случайного события.
 */
data class RandomEvent(
    val id: String,
    val title: String,
    val description: String,
    val imageResId: Int,  // R.drawable.event_xxx
    val type: EventType,
    val apply: (RandomEventContext) -> EventResult
)

/**
 * Контекст для применения события (всё, что может понадобиться).
 */
data class RandomEventContext(
    val player: BattleEntity,
    val currentAct: Int,
    val currentFloor: Int
)

/**
 * Результат применения события.
 */
data class EventResult(
    val message: String,
    val positive: Boolean = true
)

/**
 * Менеджер всех случайных событий.
 */
object RandomEventManager {

    /**
     * Список ВСЕХ возможных событий.
     * Добавляй новые события сюда!
     */
    val allEvents: List<RandomEvent> = listOf(

        // === ПРОСТЫЕ СОБЫТИЯ (одна кнопка) ===

        RandomEvent(
            id = "found_wallet",
            title = "💰 Нашёл кошелёк!",
            description = "На дороге валяется кошелёк. Внутри звенят монеты!",
            imageResId = R.drawable.event_found_wallet,
            type = EventType.SIMPLE,
            apply = { ctx ->
                val gold = (20..50).random()
                ctx.player.gold += gold
                EventResult("Получено $gold золота!", positive = true)
            }
        ),

        RandomEvent(
            id = "lost_wallet",
            title = "💸 Потерял кошелёк!",
            description = "Дыра в кармане... Деньги куда-то пропали.",
            imageResId = R.drawable.event_lost_wallet,
            type = EventType.SIMPLE,
            apply = { ctx ->
                val loss = (10..80).random().coerceAtMost(ctx.player.gold)
                ctx.player.gold -= loss
                EventResult("Потеряно $loss золота...", positive = false)
            }
        ),

        // === СТАТ-МОДИФИКАЦИИ (фиксированные) ===

        RandomEvent(
            id = "material_values",
            title = "⚖️ Материальные ценности",
            description = "Ты увлёкся материальным в ущерб духовному.",
            imageResId = R.drawable.event_material,
            type = EventType.SIMPLE,
            apply = { ctx ->
                ctx.player.strength += 1
                ctx.player.agility += 1
                ctx.player.magic -= 2
                EventResult("+1 Сила, +1 Ловкость, -2 Магия", positive = true)
            }
        ),

        RandomEvent(
            id = "destruction_magic",
            title = "🔥 Магия разрушения",
            description = "Ты познал разрушительную силу магии.",
            imageResId = R.drawable.event_destruction,
            type = EventType.SIMPLE,
            apply = { ctx ->
                ctx.player.strength += 1
                ctx.player.agility -= 2
                ctx.player.magic += 1
                EventResult("+1 Сила, -2 Ловкость, +1 Магия", positive = true)
            }
        ),

        RandomEvent(
            id = "elegance",
            title = "💃 Элегантность",
            description = "Грация и изящество стали твоими спутниками.",
            imageResId = R.drawable.event_elegance,
            type = EventType.SIMPLE,
            apply = { ctx ->
                ctx.player.strength -= 2
                ctx.player.agility += 1
                ctx.player.magic += 1
                EventResult("-2 Сила, +1 Ловкость, +1 Магия", positive = true)
            }
        ),

        // === ВЫБОР ХАРАКТЕРИСТИКИ (3 кнопки) ===

        RandomEvent(
            id = "sudden_talent",
            title = "✨ Внезапный талант",
            description = "Ты обнаружил в себе скрытый дар. К какой характеристике +1?",
            imageResId = R.drawable.event_talent,
            type = EventType.CHOICE_STAT,
            apply = { ctx -> EventResult("Выбери характеристику") }
        ),

        RandomEvent(
            id = "sudden_illness",
            title = "🤒 Внезапная болячка",
            description = "Недуг свалил тебя. К какой характеристике -1?",
            imageResId = R.drawable.event_illness,
            type = EventType.CHOICE_STAT,
            apply = { ctx -> EventResult("Выбери характеристику") }
        ),

        // === ВЫБОР ИЗ ДВУХ ОПЦИЙ ===

        RandomEvent(
            id = "gym",
            title = "🏋️ Качалка",
            description = "Тренажёрный зал! Качать мышцы или заработать?",
            imageResId = R.drawable.event_gym,
            type = EventType.CHOICE_OPTION,
            apply = { ctx -> EventResult("+1 Сила ИЛИ ${ctx.currentAct * 150} золота") }
        ),

        RandomEvent(
            id = "gymnastics",
            title = "🤸 Гимнастика",
            description = "Спортивный зал! Тренироваться или заработать?",
            imageResId = R.drawable.event_gymnastics,
            type = EventType.CHOICE_OPTION,
            apply = { ctx -> EventResult("+1 Ловкость ИЛИ ${ctx.currentAct * 150} золота") }
        ),

        RandomEvent(
            id = "meditation",
            title = "🧘 Медитация",
            description = "Тихое место для медитации. Практиковать или заработать?",
            imageResId = R.drawable.event_meditation,
            type = EventType.CHOICE_OPTION,
            apply = { ctx -> EventResult("+1 Магия ИЛИ ${ctx.currentAct * 150} золота") }
        ),

        RandomEvent(
            id = "weakling",
            title = "💪 Хилый",
            description = "Ты чувствуешь слабость. Терять силу или платить?",
            imageResId = R.drawable.event_weakling,
            type = EventType.CHOICE_OPTION,
            apply = { ctx -> EventResult("-1 Сила ИЛИ -150 золота") }
        ),

        RandomEvent(
            id = "slippery_floor",
            title = "🧼 Скользкий пол",
            description = "Опасно! Терять ловкость или платить?",
            imageResId = R.drawable.event_slippery,
            type = EventType.CHOICE_OPTION,
            apply = { ctx -> EventResult("-1 Ловкость ИЛИ -150 золота") }
        ),

        RandomEvent(
            id = "sinful_thoughts",
            title = "😈 Греховные мысли",
            description = "Соблазны одолевают. Терять магию или платить?",
            imageResId = R.drawable.event_sinful,
            type = EventType.CHOICE_OPTION,
            apply = { ctx -> EventResult("-1 Магия ИЛИ -150 золота") }
        ),

        // === БОЛЬНИЦА ===

        RandomEvent(
            id = "hospital",
            title = "🏥 Больница",
            description = "Местный лекарь предлагает помощь. Что выбрать?",
            imageResId = R.drawable.event_hospital,
            type = EventType.CHOICE_OPTION,
            apply = { ctx -> EventResult("Полное HP ИЛИ +10 max HP") }
        ),

        // === АВТОМАТИЧЕСКИЕ НЕГАТИВЫ ===

        RandomEvent(
            id = "pickpockets",
            title = "🦹 Карманники!",
            description = "В толпе тебя обокрали!",
            imageResId = R.drawable.event_pickpockets,
            type = EventType.AUTO_NEGATIVE,
            apply = { ctx ->
                val loss = (1..300).random().coerceAtMost(ctx.player.gold)
                ctx.player.gold -= loss
                EventResult("Украдено $loss золота!", positive = false)
            }
        ),

        RandomEvent(
            id = "hole_pocket",
            title = "🕳️ Дырявый карман",
            description = "О нет! Одна из твоих карт выпала и потерялась...",
            imageResId = R.drawable.event_hole_pocket,
            type = EventType.AUTO_NEGATIVE,
            apply = { ctx ->
                val allCards = CardInventory.getAllCards() + CardHand.getAllCards()
                if (allCards.isEmpty()) {
                    EventResult("Карт нет — терять нечего!", positive = true)
                } else {
                    val lost = allCards.random()
                    val card = lost.getCard()
                    if (CardInventory.getAllCards().any { it.instanceId == lost.instanceId }) {
                        CardInventory.removeCard(lost.instanceId)
                    } else {
                        CardHand.removeCard(lost.instanceId)
                    }
                    EventResult("Потеряна карта: ${card?.titleText ?: "?"}", positive = false)
                }
            }
        )
    )

    /**
     * Выбирает случайное событие.
     */
    fun getRandomEvent(): RandomEvent = allEvents.random()

    /**
     * Применяет событие по ID с дополнительными параметрами выбора.
     */
    fun applyChoice(
        eventId: String,
        ctx: RandomEventContext,
        choiceIndex: Int
    ): EventResult {
        return when (eventId) {
            // Выбор характеристики (+1)
            "sudden_talent" -> {
                when (choiceIndex) {
                    0 -> { ctx.player.strength += 1; EventResult("+1 Сила") }
                    1 -> { ctx.player.agility += 1; EventResult("+1 Ловкость") }
                    2 -> { ctx.player.magic += 1; EventResult("+1 Магия") }
                    else -> EventResult("Ошибка")
                }
            }
            // Выбор характеристики (-1)
            "sudden_illness" -> {
                when (choiceIndex) {
                    0 -> { ctx.player.strength -= 1; EventResult("-1 Сила", positive = false) }
                    1 -> { ctx.player.agility -= 1; EventResult("-1 Ловкость", positive = false) }
                    2 -> { ctx.player.magic -= 1; EventResult("-1 Магия", positive = false) }
                    else -> EventResult("Ошибка")
                }
            }
            // Качалка
            "gym" -> {
                if (choiceIndex == 0) {
                    ctx.player.strength += 1
                    EventResult("+1 Сила")
                } else {
                    ctx.player.gold += ctx.currentAct * 150
                    EventResult("+${ctx.currentAct * 150} золота")
                }
            }
            // Гимнастика
            "gymnastics" -> {
                if (choiceIndex == 0) {
                    ctx.player.agility += 1
                    EventResult("+1 Ловкость")
                } else {
                    ctx.player.gold += ctx.currentAct * 150
                    EventResult("+${ctx.currentAct * 150} золота")
                }
            }
            // Медитация
            "meditation" -> {
                if (choiceIndex == 0) {
                    ctx.player.magic += 1
                    EventResult("+1 Магия")
                } else {
                    ctx.player.gold += ctx.currentAct * 150
                    EventResult("+${ctx.currentAct * 150} золота")
                }
            }
            // Хилый (-1 сила или -150 золота)
            "weakling" -> {
                if (choiceIndex == 0) {
                    ctx.player.strength -= 1
                    EventResult("-1 Сила", positive = false)
                } else {
                    val loss = 150.coerceAtMost(ctx.player.gold)
                    ctx.player.gold -= loss
                    EventResult("-$loss золота", positive = false)
                }
            }
            // Скользкий пол
            "slippery_floor" -> {
                if (choiceIndex == 0) {
                    ctx.player.agility -= 1
                    EventResult("-1 Ловкость", positive = false)
                } else {
                    val loss = 150.coerceAtMost(ctx.player.gold)
                    ctx.player.gold -= loss
                    EventResult("-$loss золота", positive = false)
                }
            }
            // Греховные мысли
            "sinful_thoughts" -> {
                if (choiceIndex == 0) {
                    ctx.player.magic -= 1
                    EventResult("-1 Магия", positive = false)
                } else {
                    val loss = 150.coerceAtMost(ctx.player.gold)
                    ctx.player.gold -= loss
                    EventResult("-$loss золота", positive = false)
                }
            }
            // Больница
            "hospital" -> {
                if (choiceIndex == 0) {
                    ctx.player.currentHp = ctx.player.maxHp
                    EventResult("Полное восстановление HP!")
                } else {
                    ctx.player.maxHp += 10
                    ctx.player.currentHp += 10
                    EventResult("Максимум HP увеличен на 10!")
                }
            }
            else -> EventResult("Неизвестный выбор")
        }
    }
}