package com.smartbiz.dto.ai;

/**
 * Unified response returned by all SmartBiz OpenAI endpoints.
 */
public class AiResponse {

    private String featureType;
    private String content;
    private String model;
    private Integer tokensUsed;

    public AiResponse(String featureType, String content, String model, Integer tokensUsed) {
        this.featureType = featureType;
        this.content = content;
        this.model = model;
        this.tokensUsed = tokensUsed;
    }

    public String getFeatureType() { return featureType; }
    public String getContent() { return content; }
    public String getModel() { return model; }
    public Integer getTokensUsed() { return tokensUsed; }
}
