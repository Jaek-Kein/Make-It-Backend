package com.apexrunner.features.leaderboard.model;

import java.util.List;
import java.util.UUID;

public class LeaderboardResponse {

    public record Entry(int rank, UUID userId, String name, String club, double distanceKm) {}

    public record Leaderboard(String period, List<Entry> entries, String nextCursor) {}

    public record NeighborEntry(int rank, String name, double distanceKm) {}

    public record MyRank(long rank, double distanceKm, List<NeighborEntry> neighbors) {}
}
