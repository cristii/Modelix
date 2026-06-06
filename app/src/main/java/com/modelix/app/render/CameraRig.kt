package com.modelix.app.render

import com.modelix.app.core.scene.CameraState

class CameraRig(
    val state: CameraState = CameraState()
) {
    fun orbit(yawDelta: Float, pitchDelta: Float): CameraRig {
        return copyState(
            state.copy(
                yawDegrees = state.yawDegrees + yawDelta,
                pitchDegrees = (state.pitchDegrees + pitchDelta).coerceIn(-80f, 20f)
            )
        )
    }

    fun zoom(delta: Float): CameraRig {
        return copyState(state.copy(distance = (state.distance + delta).coerceIn(1.5f, 24f)))
    }

    private fun copyState(next: CameraState): CameraRig = CameraRig(next)
}
