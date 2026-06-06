package com.modelix.app.ai

import com.modelix.app.core.command.CreatePrimitiveCommand
import com.modelix.app.core.command.DeleteObjectsCommand
import com.modelix.app.core.command.EditorCommand
import com.modelix.app.core.command.SelectObjectCommand
import com.modelix.app.core.command.SetMaterialColorCommand
import com.modelix.app.core.command.SetTransformCommand
import com.modelix.app.core.scene.ColorRgba
import com.modelix.app.core.scene.MaterialDef
import com.modelix.app.core.scene.MaterialId
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.Transform
import com.modelix.app.core.scene.Vec3

data class ToolProposal(
    val command: EditorCommand,
    val explanation: String
)

data class ToolConversionResult(
    val commands: List<EditorCommand>,
    val plannedActions: List<String>,
    val risk: CommandRisk,
    val requiresConfirmation: Boolean
)

class ModellingTools {
    fun convertToolCalls(
        calls: List<ModelixToolCall>,
        sceneSummary: SceneSummary,
        requiresConfirmation: Boolean
    ): ToolConversionResult {
        val commands = mutableListOf<EditorCommand>()
        val plannedActions = mutableListOf<String>()
        var risk = if (calls.size > 3) CommandRisk.LargeSceneChange else CommandRisk.SafeSmallEdit

        calls.forEach { call ->
            when (call) {
                is CreatePrimitiveCall -> {
                    val name = call.objectName ?: "${call.kind.name} ${sceneSummary.objectCount + commands.size + 1}"
                    commands += CreatePrimitiveCommand(
                        kind = call.kind.toObjectKind(),
                        name = name,
                        transform = Transform(position = Vec3(sceneSummary.objectCount * 0.15f, 0.25f, 0f)),
                        material = MaterialDef(
                            id = MaterialId("ai_preview_material"),
                            name = "AI Material",
                            baseColor = call.colorHex?.toColorRgba() ?: ColorRgba(0.48f, 0.28f, 1f)
                        )
                    )
                    plannedActions += "Create ${call.kind.name.lowercase()} named $name"
                }
                is SelectObjectCall -> {
                    val target = sceneSummary.findObject(call.target)
                    if (target != null) {
                        commands += SelectObjectCommand(ObjectId(target.id))
                        plannedActions += "Select ${target.name}"
                    }
                }
                is MoveSelectedCall -> {
                    val selected = sceneSummary.selectedObject()
                    if (selected != null) {
                        commands += SetTransformCommand(
                            objectId = ObjectId(selected.id),
                            oldTransform = selected.transform,
                            newTransform = selected.transform.copy(position = Vec3(call.x, call.y, call.z))
                        )
                        plannedActions += "Move selected to X ${call.x.format()}, Y ${call.y.format()}, Z ${call.z.format()}"
                    }
                }
                is RotateSelectedCall -> {
                    val selected = sceneSummary.selectedObject()
                    if (selected != null) {
                        commands += SetTransformCommand(
                            objectId = ObjectId(selected.id),
                            oldTransform = selected.transform,
                            newTransform = selected.transform
                        )
                        plannedActions += "Rotate selected by X ${call.xDegrees.format()} deg, Y ${call.yDegrees.format()} deg, Z ${call.zDegrees.format()} deg"
                    }
                }
                is ScaleSelectedCall -> {
                    val selected = sceneSummary.selectedObject()
                    if (selected != null) {
                        commands += SetTransformCommand(
                            objectId = ObjectId(selected.id),
                            oldTransform = selected.transform,
                            newTransform = selected.transform.copy(scale = Vec3(call.x, call.y, call.z))
                        )
                        plannedActions += "Scale selected to X ${call.x.format()}, Y ${call.y.format()}, Z ${call.z.format()}"
                    }
                }
                is SetMaterialCall -> {
                    val target = sceneSummary.resolveTarget(call.target)
                    if (target != null) {
                        commands += SetMaterialColorCommand(
                            objectId = ObjectId(target.id),
                            color = call.colorHex?.toColorRgba() ?: target.materialColor ?: ColorRgba(0.19f, 0.10f, 0.05f),
                            materialName = if (call.colorHex != null) "AI Material" else target.materialName,
                            roughness = call.roughness,
                            metallic = call.metallic
                        )
                        val colorText = call.colorHex?.let { " to $it" } ?: ""
                        plannedActions += "Set ${target.name} material$colorText"
                        call.roughness?.let { plannedActions += "Roughness ${it.format()}" }
                        call.metallic?.let { plannedActions += "Metallic ${it.format()}" }
                    }
                }
                DeleteSelectedCall -> {
                    val selected = sceneSummary.selectedObject()
                    if (selected != null) {
                        commands += DeleteObjectsCommand(setOf(ObjectId(selected.id)))
                        plannedActions += "Delete selected object ${selected.name}"
                        risk = CommandRisk.Destructive
                    }
                }
                DuplicateSelectedCall -> {
                    val selected = sceneSummary.selectedObject()
                    if (selected != null) {
                        val primitiveKind = selected.kind.toPrimitiveKind() ?: PrimitiveKind.Cube
                        commands += CreatePrimitiveCommand(
                            kind = primitiveKind.toObjectKind(),
                            name = "${selected.name} Copy",
                            transform = selected.transform.copy(
                                position = selected.transform.position.copy(x = selected.transform.position.x + 0.35f)
                            ),
                            material = MaterialDef(
                                id = MaterialId("ai_duplicate_material"),
                                name = selected.materialName ?: "Duplicated Material",
                                baseColor = selected.materialColor ?: ColorRgba(0.48f, 0.28f, 1f)
                            )
                        )
                        plannedActions += "Duplicate selected object ${selected.name}"
                    }
                }
            }
        }

        return ToolConversionResult(
            commands = commands,
            plannedActions = plannedActions,
            risk = if (requiresConfirmation) CommandRisk.Destructive else risk,
            requiresConfirmation = requiresConfirmation
        )
    }

    fun createPrimitive(
        kind: String,
        name: String,
        colorHex: String?
    ): ToolProposal {
        return ToolProposal(
            command = CreatePrimitiveCommand(
                kind = kind.toObjectKind(),
                name = name,
                transform = Transform(),
                material = MaterialDef(
                    id = MaterialId("tool_preview_material"),
                    name = "Tool Material",
                    baseColor = colorHex?.toColorRgba() ?: ColorRgba(0.48f, 0.28f, 1f)
                )
            ),
            explanation = "Create a primitive object named $name."
        )
    }

    fun selectObject(name: String): ToolProposal {
        return ToolProposal(
            command = SelectObjectCommand(null),
            explanation = "Select $name if it exists. Use convertToolCalls with a SceneSummary for real conversion."
        )
    }

    fun moveSelected(x: Float, y: Float, z: Float): ToolProposal {
        return ToolProposal(
            command = SetTransformCommand(
                objectId = ObjectId("preview_selected"),
                oldTransform = Transform(),
                newTransform = Transform(position = Vec3(x, y, z))
            ),
            explanation = "Move the selected object."
        )
    }

    fun rotateSelected(xDegrees: Float, yDegrees: Float, zDegrees: Float): ToolProposal {
        return ToolProposal(
            command = SetTransformCommand(
                objectId = ObjectId("preview_selected"),
                oldTransform = Transform(),
                newTransform = Transform()
            ),
            explanation = "Rotation preview requested: X $xDegrees, Y $yDegrees, Z $zDegrees."
        )
    }

    fun scaleSelected(x: Float, y: Float, z: Float): ToolProposal {
        return ToolProposal(
            command = SetTransformCommand(
                objectId = ObjectId("preview_selected"),
                oldTransform = Transform(),
                newTransform = Transform(scale = Vec3(x, y, z))
            ),
            explanation = "Scale the selected object."
        )
    }

    fun setMaterial(
        target: String,
        colorHex: String?,
        roughness: Float?,
        metallic: Float?
    ): ToolProposal {
        return ToolProposal(
            command = SetMaterialColorCommand(
                objectId = ObjectId("preview_selected"),
                color = colorHex?.toColorRgba() ?: ColorRgba(0.19f, 0.10f, 0.05f),
                materialName = target,
                roughness = roughness,
                metallic = metallic
            ),
            explanation = "Set material color. Roughness $roughness, metallic $metallic are scaffolded."
        )
    }

    private fun String.toObjectKind(): ObjectKind {
        return ObjectKind.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }
            ?: ObjectKind.Cube
    }

    private fun String.toColorRgba(): ColorRgba {
        val clean = removePrefix("#")
        if (clean.length != 6) return ColorRgba(0.48f, 0.28f, 1f)
        return ColorRgba(
            r = clean.substring(0, 2).toInt(16) / 255f,
            g = clean.substring(2, 4).toInt(16) / 255f,
            b = clean.substring(4, 6).toInt(16) / 255f
        )
    }

    private fun SceneSummary.selectedObject(): SceneObjectSummary? {
        val selectedId = selectedObjectId?.value ?: return null
        return objects.firstOrNull { it.id == selectedId }
    }

    private fun SceneSummary.resolveTarget(target: String?): SceneObjectSummary? {
        if (target == null || target.equals("selected", ignoreCase = true)) {
            return selectedObject()
        }
        return findObject(target)
    }

    private fun SceneSummary.findObject(target: String): SceneObjectSummary? {
        return objects.firstOrNull {
            it.id.equals(target, ignoreCase = true) ||
                it.name.equals(target, ignoreCase = true)
        }
    }

    private fun ObjectKind.toPrimitiveKind(): PrimitiveKind? {
        return when (this) {
            ObjectKind.Cube -> PrimitiveKind.Cube
            ObjectKind.Sphere -> PrimitiveKind.Sphere
            ObjectKind.Cylinder -> PrimitiveKind.Cylinder
            ObjectKind.Plane -> PrimitiveKind.Plane
            else -> null
        }
    }

    private fun Float.format(): String = "%.2f".format(this)
}
