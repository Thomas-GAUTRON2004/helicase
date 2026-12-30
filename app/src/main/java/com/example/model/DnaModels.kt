package com.example.model

/**
 * The four DNA nucleotides corresponding directly to Manufactoria's 4 tape symbols:
 * C (Cytosine) = Classic Blue (b)
 * A (Adenine)  = Classic Red  (r)
 * G (Guanine)  = Classic Green (g)
 * T (Thymine)  = Classic Yellow (y)
 */
enum class Nucleotide(val code: Char, val classicCode: Char, val labelFr: String) {
    C('C', 'b', "Cytosine"),
    A('A', 'r', "Adénine"),
    G('G', 'g', "Guanine"),
    T('T', 'y', "Thymine");

    companion object {
        fun fromChar(ch: Char): Nucleotide? = when (ch.uppercaseChar()) {
            'C', 'B' -> C
            'A', 'R' -> A
            'G' -> G
            'T', 'Y' -> T
            else -> null
        }

        fun parseTape(raw: String): String =
            raw.mapNotNull { fromChar(it)?.code }.joinToString("")
    }
}

/**
 * Cardinal movement directions on the microfluidic DNA chip grid.
 */
enum class Direction(val dx: Int, val dy: Int, val degrees: Float) {
    NORTH(0, -1, 270f),
    EAST(1, 0, 0f),
    SOUTH(0, 1, 90f),
    WEST(-1, 0, 180f);

    fun turnRight(): Direction = when (this) {
        NORTH -> EAST
        EAST -> SOUTH
        SOUTH -> WEST
        WEST -> NORTH
    }

    fun turnLeft(): Direction = when (this) {
        NORTH -> WEST
        WEST -> SOUTH
        SOUTH -> EAST
        EAST -> NORTH
    }

    fun opposite(): Direction = when (this) {
        NORTH -> SOUTH
        SOUTH -> NORTH
        EAST -> WEST
        WEST -> EAST
    }

    companion object {
        fun fromIndex(index: Int): Direction = entries[((index % 4) + 4) % 4]
    }
}

enum class TileType(val shortCode: String, val labelFr: String, val supportsMirror: Boolean = false) {
    EMPTY(".", "Effacer"),
    BELT("=", "Convoyeur"),
    BRIDGE("+", "Pont"),
    BRANCH_CA("Q", "Capteur C/A", supportsMirror = true),
    BRANCH_GT("K", "Capteur G/T", supportsMirror = true),
    WRITER_C("C", "Base C"),
    WRITER_A("A", "Base A"),
    WRITER_G("G", "Base G"),
    WRITER_T("T", "Base T");

    val isRotatable: Boolean get() = this != EMPTY && this != BRIDGE

    companion object {
        fun fromShortCode(code: String): TileType =
            entries.firstOrNull { it.shortCode == code } ?: EMPTY
    }
}

data class GridCell(
    val type: TileType = TileType.EMPTY,
    val direction: Direction = Direction.SOUTH,
    /**
     * For BRANCH_CA / BRANCH_GT:
     * false -> first base (C or G) turns LEFT, second base (A or T) turns RIGHT
     * true  -> first base (C or G) turns RIGHT, second base (A or T) turns LEFT
     */
    val mirrored: Boolean = false
)

data class GridPoint(val x: Int, val y: Int)

enum class LevelMode(val labelFr: String) {
    FILTER("Filtre (Accepter / Rejeter)"),
    TRANSFORM("Transformation de brin")
}

data class TestCase(
    val id: String = "",
    val input: String,
    /**
     * In FILTER mode: true = must reach OUT, false = must be rejected (fall off).
     * In TRANSFORM mode: true = must reach OUT with tape == expectedOutput, false = must be rejected.
     */
    val expectAccept: Boolean = true,
    val expectedOutput: String? = null,
    val isHidden: Boolean = false
)

data class LevelDefinition(
    val id: String,
    val index: Int = 0,
    val title: String,
    val subtitle: String,
    val description: String,
    val hint: String = "",
    val width: Int = 7,
    val height: Int = 7,
    val entry: GridPoint = GridPoint(3, 0),
    val exit: GridPoint = GridPoint(3, 6),
    val mode: LevelMode = LevelMode.FILTER,
    val allowedTools: Set<TileType> = TileType.entries.toSet(),
    val tests: List<TestCase> = emptyList(),
    val isCustom: Boolean = false,
    val isSandbox: Boolean = false,
    val parParts: Int = 0
)

data class CampaignPack(
    val id: String,
    val title: String,
    val shortTitle: String,
    val levels: List<LevelDefinition>
)

data class LevelProgress(
    val levelId: String,
    val solved: Boolean = false,
    val bestParts: Int = 0,
    val bestSteps: Int = 0,
    val savedBoardData: String = "",
    val updatedAt: Long = 0L
)
