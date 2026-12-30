package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.DnaSimulator
import com.example.model.BatchRunResult
import com.example.model.Direction
import com.example.model.GridPoint
import com.example.model.PreviewPathTrace
import com.example.model.TestCaseResult
import com.example.model.TileType
import com.example.ui.SimulatorUiState
import com.example.ui.components.DnaBoardCanvas
import com.example.ui.components.DnaTapeRibbon
import com.example.ui.components.ExamplesBottomSheet
import com.example.ui.components.ExportCodeDialog
import com.example.ui.components.ImportCodeDialog
import com.example.ui.components.QuickToolsSheet
import com.example.ui.components.ToolPaletteBar
import com.example.ui.components.highlightBasesInText
import com.example.ui.theme.AbyssBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LabBorder
import com.example.ui.theme.LabBorderSoft
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.PrimaryPillText
import com.example.ui.theme.PrimaryPillWhite
import com.example.ui.theme.StatusAccepted
import com.example.ui.theme.StatusRejected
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
    onCellTap: (GridPoint) -> Unit,
    onBeltDrag: (GridPoint?, GridPoint, Direction) -> Unit,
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBackground)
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
                contentDescription = "Retour",
                onClick = onBack,
                modifier = Modifier.testTag("sim_back_button")
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.level.isSandbox) "Libre"
                    else if (state.level.isCustom) "Perso"
                    else "Niveau ${state.level.index}",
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
                contentDescription = "Indice et outils",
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
                    contentDescription = "Voir les exemples",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Generous Board Slab with glowing animated Run trail
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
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
                onCellTap = onCellTap,
                onBeltDrag = onBeltDrag,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Bottom Controls: smoothly swaps to the sleek RunningAssayPanel while animating OR inspecting first failure!
        val showAssayCard = state.isPlaying || state.failedCaseResult != null
        AnimatedContent(
            targetState = showAssayCard,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "bottomControlsSwap"
        ) { showingAssay ->
            if (showingAssay) {
                val failed = state.failedCaseResult
                val failBadge = if (failed != null) {
                    when {
                        failed.simulation.outcome == com.example.model.SimulationOutcome.INFINITE_LOOP -> "∞"
                        failed.simulation.outcome == com.example.model.SimulationOutcome.MAX_STEPS -> "⏱"
                        failed.testCase.expectAccept && failed.simulation.outcome != com.example.model.SimulationOutcome.ACCEPTED -> "Rejet ≠ Sortie"
                        !failed.testCase.expectAccept && failed.simulation.outcome == com.example.model.SimulationOutcome.ACCEPTED -> "Sortie ≠ Rejet"
                        else -> "≠ Sortie"
                    }
                } else null

                RunningAssayPanel(
                    phaseLabel = if (state.runTotalCount > 0) "${state.runCurrentIndex}/${state.runTotalCount}" else "",
                    subtitle = when {
                        failed != null && !state.isPlaying -> "✗ ${failBadge ?: "Échec"}"
                        state.isBatchAnimating -> "Run"
                        else -> "Test"
                    },
                    isFailureHeld = failed != null && !state.isPlaying,
                    tapeMasked = state.isRunTapeMasked || (failed?.testCase?.isHidden == true),
                    currentTape = if (failed != null && !state.isPlaying) failed.testCase.input else (state.activeStep?.tape ?: state.customTestInput),
                    speedLabel = state.speed.label,
                    dots = state.runDots,
                    showSkip = state.isBatchAnimating,
                    onCycleSpeed = onCycleSpeed,
                    onSkip = onSkipToResults,
                    onStop = onStop,
                    onReplay = onReplayFailure,
                    onDismissFail = onDismissFailure,
                    modifier = Modifier
                        .fillMaxWidth()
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
                        onSelectTool = onSelectTool,
                        onRotate = onRotate,
                        onToggleMirror = onToggleMirror
                    )

                    Spacer(Modifier.height(10.dp))

                    val isEraserActive = state.selectedTool == TileType.EMPTY
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DarkPillButton(
                            label = "Annuler",
                            icon = Icons.AutoMirrored.Filled.Undo,
                            enabled = state.canUndo,
                            onClick = onUndo,
                            modifier = Modifier.weight(1f)
                        )
                        DarkPillButton(
                            label = "Rétablir",
                            icon = Icons.AutoMirrored.Filled.Redo,
                            enabled = state.canRedo,
                            onClick = onRedo,
                            modifier = Modifier.weight(1f)
                        )
                        DarkPillButton(
                            label = "Effacer",
                            icon = Icons.Outlined.Backspace,
                            active = isEraserActive,
                            activeAccent = StatusRejected,
                            onClick = {
                                if (isEraserActive) onSelectTool(TileType.BELT) else onSelectTool(TileType.EMPTY)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tool_empty")
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DarkPillButton(
                            label = "Test",
                            icon = Icons.Outlined.Science,
                            height = 52.dp,
                            onClick = { onPlaySingle(null) },
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("play_single_button")
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1.45f)
                                .height(52.dp)
                                .clip(CircleShape)
                                .background(PrimaryPillWhite)
                                .clickable {
                                    if (state.level.isSandbox) onPlaySingle(null) else onRunAllTests()
                                }
                                .testTag("verify_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = PrimaryPillText,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Exécuter",
                                color = PrimaryPillText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExamplesSheet) {
        ExamplesBottomSheet(
            level = state.level,
            onTraceSequence = { tc -> onPlaySingle(tc.input) },
            onDismiss = { showExamplesSheet = false }
        )
    }

    if (showToolsSheet) {
        QuickToolsSheet(
            level = state.level,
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
            title = "Importer",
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
                levelLabel = if (state.level.isCustom) "Niveau perso" else "Niveau ${state.level.index}",
                levelTitle = state.level.title,
                batch = state.batchResult,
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

/**
 * Sleek Running Assay card directly inspired by the user's reference video (00:00–00:02):
 * Live strand label, speed/skip/stop circular controls, 5' -> vivid solid beads -> 3',
 * and a crisp dot progress bar filling mint/rose as tests pass.
 */
@Composable
private fun RunningAssayPanel(
    phaseLabel: String,
    subtitle: String,
    isFailureHeld: Boolean = false,
    tapeMasked: Boolean = false,
    currentTape: String,
    speedLabel: String,
    dots: List<Boolean?>,
    showSkip: Boolean,
    onCycleSpeed: () -> Unit,
    onSkip: () -> Unit,
    onStop: () -> Unit,
    onReplay: () -> Unit = {},
    onDismissFail: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(LabSurface)
            .border(1.dp, if (isFailureHeld) StatusRejected.copy(alpha = 0.55f) else LabBorder, RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top row: status + controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isFailureHeld) StatusRejected else TextSecondary,
                    fontWeight = if (isFailureHeld) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 11.sp
                )
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isFailureHeld) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LabSurfaceElevated)
                            .border(1.dp, LabBorder, CircleShape)
                            .clickable { onReplay() }
                            .testTag("replay_failure_button")
                    ) {
                        Icon(
                            Icons.Outlined.Replay,
                            contentDescription = "Rejouer",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(PrimaryPillWhite)
                            .clickable { onDismissFail() }
                            .padding(horizontal = 18.dp)
                            .testTag("dismiss_failure_button")
                    ) {
                        Text(
                            text = "OK",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = PrimaryPillText
                        )
                    }
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LabSurfaceElevated)
                            .border(1.dp, LabBorder, CircleShape)
                            .clickable { onCycleSpeed() }
                            .testTag("speed_toggle_button")
                    ) {
                        Text(
                            text = speedLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = TextPrimary
                        )
                    }
                    if (showSkip) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(LabSurfaceElevated)
                                .border(1.dp, LabBorder, CircleShape)
                                .clickable { onSkip() }
                                .testTag("skip_run_button")
                        ) {
                            Icon(
                                Icons.Outlined.SkipNext,
                                contentDescription = "Voir les résultats",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF38222B))
                            .border(1.dp, StatusRejected.copy(alpha = 0.4f), CircleShape)
                            .clickable { onStop() }
                            .testTag("stop_run_button")
                    ) {
                        Icon(
                            Icons.Outlined.Stop,
                            contentDescription = "Arrêter",
                            tint = StatusRejected,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Live 5' -> solid DNA beads (or lock badge if hidden anti-cheat test!) -> 3'
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "5'",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = TextMuted
            )
            if (tapeMasked) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = "Caché",
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "••••",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
            } else {
                DnaTapeRibbon(
                    tape = currentTape,
                    beadSize = 24.dp,
                    solid = true,
                    dashedEmpty = true,
                    emptyLabel = "vide",
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "3'",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = TextMuted
            )
        }

        // Dot progress bar matching reference video (adapts spacing cleanly for 25–35+ tests)
        if (dots.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (dots.size > 20) 2.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                dots.forEach { res ->
                    val dotColor = when (res) {
                        true -> StatusAccepted
                        false -> StatusRejected
                        null -> Color(0xFF38404C)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }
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

@Composable
private fun DarkPillButton(
    label: String,
    icon: ImageVector,
    enabled: Boolean = true,
    active: Boolean = false,
    activeAccent: Color = PrimaryPillWhite,
    height: androidx.compose.ui.unit.Dp = 46.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = when {
        !enabled -> TextMuted
        active -> activeAccent
        else -> TextPrimary
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(height)
            .clip(CircleShape)
            .background(if (active) activeAccent.copy(alpha = 0.16f) else LabSurface)
            .border(1.dp, if (active) activeAccent else LabBorder, CircleShape)
            .clickable(enabled = enabled) { onClick() }
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

/**
 * Video-matching Result Modal Bottom Sheet with tilted stamp badge (VALIDÉ / ÉCHEC),
 * crisp stats rows, optional strand breakdown, and off-white primary pill CTA.
 */
@Composable
private fun BatchResultsContent(
    levelLabel: String,
    levelTitle: String,
    batch: BatchRunResult,
    hasNextLevel: Boolean,
    onTraceCase: (TestCaseResult) -> Unit,
    onNextLevel: () -> Unit,
    onClose: () -> Unit
) {
    var showDetails by remember { mutableStateOf(!batch.allPassed) }
    val stampColor = if (batch.allPassed) StatusAccepted else StatusRejected
    val stampBg = if (batch.allPassed) Color(0xFF1A362C) else Color(0xFF38222B)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 22.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with tilted stamp badge (like 00:04 of the video!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(levelLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary, fontSize = 12.sp)
                Text(
                    levelTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .rotate(-8f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(stampBg)
                    .border(2.dp, stampColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (batch.allPassed) "VALIDÉ" else "ÉCHEC",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = stampColor,
                    letterSpacing = 1.sp
                )
            }
        }

        // Clean hairline stats rows
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = LabBorderSoft)
            ResultStatRow("Tests", "${batch.passedCount}/${batch.totalCount}", if (batch.allPassed) StatusAccepted else TextPrimary)
            HorizontalDivider(color = LabBorderSoft)
            ResultStatRow("Pièces", batch.partCount.toString(), TextPrimary)
            HorizontalDivider(color = LabBorderSoft)
            ResultStatRow("Cycles", batch.averageSteps.toString(), TextPrimary)
            HorizontalDivider(color = LabBorderSoft)
        }

        if (showDetails) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(batch.results, key = { it.testCase.id }) { item ->
                    val accent = if (item.passed) StatusAccepted else StatusRejected
                    val hidden = item.testCase.isHidden
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LabSurfaceElevated)
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable(enabled = !hidden) { onTraceCase(item) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (item.passed) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        if (hidden) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Caché",
                                    tint = TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "••••",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }
                        } else {
                            DnaTapeRibbon(
                                tape = item.testCase.input,
                                beadSize = 18.dp,
                                solid = true,
                                dashedEmpty = true,
                                emptyLabel = "vide",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        val rightLabel = when {
                            hidden -> if (item.passed) "✓" else "✗"
                            item.failureReasonFr != null -> "✗"
                            item.testCase.expectedOutput != null -> "→ ${DnaSimulator.formatTape(item.simulation.finalTape)}"
                            else -> "✓"
                        }
                        Text(
                            rightLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                }
            }
        }

        // Primary off-white pill button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(CircleShape)
                .background(PrimaryPillWhite)
                .clickable {
                    if (batch.allPassed && hasNextLevel) onNextLevel()
                    else onClose()
                }
        ) {
            Text(
                text = if (batch.allPassed && hasNextLevel) "Suivant"
                else if (batch.allPassed) "OK"
                else "Corriger",
                color = PrimaryPillText,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(onClick = { showDetails = !showDetails }) {
                Text(
                    text = if (showDetails) "Masquer" else "Détail",
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
            TextButton(onClick = onClose) {
                Text("Fermer", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ResultStatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = valueColor
        )
    }
}
