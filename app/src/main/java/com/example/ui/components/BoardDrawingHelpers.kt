package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.engine.DnaSimulator
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.Nucleotide
import com.example.model.PreviewPathTrace
import com.example.model.SimulationOutcome
import com.example.model.SimulationResult
import com.example.model.StepEventType
import com.example.model.TileType
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.BioMagenta
import com.example.ui.theme.BioViolet
import com.example.ui.theme.BoardSubstrate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.TrackDotDark
import com.example.ui.theme.TrackWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class BridgeVisual(
    val horizontalColor: Color = TrackWhite,
    val verticalColor: Color = TrackWhite,
    val horizontalFlowDir: Direction? = null,
    val verticalFlowDir: Direction? = null
)

internal data class TrackVisuals(
    /** Couleur de chaque liaison entrante, indexée par le côté de la case (pointant vers le voisin). */
    val incomingColors: Map<GridPoint, Map<Direction, Color>> = emptyMap(),
    /** Couleur sortante d'un tapis, d'un écrivain ou de la branche par défaut d'une jonction. */
    val outgoingColors: Map<GridPoint, Color> = emptyMap(),
    /** Cases alimentées par au moins un fil blanc (entrée, sortie de trieur ou fusion). */
    val whiteWirePoints: Set<GridPoint> = emptySet(),
    /** Couleurs et sens de circulation de chaque axe d'un pont. */
    val bridges: Map<GridPoint, BridgeVisual> = emptyMap()
) {
    fun incomingColor(pt: GridPoint, side: Direction): Color =
        if (pt in whiteWirePoints) TrackWhite
        else incomingColors[pt]?.get(side) ?: TrackWhite

    fun rawIncomingColor(pt: GridPoint, side: Direction): Color =
        incomingColors[pt]?.get(side) ?: TrackWhite

    fun outgoingColor(pt: GridPoint): Color =
        outgoingColors[pt] ?: TrackWhite

    fun bridgeVisual(pt: GridPoint): BridgeVisual =
        bridges[pt] ?: BridgeVisual()
}

private data class FlowEdge(val pt: GridPoint, val travelDir: Direction)

internal fun DrawScope.drawDottedPipe(
    start: Offset,
    end: Offset,
    trackW: Float,
    color: Color,
    phase: Float,
    unit: Float
) {
    drawLine(color, start, end, strokeWidth = trackW, cap = StrokeCap.Round)
    drawDotStream(start, end, unit, phase)
}

internal fun DrawScope.drawCurvedDottedPipe(
    start: Offset,
    control: Offset,
    end: Offset,
    trackW: Float,
    color: Color,
    phase: Float,
    unit: Float
) {
    val path = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(control.x, control.y, end.x, end.y)
    }
    drawPath(path, color = color, style = Stroke(width = trackW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCurvedDotStream(start, control, end, unit, phase)
}

/**
 * Trace une courbe de Bézier quadratique scindée en son milieu (de Casteljau)
 * afin d'afficher une transition de couleur nette au point de convergence.
 */
internal fun DrawScope.drawSplitCurvedPipe(
    start: Offset,
    control: Offset,
    end: Offset,
    trackW: Float,
    inColor: Color,
    outColor: Color,
    phase: Float,
    unit: Float
) {
    if (inColor == outColor) {
        drawCurvedDottedPipe(start, control, end, trackW, outColor, phase, unit)
        return
    }
    val c1 = Offset((start.x + control.x) * 0.5f, (start.y + control.y) * 0.5f)
    val c2 = Offset((control.x + end.x) * 0.5f, (control.y + end.y) * 0.5f)
    val mid = Offset((c1.x + c2.x) * 0.5f, (c1.y + c2.y) * 0.5f)

    val firstHalf = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(c1.x, c1.y, mid.x, mid.y)
    }
    val secondHalf = Path().apply {
        moveTo(mid.x, mid.y)
        quadraticTo(c2.x, c2.y, end.x, end.y)
    }
    drawPath(firstHalf, color = inColor, style = Stroke(width = trackW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(secondHalf, color = outColor, style = Stroke(width = trackW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCurvedDotStream(start, control, end, unit, phase)
}

private fun DrawScope.drawCurvedDotStream(
    start: Offset,
    control: Offset,
    end: Offset,
    unit: Float,
    phase: Float
) {
    val dotR = (unit * 0.03f).coerceIn(0.6f, 3.6f)
    val count = 4
    for (i in 0 until count) {
        val t = (phase + i.toFloat() / count) % 1f
        val inv = 1f - t
        val x = inv * inv * start.x + 2f * inv * t * control.x + t * t * end.x
        val y = inv * inv * start.y + 2f * inv * t * control.y + t * t * end.y
        drawCircle(color = TrackDotDark.copy(alpha = 0.72f), radius = dotR, center = Offset(x, y))
    }
}

internal fun DrawScope.drawDotStream(
    start: Offset,
    end: Offset,
    unit: Float,
    phase: Float,
    count: Int = 3
) {
    val dotR = (unit * 0.03f).coerceIn(0.6f, 3.6f)
    for (i in 0 until count) {
        val t = (phase + i.toFloat() / count) % 1f
        val x = start.x + (end.x - start.x) * t
        val y = start.y + (end.y - start.y) * t
        drawCircle(color = TrackDotDark.copy(alpha = 0.72f), radius = dotR, center = Offset(x, y))
    }
}

internal fun DrawScope.drawDirectionChevron(
    center: Offset,
    direction: Direction,
    discRadius: Float,
    color: Color
) {
    val fx = direction.dx.toFloat()
    val fy = direction.dy.toFloat()
    val px = -fy
    val py = fx
    val tip = Offset(center.x + fx * discRadius * 0.50f, center.y + fy * discRadius * 0.50f)
    val baseL = Offset(center.x - fx * discRadius * 0.24f + px * discRadius * 0.38f, center.y - fy * discRadius * 0.24f + py * discRadius * 0.38f)
    val baseR = Offset(center.x - fx * discRadius * 0.24f - px * discRadius * 0.38f, center.y - fy * discRadius * 0.24f - py * discRadius * 0.38f)
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(baseL.x, baseL.y)
        lineTo(baseR.x, baseR.y)
        close()
    }
    drawPath(path, color = color)
}

internal fun createHexagonPath(center: Offset, radius: Float): Path {
    val path = Path()
    for (i in 0 until 6) {
        val angle = (PI / 3.0 * i - PI / 2.0)
        val x = center.x + radius * cos(angle).toFloat()
        val y = center.y + radius * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/**
 * Retourne les côtés (direction de [pt] vers le voisin) d'où arrive réellement un flux,
 * en traversant les ponts en ligne droite afin de rester cohérent avec [DnaSimulator].
 */
internal fun findIncomingDirectionsFlat(
    pt: GridPoint,
    level: LevelDefinition,
    board: Map<GridPoint, GridCell>
): List<Direction> = DnaSimulator.incomingFlowDirections(pt, level, board).map { it.opposite() }

private fun mergeColors(a: Color?, b: Color?): Color? = when {
    a == null -> b
    b == null -> a
    a == b -> a
    else -> TrackWhite
}

private fun mergeColorList(colors: Iterable<Color>): Color {
    var acc: Color? = null
    for (c in colors) {
        acc = mergeColors(acc, c)
    }
    return acc ?: TrackWhite
}

/**
 * Propage les couleurs issues des jonctions à travers l'ensemble du circuit :
 * tapis, écrivains et axes orthogonaux des ponts (sans mélange entre axes).
 *
 * Règles métier :
 * - La sortie droite (par défaut) d'un trieur (`BRANCH_CA` / `BRANCH_GT`) reste toujours blanche.
 * - Lorsqu'un fil coloré rejoint un fil blanc déjà connecté (ex. depuis l'entrée),
 *   seule la partie située avant la connexion reste colorée : la case de jonction
 *   et la suite du fil blanc demeurent blanches.
 *
 * Chaque arête dirigée suit un treillis de hauteur 2 (`null` -> couleur -> `TrackWhite`),
 * ce qui garantit la terminaison même en présence de boucles.
 */
internal fun computeTrackVisuals(
    level: LevelDefinition,
    board: Map<GridPoint, GridCell>
): TrackVisuals {
    val edgeColors = mutableMapOf<FlowEdge, Color>()
    val queue = ArrayDeque<Pair<FlowEdge, Color>>()

    fun enqueue(pt: GridPoint, travelDir: Direction, color: Color) {
        if (pt.x !in 0 until level.width || pt.y !in 0 until level.height) return
        if (pt == level.entry) return
        if (pt != level.exit) {
            val cell = board[pt]
            if (cell == null || cell.type == TileType.EMPTY) return
        }
        queue.addLast(FlowEdge(pt, travelDir) to color)
    }

    // 1) Amorcer l'entrée neutre (blanc)
    val entryDir = DnaSimulator.entryDirectionFor(level.entry, level.width, level.height)
    enqueue(GridPoint(level.entry.x + entryDir.dx, level.entry.y + entryDir.dy), entryDir, TrackWhite)

    // 2) Amorcer les sorties de chaque trieur : bras latéraux colorés et sortie droite blanche
    board.forEach { (pt, cell) ->
        if (pt.x !in 0 until level.width || pt.y !in 0 until level.height) return@forEach
        if (cell.type.isBranch) {
            val (c1, c2) = when (cell.type) {
                TileType.BRANCH_CA -> BioCyan to BioCoral
                TileType.BRANCH_GT -> BioEmerald to BioAmber
                else -> BioViolet to BioMagenta
            }
            val d1 = DnaSimulator.branchFirstDirection(cell)
            val d2 = DnaSimulator.branchSecondDirection(cell)
            val dDefault = cell.direction
            enqueue(GridPoint(pt.x + d1.dx, pt.y + d1.dy), d1, c1)
            enqueue(GridPoint(pt.x + d2.dx, pt.y + d2.dy), d2, c2)
            enqueue(GridPoint(pt.x + dDefault.dx, pt.y + dDefault.dy), dDefault, TrackWhite)
        }
    }

    val incomingByPoint = mutableMapOf<GridPoint, MutableMap<Direction, Color>>()
    val outgoingByPoint = mutableMapOf<GridPoint, Color>()

    // 3) Propagation par BFS borné sur le treillis
    while (queue.isNotEmpty()) {
        val (edge, incomingColor) = queue.removeFirst()
        val prev = edgeColors[edge]
        val merged = mergeColors(prev, incomingColor) ?: TrackWhite
        if (prev == merged) continue
        edgeColors[edge] = merged

        val side = edge.travelDir.opposite()
        incomingByPoint.getOrPut(edge.pt) { mutableMapOf() }[side] = merged

        if (edge.pt == level.exit) continue
        val cell = board[edge.pt] ?: continue

        when {
            cell.type == TileType.BRIDGE -> {
                // Un pont conserve strictement l'axe et la couleur du flux qui le traverse.
                enqueue(
                    GridPoint(edge.pt.x + edge.travelDir.dx, edge.pt.y + edge.travelDir.dy),
                    edge.travelDir,
                    merged
                )
            }
            cell.type == TileType.BELT || cell.type.isWriter -> {
                val outCol = mergeColorList(incomingByPoint[edge.pt].orEmpty().values)
                if (outgoingByPoint[edge.pt] != outCol) {
                    outgoingByPoint[edge.pt] = outCol
                    enqueue(
                        GridPoint(edge.pt.x + cell.direction.dx, edge.pt.y + cell.direction.dy),
                        cell.direction,
                        outCol
                    )
                }
            }
            cell.type.isBranch -> {
                // La sortie par défaut d'un trieur reste toujours blanche (amorcée à l'étape 2).
                outgoingByPoint[edge.pt] = TrackWhite
            }
            else -> Unit
        }
    }

    // 4) Identifier les cases appartenant déjà à un fil blanc (hors port de sortie).
    val whiteWirePoints = incomingByPoint.entries
        .filter { (pt, sides) -> pt != level.exit && sides.values.any { it == TrackWhite } }
        .map { it.key }
        .toSet()

    // 5) Construire la représentation visuelle par axe de chaque pont
    val bridges = mutableMapOf<GridPoint, BridgeVisual>()
    board.forEach { (pt, cell) ->
        if (cell.type != TileType.BRIDGE) return@forEach
        val eastCol = edgeColors[FlowEdge(pt, Direction.EAST)]
        val westCol = edgeColors[FlowEdge(pt, Direction.WEST)]
        val southCol = edgeColors[FlowEdge(pt, Direction.SOUTH)]
        val northCol = edgeColors[FlowEdge(pt, Direction.NORTH)]

        val hCol = mergeColors(eastCol, westCol) ?: TrackWhite
        val vCol = mergeColors(southCol, northCol) ?: TrackWhite

        val hDir = when {
            eastCol != null && westCol == null -> Direction.EAST
            westCol != null && eastCol == null -> Direction.WEST
            eastCol != null -> Direction.EAST
            else -> null
        }
        val vDir = when {
            southCol != null && northCol == null -> Direction.SOUTH
            northCol != null && southCol == null -> Direction.NORTH
            southCol != null -> Direction.SOUTH
            else -> null
        }
        bridges[pt] = BridgeVisual(
            horizontalColor = hCol,
            verticalColor = vCol,
            horizontalFlowDir = hDir,
            verticalFlowDir = vDir
        )
    }

    return TrackVisuals(
        incomingColors = incomingByPoint,
        outgoingColors = outgoingByPoint,
        whiteWirePoints = whiteWirePoints,
        bridges = bridges
    )
}

internal fun DrawScope.drawActiveAnimatedTrail(
    trace: SimulationResult,
    activeStepIndex: Int,
    headOffset: Offset,
    forceFailureColor: Boolean = false,
    level: LevelDefinition,
    cellW: Float,
    cellH: Float,
    unit: Float
) {
    val steps = trace.steps
    if (steps.isEmpty()) return

    val endIdx = activeStepIndex.coerceIn(0, steps.lastIndex)
    val currentEvent = steps[endIdx].eventType
    val trailColor = when {
        forceFailureColor && endIdx == steps.lastIndex -> StatusRejected
        currentEvent == StepEventType.REACH_EXIT -> StatusAccepted
        currentEvent == StepEventType.FALL_OFF ||
            currentEvent == StepEventType.LOOP_DETECTED ||
            currentEvent == StepEventType.STEP_LIMIT -> StatusRejected
        else -> steps[endIdx].tape.firstOrNull()?.let { Nucleotide.fromChar(it)?.primaryColor() } ?: BioCyan
    }

    val path = Path()
    for (i in 0 until endIdx) {
        val st = steps[i]
        val cx = (st.x.coerceIn(0, level.width - 1) + 0.5f) * cellW
        val cy = (st.y.coerceIn(0, level.height - 1) + 0.5f) * cellH
        if (i == 0) path.moveTo(cx, cy) else path.lineTo(cx, cy)
    }
    if (endIdx == 0) {
        path.moveTo(headOffset.x, headOffset.y)
    } else {
        path.lineTo(headOffset.x, headOffset.y)
    }

    drawPath(
        path = path,
        color = trailColor.copy(alpha = 0.26f),
        style = Stroke(width = unit * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = path,
        color = trailColor.copy(alpha = 0.94f),
        style = Stroke(width = unit * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

internal fun DrawScope.drawPreviewPathsOverlay(
    paths: List<PreviewPathTrace>,
    focusedIndex: Int?,
    dimFactor: Float = 1f,
    level: LevelDefinition,
    cellW: Float,
    cellH: Float,
    unit: Float,
    textMeasurer: TextMeasurer
) {
    paths.forEachIndexed { idx, trace ->
        val steps = trace.simulation.steps
        if (steps.size < 2) return@forEachIndexed

        val isFocused = focusedIndex == null || focusedIndex == idx
        val pathColor = previewPathColor(idx, trace.passed)
        val alpha = when {
            focusedIndex == idx -> 0.92f
            focusedIndex == null -> 0.62f
            else -> 0.18f
        } * dimFactor
        val offsetPx = (idx - (paths.size - 1) / 2f) * unit * 0.105f

        val path = Path()
        steps.forEachIndexed { sIdx, st ->
            val clampedX = st.x.coerceIn(0, level.width - 1)
            val clampedY = st.y.coerceIn(0, level.height - 1)
            val px = (clampedX + 0.5f) * cellW + offsetPx
            val py = (clampedY + 0.5f) * cellH + offsetPx
            if (sIdx == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }

        val strokeEffect = if (trace.simulation.outcome == SimulationOutcome.ACCEPTED) null
        else PathEffect.dashPathEffect(floatArrayOf(unit * 0.18f, unit * 0.12f), 0f)

        drawPath(
            path = path,
            color = pathColor.copy(alpha = alpha),
            style = Stroke(
                width = if (focusedIndex == idx) unit * 0.085f else unit * 0.062f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = strokeEffect
            )
        )

        val last = steps.last()
        val endX = (last.x.coerceIn(0, level.width - 1) + 0.5f) * cellW + offsetPx
        val endY = (last.y.coerceIn(0, level.height - 1) + 0.5f) * cellH + offsetPx
        val badgeR = (unit * (if (isFocused) 0.165f else 0.12f)).coerceIn(8f, 16f)

        drawCircle(color = BoardSubstrate.copy(alpha = dimFactor), radius = badgeR + 2f, center = Offset(endX, endY))
        drawCircle(color = pathColor.copy(alpha = alpha.coerceAtLeast(0.55f * dimFactor)), radius = badgeR, center = Offset(endX, endY))

        val measured = textMeasurer.measure(
            text = trace.displayNumber.toString(),
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (badgeR * 1.1f / density).coerceIn(7f, 11f).sp,
                color = Color(0xFF12151A).copy(alpha = dimFactor.coerceAtLeast(0.3f))
            )
        )
        drawText(
            measured,
            topLeft = Offset(endX - measured.size.width / 2f, endY - measured.size.height / 2f)
        )
    }
}

internal fun DrawScope.drawDropPreviewCell(
    cell: GridCell,
    center: Offset,
    cellW: Float,
    cellH: Float,
    trackW: Float,
    unit: Float,
    textMeasurer: TextMeasurer,
    density: Float
) {
    val alpha = 0.72f
    when (cell.type) {
        TileType.BELT -> {
            val start = Offset(center.x - cell.direction.dx * cellW * 0.5f, center.y - cell.direction.dy * cellH * 0.5f)
            val end = Offset(center.x + cell.direction.dx * cellW * 0.5f, center.y + cell.direction.dy * cellH * 0.5f)
            drawLine(TrackWhite.copy(alpha = alpha), start, end, strokeWidth = trackW, cap = StrokeCap.Round)
            drawDirectionChevron(center, cell.direction, unit * 0.28f, TrackDotDark.copy(alpha = alpha))
        }
        TileType.BRIDGE -> {
            drawLine(TrackWhite.copy(alpha = alpha), Offset(center.x - cellW * 0.5f, center.y), Offset(center.x + cellW * 0.5f, center.y), strokeWidth = trackW, cap = StrokeCap.Round)
            drawLine(BoardSubstrate.copy(alpha = alpha), Offset(center.x, center.y - trackW * 1.1f), Offset(center.x, center.y + trackW * 1.1f), strokeWidth = trackW * 1.85f)
            drawLine(TrackWhite.copy(alpha = alpha), Offset(center.x, center.y - cellH * 0.5f), Offset(center.x, center.y + cellH * 0.5f), strokeWidth = trackW, cap = StrokeCap.Round)
        }
        TileType.BRANCH_CA, TileType.BRANCH_GT, TileType.BRANCH_XU -> {
            val (firstColor, secondColor) = when (cell.type) {
                TileType.BRANCH_CA -> BioCyan to BioCoral
                TileType.BRANCH_GT -> BioEmerald to BioAmber
                else -> BioViolet to BioMagenta
            }
            val firstDir = DnaSimulator.branchFirstDirection(cell)
            val secondDir = DnaSimulator.branchSecondDirection(cell)
            val defaultDir = cell.direction
            val discR = unit * 0.31f

            drawLine(
                color = TrackWhite.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + defaultDir.dx * cellW * 0.5f, center.y + defaultDir.dy * cellH * 0.5f),
                strokeWidth = trackW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = firstColor.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + firstDir.dx * cellW * 0.5f, center.y + firstDir.dy * cellH * 0.5f),
                strokeWidth = trackW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = secondColor.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + secondDir.dx * cellW * 0.5f, center.y + secondDir.dy * cellH * 0.5f),
                strokeWidth = trackW,
                cap = StrokeCap.Round
            )
            drawCircle(color = TrackWhite.copy(alpha = alpha), radius = discR, center = center)
            drawDirectionChevron(center, defaultDir, discR, TrackDotDark.copy(alpha = alpha))
        }
        TileType.WRITER_M, TileType.WRITER_L, TileType.WRITER_S,
        TileType.WRITER_K, TileType.WRITER_P, TileType.WRITER_W,
        TileType.WRITER_F, TileType.WRITER_H, TileType.WRITER_Z -> {
            val element = cell.type.proteinElement!!
            val label = if (element.isBond) "S-S" else "+${element.label}"
            val accent = element.primaryColor()
            val boxSize = unit * 0.62f
            val tl = Offset(center.x - boxSize / 2f, center.y - boxSize / 2f)
            val cr = CornerRadius(boxSize * (if (element.isBond) 0.16f else 0.30f))
            drawLine(
                color = TrackWhite.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + cell.direction.dx * cellW * 0.5f, center.y + cell.direction.dy * cellH * 0.5f),
                strokeWidth = trackW,
                cap = StrokeCap.Round
            )
            drawRoundRect(color = BoardSubstrate.copy(alpha = alpha), topLeft = tl, size = Size(boxSize, boxSize), cornerRadius = cr)
            drawRoundRect(color = accent.copy(alpha = alpha), topLeft = tl, size = Size(boxSize, boxSize), cornerRadius = cr, style = Stroke(width = unit * 0.075f))
            val fontSize = (unit * (if (element.isBond) 0.21f else 0.26f) / density).coerceIn(8f, 16f).sp
            val measured = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    color = accent.copy(alpha = alpha)
                )
            )
            drawText(
                measured,
                topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height / 2f)
            )
        }
        TileType.WRITER_C, TileType.WRITER_A, TileType.WRITER_G, TileType.WRITER_T,
        TileType.WRITER_X, TileType.WRITER_U -> {
            val (label, accent) = when (cell.type) {
                TileType.WRITER_C -> "+C" to BioCyan
                TileType.WRITER_A -> "+A" to BioCoral
                TileType.WRITER_G -> "+G" to BioEmerald
                TileType.WRITER_T -> "+T" to BioAmber
                TileType.WRITER_X -> "+X" to BioViolet
                else -> "+U" to BioMagenta
            }
            val discR = unit * 0.31f
            drawLine(
                color = TrackWhite.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + cell.direction.dx * cellW * 0.5f, center.y + cell.direction.dy * cellH * 0.5f),
                strokeWidth = trackW,
                cap = StrokeCap.Round
            )
            drawCircle(color = BoardSubstrate.copy(alpha = alpha), radius = discR, center = center)
            drawCircle(color = accent.copy(alpha = alpha), radius = discR, center = center, style = Stroke(width = unit * 0.075f))
            val fontSize = (unit * 0.26f / density).coerceIn(9f, 16f).sp
            val measured = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    color = accent.copy(alpha = alpha)
                )
            )
            drawText(
                measured,
                topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height / 2f)
            )
        }
        TileType.EMPTY -> Unit
    }
}
