package com.opportunitytracker.studentopportunitytracker.controller;

import com.opportunitytracker.studentopportunitytracker.dto.AIChatRequest;
import com.opportunitytracker.studentopportunitytracker.dto.AIChatResponse;
import com.opportunitytracker.studentopportunitytracker.service.GeminiService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final GeminiService geminiService;

    public AIController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/chat")
    public AIChatResponse chat(@Valid @RequestBody AIChatRequest request) {

        String answer = geminiService.askGemini(
                request.message(),
                request.studentId()
        );

        return new AIChatResponse(answer);
    }
}