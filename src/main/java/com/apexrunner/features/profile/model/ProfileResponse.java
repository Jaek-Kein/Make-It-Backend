package com.apexrunner.features.profile.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ProfileResponse {

    public record ClubSummary(UUID id, String name) {}

    public record Me(
        UUID id,
        String name,
        String avatarUrl,
        double totalKm,
        int avgPaceSecondsPerKm,
        int streakDays,
        int totalRuns,
        ClubSummary club
    ) {}

    public record AchievementItem(
        String id,
        String label,
        String icon,
        boolean unlocked,
        Instant unlockedAt
    ) {}

    public record Achievements(List<AchievementItem> achievements) {}

    public record PersonalRecordItem(
        String distance,
        Integer durationSeconds,
        Integer pace,
        Instant date,
        UUID runId
    ) {}

    public record PersonalRecords(List<PersonalRecordItem> records) {}
}
