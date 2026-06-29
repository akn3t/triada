package com.myname.trianglerotator

import android.content.Context
import android.util.Log
import android.widget.Toast

/**
 * Менеджер чит-кодов.
 * Сюда будем добавлять все читы по мере разработки игры.
 */
object CheatManager {

    private const val TAG = "CheatManager"

    /**
     * Результат применения чита.
     */
    data class CheatResult(
        val success: Boolean,
        val message: String
    )

    /**
     * Применяет чит-код.
     * @param code введённый код (регистр не учитывается)
     * @param context для показа Toast
     * @return результат применения
     */
    fun applyCheat(code: String, context: Context): CheatResult {
        val normalizedCode = code.trim().lowercase()

        Log.d(TAG, "Попытка ввода чита: '$code' (нормализовано: '$normalizedCode')")

        if (normalizedCode.isEmpty()) {
            return CheatResult(false, "Введите чит-код")
        }

        // === ЗДЕСЬ БУДЕМ ДОБАВЛЯТЬ ВСЕ ЧИТЫ ===
        val result = when (normalizedCode) {
            // Тестовые читы для проверки системы
            "test" -> activateTestCheat(context)
            "help", "helpme" -> showHelpCheat()

            // === БУДУЩИЕ ЧИТЫ (раскомментируй когда будут готовы) ===
            // "godmode" -> activateGodMode(context)
            // "infhp" -> infiniteHp(context)
            // "infgold" -> infiniteGold(context)
            // "allcards" -> unlockAllCards(context)
            // "killenemy" -> killEnemy(context)
            // "winbattle" -> winBattle(context)
            // "skipturn" -> skipTurn(context)
            // "maxstats" -> maxAllStats(context)
            // "reset" -> resetBattle(context)

            else -> CheatResult(false, "Неизвестный чит-код: $code")
        }

        // Показываем результат пользователю
        val icon = if (result.success) "✅" else "❌"
        Toast.makeText(
            context,
            "$icon ${result.message}",
            if (result.success) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        ).show()

        return result
    }

    // === ТЕСТОВЫЕ ЧИТЫ ===

    private fun activateTestCheat(context: Context): CheatResult {
        Log.d(TAG, "Активирован тестовый чит")
        return CheatResult(true, "Тестовый чит активирован! Система работает.")
    }

    private fun showHelpCheat(): CheatResult {
        val helpText = """
            📖 Доступные читы:
            • test — тестовый чит
            • help — эта справка
            
            (Скоро будут новые!)
        """.trimIndent()
        return CheatResult(true, helpText)
    }

    // === ШАБЛОНЫ ДЛЯ БУДУЩИХ ЧИТОВ ===
    // Раскомментируй и заполни, когда будешь добавлять конкретные читы:

    /*
    private fun activateGodMode(context: Context): CheatResult {
        // BattleEngine.player.currentHp = BattleEngine.player.maxHp * 100
        return CheatResult(true, "Режим бессмертия активирован!")
    }

    private fun infiniteHp(context: Context): CheatResult {
        // BattleEngine.player.currentHp = 9999
        // BattleEngine.player.maxHp = 9999
        return CheatResult(true, "Бесконечное HP!")
    }

    private fun infiniteGold(context: Context): CheatResult {
        // BattleEngine.player.gold = 99999
        return CheatResult(true, "Бесконечное золото!")
    }

    private fun killEnemy(context: Context): CheatResult {
        // BattleEngine.enemy.currentHp = 0
        return CheatResult(true, "Враг повержен!")
    }
    */
}