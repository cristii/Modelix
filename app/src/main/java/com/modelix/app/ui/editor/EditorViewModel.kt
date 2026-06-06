package com.modelix.app.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.modelix.app.ai.ValidationResult
import com.modelix.app.core.command.CommandResult
import com.modelix.app.core.command.CreatePrimitiveCommand
import com.modelix.app.core.command.EditorCommand
import com.modelix.app.core.command.SelectObjectCommand
import com.modelix.app.core.command.SetActiveModeCommand
import com.modelix.app.core.command.SetActiveToolCommand
import com.modelix.app.core.command.SetMaterialColorCommand
import com.modelix.app.core.command.SetTransformCommand
import com.modelix.app.core.scene.ColorRgba
import com.modelix.app.core.scene.EditorTool
import com.modelix.app.core.scene.MaterialDef
import com.modelix.app.core.scene.MaterialId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.SampleScene
import com.modelix.app.core.scene.SceneObject
import com.modelix.app.core.scene.SceneState
import com.modelix.app.core.scene.Transform
import com.modelix.app.core.scene.Vec3
import com.modelix.app.di.AppGraph
import kotlinx.coroutines.launch

class EditorViewModel(
    private val appGraph: AppGraph
) : ViewModel() {
    private val validator = appGraph.toolCallValidator

    var uiState by mutableStateOf(SampleScene.tinyHouse().toUiState())
        private set

    init {
        viewModelScope.launch {
            refreshAiModelConfig()
        }
    }

    fun onEvent(event: EditorUiEvent) {
        when (event) {
            is EditorUiEvent.SelectObject -> dispatch(SelectObjectCommand(event.objectId))
            is EditorUiEvent.SetActiveMode -> dispatch(SetActiveModeCommand(event.mode))
            is EditorUiEvent.SetActiveTool -> {
                dispatch(SetActiveToolCommand(event.tool))
                if (event.tool == EditorTool.Add) {
                    addPrimitive(ObjectKind.Cube)
                }
            }
            is EditorUiEvent.AddPrimitive -> addPrimitive(event.kind)
            is EditorUiEvent.SetSelectedMaterialColor -> setSelectedMaterial(event.color, event.materialName)
            is EditorUiEvent.TransformSelected -> transformSelected(event.delta.position)
            is EditorUiEvent.SubmitAiCommand -> submitAiCommand(event.text)
            is EditorUiEvent.SetLocalModelPath -> setLocalModelPath(event.path)
            is EditorUiEvent.SetAiBackend -> setAiBackend(event.backend)
            EditorUiEvent.ApplyAiPreview -> applyAiPreview()
            EditorUiEvent.CancelAiPreview -> uiState = uiState.copy(commandPreview = null)
            EditorUiEvent.ClearLocalModel -> clearLocalModel()
            EditorUiEvent.Undo -> applyResult(appGraph.commandBus.undo(uiState.scene))
            EditorUiEvent.Redo -> applyResult(appGraph.commandBus.redo(uiState.scene))
        }
    }

    private fun addPrimitive(kind: ObjectKind) {
        val count = uiState.scene.objects.size + 1
        dispatch(
            CreatePrimitiveCommand(
                kind = kind,
                name = "${kind.name} $count",
                transform = Transform(position = Vec3(count * 0.15f, 0.2f, -0.15f)),
                material = MaterialDef(
                    id = MaterialId("mat_new_$count"),
                    name = "Modelix Purple",
                    baseColor = ColorRgba(0.48f, 0.28f, 1f),
                    roughness = 0.52f
                )
            )
        )
    }

    private fun setSelectedMaterial(color: ColorRgba, materialName: String) {
        val selected = uiState.scene.selectedObject ?: return
        dispatch(
            SetMaterialColorCommand(
                objectId = selected.id,
                color = color,
                materialName = materialName
            )
        )
    }

    private fun transformSelected(delta: Vec3) {
        val selected = uiState.scene.selectedObject ?: return
        val current = selected.transform
        val next = current.copy(
            position = current.position.copy(
                x = current.position.x + delta.x,
                y = current.position.y + delta.y,
                z = current.position.z + delta.z
            )
        )
        dispatch(
            SetTransformCommand(
                objectId = selected.id,
                oldTransform = current,
                newTransform = next
            )
        )
    }

    private fun submitAiCommand(text: String) {
        if (text.isBlank()) return
        uiState = uiState.copy(isAiBusy = true, errorMessage = null)
        viewModelScope.launch {
            val config = appGraph.aiModelRepository.getConfig()
            val engine = appGraph.aiEngineFactory.create(config)
            val preview = engine.proposeCommands(
                prompt = text,
                sceneSummary = appGraph.sceneSummaryBuilder.build(uiState.scene)
            )
            uiState = uiState.copy(
                commandPreview = preview,
                isAiBusy = false,
                aiModelConfig = config,
                aiModelStatus = config.toStatusText()
            )
        }
    }

    private fun applyAiPreview() {
        val preview = uiState.commandPreview ?: return
        preview.proposedCommands.forEach(::dispatchValidated)
        uiState = uiState.copy(commandPreview = null)
    }

    private fun setLocalModelPath(path: String) {
        viewModelScope.launch {
            val isDocumentUri = path.startsWith("content://", ignoreCase = true)
            val looksLikeLiteRtLmPath = path.endsWith(".litertlm", ignoreCase = true) ||
                path.contains(".litertlm", ignoreCase = true)
            if (!isDocumentUri && !looksLikeLiteRtLmPath) {
                uiState = uiState.copy(
                    errorMessage = "Select a .litertlm model file.",
                    aiModelStatus = "Model selection rejected: expected a .litertlm file."
                )
                return@launch
            }
            appGraph.aiModelRepository.setModelPath(path)
            refreshAiModelConfig("Local model selected.")
        }
    }

    private fun clearLocalModel() {
        viewModelScope.launch {
            appGraph.aiModelRepository.clearModel()
            refreshAiModelConfig("Local model cleared. Fake mode is active.")
            uiState = uiState.copy(commandPreview = null)
        }
    }

    private fun setAiBackend(backend: com.modelix.app.ai.AiBackend) {
        viewModelScope.launch {
            appGraph.aiModelRepository.setBackend(backend)
            refreshAiModelConfig("${backend.name} backend selected.")
        }
    }

    private suspend fun refreshAiModelConfig(statusOverride: String? = null) {
        val config = appGraph.aiModelRepository.getConfig()
        uiState = uiState.copy(
            aiModelConfig = config,
            aiModelStatus = statusOverride ?: config.toStatusText()
        )
    }

    private fun dispatchValidated(command: EditorCommand) {
        when (val result = validator.validate(command, uiState.scene)) {
            ValidationResult.Accepted -> dispatch(command)
            is ValidationResult.Rejected -> uiState = uiState.copy(errorMessage = result.reason)
        }
    }

    private fun dispatch(command: EditorCommand) {
        applyResult(appGraph.commandBus.dispatch(uiState.scene, command))
    }

    private fun applyResult(result: CommandResult) {
        when (result) {
            is CommandResult.Applied -> {
                appGraph.renderer.render(result.newState)
                uiState = result.newState.toUiState(
                    commandPreview = uiState.commandPreview,
                    previousState = uiState
                )
            }
            is CommandResult.Rejected -> {
                uiState = uiState.copy(errorMessage = result.reason)
            }
        }
    }

    private fun SceneState.toUiState(
        commandPreview: com.modelix.app.ai.AiCommandPreview? = null,
        previousState: EditorUiState? = null
    ): EditorUiState {
        return EditorUiState(
            scene = this,
            selectedObjectSummary = selectedObject?.toSummary(this),
            commandPreview = commandPreview,
            aiModelConfig = previousState?.aiModelConfig ?: com.modelix.app.ai.AiModelConfig(modelPath = null),
            aiModelStatus = previousState?.aiModelStatus ?: "Fake mode active. Select a .litertlm model to use Local mode."
        )
    }

    private fun SceneObject.toSummary(sceneState: SceneState): SelectedObjectSummary {
        return SelectedObjectSummary(
            id = id,
            name = name,
            kind = kind,
            transform = transform,
            material = materialId?.let(sceneState.materials::get)
        )
    }

    private fun com.modelix.app.ai.AiModelConfig.toStatusText(): String {
        return if (enabled && !modelPath.isNullOrBlank()) {
            "Local mode selected. Runtime scaffold is ready for $backend."
        } else {
            "Fake mode active. Select a .litertlm model to use Local mode."
        }
    }
}
