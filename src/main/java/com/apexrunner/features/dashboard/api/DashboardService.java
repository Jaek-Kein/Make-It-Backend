package com.apexrunner.features.dashboard.api;

import com.apexrunner.entities.Run;
import com.apexrunner.entities.User;
import com.apexrunner.features.auth.store.UserRepository;
import com.apexrunner.features.dashboard.model.DashboardResponse;
import com.apexrunner.features.dashboard.store.DashboardRepository;
import com.apexrunner.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final UserRepository userRepository;

    public DashboardResponse.Stats getStats(UUID userId) {
        User user = findUser(userId);

        double totalKm = dashboardRepository.sumTotalKm(userId);
        int avgPace = (int) dashboardRepository.avgPace(userId);
        int totalRuns = dashboardRepository.countTotal(userId);

        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        ZonedDateTime weekStart = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .toLocalDate().atStartOfDay(ZoneOffset.UTC);

        double weeklyKm = dashboardRepository.sumKmSince(userId, weekStart.toInstant());

        List<Double> weeklyData = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            Instant dayStart = weekStart.plusDays(i).toInstant();
            Instant dayEnd = weekStart.plusDays(i + 1).toInstant();
            weeklyData.add(Math.round(dashboardRepository.sumKmBetween(userId, dayStart, dayEnd) * 10.0) / 10.0);
        }

        return new DashboardResponse.Stats(
                Math.round(totalKm * 10.0) / 10.0, avgPace,
                user.getStreakDays(), totalRuns,
                Math.round(weeklyKm * 10.0) / 10.0, weeklyData);
    }

    public DashboardResponse.RecentActivities getRecentActivities(UUID userId, int limit) {
        int pageSize = Math.min(limit > 0 ? limit : 5, 20);
        List<Run> runs = dashboardRepository.findRecentRuns(userId, pageSize);

        List<DashboardResponse.ActivityItem> items = runs.stream()
                .map(r -> new DashboardResponse.ActivityItem(
                        r.getId(), r.getName(), r.getStartedAt(),
                        r.getDistanceKm(), r.getAvgPaceSecondsPerKm(),
                        r.isPersonalRecord()))
                .toList();

        return new DashboardResponse.RecentActivities(items);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "사용자를 찾을 수 없습니다"));
    }
}
