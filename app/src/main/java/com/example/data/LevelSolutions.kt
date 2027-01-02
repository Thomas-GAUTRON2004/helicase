package com.example.data

import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.TileType

/**
 * DSL compact pour définir les circuits solutions vérifiés par DnaSimulator.
 */
internal class SolutionBoardBuilder {
    private val cells = LinkedHashMap<GridPoint, GridCell>()

    private fun put(x: Int, y: Int, type: TileType, direction: Direction = Direction.SOUTH, mirrored: Boolean = false) {
        cells[GridPoint(x, y)] = GridCell(type = type, direction = direction, mirrored = mirrored)
    }

    fun b(x: Int, y: Int, dir: Direction) = put(x, y, TileType.BELT, dir)
    fun br(x: Int, y: Int) = put(x, y, TileType.BRIDGE, Direction.SOUTH)

    fun vca(x: Int, y: Int, dir: Direction, mirrored: Boolean = false) =
        put(x, y, TileType.BRANCH_CA, dir, mirrored)

    fun vgt(x: Int, y: Int, dir: Direction, mirrored: Boolean = false) =
        put(x, y, TileType.BRANCH_GT, dir, mirrored)

    fun vxu(x: Int, y: Int, dir: Direction, mirrored: Boolean = false) =
        put(x, y, TileType.BRANCH_XU, dir, mirrored)

    fun wc(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_C, dir)
    fun wa(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_A, dir)
    fun wg(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_G, dir)
    fun wt(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_T, dir)
    fun wx(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_X, dir)
    fun wu(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_U, dir)

    fun wm(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_M, dir)
    fun wl(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_L, dir)
    fun ws(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_S, dir)
    fun wk(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_K, dir)
    fun wp(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_P, dir)
    fun ww(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_W, dir)
    fun wf(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_F, dir)
    fun wh(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_H, dir)
    fun wz(x: Int, y: Int, dir: Direction) = put(x, y, TileType.WRITER_Z, dir)

    fun build(): Map<GridPoint, GridCell> = cells.toMap()
}

internal fun sol(block: SolutionBoardBuilder.() -> Unit): Map<GridPoint, GridCell> =
    SolutionBoardBuilder().apply(block).build()

/**
 * Compact row-based RLE decoder for large verified circuits (avoids JVM 64KB bytecode limits).
 * Row syntax: "<y>:<tok>,<tok>,..."
 *  - Belt:   B<n|e|s|w><x>[-<x2>]
 *  - Bridge: R<x>[-<x2>]
 *  - Branch: <1|2|3><n|e|s|w><x>[m]  (1=CA, 2=GT, 3=XU)
 *  - Writer: <C|A|G|T|X|U|M|L|S|K|P|W|F|H|Z><n|e|s|w><x>
 */
internal fun compactSol(vararg rows: String): Map<GridPoint, GridCell> {
    val cells = LinkedHashMap<GridPoint, GridCell>()
    fun parseDir(ch: Char): Direction = when (ch) {
        'n' -> Direction.NORTH
        'e' -> Direction.EAST
        's' -> Direction.SOUTH
        else -> Direction.WEST
    }
    fun parseRange(s: String): IntRange {
        val dash = s.indexOf('-')
        return if (dash < 0) {
            val v = s.toInt(); v..v
        } else {
            s.substring(0, dash).toInt()..s.substring(dash + 1).toInt()
        }
    }
    for (row in rows) {
        val colon = row.indexOf(':')
        if (colon <= 0) continue
        val y = row.substring(0, colon).toInt()
        val body = row.substring(colon + 1)
        if (body.isEmpty()) continue
        for (tok in body.split(',')) {
            val c0 = tok[0]
            when (c0) {
                'B' -> {
                    val d = parseDir(tok[1])
                    for (x in parseRange(tok.substring(2))) {
                        cells[GridPoint(x, y)] = GridCell(TileType.BELT, d, false)
                    }
                }
                'R' -> {
                    for (x in parseRange(tok.substring(1))) {
                        cells[GridPoint(x, y)] = GridCell(TileType.BRIDGE, Direction.SOUTH, false)
                    }
                }
                '1', '2', '3' -> {
                    val type = when (c0) {
                        '1' -> TileType.BRANCH_CA
                        '2' -> TileType.BRANCH_GT
                        else -> TileType.BRANCH_XU
                    }
                    val d = parseDir(tok[1])
                    val mir = tok.endsWith('m')
                    val xStr = if (mir) tok.substring(2, tok.length - 1) else tok.substring(2)
                    cells[GridPoint(xStr.toInt(), y)] = GridCell(type, d, mir)
                }
                else -> {
                    val type = when (c0) {
                        'C' -> TileType.WRITER_C
                        'A' -> TileType.WRITER_A
                        'G' -> TileType.WRITER_G
                        'T' -> TileType.WRITER_T
                        'X' -> TileType.WRITER_X
                        'U' -> TileType.WRITER_U
                        'M' -> TileType.WRITER_M
                        'L' -> TileType.WRITER_L
                        'S' -> TileType.WRITER_S
                        'K' -> TileType.WRITER_K
                        'P' -> TileType.WRITER_P
                        'W' -> TileType.WRITER_W
                        'F' -> TileType.WRITER_F
                        'H' -> TileType.WRITER_H
                        'Z' -> TileType.WRITER_Z
                        else -> error("Unknown token '$tok' in compactSol row y=$y")
                    }
                    val d = parseDir(tok[1])
                    cells[GridPoint(tok.substring(2).toInt(), y)] = GridCell(type, d, false)
                }
            }
        }
    }
    return cells
}

/**
 * Compact row-based RLE decoder for large verified circuits (avoids JVM 64KB bytecode limits).
 * Row syntax: "<y>:<tok>,<tok>,..."
 *  - Belt:   B<n|e|s|w><x>[-<x2>]
 *  - Bridge: R<x>[-<x2>]
 *  - Branch: <1|2|3><n|e|s|w><x>[m]  (1=CA, 2=GT, 3=XU)
 *  - Writer: <C|A|G|T|X|U|M|L|S|K|P|W|F|H|Z><n|e|s|w><x>
 */
internal fun compactSol(vararg rows: String): Map<GridPoint, GridCell> {
    val cells = LinkedHashMap<GridPoint, GridCell>()
    fun parseDir(ch: Char): Direction = when (ch) {
        'n' -> Direction.NORTH
        'e' -> Direction.EAST
        's' -> Direction.SOUTH
        else -> Direction.WEST
    }
    fun parseRange(s: String): IntRange {
        val dash = s.indexOf('-')
        return if (dash < 0) {
            val v = s.toInt(); v..v
        } else {
            s.substring(0, dash).toInt()..s.substring(dash + 1).toInt()
        }
    }
    for (row in rows) {
        val colon = row.indexOf(':')
        if (colon <= 0) continue
        val y = row.substring(0, colon).toInt()
        val body = row.substring(colon + 1)
        if (body.isEmpty()) continue
        for (tok in body.split(',')) {
            val c0 = tok[0]
            when (c0) {
                'B' -> {
                    val d = parseDir(tok[1])
                    for (x in parseRange(tok.substring(2))) {
                        cells[GridPoint(x, y)] = GridCell(TileType.BELT, d, false)
                    }
                }
                'R' -> {
                    for (x in parseRange(tok.substring(1))) {
                        cells[GridPoint(x, y)] = GridCell(TileType.BRIDGE, Direction.SOUTH, false)
                    }
                }
                '1', '2', '3' -> {
                    val type = when (c0) {
                        '1' -> TileType.BRANCH_CA
                        '2' -> TileType.BRANCH_GT
                        else -> TileType.BRANCH_XU
                    }
                    val d = parseDir(tok[1])
                    val mir = tok.endsWith('m')
                    val xStr = if (mir) tok.substring(2, tok.length - 1) else tok.substring(2)
                    cells[GridPoint(xStr.toInt(), y)] = GridCell(type, d, mir)
                }
                else -> {
                    val type = when (c0) {
                        'C' -> TileType.WRITER_C
                        'A' -> TileType.WRITER_A
                        'G' -> TileType.WRITER_G
                        'T' -> TileType.WRITER_T
                        'X' -> TileType.WRITER_X
                        'U' -> TileType.WRITER_U
                        'M' -> TileType.WRITER_M
                        'L' -> TileType.WRITER_L
                        'S' -> TileType.WRITER_S
                        'K' -> TileType.WRITER_K
                        'P' -> TileType.WRITER_P
                        'W' -> TileType.WRITER_W
                        'F' -> TileType.WRITER_F
                        'H' -> TileType.WRITER_H
                        'Z' -> TileType.WRITER_Z
                        else -> error("Unknown token '$tok' in compactSol row y=$y")
                    }
                    val d = parseDir(tok[1])
                    cells[GridPoint(tok.substring(2).toInt(), y)] = GridCell(type, d, false)
                }
            }
        }
    }
    return cells
}

/**
 * Catalogue central des solutions vérifiées (affichées comme Indice 4 non interactif).
 */
object LevelSolutions {
    val byLevelId: Map<String, Map<GridPoint, GridCell>> by lazy {
        buildMap {
            putAll(SolutionsClassicEasy.byLevelId)
            putAll(SolutionsClassicHard.byLevelId)
            putAll(SolutionsClassicEndgame.byLevelId)
            putAll(SolutionsGenetic.byLevelId)
            putAll(SolutionsRosalind.byLevelId)
            putAll(SolutionsAutomata.byLevelId)
            putAll(SolutionsProteins.byLevelId)
        }
    }

    fun forLevel(levelId: String): Map<GridPoint, GridCell>? = byLevelId[levelId]

    fun hasSolution(levelId: String): Boolean = byLevelId.containsKey(levelId)
}
