package com.example.engine

import android.util.Base64
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.Nucleotide
import com.example.model.TestCase
import com.example.model.TileType
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Import/Export codec compatible with:
 * 1) Full JSON schema (custom level + optional solution board), inspired by cemulate/manufactoria-editor
 * 2) Compact share string "MF1:<base64>"
 * 3) Basic Manufactoria classic URL query strings (?lvl= / code=)
 */
object ShareCodec {

    fun encodeBoardCompact(board: Map<GridPoint, GridCell>): String {
        if (board.isEmpty()) return ""
        return board.entries
            .filter { it.value.type != TileType.EMPTY }
            .sortedWith(compareBy({ it.key.y }, { it.key.x }))
            .joinToString(";") { (pt, cell) ->
                val mirrorFlag = if (cell.mirrored) "1" else "0"
                "${pt.x},${pt.y},${cell.type.shortCode},${cell.direction.ordinal},$mirrorFlag"
            }
    }

    fun decodeBoardCompact(data: String): Map<GridPoint, GridCell> {
        if (data.isBlank()) return emptyMap()
        val result = mutableMapOf<GridPoint, GridCell>()
        data.split(";").forEach { token ->
            val parts = token.split(",")
            if (parts.size >= 4) {
                val x = parts[0].toIntOrNull() ?: return@forEach
                val y = parts[1].toIntOrNull() ?: return@forEach
                val type = TileType.fromShortCode(parts[2])
                val dir = Direction.fromIndex(parts[3].toIntOrNull() ?: 2)
                val mirrored = parts.getOrNull(4) == "1"
                if (type != TileType.EMPTY) {
                    result[GridPoint(x, y)] = GridCell(type, dir, mirrored)
                }
            }
        }
        return result
    }

    fun encodeTestsJson(tests: List<TestCase>): String {
        val arr = JSONArray()
        tests.forEach { tc ->
            val obj = JSONObject()
                .put("input", Nucleotide.parseTape(tc.input))
                .put("expectAccept", tc.expectAccept)
            if (tc.expectedOutput != null) {
                obj.put("expectedOutput", Nucleotide.parseTape(tc.expectedOutput))
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeTestsJson(json: String): List<TestCase> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                TestCase(
                    id = "tc_${i}_${obj.optString("input")}",
                    input = Nucleotide.parseTape(obj.optString("input", "")),
                    expectAccept = obj.optBoolean("expectAccept", true),
                    expectedOutput = if (obj.has("expectedOutput") && !obj.isNull("expectedOutput")) {
                        Nucleotide.parseTape(obj.optString("expectedOutput", ""))
                    } else null
                )
            }
        }.getOrDefault(emptyList())
    }

    fun exportLevelJson(
        level: LevelDefinition,
        board: Map<GridPoint, GridCell> = emptyMap()
    ): String {
        val root = JSONObject()
            .put("format", "helicase-manufactoria-v1")
            .put("title", level.title)
            .put("description", level.description)
            .put("hint", level.hint)
            .put("width", level.width)
            .put("height", level.height)
            .put("entry", JSONObject().put("x", level.entry.x).put("y", level.entry.y))
            .put("exit", JSONObject().put("x", level.exit.x).put("y", level.exit.y))
            .put("mode", level.mode.name)
            .put("allowedTools", JSONArray(level.allowedTools.map { it.shortCode }))
            .put("tests", JSONArray(encodeTestsJson(level.tests)))

        if (board.isNotEmpty()) {
            val boardArr = JSONArray()
            board.entries
                .filter { it.value.type != TileType.EMPTY }
                .sortedWith(compareBy({ it.key.y }, { it.key.x }))
                .forEach { (pt, cell) ->
                    boardArr.put(
                        JSONObject()
                            .put("x", pt.x)
                            .put("y", pt.y)
                            .put("type", cell.type.shortCode)
                            .put("dir", cell.direction.ordinal)
                            .put("mirrored", cell.mirrored)
                    )
                }
            root.put("grid", boardArr)
        }
        return root.toString(2)
    }

    fun exportCompactShareCode(
        level: LevelDefinition,
        board: Map<GridPoint, GridCell> = emptyMap()
    ): String {
        val json = exportLevelJson(level, board)
        val encoded = Base64.encodeToString(
            json.toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return "MF1:$encoded"
    }

    data class ImportedPayload(
        val level: LevelDefinition?,
        val board: Map<GridPoint, GridCell>
    )

    fun importAny(rawInput: String): Result<ImportedPayload> = runCatching {
        val trimmed = rawInput.trim()
        require(trimmed.isNotEmpty()) { "Le code d'import est vide." }

        // 1) Compact MF1:<base64> code
        if (trimmed.startsWith("MF1:", ignoreCase = true)) {
            val payload = trimmed.substring(4).trim()
            val decoded = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            return@runCatching parseJsonPayload(String(decoded, Charsets.UTF_8))
        }

        // 2) Full JSON string (helicase or manufactoria-editor compatible JSON)
        if (trimmed.startsWith("{")) {
            return@runCatching parseJsonPayload(trimmed)
        }

        // 3) Legacy Manufactoria URL (?lvl=... or code=...)
        if (trimmed.contains("code=") || trimmed.contains("lvl=")) {
            val codeParam = Regex("(?:code|lvl)=([^&\\s]+)").find(trimmed)?.groupValues?.get(1)
            if (!codeParam.isNullOrBlank()) {
                val board = parseLegacyManufactoriaCode(codeParam)
                if (board.isNotEmpty()) {
                    return@runCatching ImportedPayload(level = null, board = board)
                }
            }
        }

        // 4) Direct compact board string "x,y,type,dir,mirror;..."
        if (trimmed.contains(",") && !trimmed.contains("{")) {
            val board = decodeBoardCompact(trimmed)
            if (board.isNotEmpty()) {
                return@runCatching ImportedPayload(level = null, board = board)
            }
        }

        error("Format non reconnu. Collez un JSON, un code MF1:... ou un code de circuit.")
    }

    private fun parseJsonPayload(jsonString: String): ImportedPayload {
        val root = JSONObject(jsonString)
        val board = mutableMapOf<GridPoint, GridCell>()

        val gridArr = root.optJSONArray("grid") ?: root.optJSONArray("cells")
        if (gridArr != null) {
            for (i in 0 until gridArr.length()) {
                val item = gridArr.getJSONObject(i)
                val x = item.getInt("x")
                val y = item.getInt("y")
                val type = TileType.fromShortCode(item.optString("type", "="))
                val dir = Direction.fromIndex(item.optInt("dir", 2))
                val mirrored = item.optBoolean("mirrored", false)
                if (type != TileType.EMPTY) {
                    board[GridPoint(x, y)] = GridCell(type, dir, mirrored)
                }
            }
        }

        if (!root.has("title") && board.isNotEmpty()) {
            return ImportedPayload(level = null, board = board)
        }

        val width = root.optInt("width", 7).coerceIn(5, 13)
        val height = root.optInt("height", 7).coerceIn(5, 13)
        val entryObj = root.optJSONObject("entry")
        val exitObj = root.optJSONObject("exit")
        val entry = GridPoint(
            x = (entryObj?.optInt("x") ?: (width / 2)).coerceIn(0, width - 1),
            y = (entryObj?.optInt("y") ?: 0).coerceIn(0, height - 1)
        )
        val exit = GridPoint(
            x = (exitObj?.optInt("x") ?: (width / 2)).coerceIn(0, width - 1),
            y = (exitObj?.optInt("y") ?: (height - 1)).coerceIn(0, height - 1)
        )
        val mode = runCatching {
            LevelMode.valueOf(root.optString("mode", LevelMode.FILTER.name))
        }.getOrDefault(LevelMode.FILTER)

        val toolsArr = root.optJSONArray("allowedTools")
        val allowedTools = if (toolsArr != null && toolsArr.length() > 0) {
            (0 until toolsArr.length())
                .map { TileType.fromShortCode(toolsArr.getString(it)) }
                .toSet() + TileType.EMPTY + TileType.BELT
        } else {
            TileType.entries.toSet()
        }

        val testsArr = root.optJSONArray("tests")
        val tests = if (testsArr != null) {
            decodeTestsJson(testsArr.toString())
        } else {
            listOf(TestCase(id = "tc_0", input = "CA", expectAccept = true))
        }

        val level = LevelDefinition(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = root.optString("title", "Séquence importée").take(40),
            subtitle = "Niveau importé",
            description = root.optString("description", "Contrat génétique personnalisé."),
            hint = root.optString("hint", ""),
            width = width,
            height = height,
            entry = entry,
            exit = exit,
            mode = mode,
            allowedTools = allowedTools,
            tests = tests,
            isCustom = true
        )
        return ImportedPayload(level = level, board = board)
    }

    /**
     * Parses classic Manufactoria URL segments like "p12f3;b12f1;q13f2;"
     * (best-effort compatibility with original Flash/editor share codes).
     */
    private fun parseLegacyManufactoriaCode(raw: String): Map<GridPoint, GridCell> {
        val board = mutableMapOf<GridPoint, GridCell>()
        val tokenRegex = Regex("([a-zA-Z])(\\d+)f(\\d+)")
        tokenRegex.findAll(raw).forEach { match ->
            val kind = match.groupValues[1].first().lowercaseChar()
            val pos = match.groupValues[2].toIntOrNull() ?: return@forEach
            val facing = match.groupValues[3].toIntOrNull() ?: 0
            val x = pos / 100
            val y = pos % 100
            val type = when (kind) {
                'p' -> TileType.BELT
                'b' -> TileType.WRITER_C
                'r' -> TileType.WRITER_A
                'g' -> TileType.WRITER_G
                'y' -> TileType.WRITER_T
                'q' -> TileType.BRANCH_CA
                'k' -> TileType.BRANCH_GT
                else -> TileType.EMPTY
            }
            val dir = Direction.fromIndex(facing)
            if (type != TileType.EMPTY && x in 0..15 && y in 0..15) {
                board[GridPoint(x, y)] = GridCell(type, dir)
            }
        }
        return board
    }
}
