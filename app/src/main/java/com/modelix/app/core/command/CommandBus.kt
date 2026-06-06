package com.modelix.app.core.command

import com.modelix.app.core.history.HistoryState
import com.modelix.app.core.scene.SceneState

class CommandBus(
    private val reducer: SceneReducer
) {
    var history: HistoryState = HistoryState()
        private set

    fun dispatch(state: SceneState, command: EditorCommand): CommandResult {
        val result = reducer.reduce(state, command)
        if (result is CommandResult.Applied) {
            history = history.copy(
                undoStack = history.undoStack + result.undoCommand,
                redoStack = emptyList()
            )
        }
        return result
    }

    fun undo(state: SceneState): CommandResult {
        val undoCommand = history.undoStack.lastOrNull()
            ?: return CommandResult.Rejected("Nothing to undo yet.")
        val result = reducer.reduce(state, undoCommand)
        if (result is CommandResult.Applied) {
            history = history.copy(
                undoStack = history.undoStack.dropLast(1),
                redoStack = history.redoStack + result.undoCommand
            )
        }
        return result
    }

    fun redo(state: SceneState): CommandResult {
        val redoCommand = history.redoStack.lastOrNull()
            ?: return CommandResult.Rejected("Nothing to redo yet.")
        val result = reducer.reduce(state, redoCommand)
        if (result is CommandResult.Applied) {
            history = history.copy(
                undoStack = history.undoStack + result.undoCommand,
                redoStack = history.redoStack.dropLast(1)
            )
        }
        return result
    }
}
