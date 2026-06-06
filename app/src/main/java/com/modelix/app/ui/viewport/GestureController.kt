package com.modelix.app.ui.viewport

import com.modelix.app.core.scene.CameraState

class GestureController {
    fun orbit(camera: CameraState, yawDelta: Float, pitchDelta: Float): CameraState {
        return camera.copy(
            yawDegrees = camera.yawDegrees + yawDelta,
            pitchDegrees = (camera.pitchDegrees + pitchDelta).coerceIn(-80f, 20f)
        )
    }

    fun zoom(camera: CameraState, distanceDelta: Float): CameraState {
        return camera.copy(distance = (camera.distance + distanceDelta).coerceIn(1.5f, 24f))
    }
}
