package com.myname.trianglerotator.screens

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.myname.trianglerotator.MapNode

/**
 * Кастомный View для рисования пунктирных линий между точками карты.
 */
class MapLinesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Connection(val fromNode: MapNode, val toNode: MapNode, val isAvailable: Boolean)

    private val connections = mutableListOf<Connection>()

    // Ссылки на контейнеры этажей (чтобы получать их позицию)
    var currentFloorContainer: View? = null
    var plus1FloorContainer: View? = null
    var nodeViews: Map<Pair<Int, Int>, View> = emptyMap() // (floor, column) -> View

    private val paintAvailable = Paint().apply {
        color = Color.parseColor("#FFD700") // Золотой
        strokeWidth = 4f
        style = Paint.Style.STROKE
        isAntiAlias = true
        pathEffect = DashPathEffect(floatArrayOf(15f, 10f), 0f)
    }

    private val paintLocked = Paint().apply {
        color = Color.parseColor("#66FFFFFF") // Полупрозрачный белый
        strokeWidth = 2f
        style = Paint.Style.STROKE
        isAntiAlias = true
        pathEffect = DashPathEffect(floatArrayOf(10f, 15f), 0f)
    }

    fun setConnections(newConnections: List<Connection>) {
        connections.clear()
        connections.addAll(newConnections)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val rootLocation = IntArray(2)
        getLocationOnScreen(rootLocation)

        for (conn in connections) {
            val fromView = nodeViews[Pair(conn.fromNode.floor, conn.fromNode.column)] ?: continue
            val toView = nodeViews[Pair(conn.toNode.floor, conn.toNode.column)] ?: continue

            val fromLoc = IntArray(2)
            val toLoc = IntArray(2)
            fromView.getLocationOnScreen(fromLoc)
            toView.getLocationOnScreen(toLoc)

            val x1 = fromLoc[0] - rootLocation[0] + fromView.width / 2f
            val y1 = fromLoc[1] - rootLocation[1] + fromView.height / 2f
            val x2 = toLoc[0] - rootLocation[0] + toView.width / 2f
            val y2 = toLoc[1] - rootLocation[1] + toView.height / 2f

            val paint = if (conn.isAvailable) paintAvailable else paintLocked
            canvas.drawLine(x1, y1, x2, y2, paint)
        }
    }
}