package com.modelix.app.di

import com.modelix.app.ai.AiEngineFactory
import com.modelix.app.ai.AiModelRepository
import com.modelix.app.ai.InMemoryAiModelRepository
import com.modelix.app.ai.ModelixToolCallParser
import com.modelix.app.ai.ModelixToolRegistry
import com.modelix.app.ai.ModellingTools
import com.modelix.app.ai.SceneSummaryBuilder
import com.modelix.app.ai.ToolCallValidator
import com.modelix.app.core.command.CommandBus
import com.modelix.app.core.command.SceneReducer
import com.modelix.app.persistence.InMemoryProjectRepository
import com.modelix.app.persistence.PlaceholderProjectSerializer
import com.modelix.app.persistence.ProjectRepository
import com.modelix.app.render.ComposeViewportRenderer
import com.modelix.app.render.ModelixRenderer

data class AppGraph(
    val commandBus: CommandBus,
    val aiEngineFactory: AiEngineFactory,
    val aiModelRepository: AiModelRepository,
    val sceneSummaryBuilder: SceneSummaryBuilder,
    val toolCallValidator: ToolCallValidator,
    val projectRepository: ProjectRepository,
    val renderer: ModelixRenderer
) {
    companion object {
        fun create(): AppGraph {
            val serializer = PlaceholderProjectSerializer()
            val toolRegistry = ModelixToolRegistry()
            val parser = ModelixToolCallParser(toolRegistry)
            val validator = ToolCallValidator()
            val sceneSummaryBuilder = SceneSummaryBuilder()
            return AppGraph(
                commandBus = CommandBus(SceneReducer()),
                aiEngineFactory = AiEngineFactory(
                    toolRegistry = toolRegistry,
                    parser = parser,
                    validator = validator,
                    sceneSummaryBuilder = sceneSummaryBuilder,
                    modellingTools = ModellingTools()
                ),
                aiModelRepository = InMemoryAiModelRepository(),
                sceneSummaryBuilder = sceneSummaryBuilder,
                toolCallValidator = validator,
                projectRepository = InMemoryProjectRepository(serializer),
                renderer = ComposeViewportRenderer()
            )
        }
    }
}
