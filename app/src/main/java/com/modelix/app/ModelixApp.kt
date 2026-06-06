package com.modelix.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.modelix.app.di.AppGraph
import com.modelix.app.ui.editor.EditorScreen
import com.modelix.app.ui.editor.EditorViewModel
import com.modelix.app.ui.theme.ModelixTheme

@Composable
fun ModelixApp() {
    val appGraph = remember { AppGraph.create() }
    val editorViewModel = remember(appGraph) { EditorViewModel(appGraph) }

    ModelixTheme {
        EditorScreen(viewModel = editorViewModel)
    }
}
