package com.smartbiz.controller;

import com.smartbiz.dto.ai.AiResponse;
import com.smartbiz.dto.ai.InsightsRequest;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.AiService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * OpenAI-powered endpoints for Business Owners (Web & Mobile).
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/insights")
    public AiResponse businessInsights(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody InsightsRequest request
    ) {
        return aiService.generateBusinessInsights(user, request.getQuestion());
    }
}
