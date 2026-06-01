package com.apexrunner.features.runs.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class RunResponse {

    public record CreateRun(UUID id, boolean isPersonalRecord) {}

    public record RunSummary(
        UUID id,
        String name,
        Instant startedAt,
        double distanceKm,
        int avgPaceSecondsPerKm,
        int calories
    ) {}

    public record RunList(List<RunSummary> runs, String nextCursor) {}

    public record RunDetail(
        UUID id,
        String name,
        Instant startedAt,
        Instant finishedAt,
        double distanceKm,
        int durationSeconds,
        int avgPaceSecondsPerKm,
        int calories,
        double elevationGainM,
        int avgHeartBpm,
        int cadenceSpm,
        boolean isPersonalRecord,
        String achievementUnlocked
    ) {}

    public record RoutePoint(double lat, double lng, double altM, Instant timestamp) {}

    public record BoundingBox(double swLat, double swLng, double neLat, double neLng) {}

    public record RouteDetail(UUID runId, List<RoutePoint> points, BoundingBox boundingBox) {}

    public record SaveRoute(int pointCount, double distanceKm) {}
}
