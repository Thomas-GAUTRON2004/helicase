package com.example.model

/**
 * The four DNA nucleotides corresponding directly to Manufactoria's 4 tape symbols:
 * C (Cytosine) = Classic Blue (b)
 * A (Adenine)  = Classic Red  (r)
 * G (Guanine)  = Classic Green (g)
 * T (Thymine)  = Classic Yellow (y)
 */
enum class Nucleotide(
    val code: Char,
    val classicCode: Char,
    val labelFr: String,
    val isMarker: Boolean = false
) {
    C('C', 'b', "Cytosine"),
    A('A', 'r', "Adénine"),
    G('G', 'g', "Guanine"),
    T('T', 'y', "Thymine"),
    X('X', 'x', "Marqueur X", isMarker = true),
    U('U', 'u', "Marqueur U", isMarker = true);

    companion object {
        val dnaBases: List<Nucleotide> by lazy { entries.filterNot { it.isMarker } }

        fun fromChar(ch: Char): Nucleotide? = when (ch.uppercaseChar()) {
            'C', 'B' -> C
            'A', 'R' -> A
            'G' -> G
            'T', 'Y' -> T
            'X' -> X
            'U' -> U
            else -> null
        }

        fun parseTape(raw: String): String =
            raw.mapNotNull { fromChar(it)?.code }.joinToString("")
    }
}

/**
 * Eléments protéiques (8 acides aminés réels + 1 pont disulfure S–S) synthétisés
 * sur une chaîne de sortie dédiée à partir du brin d'ADN d'entrée.
 * Aucun code à 1 lettre ne chevauche les bases ADN (C, A, G, T) ni leurs alias classiques (B, R, Y).
 */
enum class ProteinElement(
    val code: Char,
    val label: String,
    val nameFr: String,
    val isBond: Boolean = false
) {
    M('M', "M", "Méthionine"),
    L('L', "L", "Leucine"),
    S('S', "S", "Sérine"),
    K('K', "K", "Lysine"),
    P('P', "P", "Proline"),
    W('W', "W", "Tryptophane"),
    F('F', "F", "Phénylalanine"),
    H('H', "H", "Histidine"),
    Z('Z', "S-S", "Pont disulfure", isBond = true);

    companion object {
        fun fromChar(ch: Char): ProteinElement? {
            val upper = ch.uppercaseChar()
            return entries.firstOrNull { it.code == upper }
        }

        fun parseChain(raw: String): String =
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

enum class TileType(
    val shortCode: String,
    val labelFr: String,
    val supportsMirror: Boolean = false,
    val proteinElement: ProteinElement? = null,
    val isMarkerTool: Boolean = false
) {
    EMPTY(".", "Effacer"),
    BELT("=", "Convoyeur"),
    BRIDGE("+", "Pont"),
    BRANCH_CA("Q", "Capteur C/A", supportsMirror = true),
    BRANCH_GT("K", "Capteur G/T", supportsMirror = true),
    BRANCH_XU("V", "Capteur X/U", supportsMirror = true, isMarkerTool = true),
    WRITER_C("C", "Base C"),
    WRITER_A("A", "Base A"),
    WRITER_G("G", "Base G"),
    WRITER_T("T", "Base T"),
    WRITER_X("X", "Marq. X", isMarkerTool = true),
    WRITER_U("U", "Marq. U", isMarkerTool = true),
    WRITER_M("M", "Met (M)", proteinElement = ProteinElement.M),
    WRITER_L("L", "Leu (L)", proteinElement = ProteinElement.L),
    WRITER_S("S", "Ser (S)", proteinElement = ProteinElement.S),
    WRITER_K("k", "Lys (K)", proteinElement = ProteinElement.K),
    WRITER_P("P", "Pro (P)", proteinElement = ProteinElement.P),
    WRITER_W("W", "Trp (W)", proteinElement = ProteinElement.W),
    WRITER_F("F", "Phe (F)", proteinElement = ProteinElement.F),
    WRITER_H("H", "His (H)", proteinElement = ProteinElement.H),
    WRITER_Z("Z", "Pont S-S", proteinElement = ProteinElement.Z);

    val isRotatable: Boolean get() = this != EMPTY && this != BRIDGE
    val isBranch: Boolean get() = this == BRANCH_CA || this == BRANCH_GT || this == BRANCH_XU
    val isProteinWriter: Boolean get() = proteinElement != null
    val isWriter: Boolean
        get() = this == WRITER_C || this == WRITER_A || this == WRITER_G || this == WRITER_T ||
            this == WRITER_X || this == WRITER_U || isProteinWriter

    companion object {
        val dnaTools: Set<TileType> by lazy { entries.filterNot { it.isProteinWriter || it.isMarkerTool }.toSet() }
        val markerTools: Set<TileType> by lazy { entries.filterNot { it.isProteinWriter }.toSet() }
        val proteinWriterTools: Set<TileType> by lazy { entries.filter { it.isProteinWriter }.toSet() }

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
    TRANSFORM("Transformation de brin"),
    PROTEIN("Synthèse de protéine")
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
    val hints: List<String> = emptyList(),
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
) {
    val resolvedHints: List<String>
        get() = hints
            .filter { it.isNotBlank() }
            .ifEmpty { if (hint.isNotBlank()) listOf(hint) else emptyList() }
            .take(MAX_HINTS)

    companion object {
        const val MAX_HINTS = 3
    }
}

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
