package com.apexrunner.features.challenges.model;

import java.util.List;
import java.util.UUID;

public class ChallengeResponse {

    public record ProgressSummary(double currentValue, double targetValue) {}

    public record ChallengeItem(
        UUID id,
        String title,
        String description,
        String type,
        double targetValue,
        String unit,
        int participantCount,
        int daysLeft,
        String badge,
        boolean isJoined,
        ProgressSummary myProgress
    ) {}

    public record ChallengeList(List<ChallengeItem> challenges) {}

    public record MyProgress(double currentValue, double targetValue, double percentage) {}
}
