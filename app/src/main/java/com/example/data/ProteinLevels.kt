package com.example.data

import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.TestCase
import com.example.model.TileType
import kotlin.random.Random

/**
 * Chapitre "Protéines" : 8 niveaux progressifs où un brin d'ADN (C, A, G, T)
 * est traduit en une chaîne protéique dédiée utilisant 9 éléments distincts
 * (8 acides aminés M, L, S, K, P, W, F, H + 1 pont disulfure S–S codé Z).
 */
object ProteinLevels {

    private val core = setOf(
        TileType.EMPTY,
        TileType.BELT,
        TileType.BRIDGE
    )

    private fun tools(vararg extra: TileType): Set<TileType> = core + extra.toSet()

    private fun randomDna(rng: Random, alphabet: String, minLen: Int, maxLen: Int): String {
        val len = rng.nextInt(minLen, maxLen + 1)
        return buildString(len) { repeat(len) { append(alphabet[rng.nextInt(alphabet.length)]) } }
    }

    private fun buildProteinSuite(
        seed: Int,
        publicInputs: List<String>,
        hiddenEdges: List<String>,
        alphabet: String = "CAGT",
        minLen: Int = 2,
        maxLen: Int = 9,
        targetHidden: Int = 18,
        translate: (String) -> String?
    ): List<TestCase> {
        val rng = Random(seed)
        val seen = LinkedHashSet<String>()
        val list = mutableListOf<TestCase>()

        fun addCase(input: String, hidden: Boolean) {
            if (!seen.add(input)) return
            val out = translate(input)
            list.add(
                TestCase(
                    id = "pr_${seed}_${list.size}",
                    input = input,
                    expectAccept = out != null,
                    expectedOutput = out,
                    isHidden = hidden
                )
            )
        }

        publicInputs.forEach { addCase(it, hidden = false) }
        hiddenEdges.forEach { addCase(it, hidden = true) }

        var tries = 0
        while (list.count { it.isHidden } < targetHidden && tries < 400) {
            tries++
            addCase(randomDna(rng, alphabet, minLen, maxLen), hidden = true)
        }
        return list
    }

    private fun decodePairsCA(dna: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i + 1 < dna.length) {
            when (dna.substring(i, i + 2)) {
                "CC" -> sb.append('P')
                "AA" -> sb.append('K')
                "CA" -> sb.append('S')
                "AC" -> sb.append('L')
            }
            i += 2
        }
        return sb.toString()
    }

    private fun translateStartAtg(dna: String): String? {
        val start = dna.indexOf("ATG")
        if (start < 0) return null
        val sb = StringBuilder("M")
        for (i in (start + 3) until dna.length) {
            when (dna[i]) {
                'C' -> sb.append('P')
                'T' -> sb.append('F')
            }
        }
        return sb.toString()
    }

    private fun decodeRibosomePrefix(dna: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < dna.length) {
            when (dna[i]) {
                'C' -> { sb.append('P'); i++ }
                'G' -> { sb.append('L'); i++ }
                'A' -> {
                    when {
                        i + 1 < dna.length && dna[i + 1] == 'A' -> { sb.append('K'); i += 2 }
                        i + 2 < dna.length && dna[i + 1] == 'T' && dna[i + 2] == 'G' -> { sb.append('M'); i += 3 }
                        else -> break
                    }
                }
                'T' -> {
                    when {
                        i + 1 < dna.length && dna[i + 1] == 'T' -> { sb.append('F'); i += 2 }
                        i + 1 < dna.length && dna[i + 1] == 'G' -> { sb.append('W'); i += 2 }
                        else -> break
                    }
                }
                else -> break
            }
        }
        return sb.toString()
    }

    private fun translateWithStop(dna: String): String {
        val sb = StringBuilder()
        for (ch in dna) {
            when (ch) {
                'C' -> sb.append('P')
                'G' -> sb.append('L')
                'A' -> sb.append('K')
                'T' -> {
                    sb.append('W')
                    break
                }
            }
        }
        return sb.toString()
    }

    private fun translateDisulfide(dna: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < dna.length) {
            when (dna[i]) {
                'C' -> { sb.append('P'); i++ }
                'A' -> { sb.append('K'); i++ }
                'T' -> { sb.append('F'); i++ }
                'G' -> {
                    if (i + 1 < dna.length && dna[i + 1] == 'G') {
                        sb.append('W')
                        i += 2
                    } else {
                        sb.append("ZH")
                        i++
                    }
                }
                else -> i++
            }
        }
        return sb.toString()
    }

    private fun translateComplexProtein(dna: String): String? {
        val start = dna.indexOf("ATG")
        if (start < 0) return null
        val sb = StringBuilder("M")
        var state = 0 // 0 = NORMAL, 1 = SEEN_G, 2 = SEEN_T
        var i = start + 3
        while (i < dna.length) {
            val ch = dna[i++]
            when (state) {
                0 -> when (ch) {
                    'C' -> sb.append('P')
                    'A' -> sb.append('K')
                    'G' -> state = 1
                    'T' -> state = 2
                }
                1 -> when (ch) {
                    'G' -> { sb.append('Z'); state = 0 }
                    'C' -> { sb.append("LP"); state = 0 }
                    'A' -> { sb.append("LK"); state = 0 }
                    'T' -> { sb.append('L'); state = 2 }
                }
                2 -> when (ch) {
                    'A' -> { sb.append('S'); return sb.toString() }
                    'T' -> { sb.append('F'); state = 2 }
                    'C' -> { sb.append("FP"); state = 0 }
                    'G' -> { sb.append("F"); state = 1 }
                }
            }
        }
        when (state) {
            1 -> sb.append('L')
            2 -> sb.append('F')
        }
        return sb.toString()
    }

    val all: List<LevelDefinition> = listOf(
        // 1. Dipeptide MK
        LevelDefinition(
            id = "pr_01_dipeptide",
            index = 1,
            title = "Dipeptide MK",
            subtitle = "C→M, A→K",
            description = "Traduisez C en M et A en K.",
            width = 7, height = 7, entry = GridPoint(3, 0), exit = GridPoint(3, 6),
            mode = LevelMode.PROTEIN,
            allowedTools = tools(TileType.BRANCH_CA, TileType.WRITER_M, TileType.WRITER_K),
            parParts = 7,
            tests = buildProteinSuite(
                seed = 501,
                alphabet = "CA",
                publicInputs = listOf("", "C", "A", "CA", "ACC", "CCAA"),
                hiddenEdges = listOf("AC", "CC", "AA", "CAA", "AAC", "CCC", "AAA", "CACA", "ACAC", "CCAC"),
                minLen = 1,
                maxLen = 7,
                targetHidden = 18
            ) { s -> s.map { if (it == 'C') 'M' else 'K' }.joinToString("") }
        ),

        // 2. Signal Met
        LevelDefinition(
            id = "pr_02_signal_met",
            index = 2,
            title = "Signal Met",
            subtitle = "M + G→L, T→S",
            description = "Commencez par M, puis G→L, T→S (ignorez C/A).",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.PROTEIN,
            allowedTools = tools(
                TileType.BRANCH_CA, TileType.BRANCH_GT,
                TileType.WRITER_M, TileType.WRITER_L, TileType.WRITER_S
            ),
            parParts = 11,
            tests = buildProteinSuite(
                seed = 502,
                publicInputs = listOf("", "G", "T", "GT", "CGAT", "ATGT"),
                hiddenEdges = listOf("C", "A", "CA", "GG", "TT", "GTCG", "AAAC", "TGTG", "CCGG", "ATTA"),
                maxLen = 8,
                targetHidden = 18
            ) { s ->
                "M" + s.mapNotNull {
                    when (it) {
                        'G' -> 'L'
                        'T' -> 'S'
                        else -> null
                    }
                }.joinToString("")
            }
        ),

        // 3. Codons 2 bases
        LevelDefinition(
            id = "pr_03_codons_base",
            index = 3,
            title = "Codons 2 bases",
            subtitle = "CC→P AA→K CA→S AC→L",
            description = "Paires : CC→P, AA→K, CA→S, AC→L.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.PROTEIN,
            allowedTools = tools(
                TileType.BRANCH_CA,
                TileType.WRITER_P, TileType.WRITER_K, TileType.WRITER_S, TileType.WRITER_L
            ),
            parParts = 13,
            tests = run {
                val rng = Random(503)
                val pairs = listOf("CC", "AA", "CA", "AC")
                val pub = listOf("", "CC", "AA", "CA", "AC", "CCAA")
                val edges = listOf("CAAC", "ACCC", "AACA", "CCCA", "CCCC", "AAAA", "CACA", "ACAC", "CCACAA", "AACCAC")
                val hidden = LinkedHashSet<String>(edges)
                while (hidden.size < 20) {
                    val count = rng.nextInt(1, 5)
                    hidden.add(buildString { repeat(count) { append(pairs[rng.nextInt(pairs.size)]) } })
                }
                val result = mutableListOf<TestCase>()
                val used = LinkedHashSet<String>()
                pub.forEach { inp ->
                    if (used.add(inp)) result.add(TestCase("pr_503_${result.size}", inp, true, decodePairsCA(inp), isHidden = false))
                }
                hidden.forEach { inp ->
                    if (used.add(inp)) result.add(TestCase("pr_503_${result.size}", inp, true, decodePairsCA(inp), isHidden = true))
                }
                result
            }
        ),

        // 4. Initiation ATG
        LevelDefinition(
            id = "pr_04_start_atg",
            index = 4,
            title = "Initiation ATG",
            subtitle = "ATG → M + C→P, T→F",
            description = "Dès ATG : M puis C→P, T→F (rejet sans ATG).",
            width = 29, height = 20, entry = GridPoint(14, 0), exit = GridPoint(14, 19),
            mode = LevelMode.PROTEIN,
            allowedTools = tools(
                TileType.BRANCH_CA, TileType.BRANCH_GT,
                TileType.WRITER_M, TileType.WRITER_P, TileType.WRITER_F
            ),
            parParts = 19,
            tests = buildProteinSuite(
                seed = 504,
                publicInputs = listOf("ATG", "ATGCC", "CATGCT", "CCC", "AATGT", "ATAG"),
                hiddenEdges = listOf(
                    "", "A", "AT", "TG", "ATATG", "GATGTT", "CTATGAC",
                    "ATGCCGTT", "TATG", "CAGT", "AAAGTG", "ATGGGA", "ATGTC", "GGGG", "TTTT"
                ),
                maxLen = 10,
                targetHidden = 20
            ) { translateStartAtg(it) }
        ),

        // 5. Code Ribosome (6 acides aminés, code préfixe)
        LevelDefinition(
            id = "pr_05_ribosome",
            index = 5,
            title = "Code Ribosome",
            subtitle = "6 acides aminés",
            description = "ATG→M, C→P, G→L, AA→K, TT→F, TG→W.",
            width = 29, height = 20, entry = GridPoint(14, 0), exit = GridPoint(14, 19),
            mode = LevelMode.PROTEIN,
            allowedTools = tools(
                TileType.BRANCH_CA, TileType.BRANCH_GT,
                TileType.WRITER_M, TileType.WRITER_P, TileType.WRITER_L,
                TileType.WRITER_K, TileType.WRITER_F, TileType.WRITER_W
            ),
            parParts = 18,
            tests = run {
                val rng = Random(505)
                val codons = listOf("C", "G", "AA", "ATG", "TT", "TG")
                val pub = listOf("", "ATG", "CG", "AATTTT", "ATGTG", "CGAA")
                val edges = listOf("C", "G", "AA", "TT", "TG", "ATGATG", "TGCATG", "AATGCG", "GGCC", "TTTGTG", "ATGAATTC")
                val hidden = LinkedHashSet<String>(edges)
                while (hidden.size < 22) {
                    val count = rng.nextInt(1, 5)
                    hidden.add(buildString { repeat(count) { append(codons[rng.nextInt(codons.size)]) } })
                }
                val result = mutableListOf<TestCase>()
                val used = LinkedHashSet<String>()
                pub.forEach { inp ->
                    if (used.add(inp)) result.add(TestCase("pr_505_${result.size}", inp, true, decodeRibosomePrefix(inp), isHidden = false))
                }
                hidden.forEach { inp ->
                    if (used.add(inp)) result.add(TestCase("pr_505_${result.size}", inp, true, decodeRibosomePrefix(inp), isHidden = true))
                }
                result
            }
        ),

        // 6. Traduction & Stop
        LevelDefinition(
            id = "pr_06_stop",
            index = 6,
            title = "Traduction & Stop",
            subtitle = "Stop T → W",
            description = "C→P, G→L, A→K ; T écrit W et arrête.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.PROTEIN,
            allowedTools = tools(
                TileType.BRANCH_CA, TileType.BRANCH_GT,
                TileType.WRITER_P, TileType.WRITER_L, TileType.WRITER_K, TileType.WRITER_W
            ),
            parParts = 13,
            tests = buildProteinSuite(
                seed = 506,
                publicInputs = listOf("", "T", "CGAT", "CGA", "GTC", "AAGT"),
                hiddenEdges = listOf("C", "G", "A", "TT", "TCGA", "CCCGGG", "AAACGG", "GCTAG", "CGTCG", "ATTTT", "GGAT"),
                maxLen = 9,
                targetHidden = 20
            ) { translateWithStop(it) }
        ),

        // 7. Domaine Replié (ponts disulfure S-S + H + W)
        LevelDefinition(
            id = "pr_07_disulfide",
            index = 7,
            title = "Domaine Replié",
            subtitle = "Pont S–S & GG→W",
            description = "C→P, A→K, T→F, G→S-S+H, mais GG→W.",
            width = 33, height = 26, entry = GridPoint(16, 0), exit = GridPoint(16, 25),
            mode = LevelMode.PROTEIN,
            allowedTools = tools(
                TileType.BRANCH_CA, TileType.BRANCH_GT,
                TileType.WRITER_P, TileType.WRITER_K, TileType.WRITER_F,
                TileType.WRITER_H, TileType.WRITER_W, TileType.WRITER_Z
            ),
            parParts = 20,
            tests = buildProteinSuite(
                seed = 507,
                publicInputs = listOf("", "G", "GG", "CG", "CGG", "ATGGC"),
                hiddenEdges = listOf("C", "A", "T", "GGG", "GGGG", "GCGA", "GGTG", "GGT", "GGA", "GGC", "CGTAG", "TGGCT"),
                maxLen = 9,
                targetHidden = 20
            ) { translateDisulfide(it) }
        ),

        // 8. Protéine Complexe (boss du chapitre)
        LevelDefinition(
            id = "pr_08_complexe",
            index = 8,
            title = "Protéine Complexe",
            subtitle = "ATG · S–S · Stop TA",
            description = "ATG→M, puis C→P, A→K, GG→S-S, G→L, TA→S+Stop, T→F.",
            width = 41, height = 39, entry = GridPoint(20, 0), exit = GridPoint(20, 38),
            mode = LevelMode.PROTEIN,
            allowedTools = tools(
                TileType.BRANCH_CA, TileType.BRANCH_GT,
                TileType.WRITER_M, TileType.WRITER_P, TileType.WRITER_K,
                TileType.WRITER_L, TileType.WRITER_S, TileType.WRITER_F,
                TileType.WRITER_Z
            ),
            parParts = 30,
            tests = buildProteinSuite(
                seed = 508,
                publicInputs = listOf("ATG", "CCATGCAGG", "ATGGCTAG", "ATGTGTA", "ATGGT", "CCGG"),
                hiddenEdges = listOf(
                    "", "AT", "AATG", "ATATG", "ATGGC", "ATGTT", "ATGGTA",
                    "ATGGG", "ATGGGA", "ATGCT", "ATGTGC", "ATGA", "ATGTC",
                    "ATGTTA", "ATGCG", "GATGTA", "CTATGAG", "CAGTG"
                ),
                maxLen = 11,
                targetHidden = 22
            ) { translateComplexProtein(it) }
        )
    ).map(LevelHints::attach)
}
