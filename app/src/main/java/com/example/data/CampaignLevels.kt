package com.example.data

import com.example.data.LevelPackTools.allTools
import com.example.data.LevelPackTools.basicTools
import com.example.data.LevelPackTools.buildFilterSuite
import com.example.data.LevelPackTools.buildTransformSuite
import com.example.data.LevelPackTools.caWriterTools
import com.example.model.CampaignPack
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.TestCase
import com.example.model.TileType

/**
 * Central campaign catalog organizing 61 strictly distinct puzzles into 4 packs
 * (zero duplicate rules across tracks):
 * - Génétique (11 original DNA levels, IDs preserved)
 * - Classique (31 complete PleasingFungus/Manufactoria levels)
 * - Rosalind (9 bioinformatics DNA levels)
 * - Automates (10 formal-language & binary arithmetic levels)
 */
object CampaignLevels {

    val sandboxLevel = LevelDefinition(
        id = "sandbox",
        index = 0,
        title = "Laboratoire Libre",
        subtitle = "Bac à sable",
        description = "Circuit libre : bases C, A, G et T.",
        hint = "",
        width = 11,
        height = 11,
        entry = GridPoint(5, 0),
        exit = GridPoint(5, 10),
        mode = LevelMode.FILTER,
        allowedTools = allTools,
        tests = listOf(
            TestCase("sb_1", "CACG", true),
            TestCase("sb_2", "AATC", true),
            TestCase("sb_3", "GTTA", true),
            TestCase("sb_4", "", true)
        ),
        isSandbox = true
    )

    // 11 unique original DNA levels (duplicates with Classic Manufactoria removed)
    val all: List<LevelDefinition> = listOf(
        LevelDefinition(
            id = "lvl_07_contains_ca",
            index = 1,
            title = "Mutagène CA",
            subtitle = "Contient CA",
            description = "Contient la suite CA.",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 8,
            tests = buildFilterSuite(
                seed = 107,
                alphabet = "CA",
                publicInputs = listOf("", "AC", "CA", "CCC", "CCAC", "AAAC"),
                hiddenEdges = listOf("C", "A", "AAA", "ACC", "AACC", "AAAACCC", "ACAC", "AACA", "AAACCC", "CCCCCA", "ACCCCC", "CAA", "AAAAAC", "AAAAACA"),
                targetHidden = 24
            ) { s -> s.contains("CA") }
        ),
        LevelDefinition(
            id = "lvl_08_even_a",
            index = 2,
            title = "Parité A",
            subtitle = "Nb A pair",
            description = "Nombre pair de bases A.",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 9,
            tests = buildFilterSuite(
                seed = 108,
                alphabet = "CA",
                publicInputs = listOf("", "A", "AA", "ACA", "AAA", "CAAC"),
                hiddenEdges = listOf("C", "CAC", "AAAA", "AAAAA", "CAACA", "CCAA", "ACACAC", "CACACACA", "CCCCCCCCC", "CCCCCCCA", "CCACACCAC", "ACACACACA"),
                targetHidden = 24
            ) { s -> s.count { it == 'A' } % 2 == 0 }
        ),
        LevelDefinition(
            id = "lvl_12_c_then_a",
            index = 3,
            title = "Cascade C…A",
            subtitle = "C puis A",
            description = "Au moins un C suivi plus tard d'un A.",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 8,
            tests = buildFilterSuite(
                seed = 112,
                alphabet = "CA",
                publicInputs = listOf("", "AC", "CA", "AAAC", "CCAA", "CCC"),
                hiddenEdges = listOf("C", "A", "ACCA", "AAACCC", "CAAA", "AAA", "AAAAAC", "AAAAACA", "CCCCCAC", "AAAACCCC", "ACCCCC", "AAAACCAA"),
                targetHidden = 24
            ) { s ->
                val firstC = s.indexOf('C')
                firstC != -1 && s.indexOf('A', firstC + 1) != -1
            }
        ),
        LevelDefinition(
            id = "lvl_15_binary_4",
            index = 4,
            title = "Binaire ×4",
            subtitle = "C=1, A=0",
            description = "Multiple de 4 en binaire (C=1, A=0).",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = caWriterTools,
            parParts = 11,
            tests = buildFilterSuite(
                seed = 115,
                alphabet = "CA",
                publicInputs = listOf("", "A", "AA", "CAA", "CA", "CAAA"),
                hiddenEdges = listOf("C", "AC", "CC", "AAA", "CCAA", "CACA", "ACAA", "ACCCAA", "CCCAA", "CCCCA", "AAAA", "CAAAAC", "ACACAA", "ACACAC"),
                targetHidden = 24
            ) { s -> s.isNotEmpty() && (s == "A" || s.endsWith("AA")) }
        ),
        LevelDefinition(
            id = "lvl_17_both_ca",
            index = 5,
            title = "Duo C + A",
            subtitle = "Présence C et A",
            description = "Au moins un C et au moins un A.",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 9,
            tests = buildFilterSuite(
                seed = 117,
                alphabet = "CA",
                publicInputs = listOf("", "CCC", "AAA", "CA", "AC", "CCAC"),
                hiddenEdges = listOf("C", "A", "CC", "AA", "CCCCC", "AAAAAA", "CCCCA", "AAAAC", "ACCCC", "CAAAA", "ACAC", "CCCCCCA"),
                targetHidden = 24
            ) { s -> s.contains('C') && s.contains('A') }
        ),
        LevelDefinition(
            id = "lvl_18_wrap_c",
            index = 6,
            title = "Cercle C",
            subtitle = "C…C",
            description = "Commence et finit par C.",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 9,
            tests = buildFilterSuite(
                seed = 118,
                alphabet = "CA",
                publicInputs = listOf("", "C", "A", "CC", "CAC", "CAAC"),
                hiddenEdges = listOf("CA", "AC", "AA", "ACA", "CCC", "CAAAAC", "ACCCC", "CCCCA", "CAAAA", "CACCAC", "ACCACCA", "CAACAA"),
                targetHidden = 24
            ) { s -> s.isNotEmpty() && s.first() == 'C' && s.last() == 'C' }
        ),
        LevelDefinition(
            id = "lvl_19_even_len",
            index = 7,
            title = "Longueur Paire",
            subtitle = "Nb bases pair",
            description = "Nombre pair de bases totales.",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 8,
            tests = buildFilterSuite(
                seed = 119,
                alphabet = "CA",
                publicInputs = listOf("", "C", "CA", "AAA", "CCAA", "CACAC"),
                hiddenEdges = listOf("A", "CC", "AA", "AC", "CCC", "ACAC", "AAAAA", "CCCCCC", "CACACAC", "ACACACAC", "CCCCCCCCCC", "CCCCCCCCC"),
                targetHidden = 24
            ) { s -> s.length % 2 == 0 }
        ),
        LevelDefinition(
            id = "lvl_20_four_base_gt",
            index = 8,
            title = "Signal G",
            subtitle = "G sans T",
            description = "Au moins un G et aucun T.",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 11,
            tests = buildFilterSuite(
                seed = 120,
                alphabet = "CAGT",
                publicInputs = listOf("", "G", "CGA", "GT", "CA", "ACGTA"),
                hiddenEdges = listOf("T", "GG", "CAGC", "TCAG", "AGCA", "CCAGAA", "CCAGTA", "ACACAC", "GGG", "GGGT", "TGGG", "CACGAC", "CACTAC"),
                targetHidden = 26
            ) { s -> s.contains('G') && !s.contains('T') }
        ),
        LevelDefinition(
            id = "lvl_21_flip_first",
            index = 9,
            title = "Mutation 5'",
            subtitle = "Inverser 1re",
            description = "Inversez C↔A sur la 1re base.",
            width = 9,
            height = 9,
            entry = GridPoint(4, 0),
            exit = GridPoint(4, 8),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 12,
            tests = buildTransformSuite(
                seed = 121,
                alphabet = "CA",
                publicInputs = listOf("", "C", "A", "CA", "ACC", "CAAA"),
                hiddenEdges = listOf("AC", "CC", "AA", "CCCC", "AAAA", "CACACA", "ACACAC", "CCAAAC", "AACCAA"),
                targetHidden = 22
            ) { s ->
                if (s.isEmpty()) "" else {
                    val flipped = if (s.first() == 'C') 'A' else 'C'
                    flipped + s.drop(1)
                }
            }
        ),
        LevelDefinition(
            id = "lvl_22_no_triple",
            index = 10,
            title = "Sans Triplet",
            subtitle = "Ni CCC ni AAA",
            description = "Interdisez CCC et AAA.",
            width = 13,
            height = 13,
            entry = GridPoint(6, 0),
            exit = GridPoint(6, 12),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 14,
            tests = buildFilterSuite(
                seed = 122,
                alphabet = "CA",
                publicInputs = listOf("", "CC", "CCC", "AAA", "CCAAC", "CCAAA"),
                hiddenEdges = listOf("C", "A", "AA", "CCA", "AAC", "CCACC", "AACAA", "CCCAA", "AACCC", "CCAAACC", "CCAACCAA", "CACACCCC", "ACAAAAAC"),
                targetHidden = 26
            ) { s -> !s.contains("CCC") && !s.contains("AAA") }
        ),
        LevelDefinition(
            id = "lvl_23_complement",
            index = 11,
            title = "Complément",
            subtitle = "C↔G, A↔T",
            description = "Complément ADN : C↔G et A↔T.",
            width = 13,
            height = 13,
            entry = GridPoint(6, 0),
            exit = GridPoint(6, 12),
            mode = LevelMode.TRANSFORM,
            allowedTools = LevelPackTools.markerTools,
            parParts = 16,
            tests = buildTransformSuite(
                seed = 123,
                alphabet = "CAGT",
                publicInputs = listOf("", "C", "G", "AT", "CGTA", "AACGTT"),
                hiddenEdges = listOf("A", "T", "CA", "GT", "ACGT", "TGCA", "GGGG", "TTTT", "CCCC", "AAAA", "CAGTAC", "GCTAGC", "TTACGGAA"),
                targetHidden = 24
            ) { s ->
                s.map {
                    when (it) {
                        'C' -> 'G'
                        'G' -> 'C'
                        'A' -> 'T'
                        'T' -> 'A'
                        else -> it
                    }
                }.joinToString("")
            }
        )
    ).map(LevelHints::attach)

    val packs: List<CampaignPack> by lazy {
        listOf(
            CampaignPack(
                id = "pack_classic",
                title = "Manufactoria",
                shortTitle = "Classique",
                levels = ClassicManufactoriaLevels.all
            ),
            CampaignPack(
                id = "pack_dna",
                title = "Génétique",
                shortTitle = "Génétique",
                levels = all
            ),
            CampaignPack(
                id = "pack_rosalind",
                title = "Rosalind ADN",
                shortTitle = "Rosalind",
                levels = ExtraLevelPacks.rosalindLevels
            ),
            CampaignPack(
                id = "pack_automata",
                title = "Automates",
                shortTitle = "Automates",
                levels = ExtraLevelPacks.automataLevels
            ),
            CampaignPack(
                id = "pack_proteins",
                title = "Protéines",
                shortTitle = "Protéines",
                levels = ProteinLevels.all
            )
        )
    }

    val allPacksLevels: List<LevelDefinition> by lazy {
        packs.flatMap { it.levels }
    }

    fun packForLevel(levelId: String): CampaignPack? =
        packs.firstOrNull { pack -> pack.levels.any { it.id == levelId } }

    fun findById(id: String): LevelDefinition? = when (id) {
        sandboxLevel.id -> sandboxLevel
        else -> allPacksLevels.firstOrNull { it.id == id }
    }
}
