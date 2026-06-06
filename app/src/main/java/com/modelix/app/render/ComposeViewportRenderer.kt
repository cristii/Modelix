package com.modelix.app.render

import com.modelix.app.core.scene.CameraState
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.SceneState

class ComposeViewportRenderer : ModelixRenderer {
    private var viewportHandle: ViewportHandle? = null
    private var latestSceneState: SceneState? = null
    private var latestCameraState: CameraState? = null

    override fun attach(viewport: ViewportHandle) {
        viewportHandle = viewport
    }

    override fun render(sceneState: SceneState) {
        latestSceneState = sceneState
    }

    override fun focus(objectIds: Set<ObjectId>) {
        // TODO: Bridge to SceneView camera framing once the real renderer is added.
    }

    override fun setCamera(camera: CameraState) {
        latestCameraState = camera
    }

    override fun dispose() {
        viewportHandle = null
        latestSceneState = null
        latestCameraState = null
    }
}
