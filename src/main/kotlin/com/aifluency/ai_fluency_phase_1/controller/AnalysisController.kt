package com.aifluency.ai_fluency_phase_1.controller

import com.aifluency.ai_fluency_phase_1.service.AnalysisService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.context.request.async.DeferredResult

@RestController
@RequestMapping("/api")
class AnalysisController(private val analysisService: AnalysisService) {

    //call the analyse with tools method in the service and return the result as a deferred result
    @GetMapping("/analyse/{sport}")
    fun analyseWithTools(@PathVariable sport: String): DeferredResult<Map<String, Any>> {
        val result = DeferredResult<Map<String, Any>>(60000L)
        Thread {
            try {
                val content = analysisService.analyseWithTools(sport)
                result.setResult(mapOf("analysis" to content))
            } catch (e: Exception) {
                println(">>> Error: ${e.message}")
                result.setErrorResult(mapOf("analysis" to "Error: ${e.message}"))
            }
        }.start()
        return result
    }
}