package com.modelix.app.persistence

import com.modelix.app.core.scene.SceneState
import com.modelix.app.core.scene.SampleScene

interface ProjectSerializer {
    fun encode(sceneState: SceneState): String
    fun decode(raw: String): SceneState
}

class PlaceholderProjectSerializer : ProjectSerializer {
    override fun encode(sceneState: SceneState): String {
        val escapedName = sceneState.projectName.replace("\"", "\\\"")
        val objectIds = sceneState.rootObjectIds.joinToString(
            prefix = "[",
            postfix = "]"
        ) { "\"${it.value}\"" }
        return """
            {
              "format": "modelix-project",
              "version": 1,
              "project": {
                "id": "${sceneState.projectId}",
                "name": "$escapedName"
              },
              "scene": {
                "rootObjectIds": $objectIds,
                "objectCount": ${sceneState.objects.size}
              },
              "materials": {
                "count": ${sceneState.materials.size}
              },
              "assets": {}
            }
        """.trimIndent()
    }

    override fun decode(raw: String): SceneState {
        // TODO: Add kotlinx.serialization or Moshi once the project file format stabilizes.
        return SampleScene.tinyHouse()
    }
}
