package com.ringivo.dto;

import com.ringivo.entity.SubscriptionPlan;

public record RevenueByPlanDto(
    SubscriptionPlan plan,
    long clinicCount,
    double estimatedMonthlyRevenue
) {}

