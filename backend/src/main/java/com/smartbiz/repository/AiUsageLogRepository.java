package com.smartbiz.repository;

import com.smartbiz.entity.AiUsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AiUsageLogRepository extends JpaRepository<AiUsageLog, Long> {
    List<AiUsageLog> findTop100ByOrderByCreatedAtDesc();
    long countByBusinessId(Long businessId);

    @Query("SELECT COALESCE(SUM(a.tokensUsed), 0) FROM AiUsageLog a")
    long sumTotalTokensUsed();
}
