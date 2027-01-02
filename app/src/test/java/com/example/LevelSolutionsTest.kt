package com.example

import com.example.data.CampaignLevels
import com.example.data.LevelSolutions
import com.example.engine.DnaSimulator
import com.example.model.TileType
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelSolutionsTest {

    @Test
    fun allPublishedSolutionsPassEveryConstraintAndTestCase() {
        val entries = LevelSolutions.byLevelId
        assertTrue("No solutions published", entries.isNotEmpty())
        val missingLevels = CampaignLevels.all.map { it.id }.filter { it !in entries }
        assertTrue("Missing solutions for levels: $missingLevels", missingLevels.isEmpty())
        val missingLevels = CampaignLevels.all.map { it.id }.filter { it !in entries }
        assertTrue("Missing solutions for levels: $missingLevels", missingLevels.isEmpty())

        val failures = mutableListOf<String>()
        for ((levelId, board) in entries) {
            val level = CampaignLevels.findById(levelId)
            if (level == null) {
                failures.add("$levelId: level not found in CampaignLevels")
                continue
            }
            for ((pt, cell) in board) {
                if (pt.x !in 0 until level.width || pt.y !in 0 until level.height) {
                    failures.add("$levelId: cell $pt out of bounds (${level.width}x${level.height})")
                }
                if (pt == level.entry || pt == level.exit) {
                    failures.add("$levelId: cell $pt overlaps entry/exit")
                }
                if (cell.type != TileType.EMPTY && cell.type !in level.allowedTools) {
                    failures.add("$levelId: tool ${cell.type} at $pt not in allowedTools")
                }
            }
            val batch = DnaSimulator.runBatch(level, board)
            if (!batch.allPassed) {
                val firstFail = batch.results.firstOrNull { !it.passed }
                failures.add(
                    "$levelId: ${batch.passedCount}/${batch.totalCount} passed " +
                        "(first fail input='${firstFail?.testCase?.input}' reason='${firstFail?.failureReasonFr}')"
                )
            }
        }

        assertTrue("Solution failures:\n${failures.joinToString("\n")}", failures.isEmpty())
    }
}
