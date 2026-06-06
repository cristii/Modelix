package com.modelix.app.ai

class LocalLiteRtAiEngine(
    private val config: AiModelConfig,
    private val toolRegistry: ModelixToolRegistry,
    private val parser: ModelixToolCallParser,
    private val validator: ToolCallValidator,
    private val sceneSummaryBuilder: SceneSummaryBuilder,
    private val modellingTools: ModellingTools = ModellingTools()
) : AiEngine {
    override suspend fun proposeCommands(
        prompt: String,
        sceneSummary: SceneSummary
    ): AiCommandPreview {
        if (!config.enabled || config.modelPath.isNullOrBlank()) {
            return AiCommandPreview.rejected(
                reason = "No local .litertlm model selected.",
                userPrompt = prompt
            )
        }

        val modelPrompt = buildModelixPrompt(
            userPrompt = prompt,
            sceneSummary = sceneSummary,
            tools = toolRegistry.tools
        )

        val rawModelOutput = runLiteRtModel(modelPrompt)
            ?: return AiCommandPreview.rejected(
                reason = "Local LiteRT-LM runtime scaffold is ready, but engine wiring is not active in this build.",
                userPrompt = prompt,
                plannedActions = listOf(
                    "Selected model: ${config.modelPath}",
                    "Backend: ${config.backend.name}"
                )
            )

        val parseResult = parser.parse(rawModelOutput)
        val calls = when (parseResult) {
            is ToolCallParseResult.Parsed -> parseResult.calls
            is ToolCallParseResult.Rejected -> {
                return AiCommandPreview.rejected(
                    reason = parseResult.reason,
                    userPrompt = prompt
                )
            }
        }

        val validation = validator.validateToolCalls(calls, sceneSummary)
        val accepted = when (validation) {
            is ToolCallValidationResult.Accepted -> validation
            is ToolCallValidationResult.Rejected -> {
                return AiCommandPreview.rejected(
                    reason = validation.reason,
                    userPrompt = prompt
                )
            }
        }

        val conversion = modellingTools.convertToolCalls(
            calls = accepted.calls,
            sceneSummary = sceneSummary,
            requiresConfirmation = accepted.requiresConfirmation
        )

        return AiCommandPreview(
            userPrompt = prompt,
            proposedCommands = conversion.commands,
            risk = conversion.risk,
            summary = "Local model proposed ${conversion.commands.size} editor action(s).",
            plannedActions = conversion.plannedActions,
            requiresConfirmation = conversion.requiresConfirmation
        )
    }

    private suspend fun runLiteRtModel(modelPrompt: String): String? {
        // TODO: Wire LiteRT-LM once the runtime API is pinned in CI:
        // EngineConfig(modelPath = config.modelPath, backend = Backend.CPU(), cacheDir = context.cacheDir.path)
        // Engine(engineConfig).initialize()
        // conversation.sendMessageAsync(modelPrompt)
        // The method is suspend so loading and generation can stay off the UI thread.
        return null
    }
}

fun buildModelixPrompt(
    userPrompt: String,
    sceneSummary: SceneSummary,
    tools: List<ModelixTool>
): String {
    val toolText = tools.joinToString(separator = "\n") { tool ->
        val params = tool.parameters.joinToString(separator = ", ") { parameter ->
            "${parameter.name}: ${parameter.type}${if (parameter.required) " required" else " optional"}"
        }
        "- ${tool.name}: ${tool.description} Parameters: $params"
    }

    return """
        You are Modelix Local Actions v1 for Modelix, a mobile 3D editor.
        Convert clear editor requests into tool calls. Do not explain actions in prose.
        If the request is unclear, return {"tool_calls": []}.

        Current scene:
        ${sceneSummary.toPromptText()}

        Available tools:
        $toolText

        Strict output format:
        {
          "tool_calls": [
            {
              "name": "set_material",
              "arguments": {
                "target": "selected",
                "colorHex": "#5A331A",
                "roughness": 0.55,
                "metallic": 0.0
              }
            }
          ]
        }

        Return tool calls only for editor actions.
        User command: "$userPrompt"
    """.trimIndent()
}
