package com.example

import com.example.data.CampaignLevels
import com.example.data.ClassicManufactoriaLevels
import com.example.engine.DnaSimulator
import com.example.engine.ShareCodec
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.SimulationOutcome
import com.example.model.TileType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DnaSimulatorTest {

    @Test
    fun level1_directBelt_passesAllTests() {
        val level = ClassicManufactoriaLevels.all[0] // Robotoast (7x7, entry 3,0 -> exit 3,6)
        val board = mapOf(
            GridPoint(3, 1) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 2) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 3) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 4) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 5) to GridCell(TileType.BELT, Direction.SOUTH)
        )
        val batch = DnaSimulator.runBatch(level, board)
        assertTrue("All level 1 tests should pass", batch.allPassed)
        assertEquals(5, batch.partCount)
    }

    @Test
    fun level2_startsWithC_passesAllTests() {
        val level = ClassicManufactoriaLevels.all[1] // Robocoffee (7x7, entry 3,0 -> exit 3,6)
        // Branch facing SOUTH: C goes left (EAST), A goes right (WEST), empty goes straight (SOUTH)
        val board = mapOf(
            GridPoint(3, 1) to GridCell(TileType.BRANCH_CA, Direction.SOUTH, mirrored = false),
            GridPoint(4, 1) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 2) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 3) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 4) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 5) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 6) to GridCell(TileType.BELT, Direction.WEST)
        )
        val batch = DnaSimulator.runBatch(level, board)
        assertTrue("All level 2 tests should pass, got: ${batch.results.filter { !it.passed }}", batch.allPassed)
    }

    @Test
    fun level3_onlyC_loopPassesAllTests() {
        val level = ClassicManufactoriaLevels.all[3] // Robofish (7x7, entry 3,0 -> exit 3,6)
        // Branch at (3,2) facing SOUTH: C turns EAST -> (4,2) NORTH -> (4,1) WEST -> (3,1) SOUTH -> back to (3,2)
        // Empty goes straight SOUTH to (3,3..3,5) -> OUT (3,6)
        // A turns WEST -> falls off!
        val board = mapOf(
            GridPoint(3, 1) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 2) to GridCell(TileType.BRANCH_CA, Direction.SOUTH, mirrored = false),
            GridPoint(4, 2) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(4, 1) to GridCell(TileType.BELT, Direction.WEST),
            GridPoint(3, 3) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 4) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 5) to GridCell(TileType.BELT, Direction.SOUTH)
        )
        val batch = DnaSimulator.runBatch(level, board)
        assertTrue("All level 3 tests should pass, got: ${batch.results.filter { !it.passed }}", batch.allPassed)
    }

    @Test
    fun infiniteLoop_isDetectedImmediately() {
        val level = ClassicManufactoriaLevels.all[0]
        val board = mapOf(
            GridPoint(2, 1) to GridCell(TileType.BELT, Direction.EAST),
            GridPoint(3, 1) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 2) to GridCell(TileType.BELT, Direction.WEST),
            GridPoint(2, 2) to GridCell(TileType.BELT, Direction.NORTH)
        )
        val result = DnaSimulator.simulate(level, board, "CA")
        assertEquals(SimulationOutcome.INFINITE_LOOP, result.outcome)
    }

    @Test
    fun shareCodec_compactBoardRoundTrip() {
        val board = mapOf(
            GridPoint(2, 1) to GridCell(TileType.BRANCH_CA, Direction.SOUTH, mirrored = true),
            GridPoint(3, 2) to GridCell(TileType.WRITER_G, Direction.EAST, mirrored = false),
            GridPoint(1, 3) to GridCell(TileType.BRIDGE, Direction.NORTH)
        )
        val encoded = ShareCodec.encodeBoardCompact(board)
        val decoded = ShareCodec.decodeBoardCompact(encoded)
        assertEquals(board, decoded)
    }

    @Test
    fun campaignLevels_have11UniqueOriginalLevelsAndHiddenTests() {
        assertEquals(11, CampaignLevels.all.size)
        CampaignLevels.all.forEach { level ->
            val visibleCount = level.tests.count { !it.isHidden }
            val hiddenCount = level.tests.count { it.isHidden }
            assertTrue("Level ${level.id} should have visible tests", visibleCount >= 4)
            assertTrue("Level ${level.id} should have >=15 hidden tests, got $hiddenCount", hiddenCount >= 15)
            val uniqueInputs = level.tests.map { it.input }.toSet()
            assertEquals("Level ${level.id} has duplicate test inputs", level.tests.size, uniqueInputs.size)
        }
    }

    @Test
    fun inferNodeDirection_followsSurroundingIncomingPaths() {
        val level = ClassicManufactoriaLevels.all[0] // 7x7

        // Belt below going NORTH -> junction placed above should face NORTH
        val northBoard = mapOf(GridPoint(3, 4) to GridCell(TileType.BELT, Direction.NORTH))
        assertEquals(
            Direction.NORTH,
            DnaSimulator.inferNodeDirection(GridPoint(3, 3), level, northBoard, Direction.SOUTH)
        )

        // Belt left going EAST -> junction placed to its right should face EAST
        val eastBoard = mapOf(GridPoint(2, 3) to GridCell(TileType.BELT, Direction.EAST))
        assertEquals(
            Direction.EAST,
            DnaSimulator.inferNodeDirection(GridPoint(3, 3), level, eastBoard, Direction.SOUTH)
        )

        // Belt right going WEST -> junction placed to its left should face WEST
        val westBoard = mapOf(GridPoint(4, 3) to GridCell(TileType.BELT, Direction.WEST))
        assertEquals(
            Direction.WEST,
            DnaSimulator.inferNodeDirection(GridPoint(3, 3), level, westBoard, Direction.SOUTH)
        )
    }

    @Test
    fun autoOrientAdjacentNodes_doesNotReorientBranchButOrientsWriter() {
        val level = ClassicManufactoriaLevels.all[0] // 7x7

        // Branch defaulted to SOUTH, then upward belt placed directly below -> must stay SOUTH
        val branchBoard = mutableMapOf(
            GridPoint(3, 3) to GridCell(TileType.BRANCH_CA, Direction.SOUTH),
            GridPoint(3, 4) to GridCell(TileType.BELT, Direction.NORTH)
        )
        DnaSimulator.autoOrientAdjacentNodes(branchBoard, level, GridPoint(3, 4), Direction.NORTH)
        assertEquals(Direction.SOUTH, branchBoard[GridPoint(3, 3)]?.direction)

        // Writer defaulted to SOUTH, then upward belt placed directly below -> flips to NORTH
        val writerBoard = mutableMapOf(
            GridPoint(3, 3) to GridCell(TileType.WRITER_C, Direction.SOUTH),
            GridPoint(3, 4) to GridCell(TileType.BELT, Direction.NORTH)
        )
        DnaSimulator.autoOrientAdjacentNodes(writerBoard, level, GridPoint(3, 4), Direction.NORTH)
        assertEquals(Direction.NORTH, writerBoard[GridPoint(3, 3)]?.direction)
    }

    @Test
    fun boardEditController_preservesBranchOrientationOnIncomingBeltAndSupportsMirror() {
        val level = ClassicManufactoriaLevels.all[1] // Robocoffee (7x7)
        val stateFlow = kotlinx.coroutines.flow.MutableStateFlow(
            com.example.ui.SimulatorUiState(level = level)
        )
        val controller = com.example.ui.BoardEditController(
            simState = stateFlow,
            onStopPlayback = {},
            onPersistDraft = { _, _ -> }
        )

        // Place BRANCH_CA facing EAST
        controller.selectTool(TileType.BRANCH_CA)
        controller.rotateTool() // SOUTH -> WEST
        controller.rotateTool() // WEST -> NORTH
        controller.rotateTool() // NORTH -> EAST
        val branchPt = GridPoint(3, 2)
        controller.onCellTap(branchPt)
        assertEquals(Direction.EAST, stateFlow.value.board[branchPt]?.direction)
        assertEquals(false, stateFlow.value.board[branchPt]?.mirrored)
        assertEquals(branchPt, stateFlow.value.selectedCell)

        // Drag belt from entry (3,0) -> (3,1) -> (3,2) into branch: branch must stay intact & EAST
        controller.selectTool(TileType.BELT)
        controller.onBeltDrag(GridPoint(3, 0), GridPoint(3, 1), Direction.SOUTH)
        controller.onBeltDrag(GridPoint(3, 1), branchPt, Direction.SOUTH)
        assertEquals(TileType.BRANCH_CA, stateFlow.value.board[branchPt]?.type)
        assertEquals(Direction.EAST, stateFlow.value.board[branchPt]?.direction)

        // Mirror placed branch via mirrorCell -> flips mirrored flag while keeping EAST direction
        controller.mirrorCell(branchPt)
        assertEquals(Direction.EAST, stateFlow.value.board[branchPt]?.direction)
        assertEquals(true, stateFlow.value.board[branchPt]?.mirrored)

        // Mirror mode tap toggles it back and undo restores previous mirrored state
        controller.toggleMirrorMode()
        assertTrue(stateFlow.value.isMirrorMode)
        controller.onCellTap(branchPt)
        assertEquals(false, stateFlow.value.board[branchPt]?.mirrored)
        controller.undo()
        assertEquals(true, stateFlow.value.board[branchPt]?.mirrored)
    }

    @Test
    fun allPacks_haveValidUniqueLevelsAndNoDuplicateRules() {
        val packs = CampaignLevels.packs
        assertEquals(5, packs.size)
        val allLevels = CampaignLevels.allPacksLevels
        assertEquals(69, allLevels.size)
        assertEquals(allLevels.size, allLevels.map { it.id }.toSet().size)
        assertEquals(allLevels.size, allLevels.map { it.description }.toSet().size)

        allLevels.forEach { level ->
            val visible = level.tests.count { !it.isHidden }
            val hidden = level.tests.count { it.isHidden }
            assertTrue("Level ${level.id} needs >=4 visible tests, got $visible", visible >= 4)
            assertTrue("Level ${level.id} needs >=15 hidden tests, got $hidden", hidden >= 15)
            val uniqueInputs = level.tests.map { it.input }.toSet()
            assertEquals("Level ${level.id} has duplicate test inputs", level.tests.size, uniqueInputs.size)
        }
    }

    @Test
    fun protein_dipeptideMK_passesAllTests() {
        val level = com.example.data.ProteinLevels.all.first { it.id == "pr_01_dipeptide" } // 7x7, entry 3,0 -> exit 3,6
        // BRANCH_CA at (3,2) facing SOUTH: C -> LEFT(EAST), A -> RIGHT(WEST), empty -> SOUTH to exit
        val board = mapOf(
            GridPoint(3, 1) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 2) to GridCell(TileType.BRANCH_CA, Direction.SOUTH, mirrored = false),
            GridPoint(4, 2) to GridCell(TileType.WRITER_M, Direction.NORTH),
            GridPoint(4, 1) to GridCell(TileType.BELT, Direction.WEST),
            GridPoint(2, 2) to GridCell(TileType.WRITER_K, Direction.NORTH),
            GridPoint(2, 1) to GridCell(TileType.BELT, Direction.EAST),
            GridPoint(3, 3) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 4) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(3, 5) to GridCell(TileType.BELT, Direction.SOUTH)
        )
        val batch = DnaSimulator.runBatch(level, board)
        assertTrue(
            "All pr_01_dipeptide tests should pass, failed: ${batch.results.filter { !it.passed }.map { "${it.testCase.input}: ${it.failureReasonFr}" }}",
            batch.allPassed
        )
    }

    @Test
    fun protein_signalMet_passesAllTests() {
        val level = com.example.data.ProteinLevels.all.first { it.id == "pr_02_signal_met" } // 9x9, entry 4,0 -> exit 4,8
        // (4,1) WRITER_M -> (4,2) BELT S -> (4,3) BRANCH_CA S (C->EAST->NORTH->WEST->(4,2), A->WEST->NORTH->EAST->(4,2))
        // Straight from (4,3) -> (4,4) BELT S -> (4,5) BRANCH_GT S:
        //   G -> EAST (5,5) WRITER_L N -> (5,4) BELT N -> (5,3) BELT N -> (5,2) BELT W -> (4,2)
        //   T -> WEST (3,5) WRITER_S N -> (3,4) BELT N -> (3,3) BELT N -> (3,2) BELT E -> (4,2)
        //   empty -> SOUTH (4,6..4,7) -> OUT (4,8)
        val board = mapOf(
            GridPoint(4, 1) to GridCell(TileType.WRITER_M, Direction.SOUTH),
            GridPoint(4, 2) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 3) to GridCell(TileType.BRANCH_CA, Direction.SOUTH, mirrored = false),
            GridPoint(5, 3) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(5, 2) to GridCell(TileType.BELT, Direction.WEST),
            GridPoint(3, 3) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(3, 2) to GridCell(TileType.BELT, Direction.EAST),
            GridPoint(4, 4) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 5) to GridCell(TileType.BRANCH_GT, Direction.SOUTH, mirrored = false),
            GridPoint(5, 5) to GridCell(TileType.WRITER_L, Direction.EAST),
            GridPoint(6, 5) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(6, 4) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(6, 3) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(6, 2) to GridCell(TileType.BELT, Direction.WEST),
            GridPoint(3, 5) to GridCell(TileType.WRITER_S, Direction.WEST),
            GridPoint(2, 5) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(2, 4) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(2, 3) to GridCell(TileType.BELT, Direction.NORTH),
            GridPoint(2, 2) to GridCell(TileType.BELT, Direction.EAST),
            GridPoint(4, 6) to GridCell(TileType.BELT, Direction.SOUTH),
            GridPoint(4, 7) to GridCell(TileType.BELT, Direction.SOUTH)
        )
        val batch = DnaSimulator.runBatch(level, board)
        assertTrue(
            "All pr_02_signal_met tests should pass, failed: ${batch.results.filter { !it.passed }.map { "${it.testCase.input}: ${it.failureReasonFr}" }}",
            batch.allPassed
        )
    }

    @Test
    fun protein_disulfideAndWriterShortCodesAreUnique() {
        val codes = TileType.entries.map { it.shortCode }
        assertEquals("TileType shortCodes must be unique", codes.size, codes.toSet().size)
        val board = mapOf(
            GridPoint(1, 1) to GridCell(TileType.WRITER_M, Direction.SOUTH),
            GridPoint(2, 2) to GridCell(TileType.WRITER_K, Direction.EAST),
            GridPoint(3, 3) to GridCell(TileType.WRITER_Z, Direction.NORTH)
        )
        assertEquals(board, ShareCodec.decodeBoardCompact(ShareCodec.encodeBoardCompact(board)))
    }
}
