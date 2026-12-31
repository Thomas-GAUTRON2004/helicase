package com.example

import com.example.data.CampaignLevels
import com.example.engine.DnaSimulator
import com.example.engine.ShareCodec
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.TestCase
import com.example.model.TileType
import com.example.ui.BoardEditController
import com.example.ui.EditorController
import com.example.ui.EditorUiState
import com.example.ui.PlaybackController
import com.example.ui.SimulatorUiState
import com.example.ui.components.computeTrackVisuals
import com.example.ui.components.findIncomingDirectionsFlat
import com.example.ui.theme.BioCoral
import com.example.ui.theme.BioCyan
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.TrackWhite
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitaires JVM couvrant l'édition de grille, la lecture asynchrone,
 * l'éditeur de niveaux et l'encodage compact des circuits.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    private fun simpleFilterLevel(): LevelDefinition = LevelDefinition(
        id = "unit_filter",
        title = "Filtre test",
        subtitle = "Test",
        description = "Test",
        width = 5,
        height = 5,
        entry = GridPoint(2, 0),
        exit = GridPoint(2, 4),
        mode = LevelMode.FILTER,
        allowedTools = TileType.entries.toSet(),
        tests = listOf(
            TestCase(id = "t1", input = "A", expectAccept = true),
            TestCase(id = "t2", input = "C", expectAccept = true)
        )
    )

    private fun straightPathBoard(level: LevelDefinition): Map<GridPoint, GridCell> {
        val x = level.entry.x
        return (1 until level.exit.y).associate { y ->
            GridPoint(x, y) to GridCell(TileType.BELT, Direction.SOUTH)
        }
    }

    @Test
    fun `shareCodec compact board round trip and bounds`() {
        val board = mapOf(
            GridPoint(1, 2) to GridCell(TileType.BELT, Direction.EAST),
            GridPoint(3, 4) to GridCell(TileType.BRANCH_CA, Direction.NORTH, mirrored = true)
        )
        val encoded = ShareCodec.encodeBoardCompact(board)
        val decoded = ShareCodec.decodeBoardCompact(encoded)
        assertEquals(board, decoded)

        // Entrée trop longue ignorée sans allocation excessive
        val oversized = "0,0,=,2,0;".repeat(ShareCodec.MAX_IMPORT_LENGTH)
        assertTrue(ShareCodec.decodeBoardCompact(oversized).isEmpty())

        // Nombre de cellules borné à MAX_IMPORTED_CELLS
        val manyCells = (0..300).joinToString(";") { i -> "${i % 15},${i / 15},=,2,0" }
        assertTrue(ShareCodec.decodeBoardCompact(manyCells).size <= ShareCodec.MAX_IMPORTED_CELLS)
    }

    @Test
    fun `boardEditController tap rotate undo redo and clear`() {
        val level = simpleFilterLevel()
        val state = MutableStateFlow(SimulatorUiState(level = level, selectedTool = TileType.BELT))
        val drafts = mutableListOf<Map<GridPoint, GridCell>>()
        val edit = BoardEditController(
            simState = state,
            onStopPlayback = {},
            onPersistDraft = { _, board -> drafts.add(board) }
        )

        val target = GridPoint(2, 2)
        // Placer puis pivoter sur la même case
        edit.onCellTap(target)
        val firstDir = state.value.board[target]?.direction
        assertEquals(TileType.BELT, state.value.board[target]?.type)
        assertTrue(state.value.canUndo)

        edit.onCellTap(target)
        assertEquals(firstDir?.turnRight(), state.value.board[target]?.direction)

        // Ports verrouillés non modifiables
        edit.onCellTap(level.entry)
        edit.onCellTap(level.exit)
        assertNull(state.value.board[level.entry])
        assertNull(state.value.board[level.exit])

        // Annuler / Rétablir
        edit.undo()
        assertEquals(firstDir, state.value.board[target]?.direction)
        assertTrue(state.value.canRedo)

        edit.redo()
        assertEquals(firstDir?.turnRight(), state.value.board[target]?.direction)

        // Effacer la grille
        edit.clearBoard()
        assertTrue(state.value.board.isEmpty())
        assertFalse(drafts.isEmpty())
    }

    @Test
    fun `boardEditController drag drop swap and delete off board`() {
        val level = simpleFilterLevel()
        val state = MutableStateFlow(SimulatorUiState(level = level, selectedTool = TileType.BELT))
        val edit = BoardEditController(
            simState = state,
            onStopPlayback = {},
            onPersistDraft = { _, _ -> }
        )

        val p1 = GridPoint(1, 1)
        val p2 = GridPoint(3, 1)
        edit.dropToolAt(TileType.WRITER_C, p1)
        edit.dropToolAt(TileType.WRITER_A, p2)
        assertEquals(TileType.WRITER_C, state.value.board[p1]?.type)
        assertEquals(TileType.WRITER_A, state.value.board[p2]?.type)

        // Échange entre deux cases occupées
        edit.moveCell(p1, p2)
        assertEquals(TileType.WRITER_A, state.value.board[p1]?.type)
        assertEquals(TileType.WRITER_C, state.value.board[p2]?.type)

        // Hors plateau : ignoré pour dropToolAt
        edit.dropToolAt(TileType.BELT, GridPoint(99, 99))
        assertEquals(2, state.value.board.size)

        // Relâcher hors plateau depuis une case supprime le composant
        edit.moveCell(p1, null)
        assertNull(state.value.board[p1])
        assertEquals(1, state.value.board.size)
    }

    @Test
    fun `boardEditController applyImportedBoard strips locked ports and undo stack is capped`() {
        val level = simpleFilterLevel()
        val state = MutableStateFlow(SimulatorUiState(level = level, selectedTool = TileType.BELT))
        val edit = BoardEditController(
            simState = state,
            onStopPlayback = {},
            onPersistDraft = { _, _ -> }
        )

        val clamped = edit.applyImportedBoard(
            mapOf(
                level.entry to GridCell(TileType.BELT, Direction.SOUTH),
                level.exit to GridCell(TileType.BELT, Direction.SOUTH),
                GridPoint(2, 2) to GridCell(TileType.BELT, Direction.SOUTH),
                GridPoint(12, 12) to GridCell(TileType.BELT, Direction.SOUTH)
            )
        )
        assertEquals(setOf(GridPoint(2, 2)), clamped.keys)

        // Empiler plus de MAX_UNDO_HISTORY opérations ne doit pas dépasser la limite
        repeat(BoardEditController.MAX_UNDO_HISTORY + 10) { i ->
            edit.dropToolAt(
                if (i % 2 == 0) TileType.WRITER_C else TileType.WRITER_G,
                GridPoint(1, 2)
            )
        }
        var undoCount = 0
        while (state.value.canUndo) {
            edit.undo()
            undoCount++
        }
        assertEquals(BoardEditController.MAX_UNDO_HISTORY, undoCount)
    }

    @Test
    fun `playbackController runs batch off caller thread and reports victory`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val level = simpleFilterLevel()
        val state = MutableStateFlow(
            SimulatorUiState(level = level, board = straightPathBoard(level))
        )
        var victoryCalled = false
        var savedParts = 0

        val playback = PlaybackController(
            scope = this,
            simState = state,
            onVictory = { _, _, parts, _ ->
                victoryCalled = true
                savedParts = parts
            },
            computeDispatcher = dispatcher
        )

        playback.runAllTests()
        // Avant que le dispatcher de calcul n'avance, le résultat n'est pas encore calculé
        assertTrue(state.value.isPlaying)
        assertNull(state.value.batchResult)

        advanceUntilIdle()

        assertTrue(victoryCalled)
        assertEquals(3, savedParts)
        assertFalse(state.value.isPlaying)
        assertTrue(state.value.showResultsSheet)
        assertEquals(true, state.value.batchResult?.allPassed)
    }

    @Test
    fun `playbackController stops at first failure and dismiss clears banner`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val level = simpleFilterLevel()
        // Plateau vide : le premier test échoue immédiatement
        val state = MutableStateFlow(SimulatorUiState(level = level, board = emptyMap()))
        var victoryCalled = false

        val playback = PlaybackController(
            scope = this,
            simState = state,
            onVictory = { _, _, _, _ -> victoryCalled = true },
            computeDispatcher = dispatcher
        )

        playback.runAllTests()
        advanceUntilIdle()

        assertFalse(victoryCalled)
        assertFalse(state.value.isPlaying)
        assertNotNull(state.value.failedCaseResult)
        assertEquals("t1", state.value.failedCaseResult?.testCase?.id)
        assertFalse(state.value.showResultsSheet)

        playback.dismissFailureBanner()
        assertNull(state.value.failedCaseResult)
        assertTrue(state.value.runDots.isEmpty())
    }

    @Test
    fun `editorController clamps test length and generates tests`() {
        val editorState = MutableStateFlow(EditorUiState())
        val controller = EditorController(editorState)

        controller.startNewLevel()
        val veryLongInput = "ACGT".repeat(12)
        controller.addTestCase(veryLongInput, expectAccept = true, expectedOutput = null)
        val added = editorState.value.tests.last()
        assertEquals(DnaSimulator.MAX_EDITOR_TEST_LENGTH, added.input.length)

        controller.autoGenerateTests()
        assertTrue(editorState.value.tests.size >= 6)
    }

    @Test
    fun `campaign packs contain unique level ids`() {
        val ids = CampaignLevels.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `trackVisuals propagates branch color through bridge writer junction and exit`() {
        val level = LevelDefinition(
            id = "conn_chain",
            title = "Chain",
            subtitle = "Test",
            description = "Test",
            width = 7,
            height = 7,
            entry = GridPoint(0, 0),
            exit = GridPoint(6, 2),
            mode = LevelMode.FILTER,
            allowedTools = TileType.entries.toSet(),
            tests = emptyList()
        )
        // BRANCH_CA (1,1) S -> firstDir (C, BioCyan) = EAST
        // (2,1) BELT E -> (3,1) BRIDGE -> (4,1) WRITER_G E -> (5,1) BRANCH_GT E -> (6,1) BELT S -> (6,2) EXIT
        val board = mapOf(
            GridPoint(1, 1) to GridCell(TileType.BRANCH_CA, Direction.SOUTH),
            GridPoint(2, 1) to GridCell(TileType.BELT, Direction.EAST),
            GridPoint(3, 1) to GridCell(TileType.BRIDGE, Direction.SOUTH),
            GridPoint(4, 1) to GridCell(TileType.WRITER_G, Direction.EAST),
            GridPoint(5, 1) to GridCell(TileType.BRANCH_GT, Direction.EAST),
            GridPoint(6, 1) to GridCell(TileType.BELT, Direction.SOUTH)
        )

        val visuals = computeTrackVisuals(level, board)

        assertEquals(BioCyan, visuals.outgoingColor(GridPoint(2, 1)))
        val bridge = visuals.bridgeVisual(GridPoint(3, 1))
        assertEquals(BioCyan, bridge.horizontalColor)
        assertEquals(Direction.EAST, bridge.horizontalFlowDir)
        assertEquals(TrackWhite, bridge.verticalColor)
        assertNull(bridge.verticalFlowDir)

        assertEquals(BioCyan, visuals.incomingColor(GridPoint(4, 1), Direction.WEST))
        assertEquals(BioCyan, visuals.outgoingColor(GridPoint(4, 1)))
        assertEquals(BioCyan, visuals.incomingColor(GridPoint(5, 1), Direction.WEST))
        // La sortie droite du trieur (BRANCH_GT) reste blanche
        assertEquals(TrackWhite, visuals.outgoingColor(GridPoint(5, 1)))
        assertEquals(TrackWhite, visuals.outgoingColor(GridPoint(6, 1)))
        assertEquals(TrackWhite, visuals.incomingColor(level.exit, Direction.NORTH))
    }

    @Test
    fun `trackVisuals keeps crossing bridge axis colors independent`() {
        val level = LevelDefinition(
            id = "conn_cross",
            title = "Cross",
            subtitle = "Test",
            description = "Test",
            width = 7,
            height = 7,
            entry = GridPoint(0, 0),
            exit = GridPoint(6, 6),
            mode = LevelMode.FILTER,
            allowedTools = TileType.entries.toSet(),
            tests = emptyList()
        )
        // (1,2) BRANCH_CA S -> EAST (BioCyan) into bridge (2,2)
        // (2,1) BRANCH_CA E -> turnRight (A, BioCoral) = SOUTH into bridge (2,2)
        val board = mapOf(
            GridPoint(1, 2) to GridCell(TileType.BRANCH_CA, Direction.SOUTH),
            GridPoint(2, 1) to GridCell(TileType.BRANCH_CA, Direction.EAST),
            GridPoint(2, 2) to GridCell(TileType.BRIDGE, Direction.SOUTH),
            GridPoint(3, 2) to GridCell(TileType.BELT, Direction.EAST),
            GridPoint(2, 3) to GridCell(TileType.BELT, Direction.SOUTH)
        )

        val visuals = computeTrackVisuals(level, board)
        val bridge = visuals.bridgeVisual(GridPoint(2, 2))
        assertEquals(BioCyan, bridge.horizontalColor)
        assertEquals(Direction.EAST, bridge.horizontalFlowDir)
        assertEquals(BioCoral, bridge.verticalColor)
        assertEquals(Direction.SOUTH, bridge.verticalFlowDir)

        assertEquals(BioCyan, visuals.outgoingColor(GridPoint(3, 2)))
        assertEquals(BioCoral, visuals.outgoingColor(GridPoint(2, 3)))
    }

    @Test
    fun `trackVisuals preserves incoming colors on multi-color merge and ignores idle bridge sides`() {
        val level = LevelDefinition(
            id = "conn_merge",
            title = "Merge",
            subtitle = "Test",
            description = "Test",
            width = 7,
            height = 7,
            entry = GridPoint(0, 0),
            exit = GridPoint(6, 6),
            mode = LevelMode.FILTER,
            allowedTools = TileType.entries.toSet(),
            tests = emptyList()
        )
        val board = mapOf(
            GridPoint(1, 2) to GridCell(TileType.BRANCH_CA, Direction.SOUTH),
            GridPoint(3, 2) to GridCell(TileType.BRANCH_CA, Direction.NORTH, mirrored = true),
            GridPoint(2, 2) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 4) to GridCell(TileType.BRIDGE, Direction.SOUTH),
            GridPoint(5, 4) to GridCell(TileType.BELT, Direction.EAST)
        )

        val visuals = computeTrackVisuals(level, board)
        assertEquals(BioCyan, visuals.incomingColor(GridPoint(2, 2), Direction.WEST))
        assertEquals(BioCoral, visuals.incomingColor(GridPoint(2, 2), Direction.EAST))
        assertEquals(TrackWhite, visuals.outgoingColor(GridPoint(2, 2)))

        // Un pont isolé sans flux entrant horizontal ne doit pas créer de connexion vers un tapis voisin
        assertTrue(findIncomingDirectionsFlat(GridPoint(5, 4), level, board).isEmpty())
    }

    @Test
    fun `trackVisuals keeps white wire white when a colored branch connects onto it`() {
        val level = LevelDefinition(
            id = "conn_white_entry",
            title = "WhiteEntry",
            subtitle = "Test",
            description = "Test",
            width = 7,
            height = 7,
            entry = GridPoint(2, 0),
            exit = GridPoint(2, 4),
            mode = LevelMode.FILTER,
            allowedTools = TileType.entries.toSet(),
            tests = emptyList()
        )
        // Fil blanc depuis l'entrée : (2,0) -> (2,1) -> (2,2) -> (2,3) -> (2,4)
        // Branche colorée connectée sur (2,1) depuis la droite : (4,1) BRANCH_CA N -> (3,1) BELT W -> (2,1)
        val board = mapOf(
            GridPoint(2, 1) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(2, 2) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(2, 3) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 1) to GridCell(TileType.BRANCH_CA, Direction.NORTH),
            GridPoint(3, 1) to GridCell(TileType.BELT, Direction.WEST)
        )

        val visuals = computeTrackVisuals(level, board)
        // La partie avant la connexion reste colorée
        assertEquals(BioCyan, visuals.outgoingColor(GridPoint(3, 1)))
        // Le fil blanc déjà connecté à l'entrée (y compris la case de connexion) reste entièrement blanc
        assertEquals(TrackWhite, visuals.incomingColor(GridPoint(2, 1), Direction.EAST))
        assertEquals(TrackWhite, visuals.incomingColor(GridPoint(2, 1), Direction.NORTH))
        assertEquals(TrackWhite, visuals.outgoingColor(GridPoint(2, 1)))
        assertEquals(TrackWhite, visuals.outgoingColor(GridPoint(2, 2)))
        assertEquals(TrackWhite, visuals.outgoingColor(GridPoint(2, 3)))
    }

    @Test
    fun `trackVisuals handles pure colored cycles and keeps sorter default exit white`() {
        val level = LevelDefinition(
            id = "conn_cycle",
            title = "Cycle",
            subtitle = "Test",
            description = "Test",
            width = 7,
            height = 7,
            entry = GridPoint(0, 0),
            exit = GridPoint(6, 6),
            mode = LevelMode.FILTER,
            allowedTools = TileType.entries.toSet(),
            tests = emptyList()
        )
        // Boucle pure colorée sans trieur : (1,2) BRANCH_GT S émet G (BioEmerald) vers (2,2) -> (2,3) -> (3,3) -> (3,2) -> (2,2)
        // Et un second trieur (1,5) dont la sortie par défaut doit rester blanche même alimenté en émeraude.
        val board = mapOf(
            GridPoint(1, 2) to GridCell(TileType.BRANCH_GT, Direction.SOUTH),
            GridPoint(2, 2) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(2, 3) to GridCell(TileType.BELT, Direction.EAST),
            GridPoint(3, 3) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(3, 2) to GridCell(TileType.BELT, Direction.WEST),
            GridPoint(1, 4) to GridCell(TileType.BRANCH_GT, Direction.SOUTH),
            GridPoint(1, 5) to GridCell(TileType.BELT, Direction.SOUTH)
        )

        val visuals = computeTrackVisuals(level, board)
        // La boucle colorée qui se referme sur (2,2) reste émeraude (pas de blanc sur le cycle pur)
        assertEquals(BioEmerald, visuals.outgoingColor(GridPoint(2, 2)))
        assertEquals(BioEmerald, visuals.outgoingColor(GridPoint(2, 3)))
        assertEquals(BioEmerald, visuals.outgoingColor(GridPoint(3, 3)))
        assertEquals(BioEmerald, visuals.outgoingColor(GridPoint(3, 2)))
        // La sortie droite du trieur reste blanche
        assertEquals(TrackWhite, visuals.outgoingColor(GridPoint(1, 4)))
        assertEquals(TrackWhite, visuals.outgoingColor(GridPoint(1, 5)))
    }

    @Test
    fun `every campaign level has between 1 and 3 non-blank progressive hints`() {
        val allLevels = CampaignLevels.allPacksLevels
        assertEquals(69, allLevels.size)

        val validIds = allLevels.map { it.id }.toSet()
        // Aucune clé orpheline dans LevelHints
        assertTrue(
            com.example.data.LevelHints.byLevelId.keys.all { it in validIds }
        )

        allLevels.forEach { level ->
            val hints = level.resolvedHints
            assertTrue(
                "Le niveau ${level.id} doit avoir entre 1 et 3 indices (trouvé ${hints.size})",
                hints.size in 1..LevelDefinition.MAX_HINTS
            )
            hints.forEach { h ->
                assertTrue("Indice vide dans ${level.id}", h.isNotBlank())
            }
        }
        assertTrue(CampaignLevels.sandboxLevel.resolvedHints.isEmpty())
    }

    @Test
    fun `resolvedHints falls back to legacy hint and caps at 3`() {
        val legacy = simpleFilterLevel().copy(hint = "Indice unique perso")
        assertEquals(listOf("Indice unique perso"), legacy.resolvedHints)

        val overflow = simpleFilterLevel().copy(
            hints = listOf("Un", "Deux", "Trois", "Quatre")
        )
        assertEquals(listOf("Un", "Deux", "Trois"), overflow.resolvedHints)
    }

    @Test
    fun `every campaign level has matching visual hints with valid graph edges`() {
        val allLevels = CampaignLevels.allPacksLevels
        val validIds = allLevels.map { it.id }.toSet()
        // Aucune clé orpheline dans VisualHints
        assertTrue(com.example.data.VisualHints.byLevelId.keys.all { it in validIds })

        allLevels.forEach { level ->
            val visuals = com.example.data.VisualHints.forLevel(level.id)
            assertEquals(
                "Le niveau ${level.id} doit avoir autant d'indices visuels que d'indices texte",
                level.resolvedHints.size,
                visuals.size
            )
            visuals.forEach { diagram ->
                when (diagram) {
                    is com.example.model.VisualHintDiagram.PatternStrip ->
                        assertTrue("Motif vide pour ${level.id}", diagram.rows.isNotEmpty())
                    is com.example.model.VisualHintDiagram.PipelineFlow -> {
                        assertTrue("Flux vide pour ${level.id}", diagram.steps.isNotEmpty())
                        diagram.loopFromIndex?.let { assertTrue(it in diagram.steps.indices) }
                        diagram.loopToIndex?.let { assertTrue(it in diagram.steps.indices) }
                    }
                    is com.example.model.VisualHintDiagram.StateGraph -> {
                        val nodeIds = diagram.nodes.map { it.id }.toSet()
                        assertEquals("IDs dupliqués dans ${level.id}", diagram.nodes.size, nodeIds.size)
                        diagram.edges.forEach { edge ->
                            assertTrue("Source invalide '${edge.from}' dans ${level.id}", edge.from in nodeIds)
                            assertTrue("Cible invalide '${edge.to}' dans ${level.id}", edge.to in nodeIds)
                        }
                    }
                }
            }
        }
    }
}
