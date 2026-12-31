package com.example.model

/**
 * Modèles de schémas visuels associés aux indices progressifs de chaque niveau.
 * Rendus dynamiquement dans l'UI pour refléter la palette exacte de Hélicase.
 */
sealed interface VisualHintDiagram {
    val kindLabel: String

    /** Bandeau de motifs ADN / protéines / règles entrées → sorties. */
    data class PatternStrip(
        val rows: List<HintPatternRow>,
        override val kindLabel: String = "MOTIF"
    ) : VisualHintDiagram

    /** Graphe d'états / automate / mini-plan de circuit sur canevas normalisé [0..1]. */
    data class StateGraph(
        val nodes: List<HintGraphNode>,
        val edges: List<HintGraphEdge>,
        override val kindLabel: String = "CIRCUIT"
    ) : VisualHintDiagram

    /** Pipeline linéaire (avec éventuelle boucle de retour) pour les transformations FIFO. */
    data class PipelineFlow(
        val steps: List<HintPipelineStep>,
        val loopFromIndex: Int? = null,
        val loopToIndex: Int? = null,
        val loopLabel: String = "",
        override val kindLabel: String = "FLUX"
    ) : VisualHintDiagram
}

enum class HintTone {
    NEUTRAL,
    CYAN,     // C
    CORAL,    // A
    EMERALD,  // G / accept
    AMBER,    // T / highlight
    VIOLET,   // Protéines
    REJECT,   // Échec
    WHITE     // Fil neutre
}

data class HintPatternRow(
    val tokens: List<HintPatternToken>,
    val prefixLabel: String? = null
)

sealed interface HintPatternToken {
    data class Dna(val base: Nucleotide) : HintPatternToken
    data class Protein(val element: ProteinElement) : HintPatternToken
    data class Chip(val text: String, val tone: HintTone = HintTone.NEUTRAL) : HintPatternToken
    data object Arrow : HintPatternToken
    data class Verdict(val accepted: Boolean) : HintPatternToken
}

enum class HintNodeStyle {
    ENTRY,
    EXIT,
    REJECT,
    STATE,
    ACCEPT_STATE,
    VALVE_CA,
    VALVE_GT,
    WRITER_DNA,
    WRITER_PROTEIN
}

data class HintGraphNode(
    val id: String,
    val x: Float,
    val y: Float,
    val label: String,
    val style: HintNodeStyle = HintNodeStyle.STATE,
    val tone: HintTone = HintTone.WHITE
)

data class HintGraphEdge(
    val from: String,
    val to: String,
    val label: String = "",
    val tone: HintTone = HintTone.WHITE,
    /** Décalage perpendiculaire normalisé [-1..1] pour courber la flèche et éviter les chevauchements. */
    val curve: Float = 0f,
    val dashed: Boolean = false
)

data class HintPipelineStep(
    val label: String,
    val subLabel: String? = null,
    val tone: HintTone = HintTone.NEUTRAL,
    val style: HintNodeStyle = HintNodeStyle.STATE
)
