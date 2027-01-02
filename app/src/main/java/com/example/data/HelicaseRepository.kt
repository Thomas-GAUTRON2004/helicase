package com.example.data

import com.example.engine.ShareCodec
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.LevelProgress
import com.example.model.TileType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HelicaseRepository(
    private val progressDao: LevelProgressDao,
    private val customLevelDao: CustomLevelDao
) {
    val progressMap: Flow<Map<String, LevelProgress>> = progressDao.observeAll().map { entities ->
        entities.associate { e ->
            e.levelId to LevelProgress(
                levelId = e.levelId,
                solved = e.solved,
                bestParts = e.bestParts,
                bestSteps = e.bestSteps,
                savedBoardData = e.savedBoardData,
                updatedAt = e.updatedAt
            )
        }
    }

    val customLevels: Flow<List<LevelDefinition>> = customLevelDao.observeAll().map { entities ->
        entities.map { e -> e.toDomain() }
    }

    suspend fun getProgress(levelId: String): LevelProgress? =
        progressDao.getByLevelId(levelId)?.let { e ->
            LevelProgress(
                levelId = e.levelId,
                solved = e.solved,
                bestParts = e.bestParts,
                bestSteps = e.bestSteps,
                savedBoardData = e.savedBoardData,
                updatedAt = e.updatedAt
            )
        }

    suspend fun saveBoardDraft(levelId: String, board: Map<GridPoint, GridCell>) {
        val existing = progressDao.getByLevelId(levelId)
        val encoded = ShareCodec.encodeBoardCompact(board)
        progressDao.upsert(
            LevelProgressEntity(
                levelId = levelId,
                solved = existing?.solved ?: false,
                bestParts = existing?.bestParts ?: 0,
                bestSteps = existing?.bestSteps ?: 0,
                savedBoardData = encoded,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordVictory(
        levelId: String,
        board: Map<GridPoint, GridCell>,
        partCount: Int,
        avgSteps: Int
    ) {
        val existing = progressDao.getByLevelId(levelId)
        val bestParts = if (existing == null || existing.bestParts == 0) partCount
            else minOf(existing.bestParts, partCount)
        val bestSteps = if (existing == null || existing.bestSteps == 0) avgSteps
            else minOf(existing.bestSteps, avgSteps)
        progressDao.upsert(
            LevelProgressEntity(
                levelId = levelId,
                solved = true,
                bestParts = bestParts,
                bestSteps = bestSteps,
                savedBoardData = ShareCodec.encodeBoardCompact(board),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveCustomLevel(level: LevelDefinition, starterBoard: Map<GridPoint, GridCell> = emptyMap()) {
        val existing = customLevelDao.getById(level.id)
        val boardEncoded = if (starterBoard.isNotEmpty()) {
            ShareCodec.encodeBoardCompact(starterBoard)
        } else {
            existing?.starterBoardData ?: ""
        }
        customLevelDao.upsert(
            CustomLevelEntity(
                id = level.id,
                title = level.title.ifBlank { "Niveau sans titre" },
                description = level.description,
                hint = level.hint,
                width = level.width.coerceIn(5, 15),
                height = level.height.coerceIn(5, 15),
                entryX = level.entry.x,
                entryY = level.entry.y,
                exitX = level.exit.x,
                exitY = level.exit.y,
                modeName = level.mode.name,
                allowedToolsCsv = level.allowedTools.joinToString(",") { it.shortCode },
                testsJson = ShareCodec.encodeTestsJson(level.tests, level.mode == LevelMode.PROTEIN),
                starterBoardData = boardEncoded,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun getCustomLevelById(id: String): LevelDefinition? =
        customLevelDao.getById(id)?.toDomain()

    suspend fun deleteCustomLevel(id: String) {
        customLevelDao.deleteById(id)
    }

    private fun CustomLevelEntity.toDomain(): LevelDefinition {
        val tools = allowedToolsCsv.split(",")
            .filter { it.isNotBlank() }
            .map { TileType.fromShortCode(it) }
            .toSet()
            .ifEmpty { TileType.entries.toSet() } + TileType.EMPTY + TileType.BELT
        val mode = runCatching { LevelMode.valueOf(modeName) }.getOrDefault(LevelMode.FILTER)
        val tests = ShareCodec.decodeTestsJson(testsJson, isProteinMode = mode == LevelMode.PROTEIN)
        val subtitle = when (mode) {
            LevelMode.FILTER -> "Personnalisé • Filtre"
            LevelMode.TRANSFORM -> "Personnalisé • Transform."
            LevelMode.PROTEIN -> "Personnalisé • Protéine"
        }
        return LevelDefinition(
            id = id,
            title = title,
            subtitle = subtitle,
            description = description,
            hint = hint,
            width = width,
            height = height,
            entry = GridPoint(entryX, entryY),
            exit = GridPoint(exitX, exitY),
            mode = mode,
            allowedTools = tools,
            tests = tests,
            isCustom = true
        )
    }
}
