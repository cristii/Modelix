package com.modelix.app.core.scene

data class AssetRef(
    val projectPath: String
)

data class ColorRgba(
    val r: Float,
    val g: Float,
    val b: Float,
    val a: Float = 1f
)

data class MaterialDef(
    val id: MaterialId,
    val name: String,
    val baseColor: ColorRgba,
    val roughness: Float = 0.5f,
    val metallic: Float = 0f,
    val alpha: Float = 1f,
    val baseColorTexture: AssetRef? = null,
    val normalTexture: AssetRef? = null
)
