package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.DnaSimulator
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.Nucleotide
import com.example.model.PreviewPathTrace
import com.example.model.SimulationResult
import com.example.model.SimulationStep
import com.example.model.StepEventType
import com.example.model.TileType
import androidx.compose.ui.graphics.PathEffect
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.BioMagenta
import com.example.ui.theme.BioViolet
import com.example.ui.theme.BoardGridDot
import com.example.ui.theme.BoardSubstrate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.TrackDotDark
import com.example.ui.theme.TrackWhite
import kotlin.math.abs
import kotlin.math.min

/**
 * Clean flat-geometric DNA chip renderer directly inspired by the CodonCraft reference screenshot:
 * - Matte charcoal recessed slab (#15181D) with sparse minimal center dots (no grid lines)
 * - Rounded solid white tracks with animated scrolling dark dots (turning cyan/orange/mint/amber
 *   automatically when flowing out of a Branch sensor!)
 * - Multicolor sweep-gradient circular IN beacon
 * - Bold mint-green hexagon OUT target
 * - Solid off-white circular Branch valves with vivid colored side arms
 */
@Composable
fun DnaBoardCanvas(
    level: LevelDefinition,
    board: Map<GridPoint, GridCell>,
    selectedTool: TileType,
    activeStep: SimulationStep? = null,
    prevStep: SimulationStep? = null,
    stepProgress: Float = 1f,
    activeTrace: SimulationResult? = null,
    activeStepIndex: Int = -1,
    isPlaying: Boolean = false,
    highlightFailure: Boolean = false,
    previewPaths: List<PreviewPathTrace> = emptyList(),
    showPreviewPaths: Boolean = false,
    focusedPreviewIndex: Int? = null,
    isEditingPorts: Boolean = false,
    dragHoverCell: GridPoint? = null,
    dragPreviewCell: GridCell? = null,
    dragSourceCell: GridPoint? = null,
    dragLockedTarget: Boolean = false,
    onBoardBoundsChanged: (Rect) -> Unit = {},
    onBoardCellDragStart: (from: GridPoint, cell: GridCell, pointerInRoot: Offset) -> Unit = { _, _, _ -> },
    onBoardToolDragStart: (tool: TileType, pointerInRoot: Offset) -> Unit = { _, _ -> },
    onBoardDragMove: (pointerInRoot: Offset) -> Unit = {},
    onBoardDragEnd: () -> Unit = {},
    onCellTap: (GridPoint) -> Unit,
    onBeltDrag: (from: GridPoint?, to: GridPoint, direction: Direction) -> Unit,
    interactive: Boolean = true,
    canvasTestTag: String = "dna_board_canvas",
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val haptics = LocalHapticFeedback.current
    val curBoard by rememberUpdatedState(board)
    val curSelectedTool by rememberUpdatedState(selectedTool)
    val curLevel by rememberUpdatedState(level)
    val curOnCellTap by rememberUpdatedState(onCellTap)
    val curOnBeltDrag by rememberUpdatedState(onBeltDrag)
    val curOnBoundsChanged by rememberUpdatedState(onBoardBoundsChanged)
    val curOnCellDragStart by rememberUpdatedState(onBoardCellDragStart)
    val curOnToolDragStart by rememberUpdatedState(onBoardToolDragStart)
    val curOnDragMove by rememberUpdatedState(onBoardDragMove)
    val curOnDragEnd by rememberUpdatedState(onBoardDragEnd)
    var boardBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    val infiniteTransition = rememberInfiniteTransition(label = "trackDots")
    val flowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flowPhase"
    )

    var lastDraggedCell by remember { mutableStateOf<GridPoint?>(null) }

    // Propage les couleurs de jonctions à travers tapis, ponts, écrivains et jonctions suivantes.
    val trackVisuals = remember(level.id, level.entry, level.exit, level.width, level.height, board) {
        computeTrackVisuals(level, board)
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val aspect = level.width.toFloat() / level.height.toFloat()
        val boardWidth = if (maxWidth / maxHeight > aspect) maxHeight * aspect else maxWidth
        val boardHeight = boardWidth / aspect
        val slabShape = RoundedCornerShape(28.dp)

        val boardDescription = stringResource(R.string.sim_board_content_desc, level.width, level.height)

        Canvas(
            modifier = Modifier
                .size(boardWidth, boardHeight)
                .onGloballyPositioned { coords ->
                    val rect = coords.boundsInRoot()
                    boardBoundsInRoot = rect
                    curOnBoundsChanged(rect)
                }
                .clip(slabShape)
                .background(BoardSubstrate)
                .testTag(canvasTestTag)
                .semantics {
                    contentDescription = boardDescription
                }
                .then(
                    if (interactive) {
                        Modifier
                            .pointerInput(level.id, level.width, level.height, isEditingPorts) {
                                detectTapGestures { offset ->
                                    val cellW = size.width / level.width.toFloat()
                                    val cellH = size.height / level.height.toFloat()
                                    val gx = (offset.x / cellW).toInt().coerceIn(0, level.width - 1)
                                    val gy = (offset.y / cellH).toInt().coerceIn(0, level.height - 1)
                                    curOnCellTap(GridPoint(gx, gy))
                                }
                            }
                            .pointerInput(level.id, level.width, level.height, isEditingPorts) {
                    if (!isEditingPorts) {
                        val touchSlop = viewConfiguration.touchSlop
                        val longPressMs = 220L
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val cellW = size.width / level.width.toFloat()
                            val cellH = size.height / level.height.toFloat()
                            fun pointAt(pos: Offset) = GridPoint(
                                (pos.x / cellW).toInt().coerceIn(0, level.width - 1),
                                (pos.y / cellH).toInt().coerceIn(0, level.height - 1)
                            )

                            val startPt = pointAt(down.position)
                            val lvl = curLevel
                            val startCell = curBoard[startPt]?.takeIf {
                                it.type != TileType.EMPTY && startPt != lvl.entry && startPt != lvl.exit
                            }
                            val tool = curSelectedTool
                            val downTime = System.currentTimeMillis()

                            // Mode: 0 = undecided, 1 = move/drop drag, 2 = belt/erase draw
                            var mode = 0
                            var lastPos = down.position
                            var prevBeltPt = startPt

                            if (tool == TileType.EMPTY) {
                                // Wait for drag slop before erasing sequence
                                while (mode == 0) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || change.changedToUpIgnoreConsumed()) return@awaitEachGesture
                                    lastPos = change.position
                                    if ((lastPos - down.position).getDistance() > touchSlop) {
                                        mode = 2
                                        change.consume()
                                        curOnCellTap(startPt)
                                        val pt = pointAt(lastPos)
                                        if (pt != prevBeltPt) {
                                            curOnCellTap(pt)
                                            prevBeltPt = pt
                                        }
                                    }
                                }
                            } else if (tool == TileType.BELT) {
                                while (mode == 0) {
                                    val remaining = if (startCell != null) {
                                        (longPressMs - (System.currentTimeMillis() - downTime)).coerceAtLeast(1L)
                                    } else {
                                        Long.MAX_VALUE
                                    }
                                    val event = if (startCell != null) {
                                        withTimeoutOrNull(remaining) {
                                            awaitPointerEvent(PointerEventPass.Main)
                                        }
                                    } else {
                                        awaitPointerEvent(PointerEventPass.Main)
                                    }
                                    if (event == null && startCell != null) {
                                        // Hold on placed element: lift it into move mode!
                                        mode = 1
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        curOnCellDragStart(startPt, startCell, boardBoundsInRoot.topLeft + lastPos)
                                        break
                                    }
                                    val change = event?.changes?.firstOrNull { it.id == down.id }
                                    if (change == null || change.changedToUpIgnoreConsumed()) return@awaitEachGesture
                                    lastPos = change.position
                                    if ((lastPos - down.position).getDistance() > touchSlop) {
                                        mode = 2
                                        change.consume()
                                        val pt = pointAt(lastPos)
                                        if (pt != prevBeltPt) {
                                            val dx = pt.x - prevBeltPt.x
                                            val dy = pt.y - prevBeltPt.y
                                            val dir = if (abs(dx) >= abs(dy)) {
                                                if (dx > 0) Direction.EAST else Direction.WEST
                                            } else {
                                                if (dy > 0) Direction.SOUTH else Direction.NORTH
                                            }
                                            curOnBeltDrag(prevBeltPt, pt, dir)
                                            prevBeltPt = pt
                                        }
                                    }
                                }
                            } else {
                                // Node tool selected (junction, writer, bridge): drag immediately moves placed cell or drags new tool
                                while (mode == 0) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || change.changedToUpIgnoreConsumed()) return@awaitEachGesture
                                    lastPos = change.position
                                    if ((lastPos - down.position).getDistance() > touchSlop) {
                                        mode = 1
                                        change.consume()
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (startCell != null) {
                                            curOnCellDragStart(startPt, startCell, boardBoundsInRoot.topLeft + lastPos)
                                        } else {
                                            curOnToolDragStart(tool, boardBoundsInRoot.topLeft + lastPos)
                                        }
                                    }
                                }
                            }

                            lastDraggedCell = prevBeltPt
                            var done = false
                            while (!done) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null || change.changedToUpIgnoreConsumed()) {
                                    change?.consume()
                                    if (mode == 1) curOnDragEnd()
                                    lastDraggedCell = null
                                    done = true
                                } else {
                                    change.consume()
                                    lastPos = change.position
                                    if (mode == 1) {
                                        curOnDragMove(boardBoundsInRoot.topLeft + lastPos)
                                    } else {
                                        val pt = pointAt(lastPos)
                                        if (pt != prevBeltPt) {
                                            if (tool == TileType.EMPTY) {
                                                curOnCellTap(pt)
                                            } else {
                                                val dx = pt.x - prevBeltPt.x
                                                val dy = pt.y - prevBeltPt.y
                                                val dir = if (abs(dx) >= abs(dy)) {
                                                    if (dx > 0) Direction.EAST else Direction.WEST
                                                } else {
                                                    if (dy > 0) Direction.SOUTH else Direction.NORTH
                                                }
                                                curOnBeltDrag(prevBeltPt, pt, dir)
                                            }
                                            prevBeltPt = pt
                                            lastDraggedCell = pt
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                    } else {
                        Modifier
                    }
                )
        ) {
            val cellW = size.width / level.width.toFloat()
            val cellH = size.height / level.height.toFloat()
            val unit = min(cellW, cellH)
            val trackW = unit * 0.165f

            // 1) Minimalist sparse dots at cell centers
            for (gy in 0 until level.height) {
                for (gx in 0 until level.width) {
                    val pt = GridPoint(gx, gy)
                    if (pt == level.entry || pt == level.exit) continue
                    val cell = board[pt]
                    if (cell == null || cell.type == TileType.EMPTY) {
                        drawCircle(
                            color = BoardGridDot,
                            radius = (unit * 0.045f).coerceIn(2.6f, 5.2f),
                            center = Offset((gx + 0.5f) * cellW, (gy + 0.5f) * cellH)
                        )
                    }
                }
            }

            // 2) Draw short connector stub exiting IN port into grid
            val entryCenter = Offset((level.entry.x + 0.5f) * cellW, (level.entry.y + 0.5f) * cellH)
            val entryDir = DnaSimulator.entryDirectionFor(level.entry, level.width, level.height)
            val nextFromEntry = GridPoint(level.entry.x + entryDir.dx, level.entry.y + entryDir.dy)
            if (nextFromEntry == level.exit || (board[nextFromEntry]?.type ?: TileType.EMPTY) != TileType.EMPTY) {
                val edge = Offset(entryCenter.x + entryDir.dx * cellW * 0.5f, entryCenter.y + entryDir.dy * cellH * 0.5f)
                drawDottedPipe(entryCenter, edge, trackW, TrackWhite, flowPhase, unit)
            }

            // 2.5) Draw incoming connector stubs into OUT hexagon so adjacent elements connect seamlessly
            val exitCenter = Offset((level.exit.x + 0.5f) * cellW, (level.exit.y + 0.5f) * cellH)
            val exitIncoming = findIncomingDirectionsFlat(level.exit, level, board)
            exitIncoming.forEach { srcDir ->
                val inEdge = Offset(exitCenter.x + srcDir.dx * cellW * 0.5f, exitCenter.y + srcDir.dy * cellH * 0.5f)
                val col = trackVisuals.rawIncomingColor(level.exit, srcDir)
                drawDottedPipe(inEdge, exitCenter, trackW, col, flowPhase, unit)
            }

            // 3) Draw all belt pipes, bridge pipes, and node arms FIRST (under discs so joints are seamless)
            // Render colored cells before white-wire cells so white joints stay crisp with zero color bleed.
            val orderedCells = board.entries.sortedBy { (pt, _) ->
                if (pt in trackVisuals.whiteWirePoints) 1 else 0
            }
            orderedCells.forEach { (pt, cell) ->
                if (pt.x !in 0 until level.width || pt.y !in 0 until level.height ||
                    pt == level.entry || pt == level.exit || pt == dragSourceCell
                ) return@forEach
                val center = Offset((pt.x + 0.5f) * cellW, (pt.y + 0.5f) * cellH)

                when (cell.type) {
                    TileType.BELT -> {
                        val outColor = trackVisuals.outgoingColor(pt)
                        val incomingDirs = findIncomingDirectionsFlat(pt, level, board)
                        val outEdge = Offset(
                            center.x + cell.direction.dx * cellW * 0.5f,
                            center.y + cell.direction.dy * cellH * 0.5f
                        )
                        val sources = if (incomingDirs.isEmpty()) listOf(cell.direction.opposite()) else incomingDirs
                        val nextPt = GridPoint(pt.x + cell.direction.dx, pt.y + cell.direction.dy)
                        val terminates = nextPt != level.exit &&
                            (nextPt.x !in 0 until level.width || nextPt.y !in 0 until level.height ||
                                (board[nextPt]?.type ?: TileType.EMPTY) == TileType.EMPTY)
                        val effectiveOut = if (terminates) {
                            Offset(center.x + cell.direction.dx * cellW * 0.25f, center.y + cell.direction.dy * cellH * 0.25f)
                        } else outEdge

                        sources.forEach { srcDir ->
                            val inEdge = Offset(
                                center.x + srcDir.dx * cellW * 0.5f,
                                center.y + srcDir.dy * cellH * 0.5f
                            )
                            val inColor = if (incomingDirs.isEmpty()) outColor else trackVisuals.incomingColor(pt, srcDir)
                            drawSplitCurvedPipe(inEdge, center, effectiveOut, trackW, inColor, outColor, flowPhase, unit)
                        }
                    }

                    TileType.BRIDGE -> {
                        val bridge = trackVisuals.bridgeVisual(pt)
                        // Horizontal pipe (under)
                        val left = Offset(pt.x * cellW, center.y)
                        val right = Offset((pt.x + 1) * cellW, center.y)
                        drawLine(bridge.horizontalColor, left, right, strokeWidth = trackW, cap = StrokeCap.Round)
                        when (bridge.horizontalFlowDir) {
                            Direction.EAST -> drawDotStream(left, right, unit, flowPhase)
                            Direction.WEST -> drawDotStream(right, left, unit, flowPhase)
                            else -> Unit
                        }
                        // Small charcoal gap for clean over/under illusion
                        drawLine(BoardSubstrate, Offset(center.x, center.y - trackW * 1.1f), Offset(center.x, center.y + trackW * 1.1f), strokeWidth = trackW * 1.85f)
                        // Vertical pipe (over)
                        val top = Offset(center.x, pt.y * cellH)
                        val bottom = Offset(center.x, (pt.y + 1) * cellH)
                        drawLine(bridge.verticalColor, top, bottom, strokeWidth = trackW, cap = StrokeCap.Round)
                        when (bridge.verticalFlowDir) {
                            Direction.SOUTH -> drawDotStream(top, bottom, unit, flowPhase)
                            Direction.NORTH -> drawDotStream(bottom, top, unit, flowPhase)
                            else -> Unit
                        }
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
                        val outColor = trackVisuals.outgoingColor(pt)

                        // Incoming connector stubs reaching cleanly from cell border to center (no gap!)
                        findIncomingDirectionsFlat(pt, level, board).forEach { srcDir ->
                            val inEdge = Offset(center.x + srcDir.dx * cellW * 0.5f, center.y + srcDir.dy * cellH * 0.5f)
                            val inCol = trackVisuals.incomingColor(pt, srcDir)
                            drawDottedPipe(inEdge, center, trackW, inCol, flowPhase, unit)
                        }

                        // La sortie par défaut d'un trieur reste toujours blanche.
                        val defaultEdge = Offset(center.x + defaultDir.dx * cellW * 0.5f, center.y + defaultDir.dy * cellH * 0.5f)
                        drawDottedPipe(center, defaultEdge, trackW, TrackWhite, flowPhase, unit)

                        // Vivid colored side arms reaching cleanly to the cell edge
                        val firstEdge = Offset(center.x + firstDir.dx * cellW * 0.5f, center.y + firstDir.dy * cellH * 0.5f)
                        val secondEdge = Offset(center.x + secondDir.dx * cellW * 0.5f, center.y + secondDir.dy * cellH * 0.5f)
                        drawLine(firstColor, center, firstEdge, strokeWidth = trackW, cap = StrokeCap.Round)
                        drawLine(secondColor, center, secondEdge, strokeWidth = trackW, cap = StrokeCap.Round)
                    }

                    TileType.WRITER_C, TileType.WRITER_A, TileType.WRITER_G, TileType.WRITER_T,
                    TileType.WRITER_X, TileType.WRITER_U -> {
                        val outColor = trackVisuals.outgoingColor(pt)
                        // Incoming connector stubs reaching cleanly from cell border to center (no gap!)
                        findIncomingDirectionsFlat(pt, level, board).forEach { srcDir ->
                            val inEdge = Offset(center.x + srcDir.dx * cellW * 0.5f, center.y + srcDir.dy * cellH * 0.5f)
                            val inCol = trackVisuals.incomingColor(pt, srcDir)
                            drawDottedPipe(inEdge, center, trackW, inCol, flowPhase, unit)
                        }

                        val outEdge = Offset(
                            center.x + cell.direction.dx * cellW * 0.5f,
                            center.y + cell.direction.dy * cellH * 0.5f
                        )
                        drawDottedPipe(center, outEdge, trackW, outColor, flowPhase, unit)
                    }

                    TileType.EMPTY -> Unit

                    else -> if (cell.type.isProteinWriter) {
                        val outColor = trackVisuals.outgoingColor(pt)
                        findIncomingDirectionsFlat(pt, level, board).forEach { srcDir ->
                            val inEdge = Offset(center.x + srcDir.dx * cellW * 0.5f, center.y + srcDir.dy * cellH * 0.5f)
                            val inCol = trackVisuals.incomingColor(pt, srcDir)
                            drawDottedPipe(inEdge, center, trackW, inCol, flowPhase, unit)
                        }
                        val outEdge = Offset(
                            center.x + cell.direction.dx * cellW * 0.5f,
                            center.y + cell.direction.dy * cellH * 0.5f
                        )
                        drawDottedPipe(center, outEdge, trackW, outColor, flowPhase, unit)
                    }
                }
            }

            // 4) Draw Node Discs (Branches & Writers) cleanly ON TOP of all pipe joints
            board.forEach { (pt, cell) ->
                if (pt.x !in 0 until level.width || pt.y !in 0 until level.height ||
                    pt == level.entry || pt == level.exit || pt == dragSourceCell
                ) return@forEach
                val center = Offset((pt.x + 0.5f) * cellW, (pt.y + 0.5f) * cellH)

                when {
                    cell.type.isBranch -> {
                        val isActive = activeStep != null && activeStep.x == pt.x && activeStep.y == pt.y
                        val defaultDir = cell.direction

                        // Solid white valve disc with warm luminous pulse when reading a base
                        val discR = unit * 0.31f
                        if (isActive) {
                            val pulseColor = activeStep.affectedBase?.primaryColor() ?: BioCoral
                            drawCircle(
                                color = pulseColor.copy(alpha = 0.22f),
                                radius = discR * 1.85f,
                                center = center
                            )
                            drawCircle(
                                color = pulseColor.copy(alpha = 0.65f),
                                radius = discR * 1.32f,
                                center = center,
                                style = Stroke(width = unit * 0.06f)
                            )
                        }
                        drawCircle(color = TrackWhite, radius = discR, center = center)

                        // Minimal directional chevron pointing along defaultDir so up vs down is unmistakable
                        drawDirectionChevron(center, defaultDir, discR, TrackDotDark)
                    }

                    cell.type.isProteinWriter -> {
                        val element = cell.type.proteinElement!!
                        val label = if (element.isBond) "S-S" else "+${element.label}"
                        val accent = element.primaryColor()
                        val isActive = activeStep != null && activeStep.x == pt.x && activeStep.y == pt.y
                        val boxSize = unit * 0.62f
                        val tl = Offset(center.x - boxSize / 2f, center.y - boxSize / 2f)
                        val cr = CornerRadius(boxSize * (if (element.isBond) 0.16f else 0.30f))
                        if (isActive) {
                            val haloSize = boxSize * 1.45f
                            drawRoundRect(
                                color = accent.copy(alpha = 0.28f),
                                topLeft = Offset(center.x - haloSize / 2f, center.y - haloSize / 2f),
                                size = Size(haloSize, haloSize),
                                cornerRadius = CornerRadius(haloSize * 0.32f)
                            )
                        }
                        drawRoundRect(color = BoardSubstrate, topLeft = tl, size = Size(boxSize, boxSize), cornerRadius = cr)
                        drawRoundRect(color = accent, topLeft = tl, size = Size(boxSize, boxSize), cornerRadius = cr, style = Stroke(width = unit * 0.075f))

                        val fontSize = (unit * (if (element.isBond) 0.20f else 0.26f) / density).coerceIn(8f, 15f).sp
                        val measured = textMeasurer.measure(
                            text = label,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = fontSize,
                                color = accent
                            )
                        )
                        drawText(
                            measured,
                            topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height / 2f)
                        )
                    }

                    cell.type == TileType.WRITER_C || cell.type == TileType.WRITER_A ||
                        cell.type == TileType.WRITER_G || cell.type == TileType.WRITER_T ||
                        cell.type == TileType.WRITER_X || cell.type == TileType.WRITER_U -> {
                        val (label, accent) = when (cell.type) {
                            TileType.WRITER_C -> "+C" to BioCyan
                            TileType.WRITER_A -> "+A" to BioCoral
                            TileType.WRITER_G -> "+G" to BioEmerald
                            TileType.WRITER_T -> "+T" to BioAmber
                            TileType.WRITER_X -> "+X" to BioViolet
                            else -> "+U" to BioMagenta
                        }
                        val discR = unit * 0.31f
                        drawCircle(color = BoardSubstrate, radius = discR, center = center)
                        drawCircle(color = accent, radius = discR, center = center, style = Stroke(width = unit * 0.075f))

                        val fontSize = (unit * 0.26f / density).coerceIn(9f, 16f).sp
                        val measured = textMeasurer.measure(
                            text = label,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = fontSize,
                                color = accent
                            )
                        )
                        drawText(
                            measured,
                            topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height / 2f)
                        )
                    }

                    else -> Unit
                }
            }

            // 5) Iconic Multicolor Ring IN Port
            val inRadius = unit * 0.36f
            val rainbowBrush = Brush.sweepGradient(
                colors = listOf(BioEmerald, BioCyan, Color(0xFF9B72FF), BioCoral, BioAmber, BioEmerald),
                center = entryCenter
            )
            drawCircle(color = BoardSubstrate, radius = inRadius, center = entryCenter)
            drawCircle(brush = rainbowBrush, radius = inRadius, center = entryCenter, style = Stroke(width = unit * 0.115f))
            drawCircle(color = TrackWhite, radius = unit * 0.115f, center = entryCenter)

            // 6) Iconic Mint-Green Hexagon OUT Port (pulses when a sequence arrives!)
            val exitHit = activeStep?.eventType == StepEventType.REACH_EXIT
            if (exitHit) {
                val glowR = unit * (0.48f + 0.16f * stepProgress)
                drawPath(
                    createHexagonPath(exitCenter, glowR),
                    color = StatusAccepted.copy(alpha = (0.42f * (1f - stepProgress * 0.45f)))
                )
            }
            val hexPath = createHexagonPath(exitCenter, unit * 0.38f)
            drawPath(hexPath, color = if (exitHit) Color(0xFF1D3B30) else Color(0xFF1A2226))
            drawPath(hexPath, color = StatusAccepted, style = Stroke(width = unit * (if (exitHit) 0.13f else 0.105f), join = StrokeJoin.Round))
            drawCircle(color = StatusAccepted, radius = unit * (if (exitHit) 0.16f else 0.125f), center = exitCenter)

            // 6.5) Live Path Overlay for the first example sequences (dims subtly during active animated run)
            if (showPreviewPaths && previewPaths.isNotEmpty()) {
                drawPreviewPathsOverlay(
                    paths = previewPaths,
                    focusedIndex = focusedPreviewIndex,
                    dimFactor = if (isPlaying && activeTrace != null) 0.25f else 1f,
                    level = level,
                    cellW = cellW,
                    cellH = cellH,
                    unit = unit,
                    textMeasurer = textMeasurer
                )
            }

            // 6.8) Growing Animated Trail during active Run / Test playback!
            val interpolatedCenter = if (activeStep != null) {
                val px = if (prevStep != null && prevStep.stepIndex != activeStep.stepIndex) {
                    prevStep.x + (activeStep.x - prevStep.x) * stepProgress
                } else activeStep.x.toFloat()
                val py = if (prevStep != null && prevStep.stepIndex != activeStep.stepIndex) {
                    prevStep.y + (activeStep.y - prevStep.y) * stepProgress
                } else activeStep.y.toFloat()
                Offset((px + 0.5f) * cellW, (py + 0.5f) * cellH)
            } else null

            if (activeTrace != null && activeStepIndex >= 0 && interpolatedCenter != null) {
                drawActiveAnimatedTrail(
                    trace = activeTrace,
                    activeStepIndex = activeStepIndex,
                    headOffset = interpolatedCenter,
                    forceFailureColor = highlightFailure,
                    level = level,
                    cellW = cellW,
                    cellH = cellH,
                    unit = unit
                )
            }

            // 7) Vivid Moving Enzyme Packet (shows front nucleotide letter or ✓/× pulse!)
            if (activeStep != null && interpolatedCenter != null) {
                val pCenter = interpolatedCenter
                val isFinalStep = activeTrace != null && activeStepIndex == activeTrace.steps.lastIndex
                val isForcedFail = highlightFailure && isFinalStep
                val isRejectEvent = isForcedFail ||
                    activeStep.eventType == StepEventType.FALL_OFF ||
                    activeStep.eventType == StepEventType.LOOP_DETECTED ||
                    activeStep.eventType == StepEventType.STEP_LIMIT
                val isAcceptEvent = !isForcedFail && activeStep.eventType == StepEventType.REACH_EXIT
                val headBase = activeStep.tape.firstOrNull()?.let { Nucleotide.fromChar(it) }

                val ringColor = when {
                    isAcceptEvent -> StatusAccepted
                    isRejectEvent -> StatusRejected
                    else -> headBase?.primaryColor() ?: BioCyan
                }

                // Expanding soft radial glow halo (matching reference video 00:01)
                val haloScale = if (isAcceptEvent || isRejectEvent) 0.56f + 0.16f * stepProgress else 0.48f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.72f),
                            ringColor.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        center = pCenter,
                        radius = unit * haloScale
                    ),
                    radius = unit * haloScale,
                    center = pCenter
                )
                drawCircle(color = ringColor, radius = unit * 0.23f, center = pCenter)
                drawCircle(color = TrackWhite.copy(alpha = 0.85f), radius = unit * 0.23f, center = pCenter, style = Stroke(width = 2.5f))

                val symbol = when {
                    isAcceptEvent -> "✓"
                    isRejectEvent -> "×"
                    headBase != null -> headBase.code.toString()
                    else -> "∅"
                }
                val fontSize = (unit * 0.27f / density).coerceIn(10f, 16f).sp
                val measured = textMeasurer.measure(
                    text = symbol,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = fontSize,
                        color = Color(0xFF14181E)
                    )
                )
                drawText(
                    measured,
                    topLeft = Offset(pCenter.x - measured.size.width / 2f, pCenter.y - measured.size.height / 2f)
                )
            }

            // 8) Drag-and-drop source outline & target drop highlight + live auto-oriented ghost preview
            if (dragSourceCell != null && dragSourceCell != dragHoverCell) {
                val srcTopLeft = Offset(dragSourceCell.x * cellW + unit * 0.08f, dragSourceCell.y * cellH + unit * 0.08f)
                val srcSize = Size(cellW - unit * 0.16f, cellH - unit * 0.16f)
                drawRoundRect(
                    color = BoardGridDot.copy(alpha = 0.7f),
                    topLeft = srcTopLeft,
                    size = srcSize,
                    cornerRadius = CornerRadius(unit * 0.18f, unit * 0.18f),
                    style = Stroke(
                        width = unit * 0.045f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(unit * 0.14f, unit * 0.1f), 0f)
                    )
                )
            }

            if (dragHoverCell != null) {
                val pad = unit * 0.05f
                val targetTopLeft = Offset(dragHoverCell.x * cellW + pad, dragHoverCell.y * cellH + pad)
                val targetSize = Size(cellW - pad * 2f, cellH - pad * 2f)
                val highlightColor = if (dragLockedTarget) StatusRejected else BioCyan
                drawRoundRect(
                    color = highlightColor.copy(alpha = 0.16f),
                    topLeft = targetTopLeft,
                    size = targetSize,
                    cornerRadius = CornerRadius(unit * 0.22f, unit * 0.22f)
                )
                drawRoundRect(
                    color = highlightColor.copy(alpha = 0.9f),
                    topLeft = targetTopLeft,
                    size = targetSize,
                    cornerRadius = CornerRadius(unit * 0.22f, unit * 0.22f),
                    style = Stroke(width = unit * 0.055f)
                )

                if (!dragLockedTarget && dragPreviewCell != null) {
                    val center = Offset((dragHoverCell.x + 0.5f) * cellW, (dragHoverCell.y + 0.5f) * cellH)
                    drawDropPreviewCell(
                        cell = dragPreviewCell,
                        center = center,
                        cellW = cellW,
                        cellH = cellH,
                        trackW = trackW,
                        unit = unit,
                        textMeasurer = textMeasurer,
                        density = density
                    )
                }
            }
        }
    }
}
