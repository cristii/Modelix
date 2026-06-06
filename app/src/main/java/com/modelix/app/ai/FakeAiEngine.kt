package com.modelix.app.ai

import com.modelix.app.core.command.CreatePrimitiveCommand
import com.modelix.app.core.command.EditorCommand
import com.modelix.app.core.command.SetMaterialColorCommand
import com.modelix.app.core.scene.ColorRgba
import com.modelix.app.core.scene.MaterialDef
import com.modelix.app.core.scene.MaterialId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.Transform
import com.modelix.app.core.scene.Vec3

class FakeAiEngine : AiEngine {
    override suspend fun proposeCommands(
        prompt: String,
        sceneSummary: SceneSummary
    ): AiCommandPreview {
        val normalized = prompt.lowercase()
        val commands = mutableListOf<EditorCommand>()
        val selectedId = sceneSummary.selectedObjectId

        if (selectedId != null && ("wood" in normalized || "dark" in normalized)) {
            commands += SetMaterialColorCommand(
                objectId = selectedId,
                color = ColorRgba(0.19f, 0.10f, 0.05f),
                materialName = "Dark Wood"
            )
        }

        if ("cube" in normalized || "box" in normalized) {
            commands += CreatePrimitiveCommand(
                kind = ObjectKind.Cube,
                name = "AI Cube",
                transform = Transform(position = Vec3(0f, 0.35f, 0f)),
                material = MaterialDef(
                    id = MaterialId("ai_preview_material"),
                    name = "AI Purple",
                    baseColor = ColorRgba(0.48f, 0.28f, 1f)
                )
            )
        }

        val safeCommands = commands.ifEmpty {
            selectedId?.let {
                listOf(
                    SetMaterialColorCommand(
                        objectId = it,
                        color = ColorRgba(0.32f, 0.25f, 0.58f),
                        materialName = "AI Accent"
                    )
                )
            } ?: emptyList()
        }

        return AiCommandPreview(
            userPrompt = prompt,
            proposedCommands = safeCommands,
            risk = CommandRisk.SafeSmallEdit,
            summary = if (safeCommands.isEmpty()) {
                "No safe edit found for this prompt yet."
            } else {
                "Preview: ${safeCommands.joinToString { it.label.lowercase() }}."
            },
            plannedActions = safeCommands.map { it.toPlannedAction() }
        )
    }

    private fun EditorCommand.toPlannedAction(): String {
        return when (this) {
            is SetMaterialColorCommand -> "Set selected material to ${materialName ?: "AI color"}"
            is CreatePrimitiveCommand -> "Create ${kind.name.lowercase()} named $name"
            else -> label
        }
    }
}
