package com.apexrunner.features.challenges.store;

import com.apexrunner.entities.Challenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ChallengeRepository extends JpaRepository<Challenge, UUID> {

    @Query("SELECT c FROM Challenge c WHERE c.endsAt > :now ORDER BY c.endsAt ASC")
    List<Challenge> findAllActive(Instant now);
}
