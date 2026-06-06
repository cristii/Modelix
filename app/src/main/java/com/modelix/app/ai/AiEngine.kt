package com.modelix.app.ai

interface AiEngine {
    suspend fun proposeCommands(
        prompt: String,
        sceneSummary: SceneSummary
    ): AiCommandPreview
}
