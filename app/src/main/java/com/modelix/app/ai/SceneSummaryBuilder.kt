package com.modelix.app.ai

import com.modelix.app.core.scene.SceneState

class SceneSummaryBuilder {
    fun build(sceneState: SceneState, maxObjects: Int = 12): SceneSummary {
        val selected = sceneState.selectedObject
        val selectedMaterial = sceneState.selectedMaterial
        val objects = sceneState.objects.values
            .take(maxObjects)
            .map { sceneObject ->
                val material = sceneObject.materialId?.let(sceneState.materials::get)
                SceneObjectSummary(
                    id = sceneObject.id.value,
                    name = sceneObject.name,
                    kind = sceneObject.kind,
                    visible = sceneObject.visible,
                    materialName = material?.name,
                    materialColor = material?.baseColor,
                    transform = sceneObject.transform
                )
            }

        return SceneSummary(
            projectName = sceneState.projectName,
            objectCount = sceneState.objects.size,
            activeMode = sceneState.activeMode,
            activeTool = sceneState.activeTool,
            selectedObjectId = selected?.id,
            selectedObjectName = selected?.name,
            selectedObjectKind = selected?.kind,
            selectedMaterialName = selectedMaterial?.name,
            selectedMaterialColor = selectedMaterial?.baseColor,
            selectedTransform = selected?.transform,
            objects = objects
        )
    }
}
