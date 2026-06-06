package com.modelix.app.ai

import com.modelix.app.core.command.EditorCommand
import com.modelix.app.core.scene.ColorRgba
import com.modelix.app.core.scene.EditorMode
import com.modelix.app.core.scene.EditorTool
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.Transform

data class SceneSummary(
    val projectName: String,
    val objectCount: Int,
    val activeMode: EditorMode = EditorMode.Object,
    val activeTool: EditorTool = EditorTool.Select,
    val selectedObjectId: ObjectId?,
    val selectedObjectName: String?,
    val selectedObjectKind: ObjectKind? = null,
    val selectedMaterialName: String? = null,
    val selectedMaterialColor: ColorRgba? = null,
    val selectedTransform: Transform? = null,
    val objects: List<SceneObjectSummary> = emptyList()
) {
    fun toPromptText(): String {
        val selectedText = if (selectedObjectName == null) {
            "Selected object: none"
        } else {
            "Selected object: $selectedObjectName, kind ${selectedObjectKind?.name ?: "Unknown"}, material ${selectedMaterialName ?: "none"}"
        }
        val objectText = objects.joinToString(separator = "\n") {
            "- ${it.name}, id ${it.id}, kind ${it.kind.name}, visible ${it.visible}, material ${it.materialName ?: "none"}"
        }
        return """
            Project: $projectName
            Mode: ${activeMode.name}
            Tool: ${activeTool.name}
            $selectedText
            Objects:
            $objectText
        """.trimIndent()
    }
}

data class SceneObjectSummary(
    val id: String,
    val name: String,
    val kind: ObjectKind,
    val visible: Boolean,
    val materialName: String?,
    val materialColor: ColorRgba?,
    val transform: Transform
)

data class AiCommandPreview(
    val userPrompt: String,
    val proposedCommands: List<EditorCommand>,
    val risk: CommandRisk,
    val summary: String,
    val plannedActions: List<String> = emptyList(),
    val requiresConfirmation: Boolean = false,
    val rejectedReason: String? = null
) {
    val isRejected: Boolean
        get() = rejectedReason != null

    companion object {
        fun rejected(
            reason: String,
            userPrompt: String = "",
            plannedActions: List<String> = emptyList()
        ): AiCommandPreview {
            return AiCommandPreview(
                userPrompt = userPrompt,
                proposedCommands = emptyList(),
                risk = CommandRisk.SafeSmallEdit,
                summary = reason,
                plannedActions = plannedActions,
                rejectedReason = reason
            )
        }
    }
}

enum class CommandRisk {
    SafeSmallEdit,
    LargeSceneChange,
    Destructive
}
