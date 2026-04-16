package com.aifluency.ai_fluency_phase_1.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate

@Service
class OddsService(
    @Value("\${odds.api.key}")
    private val oddsApiKey: String
) {
    private val baseUrl = "https://api.the-odds-api.com/v4"
    private val restTemplate = RestTemplate()

    fun getSports(): String?{
        val url = "$baseUrl/sports?apiKey=$oddsApiKey"
        return restTemplate.getForObject(url, String::class.java) ?: "No data."
    }

    fun getOdds(sport: String): String? {
        val url = "$baseUrl/sports/$sport/odds?apiKey=$oddsApiKey&regions=eu&markets=h2h"
        return restTemplate.getForObject(url, String::class.java) ?: "No data."
    }
}