package com.modelix.app.ui.editor

import androidx.compose.runtime.Composable

@Composable
fun EditorScreen(viewModel: EditorViewModel) {
    PhoneEditorLayout(
        state = viewModel.uiState,
        onEvent = viewModel::onEvent
    )
}
