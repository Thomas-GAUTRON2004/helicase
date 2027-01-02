package com.example.data

import com.example.data.LevelPackTools.allTools
import com.example.data.LevelPackTools.basicTools
import com.example.data.LevelPackTools.buildExplicitTransformSuite
import com.example.data.LevelPackTools.buildFilterSuite
import com.example.data.LevelPackTools.buildTransformSuite
import com.example.data.LevelPackTools.fromBinCA
import com.example.data.LevelPackTools.toBinCA
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode

/**
 * Additional curated level packs sourced from well-known online puzzle collections:
 * 1) Rosalind (rosalind.info Bioinformatics Stronghold DNA challenges)
 * 2) Automates (Classic CS formal-language, DFA & regex-golf exercises)
 */
object ExtraLevelPacks {

    private fun complement(s: String): String = s.map {
        when (it) {
            'C' -> 'G'
            'G' -> 'C'
            'A' -> 'T'
            'T' -> 'A'
            else -> it
        }
    }.joinToString("")

    private fun isDyckBalanced(s: String): Boolean {
        var depth = 0
        for (ch in s) {
            depth += if (ch == 'C') 1 else -1
            if (depth < 0) return false
        }
        return depth == 0
    }

    val rosalindLevels: List<LevelDefinition> = listOf(
        // 1. RNA (T -> G marker)
        LevelDefinition(
            id = "rs_01_rna",
            index = 1,
            title = "RNA",
            subtitle = "T → G",
            description = "Remplacez chaque T par G.",
            width = 31, height = 24, entry = GridPoint(15, 0), exit = GridPoint(15, 23),
            mode = LevelMode.TRANSFORM,
            allowedTools = LevelPackTools.markerTools,
            parParts = 10,
            tests = buildTransformSuite(
                301, "CAGT",
                publicInputs = listOf("", "T", "G", "AT", "GATG", "CAGT"),
                hiddenEdges = listOf("C", "A", "TTTT", "GGGG", "CCCC", "AAAA", "TGCA", "CTAG", "TATAT"),
                targetHidden = 22
            ) { it.replace('T', 'G') }
        ),
        // 2. REVC (Reverse complement)
        LevelDefinition(
            id = "rs_03_revc",
            index = 2,
            title = "REVC",
            subtitle = "Complément inv.",
            description = "Complément C↔G, A↔T puis inversé.",
            width = 85, height = 97, entry = GridPoint(42, 0), exit = GridPoint(42, 96),
            mode = LevelMode.TRANSFORM,
            allowedTools = LevelPackTools.markerTools,
            parParts = 26,
            tests = buildTransformSuite(
                303, "CAGT",
                publicInputs = listOf("", "A", "C", "CG", "ACGT", "AAAACCCGGT"),
                hiddenEdges = listOf("G", "T", "AT", "TA", "CGTA", "ATGC", "CCCC", "TTTT", "GGAA", "TTCC"),
                targetHidden = 22
            ) { complement(it).reversed() }
        ),
        // 3. Purines only (A or G)
        LevelDefinition(
            id = "rs_04_purines",
            index = 3,
            title = "Purines",
            subtitle = "A et G",
            description = "Uniquement des bases A et G.",
            width = 13, height = 13, entry = GridPoint(6, 0), exit = GridPoint(6, 12),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 9,
            tests = buildFilterSuite(
                304, "CAGT",
                publicInputs = listOf("", "A", "G", "AGAG", "AC", "GATG"),
                hiddenEdges = listOf("C", "T", "AA", "GG", "AAAA", "GGGG", "AGGA", "AGC", "AGT", "CAG", "TAG"),
                targetHidden = 22
            ) { s -> s.all { it == 'A' || it == 'G' } }
        ),
        // 4. Pyrimidines only (C or T)
        LevelDefinition(
            id = "rs_05_pyrim",
            index = 4,
            title = "Pyrimidines",
            subtitle = "C et T",
            description = "Uniquement des bases C et T.",
            width = 27, height = 20, entry = GridPoint(13, 0), exit = GridPoint(13, 19),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 9,
            tests = buildFilterSuite(
                305, "CAGT",
                publicInputs = listOf("", "C", "T", "CTCT", "CA", "TCGT"),
                hiddenEdges = listOf("A", "G", "CC", "TT", "CCCC", "TTTT", "CTTC", "TCA", "TCG", "ACT", "GCT"),
                targetHidden = 22
            ) { s -> s.all { it == 'C' || it == 'T' } }
        ),
        // 5. GC% even
        LevelDefinition(
            id = "rs_06_gc_even",
            index = 5,
            title = "GC Pair",
            subtitle = "Nb G+C pair",
            description = "Nombre pair de bases G ou C.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 12,
            tests = buildFilterSuite(
                306, "CAGT",
                publicInputs = listOf("", "G", "GC", "AT", "CGTA", "GGC"),
                hiddenEdges = listOf("C", "A", "T", "CC", "GG", "CGC", "ATT", "AAAG", "AAAC", "CAGT", "CAGAG"),
                targetHidden = 24
            ) { s -> s.count { it == 'G' || it == 'C' } % 2 == 0 }
        ),
        // 6. Start Codon ATG
        LevelDefinition(
            id = "rs_07_atg",
            index = 6,
            title = "Codon ATG",
            subtitle = "Contient ATG",
            description = "Contient le motif ATG.",
            width = 31, height = 22, entry = GridPoint(15, 0), exit = GridPoint(15, 21),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 16,
            tests = buildFilterSuite(
                307, "CAGT",
                publicInputs = listOf("", "ATG", "CATG", "AT", "AGT", "ATTCG"),
                hiddenEdges = listOf("ATGA", "AATG", "ATATG", "ATTGG", "ATCATG", "GATG", "TGCA", "ATAG", "AATGG", "AAATGC"),
                targetHidden = 26
            ) { it.contains("ATG") }
        ),
        // 7. CpG Island
        LevelDefinition(
            id = "rs_08_cpg",
            index = 7,
            title = "Îlot CpG",
            subtitle = "Contient CG",
            description = "Contient le dinucléotide CG.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 12,
            tests = buildFilterSuite(
                308, "CAGT",
                publicInputs = listOf("", "CG", "GC", "ACGT", "CTAG", "CCCG"),
                hiddenEdges = listOf("C", "G", "ACG", "CCG", "CGG", "CAGT", "TCAG", "TACG", "GGCC", "CACG"),
                targetHidden = 24
            ) { it.contains("CG") }
        ),
        // 8. Intron Splicing (remove G and T)
        LevelDefinition(
            id = "rs_09_splc",
            index = 8,
            title = "SPLC",
            subtitle = "Retirer G, T",
            description = "Supprimez les introns G et T.",
            width = 31, height = 32, entry = GridPoint(15, 0), exit = GridPoint(15, 31),
            mode = LevelMode.TRANSFORM,
            allowedTools = LevelPackTools.markerTools,
            parParts = 11,
            tests = buildTransformSuite(
                309, "CAGT",
                publicInputs = listOf("", "G", "T", "CGTA", "GATG", "CAGT"),
                hiddenEdges = listOf("C", "A", "GGGG", "TTTT", "GTAG", "CTGC", "ACGT", "AAGGTTCC"),
                targetHidden = 22
            ) { s -> s.filter { it == 'C' || it == 'A' } }
        ),
        // 9. Stop Codon (ends with TAA or TAG)
        LevelDefinition(
            id = "rs_10_stop",
            index = 9,
            title = "Codon Stop",
            subtitle = "Fin TAA/TAG",
            description = "Termine par TAA ou TAG.",
            width = 27, height = 20, entry = GridPoint(13, 0), exit = GridPoint(13, 19),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 18,
            tests = buildFilterSuite(
                310, "CAGT",
                publicInputs = listOf("", "TAA", "TAG", "TAC", "CTAA", "ATAGC"),
                hiddenEdges = listOf("AA", "AG", "TA", "GTAA", "GTAG", "TTAA", "TTAG", "TAAT", "TAGA", "TATAA", "TATAG", "CTAG"),
                targetHidden = 26
            ) { s -> s.endsWith("TAA") || s.endsWith("TAG") }
        )
    ).map(LevelHints::attach)

    val automataLevels: List<LevelDefinition> = listOf(
        // 1. Binary divisible by 3 (C=1, A=0)
        LevelDefinition(
            id = "au_01_mod3",
            index = 1,
            title = "Modulo 3",
            subtitle = "÷3 (binaire)",
            description = "Multiple de 3 en binaire (C=1, A=0).",
            width = 47, height = 43, entry = GridPoint(23, 0), exit = GridPoint(23, 42),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 14,
            tests = buildFilterSuite(
                401, "CA",
                publicInputs = listOf("A", "C", "CC", "CA", "CCA", "CAC"),
                hiddenEdges = (0..24).map { toBinCA(it) },
                targetHidden = 26
            ) { s -> s.isNotEmpty() && fromBinCA(s) % 3 == 0 }
        ),
        // 2. No AA substring
        LevelDefinition(
            id = "au_02_no_aa",
            index = 2,
            title = "Sans Double A",
            subtitle = "Pas de AA",
            description = "Interdisez la suite AA.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 9,
            tests = buildFilterSuite(
                402, "CA",
                publicInputs = listOf("", "A", "AA", "CAC", "CAAC", "ACA"),
                hiddenEdges = listOf("C", "CA", "AC", "CC", "AAA", "CCAA", "AACC", "CACACA", "CAACAA", "ACACAC"),
                targetHidden = 22
            ) { !it.contains("AA") }
        ),
        // 3. Even C and Odd A
        LevelDefinition(
            id = "au_03_even_c_odd_a",
            index = 3,
            title = "Parité Croisée",
            subtitle = "#C pair, #A impair",
            description = "#C pair et #A impair.",
            width = 11, height = 11, entry = GridPoint(5, 0), exit = GridPoint(5, 10),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 16,
            tests = buildFilterSuite(
                403, "CA",
                publicInputs = listOf("", "A", "CCA", "CA", "CC", "AAA"),
                hiddenEdges = listOf("C", "AA", "CCC", "ACAC", "CAC", "CCAAA", "CCCAA", "CCACC", "AACCC", "CACCAC"),
                targetHidden = 24
            ) { s -> s.count { it == 'C' } % 2 == 0 && s.count { it == 'A' } % 2 == 1 }
        ),
        // 4. Pairs of identical bases (CC | AA)*
        LevelDefinition(
            id = "au_04_double_blocks",
            index = 4,
            title = "Blocs ×2",
            subtitle = "(CC | AA)*",
            description = "Suite de paires CC ou AA.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 10,
            tests = buildFilterSuite(
                404, "CA",
                publicInputs = listOf("", "CC", "AA", "CA", "CCAA", "CCAAC"),
                hiddenEdges = listOf("C", "A", "AC", "CCC", "AAA", "CCCC", "AAAA", "AACC", "CCAACC", "CCACAA", "AACCCC"),
                targetHidden = 24
            ) { s -> s.length % 2 == 0 && s.chunked(2).all { it == "CC" || it == "AA" } }
        ),
        // 5. Binary divisible by 5 (C=1, A=0)
        LevelDefinition(
            id = "au_05_mod5",
            index = 5,
            title = "Modulo 5",
            subtitle = "÷5 (binaire)",
            description = "Multiple de 5 en binaire (C=1, A=0).",
            width = 11, height = 11, entry = GridPoint(5, 0), exit = GridPoint(5, 10),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 22,
            tests = buildFilterSuite(
                405, "CA",
                publicInputs = listOf("A", "CAC", "CACA", "CC", "CCAA", "CAAC"),
                hiddenEdges = (0..30).map { toBinCA(it) },
                targetHidden = 28
            ) { s -> s.isNotEmpty() && fromBinCA(s) % 5 == 0 }
        ),
        // 6. 3rd from end is C
        LevelDefinition(
            id = "au_06_third_last",
            index = 6,
            title = "3e depuis Fin",
            subtitle = "C _ _",
            description = "La 3e base depuis la fin est C.",
            width = 31, height = 22, entry = GridPoint(15, 0), exit = GridPoint(15, 21),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 18,
            tests = buildFilterSuite(
                406, "CA",
                publicInputs = listOf("", "CC", "CAA", "ACC", "ACAC", "ACAA"),
                hiddenEdges = listOf("C", "A", "AAA", "CCC", "CCA", "CAC", "AAAA", "CAAC", "ACCC", "CAAA", "CCAAA", "AAACAA"),
                targetHidden = 24
            ) { s -> s.length >= 3 && s[s.length - 3] == 'C' }
        ),
        // 7. Strictly more C than A
        LevelDefinition(
            id = "au_07_more_c",
            index = 7,
            title = "Majorité C",
            subtitle = "#C > #A",
            description = "Strictement plus de C que de A.",
            width = 31, height = 32, entry = GridPoint(15, 0), exit = GridPoint(15, 31),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 20,
            tests = buildFilterSuite(
                407, "CA",
                publicInputs = listOf("", "C", "CA", "CCA", "CAA", "CAC"),
                hiddenEdges = listOf("A", "AC", "AA", "CC", "CCAA", "CCCAA", "CCAAA", "ACCCC", "CAAAA", "CACAC", "ACACAC"),
                targetHidden = 24
            ) { s -> s.count { it == 'C' } > s.count { it == 'A' } }
        ),
        // 8. Binary +2
        LevelDefinition(
            id = "au_08_add_2",
            index = 8,
            title = "Binaire +2",
            subtitle = "+2 (binaire)",
            description = "Ajoutez 2 en binaire (C=1, A=0).",
            width = 47, height = 43, entry = GridPoint(23, 0), exit = GridPoint(23, 42),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 22,
            tests = buildExplicitTransformSuite(
                408,
                publicInputs = listOf("A", "C", "CA", "CC", "CAA", "CCC"),
                hiddenInputs = (4..27).map { toBinCA(it) }.filter { it !in setOf("CAA", "CCC") }
            ) { s -> toBinCA(fromBinCA(s) + 2) }
        ),
        // 9. Duplicate each base (CA -> CCAA)
        LevelDefinition(
            id = "au_09_duplicate",
            index = 9,
            title = "Dupliquer",
            subtitle = "x → xx",
            description = "Doublez chaque base (C→CC, A→AA).",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 10,
            tests = buildTransformSuite(
                409, "CA",
                publicInputs = listOf("", "C", "A", "CA", "AC", "CCA"),
                hiddenEdges = listOf("CC", "AA", "CAA", "ACC", "CCC", "AAA", "CACA", "ACAC", "CCAA"),
                maxLen = 7,
                targetHidden = 20
            ) { s -> s.flatMap { listOf(it, it) }.joinToString("") }
        ),
        // 10. Dyck balanced parentheses (C='(', A=')')
        LevelDefinition(
            id = "au_10_dyck",
            index = 10,
            title = "Dyck",
            subtitle = "C='(' A=')'",
            description = "Parenthèses équilibrées (C=(, A=)).",
            width = 31, height = 24, entry = GridPoint(15, 0), exit = GridPoint(15, 23),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 24,
            tests = buildFilterSuite(
                410, "CA",
                publicInputs = listOf("", "CA", "AC", "CCAA", "CACA", "CAAC"),
                hiddenEdges = listOf("C", "A", "CC", "AA", "CCAACA", "CCACAA", "CCCAAA", "CCACCAA", "CACACA", "CAACCA", "CAAACC", "CCCCAAAA"),
                targetHidden = 26
            ) { isDyckBalanced(it) }
        )
    ).map(LevelHints::attach)
}
