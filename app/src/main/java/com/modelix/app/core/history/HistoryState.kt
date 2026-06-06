package com.modelix.app.core.history

import com.modelix.app.core.command.EditorCommand

data class HistoryState(
    val undoStack: List<EditorCommand> = emptyList(),
    val redoStack: List<EditorCommand> = emptyList()
)
