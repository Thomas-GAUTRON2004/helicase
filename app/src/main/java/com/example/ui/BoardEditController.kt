package com.example.ui

import com.example.engine.DnaSimulator
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.PreviewPathTrace
import com.example.model.TestCase
import com.example.model.TileType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Contrôleur dédié à l'édition de la grille (placement, glisser-déposer, miroir, orientation automatique
 * des écrivains uniquement, pile d'annulation/rétablissement et calcul des aperçus de trajectoires).
 */
class BoardEditController(
    private val simState: MutableStateFlow<SimulatorUiState>,
    private val onStopPlayback: () -> Unit,
    private val onPersistDraft: (levelId: String, board: Map<GridPoint, GridCell>) -> Unit
) {
    companion object {
        const val MAX_UNDO_HISTORY = 40
    }

    private val undoStack = ArrayDeque<Map<GridPoint, GridCell>>()
    private val redoStack = ArrayDeque<Map<GridPoint, GridCell>>()

    fun clearHistory() {
        undoStack.clear()
        redoStack.clear()
    }

    fun selectTool(tool: TileType) {
        simState.update {
            it.copy(
                selectedTool = tool,
                isMirrorMode = false,
                selectedCell = if (tool == TileType.EMPTY) null else it.selectedCell
            )
        }
    }

    fun rotateTool() {
        simState.update { it.copy(currentDirection = it.currentDirection.turnRight()) }
    }

    fun toggleMirror() {
        simState.update { it.copy(currentMirrored = !it.currentMirrored) }
    }

    fun toggleMirrorMode() {
        simState.update {
            val nextMode = !it.isMirrorMode
            it.copy(
                isMirrorMode = nextMode,
                selectedTool = if (nextMode && it.selectedTool == TileType.EMPTY) TileType.BELT else it.selectedTool
            )
        }
    }

    fun clearSelectedCell() {
        simState.update { it.copy(selectedCell = null) }
    }

    fun mirrorCell(pt: GridPoint) {
        val state = simState.value
        val existing = state.board[pt] ?: return
        if (!existing.type.supportsMirror) return
        onStopPlayback()

        val newBoard = state.board.toMutableMap()
        pushUndoSnapshot(state.board)
        val flipped = existing.copy(mirrored = !existing.mirrored)
        newBoard[pt] = flipped
        commitBoard(
            newBoard = newBoard,
            nextCurrentMirrored = flipped.mirrored,
            nextSelectedCell = pt
        )
    }

    fun rotateCell(pt: GridPoint) {
        val state = simState.value
        val existing = state.board[pt] ?: return
        if (!existing.type.isRotatable) return
        onStopPlayback()

        val newBoard = state.board.toMutableMap()
        pushUndoSnapshot(state.board)
        val rotated = existing.copy(direction = existing.direction.turnRight())
        newBoard[pt] = rotated
        if (rotated.type == TileType.BELT || rotated.type.isWriter) {
            DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, pt, rotated.direction)
        }
        commitBoard(
            newBoard = newBoard,
            nextCurrentDir = rotated.direction,
            nextSelectedCell = if (rotated.type.supportsMirror) pt else null
        )
    }

    fun onCellTap(pt: GridPoint) {
        val state = simState.value
        if (pt == state.level.entry || pt == state.level.exit) return
        onStopPlayback()

        val existing = state.board[pt]
        if (state.isMirrorMode) {
            if (existing != null && existing.type.supportsMirror) {
                mirrorCell(pt)
            } else {
                simState.update { it.copy(selectedCell = null) }
            }
            return
        }

        val newBoard = state.board.toMutableMap()
        pushUndoSnapshot(state.board)

        var nextCurrentDir = state.currentDirection
        var nextSelectedCell: GridPoint? = null
        when {
            state.selectedTool == TileType.EMPTY -> {
                newBoard.remove(pt)
            }
            existing != null && existing.type == state.selectedTool && state.selectedTool.isRotatable -> {
                val rotated = existing.copy(direction = existing.direction.turnRight())
                newBoard[pt] = rotated
                nextCurrentDir = rotated.direction
                if (rotated.type.supportsMirror) {
                    nextSelectedCell = pt
                }
                if (rotated.type == TileType.BELT || rotated.type.isWriter) {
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
                if (state.selectedTool.supportsMirror) {
                    nextSelectedCell = pt
                }
                if (state.selectedTool == TileType.BELT || state.selectedTool.isWriter) {
                    DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, pt, placedDir)
                }
            }
        }

        commitBoard(
            newBoard = newBoard,
            nextCurrentDir = nextCurrentDir,
            nextSelectedCell = nextSelectedCell
        )
    }

    fun onBeltDrag(from: GridPoint?, to: GridPoint, direction: Direction) {
        val state = simState.value
        if (state.selectedTool != TileType.BELT) return
        onStopPlayback()

        val newBoard = state.board.toMutableMap()
        var changed = false
        if (from != null && from != state.level.entry && from != state.level.exit) {
            val fromExisting = newBoard[from]
            val preserveFrom = fromExisting != null && DnaSimulator.isPreservedNodeOnBeltDrag(fromExisting.type)
            if (!preserveFrom) {
                newBoard[from] = GridCell(TileType.BELT, direction)
                changed = true
            }
        }
        if (to != state.level.entry && to != state.level.exit) {
            val toExisting = newBoard[to]
            val preserveTo = toExisting != null && DnaSimulator.isPreservedNodeOnBeltDrag(toExisting.type)
            if (!preserveTo) {
                newBoard[to] = GridCell(TileType.BELT, direction)
                changed = true
            }
        }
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
            commitBoard(
                newBoard = newBoard,
                nextCurrentDir = direction,
                nextSelectedCell = null,
                clearDots = true
            )
        }
    }

    fun dropToolAt(tool: TileType, pt: GridPoint) {
        val state = simState.value
        if (pt.x !in 0 until state.level.width || pt.y !in 0 until state.level.height) return
        if (pt == state.level.entry || pt == state.level.exit) return
        if (tool !in state.level.allowedTools && tool != TileType.EMPTY) return
        onStopPlayback()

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
                simState.update {
                    it.copy(
                        selectedTool = tool,
                        currentDirection = placedDir,
                        isMirrorMode = false,
                        selectedCell = if (tool.supportsMirror) pt else null
                    )
                }
                return
            }
            pushUndoSnapshot(state.board)
            newBoard[pt] = placedCell
            if (tool == TileType.BELT || tool.isWriter) {
                DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, pt, placedDir)
            }
        }

        commitBoard(
            newBoard = newBoard,
            nextSelectedTool = if (tool != TileType.EMPTY) tool else state.selectedTool,
            nextCurrentDir = if (DnaSimulator.isAutoOrientableNode(tool)) placedDir else state.currentDirection,
            nextSelectedCell = if (tool.supportsMirror) pt else null,
            nextIsMirrorMode = false,
            clearDots = true
        )
    }

    fun moveCell(from: GridPoint, to: GridPoint?) {
        val state = simState.value
        if (from == state.level.entry || from == state.level.exit) return
        val moving = state.board[from] ?: return
        if (to == from) return
        if (to != null && (to.x !in 0 until state.level.width || to.y !in 0 until state.level.height)) return
        if (to != null && (to == state.level.entry || to == state.level.exit)) return
        onStopPlayback()

        val newBoard = state.board.toMutableMap()
        pushUndoSnapshot(state.board)

        var nextSelectedCell: GridPoint? = null
        if (to == null) {
            newBoard.remove(from)
        } else {
            val targetExisting = newBoard[to]
            newBoard.remove(from)
            if (targetExisting != null && targetExisting.type != TileType.EMPTY) {
                newBoard[from] = targetExisting
            }
            val placedDir = if (DnaSimulator.isAutoOrientableNode(moving.type)) {
                DnaSimulator.inferNodeDirection(to, state.level, newBoard, moving.direction)
            } else {
                moving.direction
            }
            val movedCell = moving.copy(direction = placedDir)
            newBoard[to] = movedCell
            if (movedCell.type.supportsMirror) {
                nextSelectedCell = to
            }
            if (movedCell.type == TileType.BELT || movedCell.type.isWriter) {
                DnaSimulator.autoOrientAdjacentNodes(newBoard, state.level, to, placedDir)
            }
        }

        commitBoard(
            newBoard = newBoard,
            nextSelectedCell = nextSelectedCell,
            clearDots = true
        )
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        onStopPlayback()
        val current = simState.value.board
        redoStack.addLast(current)
        simState.update {
            it.copy(
                board = prev,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                selectedCell = it.selectedCell?.takeIf { pt -> prev[pt]?.type?.supportsMirror == true },
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = emptyList(),
                focusedPreviewIndex = null,
                previewPaths = computePreviewPaths(it.level, prev)
            )
        }
        onPersistDraft(simState.value.level.id, prev)
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        onStopPlayback()
        val current = simState.value.board
        undoStack.addLast(current)
        simState.update {
            it.copy(
                board = next,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                selectedCell = it.selectedCell?.takeIf { pt -> next[pt]?.type?.supportsMirror == true },
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = emptyList(),
                focusedPreviewIndex = null,
                previewPaths = computePreviewPaths(it.level, next)
            )
        }
        onPersistDraft(simState.value.level.id, next)
    }

    fun clearBoard() {
        val current = simState.value.board
        if (current.isEmpty()) return
        onStopPlayback()
        pushUndoSnapshot(current)
        commitBoard(emptyMap(), nextSelectedCell = null, clearDots = true)
    }

    fun applyImportedBoard(importedBoard: Map<GridPoint, GridCell>): Map<GridPoint, GridCell> {
        val state = simState.value
        onStopPlayback()
        pushUndoSnapshot(state.board)
        val clamped = importedBoard.filterKeys {
            it.x in 0 until state.level.width && it.y in 0 until state.level.height &&
                it != state.level.entry && it != state.level.exit
        }
        commitBoard(clamped, nextSelectedCell = null, clearDots = true)
        return clamped
    }

    fun computePreviewPaths(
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

    private fun selectRepresentativeTests(level: LevelDefinition): List<TestCase> {
        val visible = level.tests.filter { !it.isHidden }
        if (visible.isEmpty()) return emptyList()
        if (level.mode == LevelMode.TRANSFORM || level.mode == LevelMode.PROTEIN) return visible.take(4)
        val good = visible.filter { it.expectAccept }
            .sortedBy { if (it.input.isEmpty()) 1 else 0 }
            .take(2)
        val bad = visible.filter { !it.expectAccept }.take(2)
        val combined = (good + bad).distinctBy { it.id }
        return if (combined.size < 4) {
            (combined + visible).distinctBy { it.id }.take(4)
        } else combined
    }

    private fun pushUndoSnapshot(current: Map<GridPoint, GridCell>) {
        undoStack.addLast(current)
        if (undoStack.size > MAX_UNDO_HISTORY) undoStack.removeFirst()
        redoStack.clear()
    }

    private fun commitBoard(
        newBoard: Map<GridPoint, GridCell>,
        nextSelectedTool: TileType? = null,
        nextCurrentDir: Direction? = null,
        nextCurrentMirrored: Boolean? = null,
        nextSelectedCell: GridPoint? = null,
        nextIsMirrorMode: Boolean? = null,
        clearDots: Boolean = false
    ) {
        val level = simState.value.level
        val previews = computePreviewPaths(level, newBoard)
        simState.update {
            it.copy(
                board = newBoard,
                selectedTool = nextSelectedTool ?: it.selectedTool,
                currentDirection = nextCurrentDir ?: it.currentDirection,
                currentMirrored = nextCurrentMirrored ?: it.currentMirrored,
                selectedCell = nextSelectedCell,
                isMirrorMode = nextIsMirrorMode ?: it.isMirrorMode,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                activeTrace = null,
                activeStepIndex = -1,
                failedCaseResult = null,
                isRunTapeMasked = false,
                runDots = if (clearDots) emptyList() else it.runDots,
                focusedPreviewIndex = null,
                previewPaths = previews,
                statusBanner = null
            )
        }
        onPersistDraft(level.id, newBoard)
    }
}
