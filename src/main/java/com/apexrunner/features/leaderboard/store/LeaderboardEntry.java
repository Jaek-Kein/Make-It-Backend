package com.apexrunner.features.leaderboard.store;

import java.util.UUID;

public interface LeaderboardEntry {
    UUID getUserId();
    String getUserName();
    String getClubName();
    double getTotalKm();
}
