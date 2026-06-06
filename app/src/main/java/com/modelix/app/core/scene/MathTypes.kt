package com.modelix.app.core.scene

data class Vec2(
    val x: Float = 0f,
    val y: Float = 0f
)

data class Vec3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
)

data class Quat(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val w: Float = 1f
)

data class Transform(
    val position: Vec3 = Vec3(),
    val rotation: Quat = Quat(),
    val scale: Vec3 = Vec3(1f, 1f, 1f)
)

data class TransformDelta(
    val position: Vec3 = Vec3(),
    val rotation: Quat = Quat(),
    val scale: Vec3 = Vec3(1f, 1f, 1f)
)
