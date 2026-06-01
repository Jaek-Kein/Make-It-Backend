package com.apexrunner.features.runs.store;

import com.apexrunner.entities.Run;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface RunsRepository extends JpaRepository<Run, UUID> {

    @Query("""
        SELECT r FROM Run r
        WHERE r.user.id = :userId
        AND (:afterId IS NULL OR r.id < :afterId)
        ORDER BY r.startedAt DESC
        LIMIT :limit
        """)
    List<Run> findPageByUserId(UUID userId, UUID afterId, int limit);

    @Query("SELECT COUNT(r) FROM Run r WHERE r.user.id = :userId")
    int countByUserId(UUID userId);

    @Query("SELECT COALESCE(AVG(r.avgPaceSecondsPerKm), 0) FROM Run r WHERE r.user.id = :userId AND r.avgPaceSecondsPerKm > 0")
    double avgPaceByUserId(UUID userId);
}
