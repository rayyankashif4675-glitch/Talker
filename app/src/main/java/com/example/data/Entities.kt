package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.EyeStyle
import com.example.model.HairStyle
import com.example.model.PhotoFrameStyle
import com.example.model.PitchMode
import com.example.model.RenderMode
import com.example.model.Species

@Entity(tableName = "character_profiles")
data class CharacterProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val renderMode: String = RenderMode.PRESET_3D.name,
    val presetAssetKey: String? = "cat_3d",
    val photoPath: String? = null,
    val photoFrameStyle: String = PhotoFrameStyle.STANDEE_CARD.name,
    val species: String = Species.CAT.name,
    val skinColorHex: Long = 0xFF8E9AAF,
    val hairStyle: String = HairStyle.CAT_EARS.name,
    val hairColorHex: Long = 0xFF2D2424,
    val eyeStyle: String = EyeStyle.BIG_CUTE.name,
    val eyeColorHex: Long = 0xFF00E5FF,
    val headScale: Float = 1.0f,
    val bodyWidthScale: Float = 1.0f,
    val heightScale: Float = 1.0f,
    val photoZoom: Float = 1.0f,
    val photoOffsetX: Float = 0f,
    val photoOffsetY: Float = 0f,
    val accessoryOffsetY: Float = 0f,
    val outfitId: String = "outfit_hoodie",
    val outfitColorHex: Long = 0xFF00E5FF,
    val hatId: String = "hat_none",
    val glassesId: String = "glasses_none",
    val neckwearId: String = "neck_none",
    val isActive: Boolean = false
)

@Entity(tableName = "game_progress")
data class GameProgressEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 250,
    val xp: Int = 0,
    val level: Int = 1,
    val hunger: Int = 82,
    val hygiene: Int = 86,
    val energy: Int = 90,
    val happiness: Int = 88,
    val toilet: Int = 84,
    val lastUpdatedMs: Long = System.currentTimeMillis(),
    val highScoreCatch: Int = 0,
    val highScoreBubble: Int = 0,
    val highScoreHop: Int = 0,
    val pitchMode: String = PitchMode.TOM.name,
    val soundEnabled: Boolean = true,
    val languageCode: String = "en"
)

@Entity(tableName = "unlocked_items")
data class UnlockedItemEntity(
    @PrimaryKey val itemId: String,
    val unlockedAtMs: Long = System.currentTimeMillis()
)
