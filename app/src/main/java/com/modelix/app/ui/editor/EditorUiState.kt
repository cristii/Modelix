package com.modelix.app.ui.editor

import com.modelix.app.ai.AiCommandPreview
import com.modelix.app.ai.AiModelConfig
import com.modelix.app.core.scene.MaterialDef
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.SceneState
import com.modelix.app.core.scene.Transform

data class EditorUiState(
    val scene: SceneState,
    val selectedObjectSummary: SelectedObjectSummary?,
    val bottomSheet: EditorSheet = EditorSheet.Inspector,
    val isTablet: Boolean = false,
    val commandPreview: AiCommandPreview? = null,
    val errorMessage: String? = null,
    val isAiBusy: Boolean = false,
    val aiModelConfig: AiModelConfig = AiModelConfig(modelPath = null),
    val aiModelStatus: String = "Fake mode active. Select a .litertlm model to use Local mode."
)

data class SelectedObjectSummary(
    val id: ObjectId,
    val name: String,
    val kind: ObjectKind,
    val transform: Transform,
    val material: MaterialDef?
)

enum class EditorSheet {
    Inspector,
    AddObject,
    AiCommand,
    ObjectActions
}
