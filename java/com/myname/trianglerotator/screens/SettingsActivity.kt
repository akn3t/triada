package com.myname.trianglerotator.screens

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.myname.trianglerotator.R
import com.myname.trianglerotator.SettingsManager
import android.widget.EditText
import com.myname.trianglerotator.CheatManager
import com.myname.trianglerotator.FullscreenHelper
import android.widget.LinearLayout
import android.content.Intent
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.myname.trianglerotator.CheatSystem
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.CharacterDatabase

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        FullscreenHelper.enable(this)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }






        // === Скорость анимации ===
        val seekRotationSpeed = findViewById<SeekBar>(R.id.seekRotationSpeed)
        val tvRotationSpeedValue = findViewById<TextView>(R.id.tvRotationSpeedValue)

        val currentSpeed = SettingsManager.getRotationSpeed(this)
        seekRotationSpeed.progress = currentSpeed
        tvRotationSpeedValue.text = "$currentSpeed мс"

        seekRotationSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvRotationSpeedValue.text = "$progress мс"
                if (fromUser) {
                    SettingsManager.setRotationSpeed(this@SettingsActivity, progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // === Видимость слотов ===
        val switchSlotVisible = findViewById<SwitchCompat>(R.id.switchSlotVisible)
        switchSlotVisible.isChecked = SettingsManager.isSlotVisible(this)

        switchSlotVisible.setOnCheckedChangeListener { _, isChecked ->
            SettingsManager.setSlotVisible(this@SettingsActivity, isChecked)
        }




        // === ЗАТЕМНЕНИЕ ФОНА ===
        val seekBarDim = findViewById<SeekBar>(R.id.seekBarDim)
        val tvDimValue = findViewById<TextView>(R.id.tvDimValue)

// Устанавливаем текущее значение (конвертируем 0-255 в 0-100%)
        val currentDim = SettingsManager.getBackgroundDim(this)
        val currentPercent = (currentDim * 100) / 255
        seekBarDim.progress = currentPercent
        tvDimValue.text = "$currentPercent%"

        seekBarDim.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvDimValue.text = "$progress%"
                if (fromUser) {
                    // Конвертируем 0-100% в 0-255 (alpha)
                    val alpha = (progress * 255) / 100
                    SettingsManager.setBackgroundDim(this@SettingsActivity, alpha)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })


        // === БЛОК ЧИТОВ ===
        // === БЛОК ЧИТОВ (ЗАСЕКРЕЧЕНО) ===
        val etCheatCode = findViewById<EditText>(R.id.etCheatCode)
        val btnApplyCheat = findViewById<Button>(R.id.btnApplyCheat)

        btnApplyCheat.setOnClickListener {
            val code = etCheatCode.text.toString()
            val result = CheatSystem.processCheat(code)

            MaterialAlertDialogBuilder(this)
                .setTitle(if (result.success) "✅ Код принят" else "❌ Ошибка")
                .setMessage(result.message)
                .setPositiveButton("OK") { d, _ ->
                    d.dismiss()
                    if (result.success) {
                        etCheatCode.text.clear()

                        if (result.teleportToBoss) {
                            MaterialAlertDialogBuilder(this)
                                .setTitle("⚠️ Телепорт к боссу")
                                .setMessage("Начать бой с боссом акта ${result.bossAct}?")
                                .setPositiveButton("⚔️ В бой!") { _, _ ->
                                    val charId = intent.getStringExtra("characterId")
                                        ?: CharacterDatabase.allCharacters.firstOrNull()?.id
                                        ?: "wizard"
                                    val battleIntent = Intent(this, BattleActivity::class.java)
                                    battleIntent.putExtra("characterId", charId)
                                    startActivity(battleIntent)
                                    finish()
                                }
                                .setNegativeButton("Отмена", null)
                                .show()
                        }
                    }
                }
                .show()
        }
    }






}