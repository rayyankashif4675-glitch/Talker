package com.example.model

import androidx.compose.ui.graphics.Color

enum class Room {
    LIVING, KITCHEN, BATHROOM, BEDROOM, GAMES
}

enum class RenderMode {
    PRESET_3D,
    AI_3D,
    STYLED_3D,
    PHOTO_HEAD,
    PHOTO_FULL
}

enum class Species {
    CAT, KID, BUNNY, PANDA, ROBOT
}

enum class HairStyle {
    CAT_EARS, SPIKY, BOB, CURLY, BUNNY_EARS, ANTENNA, NONE
}

enum class EyeStyle {
    BIG_CUTE, COOL, STARRY, WINK, FIERCE
}

enum class PhotoFrameStyle {
    STANDEE_CARD,
    SOFT_OVAL,
    CIRCLE_BADGE
}

enum class CharacterEmotion {
    IDLE,
    HAPPY,
    GIGGLING,
    DIZZY,
    SURPRISED,
    TALKING,
    LISTENING,
    EATING,
    SPICY,
    FREEZING,
    FULL,
    SHOWERING,
    SOAPY,
    TOILET,
    SLEEPING,
    CELEBRATE,
    WAVE,
    PRANK
}

enum class PitchMode(val factor: Float, val labelEn: String, val labelUr: String) {
    CHIPMUNK(1.58f, "Chipmunk", "چپمنک"),
    TOM(1.30f, "Classic", "کلاسک"),
    NORMAL(1.0f, "Normal", "نارمل"),
    DEEP(0.72f, "Monster", "بھاری")
}

enum class MiniGameType {
    CATCH_SNACKS,
    BUBBLE_POP,
    HOP_JUMP
}

enum class ParticleType {
    HEART, STAR, BUBBLE, CRUMB, SPARKLE, COIN, WATER_DROP, FIRE, SNOW, ZZZ, NOTE, CLOUD_PUFF, SWEAT
}

data class GameParticle(
    val id: Long,
    val type: ParticleType,
    val x: Float, // normalized 0..1 of stage width
    val y: Float, // normalized 0..1 of stage height
    val vx: Float,
    val vy: Float,
    val size: Float,
    val alpha: Float = 1f,
    val rotation: Float = 0f,
    val life: Float = 1f
)

enum class FoodType(
    val id: String,
    val emoji: String,
    val nameEn: String,
    val nameUr: String,
    val hungerGain: Int,
    val coinReward: Int,
    val cost: Int
) {
    APPLE("apple", "🍎", "Apple", "سیب", 16, 4, 0),
    BURGER("burger", "🍔", "Burger", "برگر", 28, 6, 0),
    PIZZA("pizza", "🍕", "Pizza", "پیزا", 24, 5, 0),
    ICE_CREAM("ice_cream", "🍦", "Ice Cream", "آئس کریم", 14, 7, 5),
    JUICE("juice", "🧃", "Juice", "جوس", 18, 4, 0),
    CHILI("chili", "🌶️", "Chili!", "مرچ!", 8, 12, 0)
}

enum class WardrobeCategory(val nameEn: String, val nameUr: String) {
    OUTFIT("Outfits", "لباس"),
    HAT("Hats", "ٹوپی"),
    GLASSES("Eyewear", "چشمہ"),
    NECKWEAR("Neck", "گلے کا")
}

data class WardrobeItem(
    val id: String,
    val category: WardrobeCategory,
    val nameEn: String,
    val nameUr: String,
    val price: Int,
    val emoji: String,
    val accentColor: Color
)

object GameCatalog {
    val skinSwatches: List<Long> = listOf(
        0xFF8E9AAF, // Classic silver cat
        0xFFFFC8A2, // Warm peach
        0xFFE8A87C, // Honey tan
        0xFFC68652, // Caramel
        0xFF8D5524, // Deep brown
        0xFFFFE5EC, // Soft bunny pink
        0xFFF7F7F7, // Panda white
        0xFF6DD5FA, // Cool robot blue
        0xFFFF9F43, // Ginger orange
        0xFFA29BFE  // Dreamy lavender
    )

    val hairSwatches: List<Long> = listOf(
        0xFF2D2424, // Espresso
        0xFF6F4E37, // Chestnut
        0xFFFFB703, // Golden blonde
        0xFFFF595E, // Coral red
        0xFF3A86FF, // Electric blue
        0xFF8338EC, // Violet
        0xFF00B4A6, // Mint teal
        0xFFE9ECEF  // Silver
    )

    val eyeSwatches: List<Long> = listOf(
        0xFF2ECC71, // Emerald green
        0xFF3498DB, // Sky blue
        0xFF6F4E37, // Warm brown
        0xFF9B59B6, // Amethyst
        0xFF2C3E50, // Charcoal
        0xFFF39C12  // Amber gold
    )

    val outfitSwatches: List<Long> = listOf(
        0xFFFF6B35, // Coral
        0xFF00B4A6, // Teal
        0xFF3A86FF, // Royal blue
        0xFFFF4F8B, // Berry pink
        0xFFFFC83B, // Sunny gold
        0xFF8C52FF, // Purple
        0xFF2ED573, // Mint
        0xFF2D3436  // Sleek dark
    )

    val wardrobeItems: List<WardrobeItem> = listOf(
        // Outfits
        WardrobeItem("outfit_hoodie", WardrobeCategory.OUTFIT, "Hoodie", "ہوڈی", 0, "🧥", Color(0xFFFF6B35)),
        WardrobeItem("outfit_tshirt", WardrobeCategory.OUTFIT, "Tee", "ٹی شرٹ", 0, "👕", Color(0xFF00B4A6)),
        WardrobeItem("outfit_suit", WardrobeCategory.OUTFIT, "Tuxedo", "سوٹ", 40, "🤵", Color(0xFF2D3436)),
        WardrobeItem("outfit_hero", WardrobeCategory.OUTFIT, "Hero Cape", "سپر ہیرو", 60, "🦸", Color(0xFFE63946)),
        WardrobeItem("outfit_dress", WardrobeCategory.OUTFIT, "Star Dress", "فراک", 35, "👗", Color(0xFFFF4F8B)),
        WardrobeItem("outfit_jersey", WardrobeCategory.OUTFIT, "Jersey", "جرسی", 25, "🎽", Color(0xFF3A86FF)),
        // Hats
        WardrobeItem("hat_none", WardrobeCategory.HAT, "None", "کوئی نہیں", 0, "✖️", Color(0xFF95A5A6)),
        WardrobeItem("hat_cap", WardrobeCategory.HAT, "Cap", "کیپ", 0, "🧢", Color(0xFF3A86FF)),
        WardrobeItem("hat_crown", WardrobeCategory.HAT, "Crown", "تاج", 50, "👑", Color(0xFFFFC83B)),
        WardrobeItem("hat_wizard", WardrobeCategory.HAT, "Wizard", "جادوگر", 45, "🧙", Color(0xFF8C52FF)),
        WardrobeItem("hat_party", WardrobeCategory.HAT, "Party", "پارٹی", 20, "🥳", Color(0xFFFF4F8B)),
        WardrobeItem("hat_beanie", WardrobeCategory.HAT, "Beanie", "ٹوپ", 25, "🧶", Color(0xFFFF6B35)),
        // Glasses
        WardrobeItem("glasses_none", WardrobeCategory.GLASSES, "None", "کوئی نہیں", 0, "✖️", Color(0xFF95A5A6)),
        WardrobeItem("glasses_shades", WardrobeCategory.GLASSES, "Shades", "کالا چشمہ", 0, "🕶️", Color(0xFF2D3436)),
        WardrobeItem("glasses_round", WardrobeCategory.GLASSES, "Round", "گول چشمہ", 25, "👓", Color(0xFFD99A00)),
        WardrobeItem("glasses_star", WardrobeCategory.GLASSES, "Star", "اسٹار", 40, "🤩", Color(0xFFFF4F8B)),
        WardrobeItem("glasses_vr", WardrobeCategory.GLASSES, "Cyber", "سائبر", 55, "🥽", Color(0xFF00B4A6)),
        // Neckwear
        WardrobeItem("neck_none", WardrobeCategory.NECKWEAR, "None", "کوئی نہیں", 0, "✖️", Color(0xFF95A5A6)),
        WardrobeItem("neck_bowtie", WardrobeCategory.NECKWEAR, "Bowtie", "بو ٹائی", 0, "🎀", Color(0xFFFF4F8B)),
        WardrobeItem("neck_scarf", WardrobeCategory.NECKWEAR, "Scarf", "اسکارف", 20, "🧣", Color(0xFFE63946)),
        WardrobeItem("neck_chain", WardrobeCategory.NECKWEAR, "Gold Chain", "چین", 45, "🏅", Color(0xFFFFC83B)),
        WardrobeItem("neck_headphones", WardrobeCategory.NECKWEAR, "Beats", "ہیڈ فون", 35, "🎧", Color(0xFF00B4A6))
    )

    val freeDefaultItemIds: Set<String> = wardrobeItems.filter { it.price == 0 }.map { it.id }.toSet()
}
