package com.example.ui

import com.example.data.CampaignLevels
import com.example.engine.DnaSimulator
import com.example.model.BatchRunResult
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.PreviewPathTrace
import com.example.model.SimulationResult
import com.example.model.SimulationStep
import com.example.model.TestCase
import com.example.model.TestCaseResult
import com.example.model.TileType
import java.util.UUID

enum class PlaybackSpeed(val label: String, val stepDelayMs: Long) {
    SLOW("1×", 360L),
    NORMAL("3×", 130L),
    FAST("8×", 45L)
}

data class SimulatorUiState(
    val level: LevelDefinition = CampaignLevels.all.first(),
    val board: Map<GridPoint, GridCell> = emptyMap(),
    val selectedTool: TileType = TileType.BELT,
    val currentDirection: Direction = Direction.SOUTH,
    val currentMirrored: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isPlaying: Boolean = false,
    val isBatchAnimating: Boolean = false,
    val speed: PlaybackSpeed = PlaybackSpeed.SLOW,
    val customTestInput: String = "",
    val activeTrace: SimulationResult? = null,
    val activeStepIndex: Int = -1,
    val stepProgress: Float = 1f,
    val batchResult: BatchRunResult? = null,
    val showResultsSheet: Boolean = false,
    val statusBanner: String? = null,
    val runBanner: String? = null,
    val runCurrentIndex: Int = 0,
    val runTotalCount: Int = 0,
    val runDots: List<Boolean?> = emptyList(),
    val isRunTapeMasked: Boolean = false,
    val failedCaseResult: TestCaseResult? = null,
    val isMirrorMode: Boolean = false,
    val selectedCell: GridPoint? = null,
    val showPreviewPaths: Boolean = false,
    val focusedPreviewIndex: Int? = null,
    val previewPaths: List<PreviewPathTrace> = emptyList()
) {
    val activeStep: SimulationStep?
        get() = activeTrace?.steps?.getOrNull(activeStepIndex)

    val prevStep: SimulationStep?
        get() = if (activeStepIndex > 0) activeTrace?.steps?.getOrNull(activeStepIndex - 1) else null

    val placedPartCount: Int
        get() = DnaSimulator.countPlacedParts(board, level.entry, level.exit)
}

data class EditorUiState(
    val id: String = "custom_${UUID.randomUUID().toString().take(8)}",
    val title: String = "",
    val description: String = "",
    val hint: String = "",
    val width: Int = 9,
    val height: Int = 9,
    val entry: GridPoint = GridPoint(4, 0),
    val exit: GridPoint = GridPoint(4, 8),
    val mode: LevelMode = LevelMode.FILTER,
    val allowedTools: Set<TileType> = TileType.dnaTools,
    val tests: List<TestCase> = listOf(
        TestCase("tc_init_1", "C", true),
        TestCase("tc_init_2", "CA", true),
        TestCase("tc_init_3", "AA", false)
    ),
    val movingPort: String = "IN", // "IN" or "OUT"
    val isExisting: Boolean = false,
    val feedbackMessage: String? = null
) {
    fun toLevelDefinition(): LevelDefinition = LevelDefinition(
        id = id,
        title = title.ifBlank { "Nouveau contrat ADN" },
        subtitle = when (mode) {
            LevelMode.FILTER -> "Personnalisé • Filtre"
            LevelMode.TRANSFORM -> "Personnalisé • Transform."
            LevelMode.PROTEIN -> "Personnalisé • Protéine"
        },
        description = description.ifBlank { "Validez chaque brin selon vos règles de séquençage." },
        hint = hint,
        width = width,
        height = height,
        entry = entry,
        exit = exit,
        mode = mode,
        allowedTools = allowedTools + TileType.EMPTY + TileType.BELT,
        tests = tests,
        isCustom = true
    )
}
