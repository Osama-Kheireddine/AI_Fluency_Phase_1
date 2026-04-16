package com.aifluency.ai_fluency_phase_1.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class AnthropicModel(val content: List<ContentBlock>)

@JsonIgnoreProperties(ignoreUnknown = true)
data class ContentBlock(
    val type: String,
    val text: String?,
    val id: String?,
    val name: String?,
    val input: Map<String, String>?
)
