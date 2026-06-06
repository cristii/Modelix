package com.modelix.app.ai

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

sealed interface ToolCallParseResult {
    data class Parsed(val calls: List<ModelixToolCall>) : ToolCallParseResult
    data class Rejected(val reason: String) : ToolCallParseResult
}

class ModelixToolCallParser(
    private val toolRegistry: ModelixToolRegistry
) {
    fun parse(rawOutput: String): ToolCallParseResult {
        return try {
            val root = JSONObject(rawOutput.trim())
            val toolCalls = root.optJSONArray("tool_calls")
                ?: return ToolCallParseResult.Rejected("Model output did not include tool_calls.")
            val calls = parseCalls(toolCalls)
            if (calls.isEmpty()) {
                ToolCallParseResult.Rejected("Model returned no actionable tool calls.")
            } else {
                ToolCallParseResult.Parsed(calls)
            }
        } catch (error: ParseException) {
            ToolCallParseResult.Rejected(error.message ?: "Invalid tool call output.")
        } catch (error: JSONException) {
            ToolCallParseResult.Rejected("Malformed model output: ${error.message}")
        }
    }

    private fun parseCalls(toolCalls: JSONArray): List<ModelixToolCall> {
        return List(toolCalls.length()) { index ->
            val item = toolCalls.optJSONObject(index)
                ?: throw ParseException("Tool call at index $index is not an object.")
            val name = item.requiredString("name")
            if (!toolRegistry.hasTool(name)) {
                throw ParseException("Unknown tool: $name.")
            }
            val arguments = item.optJSONObject("arguments") ?: JSONObject()
            parseCall(name, arguments)
        }
    }

    private fun parseCall(
        name: String,
        arguments: JSONObject
    ): ModelixToolCall {
        return when (name) {
            "create_primitive" -> CreatePrimitiveCall(
                kind = PrimitiveKind.fromToolValue(arguments.requiredString("kind"))
                    ?: throw ParseException("Invalid primitive kind."),
                objectName = arguments.optionalString("name"),
                colorHex = arguments.optionalColorHex("colorHex")
            )
            "select_object" -> SelectObjectCall(
                target = arguments.requiredString("target")
            )
            "move_selected" -> MoveSelectedCall(
                x = arguments.requiredFloat("x"),
                y = arguments.requiredFloat("y"),
                z = arguments.requiredFloat("z")
            )
            "rotate_selected" -> RotateSelectedCall(
                xDegrees = arguments.requiredFloat("xDegrees"),
                yDegrees = arguments.requiredFloat("yDegrees"),
                zDegrees = arguments.requiredFloat("zDegrees")
            )
            "scale_selected" -> ScaleSelectedCall(
                x = arguments.requiredFloat("x"),
                y = arguments.requiredFloat("y"),
                z = arguments.requiredFloat("z")
            )
            "set_material" -> SetMaterialCall(
                target = arguments.optionalString("target"),
                colorHex = arguments.optionalColorHex("colorHex"),
                roughness = arguments.optionalFloat("roughness"),
                metallic = arguments.optionalFloat("metallic")
            )
            "delete_selected" -> DeleteSelectedCall
            "duplicate_selected" -> DuplicateSelectedCall
            else -> throw ParseException("Unknown tool: $name.")
        }
    }

    private fun JSONObject.requiredString(key: String): String {
        val value = optionalString(key)
        if (value.isNullOrBlank()) {
            throw ParseException("Missing required argument: $key.")
        }
        return value
    }

    private fun JSONObject.optionalString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val value = get(key)
        if (value !is String) {
            throw ParseException("Argument $key must be a string.")
        }
        return value
    }

    private fun JSONObject.requiredFloat(key: String): Float {
        return optionalFloat(key) ?: throw ParseException("Missing required argument: $key.")
    }

    private fun JSONObject.optionalFloat(key: String): Float? {
        if (!has(key) || isNull(key)) return null
        val value = get(key)
        return when (value) {
            is Number -> value.toFloat()
            is String -> value.toFloatOrNull()
            else -> null
        } ?: throw ParseException("Argument $key must be a valid number.")
    }

    private fun JSONObject.optionalColorHex(key: String): String? {
        val value = optionalString(key) ?: return null
        if (!HEX_COLOR.matches(value)) {
            throw ParseException("Argument $key must be a #RRGGBB color.")
        }
        return value.uppercase()
    }

    private class ParseException(message: String) : RuntimeException(message)

    private companion object {
        val HEX_COLOR = Regex("^#[0-9A-Fa-f]{6}$")
    }
}
