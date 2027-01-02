package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.DnaSimulator
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.TileType
import com.example.ui.theme.BioCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.StatusRejected
import kotlin.math.roundToInt

sealed interface DragOrigin {
    data class Palette(val tool: TileType) : DragOrigin
    data class Board(val from: GridPoint) : DragOrigin
}

data class ActiveDrag(
    val origin: DragOrigin,
    val cell: GridCell,
    val pointerInRoot: Offset,
    val hoveredCell: GridPoint? = null,
    val isLockedTarget: Boolean = false
) {
    val isOutsideBoard: Boolean get() = hoveredCell == null
    val willDeleteOnDrop: Boolean get() = origin is DragOrigin.Board && isOutsideBoard
}

class BoardDragController {
    var active by mutableStateOf<ActiveDrag?>(null)
        private set

    var boardBoundsInRoot by mutableStateOf<Rect?>(null)
    var visibleViewportBoundsInRoot by mutableStateOf<Rect?>(null)
    var liftOffsetPx by mutableStateOf(0f)

    fun startFromPalette(
        tool: TileType,
        direction: com.example.model.Direction,
        mirrored: Boolean,
        pointerInRoot: Offset,
        level: LevelDefinition
    ) {
        val hover = cellAt(pointerInRoot, level)
        active = ActiveDrag(
            origin = DragOrigin.Palette(tool),
            cell = GridCell(type = tool, direction = direction, mirrored = mirrored),
            pointerInRoot = pointerInRoot,
            hoveredCell = hover,
            isLockedTarget = hover != null && (hover == level.entry || hover == level.exit)
        )
    }

    fun startFromBoard(
        from: GridPoint,
        cell: GridCell,
        pointerInRoot: Offset,
        level: LevelDefinition
    ) {
        val hover = cellAt(pointerInRoot, level)
        active = ActiveDrag(
            origin = DragOrigin.Board(from),
            cell = cell,
            pointerInRoot = pointerInRoot,
            hoveredCell = hover,
            isLockedTarget = hover != null && (hover == level.entry || hover == level.exit)
        )
    }

    fun updatePointer(pointerInRoot: Offset, level: LevelDefinition) {
        val cur = active ?: return
        val hover = cellAt(pointerInRoot, level)
        active = cur.copy(
            pointerInRoot = pointerInRoot,
            hoveredCell = hover,
            isLockedTarget = hover != null && (hover == level.entry || hover == level.exit)
        )
    }

    fun finish(): ActiveDrag? {
        val result = active
        active = null
        return result
    }

    fun cancel() {
        active = null
    }

    fun previewCellFor(
        level: LevelDefinition,
        board: Map<GridPoint, GridCell>
    ): GridCell? {
        val cur = active ?: return null
        val target = cur.hoveredCell ?: return null
        if (cur.isLockedTarget) return null
        if (!DnaSimulator.isAutoOrientableNode(cur.cell.type)) return cur.cell
        val boardWithoutOrigin = if (cur.origin is DragOrigin.Board) {
            board - cur.origin.from
        } else {
            board
        }
        val inferred = DnaSimulator.inferNodeDirection(
            pt = target,
            level = level,
            board = boardWithoutOrigin,
            fallback = cur.cell.direction
        )
        return cur.cell.copy(direction = inferred)
    }

    private fun cellAt(pointerInRoot: Offset, level: LevelDefinition): GridPoint? {
        val rect = boardBoundsInRoot ?: return null
        if (rect.width <= 0f || rect.height <= 0f) return null
        val viewport = visibleViewportBoundsInRoot ?: rect
        val anchor = Offset(pointerInRoot.x, pointerInRoot.y - liftOffsetPx)
        if (!viewport.contains(anchor) || !rect.contains(anchor)) return null
        val gx = (((anchor.x - rect.left) / rect.width) * level.width).toInt()
            .coerceIn(0, level.width - 1)
        val gy = (((anchor.y - rect.top) / rect.height) * level.height).toInt()
            .coerceIn(0, level.height - 1)
        return GridPoint(gx, gy)
    }
}

/**
 * Floating elevated preview that tracks the finger seamlessly across the palette and grid.
 * When dragging an existing board piece outside the grid, tints red with a small × badge
 * to signal deletion on release.
 */
@Composable
fun DragOverlayGhost(
    drag: ActiveDrag?,
    rootTopLeftInRoot: Offset,
    modifier: Modifier = Modifier
) {
    if (drag == null) return

    val density = LocalDensity.current
    val sizeDp = 62.dp
    val sizePx = with(density) { sizeDp.toPx() }
    val liftOffsetPx = with(density) { 28.dp.toPx() }

    val scale by animateFloatAsState(
        targetValue = if (drag.willDeleteOnDrop || drag.isLockedTarget) 1.04f else 1.18f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "ghostScale"
    )

    val isDanger = drag.willDeleteOnDrop || drag.isLockedTarget
    val accent = if (isDanger) StatusRejected else BioCyan
    val bgColor = if (isDanger) Color(0xFF3A1F26).copy(alpha = 0.94f) else LabSurfaceElevated.copy(alpha = 0.94f)
    val shape = RoundedCornerShape(18.dp)

    val x = (drag.pointerInRoot.x - rootTopLeftInRoot.x - sizePx / 2f).roundToInt()
    val y = (drag.pointerInRoot.y - rootTopLeftInRoot.y - sizePx / 2f - liftOffsetPx).roundToInt()

    Box(
        modifier = modifier
            .offset { IntOffset(x, y) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(16.dp, shape, ambientColor = accent, spotColor = accent)
            .size(sizeDp)
            .clip(shape)
            .background(bgColor)
            .border(1.8.dp, accent, shape),
        contentAlignment = Alignment.Center
    ) {
        val proteinEl = drag.cell.type.proteinElement
        if (proteinEl != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GeometricTilePreview(
                    type = drag.cell.type,
                    mirrored = drag.cell.mirrored,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = proteinEl.label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (proteinEl.isBond) 9.sp else 11.sp,
                    color = proteinEl.primaryColor(),
                    maxLines = 1
                )
            }
        } else {
            GeometricTilePreview(
                type = drag.cell.type,
                mirrored = drag.cell.mirrored,
                modifier = Modifier
                    .size(46.dp)
                    .graphicsLayer {
                        rotationZ = when {
                            drag.cell.type == TileType.BELT -> drag.cell.direction.degrees
                            drag.cell.type.isBranch -> drag.cell.direction.degrees - 90f
                            else -> 0f
                        }
                    }
            )
        }
        if (drag.willDeleteOnDrop) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-3).dp, y = 3.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(StatusRejected)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
