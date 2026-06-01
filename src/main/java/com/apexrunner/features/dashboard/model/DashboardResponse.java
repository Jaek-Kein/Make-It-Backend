package com.apexrunner.features.dashboard.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class DashboardResponse {

    public record Stats(
        double totalKm,
        int avgPaceSecondsPerKm,
        int streakDays,
        int totalRuns,
        double weeklyKm,
        List<Double> weeklyData
    ) {}

    public record ActivityItem(
        UUID runId,
        String name,
        Instant startedAt,
        double distanceKm,
        int avgPaceSecondsPerKm,
        boolean highlighted
    ) {}

    public record RecentActivities(List<ActivityItem> activities) {}
}
