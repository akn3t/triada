package com.myname.trianglerotator

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BattleLogAdapter(private val logs: MutableList<BattleLogEntry>) : RecyclerView.Adapter<BattleLogAdapter.LogViewHolder>() {

    class LogViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(R.id.tvLogMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_battle_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val entry = logs[position]

        // Формируем текст записи
        holder.textView.text = "${entry.type.icon} ${entry.text}"

        // Определяем цвет текста
        val textColor: Int = when (entry.type) {
            LogType.SYSTEM -> 0xFFAAAAAA.toInt()      // Серый
            LogType.PLAYER_TURN -> 0xFF4488FF.toInt() // Синий
            LogType.ENEMY_TURN -> 0xFFFF4444.toInt()  // Красный
            LogType.ACTION -> 0xFFFFFFFF.toInt()      // Белый
            LogType.ROUND_END -> 0xFFCCCCCC.toInt()   // Светло-серый
            LogType.VICTORY -> 0xFF44FF44.toInt()     // Зеленый
            LogType.DEFEAT -> 0xFFFF0000.toInt()      // Ярко-красный
            LogType.REWARD -> 0xFFFFD700.toInt()      // Золотой
        }

        holder.textView.setTextColor(textColor)
    }

    override fun getItemCount(): Int = logs.size

    /**
     * Обновляет список логов и перерисовывает RecyclerView.
     */
    fun updateLogs(newLogs: List<BattleLogEntry>) {
        logs.clear()
        logs.addAll(newLogs)
        notifyDataSetChanged()
    }
}