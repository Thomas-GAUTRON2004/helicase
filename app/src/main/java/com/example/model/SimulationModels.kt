package com.example.model

enum class SimulationOutcome(val labelFr: String) {
    ACCEPTED("Accepté"),
    REJECTED("Rejeté"),
    INFINITE_LOOP("Boucle infinie"),
    MAX_STEPS("Temps dépassé")
}

enum class StepEventType {
    START,
    MOVE,
    BRANCH_MATCH_FIRST,
    BRANCH_MATCH_SECOND,
    BRANCH_DEFAULT,
    WRITE_BASE,
    WRITE_PROTEIN,
    REACH_EXIT,
    FALL_OFF,
    LOOP_DETECTED,
    STEP_LIMIT
}

data class SimulationStep(
    val stepIndex: Int,
    val x: Int,
    val y: Int,
    val direction: Direction,
    val tape: String,
    val eventType: StepEventType,
    val affectedBase: Nucleotide? = null,
    val proteinTape: String = "",
    val affectedProtein: ProteinElement? = null
)

data class SimulationResult(
    val input: String,
    val finalTape: String,
    val outcome: SimulationOutcome,
    val steps: List<SimulationStep>,
    val stepCount: Int,
    val finalProtein: String = ""
)

data class TestCaseResult(
    val testCase: TestCase,
    val simulation: SimulationResult,
    val passed: Boolean,
    val failureReasonFr: String? = null
)

data class PreviewPathTrace(
    val displayNumber: Int,
    val testCase: TestCase,
    val simulation: SimulationResult,
    val passed: Boolean
)

data class BatchRunResult(
    val results: List<TestCaseResult>,
    val allPassed: Boolean,
    val passedCount: Int,
    val totalCount: Int,
    val partCount: Int,
    val totalSteps: Int,
    val averageSteps: Int
)
