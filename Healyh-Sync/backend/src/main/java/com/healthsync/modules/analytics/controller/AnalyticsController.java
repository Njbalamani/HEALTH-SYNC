package com.healthsync.modules.analytics.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.analytics.dto.AnalyticsSummary;
import com.healthsync.modules.analytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ApiResponse<AnalyticsSummary> summary() {
        return ApiResponse.ok(analyticsService.summary());
    }
}
