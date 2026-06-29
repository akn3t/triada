package com.myname.trianglerotator.screens

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.myname.trianglerotator.BattleEngine
import com.myname.trianglerotator.BattleLogAdapter
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.R

class BattleLogActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BattleLogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_battle_log)
        FullscreenHelper.enable(this)

        recyclerView = findViewById(R.id.recyclerViewLog)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Инициализируем адаптер пустым списком
        adapter = BattleLogAdapter(mutableListOf())
        recyclerView.adapter = adapter

        // Загружаем логи
        loadLogs()
    }

    private fun loadLogs() {
        val logs = BattleEngine.getFullLog()
        adapter.updateLogs(logs)

        // Прокручиваем в конец (к последним событиям)
        if (logs.isNotEmpty()) {
            recyclerView.scrollToPosition(logs.size - 1)
        }
    }
}