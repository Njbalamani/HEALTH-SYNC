package com.healthsync.modules.analytics.dto;

import java.math.BigDecimal;
import java.util.List;

public record AnalyticsSummary(
        long totalPatients,
        long dailyAppointments,
        long availableDoctors,
        double bedOccupancyRate,
        long inventoryItems,
        long labRequests,
        BigDecimal revenue,
        List<DepartmentStat> departmentStats,
        long lowStockItems,
        long activeAdmissions
) {

    public record DepartmentStat(String name, long patients, long appointments) {
    }
}
