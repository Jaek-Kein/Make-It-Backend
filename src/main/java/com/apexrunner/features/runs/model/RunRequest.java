package com.apexrunner.features.runs.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.List;

public class RunRequest {

    public record CreateRun(
        @NotNull Instant startedAt,
        @NotNull Instant finishedAt,
        @Positive double distanceKm,
        @Positive int durationSeconds,
        int avgPaceSecondsPerKm,
        int calories,
        double elevationGainM,
        int avgHeartBpm,
        int cadenceSpm,
        boolean isPersonalRecord,
        String achievementUnlocked
    ) {}

    public record GpsPoint(
        @NotNull double lat,
        @NotNull double lng,
        double altM,
        @NotNull Instant timestamp
    ) {}

    public record SaveRoute(
        @NotEmpty @Valid List<GpsPoint> points
    ) {}
}
