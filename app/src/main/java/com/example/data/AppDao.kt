package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM character_profiles ORDER BY id ASC")
    fun observeCharacters(): Flow<List<CharacterProfileEntity>>

    @Query("SELECT COUNT(*) FROM character_profiles")
    suspend fun getCharacterCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(character: CharacterProfileEntity): Long

    @Update
    suspend fun updateCharacter(character: CharacterProfileEntity)

    @Delete
    suspend fun deleteCharacter(character: CharacterProfileEntity)

    @Query("UPDATE character_profiles SET isActive = 0")
    suspend fun deactivateAllCharacters()

    @Query("UPDATE character_profiles SET isActive = 1 WHERE id = :id")
    suspend fun activateCharacterById(id: Int)

    @Query("SELECT * FROM game_progress WHERE id = 1")
    fun observeProgress(): Flow<GameProgressEntity?>

    @Query("SELECT * FROM game_progress WHERE id = 1")
    suspend fun getProgressOnce(): GameProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: GameProgressEntity)

    @Query("SELECT itemId FROM unlocked_items")
    fun observeUnlockedItemIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedItem(item: UnlockedItemEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedItems(items: List<UnlockedItemEntity>)
}
