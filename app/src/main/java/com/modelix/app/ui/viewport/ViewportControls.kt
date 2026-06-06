package com.modelix.app.ui.viewport

import com.modelix.app.core.scene.CameraState

data class ViewportControls(
    val camera: CameraState,
    val orbitEnabled: Boolean = true,
    val panEnabled: Boolean = true,
    val zoomEnabled: Boolean = true
)
