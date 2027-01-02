package com.example.ui

import com.example.engine.DnaSimulator
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.Nucleotide
import com.example.model.ProteinElement
import com.example.model.TestCase
import com.example.model.TileType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Contrôleur dédié à l'éditeur de niveaux personnalisés (dimensions, ports IN/OUT, outils, mode protéine et cas de test).
 */
class EditorController(
    private val editorState: MutableStateFlow<EditorUiState>
) {
    fun startNewLevel() {
        editorState.value = EditorUiState()
    }

    fun loadLevel(level: LevelDefinition) {
        editorState.value = EditorUiState(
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

    fun updateTitle(v: String) = editorState.update { it.copy(title = v.take(40), feedbackMessage = null) }
    fun updateDescription(v: String) = editorState.update { it.copy(description = v.take(240), feedbackMessage = null) }
    fun updateHint(v: String) = editorState.update { it.copy(hint = v.take(180), feedbackMessage = null) }

    fun updateMode(mode: LevelMode) {
        editorState.update { s ->
            val nextTools = if (mode == LevelMode.PROTEIN && s.allowedTools.none { it.isProteinWriter }) {
                s.allowedTools + TileType.proteinWriterTools
            } else {
                s.allowedTools
            }
            val nextTests = when (mode) {
                LevelMode.FILTER -> s.tests.map { it.copy(expectedOutput = null) }
                LevelMode.TRANSFORM -> s.tests.map { tc ->
                    val cleanedOut = tc.expectedOutput?.let { Nucleotide.parseTape(it) }.orEmpty()
                    tc.copy(expectedOutput = cleanedOut)
                }
                LevelMode.PROTEIN -> s.tests.map { tc ->
                    val cleanedOut = tc.expectedOutput?.let { ProteinElement.parseChain(it) }.orEmpty()
                    tc.copy(expectedOutput = cleanedOut)
                }
            }
            s.copy(
                mode = mode,
                allowedTools = nextTools,
                tests = nextTests,
                feedbackMessage = null
            )
        }
    }

    fun setMovingPort(port: String) = editorState.update { it.copy(movingPort = port) }

    fun resizeGrid(deltaW: Int, deltaH: Int) {
        editorState.update { s ->
            val nw = (s.width + deltaW).coerceIn(5, 15)
            val nh = (s.height + deltaH).coerceIn(5, 15)
            val newEntry = GridPoint(s.entry.x.coerceIn(0, nw - 1), 0)
            val newExit = GridPoint(s.exit.x.coerceIn(0, nw - 1), nh - 1)
            s.copy(width = nw, height = nh, entry = newEntry, exit = newExit, feedbackMessage = null)
        }
    }

    fun onPortCellTap(pt: GridPoint) {
        editorState.update { s ->
            val isBorder = pt.x == 0 || pt.x == s.width - 1 || pt.y == 0 || pt.y == s.height - 1
            if (!isBorder) return@update s
            if (s.movingPort == "IN" && pt != s.exit) s.copy(entry = pt)
            else if (s.movingPort == "OUT" && pt != s.entry) s.copy(exit = pt)
            else s
        }
    }

    fun toggleTool(tool: TileType) {
        if (tool == TileType.EMPTY || tool == TileType.BELT) return
        editorState.update { s ->
            val set = s.allowedTools.toMutableSet()
            if (tool in set) set.remove(tool) else set.add(tool)
            s.copy(allowedTools = set)
        }
    }

    fun addTestCase(input: String, expectAccept: Boolean, expectedOutput: String?) {
        val currentMode = editorState.value.mode
        val cleanInput = Nucleotide.parseTape(input).take(DnaSimulator.MAX_EDITOR_TEST_LENGTH)
        val cleanExpected = when (currentMode) {
            LevelMode.FILTER -> null
            LevelMode.TRANSFORM -> expectedOutput?.let {
                Nucleotide.parseTape(it).take(DnaSimulator.MAX_EDITOR_TEST_LENGTH)
            }.orEmpty()
            LevelMode.PROTEIN -> expectedOutput?.let {
                ProteinElement.parseChain(it).take(DnaSimulator.MAX_EDITOR_TEST_LENGTH)
            }.orEmpty()
        }
        val tc = TestCase(
            id = "utc_${UUID.randomUUID().toString().take(6)}",
            input = cleanInput,
            expectAccept = if (currentMode == LevelMode.TRANSFORM || currentMode == LevelMode.PROTEIN) {
                expectAccept
            } else {
                expectAccept
            },
            expectedOutput = if (expectAccept) cleanExpected else null
        )
        editorState.update { it.copy(tests = it.tests + tc, feedbackMessage = null) }
    }

    fun removeTestCase(id: String) {
        editorState.update { s ->
            s.copy(tests = s.tests.filterNot { it.id == id })
        }
    }

    fun autoGenerateTests() {
        val s = editorState.value
        val useGT = TileType.BRANCH_GT in s.allowedTools ||
            TileType.WRITER_G in s.allowedTools ||
            TileType.WRITER_T in s.allowedTools
        val alphabet = if (useGT) "CAGT" else "CA"
        val enabledProteins = s.allowedTools
            .mapNotNull { it.proteinElement }
            .ifEmpty { listOf(ProteinElement.M, ProteinElement.K, ProteinElement.L, ProteinElement.S) }

        val generated = listOf("", "C", "A", "CA", "CAA", "AC").mapIndexed { idx, base ->
            val randInput = if (idx < 4) base else (1..(3 + idx % 3)).map { alphabet.random() }.joinToString("")
            when (s.mode) {
                LevelMode.FILTER -> TestCase(
                    id = "auto_${UUID.randomUUID().toString().take(6)}",
                    input = randInput,
                    expectAccept = idx % 2 == 0,
                    expectedOutput = null
                )
                LevelMode.TRANSFORM -> TestCase(
                    id = "auto_${UUID.randomUUID().toString().take(6)}",
                    input = randInput,
                    expectAccept = true,
                    expectedOutput = randInput
                )
                LevelMode.PROTEIN -> {
                    val protOut = if (randInput.isEmpty()) "" else {
                        randInput.map { ch ->
                            val slot = when (ch) {
                                'C' -> 0
                                'A' -> 1
                                'G' -> 2
                                else -> 3
                            }
                            enabledProteins[slot % enabledProteins.size].code
                        }.joinToString("")
                    }
                    TestCase(
                        id = "auto_${UUID.randomUUID().toString().take(6)}",
                        input = randInput,
                        expectAccept = true,
                        expectedOutput = protOut
                    )
                }
            }
        }
        editorState.update { it.copy(tests = generated, feedbackMessage = "6 tests générés automatiquement.") }
    }
}
