package com.smartbiz.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartbiz.dto.ai.AiResponse;
import com.smartbiz.entity.AiUsageLog;
import com.smartbiz.repository.AiUsageLogRepository;
import com.smartbiz.security.CustomUserDetails;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Orchestrates SmartBiz's OpenAI features and logs every AI request to MySQL
 * so the Admin Panel can monitor AI usage and token consumption.
 */
@Service
public class AiService {

    private final OpenAiClient openAiClient;
    private final ReportService reportService;
    private final AiUsageLogRepository aiUsageLogRepository;
    private final TenantHelper tenantHelper;
    private final ObjectMapper objectMapper;

    public AiService(
            OpenAiClient openAiClient,
            ReportService reportService,
            AiUsageLogRepository aiUsageLogRepository,
            TenantHelper tenantHelper,
            ObjectMapper objectMapper
    ) {
        this.openAiClient = openAiClient;
        this.reportService = reportService;
        this.aiUsageLogRepository = aiUsageLogRepository;
        this.tenantHelper = tenantHelper;
        this.objectMapper = objectMapper;
    }

    /**
     * Business Insights Generator:
     * Fetches the business's real live metrics from MySQL, injects them as context
     * into the OpenAI prompt, and returns actionable answers in plain English.
     */
    public AiResponse generateBusinessInsights(CustomUserDetails user, String question) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Map<String, Object> summary = reportService.getDashboardSummary(businessId);

        String metricsJson;
        try {
            metricsJson = objectMapper.writeValueAsString(summary);
        } catch (Exception ex) {
            metricsJson = summary.toString();
        }

        String systemPrompt = "You are SmartBiz AI, a concise and practical business analyst for SME owners. "
                + "Answer the owner's question ONLY using the live business metrics JSON provided below. "
                + "Give clear numbers, highlight risks (like low stock or high expenses), and suggest 1-2 actionable next steps.\n\n"
                + "LIVE BUSINESS METRICS JSON:\n" + metricsJson;

        OpenAiClient.ChatResult result = openAiClient.chat(systemPrompt, question);
        logUsage(user, "INSIGHTS", question, result);

        return new AiResponse("INSIGHTS", result.content(), result.model(), result.tokensUsed());
    }

    protected void logUsage(
            CustomUserDetails user,
            String featureType,
            String prompt,
            OpenAiClient.ChatResult result
    ) {
        AiUsageLog log = new AiUsageLog();
        log.setBusinessId(user.getBusinessId());
        log.setBusinessName(user.getBusinessName());
        log.setUserId(user.getUserId());
        log.setUserEmail(user.getUsername());
        log.setFeatureType(featureType);
        log.setPromptPreview(prompt.length() > 950 ? prompt.substring(0, 950) + "..." : prompt);
        log.setModel(result.model());
        log.setTokensUsed(result.tokensUsed());
        aiUsageLogRepository.save(log);
    }
}
