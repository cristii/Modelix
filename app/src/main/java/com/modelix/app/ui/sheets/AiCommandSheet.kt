package com.modelix.app.ui.sheets

import com.modelix.app.ai.AiCommandPreview

data class AiCommandSheetState(
    val prompt: String = "",
    val preview: AiCommandPreview? = null
)
