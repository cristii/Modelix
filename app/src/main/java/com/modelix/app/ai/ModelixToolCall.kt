package com.modelix.app.ai

import com.modelix.app.core.scene.ObjectKind

sealed interface ModelixToolCall {
    val name: String
}

enum class PrimitiveKind {
    Cube,
    Sphere,
    Cylinder,
    Plane;

    fun toObjectKind(): ObjectKind {
        return when (this) {
            Cube -> ObjectKind.Cube
            Sphere -> ObjectKind.Sphere
            Cylinder -> ObjectKind.Cylinder
            Plane -> ObjectKind.Plane
        }
    }

    companion object {
        fun fromToolValue(value: String): PrimitiveKind? {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
        }
    }
}

data class CreatePrimitiveCall(
    val kind: PrimitiveKind,
    val objectName: String?,
    val colorHex: String?
) : ModelixToolCall {
    override val name: String = "create_primitive"
}

data class SelectObjectCall(
    val target: String
) : ModelixToolCall {
    override val name: String = "select_object"
}

data class MoveSelectedCall(
    val x: Float,
    val y: Float,
    val z: Float
) : ModelixToolCall {
    override val name: String = "move_selected"
}

data class RotateSelectedCall(
    val xDegrees: Float,
    val yDegrees: Float,
    val zDegrees: Float
) : ModelixToolCall {
    override val name: String = "rotate_selected"
}

data class ScaleSelectedCall(
    val x: Float,
    val y: Float,
    val z: Float
) : ModelixToolCall {
    override val name: String = "scale_selected"
}

data class SetMaterialCall(
    val target: String?,
    val colorHex: String?,
    val roughness: Float?,
    val metallic: Float?
) : ModelixToolCall {
    override val name: String = "set_material"
}

data object DeleteSelectedCall : ModelixToolCall {
    override val name: String = "delete_selected"
}

data object DuplicateSelectedCall : ModelixToolCall {
    override val name: String = "duplicate_selected"
}
