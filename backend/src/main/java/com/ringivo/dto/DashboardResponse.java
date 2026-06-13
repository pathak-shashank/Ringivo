package com.ringivo.dto;

import java.util.List;

public record DashboardResponse(
        long appointmentsToday,
        List<AppointmentResponse> upcomingAppointments,
        long missedCallsToday,
        long recoveredCalls,
        long pendingBookings,
        long pendingCallbacks,
        List<MissedCallResponse> pendingCallbacksList
) {
}
