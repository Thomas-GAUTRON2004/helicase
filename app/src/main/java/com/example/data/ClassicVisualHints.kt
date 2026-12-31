package com.example.data

import com.example.data.Vh.A
import com.example.data.Vh.ARR
import com.example.data.Vh.C
import com.example.data.Vh.DOTS
import com.example.data.Vh.EMPTY
import com.example.data.Vh.G
import com.example.data.Vh.KO
import com.example.data.Vh.OK
import com.example.data.Vh.T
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
import com.example.model.HintNodeStyle
import com.example.model.HintTone
import com.example.model.VisualHintDiagram

/**
 * Indices visuels pour les 31 niveaux du pack Classique Manufactoria.
 */
internal object ClassicVisualHints {

    val byLevelId: Map<String, List<VisualHintDiagram>> = mapOf(
        "cl_01_robotoast" to listOf(
            pat(row(DOTS, ARR, OK), row(EMPTY, ARR, OK), label = "RÈGLE"),
            graph(
                listOf(entry("in", 0.16f, 0.50f), exit("out", 0.84f, 0.50f)),
                listOf(e("in", "out", "tout", HintTone.WHITE)),
                label = "CIRCUIT"
            )
        ),
        "cl_02_robocoffee" to listOf(
            pat(row(C, DOTS, ARR, OK), row(A, DOTS, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.14f, 0.50f),
                    vca("v", 0.48f, 0.50f),
                    exit("out", 0.85f, 0.30f),
                    rej("x", 0.85f, 0.72f)
                ),
                listOf(
                    e("in", "v"),
                    e("v", "out", "C", HintTone.CYAN),
                    e("v", "x", "A / ∅", HintTone.CORAL)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_03_robolamp" to listOf(
            pat(row(chip("≥ 3×", HintTone.CYAN), C, ARR, OK), row(C, A, C, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.10f, 0.54f),
                    vca("s0", 0.28f, 0.54f, "0C"),
                    vca("s1", 0.48f, 0.54f, "1C"),
                    vca("s2", 0.68f, 0.54f, "2C"),
                    exit("out", 0.89f, 0.54f)
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "s0", "A", HintTone.CORAL, curve = -0.8f),
                    e("s1", "s1", "A", HintTone.CORAL, curve = -0.8f),
                    e("s2", "s2", "A", HintTone.CORAL, curve = -0.8f),
                    e("s0", "s1", "C", HintTone.CYAN),
                    e("s1", "s2", "C", HintTone.CYAN),
                    e("s2", "out", "C", HintTone.CYAN)
                ),
                label = "CIRCUIT"
            ),
            graph(
                listOf(
                    entry("in", 0.12f, 0.56f),
                    vca("c1", 0.32f, 0.56f),
                    vca("c2", 0.52f, 0.56f),
                    vca("c3", 0.72f, 0.56f),
                    exit("out", 0.90f, 0.56f)
                ),
                listOf(
                    e("in", "c1"),
                    e("c1", "c1", "A", HintTone.CORAL, curve = -0.8f),
                    e("c2", "c2", "A", HintTone.CORAL, curve = -0.8f),
                    e("c3", "c3", "A", HintTone.CORAL, curve = -0.8f),
                    e("c1", "c2", "C", HintTone.CYAN),
                    e("c2", "c3", "C", HintTone.CYAN),
                    e("c3", "out", "C", HintTone.CYAN)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_04_robofish" to listOf(
            pat(row(C, C, C, ARR, OK), row(EMPTY, ARR, OK), row(DOTS, A, DOTS, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.14f, 0.56f),
                    vca("v", 0.48f, 0.56f),
                    exit("out", 0.85f, 0.38f),
                    rej("x", 0.85f, 0.76f)
                ),
                listOf(
                    e("in", "v"),
                    e("v", "v", "C", HintTone.CYAN, curve = -0.85f),
                    e("v", "out", "∅", HintTone.WHITE),
                    e("v", "x", "A", HintTone.CORAL)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_05_robobugs" to listOf(
            pat(row(C, A, C, A, ARR, OK), row(EMPTY, ARR, OK), row(C, C, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    acc("s", 0.32f, 0.50f, "début"),
                    acc("wc", 0.62f, 0.28f, "att C"),
                    acc("wa", 0.62f, 0.72f, "att A"),
                    exit("out", 0.88f, 0.50f)
                ),
                listOf(
                    e("in", "s"),
                    e("s", "wa", "C", HintTone.CYAN),
                    e("s", "wc", "A", HintTone.CORAL),
                    e("wc", "wa", "C", HintTone.CYAN, curve = 0.28f),
                    e("wa", "wc", "A", HintTone.CORAL, curve = 0.28f),
                    e("wc", "out", "∅", HintTone.WHITE, dashed = true),
                    e("wa", "out", "∅", HintTone.WHITE, dashed = true)
                ),
                label = "ÉTATS"
            ),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    vca("v0", 0.32f, 0.50f, "C/A"),
                    vca("vc", 0.60f, 0.28f, "att C"),
                    vca("va", 0.60f, 0.72f, "att A"),
                    exit("out", 0.88f, 0.50f)
                ),
                listOf(
                    e("in", "v0"),
                    e("v0", "va", "C", HintTone.CYAN),
                    e("v0", "vc", "A", HintTone.CORAL),
                    e("vc", "va", "C", HintTone.CYAN, curve = 0.28f),
                    e("va", "vc", "A", HintTone.CORAL, curve = 0.28f),
                    e("v0", "out", "∅", HintTone.WHITE, dashed = true),
                    e("vc", "out", "∅", HintTone.WHITE, dashed = true),
                    e("va", "out", "∅", HintTone.WHITE, dashed = true)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_06_robocats" to listOf(
            pat(row(DOTS, C, C, ARR, OK), row(DOTS, C, A, ARR, KO)),
            graph(
                listOf(
                    entry("in", 0.10f, 0.56f),
                    st("s0", 0.29f, 0.56f, "0C"),
                    st("s1", 0.50f, 0.56f, "1C", HintTone.CYAN),
                    acc("s2", 0.71f, 0.56f, "≥2C"),
                    exit("out", 0.90f, 0.56f)
                ),
                listOf(
                    e("in", "s0"),
                    e("s0", "s0", "A", HintTone.CORAL, curve = -0.8f),
                    e("s0", "s1", "C", HintTone.CYAN),
                    e("s1", "s2", "C", HintTone.CYAN),
                    e("s2", "s2", "C", HintTone.CYAN, curve = -0.8f),
                    e("s1", "s0", "A", HintTone.CORAL, curve = 0.55f),
                    e("s2", "s0", "A", HintTone.CORAL, curve = 0.75f),
                    e("s2", "out", "∅", HintTone.WHITE)
                ),
                label = "ÉTATS"
            ),
            graph(
                listOf(
                    entry("in", 0.10f, 0.56f),
                    vca("c0", 0.29f, 0.56f, "0C"),
                    vca("c1", 0.50f, 0.56f, "1C"),
                    vca("c2", 0.71f, 0.56f, "≥2C"),
                    exit("out", 0.90f, 0.56f)
                ),
                listOf(
                    e("in", "c0"),
                    e("c0", "c0", "A", HintTone.CORAL, curve = -0.8f),
                    e("c0", "c1", "C", HintTone.CYAN),
                    e("c1", "c2", "C", HintTone.CYAN),
                    e("c2", "c2", "C", HintTone.CYAN, curve = -0.8f),
                    e("c1", "c0", "A", HintTone.CORAL, curve = 0.55f),
                    e("c2", "c0", "A", HintTone.CORAL, curve = 0.75f),
                    e("c2", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_07_robobears" to listOf(
            pat(row(C, DOTS, C, ARR, OK), row(A, DOTS, A, ARR, OK), row(C, DOTS, A, ARR, KO)),
            pat(row(EMPTY, ARR, OK), row(C, ARR, OK), row(A, ARR, OK), label = "CAS BASE"),
            graph(
                listOf(
                    entry("in", 0.11f, 0.50f),
                    acc("s", 0.27f, 0.50f, "C/A"),
                    acc("cc", 0.52f, 0.26f, "C…C"),
                    st("ca", 0.72f, 0.26f, "C…A", HintTone.CORAL),
                    acc("aa", 0.52f, 0.74f, "A…A"),
                    st("ac", 0.72f, 0.74f, "A…C", HintTone.CYAN),
                    exit("out", 0.90f, 0.50f)
                ),
                listOf(
                    e("in", "s"),
                    e("s", "cc", "C", HintTone.CYAN),
                    e("s", "aa", "A", HintTone.CORAL),
                    e("cc", "ca", "A", HintTone.CORAL, curve = -0.3f),
                    e("ca", "cc", "C", HintTone.CYAN, curve = 0.3f),
                    e("aa", "ac", "C", HintTone.CYAN, curve = 0.3f),
                    e("ac", "aa", "A", HintTone.CORAL, curve = -0.3f),
                    e("cc", "out", "∅", HintTone.WHITE, dashed = true),
                    e("aa", "out", "∅", HintTone.WHITE, dashed = true)
                ),
                label = "ÉTATS"
            )
        ),
        "cl_08_rccars" to listOf(
            pat(row(chip("FIFO", HintTone.AMBER), chip("Tête", HintTone.WHITE), ARR, chip("Fin", HintTone.EMERALD)), label = "MODÈLE"),
            graph(
                listOf(
                    entry("in", 0.14f, 0.50f),
                    vca("v", 0.42f, 0.50f),
                    wdna("wc", 0.68f, 0.26f, "C", HintTone.CYAN),
                    wdna("wa", 0.68f, 0.74f, "A", HintTone.CORAL),
                    exit("out", 0.90f, 0.50f)
                ),
                listOf(
                    e("in", "v"),
                    e("v", "wc", "C", HintTone.CYAN),
                    e("v", "wa", "A", HintTone.CORAL),
                    e("v", "out", "∅", HintTone.WHITE, dashed = true),
                    e("wc", "out"),
                    e("wa", "out")
                ),
                label = "CIRCUIT"
            ),
            graph(
                listOf(
                    entry("in", 0.14f, 0.50f),
                    vca("v", 0.40f, 0.50f),
                    wdna("wc", 0.66f, 0.28f, "C", HintTone.CYAN),
                    wdna("wa", 0.66f, 0.72f, "A", HintTone.CORAL),
                    exit("out", 0.89f, 0.50f)
                ),
                listOf(
                    e("in", "v"),
                    e("v", "wc", "C", HintTone.CYAN),
                    e("v", "wa", "A", HintTone.CORAL),
                    e("wc", "out"),
                    e("wa", "out")
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_09_robocars" to listOf(
            pat(row(C, ARR, G), row(A, ARR, T), label = "SUBSTITUTION"),
            pat(row(G, T, chip("non lus par", HintTone.NEUTRAL), chip("C/A", HintTone.WHITE), ARR, chip("sortie ∅", HintTone.EMERALD)), label = "ASTUCE"),
            graph(
                listOf(
                    entry("in", 0.14f, 0.50f),
                    vca("v", 0.44f, 0.50f),
                    wdna("wg", 0.44f, 0.18f, "G", HintTone.EMERALD),
                    wdna("wt", 0.44f, 0.82f, "T", HintTone.AMBER),
                    exit("out", 0.86f, 0.50f)
                ),
                listOf(
                    e("in", "v"),
                    e("v", "wg", "C", HintTone.CYAN, curve = -0.3f),
                    e("wg", "v", "", HintTone.EMERALD, curve = -0.3f),
                    e("v", "wt", "A", HintTone.CORAL, curve = 0.3f),
                    e("wt", "v", "", HintTone.AMBER, curve = 0.3f),
                    e("v", "out", "plus C/A", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_10_robostilts" to listOf(
            pat(row(chip("IN", HintTone.WHITE), C, A, ARR, G, C, A, T), label = "OBJECTIF"),
            pipe(
                step("IN", style = HintNodeStyle.ENTRY),
                step("+G", "repère", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("C/A", "tour", style = HintNodeStyle.VALVE_CA),
                step("+T", "fin", HintTone.AMBER, HintNodeStyle.WRITER_DNA),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 2,
                loopLabel = "C→+C, A→+A"
            ),
            graph(
                listOf(
                    entry("in", 0.10f, 0.50f),
                    wdna("wg", 0.28f, 0.50f, "G", HintTone.EMERALD),
                    vca("v", 0.52f, 0.50f),
                    wdna("wc", 0.52f, 0.18f, "C", HintTone.CYAN),
                    wdna("wa", 0.52f, 0.82f, "A", HintTone.CORAL),
                    wdna("wt", 0.75f, 0.50f, "T", HintTone.AMBER),
                    exit("out", 0.92f, 0.50f)
                ),
                listOf(
                    e("in", "wg"),
                    e("wg", "v"),
                    e("v", "wc", "C", HintTone.CYAN, curve = -0.3f),
                    e("wc", "v", "", HintTone.CYAN, curve = -0.3f),
                    e("v", "wa", "A", HintTone.CORAL, curve = 0.3f),
                    e("wa", "v", "", HintTone.CORAL, curve = 0.3f),
                    e("v", "wt", "G", HintTone.EMERALD),
                    e("wt", "out")
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_11_milidogs" to listOf(
            pat(row(chip("C=1", HintTone.CYAN), chip("A=0", HintTone.CORAL), chip("→ fin", HintTone.NEUTRAL), C, ARR, OK), label = "IMPAIR"),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    st("pair", 0.38f, 0.32f, "pair", HintTone.CORAL),
                    acc("imp", 0.64f, 0.62f, "impair"),
                    exit("out", 0.88f, 0.62f)
                ),
                listOf(
                    e("in", "pair"),
                    e("pair", "pair", "A", HintTone.CORAL, curve = -0.7f),
                    e("pair", "imp", "C", HintTone.CYAN, curve = 0.25f),
                    e("imp", "pair", "A", HintTone.CORAL, curve = 0.25f),
                    e("imp", "imp", "C", HintTone.CYAN, curve = 0.75f),
                    e("imp", "out", "∅", HintTone.WHITE)
                ),
                label = "ÉTATS"
            ),
            graph(
                listOf(
                    entry("in", 0.12f, 0.50f),
                    vca("vp", 0.38f, 0.34f, "pair"),
                    vca("vi", 0.64f, 0.62f, "impair"),
                    exit("out", 0.89f, 0.62f)
                ),
                listOf(
                    e("in", "vp"),
                    e("vp", "vp", "A", HintTone.CORAL, curve = -0.7f),
                    e("vp", "vi", "C", HintTone.CYAN, curve = 0.25f),
                    e("vi", "vp", "A", HintTone.CORAL, curve = 0.25f),
                    e("vi", "vi", "C", HintTone.CYAN, curve = 0.75f),
                    e("vi", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_12_soldiers" to listOf(
            pat(row(chip("×8", HintTone.AMBER), chip("=", HintTone.NEUTRAL), chip("décalage", HintTone.NEUTRAL), A, A, A), label = "BINAIRE"),
            pat(row(chip("IN", HintTone.WHITE), ARR, chip("+A", HintTone.CORAL), ARR, chip("+A", HintTone.CORAL), ARR, chip("+A", HintTone.CORAL), ARR, chip("OUT", HintTone.EMERALD)), label = "LIGNE"),
            graph(
                listOf(
                    entry("in", 0.10f, 0.50f),
                    wdna("a1", 0.30f, 0.50f, "A", HintTone.CORAL),
                    wdna("a2", 0.50f, 0.50f, "A", HintTone.CORAL),
                    wdna("a3", 0.70f, 0.50f, "A", HintTone.CORAL),
                    exit("out", 0.90f, 0.50f)
                ),
                listOf(e("in", "a1"), e("a1", "a2"), e("a2", "a3"), e("a3", "out")),
                label = "CIRCUIT"
            )
        ),
        "cl_13_officers" to listOf(
            pat(row(chip("bits", HintTone.NEUTRAL), chip("LSB ←", HintTone.AMBER), chip("+1", HintTone.EMERALD)), label = "IDÉE"),
            pipe(
                step("Inverser", "G/T", HintTone.EMERALD),
                step("Retenue", "0→1 / 1→0", HintTone.CYAN),
                step("Inverser", "C/A", HintTone.AMBER),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT)
            ),
            pat(
                row(T, ARR, C, chip("stop", HintTone.EMERALD), prefix = "ret:"),
                row(G, ARR, A, chip("continuer", HintTone.AMBER), prefix = "ret:"),
                row(EMPTY, ARR, C, chip("fin", HintTone.CYAN), prefix = "ret:"),
                label = "RETENUE"
            )
        ),
        "cl_14_generals" to listOf(
            pat(row(chip("bits", HintTone.NEUTRAL), chip("LSB ←", HintTone.AMBER), chip("−1", HintTone.CORAL)), label = "IDÉE"),
            pipe(
                step("Inverser", "G/T", HintTone.EMERALD),
                step("Emprunt", "0→1 / 1→0", HintTone.CORAL),
                step("Inverser", "C/A", HintTone.AMBER),
                step("Trim A", "en tête", HintTone.CYAN)
            ),
            pat(
                row(C, chip("00…", HintTone.NEUTRAL), ARR, chip("suppr. A", HintTone.CORAL)),
                row(A, chip("(zéro)", HintTone.NEUTRAL), ARR, A, OK),
                label = "ZÉROS"
            )
        ),
        "cl_15_robotanks" to listOf(
            pat(row(chip("≥ 16", HintTone.AMBER), chip("⇔", HintTone.NEUTRAL), C, chip("+ 4 bits", HintTone.CYAN), ARR, OK), label = "BINAIRE"),
            pat(row(A, A, chip("ignorés", HintTone.NEUTRAL), ARR, C, chip("départ", HintTone.CYAN)), label = "TÊTE"),
            graph(
                listOf(
                    entry("in", 0.09f, 0.56f),
                    vca("z", 0.24f, 0.56f, "0"),
                    vca("b1", 0.40f, 0.56f, "1"),
                    vca("b2", 0.54f, 0.56f, "2"),
                    vca("b3", 0.68f, 0.56f, "3"),
                    vca("b4", 0.80f, 0.56f, "4"),
                    exit("out", 0.92f, 0.56f)
                ),
                listOf(
                    e("in", "z"),
                    e("z", "z", "A", HintTone.CORAL, curve = -0.8f),
                    e("z", "b1", "C", HintTone.CYAN),
                    e("b1", "b2", "C/A"),
                    e("b2", "b3", "C/A"),
                    e("b3", "b4", "C/A"),
                    e("b4", "out", "C/A")
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_16_robospies" to listOf(
            pat(row(chip("4ᵏ", HintTone.AMBER), chip("=", HintTone.NEUTRAL), C, chip("(AA)*", HintTone.CORAL), ARR, OK), label = "BINAIRE"),
            graph(
                listOf(
                    entry("in", 0.11f, 0.54f),
                    st("pre", 0.28f, 0.54f, "att C"),
                    acc("ev", 0.52f, 0.34f, "pair A"),
                    st("od", 0.52f, 0.74f, "imp A", HintTone.CORAL),
                    exit("out", 0.86f, 0.34f)
                ),
                listOf(
                    e("in", "pre"),
                    e("pre", "pre", "A", HintTone.CORAL, curve = -0.8f),
                    e("pre", "ev", "C", HintTone.CYAN),
                    e("ev", "od", "A", HintTone.CORAL, curve = 0.3f),
                    e("od", "ev", "A", HintTone.CORAL, curve = 0.3f),
                    e("ev", "out", "∅", HintTone.WHITE)
                ),
                label = "ÉTATS"
            ),
            graph(
                listOf(
                    entry("in", 0.11f, 0.54f),
                    vca("v0", 0.28f, 0.54f),
                    vca("ve", 0.52f, 0.34f, "pair"),
                    vca("vo", 0.52f, 0.74f, "imp"),
                    rej("x", 0.86f, 0.74f),
                    exit("out", 0.86f, 0.34f)
                ),
                listOf(
                    e("in", "v0"),
                    e("v0", "v0", "A", HintTone.CORAL, curve = -0.8f),
                    e("v0", "ve", "C", HintTone.CYAN),
                    e("ve", "vo", "A", HintTone.CORAL, curve = 0.3f),
                    e("vo", "ve", "A", HintTone.CORAL, curve = 0.3f),
                    e("ve", "x", "C", HintTone.CYAN),
                    e("ve", "out", "∅", HintTone.WHITE)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_17_androids" to listOf(
            pat(row(chip("Cⁿ", HintTone.CYAN), chip("Aⁿ", HintTone.CORAL), ARR, OK), row(EMPTY, ARR, OK), row(A, C, ARR, KO)),
            pipe(
                step("Vérif", "C*A*", HintTone.CYAN),
                step("−1 C", "début", HintTone.CYAN),
                step("−1 A", "fin", HintTone.CORAL),
                step("∅ ?", "OUT", HintTone.EMERALD, HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 1,
                loopLabel = "marqueur G"
            ),
            pat(row(G, C, C, A, A, ARR, G, C, A, ARR, G, ARR, OK), label = "TRACE")
        ),
        "cl_18_robochildren" to listOf(
            pat(row(chip("#C", HintTone.CYAN), chip("=", HintTone.NEUTRAL), chip("#A", HintTone.CORAL), ARR, OK), label = "RÈGLE"),
            pipe(
                step("+G", "repère", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("Lire 1", "C ou A", HintTone.WHITE),
                step("Suppr.", "opposée", HintTone.CORAL),
                step("G ?", "OUT", HintTone.EMERALD, HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 0,
                loopLabel = "recopier"
            ),
            pat(
                row(C, ARR, chip("suppr. 1 A", HintTone.CORAL), prefix = "si"),
                row(A, ARR, chip("suppr. 1 C", HintTone.CYAN), prefix = "si"),
                row(G, ARR, OK, prefix = "si"),
                label = "TOUR"
            )
        ),
        "cl_19_police" to listOf(
            pat(row(C, A, C, A, ARR, C, A, G, C, A), label = "MILIEU"),
            pipe(
                step("Début", "C/A → G/T", HintTone.CYAN),
                step("Fin", "re-marquer", HintTone.AMBER),
                step("Rétrécir", "−2 bases", HintTone.EMERALD),
                step("Restaurer", "C/A", HintTone.WHITE),
                loopFrom = 2,
                loopTo = 0,
                loopLabel = "jusqu'à 0"
            ),
            pat(row(G, T, chip("[milieu]", HintTone.EMERALD), T, G, ARR, chip("plus de C/A", HintTone.AMBER)), label = "CONVERGE")
        ),
        "cl_20_judiciary" to listOf(
            pat(row(chip("X", HintTone.CYAN), chip("X", HintTone.CYAN), ARR, OK), row(C, A, C, A, ARR, OK)),
            pipe(
                step("Milieu", "2 par 2", HintTone.AMBER),
                step("Séparer", "marqueur G", HintTone.EMERALD),
                step("Comparer", "base / base", HintTone.CYAN),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT)
            ),
            pat(row(chip("X", HintTone.CYAN), G, chip("X", HintTone.CYAN), ARR, chip("comme Seraphim", HintTone.EMERALD)), label = "RÉDUCTION")
        ),
        "cl_21_teachers" to listOf(
            pat(row(chip("Cⁿ", HintTone.CYAN), chip("Aⁿ", HintTone.CORAL), chip("Cⁿ", HintTone.CYAN), ARR, OK), row(EMPTY, ARR, OK)),
            pipe(
                step("Vérif", "C*A*C*", HintTone.CYAN),
                step("−1 C₁", "bloc 1", HintTone.CYAN),
                step("−1 A", "bloc 2", HintTone.CORAL),
                step("−1 C₂", "bloc 3", HintTone.CYAN),
                loopFrom = 3,
                loopTo = 1,
                loopLabel = "marqueurs G/T"
            ),
            pat(row(chip("3 blocs vides", HintTone.EMERALD), chip("simultanément", HintTone.WHITE), ARR, OK), label = "ACCEPTATION")
        ),
        "cl_22_politicians" to listOf(
            pat(row(chip("#C", HintTone.CYAN), chip("=", HintTone.NEUTRAL), chip("2×#A", HintTone.CORAL), ARR, OK), label = "RÈGLE"),
            pat(
                row(A, ARR, chip("−2 C", HintTone.CYAN), prefix = "si"),
                row(C, ARR, chip("−1 C, −1 A", HintTone.CORAL), prefix = "si"),
                label = "PAQUETS DE 3"
            ),
            pipe(
                step("+G", "début tour", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("Lire", "C / A / G", HintTone.WHITE),
                step("Annuler", "triplet", HintTone.AMBER),
                step("G direct", "OUT", HintTone.EMERALD, HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 0,
                loopLabel = "recopier"
            )
        ),
        "cl_23_academics" to listOf(
            pat(row(C, A, A, ARR, A, A, C), label = "INVERSION"),
            pipe(
                step("Source", "C/A", HintTone.CYAN),
                step("+G", "séparateur", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("Dernier", "extraire", HintTone.AMBER),
                step("Résultat", "G/T", HintTone.CORAL),
                loopFrom = 2,
                loopTo = 0,
                loopLabel = "répéter"
            ),
            pat(row(chip("C→G", HintTone.CYAN), chip("A→T", HintTone.CORAL), chip("en sortie", HintTone.EMERALD), ARR, chip("décoder", HintTone.WHITE)), label = "ENCODAGE")
        ),
        "cl_24_engineers" to listOf(
            pat(row(C, A, C, ARR, OK), row(C, A, A, C, ARR, OK), row(C, C, A, ARR, KO)),
            pat(row(EMPTY, ARR, OK), row(C, ARR, OK), row(A, ARR, OK), label = "TRIVIAUX"),
            pipe(
                step("1re base", "retenir", HintTone.CYAN),
                step("+G", "tour", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("Dernière", "comparer", HintTone.AMBER),
                step("Suppr. 2", "répéter", HintTone.EMERALD),
                loopFrom = 3,
                loopTo = 0,
                loopLabel = "si égales"
            )
        ),
        "cl_25_roborockets" to listOf(
            pat(row(C, ARR, A), row(A, ARR, C), label = "ÉCHANGE"),
            pipe(
                step("IN", style = HintNodeStyle.ENTRY),
                step("+G", "fin", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("C/A", "C→A, A→C", HintTone.CYAN, HintNodeStyle.VALVE_CA),
                step("G/T", "suppr G", HintTone.EMERALD, HintNodeStyle.VALVE_GT),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 2,
                loopLabel = "boucle"
            ),
            graph(
                listOf(
                    entry("in", 0.09f, 0.50f),
                    wdna("wg", 0.25f, 0.50f, "G", HintTone.EMERALD),
                    vca("v", 0.48f, 0.50f),
                    wdna("wa", 0.48f, 0.18f, "A", HintTone.CORAL),
                    wdna("wc", 0.48f, 0.82f, "C", HintTone.CYAN),
                    vgt("vg", 0.72f, 0.50f),
                    exit("out", 0.91f, 0.50f)
                ),
                listOf(
                    e("in", "wg"),
                    e("wg", "v"),
                    e("v", "wa", "C", HintTone.CYAN, curve = -0.3f),
                    e("wa", "v", "", HintTone.CORAL, curve = -0.3f),
                    e("v", "wc", "A", HintTone.CORAL, curve = 0.3f),
                    e("wc", "v", "", HintTone.CYAN, curve = 0.3f),
                    e("v", "vg", "G", HintTone.EMERALD),
                    e("vg", "out", "G", HintTone.EMERALD)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_26_roboplanes" to listOf(
            pat(row(C, A, C, A, C, ARR, C, C, C), label = "FILTRE"),
            pat(row(C, ARR, chip("+C", HintTone.CYAN)), row(A, ARR, chip("rien", HintTone.CORAL)), label = "BOUCLE"),
            graph(
                listOf(
                    entry("in", 0.09f, 0.54f),
                    wdna("wg", 0.25f, 0.54f, "G", HintTone.EMERALD),
                    vca("v", 0.48f, 0.54f),
                    wdna("wc", 0.48f, 0.18f, "C", HintTone.CYAN),
                    vgt("vg", 0.72f, 0.54f),
                    exit("out", 0.91f, 0.54f)
                ),
                listOf(
                    e("in", "wg"),
                    e("wg", "v"),
                    e("v", "wc", "C", HintTone.CYAN, curve = -0.3f),
                    e("wc", "v", "", HintTone.CYAN, curve = -0.3f),
                    e("v", "v", "A", HintTone.CORAL, curve = 0.85f),
                    e("v", "vg", "G", HintTone.EMERALD),
                    e("vg", "out", "G", HintTone.EMERALD)
                ),
                label = "CIRCUIT"
            )
        ),
        "cl_27_rocketplanes" to listOf(
            pat(row(A, C, A, C, ARR, C, C, A, A), label = "TRI"),
            pipe(
                step("+T", "repère", HintTone.AMBER, HintNodeStyle.WRITER_DNA),
                step("Passe 1", "C→C, A→G", HintTone.CYAN),
                step("T", "fin passe 1", HintTone.AMBER),
                step("Passe 2", "G→A", HintTone.EMERALD),
                loopFrom = 1,
                loopTo = 1,
                loopLabel = "compter A"
            ),
            pat(row(C, C, G, G, T, ARR, C, C, A, A), label = "RÉSULTAT")
        ),
        "cl_28_robomecha" to listOf(
            pat(row(C, C, A, ARR, A, C, C), label = "ROTATION"),
            pipe(
                step("+G", "fin", HintTone.EMERALD, HintNodeStyle.WRITER_DNA),
                step("Lire b", "mémoriser", HintTone.CYAN),
                step("Réécrire", "précédente", HintTone.CORAL),
                step("Sur G", "en tête", HintTone.AMBER),
                loopFrom = 2,
                loopTo = 1,
                loopLabel = "décaler"
            ),
            pat(row(chip("dernière", HintTone.AMBER), chip("lue au G", HintTone.EMERALD), ARR, chip("placer devant", HintTone.CYAN)), label = "PASSE 2")
        ),
        "cl_29_seraphim" to listOf(
            pat(row(chip("X", HintTone.CYAN), G, chip("X", HintTone.CYAN), ARR, OK), row(C, G, A, ARR, KO)),
            pipe(
                step("Lire 1", "avant G", HintTone.CYAN),
                step("Aller à G", "recopier", HintTone.EMERALD),
                step("Comparer", "après G", HintTone.AMBER),
                step("Replacer G", "boucle", HintTone.EMERALD),
                loopFrom = 3,
                loopTo = 0,
                loopLabel = "si égales"
            ),
            pat(row(chip("1re == 2e", HintTone.EMERALD), ARR, chip("suppr. les 2", HintTone.WHITE), chip("•", HintTone.NEUTRAL), G, ARR, OK), label = "CONDITION")
        ),
        "cl_30_ophanim" to listOf(
            pat(row(chip("X", HintTone.CYAN), G, chip("Y", HintTone.CORAL), chip("⇒", HintTone.NEUTRAL), chip("X > Y", HintTone.EMERALD)), label = "COMPARAISON"),
            pat(
                row(chip("Longueur", HintTone.AMBER), chip("X > Y", HintTone.EMERALD), ARR, OK, prefix = "1)"),
                row(chip("Même long.", HintTone.CYAN), chip("bit MSB", HintTone.WHITE), ARR, OK, prefix = "2)"),
                label = "ÉTAPES"
            ),
            pipe(
                step("Trim A", "en tête X, Y", HintTone.CORAL),
                step("Long. ?", "X vs Y", HintTone.AMBER),
                step("Bit / bit", "premier ≠", HintTone.CYAN),
                step("OUT", tone = HintTone.EMERALD, style = HintNodeStyle.EXIT)
            )
        ),
        "cl_31_metatron" to listOf(
            pat(row(chip("X", HintTone.CYAN), G, chip("Y", HintTone.CORAL), ARR, chip("X + Y", HintTone.EMERALD)), label = "ADDITION"),
            pipe(
                step("Inverser", "X et Y", HintTone.AMBER),
                step("Add bit", "ret 0 / 1", HintTone.CYAN),
                step("Écrire", "zone T/G", HintTone.EMERALD),
                step("Inverser", "OUT", HintTone.EMERALD, HintNodeStyle.EXIT),
                loopFrom = 2,
                loopTo = 1,
                loopLabel = "retenue"
            ),
            pat(
                row(chip("ret=0", HintTone.WHITE), ARR, chip("somme + nouv. ret", HintTone.EMERALD)),
                row(chip("ret=1", HintTone.AMBER), ARR, chip("+1 à la somme", HintTone.CYAN)),
                label = "ÉTATS"
            )
        )
    )
}
