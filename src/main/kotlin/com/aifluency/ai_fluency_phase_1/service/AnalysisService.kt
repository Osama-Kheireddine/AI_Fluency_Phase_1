package com.aifluency.ai_fluency_phase_1.service

import com.aifluency.ai_fluency_phase_1.model.AnthropicModel
import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.core.JsonValue
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.MessageParam
import com.anthropic.models.messages.Model
import com.anthropic.models.messages.Tool
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import mu.KotlinLogging

@Service
class AnalysisService(
    @Value("\${anthropic.api.key}") private val anthropicApiKey: String,
    private val oddsService: OddsService
) {
    private val logger =  KotlinLogging.logger { }
    private val client: AnthropicClient by lazy {
        AnthropicOkHttpClient.builder().apiKey(anthropicApiKey).build()
    }

    private val objectMapper = jacksonObjectMapper()

    fun analyseWithTools(sport: String): String {
        //this is the tool that the model will use to get the odds
        val toolDef = Tool.builder()
            .name("get_odds")
            .description("Fetches latest odds for the given sport.") //what this tool does
            .inputSchema(
                Tool.InputSchema.builder()
                    .properties(
                        JsonValue.from(
                            mapOf(
                                "sport" to mapOf(
                                    "type" to "string",
                                    "description" to "The sport to fetch from the API (soccer, basketball, etc.)"
                                )
                            )
                        )
                    ).build()
            )
            .build()

        //create a list of the messages that provide context to the tool to allow it to continue - each call is a new API call so we need to provide the previous message
        val msgList = mutableListOf<MessageParam>()// must be mutable as we append to it on each iteration

        msgList.add(
            MessageParam.builder()
                .role(MessageParam.Role.USER)
                .content("Fetch the 3 best-value matches to place a bet on for $sport")
                .build()
        )

        //saftey net so we don't get stuck in infinite loop
        var maxIterations: Int = 0

        //this is the loop section where we will let the model decide if it needs more input, will call the tools provided, or stop and return the response
        while(maxIterations < 5){
            logger.info("Starting analysis")
            //this is the provisioning of the model and telling it what to do
            val messageParam = MessageCreateParams.builder()
                .model(Model.of("claude-haiku-4-5-20251001"))
                .maxTokens(2048)
                .system("You are a competent sports analyst. Gather the data from the odds provided and build a clear and concise report on the market data given") //persona of the model
                .messages(msgList) //what we want it to do
                .addTool(toolDef) //the tool we are providing
                .build()

            //next call the API to perform the request
            val response = client.messages().create(messageParam) //the response our tool will use

            val responseJson = objectMapper.writeValueAsString(response)
            val anthropicResponse = objectMapper.readValue(responseJson, AnthropicModel::class.java)

            if(response.stopReason().toString().contains("tool_use")){ //if the model's stop reason is to use a tool, use it
                //we filter the different types of responses
                val toolBlock = anthropicResponse.content
                    .firstOrNull { it.type == "tool_use" }
                    ?: return "No tool use block found"

                //map them to the ContentBlock Data Class
                val toolName = toolBlock.name ?: return "No tool name found"
                val toolId = toolBlock.id ?: return "No tool id found"
                val sportParam = toolBlock.input?.get("sport") ?: sport

                //Acquire the result and see if we have an available tool for it
                val toolResult = when(toolName) {
                    "get_odds" -> oddsService.getOdds(sportParam) ?: "No Data."
                    else -> "Unknown Tool: $toolName"
                }

                // Append Claude's response to history as assistant message
                msgList.add(MessageParam.builder()
                    .role(MessageParam.Role.ASSISTANT)
                    .content(response.content().toString())
                    .build()
                )

                // Append tool result to history as user message
                msgList.add(MessageParam.builder()
                    .role(MessageParam.Role.USER)
                    .content("Tool result for: $toolResult")
                    .build()
                )
            }

            //this is if the stop reason for the model is done with turns
            if(response.stopReason().toString().contains("end_turn")){
                logger.info("Analysis Complete.")
                return anthropicResponse.content
                    .firstOrNull { it.type == "text" }
                    ?.text ?: "No analysis Available"
            }

            maxIterations++
        }
        return "Max iterations reached - could not complete analysis."
    }
}