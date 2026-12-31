package com.example.data

import com.example.model.HintGraphEdge
import com.example.model.HintGraphNode
import com.example.model.HintNodeStyle
import com.example.model.HintPatternRow
import com.example.model.HintPatternToken
import com.example.model.HintPipelineStep
import com.example.model.HintTone
import com.example.model.Nucleotide
import com.example.model.ProteinElement
import com.example.model.VisualHintDiagram

/**
 * Helpers concis pour décrire les schémas visuels des indices (bandeaux, graphes d'états, flux FIFO).
 */
internal object Vh {
    val C: HintPatternToken = HintPatternToken.Dna(Nucleotide.C)
    val A: HintPatternToken = HintPatternToken.Dna(Nucleotide.A)
    val G: HintPatternToken = HintPatternToken.Dna(Nucleotide.G)
    val T: HintPatternToken = HintPatternToken.Dna(Nucleotide.T)

    val M: HintPatternToken = HintPatternToken.Protein(ProteinElement.M)
    val L: HintPatternToken = HintPatternToken.Protein(ProteinElement.L)
    val S: HintPatternToken = HintPatternToken.Protein(ProteinElement.S)
    val K: HintPatternToken = HintPatternToken.Protein(ProteinElement.K)
    val P: HintPatternToken = HintPatternToken.Protein(ProteinElement.P)
    val W: HintPatternToken = HintPatternToken.Protein(ProteinElement.W)
    val F: HintPatternToken = HintPatternToken.Protein(ProteinElement.F)
    val H: HintPatternToken = HintPatternToken.Protein(ProteinElement.H)
    val SS: HintPatternToken = HintPatternToken.Protein(ProteinElement.Z)

    val ARR: HintPatternToken = HintPatternToken.Arrow
    val OK: HintPatternToken = HintPatternToken.Verdict(true)
    val KO: HintPatternToken = HintPatternToken.Verdict(false)

    fun chip(text: String, tone: HintTone = HintTone.NEUTRAL): HintPatternToken =
        HintPatternToken.Chip(text, tone)

    val DOTS: HintPatternToken = chip("…", HintTone.NEUTRAL)
    val EMPTY: HintPatternToken = chip("∅", HintTone.WHITE)

    fun row(vararg tokens: HintPatternToken, prefix: String? = null): HintPatternRow =
        HintPatternRow(tokens = tokens.toList(), prefixLabel = prefix)

    fun dna(seq: String): List<HintPatternToken> =
        seq.mapNotNull { ch -> Nucleotide.fromChar(ch)?.let { HintPatternToken.Dna(it) } }

    fun prot(seq: String): List<HintPatternToken> =
        seq.mapNotNull { ch -> ProteinElement.fromChar(ch)?.let { HintPatternToken.Protein(it) } }

    fun pat(vararg rows: HintPatternRow, label: String = "MOTIF"): VisualHintDiagram.PatternStrip =
        VisualHintDiagram.PatternStrip(rows.toList(), kindLabel = label)

    fun graph(
        nodes: List<HintGraphNode>,
        edges: List<HintGraphEdge>,
        label: String = "ÉTATS"
    ): VisualHintDiagram.StateGraph = VisualHintDiagram.StateGraph(nodes, edges, kindLabel = label)

    fun entry(id: String, x: Float, y: Float, label: String = "IN") =
        HintGraphNode(id, x, y, label, HintNodeStyle.ENTRY, HintTone.WHITE)

    fun exit(id: String, x: Float, y: Float, label: String = "OUT") =
        HintGraphNode(id, x, y, label, HintNodeStyle.EXIT, HintTone.EMERALD)

    fun rej(id: String, x: Float, y: Float, label: String = "✗") =
        HintGraphNode(id, x, y, label, HintNodeStyle.REJECT, HintTone.REJECT)

    fun st(id: String, x: Float, y: Float, label: String, tone: HintTone = HintTone.WHITE) =
        HintGraphNode(id, x, y, label, HintNodeStyle.STATE, tone)

    fun acc(id: String, x: Float, y: Float, label: String) =
        HintGraphNode(id, x, y, label, HintNodeStyle.ACCEPT_STATE, HintTone.EMERALD)

    fun vca(id: String, x: Float, y: Float, label: String = "C/A") =
        HintGraphNode(id, x, y, label, HintNodeStyle.VALVE_CA, HintTone.WHITE)

    fun vgt(id: String, x: Float, y: Float, label: String = "G/T") =
        HintGraphNode(id, x, y, label, HintNodeStyle.VALVE_GT, HintTone.WHITE)

    fun wdna(id: String, x: Float, y: Float, base: String, tone: HintTone) =
        HintGraphNode(id, x, y, "+$base", HintNodeStyle.WRITER_DNA, tone)

    fun wprot(id: String, x: Float, y: Float, el: ProteinElement) =
        HintGraphNode(
            id,
            x,
            y,
            if (el.isBond) "S-S" else "+${el.label}",
            HintNodeStyle.WRITER_PROTEIN,
            HintTone.VIOLET
        )

    fun e(
        from: String,
        to: String,
        label: String = "",
        tone: HintTone = HintTone.WHITE,
        curve: Float = 0f,
        dashed: Boolean = false
    ) = HintGraphEdge(from, to, label, tone, curve, dashed)

    fun pipe(
        vararg steps: HintPipelineStep,
        loopFrom: Int? = null,
        loopTo: Int? = null,
        loopLabel: String = "",
        label: String = "FLUX"
    ) = VisualHintDiagram.PipelineFlow(steps.toList(), loopFrom, loopTo, loopLabel, label)

    fun step(
        label: String,
        subLabel: String? = null,
        tone: HintTone = HintTone.NEUTRAL,
        style: HintNodeStyle = HintNodeStyle.STATE
    ) = HintPipelineStep(label, subLabel, tone, style)

    fun toneForBase(ch: Char): HintTone = when (ch.uppercaseChar()) {
        'C' -> HintTone.CYAN
        'A' -> HintTone.CORAL
        'G' -> HintTone.EMERALD
        'T' -> HintTone.AMBER
        else -> HintTone.WHITE
    }
}
