package com.apexrunner.features.dashboard.store;

import com.apexrunner.entities.Run;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DashboardRepository extends JpaRepository<Run, UUID> {

    @Query("SELECT COALESCE(SUM(r.distanceKm), 0) FROM Run r WHERE r.user.id = :userId")
    double sumTotalKm(UUID userId);

    @Query("SELECT COALESCE(AVG(r.avgPaceSecondsPerKm), 0) FROM Run r WHERE r.user.id = :userId AND r.avgPaceSecondsPerKm > 0")
    double avgPace(UUID userId);

    @Query("SELECT COUNT(r) FROM Run r WHERE r.user.id = :userId")
    int countTotal(UUID userId);

    @Query("SELECT COALESCE(SUM(r.distanceKm), 0) FROM Run r WHERE r.user.id = :userId AND r.startedAt >= :from")
    double sumKmSince(UUID userId, Instant from);

    @Query("""
        SELECT COALESCE(SUM(r.distanceKm), 0) FROM Run r
        WHERE r.user.id = :userId
        AND r.startedAt >= :from AND r.startedAt < :to
        """)
    double sumKmBetween(UUID userId, Instant from, Instant to);

    @Query("""
        SELECT r FROM Run r
        WHERE r.user.id = :userId
        ORDER BY r.startedAt DESC
        LIMIT :limit
        """)
    List<Run> findRecentRuns(UUID userId, int limit);
}
