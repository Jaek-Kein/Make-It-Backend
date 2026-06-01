package com.apexrunner.features.runs.store;

import com.apexrunner.entities.RunRoute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RunRouteRepository extends JpaRepository<RunRoute, UUID> {
    Optional<RunRoute> findByRunId(UUID runId);
    boolean existsByRunId(UUID runId);
}
