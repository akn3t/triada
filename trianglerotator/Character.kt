package com.myname.trianglerotator

/**
 * Модель персонажа с характеристиками.
 */
data class Character(
    val id: String,              // Уникальный ID: "wizard", "warrior", "thief"
    val name: String,            // Имя: "Волшебник"
    val description: String,     // Описание класса
    val imageResId: Int,         // ID картинки аватарки
    val strength: Int,           // Бонус к силе
    val agility: Int,            // Бонус к ловкости
    val magic: Int               // Бонус к магии
) {
    /**
     * Возвращает форматированную строку характеристик с цветами.
     */
    fun getStatsText(): String {
        val str = formatStat("⚔️", strength)
        val agi = formatStat("🏃", agility)
        val mag = formatStat("✨", magic)
        return "$str $agi $mag"
    }

    private fun formatStat(icon: String, value: Int): String {
        val sign = when {
            value > 0 -> "+"
            value < 0 -> ""
            else -> ""
        }
        return "$icon$sign$value"
    }
}