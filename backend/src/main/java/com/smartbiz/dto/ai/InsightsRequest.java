package com.smartbiz.dto.ai;

import jakarta.validation.constraints.NotBlank;

/**
 * Natural-language question from a Business Owner (Web or Mobile AI Chatbot).
 * Example: "What were my top 5 selling items this month?"
 */
public class InsightsRequest {

    @NotBlank(message = "Question is required")
    private String question;

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
