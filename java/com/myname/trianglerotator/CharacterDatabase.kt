package com.myname.trianglerotator

/**
 * База всех персонажей в игре.
 */
object CharacterDatabase {

    val allCharacters: List<Character> = listOf(
        Character(
            id = "wizard",
            name = "🧙 Волшебник",
            description = "Маг стихий. Мастер магии и мистических знаний.\nВысокий урон магией, слабая защита.",
            imageResId = R.drawable.ava_wizard,
            strength = -1,
            agility = 1,
            magic = 2
        ),
        Character(
            id = "warrior",
            name = "⚔️ Воин",
            description = "Отважный воин. Сила и защита в ближнем бою.\nВысокая сила, средняя ловкость.",
            imageResId = R.drawable.ava_warrior,
            strength = 2,
            agility = 1,
            magic = -1
        ),
        Character(
            id = "thief",
            name = "🗡️ Вор",
            description = "Ловкий вор. Мастер теней и быстрых атак.\nВысокая ловкость, особые способности.",
            imageResId = R.drawable.ava_thief,
            strength = 1,
            agility = 1,
            magic = 0
        )
    )

    /**
     * Находит персонажа по ID.
     */
    fun getCharacterById(id: String): Character? {
        return allCharacters.find { it.id == id }
    }
}