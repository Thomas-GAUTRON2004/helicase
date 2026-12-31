package com.example.data

import com.example.data.Vh.A
import com.example.data.Vh.ARR
import com.example.data.Vh.C
import com.example.data.Vh.DOTS
import com.example.data.Vh.EMPTY
import com.example.data.Vh.F
import com.example.data.Vh.G
import com.example.data.Vh.H
import com.example.data.Vh.K
import com.example.data.Vh.KO
import com.example.data.Vh.L
import com.example.data.Vh.M
import com.example.data.Vh.OK
import com.example.data.Vh.P
import com.example.data.Vh.S
import com.example.data.Vh.SS
import com.example.data.Vh.T
import com.example.data.Vh.W
import com.example.data.Vh.acc
import com.example.data.Vh.chip
import com.example.data.Vh.e
import com.example.data.Vh.entry
import com.example.data.Vh.exit
import com.example.data.Vh.graph
import com.example.data.Vh.pat
import com.example.data.Vh.pipe
import com.example.data.Vh.rej
import com.example.data.Vh.row
import com.example.data.Vh.st
import com.example.data.Vh.step
import com.example.data.Vh.vca
import com.example.data.Vh.vgt
import com.example.data.Vh.wdna
import com.example.data.Vh.wprot
import com.example.model.HintNodeStyle
import com.example.model.HintTone
import com.example.model.ProteinElement
import com.example.model.VisualHintDiagram

/**
 * Catalogue complet des indices visuels pour les 69 niveaux de campagne.
 * Chaque indice textuel (1, 2, 3) possède son schéma visuel dédié.
 */
object VisualHints {

    private val mainPacks: Map<String, List<VisualHintDiagram>> = mapOf(
        // ─────────────────────────────────────────────────────────────────────
        // Pack Génétique (11 niveaux originaux)
        // ─────────────────────────────────────────────────────────────────────
        "lvl_07_contains_ca" to listOf(
            pat(row(DOTS, C, A, DOTS, ARR, OK), row(A, C, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.11f, 0.56f),
                    st("s0", 0.34f, 0.56f, "rech"),
                    st("sc", 0.62f, 0.56f, "vu C", HintTone.CYAN),
                    exit("out", 0.88f, 0.56f)
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "s0", "A", HintTone.CORAL, curve = -0.8f),
                    e("s0", "sc", "C", HintTone.CYAN),
                    e("sc", "sc", "C", HintTone.CYAN, curve = -0.8f),
                    e("sc", "s0", "A≠", HintTone.CORAL, curve = 0.6f, dashed = true),
                    e("sc", "out", "A", HintTone.CORAL)
                ),
                label = "ÉTATS"
            ),
            graph(
                listOf(
                    entry("in", 0.11f, 0.56f),
                    vca("v0", 0.34f, 0.56f),
                    vca("vc", 0.62f, 0.56f, "vu C"),
                    exit("out", 0.88f, 0.38f),
                    rej("x", 0.88f, 0.74f)
                ),
                listOf(
                    e("in", "v0"),
                    e("v0", "v0", "A", HintTone.CORAL, curve = -0.8f),
                    e("v0", "vc", "C", HintTone.CYAN),
                    e("vc", "vc", "C", HintTone.CYAN, curve = -0.8f),
                    e("vc", "out", "A", HintTone.CORAL),
                    e("vc", "x", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "lvl_08_even_a" to listOf(
            pat(row(chip("#A pair", HintTone.EMERALD), ARR, OK), row(chip("C ignorés", HintTone.CYAN), C, A, A, ARR, OK)),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    acc("ev", 0.40f, 0.34f, "A pair"),
                    st("od", 0.40f, 0.72f, "A imp", HintTone.CORAL),
                    exit("out", 0.84f, 0.34f)
                ),
                listOf(
                    e("in", "ev"),
                    e("ev", "ev", "C", HintTone.CYAN, curve = -0.75f),
                    e("od", "od", "C", HintTone.CYAN, curve = 0.75f),
                    e("ev", "od", "A", HintTone.CORAL, curve = 0.3f),
                    e("od", "ev", "A", HintTone.CORAL, curve = 0.3f),
                    e("ev", "out", "∅", HintTone.WHITE)
                ),
                label = "ÉTATS"
            ),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    vca("ve", 0.42f, 0.34f, "pair"),
                    vca("vo", 0.42f, 0.72f, "imp"),
                    exit("out", 0.84f, 0.34f)
                ),
                listOf(
                    e("in", "ve"),
                    e("ve", "ve", "C", HintTone.CYAN, curve = -0.75f),
                    e("vo", "vo", "C", HintTone.CYAN, curve = 0.75f),
                    e("ve", "vo", "A", HintTone.CORAL, curve = 0.3f),
                    e("vo", "ve", "A", HintTone.CORAL, curve = 0.3f),
                    e("ve", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "lvl_12_c_then_a" to listOf(
            pat(row(DOTS, C, DOTS, A, DOTS, ARR, OK), row(A, C, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.12f, 0.56f),
                    vca("v1", 0.38f, 0.56f, "att C"),
                    vca("v2", 0.66f, 0.56f, "att A"),
                    exit("out", 0.89f, 0.56f)
                ),
                listOf(
                    e("in", "v1"),
                    e("v1", "v1", "A", HintTone.CORAL, curve = -0.8f),
                    e("v1", "v2", "C", HintTone.CYAN),
                    e("v2", "v2", "C", HintTone.CYAN, curve = -0.8f),
                    e("v2", "out", "A", HintTone.CORAL)
                ),
                label = "CIRCUIT"
            ),
            graph(
                listOf(
                    entry("in", 0.11f, 0.56f),
                    vca("c1", 0.35f, 0.56f),
                    vca("c2", 0.62f, 0.56f),
                    exit("out", 0.89f, 0.56f)
                ),
                listOf(
                    e("in", "c1"),
                    e("c1", "c1", "A", HintTone.CORAL, curve = -0.8f),
                    e("c1", "c2", "C", HintTone.CYAN),
                    e("c2", "c2", "C", HintTone.CYAN, curve = -0.8f),
                    e("c2", "out", "A", HintTone.CORAL)
                ),
                label = "CIRCUIT"
            )
        ),
        "lvl_15_binary_4" to listOf(
            pat(row(A, ARR, OK), row(DOTS, A, A, ARR, OK), row(EMPTY, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.09f, 0.56f),
                    st("s0", 0.28f, 0.56f, "autre"),
                    st("s1", 0.50f, 0.56f, "…A", HintTone.CORAL),
                    acc("s2", 0.72f, 0.56f, "…AA"),
                    exit("out", 0.91f, 0.56f)
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "s0", "C", HintTone.CYAN, curve = -0.8f),
                    e("s0", "s1", "A", HintTone.CORAL),
                    e("s1", "s2", "A", HintTone.CORAL),
                    e("s2", "s2", "A", HintTone.CORAL, curve = -0.8f),
                    e("s1", "s0", "C", HintTone.CYAN, curve = 0.55f),
                    e("s2", "s0", "C", HintTone.CYAN, curve = 0.75f),
                    e("s2", "out", "∅", HintTone.WHITE)
                ),
                label = "ÉTATS"
            ),
            pat(row(A, EMPTY, ARR, OK, prefix = "cas 0:"), row(DOTS, A, A, EMPTY, ARR, OK, prefix = "sinon:"), label = "CONDITION")
        ),
        "lvl_17_both_ca" to listOf(
            pat(row(DOTS, C, DOTS, A, DOTS, ARR, OK), row(DOTS, A, DOTS, C, DOTS, ARR, OK)),
            graph(
                listOf(
                    entry("in", 0.11f, 0.50f),
                    vca("v0", 0.31f, 0.50f),
                    vca("vc", 0.60f, 0.28f, "att A"),
                    vca("va", 0.60f, 0.72f, "att C"),
                    exit("out", 0.89f, 0.50f)
                ),
                listOf(
                    e("in", "v0"),
                    e("v0", "vc", "C", HintTone.CYAN),
                    e("v0", "va", "A", HintTone.CORAL),
                    e("vc", "vc", "C", HintTone.CYAN, curve = -0.7f),
                    e("va", "va", "A", HintTone.CORAL, curve = 0.7f),
                    e("vc", "out", "A", HintTone.CORAL),
                    e("va", "out", "C", HintTone.CYAN)
                ),
                label = "CIRCUIT"
            ),
            graph(
                listOf(
                    entry("in", 0.11f, 0.50f),
                    vca("s", 0.30f, 0.50f, "1re"),
                    vca("a", 0.58f, 0.28f, "att A"),
                    vca("c", 0.58f, 0.72f, "att C"),
                    exit("out", 0.89f, 0.50f)
                ),
                listOf(
                    e("in", "s"),
                    e("s", "a", "C", HintTone.CYAN),
                    e("s", "c", "A", HintTone.CORAL),
                    e("a", "a", "C", HintTone.CYAN, curve = -0.7f),
                    e("c", "c", "A", HintTone.CORAL, curve = 0.7f),
                    e("a", "out", "A", HintTone.CORAL),
                    e("c", "out", "C", HintTone.CYAN)
                ),
                label = "CIRCUIT"
            )
        ),
        "lvl_18_wrap_c" to listOf(
            pat(row(C, DOTS, C, ARR, OK), row(C, ARR, OK), row(A, DOTS, ARR, KO)),
            pat(row(EMPTY, ARR, KO), row(C, ARR, OK, prefix = "1 base:")),
            graph(
                listOf(
                    entry("in", 0.10f, 0.50f),
                    vca("start", 0.28f, 0.50f, "1re"),
                    acc("fc", 0.56f, 0.32f, "fin C"),
                    st("fa", 0.56f, 0.72f, "fin A", HintTone.CORAL),
                    exit("out", 0.88f, 0.32f)
                ),
                listOf(
                    e("in", "start"),
                    e("start", "fc", "C", HintTone.CYAN),
                    e("fc", "fc", "C", HintTone.CYAN, curve = -0.75f),
                    e("fa", "fa", "A", HintTone.CORAL, curve = 0.75f),
                    e("fc", "fa", "A", HintTone.CORAL, curve = 0.28f),
                    e("fa", "fc", "C", HintTone.CYAN, curve = 0.28f),
                    e("fc", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "lvl_19_even_len" to listOf(
            pat(row(chip("longueur", HintTone.NEUTRAL), chip("pair", HintTone.EMERALD), ARR, OK), row(EMPTY, ARR, OK)),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    acc("ev", 0.40f, 0.34f, "pair"),
                    st("od", 0.40f, 0.72f, "impair", HintTone.AMBER),
                    exit("out", 0.85f, 0.34f)
                ),
                listOf(
                    e("in", "ev"),
                    e("ev", "od", "C / A", HintTone.WHITE, curve = 0.3f),
                    e("od", "ev", "C / A", HintTone.WHITE, curve = 0.3f),
                    e("ev", "out", "∅", HintTone.WHITE)
                ),
                label = "ÉTATS"
            ),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    vca("ve", 0.40f, 0.34f, "pair"),
                    vca("vo", 0.40f, 0.72f, "impair"),
                    exit("out", 0.85f, 0.34f)
                ),
                listOf(
                    e("in", "ve"),
                    e("ve", "vo", "C/A", HintTone.CYAN, curve = 0.32f),
                    e("vo", "ve", "C/A", HintTone.CORAL, curve = 0.32f),
                    e("ve", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "lvl_20_four_base_gt" to listOf(
            pat(row(chip("≥1", HintTone.EMERALD), G, chip("• 0", HintTone.AMBER), T, ARR, OK), label = "RÈGLE"),
            pipe(
                step("C/A", "boucle C,A", HintTone.CYAN, HintNodeStyle.VALVE_CA),
                step("G/T", "G, T ou ∅", HintTone.EMERALD, HintNodeStyle.VALVE_GT),
                step("T → ✗", "rejet", HintTone.REJECT, HintNodeStyle.REJECT)
            ),
            graph(
                listOf(
                    entry("in", 0.09f, 0.54f),
                    vca("a1", 0.27f, 0.54f),
                    vgt("g1", 0.44f, 0.54f),
                    vca("a2", 0.62f, 0.54f),
                    vgt("g2", 0.78f, 0.54f),
                    exit("out", 0.92f, 0.54f)
                ),
                listOf(
                    e("in", "a1"),
                    e("a1", "a1", "C/A", HintTone.CYAN, curve = -0.8f),
                    e("a1", "g1", "∅"),
                    e("g1", "a2", "G", HintTone.EMERALD),
                    e("a2", "a2", "C/A", HintTone.CYAN, curve = -0.8f),
                    e("a2", "g2", "∅"),
                    e("g2", "a2", "G", HintTone.EMERALD, curve = 0.65f),
                    e("g2", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "lvl_21_flip_first" to listOf(
            pat(row(C, A, C, ARR, A, A, C), row(A, C, ARR, C, C)),
            pipe(
                step("1re base", "C↔A", HintTone.CYAN),
                step("+G", "marqueur", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("C/A", "recopier", HintTone.WHITE, HintNodeStyle.VALVE_CA),
                step("G/T", "retirer G", HintTone.EMERALD, HintNodeStyle.VALVE_GT),
                loopFrom = 2,
                loopTo = 2,
                loopLabel = "C→+C, A→+A"
            ),
            graph(
                listOf(
                    entry("in", 0.09f, 0.50f),
                    vca("v0", 0.24f, 0.50f, "1re"),
                    wdna("wa", 0.39f, 0.26f, "A", HintTone.CORAL),
                    wdna("wc", 0.39f, 0.74f, "C", HintTone.CYAN),
                    wdna("wg", 0.54f, 0.50f, "G", HintTone.EMERALD),
                    vca("vl", 0.70f, 0.50f),
                    vgt("vg", 0.82f, 0.50f),
                    exit("out", 0.93f, 0.50f)
                ),
                listOf(
                    e("in", "v0"),
                    e("v0", "wa", "C", HintTone.CYAN),
                    e("v0", "wc", "A", HintTone.CORAL),
                    e("wa", "wg"),
                    e("wc", "wg"),
                    e("wg", "vl"),
                    e("vl", "vl", "C/A", HintTone.WHITE, curve = -0.75f),
                    e("vl", "vg", "G", HintTone.EMERALD),
                    e("vg", "out", "G", HintTone.EMERALD)
                ),
                label = "CIRCUIT"
            )
        ),
        "lvl_22_no_triple" to listOf(
            pat(row(C, C, C, ARR, KO), row(A, A, A, ARR, KO), row(C, C, A, A, ARR, OK)),
            graph(
                listOf(
                    entry("in", 0.11f, 0.50f),
                    acc("s", 0.28f, 0.50f, "début"),
                    acc("c1", 0.50f, 0.26f, "1C"),
                    acc("c2", 0.76f, 0.26f, "2C"),
                    acc("a1", 0.50f, 0.74f, "1A"),
                    acc("a2", 0.76f, 0.74f, "2A")
                ),
                listOf(
                    e("in", "s"),
                    e("s", "c1", "C", HintTone.CYAN),
                    e("s", "a1", "A", HintTone.CORAL),
                    e("c1", "c2", "C", HintTone.CYAN),
                    e("a1", "a2", "A", HintTone.CORAL),
                    e("c1", "a1", "A", HintTone.CORAL, curve = 0.25f),
                    e("a1", "c1", "C", HintTone.CYAN, curve = 0.25f),
                    e("c2", "a1", "A", HintTone.CORAL, dashed = true),
                    e("a2", "c1", "C", HintTone.CYAN, dashed = true)
                ),
                label = "ÉTATS"
            ),
            pat(
                row(chip("2C", HintTone.CYAN), C, ARR, KO),
                row(chip("2A", HintTone.CORAL), A, ARR, KO),
                row(EMPTY, ARR, OK, prefix = "tous:"),
                label = "FIN"
            )
        ),
        "lvl_23_complement" to listOf(
            pat(row(C, ARR, G), row(G, ARR, C), row(A, ARR, T), row(T, ARR, A), label = "COMPLÉMENT"),
            pipe(
                step("Sentinelle", "motif rare", HintTone.AMBER),
                step("Lire", "C,A,G,T", HintTone.WHITE),
                step("Écrire", "G,T,C,A", HintTone.EMERALD),
                step("Nettoyer", "OUT", HintTone.EMERALD, HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 1,
                loopLabel = "boucle"
            ),
            pat(row(C, A, G, T, ARR, G, T, C, A), label = "EXEMPLE")
        ),

        // ─────────────────────────────────────────────────────────────────────
        // Pack Rosalind ADN (9 niveaux)
        // ─────────────────────────────────────────────────────────────────────
        "rs_01_rna" to listOf(
            pat(row(T, ARR, G, chip("• C,A,G inchangées", HintTone.WHITE)), label = "TRANSCRIPTION"),
            pat(row(G, T, chip("présents en entrée", HintTone.AMBER), ARR, chip("sentinelle double", HintTone.EMERALD)), label = "ATTENTION"),
            pipe(
                step("Marqueur", "fin", HintTone.AMBER),
                step("C/A + G/T", "lire", HintTone.WHITE),
                step("T → +G", "autres = id", HintTone.EMERALD),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 1,
                loopLabel = "boucle"
            )
        ),
        "rs_03_revc" to listOf(
            pat(row(C, A, G, T, ARR, chip("complément", HintTone.CYAN), ARR, A, C, T, G), label = "2 ÉTAPES"),
            pipe(
                step("Extraire", "dernière", HintTone.AMBER),
                step("Complém.", "C↔G A↔T", HintTone.CYAN),
                step("Empiler", "résultat", HintTone.EMERALD),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 0,
                loopLabel = "répéter"
            ),
            pat(row(C, ARR, G), row(G, ARR, C), row(A, ARR, T), row(T, ARR, A), label = "PAIRES")
        ),
        "rs_04_purines" to listOf(
            pat(row(A, G, A, ARR, OK), row(C, ARR, KO), row(T, ARR, KO)),
            pipe(
                step("C/A", "C→✗  A↺", HintTone.CORAL, HintNodeStyle.VALVE_CA),
                step("G/T", "T→✗  G↺", HintTone.EMERALD, HintNodeStyle.VALVE_GT),
                step("OUT", "∅", HintTone.EMERALD, HintNodeStyle.EXIT)
            ),
            graph(
                listOf(
                    entry("in", 0.11f, 0.56f),
                    vca("ca", 0.36f, 0.56f),
                    vgt("gt", 0.64f, 0.56f),
                    exit("out", 0.89f, 0.56f)
                ),
                listOf(
                    e("in", "ca"),
                    e("ca", "ca", "A", HintTone.CORAL, curve = -0.8f),
                    e("ca", "gt", "∅"),
                    e("gt", "ca", "G", HintTone.EMERALD, curve = 0.65f),
                    e("gt", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "rs_05_pyrim" to listOf(
            pat(row(C, T, C, ARR, OK), row(A, ARR, KO), row(G, ARR, KO)),
            pipe(
                step("C/A", "A→✗  C↺", HintTone.CYAN, HintNodeStyle.VALVE_CA),
                step("G/T", "G→✗  T↺", HintTone.AMBER, HintNodeStyle.VALVE_GT),
                step("OUT", "∅", HintTone.EMERALD, HintNodeStyle.EXIT)
            ),
            graph(
                listOf(
                    entry("in", 0.11f, 0.56f),
                    vca("ca", 0.36f, 0.56f),
                    vgt("gt", 0.64f, 0.56f),
                    exit("out", 0.89f, 0.56f)
                ),
                listOf(
                    e("in", "ca"),
                    e("ca", "ca", "C", HintTone.CYAN, curve = -0.8f),
                    e("ca", "gt", "∅"),
                    e("gt", "ca", "T", HintTone.AMBER, curve = 0.65f),
                    e("gt", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "rs_06_gc_even" to listOf(
            pat(row(chip("#(G+C) pair", HintTone.EMERALD), chip("• A,T neutres", HintTone.WHITE), ARR, OK), label = "RÈGLE"),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    acc("ev", 0.40f, 0.32f, "pair"),
                    st("od", 0.40f, 0.72f, "impair", HintTone.AMBER),
                    exit("out", 0.85f, 0.32f)
                ),
                listOf(
                    e("in", "ev"),
                    e("ev", "ev", "A/T", HintTone.CORAL, curve = -0.75f),
                    e("od", "od", "A/T", HintTone.AMBER, curve = 0.75f),
                    e("ev", "od", "C/G", HintTone.CYAN, curve = 0.3f),
                    e("od", "ev", "C/G", HintTone.EMERALD, curve = 0.3f),
                    e("ev", "out", "∅", HintTone.WHITE)
                ),
                label = "ÉTATS"
            ),
            pipe(
                step("C/A", "C: flip  A: reste", HintTone.CYAN, HintNodeStyle.VALVE_CA),
                step("G/T", "G: flip  T: reste", HintTone.EMERALD, HintNodeStyle.VALVE_GT),
                step("OUT", "si pair", HintTone.EMERALD, HintNodeStyle.EXIT)
            )
        ),
        "rs_07_atg" to listOf(
            pat(row(DOTS, A, T, G, DOTS, ARR, OK), row(A, A, T, G, ARR, OK)),
            graph(
                listOf(
                    entry("in", 0.10f, 0.56f),
                    st("s0", 0.28f, 0.56f, "0"),
                    st("sa", 0.48f, 0.56f, "A", HintTone.CORAL),
                    st("sat", 0.68f, 0.56f, "AT", HintTone.AMBER),
                    exit("out", 0.90f, 0.56f)
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "sa", "A", HintTone.CORAL),
                    e("sa", "sa", "A", HintTone.CORAL, curve = -0.8f),
                    e("sa", "sat", "T", HintTone.AMBER),
                    e("sat", "sa", "A", HintTone.CORAL, curve = 0.55f),
                    e("sat", "out", "G", HintTone.EMERALD)
                ),
                label = "ÉTATS"
            ),
            pat(row(chip("AT", HintTone.AMBER), chip("+", HintTone.NEUTRAL), A, ARR, chip("retour à « vu A »", HintTone.CORAL)), label = "CHEVAUCHEMENT")
        ),
        "rs_08_cpg" to listOf(
            pat(row(DOTS, C, G, DOTS, ARR, OK), row(G, C, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.12f, 0.56f),
                    st("s0", 0.36f, 0.56f, "rech"),
                    st("sc", 0.62f, 0.56f, "vu C", HintTone.CYAN),
                    exit("out", 0.88f, 0.56f)
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "sc", "C", HintTone.CYAN),
                    e("sc", "sc", "C", HintTone.CYAN, curve = -0.8f),
                    e("sc", "s0", "A/T", HintTone.CORAL, curve = 0.6f),
                    e("sc", "out", "G", HintTone.EMERALD)
                ),
                label = "ÉTATS"
            ),
            pat(row(chip("vu C", HintTone.CYAN), C, ARR, chip("reste vu C", HintTone.CYAN)), row(chip("vu C", HintTone.CYAN), G, ARR, OK), label = "TRANSITIONS")
        ),
        "rs_09_splc" to listOf(
            pat(row(C, G, A, T, C, ARR, C, A, C), label = "ÉPISSAGE"),
            pipe(
                step("C/A", "réécrire", HintTone.CYAN, HintNodeStyle.VALVE_CA),
                step("G/T", "supprimer", HintTone.REJECT, HintNodeStyle.VALVE_GT),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT),
                loopFrom = 1,
                loopTo = 0,
                loopLabel = "boucle"
            ),
            pat(row(chip("C→+C", HintTone.CYAN), chip("A→+A", HintTone.CORAL), chip("G,T→rien", HintTone.REJECT)), label = "ACTIONS")
        ),
        "rs_10_stop" to listOf(
            pat(row(DOTS, T, A, A, ARR, OK), row(DOTS, T, A, G, ARR, OK)),
            graph(
                listOf(
                    entry("in", 0.08f, 0.56f),
                    st("s0", 0.24f, 0.56f, "0"),
                    st("st", 0.42f, 0.56f, "T", HintTone.AMBER),
                    st("sta", 0.60f, 0.56f, "TA", HintTone.CORAL),
                    acc("ok", 0.78f, 0.56f, "STOP"),
                    exit("out", 0.93f, 0.56f)
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "st", "T", HintTone.AMBER),
                    e("st", "sta", "A", HintTone.CORAL),
                    e("sta", "ok", "A/G", HintTone.EMERALD),
                    e("ok", "st", "T", HintTone.AMBER, curve = 0.68f),
                    e("ok", "out", "∅", HintTone.WHITE)
                ),
                label = "ÉTATS"
            ),
            pat(row(chip("tout", HintTone.WHITE), T, ARR, chip("état T", HintTone.AMBER)), row(chip("TA", HintTone.CORAL), A, chip("/", HintTone.NEUTRAL), G, ARR, OK), label = "FIN")
        ),

        // ─────────────────────────────────────────────────────────────────────
        // Pack Automates (10 niveaux)
        // ─────────────────────────────────────────────────────────────────────
        "au_01_mod3" to listOf(
            pat(row(chip("b =", HintTone.NEUTRAL), chip("C=1 / A=0", HintTone.CYAN), ARR, chip("n ← 2n + b", HintTone.AMBER)), label = "HORNER"),
            graph(
                listOf(
                    entry("in", 0.10f, 0.34f),
                    acc("r0", 0.30f, 0.34f, "r=0"),
                    st("r1", 0.62f, 0.28f, "r=1", HintTone.CYAN),
                    st("r2", 0.46f, 0.76f, "r=2", HintTone.AMBER),
                    exit("out", 0.88f, 0.58f)
                ),
                listOf(
                    e("in", "r0"),
                    e("r0", "r0", "A", HintTone.CORAL, curve = -0.7f),
                    e("r0", "r1", "C", HintTone.CYAN, curve = -0.25f),
                    e("r1", "r0", "C", HintTone.CYAN, curve = 0.25f),
                    e("r1", "r2", "A", HintTone.CORAL, curve = 0.2f),
                    e("r2", "r1", "A", HintTone.CORAL, curve = 0.2f),
                    e("r2", "r2", "C", HintTone.CYAN, curve = 0.75f),
                    e("r0", "out", "∅", HintTone.WHITE, dashed = true)
                ),
                label = "MOD 3"
            ),
            pat(
                row(chip("0", HintTone.EMERALD), ARR, chip("A:0  C:1", HintTone.WHITE)),
                row(chip("1", HintTone.CYAN), ARR, chip("A:2  C:0", HintTone.WHITE)),
                row(chip("2", HintTone.AMBER), ARR, chip("A:1  C:2", HintTone.WHITE)),
                label = "TABLE"
            )
        ),
        "au_02_no_aa" to listOf(
            pat(row(DOTS, A, A, DOTS, ARR, KO), row(C, A, C, A, ARR, OK)),
            graph(
                listOf(
                    entry("in", 0.12f, 0.52f),
                    acc("s0", 0.38f, 0.52f, "ok"),
                    acc("sa", 0.64f, 0.52f, "vu A"),
                    rej("x", 0.88f, 0.52f)
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "s0", "C", HintTone.CYAN, curve = -0.8f),
                    e("s0", "sa", "A", HintTone.CORAL, curve = -0.3f),
                    e("sa", "s0", "C", HintTone.CYAN, curve = 0.35f),
                    e("sa", "x", "A", HintTone.CORAL)
                ),
                label = "ÉTATS"
            ),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    vca("v0", 0.36f, 0.50f),
                    vca("va", 0.62f, 0.50f, "vu A"),
                    exit("out", 0.88f, 0.32f),
                    rej("x", 0.88f, 0.72f)
                ),
                listOf(
                    e("in", "v0"),
                    e("v0", "v0", "C", HintTone.CYAN, curve = -0.8f),
                    e("v0", "va", "A", HintTone.CORAL, curve = -0.25f),
                    e("va", "v0", "C", HintTone.CYAN, curve = 0.35f),
                    e("va", "x", "A", HintTone.CORAL),
                    e("v0", "out", "∅", HintTone.WHITE, dashed = true),
                    e("va", "out", "∅", HintTone.WHITE, dashed = true)
                ),
                label = "CIRCUIT"
            )
        ),
        "au_03_even_c_odd_a" to listOf(
            pat(row(chip("C pair", HintTone.CYAN), chip("•", HintTone.NEUTRAL), chip("A impair", HintTone.CORAL), ARR, OK), label = "PARITÉ"),
            graph(
                listOf(
                    st("ee", 0.28f, 0.30f, "Cp Ap"),
                    acc("eo", 0.64f, 0.30f, "Cp Ai"),
                    st("oe", 0.28f, 0.74f, "Ci Ap", HintTone.CYAN),
                    st("oo", 0.64f, 0.74f, "Ci Ai", HintTone.CORAL),
                    exit("out", 0.90f, 0.30f)
                ),
                listOf(
                    e("ee", "eo", "A", HintTone.CORAL, curve = -0.25f),
                    e("eo", "ee", "A", HintTone.CORAL, curve = -0.25f),
                    e("oe", "oo", "A", HintTone.CORAL, curve = 0.25f),
                    e("oo", "oe", "A", HintTone.CORAL, curve = 0.25f),
                    e("ee", "oe", "C", HintTone.CYAN, curve = 0.25f),
                    e("oe", "ee", "C", HintTone.CYAN, curve = 0.25f),
                    e("eo", "oo", "C", HintTone.CYAN, curve = -0.25f),
                    e("oo", "eo", "C", HintTone.CYAN, curve = -0.25f),
                    e("eo", "out", "∅", HintTone.WHITE)
                ),
                label = "4 ÉTATS"
            ),
            pat(row(chip("Seul Cp Ai", HintTone.EMERALD), EMPTY, ARR, OK), label = "SORTIE")
        ),
        "au_04_double_blocks" to listOf(
            pat(row(C, C, A, A, C, C, ARR, OK), row(C, A, A, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.11f, 0.50f),
                    acc("s", 0.34f, 0.50f, "paire"),
                    st("wc", 0.64f, 0.26f, "att C", HintTone.CYAN),
                    st("wa", 0.64f, 0.74f, "att A", HintTone.CORAL),
                    exit("out", 0.89f, 0.50f)
                ),
                listOf(
                    e("in", "s"),
                    e("s", "wc", "C", HintTone.CYAN, curve = -0.25f),
                    e("wc", "s", "C", HintTone.CYAN, curve = -0.25f),
                    e("s", "wa", "A", HintTone.CORAL, curve = 0.25f),
                    e("wa", "s", "A", HintTone.CORAL, curve = 0.25f),
                    e("s", "out", "∅", HintTone.WHITE, dashed = true)
                ),
                label = "ÉTATS"
            ),
            pat(row(chip("att C", HintTone.CYAN), A, ARR, KO), row(chip("att A", HintTone.CORAL), C, ARR, KO), label = "REJET")
        ),
        "au_05_mod5" to listOf(
            pat(row(chip("r ← (2r + b) mod 5", HintTone.AMBER), chip("C=1 / A=0", HintTone.CYAN)), label = "HORNER"),
            graph(
                listOf(
                    acc("r0", 0.16f, 0.50f, "0"),
                    st("r1", 0.34f, 0.24f, "1"),
                    st("r2", 0.56f, 0.24f, "2"),
                    st("r3", 0.56f, 0.76f, "3"),
                    st("r4", 0.34f, 0.76f, "4"),
                    exit("out", 0.88f, 0.50f)
                ),
                listOf(
                    e("r0", "r1", "C", HintTone.CYAN),
                    e("r1", "r2", "A", HintTone.CORAL),
                    e("r1", "r3", "C", HintTone.CYAN),
                    e("r2", "r4", "A", HintTone.CORAL),
                    e("r2", "r0", "C", HintTone.CYAN),
                    e("r3", "r1", "A", HintTone.CORAL),
                    e("r3", "r2", "C", HintTone.CYAN),
                    e("r4", "r3", "A", HintTone.CORAL),
                    e("r0", "out", "∅", HintTone.WHITE, dashed = true)
                ),
                label = "MOD 5"
            ),
            pat(
                row(chip("0→(0,1)", HintTone.EMERALD), chip("1→(2,3)", HintTone.WHITE), chip("2→(4,0)", HintTone.WHITE)),
                row(chip("3→(1,2)", HintTone.WHITE), chip("4→(3,4)", HintTone.WHITE)),
                label = "TABLE (A,C)"
            )
        ),
        "au_06_third_last" to listOf(
            pat(row(DOTS, C, chip("?", HintTone.WHITE), chip("?", HintTone.WHITE), EMPTY, ARR, OK), label = "3 DERNIÈRES"),
            pat(row(chip("(b₁,b₂,b₃)", HintTone.CYAN), chip("+ x", HintTone.AMBER), ARR, chip("(b₂,b₃,x)", HintTone.EMERALD)), label = "DÉCALAGE"),
            pat(
                row(C, C, C, OK, prefix = "✓"), row(C, C, A, OK, prefix = "✓"),
                row(C, A, C, OK, prefix = "✓"), row(C, A, A, OK, prefix = "✓"),
                label = "4 ÉTATS ACCEPTANTS"
            )
        ),
        "au_07_more_c" to listOf(
            pat(row(chip("#C > #A", HintTone.CYAN), ARR, OK), row(C, A, ARR, KO)),
            pipe(
                step("+G", "repère", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("Lire", "C ou A", HintTone.WHITE),
                step("Opposée", "annuler", HintTone.CORAL),
                step("Reste C ?", "OUT", HintTone.EMERALD, HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 0,
                loopLabel = "tour"
            ),
            pat(
                row(A, chip("sans C", HintTone.CYAN), ARR, KO),
                row(C, chip("sans A", HintTone.CORAL), ARR, OK),
                label = "ARRÊT"
            )
        ),
        "au_08_add_2" to listOf(
            pat(row(chip("+2", HintTone.EMERALD), chip("=", HintTone.NEUTRAL), chip("+1 dès le 2e bit", HintTone.CYAN)), label = "BINAIRE"),
            pipe(
                step("Inverser", "LSB tête", HintTone.AMBER),
                step("Garder", "bit 1", HintTone.WHITE),
                step("+1", "reste", HintTone.CYAN),
                step("Inverser", "OUT", HintTone.EMERALD, HintNodeStyle.EXIT)
            ),
            pat(row(chip("bit 1 intact", HintTone.WHITE), chip("• +1 sur bits 2..n", HintTone.EMERALD)), label = "ASTUCE")
        ),
        "au_09_duplicate" to listOf(
            pat(row(C, A, C, ARR, C, C, A, A, C, C), label = "DOUBLER"),
            pipe(
                step("IN", style = HintNodeStyle.ENTRY),
                step("+G", "fin", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("C/A", "2×", HintTone.CYAN, HintNodeStyle.VALVE_CA),
                step("G/T", "retirer G", HintTone.EMERALD, HintNodeStyle.VALVE_GT),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 2,
                loopLabel = "C→CC, A→AA"
            ),
            graph(
                listOf(
                    entry("in", 0.08f, 0.50f),
                    wdna("wg", 0.22f, 0.50f, "G", HintTone.EMERALD),
                    vca("v", 0.42f, 0.50f),
                    wdna("c1", 0.36f, 0.18f, "C", HintTone.CYAN),
                    wdna("c2", 0.52f, 0.18f, "C", HintTone.CYAN),
                    wdna("a1", 0.36f, 0.82f, "A", HintTone.CORAL),
                    wdna("a2", 0.52f, 0.82f, "A", HintTone.CORAL),
                    vgt("vg", 0.72f, 0.50f),
                    exit("out", 0.91f, 0.50f)
                ),
                listOf(
                    e("in", "wg"), e("wg", "v"),
                    e("v", "c1", "C", HintTone.CYAN), e("c1", "c2"), e("c2", "v"),
                    e("v", "a1", "A", HintTone.CORAL), e("a1", "a2"), e("a2", "v"),
                    e("v", "vg", "G", HintTone.EMERALD), e("vg", "out", "G", HintTone.EMERALD)
                ),
                label = "CIRCUIT"
            )
        ),
        "au_10_dyck" to listOf(
            pat(row(C, chip("=", HintTone.NEUTRAL), chip("(", HintTone.CYAN), chip("•", HintTone.NEUTRAL), A, chip("=", HintTone.NEUTRAL), chip(")", HintTone.CORAL)), label = "PARENTHÈSES"),
            pat(row(C, C, A, A, ARR, C, A, ARR, EMPTY, OK), label = "RÉDUCTION CA"),
            pipe(
                step("+G", "début", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("C suivi A", "supprimer", HintTone.AMBER),
                step("Rien ?", "vérif ∅", HintTone.CYAN),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT),
                loopFrom = 1,
                loopTo = 0,
                loopLabel = "répéter"
            )
        ),

        // ─────────────────────────────────────────────────────────────────────
        // Pack Protéines (8 niveaux de synthèse protéique)
        // ─────────────────────────────────────────────────────────────────────
        "pr_01_dipeptide" to listOf(
            pat(row(C, ARR, M), row(A, ARR, K), label = "TRADUCTION"),
            graph(
                listOf(
                    entry("in", 0.14f, 0.50f),
                    vca("v", 0.48f, 0.50f),
                    wprot("wm", 0.48f, 0.18f, ProteinElement.M),
                    wprot("wk", 0.48f, 0.82f, ProteinElement.K),
                    exit("out", 0.86f, 0.50f)
                ),
                listOf(
                    e("in", "v"),
                    e("v", "wm", "C", HintTone.CYAN, curve = -0.3f),
                    e("wm", "v", "", HintTone.VIOLET, curve = -0.3f),
                    e("v", "wk", "A", HintTone.CORAL, curve = 0.3f),
                    e("wk", "v", "", HintTone.VIOLET, curve = 0.3f),
                    e("v", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            ),
            pat(row(C, A, C, ARR, M, K, M), label = "EXEMPLE")
        ),
        "pr_02_signal_met" to listOf(
            pat(row(chip("toujours", HintTone.VIOLET), M, chip("en tête", HintTone.WHITE)), row(G, ARR, L), row(T, ARR, S)),
            pipe(
                step("IN", style = HintNodeStyle.ENTRY),
                step("+M", "signal", HintTone.VIOLET, HintNodeStyle.WRITER_PROTEIN),
                step("C/A", "ignorer", HintTone.CYAN, HintNodeStyle.VALVE_CA),
                step("G/T", "G→L T→S", HintTone.EMERALD, HintNodeStyle.VALVE_GT),
                step("OUT", "∅", HintTone.EMERALD, HintNodeStyle.EXIT)
            ),
            graph(
                listOf(
                    entry("in", 0.09f, 0.54f),
                    wprot("wm", 0.25f, 0.54f, ProteinElement.M),
                    vca("ca", 0.45f, 0.54f),
                    vgt("gt", 0.66f, 0.54f),
                    wprot("wl", 0.66f, 0.18f, ProteinElement.L),
                    wprot("ws", 0.66f, 0.86f, ProteinElement.S),
                    exit("out", 0.90f, 0.54f)
                ),
                listOf(
                    e("in", "wm"), e("wm", "ca"),
                    e("ca", "ca", "C/A", HintTone.CYAN, curve = -0.75f),
                    e("ca", "gt", "∅"),
                    e("gt", "wl", "G", HintTone.EMERALD), e("wl", "ca", "", HintTone.VIOLET, curve = -0.35f),
                    e("gt", "ws", "T", HintTone.AMBER), e("ws", "ca", "", HintTone.VIOLET, curve = 0.35f),
                    e("gt", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "pr_03_codons_base" to listOf(
            pat(row(C, C, ARR, P), row(C, A, ARR, S), row(A, C, ARR, L), row(A, A, ARR, K), label = "CODONS ×2"),
            graph(
                listOf(
                    entry("in", 0.09f, 0.50f),
                    vca("r", 0.27f, 0.50f, "1re"),
                    vca("vc", 0.54f, 0.28f, "C…"),
                    vca("va", 0.54f, 0.72f, "A…"),
                    wprot("wp", 0.82f, 0.14f, ProteinElement.P),
                    wprot("ws", 0.82f, 0.38f, ProteinElement.S),
                    wprot("wl", 0.82f, 0.62f, ProteinElement.L),
                    wprot("wk", 0.82f, 0.86f, ProteinElement.K)
                ),
                listOf(
                    e("in", "r"),
                    e("r", "vc", "C", HintTone.CYAN),
                    e("r", "va", "A", HintTone.CORAL),
                    e("vc", "wp", "C", HintTone.CYAN),
                    e("vc", "ws", "A", HintTone.CORAL),
                    e("va", "wl", "C", HintTone.CYAN),
                    e("va", "wk", "A", HintTone.CORAL)
                ),
                label = "ARBRE"
            ),
            pat(row(P, chip("/", HintTone.NEUTRAL), S, chip("/", HintTone.NEUTRAL), L, chip("/", HintTone.NEUTRAL), K, ARR, chip("retour 1er C/A", HintTone.CYAN)), label = "BOUCLE")
        ),
        "pr_04_start_atg" to listOf(
            pat(row(DOTS, A, T, G, ARR, M, chip("puis traduire", HintTone.VIOLET)), row(chip("sans ATG", HintTone.REJECT), ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.08f, 0.56f),
                    st("s0", 0.22f, 0.56f, "0"),
                    st("sa", 0.38f, 0.56f, "A", HintTone.CORAL),
                    st("sat", 0.54f, 0.56f, "AT", HintTone.AMBER),
                    wprot("wm", 0.72f, 0.56f, ProteinElement.M),
                    acc("tr", 0.89f, 0.56f, "trad")
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "sa", "A", HintTone.CORAL),
                    e("sa", "sat", "T", HintTone.AMBER),
                    e("sat", "sa", "A", HintTone.CORAL, curve = 0.6f),
                    e("sat", "wm", "G", HintTone.EMERALD),
                    e("wm", "tr")
                ),
                label = "INITIATION"
            ),
            pat(row(C, ARR, P), row(T, ARR, F), row(A, chip("/", HintTone.NEUTRAL), G, ARR, chip("ignorées", HintTone.NEUTRAL)), label = "ÉLONGATION")
        ),
        "pr_05_ribosome" to listOf(
            pat(
                row(C, ARR, P), row(G, ARR, L), row(A, A, ARR, K),
                row(A, T, G, ARR, M), row(T, T, ARR, F), row(T, G, ARR, W),
                label = "CODE PRÉFIXE"
            ),
            graph(
                listOf(
                    vca("r", 0.20f, 0.50f, "C/A"),
                    vgt("rg", 0.42f, 0.50f, "G/T"),
                    wprot("wp", 0.20f, 0.16f, ProteinElement.P),
                    wprot("wl", 0.42f, 0.16f, ProteinElement.L),
                    st("ba", 0.20f, 0.84f, "A…", HintTone.CORAL),
                    st("bt", 0.68f, 0.50f, "T…", HintTone.AMBER),
                    wprot("wf", 0.88f, 0.30f, ProteinElement.F),
                    wprot("ww", 0.88f, 0.72f, ProteinElement.W)
                ),
                listOf(
                    e("r", "wp", "C", HintTone.CYAN),
                    e("r", "ba", "A", HintTone.CORAL),
                    e("r", "rg", "∅"),
                    e("rg", "wl", "G", HintTone.EMERALD),
                    e("rg", "bt", "T", HintTone.AMBER),
                    e("bt", "wf", "T", HintTone.AMBER),
                    e("bt", "ww", "G", HintTone.EMERALD)
                ),
                label = "ARBRE"
            ),
            pat(row(chip("A…", HintTone.CORAL), A, ARR, K), row(chip("A…", HintTone.CORAL), T, G, ARR, M), label = "BRANCHE A")
        ),
        "pr_06_stop" to listOf(
            pat(row(C, ARR, P), row(A, ARR, K), row(G, ARR, L), row(T, ARR, W, chip("STOP", HintTone.REJECT))),
            pipe(
                step("C/A", "C→P A→K", HintTone.CYAN, HintNodeStyle.VALVE_CA),
                step("G/T", "G→L", HintTone.EMERALD, HintNodeStyle.VALVE_GT),
                step("+W", "sur T", HintTone.VIOLET, HintNodeStyle.WRITER_PROTEIN),
                step("OUT", "direct", HintTone.EMERALD, HintNodeStyle.EXIT)
            ),
            graph(
                listOf(
                    entry("in", 0.09f, 0.54f),
                    vca("ca", 0.28f, 0.54f),
                    vgt("gt", 0.50f, 0.54f),
                    wprot("ww", 0.72f, 0.54f, ProteinElement.W),
                    exit("out", 0.91f, 0.54f)
                ),
                listOf(
                    e("in", "ca"),
                    e("ca", "ca", "C→P A→K", HintTone.CYAN, curve = -0.8f),
                    e("ca", "gt", "∅"),
                    e("gt", "ca", "G→L", HintTone.EMERALD, curve = 0.65f),
                    e("gt", "ww", "T", HintTone.AMBER),
                    e("ww", "out")
                ),
                label = "CIRCUIT"
            )
        ),
        "pr_07_disulfide" to listOf(
            pat(row(C, ARR, P), row(A, ARR, K), row(T, ARR, F), row(G, G, ARR, W), row(G, ARR, SS, H), label = "RÈGLES"),
            graph(
                listOf(
                    entry("in", 0.11f, 0.50f),
                    acc("norm", 0.36f, 0.50f, "norm"),
                    st("vg", 0.68f, 0.50f, "vu G", HintTone.EMERALD),
                    exit("out", 0.90f, 0.50f)
                ),
                listOf(
                    e("in", "norm"),
                    e("norm", "norm", "C/A/T", HintTone.CYAN, curve = -0.8f),
                    e("norm", "vg", "G", HintTone.EMERALD, curve = -0.25f),
                    e("vg", "norm", "G→W", HintTone.VIOLET, curve = 0.35f),
                    e("vg", "out", "∅→S-S H", HintTone.AMBER)
                ),
                label = "ÉTATS"
            ),
            pat(row(chip("vu G", HintTone.EMERALD), chip("+ C/A/T/∅", HintTone.WHITE), ARR, SS, H, chip("puis base", HintTone.CYAN)), label = "PONT S-S")
        ),
        "pr_08_complexe" to listOf(
            pipe(
                step("1. ATG", "init", HintTone.AMBER),
                step("+M", "start", HintTone.VIOLET, HintNodeStyle.WRITER_PROTEIN),
                step("2. Traduire", "corps", HintTone.CYAN),
                step("TA → S", "STOP", HintTone.EMERALD, HintNodeStyle.EXIT)
            ),
            graph(
                listOf(
                    acc("norm", 0.24f, 0.50f, "norm"),
                    st("vg", 0.56f, 0.26f, "vu G", HintTone.EMERALD),
                    st("vt", 0.56f, 0.74f, "vu T", HintTone.AMBER),
                    exit("out", 0.88f, 0.74f)
                ),
                listOf(
                    e("norm", "vg", "G", HintTone.EMERALD),
                    e("vg", "norm", "G→S-S", HintTone.WHITE, curve = -0.35f),
                    e("vg", "vt", "T→L", HintTone.AMBER),
                    e("norm", "vt", "T", HintTone.AMBER),
                    e("vt", "norm", "autre→F", HintTone.VIOLET, curve = 0.35f),
                    e("vt", "out", "A→S", HintTone.EMERALD)
                ),
                label = "CORPS"
            ),
            pat(row(G, T, A, ARR, L, S, chip("STOP", HintTone.REJECT)), row(G, G, ARR, SS), label = "CAS CLÉS")
        )
    )

    val byLevelId: Map<String, List<VisualHintDiagram>> = mainPacks + ClassicVisualHints.byLevelId

    fun forLevel(levelId: String): List<VisualHintDiagram> = byLevelId[levelId].orEmpty()
}
