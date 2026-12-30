package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CampaignLevels
import com.example.data.HelicaseRepository
import com.example.engine.DnaSimulator
import com.example.engine.ShareCodec
import com.example.model.BatchRunResult
import com.example.model.CampaignPack
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.LevelProgress
import com.example.model.PreviewPathTrace
import com.example.model.SimulationResult
import com.example.model.SimulationStep
import com.example.model.TestCase
import com.example.model.TestCaseResult
import com.example.model.TileType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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
    val runPhaseLabel: String = "",
    val runCurrentIndex: Int = 0,
    val runTotalCount: Int = 0,
    val runDots: List<Boolean?> = emptyList(),
    val isRunTapeMasked: Boolean = false,
    val failedCaseResult: TestCaseResult? = null,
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
    val allowedTools: Set<TileType> = TileType.entries.toSet(),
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
        subtitle = if (mode == LevelMode.FILTER) "Personnalisé • Filtre" else "Personnalisé • Transform.",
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

class HelicaseViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = HelicaseRepository(db.levelProgressDao(), db.customLevelDao())

    val packs: List<CampaignPack> = CampaignLevels.packs
    val campaignLevels: List<LevelDefinition> = CampaignLevels.all

    private val _selectedPackId = MutableStateFlow(packs.first().id)
    val selectedPackId: StateFlow<String> = _selectedPackId.asStateFlow()

    val progressMap: StateFlow<Map<String, LevelProgress>> = repository.progressMap
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val customLevels: StateFlow<List<LevelDefinition>> = repository.customLevels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _simState = MutableStateFlow(SimulatorUiState())
    val simState: StateFlow<SimulatorUiState> = _simState.asStateFlow()

    private val _editorState = MutableStateFlow(EditorUiState())
    val editorState: StateFlow<EditorUiState> = _editorState.asStateFlow()

    private val undoStack = ArrayDeque<Map<GridPoint, GridCell>>()
    private val redoStack = ArrayDeque<Map<GridPoint, GridCell>>()
    private var playbackJob: Job? = null

    fun selectPack(packId: String) {
        if (packs.any { it.id == packId }) {
            _selectedPackId.value = packId
        }
    }

    fun openLevel(level: LevelDefinition) {
        CampaignLevels.packForLevel(level.id)?.let { _selectedPackId.value = it.id }
        stopPlayback()
        undoStack.clear()
        redoStack.clear()
        viewModelScope.launch {
            val progress = repository.getProgress(level.id)
            val restoredBoard = if (!progress?.savedBoardData.isNullOrBlank()) {
                ShareCodec.decodeBoardCompact(progress.savedBoardData)
            } else {
                emptyMap()
            }
            val defaultTool = if (TileType.BELT in level.allowedTools) TileType.BELT
            else level.allowedTools.firstOrNull { it != TileType.EMPTY } ?: TileType.EMPTY

            val previews = computePreviewPaths(level, restoredBoard)
            _simState.value = SimulatorUiState(
                level = level,
                board = restoredBoard,
                selectedTool = defaultTool,
                currentDirection = Direction.SOUTH,
                currentMirrored = false,
                canUndo = false,
                canRedo = false,
                customTestInput = level.tests.firstOrNull()?.input ?: "CA",
                showPreviewPaths = false,
                focusedPreviewIndex = null,
                previewPaths = previews
            )
        }
    }

    private fun selectRepresentativeTests(level: LevelDefinition): List<TestCase> {
        val visible = level.tests.filter { !it.isHidden }
        if (visible.isEmpty()) return emptyList()
        if (level.mode == LevelMode.TRANSFORM) return visible.take(4)
        val good = visible.filter { it.expectAccept }
            .sortedBy { if (it.input.isEmpty()) 1 else 0 }
            .take(2)
        val bad = visible.filter { !it.expectAccept }.take(2)
        val combined = (good + bad).distinctBy { it.id }
        return if (combined.size < 4) {
            (combined + visible).distinctBy { it.id }.take(4)
        } else combined
    }

    private fun computePreviewPaths(
        level: LevelDefinition,
        board: Map<GridPoint, GridCell>
    ): List<PreviewPathTrace> = selectRepresentativeTests(level).mapIndexed { idx, tc ->
        val eval = DnaSimulator.evaluateTestCase(level, board, tc)
        val trace = DnaSimulator.simulate(level, board, tc.input, recordTrace = true)
        PreviewPathTrace(
            displayNumber = idx + 1,
            testCase = tc,
            simulation = trace,
            passed = eval.passed
        )
    }

    fun toggleShowPreviewPaths() {
        _simState.update { it.copy(showPreviewPaths = !it.showPreviewPaths) }
    }

    fun selectPreviewPath(trace: PreviewPathTrace) {
        val idx = _simState.value.previewPaths.indexOfFirst { it.displayNumber == trace.displayNumber }
        _simState.update {
            it.copy(
                showPreviewPaths = true,
                focusedPreviewIndex = if (idx >= 0) idx else null
            )
        }
        playSingleTrace(trace.testCase.input)
    }

    fun openLevelById(levelId: String) {
        val builtIn = CampaignLevels.findById(levelId)
        if (builtIn != null) {
            openLevel(builtIn)
            return
        }
        viewModelScope.launch {
            val custom = repository.getCustomLevelById(levelId)
            if (custom != null) openLevel(custom)
        }
    }

    fun selectTool(tool: TileType) {
        _simState.update { it.copy(selectedTool = tool) }
    }

    fun rotateTool() {
        _simState.update { it.copy(currentDirection = it.currentDirection.turnRight()) }
    }

    fun toggleMirror() {
        _simState.update { it.copy(currentMirrored = !it.currentMirrored) }
    }

    fun cycleSpeed() {
        val next = when (_simState.value.speed) {
            PlaybackSpeed.SLOW -> PlaybackSpeed.NORMAL
            PlaybackSpeed.NORMAL -> PlaybackSpeed.FAST
            PlaybackSpeed.FAST -> PlaybackSpeed.SLOW
        }
        _simState.update { it.copy(speed = next) }
    }

    fun updateCustomTestInput(input: String) {
        _simState.update { it.copy(customTestInput = input.take(18)) }
    }

    private fun pushUndoSnapshot(current: Map<GridPoint, GridCell>) {
        undoStack.addLast(current)
        if (undoStack.size > 40) undoStack.removeFirst()
        redoStack.clear()
    }

    private fun persistDraft() {
        val state = _simState.value
        viewModelScope.launch {
            repository.saveBoardDraft(state.level.id, state.board)
        }
    }

    fun onCellTap(pt: GridPoint) {
        val state = _simState.value
        if (pt == state.level.entry || pt == state.level.exit) return
        stopPlayback()

        val existing = state.board[pt]
        val newBoard = state.board.toMutableMap()
        pushUndoSnapshot(state.board)

        var nextCurrentDir = state.currentDirection
        when {
            state.selectedTool == TileType.EMPTY -> {
                newBoard.remove(pt)
            }
            existing != null && existing.type == state.selectedTool && state.selectedTool.isRotatable -> {
                val rotated = existing.copy(direction = existing.direction.turnRight())
                newBoard[pt] = rotated
                nextCurrentDir = rotated.direction
                if (rotated.type == TileType.BELT || rotated.type.name.startsWith("WRITER_")) {
                    DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, pt, rotated.direction)
                }
            }
            else -> {
                val placedDir = if (DnaSimulator.isAutoOrientableNode(state.selectedTool)) {
                    DnaSimulator.inferNodeDirection(pt, state.level, state.board, state.currentDirection)
                } else {
                    state.currentDirection
                }
                newBoard[pt] = GridCell(
                    type = state.selectedTool,
                    direction = placedDir,
                    mirrored = state.currentMirrored
                )
                if (DnaSimulator.isAutoOrientableNode(state.selectedTool)) {
                    nextCurrentDir = placedDir
                }
                if (state.selectedTool == TileType.BELT || state.selectedTool.name.startsWith("WRITER_")) {
                    DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, pt, placedDir)
                }
            }
        }

        _simState.update {
            it.copy(
                board = newBoard,
                currentDirection = nextCurrentDir,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                focusedPreviewIndex = null,
                previewPaths = computePreviewPaths(it.level, newBoard),
                statusBanner = null
            )
        }
        persistDraft()
    }

    fun onBeltDrag(from: GridPoint?, to: GridPoint, direction: Direction) {
        val state = _simState.value
        if (state.selectedTool != TileType.BELT) return
        stopPlayback()

        val newBoard = state.board.toMutableMap()
        var changed = false
        if (from != null && from != state.level.entry && from != state.level.exit) {
            val fromExisting = newBoard[from]
            val preserveFrom = fromExisting != null &&
                (DnaSimulator.isAutoOrientableNode(fromExisting.type) || fromExisting.type == TileType.BRIDGE)
            if (!preserveFrom) {
                newBoard[from] = GridCell(TileType.BELT, direction)
                changed = true
            }
        }
        if (to != state.level.entry && to != state.level.exit) {
            val toExisting = newBoard[to]
            val preserveTo = toExisting != null &&
                (DnaSimulator.isAutoOrientableNode(toExisting.type) || toExisting.type == TileType.BRIDGE)
            if (!preserveTo) {
                newBoard[to] = GridCell(TileType.BELT, direction)
                changed = true
            }
        }
        // Orient any junction/writer immediately receiving this dragged belt flow
        val beforeOrient = newBoard.toMap()
        if (from != null && newBoard[from]?.type == TileType.BELT) {
            DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, from, direction)
        }
        if (newBoard[to]?.type == TileType.BELT) {
            DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, to, direction)
        }
        if (newBoard != beforeOrient) changed = true

        if (changed) {
            pushUndoSnapshot(state.board)
            _simState.update {
                it.copy(
                    board = newBoard,
                    currentDirection = direction,
                    canUndo = undoStack.isNotEmpty(),
                    canRedo = redoStack.isNotEmpty(),
                    activeTrace = null,
                    activeStepIndex = -1,
                    failedCaseResult = null,
                    isRunTapeMasked = false,
                    runDots = emptyList(),
                    focusedPreviewIndex = null,
                    previewPaths = computePreviewPaths(it.level, newBoard),
                    statusBanner = null
                )
            }
            persistDraft()
        }
    }

    fun dropToolAt(tool: TileType, pt: GridPoint) {
        val state = _simState.value
        if (pt.x !in 0 until state.level.width || pt.y !in 0 until state.level.height) return
        if (pt == state.level.entry || pt == state.level.exit) return
        if (tool !in state.level.allowedTools && tool != TileType.EMPTY) return
        stopPlayback()

        val newBoard = state.board.toMutableMap()
        val placedDir = if (DnaSimulator.isAutoOrientableNode(tool)) {
            DnaSimulator.inferNodeDirection(pt, state.level, newBoard, state.currentDirection)
        } else {
            state.currentDirection
        }
        val placedCell = GridCell(
            type = tool,
            direction = placedDir,
            mirrored = state.currentMirrored
        )
        if (tool == TileType.EMPTY) {
            if (!newBoard.containsKey(pt)) return
            pushUndoSnapshot(state.board)
            newBoard.remove(pt)
        } else {
            if (newBoard[pt] == placedCell) {
                _simState.update { it.copy(selectedTool = tool, currentDirection = placedDir) }
                return
            }
            pushUndoSnapshot(state.board)
            newBoard[pt] = placedCell
            if (tool == TileType.BELT || tool.name.startsWith("WRITER_")) {
                DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, pt, placedDir)
            }
        }

        _simState.update {
            it.copy(
                board = newBoard,
                selectedTool = if (tool != TileType.EMPTY) tool else it.selectedTool,
                currentDirection = if (DnaSimulator.isAutoOrientableNode(tool)) placedDir else it.currentDirection,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = emptyList(),
                focusedPreviewIndex = null,
                previewPaths = computePreviewPaths(it.level, newBoard),
                statusBanner = null
            )
        }
        persistDraft()
    }

    fun moveCell(from: GridPoint, to: GridPoint?) {
        val state = _simState.value
        if (from == state.level.entry || from == state.level.exit) return
        val moving = state.board[from] ?: return
        if (to == from) return
        if (to != null && (to.x !in 0 until state.level.width || to.y !in 0 until state.level.height)) return
        if (to != null && (to == state.level.entry || to == state.level.exit)) return
        stopPlayback()

        val newBoard = state.board.toMutableMap()
        pushUndoSnapshot(state.board)

        if (to == null) {
            // Dropped outside the board: delete the dragged piece cleanly.
            newBoard.remove(from)
        } else {
            val targetExisting = newBoard[to]
            newBoard.remove(from)
            if (targetExisting != null && targetExisting.type != TileType.EMPTY) {
                // Swap so dragging onto an occupied cell never accidentally loses a piece.
                newBoard[from] = targetExisting
            }
            val placedDir = if (DnaSimulator.isAutoOrientableNode(moving.type)) {
                DnaSimulator.inferNodeDirection(to, state.level, newBoard, moving.direction)
            } else {
                moving.direction
            }
            val movedCell = moving.copy(direction = placedDir)
            newBoard[to] = movedCell
            if (movedCell.type == TileType.BELT || movedCell.type.name.startsWith("WRITER_")) {
                DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, to, placedDir)
            }
        }

        _simState.update {
            it.copy(
                board = newBoard,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = emptyList(),
                focusedPreviewIndex = null,
                previewPaths = computePreviewPaths(it.level, newBoard),
                statusBanner = null
            )
        }
        persistDraft()
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        stopPlayback()
        val current = _simState.value.board
        redoStack.addLast(current)
        _simState.update {
            it.copy(
                board = prev,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = emptyList(),
                focusedPreviewIndex = null,
                previewPaths = computePreviewPaths(it.level, prev)
            )
        }
        persistDraft()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        stopPlayback()
        val current = _simState.value.board
        undoStack.addLast(current)
        _simState.update {
            it.copy(
                board = next,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = emptyList(),
                focusedPreviewIndex = null,
                previewPaths = computePreviewPaths(it.level, next)
            )
        }
        persistDraft()
    }

    fun clearBoard() {
        val current = _simState.value.board
        if (current.isEmpty()) return
        stopPlayback()
        pushUndoSnapshot(current)
        _simState.update {
            it.copy(
                board = emptyMap(),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = emptyList(),
                focusedPreviewIndex = null,
                previewPaths = computePreviewPaths(it.level, emptyMap()),
                statusBanner = null
            )
        }
        persistDraft()
    }

    fun playSingleTrace(input: String? = null) {
        stopPlayback()
        val state = _simState.value
        val tapeInput = input ?: state.customTestInput
        val result = DnaSimulator.simulate(state.level, state.board, tapeInput, recordTrace = true)
        _simState.update {
            it.copy(
                customTestInput = tapeInput,
                activeTrace = result,
                activeStepIndex = 0,
                stepProgress = 1f,
                isPlaying = true,
                isBatchAnimating = false,
                showResultsSheet = false,
                failedCaseResult = null,
                isRunTapeMasked = false,
                statusBanner = null,
                runPhaseLabel = "Test en cours",
                runCurrentIndex = 1,
                runTotalCount = 1,
                runDots = listOf(null),
                runBanner = if (tapeInput.isEmpty()) "vide" else tapeInput
            )
        }

        playbackJob = viewModelScope.launch {
            val totalSteps = result.steps.size
            for (idx in 1 until totalSteps) {
                val frameDelay = _simState.value.speed.stepDelayMs
                val subFrames = if (frameDelay >= 240L) 10 else if (frameDelay >= 100L) 6 else 3
                val slice = (frameDelay / subFrames).coerceAtLeast(10L)
                _simState.update { it.copy(activeStepIndex = idx, stepProgress = 0f) }
                for (f in 1..subFrames) {
                    delay(slice)
                    _simState.update { it.copy(stepProgress = f / subFrames.toFloat()) }
                }
            }
            val accepted = result.outcome == com.example.model.SimulationOutcome.ACCEPTED
            val banner = "${result.outcome.labelFr} • Sortie : ${DnaSimulator.formatTape(result.finalTape)} (${result.stepCount} cycles)"
            _simState.update {
                it.copy(
                    isPlaying = false,
                    stepProgress = 1f,
                    statusBanner = banner,
                    runBanner = null,
                    runDots = listOf(accepted)
                )
            }
        }
    }

    fun stepOnce() {
        val state = _simState.value
        if (state.isPlaying) {
            stopPlayback()
            return
        }
        val trace = state.activeTrace ?: DnaSimulator.simulate(
            state.level,
            state.board,
            state.customTestInput,
            recordTrace = true
        )
        val nextIndex = if (state.activeTrace == null) 0
        else (state.activeStepIndex + 1).coerceAtMost(trace.steps.lastIndex)
        val reachedEnd = nextIndex == trace.steps.lastIndex
        val banner = if (reachedEnd) {
            "${trace.outcome.labelFr} • Sortie : ${DnaSimulator.formatTape(trace.finalTape)} (${trace.stepCount} cycles)"
        } else null
        _simState.update {
            it.copy(
                activeTrace = trace,
                activeStepIndex = nextIndex,
                stepProgress = 1f,
                statusBanner = banner
            )
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        _simState.update {
            it.copy(
                isPlaying = false,
                isBatchAnimating = false,
                stepProgress = 1f,
                runBanner = null,
                isRunTapeMasked = it.failedCaseResult?.testCase?.isHidden == true
            )
        }
    }

    fun dismissFailureBanner() {
        playbackJob?.cancel()
        playbackJob = null
        _simState.update {
            it.copy(
                isPlaying = false,
                isBatchAnimating = false,
                activeTrace = null,
                activeStepIndex = -1,
                stepProgress = 1f,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = emptyList(),
                runBanner = null
            )
        }
    }

    fun replayFailedCase() {
        val failed = _simState.value.failedCaseResult ?: return
        val state = _simState.value
        playbackJob?.cancel()
        val trace = DnaSimulator.simulate(state.level, state.board, failed.testCase.input, recordTrace = true)
        _simState.update {
            it.copy(
                activeTrace = trace,
                activeStepIndex = 0,
                stepProgress = 1f,
                isPlaying = true,
                isBatchAnimating = false,
                isRunTapeMasked = failed.testCase.isHidden,
                runBanner = if (failed.testCase.isHidden) "••••" else if (failed.testCase.input.isEmpty()) "vide" else failed.testCase.input
            )
        }
        playbackJob = viewModelScope.launch {
            for (sIdx in 1 until trace.steps.size) {
                val baseDelay = _simState.value.speed.stepDelayMs.coerceAtLeast(50L)
                val subFrames = if (baseDelay >= 200L) 10 else if (baseDelay >= 100L) 6 else 3
                val slice = (baseDelay / subFrames).coerceAtLeast(10L)
                _simState.update { it.copy(activeStepIndex = sIdx, stepProgress = 0f) }
                for (f in 1..subFrames) {
                    delay(slice)
                    _simState.update { it.copy(stepProgress = f / subFrames.toFloat()) }
                }
            }
            _simState.update { it.copy(isPlaying = false, stepProgress = 1f) }
        }
    }

    fun skipRunAnimationToResults() {
        playbackJob?.cancel()
        playbackJob = null
        _simState.update {
            it.copy(
                isPlaying = false,
                isBatchAnimating = false,
                stepProgress = 1f,
                runBanner = null,
                isRunTapeMasked = false,
                focusedPreviewIndex = null,
                showResultsSheet = it.batchResult != null
            )
        }
    }

    fun runAllTests() {
        stopPlayback()
        val state = _simState.value
        if (state.level.isSandbox || state.level.tests.isEmpty()) {
            playSingleTrace(state.customTestInput)
            return
        }
        val batch = DnaSimulator.runBatch(state.level, state.board)
        if (batch.allPassed) {
            viewModelScope.launch {
                repository.recordVictory(
                    levelId = state.level.id,
                    board = state.board,
                    partCount = batch.partCount,
                    avgSteps = batch.averageSteps
                )
            }
        }

        val total = batch.results.size
        val dots = MutableList<Boolean?>(total) { null }

        _simState.update {
            it.copy(
                batchResult = batch,
                showResultsSheet = false,
                failedCaseResult = null,
                isRunTapeMasked = false,
                activeTrace = null,
                activeStepIndex = -1,
                isPlaying = true,
                isBatchAnimating = true,
                runPhaseLabel = "1/$total",
                runCurrentIndex = 1,
                runTotalCount = total,
                runDots = dots.toList(),
                statusBanner = "${batch.passedCount}/${batch.totalCount}"
            )
        }

        playbackJob = viewModelScope.launch {
            batch.results.forEachIndexed { idx, item ->
                if (item.passed) {
                    // Quick green screening dot for each passing test
                    dots[idx] = true
                    val speedFactor = when (_simState.value.speed) {
                        PlaybackSpeed.SLOW -> 42L
                        PlaybackSpeed.NORMAL -> 20L
                        PlaybackSpeed.FAST -> 10L
                    }
                    _simState.update {
                        it.copy(
                            activeTrace = null,
                            activeStepIndex = -1,
                            isRunTapeMasked = item.testCase.isHidden,
                            runPhaseLabel = "${idx + 1}/$total",
                            runCurrentIndex = idx + 1,
                            runDots = dots.toList(),
                            runBanner = null
                        )
                    }
                    delay(speedFactor)
                } else {
                    // FIRST FAILURE: Stop immediately and animate this exact failure trace clearly!
                    val trace = DnaSimulator.simulate(state.level, state.board, item.testCase.input, recordTrace = true)
                    dots[idx] = false
                    _simState.update {
                        it.copy(
                            activeTrace = trace,
                            activeStepIndex = 0,
                            stepProgress = 1f,
                            isRunTapeMasked = item.testCase.isHidden,
                            focusedPreviewIndex = null,
                            runPhaseLabel = "${idx + 1}/$total",
                            runCurrentIndex = idx + 1,
                            runDots = dots.toList(),
                            runBanner = if (item.testCase.isHidden) "••••" else if (item.testCase.input.isEmpty()) "vide" else item.testCase.input
                        )
                    }

                    for (sIdx in 1 until trace.steps.size) {
                        val baseDelay = _simState.value.speed.stepDelayMs.coerceAtLeast(60L)
                        val subFrames = if (baseDelay >= 200L) 10 else if (baseDelay >= 100L) 6 else 3
                        val slice = (baseDelay / subFrames).coerceAtLeast(10L)
                        _simState.update { it.copy(activeStepIndex = sIdx, stepProgress = 0f) }
                        for (f in 1..subFrames) {
                            delay(slice)
                            _simState.update { it.copy(stepProgress = f / subFrames.toFloat()) }
                        }
                    }

                    // Hold the red failing trail on the board so the player sees immediately why it failed!
                    _simState.update {
                        it.copy(
                            isPlaying = false,
                            isBatchAnimating = false,
                            stepProgress = 1f,
                            failedCaseResult = item,
                            runDots = dots.toList()
                        )
                    }
                    return@launch
                }
            }

            // All tests passed!
            delay(180L)
            _simState.update {
                it.copy(
                    isPlaying = false,
                    isBatchAnimating = false,
                    stepProgress = 1f,
                    runBanner = null,
                    isRunTapeMasked = false,
                    focusedPreviewIndex = null,
                    activeTrace = null,
                    activeStepIndex = -1,
                    showResultsSheet = true
                )
            }
        }
    }

    fun dismissResultsSheet() {
        _simState.update { it.copy(showResultsSheet = false) }
    }

    fun importIntoSimulator(raw: String): Result<String> {
        val parsed = ShareCodec.importAny(raw)
        return parsed.map { payload ->
            stopPlayback()
            if (payload.board.isNotEmpty()) {
                pushUndoSnapshot(_simState.value.board)
                val level = _simState.value.level
                val clamped = payload.board.filterKeys {
                    it.x in 0 until level.width && it.y in 0 until level.height &&
                        it != level.entry && it != level.exit
                }
                _simState.update {
                    it.copy(
                        board = clamped,
                        canUndo = undoStack.isNotEmpty(),
                        activeTrace = null,
                        activeStepIndex = -1,
                        failedCaseResult = null,
                        isRunTapeMasked = false,
                        runDots = emptyList(),
                        focusedPreviewIndex = null,
                        previewPaths = computePreviewPaths(level, clamped)
                    )
                }
                persistDraft()
                "Circuit importé (${clamped.size} composants)."
            } else {
                "Aucun composant trouvé dans le code."
            }
        }
    }

    fun importCustomLevel(raw: String): Result<LevelDefinition> {
        val parsed = ShareCodec.importAny(raw)
        return parsed.mapCatching { payload ->
            val level = payload.level ?: error("Ce code ne contient pas de définition de niveau complète.")
            viewModelScope.launch {
                repository.saveCustomLevel(level, payload.board)
                if (payload.board.isNotEmpty()) {
                    repository.saveBoardDraft(level.id, payload.board)
                }
            }
            level
        }
    }

    // --- Level Editor Actions ---

    fun startNewCustomLevel() {
        _editorState.value = EditorUiState()
    }

    fun loadCustomLevelIntoEditor(level: LevelDefinition) {
        _editorState.value = EditorUiState(
            id = level.id,
            title = level.title,
            description = level.description,
            hint = level.hint,
            width = level.width,
            height = level.height,
            entry = level.entry,
            exit = level.exit,
            mode = level.mode,
            allowedTools = level.allowedTools,
            tests = level.tests,
            isExisting = true
        )
    }

    fun updateEditorTitle(v: String) = _editorState.update { it.copy(title = v.take(40), feedbackMessage = null) }
    fun updateEditorDescription(v: String) = _editorState.update { it.copy(description = v.take(240), feedbackMessage = null) }
    fun updateEditorHint(v: String) = _editorState.update { it.copy(hint = v.take(180), feedbackMessage = null) }
    fun updateEditorMode(mode: LevelMode) = _editorState.update { it.copy(mode = mode, feedbackMessage = null) }
    fun setEditorMovingPort(port: String) = _editorState.update { it.copy(movingPort = port) }

    fun resizeEditorGrid(deltaW: Int, deltaH: Int) {
        _editorState.update { s ->
            val nw = (s.width + deltaW).coerceIn(5, 15)
            val nh = (s.height + deltaH).coerceIn(5, 15)
            val newEntry = GridPoint(s.entry.x.coerceIn(0, nw - 1), 0)
            val newExit = GridPoint(s.exit.x.coerceIn(0, nw - 1), nh - 1)
            s.copy(width = nw, height = nh, entry = newEntry, exit = newExit, feedbackMessage = null)
        }
    }

    fun onEditorPortCellTap(pt: GridPoint) {
        _editorState.update { s ->
            val isBorder = pt.x == 0 || pt.x == s.width - 1 || pt.y == 0 || pt.y == s.height - 1
            if (!isBorder) return@update s
            if (s.movingPort == "IN" && pt != s.exit) s.copy(entry = pt)
            else if (s.movingPort == "OUT" && pt != s.entry) s.copy(exit = pt)
            else s
        }
    }

    fun toggleEditorTool(tool: TileType) {
        if (tool == TileType.EMPTY || tool == TileType.BELT) return
        _editorState.update { s ->
            val set = s.allowedTools.toMutableSet()
            if (tool in set) set.remove(tool) else set.add(tool)
            s.copy(allowedTools = set)
        }
    }

    fun addEditorTestCase(input: String, expectAccept: Boolean, expectedOutput: String?) {
        val clean = input.uppercase().filter { it in "CAGT" }.take(16)
        val tc = TestCase(
            id = "utc_${UUID.randomUUID().toString().take(6)}",
            input = clean,
            expectAccept = expectAccept,
            expectedOutput = expectedOutput?.uppercase()?.filter { it in "CAGT" }?.take(16)
        )
        _editorState.update { it.copy(tests = it.tests + tc, feedbackMessage = null) }
    }

    fun removeEditorTestCase(id: String) {
        _editorState.update { s ->
            s.copy(tests = s.tests.filterNot { it.id == id })
        }
    }

    fun autoGenerateEditorTests() {
        val s = _editorState.value
        val useGT = TileType.BRANCH_GT in s.allowedTools ||
            TileType.WRITER_G in s.allowedTools ||
            TileType.WRITER_T in s.allowedTools
        val alphabet = if (useGT) "CAGT" else "CA"
        val generated = listOf("", "C", "A", "CA", "AC", "CAA").mapIndexed { idx, base ->
            val randInput = if (idx < 4) base else (1..(3 + idx % 3)).map { alphabet.random() }.joinToString("")
            TestCase(
                id = "auto_${UUID.randomUUID().toString().take(6)}",
                input = randInput,
                expectAccept = idx % 2 == 0,
                expectedOutput = if (s.mode == LevelMode.TRANSFORM) randInput else null
            )
        }
        _editorState.update { it.copy(tests = generated, feedbackMessage = "6 tests générés automatiquement.") }
    }

    fun saveEditorLevel(onSaved: (LevelDefinition) -> Unit = {}) {
        val level = _editorState.value.toLevelDefinition()
        if (level.tests.isEmpty()) {
            _editorState.update { it.copy(feedbackMessage = "Ajoutez au moins 1 cas de test.") }
            return
        }
        viewModelScope.launch {
            repository.saveCustomLevel(level)
            _editorState.update { it.copy(isExisting = true, feedbackMessage = "Niveau sauvegardé localement !") }
            onSaved(level)
        }
    }

    fun deleteCustomLevel(id: String) {
        viewModelScope.launch {
            repository.deleteCustomLevel(id)
        }
    }
}
