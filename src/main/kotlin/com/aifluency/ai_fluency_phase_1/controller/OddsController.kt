package com.aifluency.ai_fluency_phase_1.controller

import com.aifluency.ai_fluency_phase_1.service.OddsService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class OddsController(
    private val oddsService: OddsService
) {

    @GetMapping("sports")
    fun getSports(): String? {
        return oddsService.getSports()
    }

    @GetMapping("odds/{sport}")
    fun getOdds(@PathVariable sport: String): String? {
        return oddsService.getOdds(sport)
    }

}