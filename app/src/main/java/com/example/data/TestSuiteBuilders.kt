package com.example.data

import com.example.model.TestCase
import com.example.model.TileType
import kotlin.random.Random

/**
 * Shared toolsets and deterministic test-suite builders with hidden adversarial
 * and seeded random anti-cheat verification cases.
 */
internal object LevelPackTools {
    val basicTools = setOf(
        TileType.EMPTY, TileType.BELT, TileType.BRIDGE,
        TileType.BRANCH_CA
    )

    val caWriterTools = setOf(
        TileType.EMPTY, TileType.BELT, TileType.BRIDGE,
        TileType.BRANCH_CA, TileType.WRITER_C, TileType.WRITER_A
    )

    val allTools = TileType.dnaTools

    val markerTools = TileType.markerTools

    fun toBinCA(value: Int): String {
        if (value <= 0) return "A"
        return value.toString(2).replace('1', 'C').replace('0', 'A')
    }

    fun fromBinCA(s: String): Int {
        if (s.isEmpty()) return 0
        var acc = 0
        for (ch in s) {
            acc = (acc shl 1) + if (ch == 'C') 1 else 0
        }
        return acc
    }

    fun buildFilterSuite(
        seed: Int,
        alphabet: String,
        publicInputs: List<String>,
        hiddenEdges: List<String>,
        targetHidden: Int,
        minLen: Int = 2,
        maxLen: Int = 11,
        predicate: (String) -> Boolean
    ): List<TestCase> {
        val seen = LinkedHashSet<String>()
        val result = mutableListOf<TestCase>()

        publicInputs.forEachIndexed { idx, raw ->
            if (seen.add(raw)) {
                result.add(
                    TestCase(
                        id = "p_${seed}_$idx",
                        input = raw,
                        expectAccept = predicate(raw),
                        isHidden = false
                    )
                )
            }
        }

        val hiddenPool = mutableListOf<String>()
        hiddenEdges.forEach { raw ->
            if (seen.add(raw)) hiddenPool.add(raw)
        }

        val rng = Random(seed)
        var attempts = 0
        while (hiddenPool.size < targetHidden && attempts < 600) {
            attempts++
            val len = rng.nextInt(minLen, maxLen)
            val candidate = buildString(len) {
                repeat(len) { append(alphabet[rng.nextInt(alphabet.length)]) }
            }
            if (seen.add(candidate)) hiddenPool.add(candidate)
        }

        hiddenPool.forEachIndexed { idx, raw ->
            result.add(
                TestCase(
                    id = "h_${seed}_$idx",
                    input = raw,
                    expectAccept = predicate(raw),
                    isHidden = true
                )
            )
        }
        return result
    }

    fun buildTransformSuite(
        seed: Int,
        alphabet: String,
        publicInputs: List<String>,
        hiddenEdges: List<String>,
        targetHidden: Int,
        minLen: Int = 2,
        maxLen: Int = 10,
        transform: (String) -> String
    ): List<TestCase> {
        val seen = LinkedHashSet<String>()
        val result = mutableListOf<TestCase>()

        publicInputs.forEachIndexed { idx, raw ->
            if (seen.add(raw)) {
                result.add(
                    TestCase(
                        id = "pt_${seed}_$idx",
                        input = raw,
                        expectAccept = true,
                        expectedOutput = transform(raw),
                        isHidden = false
                    )
                )
            }
        }

        val hiddenPool = mutableListOf<String>()
        hiddenEdges.forEach { raw ->
            if (seen.add(raw)) hiddenPool.add(raw)
        }

        val rng = Random(seed)
        var attempts = 0
        while (hiddenPool.size < targetHidden && attempts < 600) {
            attempts++
            val len = rng.nextInt(minLen, maxLen)
            val candidate = buildString(len) {
                repeat(len) { append(alphabet[rng.nextInt(alphabet.length)]) }
            }
            if (seen.add(candidate)) hiddenPool.add(candidate)
        }

        hiddenPool.forEachIndexed { idx, raw ->
            result.add(
                TestCase(
                    id = "ht_${seed}_$idx",
                    input = raw,
                    expectAccept = true,
                    expectedOutput = transform(raw),
                    isHidden = true
                )
            )
        }
        return result
    }

    /**
     * Explicit input-list builders for structured languages (e.g., even-length strings,
     * X G Y binary pairs, or guaranteed non-zero binary values).
     */
    fun buildExplicitFilterSuite(
        seed: Int,
        publicInputs: List<String>,
        hiddenInputs: List<String>,
        predicate: (String) -> Boolean
    ): List<TestCase> {
        val seen = LinkedHashSet<String>()
        val result = mutableListOf<TestCase>()
        publicInputs.forEachIndexed { idx, raw ->
            if (seen.add(raw)) {
                result.add(TestCase("pe_${seed}_$idx", raw, expectAccept = predicate(raw), isHidden = false))
            }
        }
        hiddenInputs.forEachIndexed { idx, raw ->
            if (seen.add(raw)) {
                result.add(TestCase("he_${seed}_$idx", raw, expectAccept = predicate(raw), isHidden = true))
            }
        }
        return result
    }

    fun buildExplicitTransformSuite(
        seed: Int,
        publicInputs: List<String>,
        hiddenInputs: List<String>,
        transform: (String) -> String
    ): List<TestCase> {
        val seen = LinkedHashSet<String>()
        val result = mutableListOf<TestCase>()
        publicInputs.forEachIndexed { idx, raw ->
            if (seen.add(raw)) {
                result.add(
                    TestCase("pte_${seed}_$idx", raw, expectAccept = true, expectedOutput = transform(raw), isHidden = false)
                )
            }
        }
        hiddenInputs.forEachIndexed { idx, raw ->
            if (seen.add(raw)) {
                result.add(
                    TestCase("hte_${seed}_$idx", raw, expectAccept = true, expectedOutput = transform(raw), isHidden = true)
                )
            }
        }
        return result
    }
}
