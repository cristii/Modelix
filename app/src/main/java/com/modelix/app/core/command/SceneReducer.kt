package com.modelix.app.core.command

import com.modelix.app.core.scene.MaterialId
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.SceneObject
import com.modelix.app.core.scene.SceneState

class SceneReducer {
    fun reduce(state: SceneState, command: EditorCommand): CommandResult {
        return when (command) {
            is CreatePrimitiveCommand -> createPrimitive(state, command)
            is DeleteObjectsCommand -> deleteObjects(state, command)
            is SelectObjectCommand -> selectObject(state, command)
            is SetActiveToolCommand -> applyWithUndo(
                state = state.copy(activeTool = command.tool, dirty = true),
                undoCommand = SetActiveToolCommand(state.activeTool)
            )
            is SetActiveModeCommand -> applyWithUndo(
                state = state.copy(activeMode = command.mode, dirty = true),
                undoCommand = SetActiveModeCommand(state.activeMode)
            )
            is SetMaterialColorCommand -> setMaterialColor(state, command)
            is SetTransformCommand -> setTransform(state, command)
        }
    }

    private fun createPrimitive(
        state: SceneState,
        command: CreatePrimitiveCommand
    ): CommandResult {
        if (state.objects.size >= MAX_OBJECTS) {
            return CommandResult.Rejected("Modelix MVP is capped at $MAX_OBJECTS objects.")
        }

        val objectId = nextObjectId(state)
        val materialId = nextMaterialId(state)
        val material = command.material.copy(id = materialId)
        val sceneObject = SceneObject(
            id = objectId,
            name = command.name,
            kind = command.kind,
            transform = command.transform,
            materialId = materialId
        )
        val nextState = state.copy(
            objects = state.objects + (objectId to sceneObject),
            rootObjectIds = state.rootObjectIds + objectId,
            selectedObjectIds = setOf(objectId),
            materials = state.materials + (materialId to material),
            dirty = true
        )

        return applyWithUndo(nextState, DeleteObjectsCommand(setOf(objectId)))
    }

    private fun deleteObjects(
        state: SceneState,
        command: DeleteObjectsCommand
    ): CommandResult {
        if (command.objectIds.isEmpty()) {
            return CommandResult.Rejected("No objects selected.")
        }
        if (command.objectIds.size == state.objects.size) {
            return CommandResult.Rejected("Delete-all needs a confirmation flow first.")
        }

        val nextState = state.copy(
            objects = state.objects - command.objectIds,
            rootObjectIds = state.rootObjectIds.filterNot(command.objectIds::contains),
            selectedObjectIds = state.selectedObjectIds - command.objectIds,
            dirty = true
        )

        // TODO: undo delete should restore the removed object graph and materials.
        return applyWithUndo(nextState, SelectObjectCommand(state.selectedObjectIds.firstOrNull()))
    }

    private fun selectObject(
        state: SceneState,
        command: SelectObjectCommand
    ): CommandResult {
        val nextSelection = command.objectId?.let { objectId ->
            if (!state.objects.containsKey(objectId)) {
                return CommandResult.Rejected("Object ${objectId.value} does not exist.")
            }
            setOf(objectId)
        } ?: emptySet()

        return applyWithUndo(
            state = state.copy(selectedObjectIds = nextSelection),
            undoCommand = SelectObjectCommand(state.selectedObjectIds.firstOrNull())
        )
    }

    private fun setTransform(
        state: SceneState,
        command: SetTransformCommand
    ): CommandResult {
        val target = state.objects[command.objectId]
            ?: return CommandResult.Rejected("Object ${command.objectId.value} does not exist.")
        if (command.newTransform.scale.x < 0f ||
            command.newTransform.scale.y < 0f ||
            command.newTransform.scale.z < 0f
        ) {
            return CommandResult.Rejected("Negative scale is not supported.")
        }

        return applyWithUndo(
            state = state.copy(
                objects = state.objects + (target.id to target.copy(transform = command.newTransform)),
                dirty = true
            ),
            undoCommand = command.copy(
                oldTransform = command.newTransform,
                newTransform = command.oldTransform
            )
        )
    }

    private fun setMaterialColor(
        state: SceneState,
        command: SetMaterialColorCommand
    ): CommandResult {
        val target = state.objects[command.objectId]
            ?: return CommandResult.Rejected("Object ${command.objectId.value} does not exist.")
        val materialId = target.materialId
            ?: return CommandResult.Rejected("${target.name} has no material.")
        val material = state.materials[materialId]
            ?: return CommandResult.Rejected("Material ${materialId.value} does not exist.")
        val clampedColor = command.color.copy(
            r = command.color.r.coerceIn(0f, 1f),
            g = command.color.g.coerceIn(0f, 1f),
            b = command.color.b.coerceIn(0f, 1f),
            a = command.color.a.coerceIn(0f, 1f)
        )
        val nextMaterial = material.copy(
            name = command.materialName ?: material.name,
            baseColor = clampedColor,
            roughness = command.roughness?.coerceIn(0f, 1f) ?: material.roughness,
            metallic = command.metallic?.coerceIn(0f, 1f) ?: material.metallic
        )

        return applyWithUndo(
            state = state.copy(
                materials = state.materials + (materialId to nextMaterial),
                dirty = true
            ),
            undoCommand = SetMaterialColorCommand(
                objectId = command.objectId,
                color = material.baseColor,
                materialName = material.name,
                roughness = material.roughness,
                metallic = material.metallic
            )
        )
    }

    private fun applyWithUndo(
        state: SceneState,
        undoCommand: EditorCommand
    ): CommandResult.Applied {
        return CommandResult.Applied(
            newState = state,
            undoCommand = undoCommand
        )
    }

    private fun nextObjectId(state: SceneState): ObjectId {
        var index = state.objects.size + 1
        var id = ObjectId("obj_$index")
        while (state.objects.containsKey(id)) {
            index += 1
            id = ObjectId("obj_$index")
        }
        return id
    }

    private fun nextMaterialId(state: SceneState): MaterialId {
        var index = state.materials.size + 1
        var id = MaterialId("mat_$index")
        while (state.materials.containsKey(id)) {
            index += 1
            id = MaterialId("mat_$index")
        }
        return id
    }

    private companion object {
        const val MAX_OBJECTS = 100
    }
}
