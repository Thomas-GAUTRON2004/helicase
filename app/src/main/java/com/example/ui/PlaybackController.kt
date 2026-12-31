package com.example.ui

import com.example.engine.DnaSimulator
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.SimulationOutcome
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Contrôleur dédié à l'exécution de la simulation et aux animations pas à pas.
 * Tous les calculs CPU (`runBatch` et `simulate`) sont déportés sur [computeDispatcher]
 * (`Dispatchers.Default` par défaut) afin de ne jamais bloquer le thread principal.
 */
class PlaybackController(
    private val scope: CoroutineScope,
    private val simState: MutableStateFlow<SimulatorUiState>,
    private val onVictory: (levelId: String, board: Map<GridPoint, GridCell>, partCount: Int, avgSteps: Int) -> Unit,
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    private var playbackJob: Job? = null

    fun playSingleTrace(input: String? = null) {
        stopPlayback()
        val state = simState.value
        val tapeInput = input ?: state.customTestInput

        simState.update {
            it.copy(
                customTestInput = tapeInput,
                activeTrace = null,
                activeStepIndex = -1,
                stepProgress = 1f,
                isPlaying = true,
                isBatchAnimating = false,
                showResultsSheet = false,
                failedCaseResult = null,
                isRunTapeMasked = false,
                statusBanner = null,
                runCurrentIndex = 1,
                runTotalCount = 1,
                runDots = listOf(null),
                runBanner = if (tapeInput.isEmpty()) "vide" else tapeInput
            )
        }

        playbackJob = scope.launch {
            val result = withContext(computeDispatcher) {
                DnaSimulator.simulate(state.level, state.board, tapeInput, recordTrace = true)
            }
            simState.update {
                it.copy(
                    activeTrace = result,
                    activeStepIndex = 0,
                    stepProgress = 1f
                )
            }

            val totalSteps = result.steps.size
            for (idx in 1 until totalSteps) {
                val frameDelay = simState.value.speed.stepDelayMs
                val subFrames = if (frameDelay >= 240L) 10 else if (frameDelay >= 100L) 6 else 3
                val slice = (frameDelay / subFrames).coerceAtLeast(10L)
                simState.update { it.copy(activeStepIndex = idx, stepProgress = 0f) }
                for (f in 1..subFrames) {
                    delay(slice)
                    simState.update { it.copy(stepProgress = f / subFrames.toFloat()) }
                }
            }

            val accepted = result.outcome == SimulationOutcome.ACCEPTED
            val banner = "${result.outcome.labelFr} • Sortie : ${DnaSimulator.formatTape(result.finalTape)} (${result.stepCount} cycles)"
            simState.update {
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
        val state = simState.value
        if (state.isPlaying) {
            stopPlayback()
            return
        }
        val existingTrace = state.activeTrace
        if (existingTrace != null) {
            val nextIndex = (state.activeStepIndex + 1).coerceAtMost(existingTrace.steps.lastIndex)
            val reachedEnd = nextIndex == existingTrace.steps.lastIndex
            val banner = if (reachedEnd) {
                "${existingTrace.outcome.labelFr} • Sortie : ${DnaSimulator.formatTape(existingTrace.finalTape)} (${existingTrace.stepCount} cycles)"
            } else null
            simState.update {
                it.copy(
                    activeStepIndex = nextIndex,
                    stepProgress = 1f,
                    statusBanner = banner
                )
            }
        } else {
            playbackJob = scope.launch {
                val trace = withContext(computeDispatcher) {
                    DnaSimulator.simulate(state.level, state.board, state.customTestInput, recordTrace = true)
                }
                val reachedEnd = trace.steps.lastIndex == 0
                val banner = if (reachedEnd) {
                    "${trace.outcome.labelFr} • Sortie : ${DnaSimulator.formatTape(trace.finalTape)} (${trace.stepCount} cycles)"
                } else null
                simState.update {
                    it.copy(
                        activeTrace = trace,
                        activeStepIndex = 0,
                        stepProgress = 1f,
                        statusBanner = banner
                    )
                }
            }
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        simState.update {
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
        simState.update {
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
        val state = simState.value
        val failed = state.failedCaseResult ?: return
        playbackJob?.cancel()

        simState.update {
            it.copy(
                activeTrace = null,
                activeStepIndex = -1,
                stepProgress = 1f,
                isPlaying = true,
                isBatchAnimating = false,
                isRunTapeMasked = failed.testCase.isHidden,
                runBanner = if (failed.testCase.isHidden) "••••" else if (failed.testCase.input.isEmpty()) "vide" else failed.testCase.input
            )
        }

        playbackJob = scope.launch {
            val trace = withContext(computeDispatcher) {
                DnaSimulator.simulate(state.level, state.board, failed.testCase.input, recordTrace = true)
            }
            simState.update { it.copy(activeTrace = trace, activeStepIndex = 0, stepProgress = 1f) }
            for (sIdx in 1 until trace.steps.size) {
                val baseDelay = simState.value.speed.stepDelayMs.coerceAtLeast(50L)
                val subFrames = if (baseDelay >= 200L) 10 else if (baseDelay >= 100L) 6 else 3
                val slice = (baseDelay / subFrames).coerceAtLeast(10L)
                simState.update { it.copy(activeStepIndex = sIdx, stepProgress = 0f) }
                for (f in 1..subFrames) {
                    delay(slice)
                    simState.update { it.copy(stepProgress = f / subFrames.toFloat()) }
                }
            }
            simState.update { it.copy(isPlaying = false, stepProgress = 1f) }
        }
    }

    fun skipRunAnimationToResults() {
        playbackJob?.cancel()
        playbackJob = null
        simState.update {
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
        val state = simState.value
        if (state.level.isSandbox || state.level.tests.isEmpty()) {
            playSingleTrace(state.customTestInput)
            return
        }

        val totalPlanned = state.level.tests.size
        simState.update {
            it.copy(
                batchResult = null,
                showResultsSheet = false,
                failedCaseResult = null,
                isRunTapeMasked = false,
                activeTrace = null,
                activeStepIndex = -1,
                isPlaying = true,
                isBatchAnimating = true,
                runCurrentIndex = 0,
                runTotalCount = totalPlanned,
                runDots = List(totalPlanned) { null },
                statusBanner = null
            )
        }

        playbackJob = scope.launch {
            val batch = withContext(computeDispatcher) {
                DnaSimulator.runBatch(state.level, state.board)
            }
            if (batch.allPassed) {
                onVictory(state.level.id, state.board, batch.partCount, batch.averageSteps)
            }

            val total = batch.results.size
            val dots = MutableList<Boolean?>(total) { null }
            simState.update {
                it.copy(
                    batchResult = batch,
                    runCurrentIndex = 1,
                    runTotalCount = total,
                    runDots = dots.toList(),
                    statusBanner = "${batch.passedCount}/${batch.totalCount}"
                )
            }

            batch.results.forEachIndexed { idx, item ->
                if (item.passed) {
                    dots[idx] = true
                    val speedFactor = when (simState.value.speed) {
                        PlaybackSpeed.SLOW -> 42L
                        PlaybackSpeed.NORMAL -> 20L
                        PlaybackSpeed.FAST -> 10L
                    }
                    simState.update {
                        it.copy(
                            activeTrace = null,
                            activeStepIndex = -1,
                            isRunTapeMasked = item.testCase.isHidden,
                            runCurrentIndex = idx + 1,
                            runDots = dots.toList(),
                            runBanner = null
                        )
                    }
                    delay(speedFactor)
                } else {
                    val trace = withContext(computeDispatcher) {
                        DnaSimulator.simulate(state.level, state.board, item.testCase.input, recordTrace = true)
                    }
                    dots[idx] = false
                    simState.update {
                        it.copy(
                            activeTrace = trace,
                            activeStepIndex = 0,
                            stepProgress = 1f,
                            isRunTapeMasked = item.testCase.isHidden,
                            focusedPreviewIndex = null,
                            runCurrentIndex = idx + 1,
                            runDots = dots.toList(),
                            runBanner = if (item.testCase.isHidden) "••••" else if (item.testCase.input.isEmpty()) "vide" else item.testCase.input
                        )
                    }

                    for (sIdx in 1 until trace.steps.size) {
                        val baseDelay = simState.value.speed.stepDelayMs.coerceAtLeast(60L)
                        val subFrames = if (baseDelay >= 200L) 10 else if (baseDelay >= 100L) 6 else 3
                        val slice = (baseDelay / subFrames).coerceAtLeast(10L)
                        simState.update { it.copy(activeStepIndex = sIdx, stepProgress = 0f) }
                        for (f in 1..subFrames) {
                            delay(slice)
                            simState.update { it.copy(stepProgress = f / subFrames.toFloat()) }
                        }
                    }

                    simState.update {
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

            delay(180L)
            simState.update {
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
}
