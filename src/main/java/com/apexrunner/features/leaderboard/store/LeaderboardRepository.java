package com.apexrunner.features.leaderboard.store;

import com.apexrunner.entities.Run;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface LeaderboardRepository extends JpaRepository<Run, UUID> {

    @Query("""
        SELECT r.user.id as userId, r.user.name as userName,
               r.user.club.name as clubName,
               SUM(r.distanceKm) as totalKm
        FROM Run r
        WHERE (:from IS NULL OR r.startedAt >= :from)
        GROUP BY r.user.id, r.user.name, r.user.club.name
        ORDER BY totalKm DESC
        LIMIT :limit
        """)
    List<LeaderboardEntry> findLeaderboard(Instant from, int limit);

    @Query("""
        SELECT COUNT(*) + 1 FROM (
            SELECT r.user.id
            FROM Run r
            WHERE (:from IS NULL OR r.startedAt >= :from)
            GROUP BY r.user.id
            HAVING SUM(r.distanceKm) > (
                SELECT COALESCE(SUM(r2.distanceKm), 0)
                FROM Run r2
                WHERE r2.user.id = :userId
                AND (:from IS NULL OR r2.startedAt >= :from)
            )
        )
        """)
    long findMyRank(UUID userId, Instant from);

    @Query("""
        SELECT COALESCE(SUM(r.distanceKm), 0) FROM Run r
        WHERE r.user.id = :userId
        AND (:from IS NULL OR r.startedAt >= :from)
        """)
    double findMyDistance(UUID userId, Instant from);
}
