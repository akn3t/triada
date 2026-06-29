package com.myname.trianglerotator.screens

import android.animation.ObjectAnimator
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.myname.trianglerotator.FullscreenHelper
import com.myname.trianglerotator.MapNode
import com.myname.trianglerotator.MapNodeType
import com.myname.trianglerotator.MapProgress
import com.myname.trianglerotator.NodeState
import com.myname.trianglerotator.R
import kotlin.random.Random
import android.widget.ImageView

class MapActivity : AppCompatActivity() {

    // === РЕЖИМ ТОЛЬКО ПРОСМОТР (из боя) ===
    private var isReadOnly: Boolean = false

    private lateinit var tvMapProgress: TextView
    private lateinit var floorCurrentContainer: FrameLayout
    private lateinit var floorPlus1Container: FrameLayout
    private lateinit var floorPlus2Container: FrameLayout
    private lateinit var mapLinesView: MapLinesView

    private val nodeOffsets = mutableMapOf<Pair<Int, Int>, Float>()
    private val pulsingAnimations = mutableListOf<ObjectAnimator>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)
        FullscreenHelper.enable(this)
        isReadOnly = intent.getBooleanExtra("read_only", false)
        if (isReadOnly) {
            Toast.makeText(this, "🗺️ Режим просмотра (нажмите Назад для возврата)", Toast.LENGTH_SHORT).show()
        }

        tvMapProgress = findViewById(R.id.tvMapProgress)
        floorCurrentContainer = findViewById(R.id.floorCurrentContainer)
        floorPlus1Container = findViewById(R.id.floorPlus1Container)
        floorPlus2Container = findViewById(R.id.floorPlus2Container)
        mapLinesView = findViewById(R.id.mapLinesView)

        if (MapProgress.floors.isEmpty()) {
            MapProgress.startNewRun()
        }

        // Ждём, пока контейнеры получат реальные размеры
        floorCurrentContainer.post {
            renderMap()
        }
    }

    override fun onResume() {
        super.onResume()
        floorCurrentContainer.post {
            renderMap()
        }
    }

    override fun onPause() {
        super.onPause()
        pulsingAnimations.forEach { it.cancel() }
        pulsingAnimations.clear()
    }

    private fun renderMap() {
        // Останавливаем старые анимации
        pulsingAnimations.forEach { it.cancel() }
        pulsingAnimations.clear()

        val currentFloor = MapProgress.currentFloor
        val totalFloors = MapProgress.floors.size

        val actName = when (MapProgress.currentAct) {
            1 -> "Акт 1: Тихое распространение"
            2 -> "Акт 2: Милосердие"
            3 -> "Акт 3: Свой враг"
            else -> "?"
        }
        tvMapProgress.text = "Акт ${MapProgress.currentAct}: $actName  •  Этаж ${currentFloor + 1} / $totalFloors"

        val allNodeViews = mutableMapOf<Pair<Int, Int>, android.view.View>()
        val connections = mutableListOf<MapLinesView.Connection>()

        // === ТЕКУЩИЙ ЭТАЖ ===
        renderFloor(floorCurrentContainer, currentFloor, allNodeViews)

        // === ЭТАЖ +1 ===
        if (currentFloor + 1 < totalFloors) {
            renderFloor(floorPlus1Container, currentFloor + 1, allNodeViews)

            val currentNode = MapProgress.getCurrentNode()
            if (currentNode != null) {
                val nextFloor = MapProgress.floors[currentFloor + 1]
                for (nextCol in currentNode.connections) {
                    val nextNode = nextFloor.nodes.getOrNull(nextCol)
                    if (nextNode != null) {
                        connections.add(MapLinesView.Connection(currentNode, nextNode, true))
                    }
                }
            }
        } else {
            floorPlus1Container.removeAllViews()
        }

        // === ЭТАЖ +2 ===
        if (currentFloor + 2 < totalFloors) {
            renderFloor(floorPlus2Container, currentFloor + 2, allNodeViews)
        } else {
            floorPlus2Container.removeAllViews()
        }

        mapLinesView.nodeViews = allNodeViews
        mapLinesView.currentFloorContainer = floorCurrentContainer
        mapLinesView.plus1FloorContainer = floorPlus1Container

        floorCurrentContainer.post {
            mapLinesView.setConnections(connections)
        }
    }

    private fun renderFloor(
        container: FrameLayout,
        floorIndex: Int,
        allNodeViews: MutableMap<Pair<Int, Int>, android.view.View>
    ) {
        container.removeAllViews()
        val floorData = MapProgress.floors.getOrNull(floorIndex) ?: return

        val containerWidth = container.width
        val containerHeight = container.height

        // Если контейнер ещё не отрисован — выходим
        if (containerWidth <= 0 || containerHeight <= 0) return

        val nodeSizePx = (64 * resources.displayMetrics.density).toInt()
        val nodeCount = floorData.nodes.size
        if (nodeCount == 0) return

        val slotWidth = containerWidth.toFloat() / nodeCount

        for ((index, node) in floorData.nodes.withIndex()) {
            val nodeView = createStyledNodeView(node)

            val key = Pair(floorIndex, node.column)
            val offset = nodeOffsets.getOrPut(key) {
                Random.nextFloat() * 0.5f - 0.25f
            }

            val baseX = slotWidth * index + slotWidth / 2 - nodeSizePx / 2
            val randomShift = slotWidth * offset

            // Защита от отрицательного maxBound
            val maxBound = (containerWidth - nodeSizePx).toFloat()
            val finalX = if (maxBound > 0f) {
                (baseX + randomShift).coerceIn(0f, maxBound)
            } else {
                (containerWidth - nodeSizePx) / 2f  // Центрируем по горизонтали
            }

            val params = FrameLayout.LayoutParams(nodeSizePx, nodeSizePx).apply {
                gravity = Gravity.CENTER_VERTICAL
            }
            nodeView.layoutParams = params
            nodeView.x = finalX
            nodeView.y = (containerHeight - nodeSizePx) / 2f

            container.addView(nodeView)
            allNodeViews[key] = nodeView

            when (node.state) {
                NodeState.CURRENT -> startPulsingAnimation(nodeView)
                NodeState.AVAILABLE -> startGlowAnimation(nodeView)
                else -> {}
            }
        }
    }

    /**
     * Создаёт стильную точку на карте — картинка с цветной рамкой.
     */
    /**
     * Создаёт стильную точку на карте — картинка с цветной рамкой.
     * Для босса картинка зависит от текущего акта (PAP/MOM/SELF).
     */
    /**
     * Создаёт стильную точку на карте — картинка с цветной рамкой.
     * Для босса картинка зависит от текущего акта (PAP/MOM/SELF).
     */
    private fun createStyledNodeView(node: MapNode): ImageView {

        return ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER

            // === ВЫБИРАЕМ КАРТИНКУ ПО ТИПУ УЗЛА ===
            val imageResId = when (node.type) {
                MapNodeType.NORMAL_ENEMY -> R.drawable.icon_fight
                MapNodeType.ELITE_ENEMY -> R.drawable.icon_monster
                MapNodeType.SHOP -> R.drawable.icon_trade
                MapNodeType.EVENT -> R.drawable.icon_random
                MapNodeType.REST -> R.drawable.icon_heal
                MapNodeType.BOSS -> when (MapProgress.currentAct) {
                    1 -> R.drawable.pap    // 1 акт — папа
                    2 -> R.drawable.mom    // 2 акт — мама
                    3 -> R.drawable.self   // 3 акт — "я"
                    else -> R.drawable.pap // Fallback
                }
            }
            setImageResource(imageResId)

            // === ЦВЕТА РАМКИ В ЗАВИСИМОСТИ ОТ СОСТОЯНИЯ ===
            val (bgColor, strokeColor) = when (node.state) {
                NodeState.CURRENT -> Pair(0x44FFD700.toInt(), 0xFFFFD700.toInt())
                NodeState.AVAILABLE -> Pair(0x22FFFFFF.toInt(), 0xAAFFD700.toInt())
                NodeState.VISITED -> Pair(0x22000000.toInt(), 0x66666666.toInt())
                NodeState.LOCKED -> Pair(0x11000000.toInt(), 0x33666666.toInt())
            }

            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(bgColor)
                setStroke(4, strokeColor)
            }

            alpha = when (node.state) {
                NodeState.CURRENT -> 1.0f
                NodeState.AVAILABLE -> 1.0f
                NodeState.VISITED -> 0.5f
                NodeState.LOCKED -> 0.3f
            }

            // В режиме просмотра клики запрещены
            if (!isReadOnly && node.state == NodeState.AVAILABLE) {
                setOnClickListener { onNodeClicked(node) }
            }
        }
    }

    private fun startPulsingAnimation(view: android.view.View) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.18f).apply {
            duration = 900
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.18f).apply {
            duration = 900
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }
        scaleX.start()
        scaleY.start()
        pulsingAnimations.add(scaleX)
        pulsingAnimations.add(scaleY)
    }

    private fun startGlowAnimation(view: android.view.View) {
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0.75f, 1f).apply {
            duration = 700
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }
        alpha.start()
        pulsingAnimations.add(alpha)
    }

    private fun onNodeClicked(node: MapNode) {
        if (MapProgress.currentColumn == -1) {
            MapProgress.selectStartNode(node.column)
            navigateToNode(node)
        } else {
            val currentNode = MapProgress.getCurrentNode()
            if (currentNode != null && node.column in currentNode.connections) {
                MapProgress.moveToNode(node.column)
                navigateToNode(node)
            }
        }
    }

    private fun navigateToNode(node: MapNode) {
        when (node.type) {
            MapNodeType.NORMAL_ENEMY, MapNodeType.ELITE_ENEMY, MapNodeType.BOSS -> {
                val intent = Intent(this, BattleActivity::class.java)
                intent.putExtra("characterId", MapProgress.playerCharacterId)
                intent.putExtra("enemyType", node.type.name)
                startActivity(intent)
            }
            MapNodeType.SHOP -> {
                startActivity(Intent(this, ShopActivity::class.java))
                // После возврата узел уже помечен как VISITED, onResume перерисует карту
            }
            MapNodeType.EVENT -> {
                startActivity(Intent(this, RandomEventActivity::class.java))
            }
            MapNodeType.REST -> {
                startActivity(Intent(this, RestEventActivity::class.java))
                // После возврата из события узел уже помечен как VISITED,
                // onResume() перерисует карту
            }
        }
    }
}