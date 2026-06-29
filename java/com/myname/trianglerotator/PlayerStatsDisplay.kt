package com.myname.trianglerotator

import android.content.Context
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

object PlayerStatsDisplay {

    fun createStatsBlock(context: Context): LinearLayout {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, dpToPx(context, 8), 0, dpToPx(context, 8))
            }
            layoutParams = params
        }

        val entity = MapProgress.playerEntity ?: return container

        container.addView(createStatBadge(context, "💪", entity.strength, 0xFFD32F2F.toInt()))
        container.addView(createStatBadge(context, "🏃", entity.agility, 0xFF388E3C.toInt()))
        container.addView(createStatBadge(context, "✨", entity.magic, 0xFF1976D2.toInt()))

        return container
    }

    private fun createStatBadge(
        context: Context,
        icon: String,
        value: Int,
        color: Int
    ): LinearLayout {
        val width = dpToPx(context, 60)
        val height = dpToPx(context, 55)

        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(width, height).apply {
                setMargins(dpToPx(context, 4), 0, dpToPx(context, 4), 0)
            }

            val gradientDrawable = android.graphics.drawable.GradientDrawable().apply {
                setColor(color)
                cornerRadius = dpToPx(context, 8).toFloat()
                setStroke(dpToPx(context, 2), 0xFFFFFFFF.toInt())
            }
            background = gradientDrawable
            setPadding(dpToPx(context, 4), dpToPx(context, 4), dpToPx(context, 4), dpToPx(context, 4))

            addView(TextView(context).apply {
                text = icon
                textSize = 20f
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            })

            addView(TextView(context).apply {
                text = value.toString()
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 16f
                gravity = Gravity.CENTER
                setTypeface(typeface, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            })
        }
    }

    private fun dpToPx(context: Context, dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            context.resources.displayMetrics
        ).toInt()
    }
}