package com.modelix.app.render

import com.modelix.app.core.scene.CameraState
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.SceneState

data class ViewportHandle(
    val id: String
)

interface ModelixRenderer {
    fun attach(viewport: ViewportHandle)
    fun render(sceneState: SceneState)
    fun focus(objectIds: Set<ObjectId>)
    fun setCamera(camera: CameraState)
    fun dispose()
}
