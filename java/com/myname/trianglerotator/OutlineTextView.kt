package com.myname.trianglerotator

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat

/**
 * TextView с обводкой текста (outline / stroke).
 *
 * Использование в XML:
 * <com.myname.trianglerotator.OutlineTextView
 *     android:layout_width="wrap_content"
 *     android:layout_height="wrap_content"
 *     android:text="TRIADA"
 *     android:textColor="#FFD700"
 *     android:textSize="56sp"
 *     app:outlineColor="#000000"
 *     app:outlineWidth="4" />
 */
class OutlineTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    private var outlineColor: Int = 0xFF000000.toInt()  // Чёрный по умолчанию
    private var outlineWidth: Float = 3f                // Толщина обводки

    // Отдельный Paint для обводки
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
    }

    init {
        // Читаем кастомные атрибуты из XML
        context.obtainStyledAttributes(attrs, R.styleable.OutlineTextView).apply {
            outlineColor = getColor(R.styleable.OutlineTextView_outlineColor, outlineColor)
            outlineWidth = getFloat(R.styleable.OutlineTextView_outlineWidth, outlineWidth)
            recycle()
        }

        // Настраиваем strokePaint
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineWidth * resources.displayMetrics.density
    }

    /**
     * Программная установка цвета обводки.
     */
    fun setOutlineColor(color: Int) {
        outlineColor = color
        strokePaint.color = color
        invalidate()
    }

    /**
     * Программная установка толщины обводки (в dp).
     */
    fun setOutlineWidth(width: Float) {
        outlineWidth = width
        strokePaint.strokeWidth = width * resources.displayMetrics.density
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        // Синхронизируем параметры strokePaint с текущим Paint TextView
        strokePaint.typeface = paint.typeface
        strokePaint.textSize = paint.textSize

        // Сохраняем текущий цвет текста (заливка)
        val originalTextColor = currentTextColor

        // === 1. РИСУЕМ ОБВОДКУ (stroke) ===
        setTextColor(outlineColor)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokePaint.strokeWidth
        paint.strokeJoin = Paint.Join.ROUND
        super.onDraw(canvas)

        // === 2. РИСУЕМ ЗАЛИВКУ (fill) поверх ===
        setTextColor(originalTextColor)
        paint.style = Paint.Style.FILL
        paint.strokeWidth = 0f
        super.onDraw(canvas)
    }
}