package com.example.engine

import com.example.model.BatchRunResult
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.Nucleotide
import com.example.model.ProteinElement
import com.example.model.SimulationOutcome
import com.example.model.SimulationResult
import com.example.model.SimulationStep
import com.example.model.StepEventType
import com.example.model.TestCase
import com.example.model.TestCaseResult
import com.example.model.TileType

/**
 * Deterministic Manufactoria-compatible Turing-machine simulator themed around DNA strands.
 */
object DnaSimulator {
    private const val MAX_STEPS = 25000
    private const val MAX_TAPE_LENGTH = 64

    /**
     * Longueur maximale d'un brin de test saisi manuellement dans le simulateur
     * (dimensionnée pour tenir lisiblement dans le ruban 5' → 3' sur mobile).
     */
    const val MAX_CUSTOM_INPUT_LENGTH = 18

    /**
     * Longueur maximale d'un cas de test créé dans l'éditeur de niveaux personnalisés.
     */
    const val MAX_EDITOR_TEST_LENGTH = 16

    fun entryDirectionFor(entry: GridPoint, width: Int, height: Int): Direction = when {
        entry.y == 0 -> Direction.SOUTH
        entry.y == height - 1 -> Direction.NORTH
        entry.x == 0 -> Direction.EAST
        entry.x == width - 1 -> Direction.WEST
        else -> Direction.SOUTH
    }

    fun branchFirstDirection(cell: GridCell): Direction =
        if (cell.mirrored) cell.direction.turnRight() else cell.direction.turnLeft()

    fun branchSecondDirection(cell: GridCell): Direction =
        if (cell.mirrored) cell.direction.turnLeft() else cell.direction.turnRight()

    fun countPlacedParts(board: Map<GridPoint, GridCell>, entry: GridPoint, exit: GridPoint): Int =
        board.count { (pt, cell) ->
            pt != entry && pt != exit && cell.type != TileType.EMPTY
        }

    fun isAutoOrientableNode(type: TileType): Boolean =
        type.isWriter

    fun isPreservedNodeOnBeltDrag(type: TileType): Boolean =
        type.isBranch || type.isWriter || type == TileType.BRIDGE

    fun incomingFlowDirections(
        pt: GridPoint,
        level: LevelDefinition,
        board: Map<GridPoint, GridCell>,
        ignoreNeighbor: GridPoint? = null
    ): List<Direction> {
        val result = mutableListOf<Direction>()
        for (side in Direction.entries) {
            val travelDir = side.opposite()
            var neighbor = GridPoint(pt.x + side.dx, pt.y + side.dy)
            if (neighbor == ignoreNeighbor) continue

            // Trace straight through any bridges along this axis so unrelated crossings don't trigger.
            while (neighbor.x in 0 until level.width && neighbor.y in 0 until level.height &&
                board[neighbor]?.type == TileType.BRIDGE
            ) {
                neighbor = GridPoint(neighbor.x + side.dx, neighbor.y + side.dy)
                if (neighbor == ignoreNeighbor) break
            }
            if (neighbor == ignoreNeighbor) continue

            if (neighbor == level.entry &&
                entryDirectionFor(level.entry, level.width, level.height) == travelDir
            ) {
                result.add(travelDir)
                continue
            }
            val nc = board[neighbor] ?: continue
            when (nc.type) {
                TileType.BRANCH_CA, TileType.BRANCH_GT, TileType.BRANCH_XU -> {
                    if (nc.direction == travelDir ||
                        branchFirstDirection(nc) == travelDir ||
                        branchSecondDirection(nc) == travelDir
                    ) {
                        result.add(travelDir)
                    }
                }
                TileType.BRIDGE, TileType.EMPTY -> Unit
                else -> {
                    if (nc.type == TileType.BELT || nc.type.isWriter) {
                        if (nc.direction == travelDir) result.add(travelDir)
                    }
                }
            }
        }
        return result
    }

    fun outgoingFlowDirections(
        pt: GridPoint,
        level: LevelDefinition,
        board: Map<GridPoint, GridCell>
    ): List<Direction> {
        val result = mutableListOf<Direction>()
        for (dir in Direction.entries) {
            val neighbor = GridPoint(pt.x + dir.dx, pt.y + dir.dy)
            if (neighbor == level.exit) {
                result.add(dir)
                continue
            }
            val nc = board[neighbor] ?: continue
            when {
                nc.type == TileType.BELT || nc.type.isWriter || nc.type.isBranch -> {
                    if (nc.direction == dir) result.add(dir)
                }
                nc.type == TileType.BRIDGE -> {
                    val beyond = GridPoint(neighbor.x + dir.dx, neighbor.y + dir.dy)
                    if (beyond == level.exit || (board[beyond]?.type ?: TileType.EMPTY) != TileType.EMPTY) {
                        result.add(dir)
                    }
                }
                else -> Unit
            }
        }
        return result
    }

    /**
     * Infers the natural flow direction for a newly placed junction or writer from surrounding tracks.
     */
    fun inferNodeDirection(
        pt: GridPoint,
        level: LevelDefinition,
        board: Map<GridPoint, GridCell>,
        fallback: Direction
    ): Direction {
        val incoming = incomingFlowDirections(pt, level, board)
        val outgoing = outgoingFlowDirections(pt, level, board)
        if (incoming.size == 1) return incoming.first()
        if (incoming.size > 1) {
            val alignedWithOut = incoming.firstOrNull { it in outgoing }
            if (alignedWithOut != null) return alignedWithOut
            if (fallback in incoming) return fallback
            return incoming.first()
        }
        if (outgoing.size == 1) return outgoing.first()
        if (outgoing.isNotEmpty()) {
            return if (fallback in outgoing) fallback else outgoing.first()
        }
        return fallback
    }

    /**
     * Orients a downstream junction/writer immediately ahead of [sourcePt] along [sourceDir]
     * when it has no other incoming track or currently collides head-on with [sourceDir].
     */
    fun autoOrientAdjacentNodes(
        board: MutableMap<GridPoint, GridCell>,
        level: LevelDefinition,
        sourcePt: GridPoint,
        sourceDir: Direction
    ) {
        var target = GridPoint(sourcePt.x + sourceDir.dx, sourcePt.y + sourceDir.dy)
        while (target.x in 0 until level.width && target.y in 0 until level.height &&
            board[target]?.type == TileType.BRIDGE
        ) {
            target = GridPoint(target.x + sourceDir.dx, target.y + sourceDir.dy)
        }
        if (target == level.entry || target == level.exit) return
        val targetCell = board[target] ?: return
        if (!isAutoOrientableNode(targetCell.type)) return
        if (targetCell.direction == sourceDir) return

        val otherIncoming = incomingFlowDirections(target, level, board, ignoreNeighbor = sourcePt)
        val isHeadOnCollision = targetCell.direction == sourceDir.opposite() &&
            targetCell.direction !in otherIncoming
        if (otherIncoming.isEmpty() || isHeadOnCollision) {
            board[target] = targetCell.copy(direction = sourceDir)
        }
    }

    fun simulate(
        level: LevelDefinition,
        board: Map<GridPoint, GridCell>,
        rawInput: String,
        recordTrace: Boolean = true
    ): SimulationResult {
        val input = Nucleotide.parseTape(rawInput)
        var tape = input
        var protein = ""
        var x = level.entry.x
        var y = level.entry.y
        var dir = entryDirectionFor(level.entry, level.width, level.height)
        val steps = if (recordTrace) ArrayList<SimulationStep>(64) else ArrayList(0)

        if (recordTrace) {
            steps.add(SimulationStep(0, x, y, dir, tape, StepEventType.START, proteinTape = protein))
        }

        // Advance off the locked entry pad into the microfluidic grid.
        x += dir.dx
        y += dir.dy

        val visited = HashSet<String>()
        var stepCounter = 0

        while (stepCounter < MAX_STEPS) {
            stepCounter++

            // Check exit first (accepts from any direction).
            if (x == level.exit.x && y == level.exit.y) {
                if (recordTrace) {
                    steps.add(SimulationStep(stepCounter, x, y, dir, tape, StepEventType.REACH_EXIT, proteinTape = protein))
                }
                return SimulationResult(input, tape, SimulationOutcome.ACCEPTED, steps, stepCounter, finalProtein = protein)
            }

            // Out of bounds -> discarded / rejected.
            if (x !in 0 until level.width || y !in 0 until level.height) {
                if (recordTrace) {
                    steps.add(SimulationStep(stepCounter, x, y, dir, tape, StepEventType.FALL_OFF, proteinTape = protein))
                }
                return SimulationResult(input, tape, SimulationOutcome.REJECTED, steps, stepCounter, finalProtein = protein)
            }

            val cell = board[GridPoint(x, y)]
            if (cell == null || cell.type == TileType.EMPTY) {
                if (recordTrace) {
                    steps.add(SimulationStep(stepCounter, x, y, dir, tape, StepEventType.FALL_OFF, proteinTape = protein))
                }
                return SimulationResult(input, tape, SimulationOutcome.REJECTED, steps, stepCounter, finalProtein = protein)
            }

            val stateKey = "$x,$y,${dir.ordinal},$tape|$protein"
            if (!visited.add(stateKey)) {
                if (recordTrace) {
                    steps.add(SimulationStep(stepCounter, x, y, dir, tape, StepEventType.LOOP_DETECTED, proteinTape = protein))
                }
                return SimulationResult(input, tape, SimulationOutcome.INFINITE_LOOP, steps, stepCounter, finalProtein = protein)
            }

            var eventType = StepEventType.MOVE
            var affectedBase: Nucleotide? = null
            var affectedProtein: ProteinElement? = null
            var nextDir = dir

            when (cell.type) {
                TileType.EMPTY -> {
                    if (recordTrace) {
                        steps.add(SimulationStep(stepCounter, x, y, dir, tape, StepEventType.FALL_OFF, proteinTape = protein))
                    }
                    return SimulationResult(input, tape, SimulationOutcome.REJECTED, steps, stepCounter, finalProtein = protein)
                }

                TileType.BELT -> {
                    nextDir = cell.direction
                    eventType = StepEventType.MOVE
                }

                TileType.BRIDGE -> {
                    // Preserves incoming velocity orthogonally so belts can cross cleanly.
                    nextDir = dir
                    eventType = StepEventType.MOVE
                }

                TileType.BRANCH_CA -> {
                    val head = tape.firstOrNull()?.let { Nucleotide.fromChar(it) }
                    when (head) {
                        Nucleotide.C -> {
                            tape = tape.drop(1)
                            nextDir = branchFirstDirection(cell)
                            eventType = StepEventType.BRANCH_MATCH_FIRST
                            affectedBase = Nucleotide.C
                        }

                        Nucleotide.A -> {
                            tape = tape.drop(1)
                            nextDir = branchSecondDirection(cell)
                            eventType = StepEventType.BRANCH_MATCH_SECOND
                            affectedBase = Nucleotide.A
                        }

                        else -> {
                            nextDir = cell.direction
                            eventType = StepEventType.BRANCH_DEFAULT
                        }
                    }
                }

                TileType.BRANCH_GT -> {
                    val head = tape.firstOrNull()?.let { Nucleotide.fromChar(it) }
                    when (head) {
                        Nucleotide.G -> {
                            tape = tape.drop(1)
                            nextDir = branchFirstDirection(cell)
                            eventType = StepEventType.BRANCH_MATCH_FIRST
                            affectedBase = Nucleotide.G
                        }

                        Nucleotide.T -> {
                            tape = tape.drop(1)
                            nextDir = branchSecondDirection(cell)
                            eventType = StepEventType.BRANCH_MATCH_SECOND
                            affectedBase = Nucleotide.T
                        }

                        else -> {
                            nextDir = cell.direction
                            eventType = StepEventType.BRANCH_DEFAULT
                        }
                    }
                }

                TileType.BRANCH_XU -> {
                    val head = tape.firstOrNull()?.let { Nucleotide.fromChar(it) }
                    when (head) {
                        Nucleotide.X -> {
                            tape = tape.drop(1)
                            nextDir = branchFirstDirection(cell)
                            eventType = StepEventType.BRANCH_MATCH_FIRST
                            affectedBase = Nucleotide.X
                        }

                        Nucleotide.U -> {
                            tape = tape.drop(1)
                            nextDir = branchSecondDirection(cell)
                            eventType = StepEventType.BRANCH_MATCH_SECOND
                            affectedBase = Nucleotide.U
                        }

                        else -> {
                            nextDir = cell.direction
                            eventType = StepEventType.BRANCH_DEFAULT
                        }
                    }
                }

                TileType.WRITER_C -> {
                    if (tape.length < MAX_TAPE_LENGTH) tape += 'C'
                    nextDir = cell.direction
                    eventType = StepEventType.WRITE_BASE
                    affectedBase = Nucleotide.C
                }

                TileType.WRITER_A -> {
                    if (tape.length < MAX_TAPE_LENGTH) tape += 'A'
                    nextDir = cell.direction
                    eventType = StepEventType.WRITE_BASE
                    affectedBase = Nucleotide.A
                }

                TileType.WRITER_G -> {
                    if (tape.length < MAX_TAPE_LENGTH) tape += 'G'
                    nextDir = cell.direction
                    eventType = StepEventType.WRITE_BASE
                    affectedBase = Nucleotide.G
                }

                TileType.WRITER_T -> {
                    if (tape.length < MAX_TAPE_LENGTH) tape += 'T'
                    nextDir = cell.direction
                    eventType = StepEventType.WRITE_BASE
                    affectedBase = Nucleotide.T
                }

                TileType.WRITER_X -> {
                    if (tape.length < MAX_TAPE_LENGTH) tape += 'X'
                    nextDir = cell.direction
                    eventType = StepEventType.WRITE_BASE
                    affectedBase = Nucleotide.X
                }

                TileType.WRITER_U -> {
                    if (tape.length < MAX_TAPE_LENGTH) tape += 'U'
                    nextDir = cell.direction
                    eventType = StepEventType.WRITE_BASE
                    affectedBase = Nucleotide.U
                }

                TileType.WRITER_M, TileType.WRITER_L, TileType.WRITER_S,
                TileType.WRITER_K, TileType.WRITER_P, TileType.WRITER_W,
                TileType.WRITER_F, TileType.WRITER_H, TileType.WRITER_Z -> {
                    val element = cell.type.proteinElement
                    if (element != null) {
                        if (protein.length < MAX_TAPE_LENGTH) protein += element.code
                        eventType = StepEventType.WRITE_PROTEIN
                        affectedProtein = element
                    }
                    nextDir = cell.direction
                }
            }

            if (recordTrace) {
                steps.add(
                    SimulationStep(
                        stepIndex = stepCounter,
                        x = x,
                        y = y,
                        direction = nextDir,
                        tape = tape,
                        eventType = eventType,
                        affectedBase = affectedBase,
                        proteinTape = protein,
                        affectedProtein = affectedProtein
                    )
                )
            }

            dir = nextDir
            x += dir.dx
            y += dir.dy
        }

        if (recordTrace) {
            steps.add(SimulationStep(stepCounter, x, y, dir, tape, StepEventType.STEP_LIMIT, proteinTape = protein))
        }
        return SimulationResult(input, tape, SimulationOutcome.MAX_STEPS, steps, stepCounter, finalProtein = protein)
    }

    fun evaluateTestCase(
        level: LevelDefinition,
        board: Map<GridPoint, GridCell>,
        testCase: TestCase
    ): TestCaseResult {
        val sim = simulate(level, board, testCase.input, recordTrace = false)

        if (sim.outcome == SimulationOutcome.INFINITE_LOOP) {
            return TestCaseResult(testCase, sim, passed = false, failureReasonFr = "Boucle infinie détectée")
        }
        if (sim.outcome == SimulationOutcome.MAX_STEPS) {
            return TestCaseResult(testCase, sim, passed = false, failureReasonFr = "Limite de cycles atteinte")
        }

        return when (level.mode) {
            LevelMode.FILTER -> {
                val accepted = sim.outcome == SimulationOutcome.ACCEPTED
                val passed = accepted == testCase.expectAccept
                val reason = if (passed) null else {
                    if (testCase.expectAccept) "Attendu : Accepté • Obtenu : Rejeté"
                    else "Attendu : Rejeté • Obtenu : Accepté"
                }
                TestCaseResult(testCase, sim, passed, reason)
            }

            LevelMode.TRANSFORM -> {
                if (!testCase.expectAccept) {
                    val passed = sim.outcome == SimulationOutcome.REJECTED
                    val reason = if (passed) null else "Attendu : Rejeté • Obtenu : Accepté"
                    TestCaseResult(testCase, sim, passed, reason)
                } else {
                    val expected = Nucleotide.parseTape(testCase.expectedOutput.orEmpty())
                    val passed = sim.outcome == SimulationOutcome.ACCEPTED && sim.finalTape == expected
                    val reason = when {
                        passed -> null
                        sim.outcome != SimulationOutcome.ACCEPTED -> "Brin rejeté avant la sortie"
                        else -> "Sortie ${formatTape(sim.finalTape)} ≠ attendu ${formatTape(expected)}"
                    }
                    TestCaseResult(testCase, sim, passed, reason)
                }
            }

            LevelMode.PROTEIN -> {
                if (!testCase.expectAccept) {
                    val passed = sim.outcome == SimulationOutcome.REJECTED
                    val reason = if (passed) null else "Attendu : Rejeté • Obtenu : Accepté"
                    TestCaseResult(testCase, sim, passed, reason)
                } else {
                    val expected = ProteinElement.parseChain(testCase.expectedOutput.orEmpty())
                    val passed = sim.outcome == SimulationOutcome.ACCEPTED && sim.finalProtein == expected
                    val reason = when {
                        passed -> null
                        sim.outcome != SimulationOutcome.ACCEPTED -> "Brin rejeté avant la sortie"
                        else -> "Protéine ${formatTape(sim.finalProtein)} ≠ attendu ${formatTape(expected)}"
                    }
                    TestCaseResult(testCase, sim, passed, reason)
                }
            }
        }
    }

    fun runBatch(level: LevelDefinition, board: Map<GridPoint, GridCell>): BatchRunResult {
        val results = level.tests.map { evaluateTestCase(level, board, it) }
        val passedCount = results.count { it.passed }
        val totalSteps = results.sumOf { it.simulation.stepCount }
        val avgSteps = if (results.isEmpty()) 0 else totalSteps / results.size
        return BatchRunResult(
            results = results,
            allPassed = results.isNotEmpty() && passedCount == results.size,
            passedCount = passedCount,
            totalCount = results.size,
            partCount = countPlacedParts(board, level.entry, level.exit),
            totalSteps = totalSteps,
            averageSteps = avgSteps
        )
    }

    fun formatTape(tape: String): String = if (tape.isEmpty()) "∅" else tape
}
