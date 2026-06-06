package com.modelix.app.core.command

import com.modelix.app.core.scene.SceneState

sealed interface CommandResult {
    data class Applied(
        val newState: SceneState,
        val undoCommand: EditorCommand
    ) : CommandResult

    data class Rejected(
        val reason: String
    ) : CommandResult
}
