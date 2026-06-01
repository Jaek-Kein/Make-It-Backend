package com.apexrunner.features.leaderboard.api;

import com.apexrunner.features.leaderboard.model.LeaderboardResponse;
import com.apexrunner.features.leaderboard.store.LeaderboardEntry;
import com.apexrunner.features.leaderboard.store.LeaderboardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final LeaderboardRepository leaderboardRepository;

    public LeaderboardResponse.Leaderboard getLeaderboard(String period, int limit) {
        Instant from = periodStart(period);
        int pageSize = Math.min(limit > 0 ? limit : 50, 100);

        List<LeaderboardEntry> entries = leaderboardRepository.findLeaderboard(from, pageSize);

        List<LeaderboardResponse.Entry> result = new java.util.ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry e = entries.get(i);
            result.add(new LeaderboardResponse.Entry(
                    i + 1, e.getUserId(), e.getUserName(),
                    e.getClubName() != null ? e.getClubName() : "",
                    Math.round(e.getTotalKm() * 10.0) / 10.0));
        }

        return new LeaderboardResponse.Leaderboard(period, result, null);
    }

    public LeaderboardResponse.MyRank getMyRank(UUID userId, String period) {
        Instant from = periodStart(period);
        long rank = leaderboardRepository.findMyRank(userId, from);
        double distanceKm = Math.round(leaderboardRepository.findMyDistance(userId, from) * 10.0) / 10.0;

        // 이웃 순위는 전체 목록에서 계산
        List<LeaderboardEntry> all = leaderboardRepository.findLeaderboard(from, 200);
        List<LeaderboardResponse.NeighborEntry> neighbors = new java.util.ArrayList<>();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getUserId().equals(userId)) {
                if (i > 0) {
                    LeaderboardEntry prev = all.get(i - 1);
                    neighbors.add(new LeaderboardResponse.NeighborEntry(
                            i, prev.getUserName(), Math.round(prev.getTotalKm() * 10.0) / 10.0));
                }
                if (i < all.size() - 1) {
                    LeaderboardEntry next = all.get(i + 1);
                    neighbors.add(new LeaderboardResponse.NeighborEntry(
                            i + 2, next.getUserName(), Math.round(next.getTotalKm() * 10.0) / 10.0));
                }
                break;
            }
        }

        return new LeaderboardResponse.MyRank(rank, distanceKm, neighbors);
    }

    private Instant periodStart(String period) {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        return switch (period != null ? period : "all") {
            case "weekly" -> now.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                    .toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant();
            case "monthly" -> now.withDayOfMonth(1).toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant();
            default -> null;
        };
    }
}
