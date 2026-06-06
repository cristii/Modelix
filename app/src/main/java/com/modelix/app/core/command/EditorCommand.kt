package com.modelix.app.core.command

import com.modelix.app.core.scene.ColorRgba
import com.modelix.app.core.scene.EditorMode
import com.modelix.app.core.scene.EditorTool
import com.modelix.app.core.scene.MaterialDef
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.Transform

sealed interface EditorCommand {
    val label: String
}

data class CreatePrimitiveCommand(
    val kind: ObjectKind,
    val name: String,
    val transform: Transform,
    val material: MaterialDef
) : EditorCommand {
    override val label: String = "Create $kind"
}

data class DeleteObjectsCommand(
    val objectIds: Set<ObjectId>
) : EditorCommand {
    override val label: String = "Delete Objects"
}

data class SelectObjectCommand(
    val objectId: ObjectId?
) : EditorCommand {
    override val label: String = "Select Object"
}

data class SetActiveToolCommand(
    val tool: EditorTool
) : EditorCommand {
    override val label: String = "Set Tool"
}

data class SetActiveModeCommand(
    val mode: EditorMode
) : EditorCommand {
    override val label: String = "Set Mode"
}

data class SetTransformCommand(
    val objectId: ObjectId,
    val oldTransform: Transform,
    val newTransform: Transform
) : EditorCommand {
    override val label: String = "Set Transform"
}

data class SetMaterialColorCommand(
    val objectId: ObjectId,
    val color: ColorRgba,
    val materialName: String? = null,
    val roughness: Float? = null,
    val metallic: Float? = null
) : EditorCommand {
    override val label: String = "Set Material Color"
}
