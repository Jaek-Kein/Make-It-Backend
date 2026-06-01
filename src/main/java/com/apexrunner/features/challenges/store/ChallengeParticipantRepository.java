package com.apexrunner.features.challenges.store;

import com.apexrunner.entities.ChallengeParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ChallengeParticipantRepository extends JpaRepository<ChallengeParticipant, UUID> {
    Optional<ChallengeParticipant> findByChallengeIdAndUserId(UUID challengeId, UUID userId);
    boolean existsByChallengeIdAndUserId(UUID challengeId, UUID userId);
}
