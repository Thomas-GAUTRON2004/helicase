package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CampaignLevels
import com.example.data.HelicaseRepository
import com.example.engine.DnaSimulator
import com.example.engine.ShareCodec
import com.example.model.CampaignPack
import com.example.model.Direction
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.LevelProgress
import com.example.model.PreviewPathTrace
import com.example.model.TileType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    private val playbackController = PlaybackController(
        scope = viewModelScope,
        simState = _simState,
        onVictory = { levelId, board, partCount, avgSteps ->
            viewModelScope.launch {
                repository.recordVictory(levelId, board, partCount, avgSteps)
            }
        }
    )

    private val editController = BoardEditController(
        simState = _simState,
        onStopPlayback = playbackController::stopPlayback,
        onPersistDraft = { levelId, board ->
            viewModelScope.launch {
                repository.saveBoardDraft(levelId, board)
            }
        }
    )

    private val editorController = EditorController(_editorState)

    fun selectPack(packId: String) {
        if (packs.any { it.id == packId }) {
            _selectedPackId.value = packId
        }
    }

    fun openLevel(level: LevelDefinition) {
        CampaignLevels.packForLevel(level.id)?.let { _selectedPackId.value = it.id }
        playbackController.stopPlayback()
        editController.clearHistory()
        viewModelScope.launch {
            val progress = repository.getProgress(level.id)
            val restoredBoard = if (!progress?.savedBoardData.isNullOrBlank()) {
                ShareCodec.decodeBoardCompact(progress.savedBoardData)
            } else {
                emptyMap()
            }
            val defaultTool = if (TileType.BELT in level.allowedTools) TileType.BELT
            else level.allowedTools.firstOrNull { it != TileType.EMPTY } ?: TileType.EMPTY

            val previews = withContext(Dispatchers.Default) {
                editController.computePreviewPaths(level, restoredBoard)
            }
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
        playbackController.playSingleTrace(trace.testCase.input)
    }

    fun selectTool(tool: TileType) = editController.selectTool(tool)
    fun rotateTool() = editController.rotateTool()
    fun toggleMirror() = editController.toggleMirror()
    fun toggleMirrorMode() = editController.toggleMirrorMode()
    fun mirrorCell(pt: GridPoint) = editController.mirrorCell(pt)
    fun rotateCell(pt: GridPoint) = editController.rotateCell(pt)
    fun clearSelectedCell() = editController.clearSelectedCell()
    fun onCellTap(pt: GridPoint) = editController.onCellTap(pt)
    fun onBeltDrag(from: GridPoint?, to: GridPoint, direction: Direction) = editController.onBeltDrag(from, to, direction)
    fun dropToolAt(tool: TileType, pt: GridPoint) = editController.dropToolAt(tool, pt)
    fun moveCell(from: GridPoint, to: GridPoint?) = editController.moveCell(from, to)
    fun undo() = editController.undo()
    fun redo() = editController.redo()
    fun clearBoard() = editController.clearBoard()

    fun cycleSpeed() {
        val next = when (_simState.value.speed) {
            PlaybackSpeed.SLOW -> PlaybackSpeed.NORMAL
            PlaybackSpeed.NORMAL -> PlaybackSpeed.FAST
            PlaybackSpeed.FAST -> PlaybackSpeed.SLOW
        }
        _simState.update { it.copy(speed = next) }
    }

    fun updateCustomTestInput(input: String) {
        _simState.update { it.copy(customTestInput = input.take(DnaSimulator.MAX_CUSTOM_INPUT_LENGTH)) }
    }

    fun playSingleTrace(input: String? = null) = playbackController.playSingleTrace(input)
    fun stepOnce() = playbackController.stepOnce()
    fun stopPlayback() = playbackController.stopPlayback()
    fun dismissFailureBanner() = playbackController.dismissFailureBanner()
    fun replayFailedCase() = playbackController.replayFailedCase()
    fun skipRunAnimationToResults() = playbackController.skipRunAnimationToResults()
    fun runAllTests() = playbackController.runAllTests()

    fun dismissResultsSheet() {
        _simState.update { it.copy(showResultsSheet = false) }
    }

    fun importIntoSimulator(raw: String): Result<String> {
        val parsed = ShareCodec.importAny(raw)
        return parsed.map { payload ->
            if (payload.board.isNotEmpty()) {
                val clamped = editController.applyImportedBoard(payload.board)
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

    // --- Délégation Éditeur ---

    fun startNewCustomLevel() = editorController.startNewLevel()
    fun loadCustomLevelIntoEditor(level: LevelDefinition) = editorController.loadLevel(level)
    fun updateEditorTitle(v: String) = editorController.updateTitle(v)
    fun updateEditorDescription(v: String) = editorController.updateDescription(v)
    fun updateEditorHint(v: String) = editorController.updateHint(v)
    fun updateEditorMode(mode: LevelMode) = editorController.updateMode(mode)
    fun setEditorMovingPort(port: String) = editorController.setMovingPort(port)
    fun resizeEditorGrid(deltaW: Int, deltaH: Int) = editorController.resizeGrid(deltaW, deltaH)
    fun onEditorPortCellTap(pt: GridPoint) = editorController.onPortCellTap(pt)
    fun toggleEditorTool(tool: TileType) = editorController.toggleTool(tool)
    fun addEditorTestCase(input: String, expectAccept: Boolean, expectedOutput: String?) =
        editorController.addTestCase(input, expectAccept, expectedOutput)
    fun removeEditorTestCase(id: String) = editorController.removeTestCase(id)
    fun autoGenerateEditorTests() = editorController.autoGenerateTests()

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
