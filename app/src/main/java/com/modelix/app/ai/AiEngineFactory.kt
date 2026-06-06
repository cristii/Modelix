package com.modelix.app.ai

class AiEngineFactory(
    private val toolRegistry: ModelixToolRegistry,
    private val parser: ModelixToolCallParser,
    private val validator: ToolCallValidator,
    private val sceneSummaryBuilder: SceneSummaryBuilder,
    private val modellingTools: ModellingTools = ModellingTools()
) {
    fun create(config: AiModelConfig): AiEngine {
        return if (config.enabled && !config.modelPath.isNullOrBlank()) {
            LocalLiteRtAiEngine(
                config = config,
                toolRegistry = toolRegistry,
                parser = parser,
                validator = validator,
                sceneSummaryBuilder = sceneSummaryBuilder,
                modellingTools = modellingTools
            )
        } else {
            FakeAiEngine()
        }
    }
}
