package com.modelix.app.core.scene

data class CameraState(
    val target: Vec3 = Vec3(),
    val distance: Float = 6f,
    val yawDegrees: Float = 45f,
    val pitchDegrees: Float = -25f,
    val projection: CameraProjection = CameraProjection.Perspective
)

enum class CameraProjection {
    Perspective,
    Orthographic
}

data class EnvironmentState(
    val gridVisible: Boolean = true,
    val exposure: Float = 1f,
    val backgroundColor: ColorRgba = ColorRgba(0.04f, 0.05f, 0.07f)
)
