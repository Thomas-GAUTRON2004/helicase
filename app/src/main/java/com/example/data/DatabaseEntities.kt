package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: String,
    val solved: Boolean = false,
    val bestParts: Int = 0,
    val bestSteps: Int = 0,
    val savedBoardData: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "custom_levels",
    indices = [Index(value = ["updatedAt"])]
)
data class CustomLevelEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val hint: String,
    val width: Int,
    val height: Int,
    val entryX: Int,
    val entryY: Int,
    val exitX: Int,
    val exitY: Int,
    val modeName: String,
    val allowedToolsCsv: String,
    val testsJson: String,
    val starterBoardData: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface LevelProgressDao {
    @Query("SELECT * FROM level_progress")
    fun observeAll(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelId = :levelId LIMIT 1")
    suspend fun getByLevelId(levelId: String): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LevelProgressEntity)
}

@Dao
interface CustomLevelDao {
    @Query("SELECT * FROM custom_levels ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<CustomLevelEntity>>

    @Query("SELECT * FROM custom_levels WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CustomLevelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomLevelEntity)

    @Query("DELETE FROM custom_levels WHERE id = :id")
    suspend fun deleteById(id: String)
}
