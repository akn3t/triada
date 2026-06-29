package com.myname.trianglerotator

/**
 * Запись в журнале боя с метаданными для красивого отображения.
 */
data class BattleLogEntry(
    val text: String,
    val type: LogType,
    val timestamp: Long = System.currentTimeMillis()
)

enum class LogType(val displayName: String, val icon: String) {
    SYSTEM("Система", "📋"),
    PLAYER_TURN("Ход игрока", "🎮"),
    ENEMY_TURN("Ход врага", "👹"),
    ACTION("Действие", "⚡"),
    ROUND_END("Конец раунда", "🏁"),
    VICTORY("Победа", "🏆"),
    DEFEAT("Поражение", "💀"),
    REWARD("Награда", "💰")  // ← ДОБАВЬ ЭТУ СТРОКУ
}