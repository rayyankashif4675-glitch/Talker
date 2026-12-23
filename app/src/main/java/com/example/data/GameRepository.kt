package com.example.data

import com.example.model.GameCatalog
import com.example.model.RenderMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: AppDao) {
    val characters: Flow<List<CharacterProfileEntity>> = dao.observeCharacters()
    val progress: Flow<GameProgressEntity?> = dao.observeProgress()
    val unlockedItemIds: Flow<Set<String>> = dao.observeUnlockedItemIds().map { it.toSet() }

    suspend fun ensureSeeded() {
        val currentProgress = dao.getProgressOnce()
        if (currentProgress == null) {
            dao.upsertProgress(GameProgressEntity(languageCode = "en"))
        } else if (currentProgress.languageCode != "en") {
            // Respect user's explicit request to switch the game language to English
            dao.upsertProgress(currentProgress.copy(languageCode = "en"))
        }
        dao.insertUnlockedItems(GameCatalog.freeDefaultItemIds.map { UnlockedItemEntity(it) })
        if (dao.getCharacterCount() == 0) {
            val presets = listOf(
                CharacterProfileEntity(
                    name = "Nova",
                    renderMode = RenderMode.PRESET_3D.name,
                    presetAssetKey = "cat_3d",
                    hatId = "hat_none",
                    glassesId = "glasses_none",
                    neckwearId = "neck_none",
                    isActive = true
                ),
                CharacterProfileEntity(
                    name = "Max",
                    renderMode = RenderMode.PRESET_3D.name,
                    presetAssetKey = "dog_3d",
                    hatId = "hat_none",
                    glassesId = "glasses_none",
                    neckwearId = "neck_none",
                    isActive = false
                ),
                CharacterProfileEntity(
                    name = "Kairo",
                    renderMode = RenderMode.PRESET_3D.name,
                    presetAssetKey = "fox_3d",
                    hatId = "hat_none",
                    glassesId = "glasses_none",
                    neckwearId = "neck_none",
                    isActive = false
                )
            )
            presets.forEach { dao.insertCharacter(it) }
        }
    }

    suspend fun saveProgress(progress: GameProgressEntity) {
        dao.upsertProgress(progress)
    }

    suspend fun saveCharacter(character: CharacterProfileEntity): Int {
        return if (character.id == 0) {
            dao.insertCharacter(character).toInt()
        } else {
            dao.updateCharacter(character)
            character.id
        }
    }

    suspend fun setActiveCharacter(id: Int) {
        dao.deactivateAllCharacters()
        dao.activateCharacterById(id)
    }

    suspend fun deleteCharacter(character: CharacterProfileEntity) {
        dao.deleteCharacter(character)
    }

    suspend fun unlockItem(itemId: String) {
        dao.insertUnlockedItem(UnlockedItemEntity(itemId))
    }
}
