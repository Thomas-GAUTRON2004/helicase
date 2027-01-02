package com.example.data

import com.example.data.LevelPackTools.allTools
import com.example.data.LevelPackTools.basicTools
import com.example.data.LevelPackTools.buildExplicitFilterSuite
import com.example.data.LevelPackTools.buildExplicitTransformSuite
import com.example.data.LevelPackTools.buildFilterSuite
import com.example.data.LevelPackTools.buildTransformSuite
import com.example.data.LevelPackTools.caWriterTools
import com.example.data.LevelPackTools.fromBinCA
import com.example.data.LevelPackTools.toBinCA
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.TileType
import kotlin.random.Random

/**
 * Complete 31-level classic campaign from PleasingFungus/Manufactoria
 * (28 main levels + 3 iconic endgame levels: Seraphim, Ophanim, Metatron).
 * Color mapping: Blue -> C, Red -> A, Green -> G, Yellow -> T.
 */
object ClassicManufactoriaLevels {

    private fun evenLengthCA(seed: Int, count: Int): List<String> {
        val rng = Random(seed)
        val pool = LinkedHashSet<String>()
        pool.addAll(listOf("CC", "AA", "CA", "AC", "CCCC", "AAAA", "CACA", "ACAC", "CCAA", "AACC", "CAAC", "ACCA"))
        var tries = 0
        while (pool.size < count && tries < 400) {
            tries++
            val len = rng.nextInt(1, 5) * 2
            pool.add(buildString(len) { repeat(len) { append(if (rng.nextBoolean()) 'C' else 'A') } })
        }
        return pool.toList()
    }

    private fun pairGSameOrDiff(seed: Int, count: Int): List<String> {
        val rng = Random(seed)
        val valid = mutableListOf(
            "G", "CGC", "AGA", "CGA", "AGC",
            "CCGCC", "CCGC", "AAGA", "CAAGCAA", "CAAGCAC",
            "CCAGCCA", "CACGCAC", "CACGCAA", "CCCACCC", "ACCCAGCCCA",
            "AAAGAAA", "CCCAGCCC", "CAAGCA", "ACAGCAA", "CAACGCAA"
        ).filter { it.count { ch -> ch == 'G' } == 1 }.toMutableList()
        val seen = valid.toMutableSet()
        var tries = 0
        while (valid.size < count && tries < 500) {
            tries++
            val len = rng.nextInt(1, 5)
            val left = buildString(len) { repeat(len) { append(if (rng.nextBoolean()) 'C' else 'A') } }
            val right = if (rng.nextBoolean()) left else buildString(len) {
                repeat(len) { append(if (rng.nextBoolean()) 'C' else 'A') }
            }
            val item = "${left}G$right"
            if (seen.add(item)) valid.add(item)
        }
        return valid
    }

    private fun binaryPairs(seed: Int, count: Int): List<String> {
        val rng = Random(seed)
        val seen = LinkedHashSet<String>()
        val manual = listOf(
            0 to 0, 1 to 0, 0 to 1, 1 to 1, 2 to 1, 1 to 2, 2 to 2,
            3 to 2, 2 to 3, 4 to 3, 3 to 4, 5 to 5, 7 to 3, 3 to 7,
            8 to 7, 7 to 8, 9 to 6, 10 to 5, 12 to 4, 15 to 15
        )
        manual.forEach { (a, b) -> seen.add("${toBinCA(a)}G${toBinCA(b)}") }
        var tries = 0
        while (seen.size < count && tries < 500) {
            tries++
            val a = rng.nextInt(0, 16)
            val b = rng.nextInt(0, 16)
            seen.add("${toBinCA(a)}G${toBinCA(b)}")
        }
        return seen.toList()
    }

    val all: List<LevelDefinition> = listOf(
        // 1. Robotoast!
        LevelDefinition(
            id = "cl_01_robotoast",
            index = 1,
            title = "Robotoast",
            subtitle = "Flux direct",
            description = "Acceptez tous les brins.",
            width = 7, height = 7, entry = GridPoint(3, 0), exit = GridPoint(3, 6),
            mode = LevelMode.FILTER,
            allowedTools = setOf(TileType.EMPTY, TileType.BELT),
            parParts = 3,
            tests = buildFilterSuite(
                201, "CAGT",
                publicInputs = listOf("", "C", "A", "CA", "CCAA"),
                hiddenEdges = listOf("G", "T", "AAAA", "CCCC", "CAGT", "TTGG", "CACACACA", "ATATATAT", "GGGCCC"),
                targetHidden = 18
            ) { true }
        ),
        // 2. Robocoffee!
        LevelDefinition(
            id = "cl_02_robocoffee",
            index = 2,
            title = "Robocoffee",
            subtitle = "Début C",
            description = "Commence par C.",
            width = 7, height = 7, entry = GridPoint(3, 0), exit = GridPoint(3, 6),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 5,
            tests = buildFilterSuite(
                202, "CA",
                publicInputs = listOf("", "C", "A", "CA", "AC", "CAAA"),
                hiddenEdges = listOf("CC", "AA", "CCC", "AAA", "ACCC", "CACC", "ACAA", "CCCCCCCC", "AAAAAAAA", "CACACACA"),
                targetHidden = 20
            ) { it.startsWith('C') }
        ),
        // 3. Robolamp!
        LevelDefinition(
            id = "cl_03_robolamp",
            index = 3,
            title = "Robolamp",
            subtitle = "≥ 3 C",
            description = "Au moins 3 bases C.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 10,
            tests = buildFilterSuite(
                203, "CA",
                publicInputs = listOf("", "CC", "CCC", "ACAC", "CACAC", "AAACC"),
                hiddenEdges = listOf("C", "A", "AAACAA", "CCACC", "ACACA", "CCCAAA", "AAAACA", "ACACAA", "CCCCCCCC", "AAAAAAAA"),
                targetHidden = 22
            ) { s -> s.count { it == 'C' } >= 3 }
        ),
        // 4. Robofish!
        LevelDefinition(
            id = "cl_04_robofish",
            index = 4,
            title = "Robofish",
            subtitle = "Sans A",
            description = "Aucun A.",
            width = 7, height = 7, entry = GridPoint(3, 0), exit = GridPoint(3, 6),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 6,
            tests = buildFilterSuite(
                204, "CA",
                publicInputs = listOf("", "C", "A", "CCC", "CA", "CCAC"),
                hiddenEdges = listOf("CC", "AC", "AA", "CCCC", "CCCCC", "CCCCCCA", "ACCCCCC", "CCCCCCCCCC", "CCCCCCCCA"),
                targetHidden = 20
            ) { !it.contains('A') }
        ),
        // 5. Robobugs!
        LevelDefinition(
            id = "cl_05_robobugs",
            index = 5,
            title = "Robobugs",
            subtitle = "Alternance",
            description = "Alternez strictement C et A.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 11,
            tests = buildFilterSuite(
                205, "CA",
                publicInputs = listOf("", "C", "A", "CACA", "CC", "ACA"),
                hiddenEdges = listOf("CA", "AC", "AA", "CAC", "ACAC", "CACAC", "ACACA", "CACACA", "ACACAC", "CACACCA", "CCACAC"),
                targetHidden = 22
            ) { s -> s.zipWithNext().all { (a, b) -> a != b } }
        ),
        // 6. Robocats!
        LevelDefinition(
            id = "cl_06_robocats",
            index = 6,
            title = "Robocats",
            subtitle = "Fin CC",
            description = "Termine par CC.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 11,
            tests = buildFilterSuite(
                206, "CA",
                publicInputs = listOf("", "C", "CC", "ACC", "CCA", "ACAC"),
                hiddenEdges = listOf("A", "AC", "CA", "CCC", "CCCC", "CACC", "AACCC", "CCAC", "CCCCA", "ACACCC", "AAAACC"),
                targetHidden = 22
            ) { it.endsWith("CC") }
        ),
        // 7. Robobears!
        LevelDefinition(
            id = "cl_07_robobears",
            index = 7,
            title = "Robobears",
            subtitle = "1re = dernière",
            description = "Première et dernière base égales.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 15,
            tests = buildFilterSuite(
                207, "CA",
                publicInputs = listOf("", "C", "CC", "CA", "CAC", "ACCA"),
                hiddenEdges = listOf("A", "AA", "AC", "ACA", "CAA", "ACC", "CAAC", "CAAAAAC", "CAAAAAA", "ACCCCA", "AAACAAA"),
                targetHidden = 22
            ) { s -> s.length <= 1 || s.first() == s.last() }
        ),
        // 8. RC Cars!
        LevelDefinition(
            id = "cl_08_rccars",
            index = 8,
            title = "RC Cars",
            subtitle = "Rotation 1",
            description = "1re base déplacée à la fin.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.TRANSFORM,
            allowedTools = caWriterTools,
            parParts = 7,
            tests = buildTransformSuite(
                208, "CA",
                publicInputs = listOf("", "C", "A", "CA", "CCA", "CAAAC"),
                hiddenEdges = listOf("AC", "ACAC", "CCCC", "AAAA", "ACCAA", "CAAAA", "ACCCCC", "CAAACCA"),
                targetHidden = 20
            ) { s -> if (s.length <= 1) s else s.drop(1) + s.first() }
        ),
        // 9. Robocars!
        LevelDefinition(
            id = "cl_09_robocars",
            index = 9,
            title = "Robocars",
            subtitle = "C→G, A→T",
            description = "Remplacez C par G et A par T.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 9,
            tests = buildTransformSuite(
                209, "CA",
                publicInputs = listOf("", "C", "A", "CA", "CCA", "ACAC"),
                hiddenEdges = listOf("AC", "CAAA", "CCCC", "AAAA", "CACACA", "AACCAC", "CAAACCC", "ACACACCA"),
                targetHidden = 20
            ) { s -> s.map { if (it == 'C') 'G' else 'T' }.joinToString("") }
        ),
        // 10. Robostilts!
        LevelDefinition(
            id = "cl_10_robostilts",
            index = 10,
            title = "Robostilts",
            subtitle = "G…T",
            description = "Ajoutez G au début et T à la fin.",
            width = 43, height = 39, entry = GridPoint(21, 0), exit = GridPoint(21, 38),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 11,
            tests = buildTransformSuite(
                210, "CA",
                publicInputs = listOf("", "C", "A", "CA", "CCA", "ACAC"),
                hiddenEdges = listOf("AC", "CCCC", "AAAA", "CACA", "AAACC", "CCCAAC", "ACCACA"),
                targetHidden = 20
            ) { s -> "G${s}T" }
        ),
        // 11. Milidogs!
        LevelDefinition(
            id = "cl_11_milidogs",
            index = 11,
            title = "Milidogs",
            subtitle = "Impair",
            description = "Binaire impair (C=1, A=0).",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 8,
            tests = buildFilterSuite(
                211, "CA",
                publicInputs = listOf("", "C", "A", "AC", "CA", "CCAC"),
                hiddenEdges = listOf("CC", "AA", "CCC", "AAA", "AAAAAC", "CCCCCA", "ACACAC", "CACACA"),
                targetHidden = 22
            ) { it.endsWith('C') }
        ),
        // 12. Soldiers!
        LevelDefinition(
            id = "cl_12_soldiers",
            index = 12,
            title = "Soldiers",
            subtitle = "×8 (binaire)",
            description = "Ajoutez AAA à la fin (×8).",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.TRANSFORM,
            allowedTools = caWriterTools,
            parParts = 7,
            tests = buildExplicitTransformSuite(
                212,
                publicInputs = listOf("C", "CA", "CC", "CAA", "CAC"),
                hiddenInputs = listOf("A", "CCCA", "CCCC", "CAAA", "CACC", "CAACA", "CCCAA", "CACAC", "CCACA", "CAAAA", "CAACCC", "CACACA", "CCCAC", "CCAAC", "CAACC", "AC", "ACA", "ACCA", "ACCAC", "CCAAAC")
            ) { s -> s + "AAA" }
        ),
        // 13. Officers!
        LevelDefinition(
            id = "cl_13_officers",
            index = 13,
            title = "Officers",
            subtitle = "+1 (binaire)",
            description = "Ajoutez 1 en binaire (C=1, A=0).",
            width = 49, height = 56, entry = GridPoint(24, 0), exit = GridPoint(24, 55),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 18,
            tests = buildExplicitTransformSuite(
                213,
                publicInputs = listOf("A", "C", "CA", "CC", "CAA", "CCC"),
                hiddenInputs = (4..27).map { toBinCA(it) }.filter { it !in setOf("CAA", "CCC") }
            ) { s -> toBinCA(fromBinCA(s) + 1) }
        ),
        // 14. Generals!
        LevelDefinition(
            id = "cl_14_generals",
            index = 14,
            title = "Generals",
            subtitle = "-1 (binaire)",
            description = "Retirez 1 en binaire (C=1, A=0).",
            width = 43, height = 39, entry = GridPoint(21, 0), exit = GridPoint(21, 38),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 18,
            tests = buildExplicitTransformSuite(
                214,
                publicInputs = listOf("C", "CA", "CC", "CAA", "CCC", "CAAA"),
                hiddenInputs = (5..28).map { toBinCA(it) }.filter { it !in setOf("CCC", "CAAA") }
            ) { s -> toBinCA(fromBinCA(s) - 1) }
        ),
        // 15. Robotanks!
        LevelDefinition(
            id = "cl_15_robotanks",
            index = 15,
            title = "Robotanks",
            subtitle = "> 15 (binaire)",
            description = "Valeur binaire > 15 (C=1, A=0).",
            width = 41, height = 39, entry = GridPoint(20, 0), exit = GridPoint(20, 38),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 22,
            tests = buildExplicitFilterSuite(
                215,
                publicInputs = listOf("A", "C", "CCCC", "CAAAA", "CAAAC", "CAACC"),
                hiddenInputs = (2..31).map { toBinCA(it) }.filter { it !in setOf("CCCC", "CAAAA", "CAAAC") } +
                    listOf("AAACCCC", "AACAAAA", "AAACC", "AAAAC")
            ) { s -> fromBinCA(s) > 15 }
        ),
        // 16. Robospies!
        LevelDefinition(
            id = "cl_16_robospies",
            index = 16,
            title = "Robospies",
            subtitle = "4ⁿ (binaire)",
            description = "Puissance de 4 en binaire (C=1, A=0).",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.FILTER,
            allowedTools = basicTools,
            parParts = 8,
            tests = buildFilterSuite(
                216, "CA",
                publicInputs = listOf("A", "C", "CA", "CAA", "CAAA", "CAAAA"),
                hiddenEdges = listOf("", "AA", "AC", "AAC", "AACAA", "AAACAAAA", "CAAAAA", "CAAAAAA", "CACA", "CAAAC", "CCAA", "AAAA", "AACAAA", "AAACAA"),
                targetHidden = 22
            ) { s -> Regex("^A*C(AA)*$").matches(s) }
        ),
        // 17. Androids!
        LevelDefinition(
            id = "cl_17_androids",
            index = 17,
            title = "Androids",
            subtitle = "Cⁿ Aⁿ",
            description = "n bases C puis n bases A.",
            width = 47, height = 45, entry = GridPoint(23, 0), exit = GridPoint(23, 44),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 14,
            tests = buildFilterSuite(
                217, "CA",
                publicInputs = listOf("", "CA", "CCAA", "C", "AC", "CAA"),
                hiddenEdges = listOf("A", "CC", "AA", "CCA", "CCCAAA", "CCCAA", "CCAAA", "CCCCAAAA", "CACA", "CAAC", "ACCA", "CCACAA"),
                targetHidden = 22
            ) { s ->
                if (s.isEmpty()) true
                else {
                    val cs = s.takeWhile { it == 'C' }.length
                    val rest = s.drop(cs)
                    cs > 0 && rest.length == cs && rest.all { it == 'A' }
                }
            }
        ),
        // 18. Robo-Children!
        LevelDefinition(
            id = "cl_18_robochildren",
            index = 18,
            title = "Robo-Children",
            subtitle = "#C = #A",
            description = "Autant de C que de A.",
            width = 47, height = 46, entry = GridPoint(23, 0), exit = GridPoint(23, 45),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 16,
            tests = buildFilterSuite(
                218, "CA",
                publicInputs = listOf("", "C", "CA", "CCAA", "CAC", "CCCA"),
                hiddenEdges = listOf("A", "AC", "AACC", "ACA", "CAACAC", "CAAA", "CCCCAAAA", "ACACACAC", "CACACAA", "CCCAAAA", "CAAACCAA"),
                targetHidden = 24
            ) { s -> s.count { it == 'C' } == s.count { it == 'A' } }
        ),
        // 19. Police!
        LevelDefinition(
            id = "cl_19_police",
            index = 19,
            title = "Police",
            subtitle = "T au milieu",
            description = "Insérez T au milieu (brin pair).",
            width = 49, height = 56, entry = GridPoint(24, 0), exit = GridPoint(24, 55),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 26,
            tests = buildExplicitTransformSuite(
                219,
                publicInputs = listOf("", "CA", "CCAA", "CACA", "AC", "CCCC"),
                hiddenInputs = evenLengthCA(219, 24)
            ) { s ->
                val mid = s.length / 2
                s.substring(0, mid) + "T" + s.substring(mid)
            }
        ),
        // 20. Judiciary!
        LevelDefinition(
            id = "cl_20_judiciary",
            index = 20,
            title = "Judiciary",
            subtitle = "X X",
            description = "Deux moitiés identiques (XX).",
            width = 71, height = 62, entry = GridPoint(35, 0), exit = GridPoint(35, 61),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 32,
            tests = buildFilterSuite(
                220, "CA",
                publicInputs = listOf("", "CC", "CACA", "CA", "CAACAA", "CCAA"),
                hiddenEdges = listOf("C", "A", "AA", "ACAC", "CCCC", "AAAA", "CACCAC", "CCAACCAA", "CACAAC", "CAACA", "CCACCCAC", "CCCACCC"),
                targetHidden = 26
            ) { s ->
                s.length % 2 == 0 && s.substring(0, s.length / 2) == s.substring(s.length / 2)
            }
        ),
        // 21. Teachers!
        LevelDefinition(
            id = "cl_21_teachers",
            index = 21,
            title = "Teachers",
            subtitle = "Cⁿ Aⁿ Cⁿ",
            description = "n C, puis n A, puis n C.",
            width = 11, height = 11, entry = GridPoint(5, 0), exit = GridPoint(5, 10),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 19,
            tests = buildExplicitFilterSuite(
                221,
                publicInputs = listOf("", "CAC", "CCAACC", "CAAC", "CCCAAACCC", "CCAC"),
                hiddenInputs = listOf(
                    "C", "A", "CA", "AC", "CAA", "ACC", "CCAAC", "CCAAACC", "CCAAACC",
                    "CCCAACCC", "CCCAAACC", "CCCAAACCC", "CCCAAAACCC", "CCCCAAAACCCC",
                    "CACA", "ACAC", "CAACC", "CCAACA", "CAAAC", "CCCAACC", "CCCAAAC",
                    "ACACA", "CACAC", "CCCAAACCCA", "ACCCAAACCC", "CCAA", "AACC"
                )
            ) { s ->
                if (s.isEmpty()) true
                else {
                    val c1 = s.takeWhile { it == 'C' }.length
                    val a1 = s.drop(c1).takeWhile { it == 'A' }.length
                    val c2 = s.drop(c1 + a1).takeWhile { it == 'C' }.length
                    c1 > 0 && c1 == a1 && a1 == c2 && (c1 + a1 + c2 == s.length)
                }
            }
        ),
        // 22. Politicians!
        LevelDefinition(
            id = "cl_22_politicians",
            index = 22,
            title = "Politicians",
            subtitle = "#C = 2×#A",
            description = "Deux fois plus de C que de A.",
            width = 41, height = 39, entry = GridPoint(20, 0), exit = GridPoint(20, 38),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 20,
            tests = buildFilterSuite(
                222, "CA",
                publicInputs = listOf("", "CCA", "CAC", "ACC", "CA", "CCAA"),
                hiddenEdges = listOf("C", "A", "CC", "CCCCAA", "CCACCA", "CAACCC", "CCCAA", "CCCCA", "CACCACACC", "CCCCCCAAA", "CCCCCA"),
                targetHidden = 24
            ) { s -> s.count { it == 'C' } == 2 * s.count { it == 'A' } }
        ),
        // 23. Academics!
        LevelDefinition(
            id = "cl_23_academics",
            index = 23,
            title = "Academics",
            subtitle = "Inverser",
            description = "Inversez complètement le brin.",
            width = 47, height = 45, entry = GridPoint(23, 0), exit = GridPoint(23, 44),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 25,
            tests = buildTransformSuite(
                223, "CA",
                publicInputs = listOf("", "C", "A", "CA", "CCAA", "CAAAC"),
                hiddenEdges = listOf("AC", "CCA", "ACC", "CAAA", "ACCC", "CACACA", "AACCAC", "CCCAAC", "ACACAA"),
                targetHidden = 22
            ) { it.reversed() }
        ),
        // 24. Engineers!
        LevelDefinition(
            id = "cl_24_engineers",
            index = 24,
            title = "Engineers",
            subtitle = "Palindrome",
            description = "Identique dans les deux sens.",
            width = 47, height = 46, entry = GridPoint(23, 0), exit = GridPoint(23, 45),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 20,
            tests = buildFilterSuite(
                224, "CA",
                publicInputs = listOf("", "C", "CC", "CA", "CAC", "CAAC"),
                hiddenEdges = listOf("A", "AA", "AC", "ACA", "ACCA", "CAACA", "CCCAC", "CCACC", "ACCCA", "ACCACCA", "AAACAAA", "AAACAA"),
                targetHidden = 26
            ) { s -> s == s.reversed() }
        ),
        // 25. Roborockets!
        LevelDefinition(
            id = "cl_25_roborockets",
            index = 25,
            title = "Roborockets",
            subtitle = "C ↔ A",
            description = "Échangez tous les C et A.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 7,
            tests = buildTransformSuite(
                225, "CA",
                publicInputs = listOf("", "C", "A", "CA", "CCA", "ACAC"),
                hiddenEdges = listOf("AC", "CCCC", "AAAA", "CAAA", "AAAC", "CACACA", "CCAAAC", "AAACCAA"),
                targetHidden = 20
            ) { s -> s.map { if (it == 'C') 'A' else 'C' }.joinToString("") }
        ),
        // 26. Roboplanes!
        LevelDefinition(
            id = "cl_26_roboplanes",
            index = 26,
            title = "Roboplanes",
            subtitle = "Retirer A",
            description = "Supprimez tous les A.",
            width = 9, height = 9, entry = GridPoint(4, 0), exit = GridPoint(4, 8),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 7,
            tests = buildTransformSuite(
                226, "CA",
                publicInputs = listOf("", "C", "A", "CA", "CCAA", "ACAC"),
                hiddenEdges = listOf("AC", "AAACA", "CCCA", "AAAAA", "CCCCC", "AACACA", "CAACCAAC", "ACCCACCCA"),
                targetHidden = 20
            ) { s -> s.filter { it == 'C' } }
        ),
        // 27. Rocket Planes!
        LevelDefinition(
            id = "cl_27_rocketplanes",
            index = 27,
            title = "Rocket Planes",
            subtitle = "C puis A",
            description = "Tous les C avant tous les A.",
            width = 11, height = 11, entry = GridPoint(5, 0), exit = GridPoint(5, 10),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 14,
            tests = buildTransformSuite(
                227, "CA",
                publicInputs = listOf("", "C", "AC", "CAAC", "ACAC", "AACCA"),
                hiddenEdges = listOf("A", "CA", "CCAA", "AAAAAC", "ACCCAC", "CCCAAA", "ACACAC", "CAAACC"),
                targetHidden = 22
            ) { s -> s.filter { it == 'C' } + s.filter { it == 'A' } }
        ),
        // 28. Robomecha!
        LevelDefinition(
            id = "cl_28_robomecha",
            index = 28,
            title = "Robomecha",
            subtitle = "Fin → Début",
            description = "Dernière base placée au début.",
            width = 11, height = 11, entry = GridPoint(5, 0), exit = GridPoint(5, 10),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 19,
            tests = buildTransformSuite(
                228, "CA",
                publicInputs = listOf("", "C", "A", "CA", "CCA", "CAAAC"),
                hiddenEdges = listOf("AC", "AAC", "CCCC", "AAAA", "CAAA", "ACCC", "CACACA", "AACCAC"),
                targetHidden = 22
            ) { s -> if (s.length <= 1) s else s.last() + s.dropLast(1) }
        ),
        // 29. Seraphim (bonus endgame)
        LevelDefinition(
            id = "cl_29_seraphim",
            index = 29,
            title = "Seraphim",
            subtitle = "X G X",
            description = "Deux brins identiques séparés par G.",
            width = 71, height = 62, entry = GridPoint(35, 0), exit = GridPoint(35, 61),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 22,
            tests = buildExplicitFilterSuite(
                229,
                publicInputs = listOf("G", "CGC", "CGA", "CAAGCAA", "CCAGCCA", "CAAGCA"),
                hiddenInputs = pairGSameOrDiff(229, 28)
            ) { s ->
                val parts = s.split('G')
                parts.size == 2 && parts[0] == parts[1]
            }
        ),
        // 30. Ophanim (bonus endgame)
        LevelDefinition(
            id = "cl_30_ophanim",
            index = 30,
            title = "Ophanim",
            subtitle = "X > Y",
            description = "X > Y en binaire séparés par G.",
            width = 59, height = 73, entry = GridPoint(29, 0), exit = GridPoint(29, 72),
            mode = LevelMode.FILTER,
            allowedTools = allTools,
            parParts = 34,
            tests = buildExplicitFilterSuite(
                230,
                publicInputs = listOf("CGA", "AGC", "CGC", "CAGCA", "CAGCC", "CCAGCA"),
                hiddenInputs = binaryPairs(230, 30)
            ) { s ->
                val parts = s.split('G')
                parts.size == 2 && fromBinCA(parts[0]) > fromBinCA(parts[1])
            }
        ),
        // 31. Metatron (final boss)
        LevelDefinition(
            id = "cl_31_metatron",
            index = 31,
            title = "Metatron",
            subtitle = "X + Y",
            description = "Addition binaire X + Y (séparateur G).",
            width = 101, height = 122, entry = GridPoint(50, 0), exit = GridPoint(50, 121),
            mode = LevelMode.TRANSFORM,
            allowedTools = allTools,
            parParts = 37,
            tests = buildExplicitTransformSuite(
                231,
                publicInputs = listOf("AGA", "CGA", "CGC", "CAGC", "CAGCA", "CCAGC"),
                hiddenInputs = binaryPairs(231, 30)
            ) { s ->
                val parts = s.split('G')
                toBinCA(fromBinCA(parts[0]) + fromBinCA(parts[1]))
            }
        )
    ).map(LevelHints::attach)
}
