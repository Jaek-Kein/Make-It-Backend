package com.apexrunner.features.profile.store;

import com.apexrunner.entities.Run;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RunRepository extends JpaRepository<Run, UUID> {
    List<Run> findAllByUserIdOrderByStartedAtDesc(UUID userId, Pageable pageable);

    @Query("""
        SELECT r FROM Run r
        WHERE r.user.id = :userId
        AND r.distanceKm >= :minKm AND r.distanceKm < :maxKm
        ORDER BY r.durationSeconds ASC
        LIMIT 1
        """)
    Optional<Run> findPersonalBest(UUID userId, double minKm, double maxKm);

    @Query("""
        SELECT COALESCE(SUM(r.distanceKm), 0) FROM Run r
        WHERE r.user.id = :userId
        AND r.startedAt >= :from AND r.startedAt < :to
        """)
    double sumDistanceKmBetween(UUID userId, Instant from, Instant to);

    @Query("SELECT COUNT(r) FROM Run r WHERE r.user.id = :userId")
    int countByUserId(UUID userId);

    List<Run> findTop5ByUserIdOrderByStartedAtDesc(UUID userId);
}
