package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Direction
import com.example.model.GridPoint
import com.example.model.PreviewPathTrace
import com.example.model.TileType
import com.example.ui.SimulatorUiState
import com.example.ui.components.BatchResultsContent
import com.example.ui.components.BoardDragController
import com.example.ui.components.ControlDock
import com.example.ui.components.DnaBoardCanvas
import com.example.ui.components.DnaTapeRibbon
import com.example.ui.components.DragOrigin
import com.example.ui.components.DragOverlayGhost
import com.example.ui.components.ExamplesBottomSheet
import com.example.ui.components.ExportCodeDialog
import com.example.ui.components.ImportCodeDialog
import com.example.ui.components.MaskedTape
import com.example.ui.components.QuickToolsSheet
import com.example.ui.components.RunHud
import com.example.ui.components.ToolPaletteBar
import com.example.ui.components.highlightBasesInText
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabBorderSoft
import com.example.ui.theme.LabSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Clean CodonCraft-inspired SimulatorScreen featuring:
 * - Tappable outlined rule card opening the clean ExamplesBottomSheet
 * - Compact numbered sequence strip for instant animated path previews
 * - Sleek bottom RunningAssayPanel (matching reference video) during live animated Run
 * - Stamped VALIDÉ / ÉCHEC result bottom sheet with stats and instant replay of failed strands
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulatorScreen(
    state: SimulatorUiState,
    hasNextLevel: Boolean,
    onBack: () -> Unit,
    onNextLevel: () -> Unit,
    onSelectTool: (TileType) -> Unit,
    onRotate: () -> Unit,
    onToggleMirror: () -> Unit,
    onToggleMirrorMode: () -> Unit = {},
    onMirrorCell: (GridPoint) -> Unit = {},
    onRotateCell: (GridPoint) -> Unit = {},
    onClearSelectedCell: () -> Unit = {},
    onCellTap: (GridPoint) -> Unit,
    onBeltDrag: (GridPoint?, GridPoint, Direction) -> Unit,
    onDropToolAt: (TileType, GridPoint) -> Unit = { _, _ -> },
    onMoveCell: (GridPoint, GridPoint?) -> Unit = { _, _ -> },
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClear: () -> Unit,
    onPlaySingle: (String?) -> Unit,
    onStepOnce: () -> Unit,
    onStop: () -> Unit,
    onSkipToResults: () -> Unit = {},
    onReplayFailure: () -> Unit = {},
    onDismissFailure: () -> Unit = {},
    onCycleSpeed: () -> Unit,
    onRunAllTests: () -> Unit,
    onUpdateCustomInput: (String) -> Unit,
    onTogglePaths: () -> Unit,
    onSelectPreview: (PreviewPathTrace) -> Unit,
    onDismissResults: () -> Unit,
    onImportCircuit: (String) -> Result<String>
) {
    var showExamplesSheet by remember { mutableStateOf(false) }
    var showToolsSheet by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var panModeActive by remember(state.level.id) { mutableStateOf(false) }
    val revealedHintsByLevel = remember { androidx.compose.runtime.mutableStateMapOf<String, Int>() }

    val density = androidx.compose.ui.platform.LocalDensity.current
    val dragController = remember { BoardDragController() }
    dragController.liftOffsetPx = with(density) { 28.dp.toPx() }
    var rootTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    val activeDrag = dragController.active
    val dragPreviewCell = dragController.previewCellFor(state.level, state.board)
    androidx.compose.runtime.LaunchedEffect(state.isPlaying) {
        if (state.isPlaying) {
            dragController.cancel()
            panModeActive = false
        }
    }

    fun finishDrag() {
        val finished = dragController.finish() ?: return
        when (val origin = finished.origin) {
            is DragOrigin.Palette -> {
                val target = finished.hoveredCell
                if (target != null && !finished.isLockedTarget) {
                    onDropToolAt(origin.tool, target)
                }
            }
            is DragOrigin.Board -> {
                val target = finished.hoveredCell
                if (target == null) {
                    onMoveCell(origin.from, null)
                } else if (!finished.isLockedTarget && target != origin.from) {
                    onMoveCell(origin.from, target)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBackground)
            .onGloballyPositioned { coords ->
                rootTopLeftInRoot = coords.positionInRoot()
            }
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularHeaderButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.sim_back_desc),
                onClick = onBack,
                modifier = Modifier.testTag("sim_back_button")
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.level.isSandbox) stringResource(R.string.sim_level_sandbox)
                    else if (state.level.isCustom) stringResource(R.string.sim_level_custom)
                    else stringResource(R.string.sim_level_number_format, state.level.index),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = state.level.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CircularHeaderButton(
                icon = Icons.Outlined.Lightbulb,
                contentDescription = stringResource(R.string.sim_hint_tools_desc),
                onClick = { showToolsSheet = true },
                modifier = Modifier.testTag("sim_hint_button")
            )
        }

        // Tappable rule bar opening the CodonCraft Examples bottom sheet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(LabSurface)
                .border(1.dp, LabBorder, RoundedCornerShape(14.dp))
                .clickable { showExamplesSheet = true }
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
                .testTag("rule_examples_trigger"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = remember(state.level.description) { highlightBasesInText(state.level.description) },
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            ) {
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.sim_examples_desc),
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Generous Board Slab with glowing animated Run trail + Zoom/Pan + Selected Branch Pill
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val activeSelectedPoint = if (!state.isPlaying) state.selectedCell else null
            DnaBoardCanvas(
                level = state.level,
                board = state.board,
                selectedTool = state.selectedTool,
                activeStep = state.activeStep,
                prevStep = state.prevStep,
                stepProgress = state.stepProgress,
                activeTrace = state.activeTrace,
                activeStepIndex = state.activeStepIndex,
                isPlaying = state.isPlaying,
                highlightFailure = state.failedCaseResult != null || (state.isPlaying && state.runDots.any { it == false }),
                previewPaths = state.previewPaths,
                showPreviewPaths = state.showPreviewPaths,
                focusedPreviewIndex = state.focusedPreviewIndex,
                selectedCell = activeSelectedPoint,
                zoomEnabled = true,
                panModeActive = panModeActive,
                onTogglePanMode = { panModeActive = !panModeActive },
                dragHoverCell = activeDrag?.hoveredCell,
                dragPreviewCell = dragPreviewCell,
                dragSourceCell = (activeDrag?.origin as? DragOrigin.Board)?.from,
                dragLockedTarget = activeDrag?.isLockedTarget == true,
                onBoardBoundsChanged = { rect -> dragController.boardBoundsInRoot = rect },
                onBoardLayoutBoundsChanged = { fullRect, viewportRect ->
                    dragController.boardBoundsInRoot = fullRect
                    dragController.visibleViewportBoundsInRoot = viewportRect
                },
                onBoardCellDragStart = { from, cell, rootPos ->
                    dragController.startFromBoard(from, cell, rootPos, state.level)
                },
                onBoardToolDragStart = { tool, rootPos ->
                    dragController.startFromPalette(
                        tool = tool,
                        direction = state.currentDirection,
                        mirrored = state.currentMirrored,
                        pointerInRoot = rootPos,
                        level = state.level
                    )
                },
                onBoardDragMove = { rootPos ->
                    dragController.updatePointer(rootPos, state.level)
                },
                onBoardDragEnd = ::finishDrag,
                onBoardDragCancel = { dragController.cancel() },
                onCellTap = onCellTap,
                onBeltDrag = onBeltDrag,
                modifier = Modifier.fillMaxSize()
            )

            val selectedBranch = activeSelectedPoint?.let { pt ->
                state.board[pt]?.takeIf { it.type.supportsMirror }?.let { pt to it }
            }
            if (selectedBranch != null) {
                val (pt, cell) = selectedBranch
                val pairLabel = when (cell.type) {
                    TileType.BRANCH_CA -> "C/A"
                    TileType.BRANCH_GT -> "G/T"
                    else -> "X/U"
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(LabSurface.copy(alpha = 0.92f))
                        .border(1.dp, LabBorderSoft, CircleShape)
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = pairLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = BioCyan
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { onRotateCell(pt) }
                            .padding(8.dp)
                            .testTag("selected_cell_rotate_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.RotateRight,
                            contentDescription = stringResource(R.string.control_rotate),
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(if (cell.mirrored) BioCoral.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { onMirrorCell(pt) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("selected_cell_mirror_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flip,
                            contentDescription = stringResource(R.string.control_mirror),
                            tint = if (cell.mirrored) BioCoral else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.control_mirror_selected),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (cell.mirrored) BioCoral else TextPrimary
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { onClearSelectedCell() }
                            .padding(8.dp)
                            .testTag("selected_cell_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.control_deselect),
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Bottom Controls: smoothly swaps to the sleek RunningAssayPanel while animating OR inspecting first failure!
        val showAssayCard = state.isPlaying || state.failedCaseResult != null
        AnimatedContent(
            targetState = showAssayCard,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 6 }) togetherWith
                    (fadeOut(tween(140)) + slideOutVertically(tween(200)) { it / 6 })
            },
            label = "bottomControlsSwap"
        ) { showingAssay ->
            if (showingAssay) {
                val failed = state.failedCaseResult
                val failBadge = if (failed != null) {
                    when {
                        failed.simulation.outcome == com.example.model.SimulationOutcome.INFINITE_LOOP -> "∞"
                        failed.simulation.outcome == com.example.model.SimulationOutcome.MAX_STEPS -> "⏱"
                        failed.testCase.expectAccept && failed.simulation.outcome != com.example.model.SimulationOutcome.ACCEPTED ->
                            stringResource(R.string.sim_fail_reject_expected_exit)
                        !failed.testCase.expectAccept && failed.simulation.outcome == com.example.model.SimulationOutcome.ACCEPTED ->
                            stringResource(R.string.sim_fail_exit_expected_reject)
                        else -> stringResource(R.string.sim_fail_mismatch_output)
                    }
                } else null

                RunHud(
                    title = if (state.runTotalCount > 0) "${state.runCurrentIndex}/${state.runTotalCount}" else "—",
                    status = when {
                        failed != null && !state.isPlaying ->
                            stringResource(R.string.sim_status_failed_prefix, failBadge ?: stringResource(R.string.sim_status_failed))
                        state.isBatchAnimating -> stringResource(R.string.sim_status_running)
                        else -> stringResource(R.string.sim_status_test)
                    },
                    failed = failed != null && !state.isPlaying,
                    speedLabel = state.speed.label,
                    dots = state.runDots,
                    showSkip = state.isBatchAnimating,
                    tape = { mod ->
                        val hidden = state.isRunTapeMasked || (failed?.testCase?.isHidden == true)
                        if (hidden) {
                            MaskedTape(mod)
                        } else if (state.level.mode == com.example.model.LevelMode.PROTEIN) {
                            Column(
                                modifier = mod,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                DnaTapeRibbon(
                                    tape = if (failed != null && !state.isPlaying) failed.testCase.input
                                    else (state.activeStep?.tape ?: state.customTestInput),
                                    beadSize = 22.dp,
                                    solid = true,
                                    dashedEmpty = true,
                                    emptyLabel = stringResource(R.string.sim_tape_empty)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.sim_protein_n)}→${stringResource(R.string.sim_protein_c)}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = TextMuted
                                    )
                                    com.example.ui.components.ProteinChainRibbon(
                                        chain = if (failed != null && !state.isPlaying) {
                                            failed.simulation.finalProtein
                                        } else {
                                            state.activeStep?.proteinTape.orEmpty()
                                        },
                                        beadSize = 20.dp,
                                        solid = true,
                                        dashedEmpty = true,
                                        emptyLabel = stringResource(R.string.sim_tape_empty)
                                    )
                                }
                            }
                        } else {
                            DnaTapeRibbon(
                                tape = if (failed != null && !state.isPlaying) failed.testCase.input
                                else (state.activeStep?.tape ?: state.customTestInput),
                                beadSize = 24.dp,
                                solid = true,
                                dashedEmpty = true,
                                emptyLabel = stringResource(R.string.sim_tape_empty),
                                modifier = mod
                            )
                        }
                    },
                    onCycleSpeed = onCycleSpeed,
                    onSkip = onSkipToResults,
                    onStop = onStop,
                    onReplay = onReplayFailure,
                    onDismiss = onDismissFailure,
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 12.dp)
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ToolPaletteBar(
                        allowedTools = state.level.allowedTools,
                        selectedTool = state.selectedTool,
                        currentDirection = state.currentDirection,
                        currentMirrored = state.currentMirrored,
                        draggingTool = (activeDrag?.origin as? DragOrigin.Palette)?.tool,
                        onSelectTool = { tool ->
                            panModeActive = false
                            onSelectTool(tool)
                        },
                        onRotate = onRotate,
                        onToggleMirror = onToggleMirror,
                        onToolDragStart = { tool, rootPos ->
                            panModeActive = false
                            dragController.startFromPalette(
                                tool = tool,
                                direction = state.currentDirection,
                                mirrored = state.currentMirrored,
                                pointerInRoot = rootPos,
                                level = state.level
                            )
                        },
                        onToolDrag = { rootPos ->
                            dragController.updatePointer(rootPos, state.level)
                        },
                        onToolDragEnd = ::finishDrag,
                        onToolDragCancel = { dragController.cancel() }
                    )

                    Spacer(Modifier.height(10.dp))

                    ControlDock(
                        canUndo = state.canUndo,
                        canRedo = state.canRedo,
                        eraserActive = state.selectedTool == TileType.EMPTY,
                        showMirrorMode = state.level.allowedTools.any { it.supportsMirror },
                        mirrorModeActive = state.isMirrorMode,
                        onToggleMirrorMode = {
                            panModeActive = false
                            onToggleMirrorMode()
                        },
                        onUndo = onUndo,
                        onRedo = onRedo,
                        onToggleEraser = {
                            panModeActive = false
                            if (state.selectedTool == TileType.EMPTY) onSelectTool(TileType.BELT)
                            else onSelectTool(TileType.EMPTY)
                        },
                        onTest = { onPlaySingle(null) },
                        onExecute = {
                            if (state.level.isSandbox) onPlaySingle(null) else onRunAllTests()
                        },
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .padding(bottom = 10.dp)
                    )
                }
            }
        }
    }

    DragOverlayGhost(
        drag = activeDrag,
        rootTopLeftInRoot = rootTopLeftInRoot
    )
    }

    if (showExamplesSheet) {
        ExamplesBottomSheet(
            level = state.level,
            onTraceSequence = { tc -> onPlaySingle(tc.input) },
            onDismiss = { showExamplesSheet = false }
        )
    }

    if (showToolsSheet) {
        val currentRevealed = revealedHintsByLevel[state.level.id] ?: 0
        val maxHints = state.level.resolvedHints.size +
            (if (com.example.data.LevelSolutions.hasSolution(state.level.id)) 1 else 0)
        QuickToolsSheet(
            level = state.level,
            revealedHintsCount = currentRevealed,
            onRevealNextHint = {
                revealedHintsByLevel[state.level.id] = (currentRevealed + 1).coerceAtMost(maxHints)
            },
            speedLabel = state.speed.label,
            onCycleSpeed = onCycleSpeed,
            onOpenImport = { showToolsSheet = false; showImportDialog = true },
            onOpenExport = { showToolsSheet = false; showExportDialog = true },
            onOpenExamples = { showExamplesSheet = true },
            onResetBoard = onClear,
            onDismiss = { showToolsSheet = false }
        )
    }

    if (showExportDialog) {
        ExportCodeDialog(
            level = state.level,
            board = state.board,
            onDismiss = { showExportDialog = false }
        )
    }

    if (showImportDialog) {
        ImportCodeDialog(
            title = stringResource(R.string.dialog_import_title),
            helperText = "",
            onDismiss = { showImportDialog = false },
            onImport = onImportCircuit
        )
    }

    if (state.showResultsSheet && state.batchResult != null) {
        ModalBottomSheet(
            onDismissRequest = onDismissResults,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1F242C),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4A5362))
                )
            }
        ) {
            BatchResultsContent(
                levelLabel = if (state.level.isCustom) stringResource(R.string.sim_level_custom_full)
                else stringResource(R.string.sim_level_number_format, state.level.index),
                levelTitle = state.level.title,
                batch = state.batchResult,
                isProteinMode = state.level.mode == com.example.model.LevelMode.PROTEIN,
                hasNextLevel = hasNextLevel,
                onTraceCase = { tc ->
                    onDismissResults()
                    onPlaySingle(tc.testCase.input)
                },
                onNextLevel = {
                    onDismissResults()
                    onNextLevel()
                },
                onClose = onDismissResults
            )
        }
    }
}

@Composable
private fun CircularHeaderButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(LabSurface)
            .border(1.dp, LabBorder, CircleShape)
            .clickable { onClick() }
    ) {
        Icon(icon, contentDescription = contentDescription, tint = TextPrimary, modifier = Modifier.size(22.dp))
    }
}

