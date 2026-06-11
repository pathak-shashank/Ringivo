package com.ringivo.dto;

import java.util.List;

public record RevenueReportResponse(
    List<RevenueByPlanDto> revenueByPlan,
    double estimatedMRR,
    double estimatedARR
) {}

