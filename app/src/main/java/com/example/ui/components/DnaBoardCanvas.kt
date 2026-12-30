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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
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
import com.example.model.SimulationStep
import com.example.model.StepEventType
import com.example.model.TileType
import androidx.compose.ui.graphics.PathEffect
import com.example.ui.theme.BioAmber
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.BoardGridDot
import com.example.ui.theme.BoardSubstrate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.TrackDotDark
import com.example.ui.theme.TrackWhite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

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

    // Automatically propagate vivid nucleotide colors along connected belts exiting a branch sensor.
    val beltColorMap = remember(level.id, level.entry, level.exit, level.width, level.height, board) {
        computeTrackColors(level, board)
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val aspect = level.width.toFloat() / level.height.toFloat()
        val boardWidth = if (maxWidth / maxHeight > aspect) maxHeight * aspect else maxWidth
        val boardHeight = boardWidth / aspect
        val slabShape = RoundedCornerShape(28.dp)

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
                .testTag("dna_board_canvas")
                .semantics {
                    contentDescription = "Grille ADN ${level.width} par ${level.height}"
                }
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

            // 2) Draw short connector stub exiting IN port downward into grid
            val entryCenter = Offset((level.entry.x + 0.5f) * cellW, (level.entry.y + 0.5f) * cellH)
            val entryDir = DnaSimulator.entryDirectionFor(level.entry, level.width, level.height)
            val nextFromEntry = GridPoint(level.entry.x + entryDir.dx, level.entry.y + entryDir.dy)
            if (nextFromEntry == level.exit || (board[nextFromEntry]?.type ?: TileType.EMPTY) != TileType.EMPTY) {
                val edge = Offset(entryCenter.x + entryDir.dx * cellW * 0.5f, entryCenter.y + entryDir.dy * cellH * 0.5f)
                drawDottedPipe(entryCenter, edge, trackW, TrackWhite, flowPhase, unit)
            }

            // 3) Draw all belt pipes & bridges first (under node discs so joints look razor crisp!)
            board.forEach { (pt, cell) ->
                if (pt.x !in 0 until level.width || pt.y !in 0 until level.height ||
                    pt == level.entry || pt == level.exit || pt == dragSourceCell
                ) return@forEach
                val center = Offset((pt.x + 0.5f) * cellW, (pt.y + 0.5f) * cellH)

                when (cell.type) {
                    TileType.BELT -> {
                        val pipeColor = beltColorMap[pt] ?: TrackWhite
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
                            drawCurvedDottedPipe(inEdge, center, effectiveOut, trackW, pipeColor, flowPhase, unit)
                        }
                    }

                    TileType.BRIDGE -> {
                        // Horizontal pipe
                        val left = Offset(pt.x * cellW, center.y)
                        val right = Offset((pt.x + 1) * cellW, center.y)
                        drawLine(TrackWhite, left, right, strokeWidth = trackW, cap = StrokeCap.Butt)
                        // Small charcoal gap for clean over/under illusion
                        drawLine(BoardSubstrate, Offset(center.x, center.y - trackW * 1.1f), Offset(center.x, center.y + trackW * 1.1f), strokeWidth = trackW * 1.85f)
                        // Vertical pipe on top
                        val top = Offset(center.x, pt.y * cellH)
                        val bottom = Offset(center.x, (pt.y + 1) * cellH)
                        drawLine(TrackWhite, top, bottom, strokeWidth = trackW, cap = StrokeCap.Butt)
                        // Dots on vertical pipe
                        drawDotStream(top, bottom, unit, flowPhase)
                    }

                    else -> Unit
                }
            }

            // 4) Draw Node Discs (Branches & Writers) on top of tracks
            board.forEach { (pt, cell) ->
                if (pt.x !in 0 until level.width || pt.y !in 0 until level.height ||
                    pt == level.entry || pt == level.exit || pt == dragSourceCell
                ) return@forEach
                val center = Offset((pt.x + 0.5f) * cellW, (pt.y + 0.5f) * cellH)

                when (cell.type) {
                    TileType.BRANCH_CA, TileType.BRANCH_GT -> {
                        val isActive = activeStep != null && activeStep.x == pt.x && activeStep.y == pt.y
                        val firstColor = if (cell.type == TileType.BRANCH_CA) BioCyan else BioEmerald
                        val secondColor = if (cell.type == TileType.BRANCH_CA) BioCoral else BioAmber
                        val firstDir = DnaSimulator.branchFirstDirection(cell)
                        val secondDir = DnaSimulator.branchSecondDirection(cell)
                        val defaultDir = cell.direction

                        // Straight white continuation arm
                        drawLine(
                            color = TrackWhite,
                            start = center,
                            end = Offset(center.x + defaultDir.dx * cellW * 0.5f, center.y + defaultDir.dy * cellH * 0.5f),
                            strokeWidth = trackW,
                            cap = StrokeCap.Butt
                        )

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

                        // Vivid colored side arms reaching cleanly to the cell edge
                        val firstEdge = Offset(center.x + firstDir.dx * cellW * 0.5f, center.y + firstDir.dy * cellH * 0.5f)
                        val secondEdge = Offset(center.x + secondDir.dx * cellW * 0.5f, center.y + secondDir.dy * cellH * 0.5f)
                        drawLine(firstColor, center, firstEdge, strokeWidth = trackW, cap = StrokeCap.Round)
                        drawLine(secondColor, center, secondEdge, strokeWidth = trackW, cap = StrokeCap.Round)

                        // Minimal directional chevron pointing along defaultDir so up vs down is unmistakable
                        drawDirectionChevron(center, defaultDir, discR, TrackDotDark)
                    }

                    TileType.WRITER_C, TileType.WRITER_A, TileType.WRITER_G, TileType.WRITER_T -> {
                        val (label, accent) = when (cell.type) {
                            TileType.WRITER_C -> "+C" to BioCyan
                            TileType.WRITER_A -> "+A" to BioCoral
                            TileType.WRITER_G -> "+G" to BioEmerald
                            else -> "+T" to BioAmber
                        }
                        val outEdge = Offset(
                            center.x + cell.direction.dx * cellW * 0.5f,
                            center.y + cell.direction.dy * cellH * 0.5f
                        )
                        drawLine(TrackWhite, center, outEdge, strokeWidth = trackW, cap = StrokeCap.Butt)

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
            val exitCenter = Offset((level.exit.x + 0.5f) * cellW, (level.exit.y + 0.5f) * cellH)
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

/**
 * Reusable flat-geometric miniature node icon matching the exact board visuals
 * (used in the bottom tool selector tray just like the reference screenshot!).
 */
@Composable
fun GeometricTilePreview(
    type: TileType,
    mirrored: Boolean = false,
    rotationDegrees: Float = 0f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val u = min(size.width, size.height)
        val w = u * 0.14f

        when (type) {
            TileType.BELT -> {
                val left = Offset(c.x - u * 0.42f, c.y)
                val right = Offset(c.x + u * 0.42f, c.y)
                drawLine(TrackWhite, left, right, strokeWidth = w, cap = StrokeCap.Round)
                drawCircle(TrackDotDark, u * 0.045f, Offset(c.x - u * 0.18f, c.y))
                drawCircle(TrackDotDark, u * 0.045f, c)
                drawCircle(TrackDotDark, u * 0.045f, Offset(c.x + u * 0.18f, c.y))
            }
            TileType.BRANCH_CA, TileType.BRANCH_GT -> {
                val c1 = if (type == TileType.BRANCH_CA) BioCyan else BioEmerald
                val c2 = if (type == TileType.BRANCH_CA) BioCoral else BioAmber
                // Facing SOUTH (down): turnLeft (C/G) is screen right (+X), turnRight (A/T) is screen left (-X)
                val leftColor = if (mirrored) c1 else c2
                val rightColor = if (mirrored) c2 else c1
                drawLine(TrackWhite, c, Offset(c.x, c.y + u * 0.48f), strokeWidth = w, cap = StrokeCap.Butt)
                drawCircle(TrackWhite, u * 0.30f, c)
                drawLine(leftColor, c, Offset(c.x - u * 0.48f, c.y), strokeWidth = w, cap = StrokeCap.Butt)
                drawLine(rightColor, c, Offset(c.x + u * 0.48f, c.y), strokeWidth = w, cap = StrokeCap.Butt)
                drawDirectionChevron(c, Direction.SOUTH, u * 0.30f, TrackDotDark)
            }
            TileType.BRIDGE -> {
                drawLine(TrackWhite, Offset(c.x - u * 0.42f, c.y), Offset(c.x + u * 0.42f, c.y), strokeWidth = w)
                drawLine(BoardSubstrate, Offset(c.x, c.y - w * 1.1f), Offset(c.x, c.y + w * 1.1f), strokeWidth = w * 1.8f)
                drawLine(TrackWhite, Offset(c.x, c.y - u * 0.42f), Offset(c.x, c.y + u * 0.42f), strokeWidth = w)
            }
            TileType.WRITER_C, TileType.WRITER_A, TileType.WRITER_G, TileType.WRITER_T -> {
                val accent = when (type) {
                    TileType.WRITER_C -> BioCyan
                    TileType.WRITER_A -> BioCoral
                    TileType.WRITER_G -> BioEmerald
                    else -> BioAmber
                }
                drawCircle(BoardSubstrate, u * 0.28f, c)
                drawCircle(accent, u * 0.28f, c, style = Stroke(width = u * 0.08f))
                drawCircle(accent, u * 0.09f, c)
            }
            TileType.EMPTY -> {
                val s = u * 0.22f
                drawLine(StatusRejected, Offset(c.x - s, c.y - s), Offset(c.x + s, c.y + s), strokeWidth = u * 0.09f, cap = StrokeCap.Round)
                drawLine(StatusRejected, Offset(c.x + s, c.y - s), Offset(c.x - s, c.y + s), strokeWidth = u * 0.09f, cap = StrokeCap.Round)
            }
        }
    }
}

private fun DrawScope.drawDottedPipe(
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

private fun DrawScope.drawCurvedDottedPipe(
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

    // Animated tiny dark dots traveling smoothly along quadratic curve
    val dotR = (unit * 0.03f).coerceIn(1.8f, 3.6f)
    val count = 4
    for (i in 0 until count) {
        val t = ((phase + i.toFloat() / count) % 1f)
        val inv = 1f - t
        val x = inv * inv * start.x + 2f * inv * t * control.x + t * t * end.x
        val y = inv * inv * start.y + 2f * inv * t * control.y + t * t * end.y
        drawCircle(color = TrackDotDark.copy(alpha = 0.72f), radius = dotR, center = Offset(x, y))
    }
}

private fun DrawScope.drawDotStream(
    start: Offset,
    end: Offset,
    unit: Float,
    phase: Float
) {
    val dotR = (unit * 0.03f).coerceIn(1.8f, 3.6f)
    val count = 3
    for (i in 0 until count) {
        val t = (phase + i.toFloat() / count) % 1f
        val x = start.x + (end.x - start.x) * t
        val y = start.y + (end.y - start.y) * t
        drawCircle(color = TrackDotDark.copy(alpha = 0.72f), radius = dotR, center = Offset(x, y))
    }
}

private fun DrawScope.drawDirectionChevron(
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

private fun createHexagonPath(center: Offset, radius: Float): Path {
    val path = Path()
    for (i in 0 until 6) {
        val angle = (PI / 3.0 * i - PI / 2.0) // pointy-top hexagon matching screenshot
        val x = center.x + radius * cos(angle).toFloat()
        val y = center.y + radius * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun findIncomingDirectionsFlat(
    pt: GridPoint,
    level: LevelDefinition,
    board: Map<GridPoint, GridCell>
): List<Direction> {
    val result = mutableListOf<Direction>()
    for (dir in Direction.entries) {
        val neighbor = GridPoint(pt.x + dir.dx, pt.y + dir.dy)
        val towardCenter = dir.opposite()
        if (neighbor == level.entry &&
            DnaSimulator.entryDirectionFor(level.entry, level.width, level.height) == towardCenter
        ) {
            result.add(dir)
            continue
        }
        val nc = board[neighbor] ?: continue
        when (nc.type) {
            TileType.BELT, TileType.WRITER_C, TileType.WRITER_A, TileType.WRITER_G, TileType.WRITER_T -> {
                if (nc.direction == towardCenter) result.add(dir)
            }
            TileType.BRIDGE -> result.add(dir)
            TileType.BRANCH_CA, TileType.BRANCH_GT -> {
                if (nc.direction == towardCenter ||
                    DnaSimulator.branchFirstDirection(nc) == towardCenter ||
                    DnaSimulator.branchSecondDirection(nc) == towardCenter
                ) {
                    result.add(dir)
                }
            }
            TileType.EMPTY -> Unit
        }
    }
    return result
}

/**
 * Propagates nucleotide stream colors from Branch sensor outputs along connected Belt chains
 * so side branches visibly turn cyan/coral-orange/mint/amber just like the reference screenshot!
 */
private fun computeTrackColors(
    level: LevelDefinition,
    board: Map<GridPoint, GridCell>
): Map<GridPoint, Color> {
    val colors = mutableMapOf<GridPoint, Color>()
    val queue = ArrayDeque<Pair<GridPoint, Color>>()

    board.forEach { (pt, cell) ->
        if (cell.type == TileType.BRANCH_CA || cell.type == TileType.BRANCH_GT) {
            val c1 = if (cell.type == TileType.BRANCH_CA) BioCyan else BioEmerald
            val c2 = if (cell.type == TileType.BRANCH_CA) BioCoral else BioAmber
            val d1 = DnaSimulator.branchFirstDirection(cell)
            val d2 = DnaSimulator.branchSecondDirection(cell)
            queue.addLast(GridPoint(pt.x + d1.dx, pt.y + d1.dy) to c1)
            queue.addLast(GridPoint(pt.x + d2.dx, pt.y + d2.dy) to c2)
        }
    }

    val seen = HashSet<GridPoint>()
    while (queue.isNotEmpty()) {
        val (pt, col) = queue.removeFirst()
        if (!seen.add(pt)) continue
        if (pt == level.entry || pt == level.exit) continue
        val cell = board[pt] ?: continue
        if (cell.type == TileType.BELT) {
            colors[pt] = col
            val next = GridPoint(pt.x + cell.direction.dx, pt.y + cell.direction.dy)
            if (next !in seen) queue.addLast(next to col)
        }
    }
    return colors
}

private fun DrawScope.drawActiveAnimatedTrail(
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

    // Soft outer glowing ribbon
    drawPath(
        path = path,
        color = trailColor.copy(alpha = 0.26f),
        style = Stroke(width = unit * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Sharp inner energy path
    drawPath(
        path = path,
        color = trailColor.copy(alpha = 0.94f),
        style = Stroke(width = unit * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * Draws clean, offset translucent trajectory lines showing the exact route taken
 * by the first example sequences, plus numbered endpoint markers (1, 2, 3, 4).
 */
private fun DrawScope.drawPreviewPathsOverlay(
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
        // Subtle lateral offset so parallel paths remain clearly distinguishable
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

        // Numbered badge at the final position reached by this sequence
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

private fun DrawScope.drawDropPreviewCell(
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
            val start = Offset(center.x - cell.direction.dx * cellW * 0.42f, center.y - cell.direction.dy * cellH * 0.42f)
            val end = Offset(center.x + cell.direction.dx * cellW * 0.42f, center.y + cell.direction.dy * cellH * 0.42f)
            drawLine(TrackWhite.copy(alpha = alpha), start, end, strokeWidth = trackW, cap = StrokeCap.Round)
            drawDirectionChevron(center, cell.direction, unit * 0.28f, TrackDotDark.copy(alpha = alpha))
        }
        TileType.BRIDGE -> {
            drawLine(TrackWhite.copy(alpha = alpha), Offset(center.x - cellW * 0.42f, center.y), Offset(center.x + cellW * 0.42f, center.y), strokeWidth = trackW, cap = StrokeCap.Round)
            drawLine(BoardSubstrate.copy(alpha = alpha), Offset(center.x, center.y - trackW * 1.1f), Offset(center.x, center.y + trackW * 1.1f), strokeWidth = trackW * 1.85f)
            drawLine(TrackWhite.copy(alpha = alpha), Offset(center.x, center.y - cellH * 0.42f), Offset(center.x, center.y + cellH * 0.42f), strokeWidth = trackW, cap = StrokeCap.Round)
        }
        TileType.BRANCH_CA, TileType.BRANCH_GT -> {
            val firstColor = if (cell.type == TileType.BRANCH_CA) BioCyan else BioEmerald
            val secondColor = if (cell.type == TileType.BRANCH_CA) BioCoral else BioAmber
            val firstDir = DnaSimulator.branchFirstDirection(cell)
            val secondDir = DnaSimulator.branchSecondDirection(cell)
            val defaultDir = cell.direction
            val discR = unit * 0.31f

            drawLine(
                color = TrackWhite.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + defaultDir.dx * cellW * 0.46f, center.y + defaultDir.dy * cellH * 0.46f),
                strokeWidth = trackW,
                cap = StrokeCap.Round
            )
            drawCircle(color = TrackWhite.copy(alpha = alpha), radius = discR, center = center)
            drawLine(
                color = firstColor.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + firstDir.dx * cellW * 0.46f, center.y + firstDir.dy * cellH * 0.46f),
                strokeWidth = trackW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = secondColor.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + secondDir.dx * cellW * 0.46f, center.y + secondDir.dy * cellH * 0.46f),
                strokeWidth = trackW,
                cap = StrokeCap.Round
            )
            drawDirectionChevron(center, defaultDir, discR, TrackDotDark.copy(alpha = alpha))
        }
        TileType.WRITER_C, TileType.WRITER_A, TileType.WRITER_G, TileType.WRITER_T -> {
            val (label, accent) = when (cell.type) {
                TileType.WRITER_C -> "+C" to BioCyan
                TileType.WRITER_A -> "+A" to BioCoral
                TileType.WRITER_G -> "+G" to BioEmerald
                else -> "+T" to BioAmber
            }
            val discR = unit * 0.31f
            drawLine(
                color = TrackWhite.copy(alpha = alpha),
                start = center,
                end = Offset(center.x + cell.direction.dx * cellW * 0.46f, center.y + cell.direction.dy * cellH * 0.46f),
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

