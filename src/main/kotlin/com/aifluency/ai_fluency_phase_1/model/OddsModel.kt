package com.aifluency.ai_fluency_phase_1.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class OddsModel (
    val sport: String,
    @JsonProperty("home_team") val homeTeam: String,
    @JsonProperty("away_team") val awayTeam: String,
    val odds: Map<String, Double>,
    @JsonProperty("commence_time") val commenceTime: String
)