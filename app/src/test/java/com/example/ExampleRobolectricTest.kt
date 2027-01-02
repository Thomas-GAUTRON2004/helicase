package com.example

import android.app.Application
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.CampaignLevels
import com.example.data.DatabaseMigrations
import com.example.data.HelicaseRepository
import com.example.engine.DnaSimulator
import com.example.engine.ShareCodec
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.GridPoint
import com.example.model.LevelDefinition
import com.example.model.LevelMode
import com.example.model.TestCase
import com.example.model.TileType
import com.example.ui.HelicaseViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests Robolectric (API 36) couvrant :
 * - Les aller-retours et bornes de sécurité de ShareCodec (Base64 / JSON / URL Manufactoria)
 * - Le repository Room (progression, records, niveaux personnalisés)
 * - La migration Room v1 -> v2 avec conservation des données et création d'index
 * - Le comportement de HelicaseViewModel
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var app: Application
    private lateinit var inMemoryDb: AppDatabase
    private lateinit var repository: HelicaseRepository

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        inMemoryDb = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HelicaseRepository(inMemoryDb.levelProgressDao(), inMemoryDb.customLevelDao())
    }

    @After
    fun tearDown() {
        inMemoryDb.close()
    }

    private fun sampleLevel(): LevelDefinition = LevelDefinition(
        id = "custom_roundtrip",
        title = "Purines paires",
        subtitle = "Perso",
        description = "Accepter les brins avec un nombre pair de A.",
        hint = "Boucle simple",
        width = 7,
        height = 7,
        entry = GridPoint(3, 0),
        exit = GridPoint(3, 6),
        mode = LevelMode.FILTER,
        allowedTools = setOf(TileType.EMPTY, TileType.BELT, TileType.BRANCH_CA),
        tests = listOf(
            TestCase(id = "tc0", input = "AA", expectAccept = true),
            TestCase(id = "tc1", input = "A", expectAccept = false)
        ),
        isCustom = true
    )

    private fun sampleBoard(): Map<GridPoint, GridCell> = mapOf(
        GridPoint(3, 1) to GridCell(TileType.BELT, Direction.SOUTH),
        GridPoint(3, 2) to GridCell(TileType.BRANCH_CA, Direction.SOUTH, mirrored = true)
    )

    @Test
    fun `shareCodec JSON and MF1 round trips preserve level and board`() {
        val level = sampleLevel()
        val board = sampleBoard()

        val json = ShareCodec.exportLevelJson(level, board)
        val fromJson = ShareCodec.importAny(json).getOrThrow()
        assertEquals(level.title, fromJson.level?.title)
        assertEquals(level.width, fromJson.level?.width)
        assertEquals(level.mode, fromJson.level?.mode)
        assertEquals(level.tests.map { it.input to it.expectAccept }, fromJson.level?.tests?.map { it.input to it.expectAccept })
        assertEquals(board, fromJson.board)

        val mf1 = ShareCodec.exportCompactShareCode(level, board)
        assertTrue(mf1.startsWith("MF1:"))
        val fromMf1 = ShareCodec.importAny(mf1).getOrThrow()
        assertEquals(level.title, fromMf1.level?.title)
        assertEquals(board, fromMf1.board)
    }

    @Test
    fun `shareCodec parses legacy manufactoria url`() {
        val url = "https://pleasingfungus.com/Manufactoria/?lvl=p203f2;b204f2;"
        val result = ShareCodec.importAny(url).getOrThrow()
        assertNull(result.level)
        assertEquals(TileType.BELT, result.board[GridPoint(2, 3)]?.type)
        assertEquals(TileType.WRITER_C, result.board[GridPoint(2, 4)]?.type)
    }

    @Test
    fun `shareCodec rejects oversized malformed and over-capacity payloads`() {
        // Trop volumineux
        val huge = "MF1:" + "A".repeat(ShareCodec.MAX_IMPORT_LENGTH)
        val hugeResult = ShareCodec.importAny(huge)
        assertTrue(hugeResult.isFailure)
        assertTrue(hugeResult.exceptionOrNull()?.message?.contains("volumineux") == true)

        // Base64 invalide
        val badBase64 = ShareCodec.importAny("MF1:%%%invalid%%%")
        assertTrue(badBase64.isFailure)
        assertTrue(badBase64.exceptionOrNull()?.message?.contains("invalide") == true)

        // Vide
        assertTrue(ShareCodec.importAny("   ").isFailure)

        // Trop de cellules dans grid
        val gridArr = JSONArray()
        repeat(ShareCodec.MAX_IMPORTED_CELLS + 1) { i ->
            gridArr.put(JSONObject().put("x", i % 15).put("y", i / 15).put("type", "=").put("dir", 2))
        }
        val tooManyCellsJson = JSONObject().put("title", "Test").put("grid", gridArr).toString()
        val cellsRes = ShareCodec.importAny(tooManyCellsJson)
        assertTrue(cellsRes.isFailure)
        assertTrue(cellsRes.exceptionOrNull()?.message?.contains("cellules") == true)

        // Trop de cas de test
        val testsArr = JSONArray()
        repeat(ShareCodec.MAX_IMPORTED_TESTS + 1) {
            testsArr.put(JSONObject().put("input", "A").put("expectAccept", true))
        }
        val tooManyTestsJson = JSONObject().put("title", "Test").put("tests", testsArr).toString()
        val testsRes = ShareCodec.importAny(tooManyTestsJson)
        assertTrue(testsRes.isFailure)
        assertTrue(testsRes.exceptionOrNull()?.message?.contains("test") == true)
    }

    @Test
    fun `repository persists drafts keeps best victory records and manages custom levels`() = runBlocking {
        val board = sampleBoard()
        repository.saveBoardDraft("lvl_1", board)
        val draft = repository.getProgress("lvl_1")
        assertNotNull(draft)
        assertEquals(false, draft?.solved)
        assertEquals(board, ShareCodec.decodeBoardCompact(draft!!.savedBoardData))

        repository.recordVictory("lvl_1", board, partCount = 10, avgSteps = 20)
        repository.recordVictory("lvl_1", board, partCount = 7, avgSteps = 30)
        val victory = repository.getProgress("lvl_1")
        assertEquals(true, victory?.solved)
        assertEquals(7, victory?.bestParts)
        assertEquals(20, victory?.bestSteps)

        val custom1 = sampleLevel().copy(id = "c1", title = "Premier")
        val custom2 = sampleLevel().copy(id = "c2", title = "Second")
        repository.saveCustomLevel(custom1, board)
        Thread.sleep(5)
        repository.saveCustomLevel(custom2)

        val allCustom = repository.customLevels.first()
        assertEquals(listOf("c2", "c1"), allCustom.map { it.id })
        assertEquals("Premier", repository.getCustomLevelById("c1")?.title)

        repository.deleteCustomLevel("c1")
        assertNull(repository.getCustomLevelById("c1"))
    }

    @Test
    fun `room migration 1 to 2 preserves data and creates updatedAt index`() = runBlocking {
        val dbName = "migration_test_v1_to_v2.db"
        app.deleteDatabase(dbName)

        // 1) Crée le schéma exact v1 (sans l'index sur custom_levels.updatedAt)
        val config = SupportSQLiteOpenHelper.Configuration.builder(app)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `level_progress` (
                            `levelId` TEXT NOT NULL,
                            `solved` INTEGER NOT NULL,
                            `bestParts` INTEGER NOT NULL,
                            `bestSteps` INTEGER NOT NULL,
                            `savedBoardData` TEXT NOT NULL,
                            `updatedAt` INTEGER NOT NULL,
                            PRIMARY KEY(`levelId`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `custom_levels` (
                            `id` TEXT NOT NULL,
                            `title` TEXT NOT NULL,
                            `description` TEXT NOT NULL,
                            `hint` TEXT NOT NULL,
                            `width` INTEGER NOT NULL,
                            `height` INTEGER NOT NULL,
                            `entryX` INTEGER NOT NULL,
                            `entryY` INTEGER NOT NULL,
                            `exitX` INTEGER NOT NULL,
                            `exitY` INTEGER NOT NULL,
                            `modeName` TEXT NOT NULL,
                            `allowedToolsCsv` TEXT NOT NULL,
                            `testsJson` TEXT NOT NULL,
                            `starterBoardData` TEXT NOT NULL,
                            `updatedAt` INTEGER NOT NULL,
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        "INSERT INTO level_progress (levelId, solved, bestParts, bestSteps, savedBoardData, updatedAt) " +
                            "VALUES ('lvl_mig', 1, 5, 12, '3,1,=,2,0', 1000)"
                    )
                    db.execSQL(
                        "INSERT INTO custom_levels (id, title, description, hint, width, height, entryX, entryY, exitX, exitY, " +
                            "modeName, allowedToolsCsv, testsJson, starterBoardData, updatedAt) " +
                            "VALUES ('c_mig', 'Migré', 'Desc', '', 7, 7, 3, 0, 3, 6, 'FILTER', '=,?CA', '[]', '', 2000)"
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val v1Helper = FrameworkSQLiteOpenHelperFactory().create(config)
        v1Helper.writableDatabase.close()
        v1Helper.close()

        // 2) Ouvre la même base avec Room v2 + MIGRATION_1_2 et vérifie l'intégrité
        val migratedDb = Room.databaseBuilder(app, AppDatabase::class.java, dbName)
            .addMigrations(*DatabaseMigrations.ALL)
            .allowMainThreadQueries()
            .build()

        try {
            val progress = migratedDb.levelProgressDao().getByLevelId("lvl_mig")
            assertNotNull(progress)
            assertEquals(true, progress?.solved)
            assertEquals(5, progress?.bestParts)
            assertEquals(12, progress?.bestSteps)

            val custom = migratedDb.customLevelDao().getById("c_mig")
            assertNotNull(custom)
            assertEquals("Migré", custom?.title)

            var hasUpdatedAtIndex = false
            migratedDb.openHelper.readableDatabase.query("PRAGMA index_list('custom_levels')").use { cursor ->
                val nameCol = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (cursor.getString(nameCol) == "index_custom_levels_updatedAt") {
                        hasUpdatedAtIndex = true
                    }
                }
            }
            assertTrue("L'index index_custom_levels_updatedAt doit être créé par MIGRATION_1_2", hasUpdatedAtIndex)
        } finally {
            migratedDb.close()
            app.deleteDatabase(dbName)
        }
    }

    @Test
    fun `viewModel enforces custom input limit rejects oversized import and guards pack selection`() {
        val vm = HelicaseViewModel(app)
        val initialPack = vm.selectedPackId.value
        vm.selectPack("pack_inexistant")
        assertEquals(initialPack, vm.selectedPackId.value)

        val validOtherPack = CampaignLevels.packs.last().id
        vm.selectPack(validOtherPack)
        assertEquals(validOtherPack, vm.selectedPackId.value)

        vm.updateCustomTestInput("ACGT".repeat(20))
        assertEquals(DnaSimulator.MAX_CUSTOM_INPUT_LENGTH, vm.simState.value.customTestInput.length)

        val oversized = "A".repeat(ShareCodec.MAX_IMPORT_LENGTH + 10)
        assertTrue(vm.importIntoSimulator(oversized).isFailure)
    }

    @Test
    fun `editor supports protein mode protein writers and Room persistence`() = runBlocking {
        val vm = HelicaseViewModel(app)
        vm.startNewCustomLevel()
        vm.updateEditorTitle("Synthèse Perso")
        vm.updateEditorMode(LevelMode.PROTEIN)

        val editorWithMode = vm.editorState.value
        assertEquals(LevelMode.PROTEIN, editorWithMode.mode)
        assertTrue(TileType.WRITER_M in editorWithMode.allowedTools)
        assertTrue(TileType.WRITER_Z in editorWithMode.allowedTools)

        vm.addEditorTestCase("CGAT", expectAccept = true, expectedOutput = "MKZ")
        val addedTest = vm.editorState.value.tests.last()
        assertEquals("CGAT", addedTest.input)
        assertEquals("MKZ", addedTest.expectedOutput)

        vm.autoGenerateEditorTests()
        val autoTests = vm.editorState.value.tests
        assertEquals(6, autoTests.size)
        assertTrue(autoTests.all { it.expectedOutput != null })

        val levelDef = vm.editorState.value.toLevelDefinition()
        assertEquals(LevelMode.PROTEIN, levelDef.mode)
        repository.saveCustomLevel(levelDef)
        val loaded = repository.getCustomLevelById(levelDef.id)
        assertNotNull(loaded)
        assertEquals(LevelMode.PROTEIN, loaded?.mode)
        assertEquals("Personnalisé • Protéine", loaded?.subtitle)
        assertEquals(
            levelDef.tests.map { it.input to it.expectedOutput },
            loaded?.tests?.map { it.input to it.expectedOutput }
        )
    }
}
