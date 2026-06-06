package com.modelix.app.ai

import com.modelix.app.core.command.CreatePrimitiveCommand
import com.modelix.app.core.command.DeleteObjectsCommand
import com.modelix.app.core.command.EditorCommand
import com.modelix.app.core.command.SetMaterialColorCommand
import com.modelix.app.core.command.SetTransformCommand
import com.modelix.app.core.scene.SceneState
import kotlin.math.abs

sealed interface ValidationResult {
    data object Accepted : ValidationResult
    data class Rejected(val reason: String) : ValidationResult
}

sealed interface ToolCallValidationResult {
    data class Accepted(
        val calls: List<ModelixToolCall>,
        val requiresConfirmation: Boolean
    ) : ToolCallValidationResult

    data class Rejected(val reason: String) : ToolCallValidationResult
}

class ToolCallValidator {
    fun validateToolCalls(
        calls: List<ModelixToolCall>,
        sceneSummary: SceneSummary
    ): ToolCallValidationResult {
        if (calls.count { it is CreatePrimitiveCall } > MAX_CREATED_OBJECTS_PER_PROMPT) {
            return ToolCallValidationResult.Rejected("AI may create at most $MAX_CREATED_OBJECTS_PER_PROMPT objects from one prompt.")
        }

        val sanitizedCalls = mutableListOf<ModelixToolCall>()
        var requiresConfirmation = false

        calls.forEach { call ->
            when (call) {
                is CreatePrimitiveCall -> sanitizedCalls += call
                is SelectObjectCall -> {
                    if (!sceneSummary.hasObject(call.target)) {
                        return ToolCallValidationResult.Rejected("Unknown object: ${call.target}.")
                    }
                    sanitizedCalls += call
                }
                is MoveSelectedCall -> {
                    if (!sceneSummary.hasSelection()) {
                        return ToolCallValidationResult.Rejected("Move requires a selected object.")
                    }
                    if (listOf(call.x, call.y, call.z).any { abs(it) > MAX_MOVE_ABS }) {
                        return ToolCallValidationResult.Rejected("Move values must stay within +/-$MAX_MOVE_ABS.")
                    }
                    sanitizedCalls += call
                }
                is RotateSelectedCall -> {
                    if (!sceneSummary.hasSelection()) {
                        return ToolCallValidationResult.Rejected("Rotate requires a selected object.")
                    }
                    sanitizedCalls += call.copy(
                        xDegrees = call.xDegrees.coerceIn(-360f, 360f),
                        yDegrees = call.yDegrees.coerceIn(-360f, 360f),
                        zDegrees = call.zDegrees.coerceIn(-360f, 360f)
                    )
                }
                is ScaleSelectedCall -> {
                    if (!sceneSummary.hasSelection()) {
                        return ToolCallValidationResult.Rejected("Scale requires a selected object.")
                    }
                    val values = listOf(call.x, call.y, call.z)
                    if (values.any { it < 0f }) {
                        return ToolCallValidationResult.Rejected("Negative scale is invalid.")
                    }
                    if (values.any { it > HUGE_SCALE }) {
                        return ToolCallValidationResult.Rejected("Scale values above $HUGE_SCALE are too large.")
                    }
                    sanitizedCalls += call.copy(
                        x = call.x.coerceIn(MIN_SCALE, MAX_SCALE),
                        y = call.y.coerceIn(MIN_SCALE, MAX_SCALE),
                        z = call.z.coerceIn(MIN_SCALE, MAX_SCALE)
                    )
                }
                is SetMaterialCall -> {
                    val target = call.target
                    if (target != null && !target.equals("selected", ignoreCase = true) && !sceneSummary.hasObject(target)) {
                        return ToolCallValidationResult.Rejected("Unknown material target: $target.")
                    }
                    if (target == null && !sceneSummary.hasSelection()) {
                        return ToolCallValidationResult.Rejected("Set material requires a selected object or target.")
                    }
                    if (call.colorHex != null && !HEX_COLOR.matches(call.colorHex)) {
                        return ToolCallValidationResult.Rejected("Invalid material color.")
                    }
                    sanitizedCalls += call.copy(
                        roughness = call.roughness?.coerceIn(0f, 1f),
                        metallic = call.metallic?.coerceIn(0f, 1f)
                    )
                }
                DeleteSelectedCall -> {
                    if (!sceneSummary.hasSelection()) {
                        return ToolCallValidationResult.Rejected("Delete selected requires a selected object.")
                    }
                    requiresConfirmation = true
                    sanitizedCalls += call
                }
                DuplicateSelectedCall -> {
                    if (!sceneSummary.hasSelection()) {
                        return ToolCallValidationResult.Rejected("Duplicate requires a selected object.")
                    }
                    sanitizedCalls += call
                }
            }
        }

        return ToolCallValidationResult.Accepted(
            calls = sanitizedCalls,
            requiresConfirmation = requiresConfirmation
        )
    }

    fun validate(command: EditorCommand, scene: SceneState): ValidationResult {
        return when (command) {
            is CreatePrimitiveCommand -> validateCreate(scene)
            is DeleteObjectsCommand -> validateDelete(command, scene)
            is SetMaterialColorCommand -> validateMaterial(command, scene)
            is SetTransformCommand -> validateTransform(command, scene)
            else -> ValidationResult.Accepted
        }
    }

    private fun validateCreate(scene: SceneState): ValidationResult {
        return if (scene.objects.size >= 100) {
            ValidationResult.Rejected("Too many objects for the MVP scene budget.")
        } else {
            ValidationResult.Accepted
        }
    }

    private fun validateDelete(
        command: DeleteObjectsCommand,
        scene: SceneState
    ): ValidationResult {
        return if (command.objectIds.size == scene.objects.size) {
            ValidationResult.Rejected("Deleting the whole scene needs explicit confirmation.")
        } else {
            ValidationResult.Accepted
        }
    }

    private fun validateMaterial(
        command: SetMaterialColorCommand,
        scene: SceneState
    ): ValidationResult {
        if (!scene.objects.containsKey(command.objectId)) {
            return ValidationResult.Rejected("Unknown object id.")
        }
        val values = listOf(command.color.r, command.color.g, command.color.b, command.color.a)
        return if (values.any { it !in 0f..1f }) {
            ValidationResult.Rejected("Color channels must be between 0 and 1.")
        } else {
            ValidationResult.Accepted
        }
    }

    private fun validateTransform(
        command: SetTransformCommand,
        scene: SceneState
    ): ValidationResult {
        if (!scene.objects.containsKey(command.objectId)) {
            return ValidationResult.Rejected("Unknown object id.")
        }
        val scale = command.newTransform.scale
        val position = command.newTransform.position
        return if (scale.x < 0f || scale.y < 0f || scale.z < 0f) {
            ValidationResult.Rejected("Negative scale is invalid.")
        } else if (scale.x > HUGE_SCALE || scale.y > HUGE_SCALE || scale.z > HUGE_SCALE) {
            ValidationResult.Rejected("Scale values above $HUGE_SCALE are too large.")
        } else if (listOf(position.x, position.y, position.z).any { abs(it) > MAX_MOVE_ABS }) {
            ValidationResult.Rejected("Move values must stay within +/-$MAX_MOVE_ABS.")
        } else {
            ValidationResult.Accepted
        }
    }

    private fun SceneSummary.hasSelection(): Boolean = selectedObjectId != null

    private fun SceneSummary.hasObject(target: String): Boolean {
        return objects.any {
            it.id.equals(target, ignoreCase = true) ||
                it.name.equals(target, ignoreCase = true)
        }
    }

    private companion object {
        const val MAX_CREATED_OBJECTS_PER_PROMPT = 20
        const val MAX_MOVE_ABS = 25f
        const val MIN_SCALE = 0.05f
        const val MAX_SCALE = 10f
        const val HUGE_SCALE = 20f
        val HEX_COLOR = Regex("^#[0-9A-Fa-f]{6}$")
    }
}
