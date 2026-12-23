package com.example.ui.character

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class NormRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) * 0.5f
    val centerY: Float get() = (top + bottom) * 0.5f
}

/**
 * Defines normalized [0..1] body part bounding boxes, rotation pivots, and facial landmarks
 * inside each trimmed 3D character PNG so every limb and expression lines up precisely.
 */
data class CharacterRigSpec(
    val key: String,
    val headRect: NormRect,
    val neckPivot: Offset,
    val torsoRect: NormRect,
    val leftArmRect: NormRect,
    val leftShoulderPivot: Offset,
    val rightArmRect: NormRect,
    val rightShoulderPivot: Offset,
    val leftLegRect: NormRect,
    val leftHipPivot: Offset,
    val rightLegRect: NormRect,
    val rightHipPivot: Offset,
    val tailRect: NormRect?,
    val tailPivot: Offset,
    val leftEyeCenter: Offset,
    val rightEyeCenter: Offset,
    val eyeRadiusX: Float,
    val eyeRadiusY: Float,
    val mouthCenter: Offset,
    val mouthWidth: Float,
    val mouthHeight: Float,
    val leftCheek: Offset,
    val rightCheek: Offset,
    val hatCenter: Offset,
    val hatWidthRatio: Float,
    val glassesCenterY: Float,
    val glassesWidthRatio: Float,
    val eyelidColor: Color,
    val mouthMaskColor: Color,
    val accentIrisColor: Color,
    val hasOpenMouthArt: Boolean = false,
    val pawsInFrontOfTorso: Boolean = false
)

object CharacterRigs {
    // Measured precisely against cleaned 749x1060 img_char_cat_3d.png
    val Cat3D = CharacterRigSpec(
        key = "cat_3d",
        headRect = NormRect(0.24f, 0.00f, 0.87f, 0.34f),
        neckPivot = Offset(0.56f, 0.33f),
        torsoRect = NormRect(0.32f, 0.31f, 0.79f, 0.73f),
        leftArmRect = NormRect(0.08f, 0.37f, 0.355f, 0.695f),
        leftShoulderPivot = Offset(0.34f, 0.415f),
        rightArmRect = NormRect(0.755f, 0.37f, 1.00f, 0.695f),
        rightShoulderPivot = Offset(0.77f, 0.415f),
        leftLegRect = NormRect(0.27f, 0.705f, 0.545f, 1.00f),
        leftHipPivot = Offset(0.435f, 0.715f),
        rightLegRect = NormRect(0.565f, 0.705f, 0.86f, 1.00f),
        rightHipPivot = Offset(0.665f, 0.715f),
        tailRect = NormRect(0.00f, 0.65f, 0.34f, 0.90f),
        tailPivot = Offset(0.33f, 0.78f),
        leftEyeCenter = Offset(0.468f, 0.210f),
        rightEyeCenter = Offset(0.662f, 0.210f),
        eyeRadiusX = 0.056f,
        eyeRadiusY = 0.044f,
        mouthCenter = Offset(0.565f, 0.283f),
        mouthWidth = 0.175f,
        mouthHeight = 0.056f,
        leftCheek = Offset(0.395f, 0.258f),
        rightCheek = Offset(0.735f, 0.258f),
        hatCenter = Offset(0.565f, 0.085f),
        hatWidthRatio = 0.23f,
        glassesCenterY = 0.210f,
        glassesWidthRatio = 0.24f,
        eyelidColor = Color(0xFF8AA8C0),
        mouthMaskColor = Color(0xFFC8D7E4),
        accentIrisColor = Color(0xFF18D17B)
    )

    // Measured precisely against cleaned 606x1043 img_char_dog_3d.png
    val Dog3D = CharacterRigSpec(
        key = "dog_3d",
        headRect = NormRect(0.04f, 0.00f, 0.82f, 0.355f),
        neckPivot = Offset(0.41f, 0.34f),
        torsoRect = NormRect(0.03f, 0.32f, 0.79f, 0.73f),
        leftArmRect = NormRect(0.08f, 0.46f, 0.335f, 0.62f),
        leftShoulderPivot = Offset(0.145f, 0.505f),
        rightArmRect = NormRect(0.465f, 0.46f, 0.725f, 0.62f),
        rightShoulderPivot = Offset(0.665f, 0.505f),
        leftLegRect = NormRect(0.05f, 0.71f, 0.41f, 1.00f),
        leftHipPivot = Offset(0.255f, 0.72f),
        rightLegRect = NormRect(0.45f, 0.71f, 0.79f, 1.00f),
        rightHipPivot = Offset(0.585f, 0.72f),
        tailRect = NormRect(0.675f, 0.53f, 1.00f, 0.84f),
        tailPivot = Offset(0.685f, 0.73f),
        leftEyeCenter = Offset(0.295f, 0.212f),
        rightEyeCenter = Offset(0.525f, 0.212f),
        eyeRadiusX = 0.058f,
        eyeRadiusY = 0.044f,
        mouthCenter = Offset(0.410f, 0.305f),
        mouthWidth = 0.21f,
        mouthHeight = 0.068f,
        leftCheek = Offset(0.20f, 0.265f),
        rightCheek = Offset(0.62f, 0.265f),
        hatCenter = Offset(0.41f, 0.095f),
        hatWidthRatio = 0.25f,
        glassesCenterY = 0.212f,
        glassesWidthRatio = 0.27f,
        eyelidColor = Color(0xFFE7B16C),
        mouthMaskColor = Color(0xFFEBD6BA),
        accentIrisColor = Color(0xFFD9720C),
        hasOpenMouthArt = true,
        pawsInFrontOfTorso = true
    )

    // Measured precisely against cleaned 643x1060 img_char_fox_3d.png
    val Fox3D = CharacterRigSpec(
        key = "fox_3d",
        headRect = NormRect(0.20f, 0.00f, 0.89f, 0.33f),
        neckPivot = Offset(0.55f, 0.32f),
        torsoRect = NormRect(0.34f, 0.30f, 0.76f, 0.72f),
        leftArmRect = NormRect(0.08f, 0.365f, 0.37f, 0.715f),
        leftShoulderPivot = Offset(0.355f, 0.405f),
        rightArmRect = NormRect(0.73f, 0.365f, 1.00f, 0.715f),
        rightShoulderPivot = Offset(0.745f, 0.405f),
        leftLegRect = NormRect(0.25f, 0.70f, 0.505f, 1.00f),
        leftHipPivot = Offset(0.425f, 0.715f),
        rightLegRect = NormRect(0.535f, 0.70f, 0.855f, 1.00f),
        rightHipPivot = Offset(0.64f, 0.715f),
        tailRect = NormRect(0.00f, 0.67f, 0.40f, 0.91f),
        tailPivot = Offset(0.36f, 0.76f),
        leftEyeCenter = Offset(0.455f, 0.214f),
        rightEyeCenter = Offset(0.642f, 0.214f),
        eyeRadiusX = 0.052f,
        eyeRadiusY = 0.036f,
        mouthCenter = Offset(0.550f, 0.281f),
        mouthWidth = 0.165f,
        mouthHeight = 0.052f,
        leftCheek = Offset(0.375f, 0.258f),
        rightCheek = Offset(0.725f, 0.258f),
        hatCenter = Offset(0.55f, 0.085f),
        hatWidthRatio = 0.24f,
        glassesCenterY = 0.214f,
        glassesWidthRatio = 0.23f,
        eyelidColor = Color(0xFFB5DFE2),
        mouthMaskColor = Color(0xFFE3ECEE),
        accentIrisColor = Color(0xFF00C9E8)
    )

    // Generic balanced standing rig for AI_3D user-created characters
    val GenericAi3D = CharacterRigSpec(
        key = "ai_3d",
        headRect = NormRect(0.20f, 0.00f, 0.80f, 0.34f),
        neckPivot = Offset(0.50f, 0.33f),
        torsoRect = NormRect(0.29f, 0.31f, 0.71f, 0.72f),
        leftArmRect = NormRect(0.02f, 0.36f, 0.315f, 0.70f),
        leftShoulderPivot = Offset(0.305f, 0.41f),
        rightArmRect = NormRect(0.685f, 0.36f, 0.98f, 0.70f),
        rightShoulderPivot = Offset(0.695f, 0.41f),
        leftLegRect = NormRect(0.22f, 0.705f, 0.50f, 1.00f),
        leftHipPivot = Offset(0.40f, 0.715f),
        rightLegRect = NormRect(0.50f, 0.705f, 0.78f, 1.00f),
        rightHipPivot = Offset(0.60f, 0.715f),
        tailRect = null,
        tailPivot = Offset(0.5f, 0.72f),
        leftEyeCenter = Offset(0.425f, 0.205f),
        rightEyeCenter = Offset(0.575f, 0.205f),
        eyeRadiusX = 0.044f,
        eyeRadiusY = 0.036f,
        mouthCenter = Offset(0.50f, 0.278f),
        mouthWidth = 0.14f,
        mouthHeight = 0.048f,
        leftCheek = Offset(0.36f, 0.248f),
        rightCheek = Offset(0.64f, 0.248f),
        hatCenter = Offset(0.50f, 0.08f),
        hatWidthRatio = 0.22f,
        glassesCenterY = 0.205f,
        glassesWidthRatio = 0.22f,
        eyelidColor = Color(0xFFD9C4B0),
        mouthMaskColor = Color(0xFFE6D5C5),
        accentIrisColor = Color(0xFF00E5FF)
    )

    fun forPreset(presetAssetKey: String?, isAi3D: Boolean = false): CharacterRigSpec {
        if (isAi3D) return GenericAi3D
        return when (presetAssetKey) {
            "dog_3d" -> Dog3D
            "fox_3d" -> Fox3D
            else -> Cat3D
        }
    }
}
